package mchorse.mappet.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mchorse.mappet.CommonProxy;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.blocks.BlockCustom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.metadata.ResourceMetadataReader;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Runtime resource pack exposing models, blockstates and config textures for
 * the custom blocks that were registered from config/mappet/blocks.
 */
@Environment(EnvType.CLIENT)
public class CustomBlockPack implements ResourcePack
{
    public static final String BLOCK_NS = "mappet";
    public static final String MODEL_NS = "mp.models";
    public static final String MODEL_TEXTURE_PREFIX = "textures/block/mp/";
    private static final String[] MODEL_SUFFIXES = {
        "_inventory", "_post", "_side",
        "_top_inner_left", "_top_inner_right", "_top_outer_left", "_top_outer_right",
        "_inner_left", "_inner_right", "_outer_left", "_outer_right", "_top"
    };

    private static volatile boolean unresolvedBlockMaterials;
    private static volatile boolean materialRetryScheduled;

    private final File modelsDir;
    private final File configRoot;

    /** True after a material texture could not be resolved while baked models were not ready yet. */
    public static boolean needsMaterialRetry()
    {
        return unresolvedBlockMaterials && !materialRetryScheduled;
    }

    public static void beginMaterialRetry()
    {
        unresolvedBlockMaterials = false;
        materialRetryScheduled = true;
    }

    /** Allows another single retry after block definitions or resource packs changed. */
    public static void allowMaterialRetry()
    {
        unresolvedBlockMaterials = false;
        materialRetryScheduled = false;
    }

    public CustomBlockPack()
    {
        this(new File(CommonProxy.configFolder, "models/blocks"));
    }

    public CustomBlockPack(File modelsDir)
    {
        this.modelsDir = modelsDir;
        this.modelsDir.mkdirs();
        File root = modelsDir.getParentFile();
        root = root == null ? null : root.getParentFile();
        root = root == null ? null : root.getParentFile();
        this.configRoot = root == null ? modelsDir : root;
    }

    private InputStream jsonStream(JsonObject object)
    {
        return new ByteArrayInputStream(object.toString().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public InputSupplier<InputStream> openRoot(String... segments)
    {
        if (segments.length == 1 && "pack.mcmeta".equals(segments[0]))
        {
            return () -> new ByteArrayInputStream(
                "{\"pack\":{\"pack_format\":15,\"description\":\"Mappet custom blocks\"}}"
                    .getBytes(StandardCharsets.UTF_8));
        }

        return null;
    }

    @Override
    public InputSupplier<InputStream> open(ResourceType type, Identifier id)
    {
        if (type != ResourceType.CLIENT_RESOURCES)
        {
            return null;
        }

        String namespace = id.getNamespace();
        String path = id.getPath();

        if (BLOCK_NS.equals(namespace))
        {
            if (path.startsWith("blockstates/custom/") && path.endsWith(".json"))
            {
                String registryId = this.parseRegisteredId(path, "blockstates/custom/", ".json");

                if (registryId != null)
                {
                    return () -> this.jsonStream(this.blockstateJson(registryId));
                }
            }

            if (path.startsWith("models/block/custom/") && path.endsWith(".json"))
            {
                String[] parsed = this.parseCustomModelPath(path);

                if (parsed != null)
                {
                    String registryId = parsed[0];
                    String suffix = parsed[1];

                    return this.blockModel(registryId, suffix);
                }
            }

            if (path.startsWith("models/item/custom/") && path.endsWith(".json"))
            {
                String registryId = this.parseRegisteredId(path, "models/item/custom/", ".json");

                if (registryId != null)
                {
                    return () -> this.jsonStream(this.itemModelJson(registryId));
                }
            }
        }
        else if (MODEL_NS.equals(namespace) && path.startsWith(MODEL_TEXTURE_PREFIX) && path.endsWith(".png"))
        {
            File file = this.textureFile(path.substring(MODEL_TEXTURE_PREFIX.length(), path.length() - 4) + ".png");

            if (file != null && file.isFile())
            {
                return () -> new FileInputStream(file);
            }
        }

        return null;
    }

    private String parseRegisteredId(String path, String prefix, String suffix)
    {
        String registryId = path.substring(prefix.length(), path.length() - suffix.length());

        if (registryId.isEmpty() || registryId.contains("/") || registryId.contains(".."))
        {
            return null;
        }

        return Mappet.customBlocks != null && Mappet.customBlocks.isRegistered(registryId) ? registryId : null;
    }

    /** Parses {@code models/block/custom/<id><suffix>.json} into registry id and model suffix. */
    private String[] parseCustomModelPath(String path)
    {
        String rest = path.substring("models/block/custom/".length(), path.length() - ".json".length());

        if (rest.isEmpty() || rest.contains("/") || rest.contains("..") || Mappet.customBlocks == null)
        {
            return null;
        }

        if (Mappet.customBlocks.isRegistered(rest))
        {
            return new String[] {rest, ""};
        }

        for (String suffix : MODEL_SUFFIXES)
        {
            if (rest.endsWith(suffix))
            {
                String registryId = rest.substring(0, rest.length() - suffix.length());

                if (Mappet.customBlocks.isRegistered(registryId))
                {
                    return new String[] {registryId, suffix};
                }
            }
        }

        return null;
    }

    private JsonObject blockstateJson(String registryId)
    {
        CustomBlockData data = CustomContentHelper.getBlockByRegistryId(registryId);
        CustomBlockForm form = data == null ? CustomBlockForm.FULL : CustomBlockForm.byName(data.form);
        boolean customModel = data != null && data.model != null && !data.model.isEmpty();
        BlockCustom block = Mappet.customBlocks == null ? null : Mappet.customBlocks.getBlockInstance(registryId);

        if (!customModel && form.usesConnections())
        {
            boolean connected = block != null && block.getStateManager().getProperty("north") != null;

            return this.multipartBlockstate(registryId, form, connected);
        }

        JsonObject root = new JsonObject();
        JsonObject variants = new JsonObject();
        List<String> keys = new ArrayList<String>();

        keys.add("");

        if (data != null)
        {
            List<Property<?>> properties = new ArrayList<Property<?>>();

            if (block != null)
            {
                properties.addAll(block.getStateManager().getProperties());
            }
            else
            {
                properties.addAll(BlockCustom.createStateProperties(data));
            }

            if (!properties.isEmpty())
            {
                properties.sort((a, b) -> a.getName().compareTo(b.getName()));
                keys.clear();
                this.collectVariantKeys(properties, 0, "", keys);
            }
        }

        for (String key : keys)
        {
            JsonObject variant = new JsonObject();
            String model = "mappet:block/custom/" + registryId;

            if (!customModel && form == CustomBlockForm.STAIRS)
            {
                String suffix = key.contains("half=top") ? "_top" : "";

                if (key.contains("shape=inner_left")) suffix += "_inner_left";
                else if (key.contains("shape=inner_right")) suffix += "_inner_right";
                else if (key.contains("shape=outer_left")) suffix += "_outer_left";
                else if (key.contains("shape=outer_right")) suffix += "_outer_right";

                model += suffix;
            }

            variant.addProperty("model", model);

            if (form == CustomBlockForm.DOOR)
            {
                int y = facingY(key);

                if (key.contains("open=true"))
                {
                    y += key.contains("hinge=right") ? 270 : 90;
                }

                y %= 360;

                if (y != 0)
                {
                    variant.addProperty("y", y);
                }
            }
            else
            {
                this.applyLegacyRotation(variant, key);

                /* A user model replaces the generated geometry, so states that
                   would pick a flipped model keep working through the variant
                   rotation (top stairs and top slabs are turned upside down). */
                if (customModel && (form == CustomBlockForm.SLAB_TOP
                    || form == CustomBlockForm.STAIRS && key.contains("half=top")))
                {
                    variant.addProperty("x", 180);
                }
            }

            variants.add(key, variant);
        }

        root.add("variants", variants);

        return root;
    }

    private JsonObject multipartBlockstate(String registryId, CustomBlockForm form, boolean connected)
    {
        JsonObject root = new JsonObject();
        JsonArray multipart = new JsonArray();
        JsonObject post = new JsonObject();
        JsonObject postApply = new JsonObject();

        postApply.addProperty("model", "mappet:block/custom/" + registryId + "_post");
        post.add("apply", postApply);
        multipart.add(post);

        if (connected)
        {
            String[][] sides = {
                {"north", "0"}, {"east", "90"}, {"south", "180"}, {"west", "270"}
            };

            for (String[] side : sides)
            {
                JsonObject part = new JsonObject();
                JsonObject when = new JsonObject();
                when.addProperty(side[0], "true");
                part.add("when", when);

                JsonObject apply = new JsonObject();
                apply.addProperty("model", "mappet:block/custom/" + registryId + "_side");
                apply.addProperty("uvlock", true);

                if (!"0".equals(side[1]))
                {
                    apply.addProperty("y", Integer.parseInt(side[1]));
                }

                part.add("apply", apply);
                multipart.add(part);
            }
        }

        root.add("multipart", multipart);

        return root;
    }

    private static int facingY(String key)
    {
        if (key.contains("facing=east"))
        {
            return 90;
        }

        if (key.contains("facing=south"))
        {
            return 180;
        }

        if (key.contains("facing=west"))
        {
            return 270;
        }

        return 0;
    }

    private void applyLegacyRotation(JsonObject variant, String key)
    {
        if (key.contains("facing=east"))
        {
            variant.addProperty("y", 90);
        }
        else if (key.contains("facing=south"))
        {
            variant.addProperty("y", 180);
        }
        else if (key.contains("facing=west"))
        {
            variant.addProperty("y", 270);
        }
        else if (key.contains("facing=up"))
        {
            variant.addProperty("x", 270);
        }
        else if (key.contains("facing=down"))
        {
            variant.addProperty("x", 90);
        }
        else if (key.contains("axis=x"))
        {
            variant.addProperty("x", 90);
            variant.addProperty("y", 90);
        }
        else if (key.contains("axis=z"))
        {
            variant.addProperty("x", 90);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void collectVariantKeys(List<Property<?>> properties, int index, String prefix, List<String> output)
    {
        if (index >= properties.size())
        {
            output.add(prefix);
            return;
        }

        Property property = properties.get(index);
        String propertyName = property.getName();

        for (Object object : property.getValues())
        {
            String value = property.name((Comparable) object);
            String part = propertyName + "=" + value;
            String next = prefix.isEmpty() ? part : prefix + "," + part;

            this.collectVariantKeys(properties, index + 1, next, output);
        }
    }

    private JsonObject itemModelJson(String registryId)
    {
        JsonObject root = new JsonObject();
        CustomBlockData data = CustomContentHelper.getBlockByRegistryId(registryId);

        if (data != null && isUsableTexture(data.itemTexture))
        {
            JsonObject textures = new JsonObject();

            root.addProperty("parent", "minecraft:item/generated");
            textures.addProperty("layer0", modelTextureReference(data.itemTexture));
            root.add("textures", textures);
        }
        else
        {
            CustomBlockForm form = data == null ? CustomBlockForm.FULL : CustomBlockForm.byName(data.form);
            boolean customModel = data != null && data.model != null && !data.model.isEmpty();
            String parent = "mappet:block/custom/" + registryId;

            if (!customModel && form.usesConnections())
            {
                parent += "_inventory";
            }

            root.addProperty("parent", parent);
        }

        return root;
    }

    private InputSupplier<InputStream> blockModel(String registryId, String suffix)
    {
        CustomBlockData data = CustomContentHelper.getBlockByRegistryId(registryId);

        if (data == null)
        {
            JsonObject fallback = new JsonObject();

            fallback.addProperty("parent", "minecraft:block/stone");

            return () -> this.jsonStream(fallback);
        }

        CustomBlockForm form = CustomBlockForm.byName(data.form);
        String[] refs = new String[6];
        boolean[] materialFaces = new boolean[6];
        String fallback = null;

        for (Direction side : Direction.values())
        {
            String texture = data.getTexture(side);
            String block = data.getBlockMaterial(side);
            String ref = null;

            if (isUsableTexture(texture))
            {
                ref = modelTextureReference(texture);
            }
            else if (block != null && !block.isEmpty() && !isAirId(block))
            {
                materialFaces[side.getId()] = true;
                ref = resolveBlockTexture(block, data.getSourceFace(side));

                if (ref == null)
                {
                    unresolvedBlockMaterials = true;
                }
            }

            refs[side.getId()] = ref;

            if (fallback == null && ref != null)
            {
                fallback = ref;
            }
        }

        if (fallback == null)
        {
            fallback = "mappet:block/facade";
        }

        for (Direction side : Direction.values())
        {
            if (refs[side.getId()] == null && materialFaces[side.getId()])
            {
                refs[side.getId()] = fallback;
            }
        }

        String particleRef = isUsableTexture(data.particleTexture)
            ? modelTextureReference(data.particleTexture) : fallback;

        if (suffix.isEmpty() && data.model != null && !data.model.isEmpty())
        {
            File file = this.modelFile(data.model);

            if (file != null && file.isFile())
            {
                JsonObject custom = this.customModelJson(file, refs, particleRef);

                if (custom != null)
                {
                    return () -> this.jsonStream(custom);
                }
            }
        }

        JsonObject root = new JsonObject();
        /* Inherit vanilla block display transforms for held, ground and GUI item rendering. */
        root.addProperty("parent", "minecraft:block/block");
        JsonObject textures = new JsonObject();

        textures.addProperty("particle", particleRef);

        for (Direction side : Direction.values())
        {
            String ref = refs[side.getId()];

            if (ref != null)
            {
                textures.addProperty(side.getName(), ref);
            }
        }

        JsonArray elements = new JsonArray();

        this.addFormElements(elements, data, form, suffix, refs);
        root.add("textures", textures);

        if (form == CustomBlockForm.STAIRS && suffix.isEmpty())
        {
            addStairsDisplay(root);
        }
        else if ("_inventory".equals(suffix))
        {
            addInventoryDisplay(root);
        }

        if (elements.size() > 0)
        {
            root.add("elements", elements);
        }

        return () -> this.jsonStream(root);
    }

    /**
     * Applies the block's face textures to a user supplied JSON model. Faces
     * are matched by their geometric direction (up/down/north/south/east/west)
     * so custom models use the same texture slots as generated shapes.
     */
    private JsonObject customModelJson(File file, String[] refs, String particleRef)
    {
        try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8))
        {
            JsonElement parsed = new JsonParser().parse(reader);

            if (parsed == null || !parsed.isJsonObject())
            {
                return null;
            }

            JsonObject root = parsed.getAsJsonObject();
            JsonArray elements = this.findCustomModelElements(root, new HashSet<String>(), 0);

            if (elements == null)
            {
                return null;
            }

            JsonArray patched = new JsonArray();

            for (JsonElement rawElement : elements)
            {
                if (!rawElement.isJsonObject())
                {
                    continue;
                }

                JsonObject element = rawElement.getAsJsonObject().deepCopy();
                JsonElement rawFaces = element.get("faces");

                if (rawFaces == null || !rawFaces.isJsonObject())
                {
                    patched.add(element);
                    continue;
                }

                JsonObject faces = new JsonObject();

                for (java.util.Map.Entry<String, JsonElement> entry : rawFaces.getAsJsonObject().entrySet())
                {
                    Direction side = faceDirection(entry.getKey());

                    if (side == null || refs[side.getId()] == null || !entry.getValue().isJsonObject())
                    {
                        continue;
                    }

                    JsonObject face = entry.getValue().getAsJsonObject().deepCopy();
                    face.addProperty("texture", "#mappet_" + side.getName());
                    faces.add(entry.getKey(), face);
                }

                if (faces.size() > 0)
                {
                    element.add("faces", faces);
                    patched.add(element);
                }
            }

            if (patched.size() == 0)
            {
                return null;
            }

            JsonObject result = root.deepCopy();
            JsonElement rawTextures = root.get("textures");
            JsonObject textures = rawTextures != null && rawTextures.isJsonObject()
                ? rawTextures.getAsJsonObject().deepCopy() : new JsonObject();

            for (Direction side : Direction.values())
            {
                if (refs[side.getId()] != null)
                {
                    textures.addProperty("mappet_" + side.getName(), refs[side.getId()]);
                }
            }

            textures.addProperty("particle", particleRef);

            if (!result.has("parent"))
            {
                result.addProperty("parent", "minecraft:block/block");
            }

            result.add("elements", patched);
            result.add("textures", textures);

            return result;
        }
        catch (Exception ignored)
        {
            return null;
        }
    }

    private JsonArray findCustomModelElements(JsonObject model, Set<String> visited, int depth)
    {
        if (model == null || depth > 32)
        {
            return null;
        }

        JsonElement elements = model.get("elements");

        if (elements != null && elements.isJsonArray())
        {
            return elements.getAsJsonArray().deepCopy();
        }

        JsonElement parentElement = model.get("parent");

        if (parentElement == null || !parentElement.isJsonPrimitive())
        {
            return null;
        }

        String parent = parentElement.getAsString();

        if (parent.isEmpty() || !visited.add(parent))
        {
            return null;
        }

        JsonObject parentModel = this.loadCustomParentModel(parent);

        return this.findCustomModelElements(parentModel, visited, depth + 1);
    }

    private JsonObject loadCustomParentModel(String parent)
    {
        try
        {
            Identifier id = parent.contains(":") ? Identifier.tryParse(parent)
                : new Identifier("minecraft", parent);

            if (id == null || (BLOCK_NS.equals(id.getNamespace()) && id.getPath().startsWith("block/custom/")))
            {
                return null;
            }

            Identifier resourceId = new Identifier(id.getNamespace(), "models/" + id.getPath() + ".json");
            MinecraftClient client = MinecraftClient.getInstance();

            if (client == null || client.getResourceManager() == null)
            {
                return null;
            }

            Optional<Resource> resource = client.getResourceManager().getResource(resourceId);

            if (resource.isEmpty())
            {
                return null;
            }

            try (Reader reader = resource.get().getReader())
            {
                JsonElement parsed = new JsonParser().parse(reader);

                return parsed != null && parsed.isJsonObject() ? parsed.getAsJsonObject() : null;
            }
        }
        catch (Exception ignored)
        {
            return null;
        }
    }

    /** Vanilla stairs rotate the GUI preview by 90 degrees compared to a cube. */
    private static void addStairsDisplay(JsonObject root)
    {
        JsonObject display = new JsonObject();

        display.add("gui", displayTransform(30, 135, 0, 0, 0, 0, 0.625));
        display.add("head", displayTransform(0, -90, 0, 0, 0, 0, 1));
        display.add("thirdperson_lefthand", displayTransform(75, -135, 0, 0, 2.5, 0, 0.375));
        root.add("display", display);
    }

    /** Fence and wall inventory models use the same GUI and item-frame orientation as vanilla. */
    private static void addInventoryDisplay(JsonObject root)
    {
        JsonObject display = new JsonObject();

        display.add("gui", displayTransform(30, 135, 0, 0, 0, 0, 0.625));
        display.add("fixed", displayTransform(0, 90, 0, 0, 0, 0, 0.5));
        root.add("display", display);
    }

    private static JsonObject displayTransform(double rotX, double rotY, double rotZ,
        double transX, double transY, double transZ, double scale)
    {
        JsonObject object = new JsonObject();
        JsonArray rotation = new JsonArray();
        JsonArray translation = new JsonArray();
        JsonArray scales = new JsonArray();

        rotation.add(rotX);
        rotation.add(rotY);
        rotation.add(rotZ);
        translation.add(transX);
        translation.add(transY);
        translation.add(transZ);
        scales.add(scale);
        scales.add(scale);
        scales.add(scale);
        object.add("rotation", rotation);
        object.add("translation", translation);
        object.add("scale", scales);
        return object;
    }

    private void addFormElements(JsonArray elements, CustomBlockData data, CustomBlockForm form, String suffix,
        String[] refs)
    {
        if ("_post".equals(suffix))
        {
            if (form == CustomBlockForm.FENCE)
            {
                this.addBox(elements, box(6, 0, 6, 10, 16, 10), data, refs);
            }
            else
            {
                this.addBox(elements, box(4, 0, 4, 12, 16, 12), data, refs);
            }

            return;
        }

        if ("_side".equals(suffix))
        {
            if (form == CustomBlockForm.WALL)
            {
                this.addBox(elements, box(5, 0, 0, 11, 14, 8), data, refs);
            }
            else
            {
                this.addBox(elements, box(7, 6, 0, 9, 9, 9), data, refs);
                this.addBox(elements, box(7, 12, 0, 9, 15, 9), data, refs);
            }

            return;
        }

        if ("_inventory".equals(suffix))
        {
            this.addConnectionInventory(elements, data, form, refs);
            return;
        }

        if (form == CustomBlockForm.STAIRS && (suffix.isEmpty() || suffix.equals("_top")
            || suffix.indexOf("_inner_") >= 0 || suffix.indexOf("_outer_") >= 0))
        {
            this.addStairsElements(elements, data, suffix, refs);
            return;
        }

        switch (form)
        {
            case SLAB:
                this.addBox(elements, box(0, 0, 0, 16, 8, 16), data, refs);
                break;
            case SLAB_TOP:
                this.addBox(elements, box(0, 8, 0, 16, 16, 16), data, refs);
                break;
            case DOOR:
                this.addBox(elements, box(0, 0, 13, 16, 16, 16), data, refs);
                break;
            case FENCE:
            case WALL:
                this.addConnectionInventory(elements, data, form, refs);
                break;
            default:
                this.addBox(elements, box(0, 0, 0, 16, 16, 16), data, refs);
                break;
        }
    }

    private void addStairsElements(JsonArray elements, CustomBlockData data, String suffix, String[] refs)
    {
        boolean top = suffix.startsWith("_top");
        String shape = top ? suffix.substring(4) : suffix;
        double baseY1 = top ? 8D : 0D;
        double baseY2 = top ? 16D : 8D;
        double stepY1 = top ? 0D : 8D;
        double stepY2 = top ? 8D : 16D;

        this.addBox(elements, box(0, baseY1, 0, 16, baseY2, 16), data, refs);

        switch (shape)
        {
            case "_outer_left":
                this.addBox(elements, box(0, stepY1, 0, 8, stepY2, 8), data, refs);
                break;
            case "_outer_right":
                this.addBox(elements, box(8, stepY1, 0, 16, stepY2, 8), data, refs);
                break;
            case "_inner_left":
                this.addBox(elements, box(0, stepY1, 0, 8, stepY2, 16), data, refs);
                this.addBox(elements, box(8, stepY1, 0, 16, stepY2, 8), data, refs);
                break;
            case "_inner_right":
                this.addBox(elements, box(0, stepY1, 0, 16, stepY2, 8), data, refs);
                this.addBox(elements, box(8, stepY1, 8, 16, stepY2, 16), data, refs);
                break;
            default:
                this.addBox(elements, box(0, stepY1, 0, 16, stepY2, 8), data, refs);
                break;
        }
    }

    private void addConnectionInventory(JsonArray elements, CustomBlockData data, CustomBlockForm form, String[] refs)
    {
        if (form == CustomBlockForm.WALL)
        {
            /* Same layout as vanilla block/wall_inventory. */
            this.addBox(elements, box(4, 0, 4, 12, 16, 12), data, refs);
            this.addBox(elements, box(5, 0, 0, 11, 13, 16), data, refs);
        }
        else
        {
            /* Same layout as vanilla block/fence_inventory. */
            this.addBox(elements, box(6, 0, 0, 10, 16, 4), data, refs);
            this.addBox(elements, box(6, 0, 12, 10, 16, 16), data, refs);
            this.addBox(elements, box(7, 12, 0, 9, 15, 16), data, refs);
            this.addBox(elements, box(7, 12, -2, 9, 15, 0), data, refs);
            this.addBox(elements, box(7, 12, 16, 9, 15, 18), data, refs);
            this.addBox(elements, box(7, 6, 0, 9, 9, 16), data, refs);
            this.addBox(elements, box(7, 6, -2, 9, 9, 0), data, refs);
            this.addBox(elements, box(7, 6, 16, 9, 9, 18), data, refs);
        }
    }

    private static double[][] box(double x1, double y1, double z1, double x2, double y2, double z2)
    {
        return new double[][] {{x1, y1, z1}, {x2, y2, z2}};
    }

    private void addBox(JsonArray elements, double[][] bounds, CustomBlockData data, String[] refs)
    {
        double[] from = bounds[0];
        double[] to = bounds[1];
        JsonObject faces = new JsonObject();
        String[] faceNames = {"down", "up", "north", "south", "west", "east"};

        for (String faceName : faceNames)
        {
            Direction side = faceDirection(faceName);
            String ref = refs[side.getId()];

            if (ref == null)
            {
                continue;
            }

            JsonObject face = new JsonObject();
            JsonArray uv = new JsonArray();
            double[] uvValues = faceUv(faceName, from, to);

            for (double value : uvValues)
            {
                uv.add((int) Math.round(value));
            }

            face.add("uv", uv);
            face.addProperty("texture", "#" + faceName);

            if (!data.bothSides && isOuterFace(faceName, from, to))
            {
                face.addProperty("cullface", faceName);
            }

            if (data.tintType != null && !"No tint".equals(data.tintType))
            {
                face.addProperty("tintindex", 0);
            }

            faces.add(faceName, face);
        }

        if (faces.size() == 0)
        {
            return;
        }

        JsonObject element = new JsonObject();
        JsonArray fromArray = new JsonArray();
        JsonArray toArray = new JsonArray();

        for (int i = 0; i < 3; i++)
        {
            fromArray.add((int) Math.round(from[i]));
            toArray.add((int) Math.round(to[i]));
        }

        element.add("from", fromArray);
        element.add("to", toArray);
        element.add("faces", faces);
        elements.add(element);
    }

    private static Direction faceDirection(String face)
    {
        return switch (face)
        {
            case "down" -> Direction.DOWN;
            case "up" -> Direction.UP;
            case "north" -> Direction.NORTH;
            case "south" -> Direction.SOUTH;
            case "east" -> Direction.EAST;
            case "west" -> Direction.WEST;
            default -> null;
        };
    }

    private static boolean isOuterFace(String face, double[] from, double[] to)
    {
        return switch (face)
        {
            case "down" -> from[1] == 0D;
            case "up" -> to[1] == 16D;
            case "north" -> from[2] == 0D;
            case "south" -> to[2] == 16D;
            case "west" -> from[0] == 0D;
            default -> to[0] == 16D;
        };
    }

    private static double[] faceUv(String face, double[] from, double[] to)
    {
        double x1 = from[0], y1 = from[1], z1 = from[2];
        double x2 = to[0], y2 = to[1], z2 = to[2];

        return switch (face)
        {
            case "down" -> new double[] {x1, 16D - z2, x2, 16D - z1};
            case "up" -> new double[] {x1, z1, x2, z2};
            case "north" -> new double[] {x1, 16D - y2, x2, 16D - y1};
            case "south" -> new double[] {16D - x2, 16D - y2, 16D - x1, 16D - y1};
            case "west" -> new double[] {z1, 16D - y2, z2, 16D - y1};
            default -> new double[] {16D - z2, 16D - y2, 16D - z1, 16D - y1};
        };
    }

    private static boolean isUsableTexture(String texture)
    {
        return texture != null && !texture.isEmpty() && !isAirId(texture);
    }

    private static boolean isAirId(String id)
    {
        return "air".equals(id) || "minecraft:air".equals(id)
            || "minecraft:block/air".equals(id) || "minecraft:textures/block/air.png".equals(id);
    }

    /** Resolves a block's actual face sprite id (e.g. {@code minecraft:block/oak_planks}). */
    private static String resolveBlockTexture(String blockId, net.minecraft.util.math.Direction side)
    {
        if (blockId == null || blockId.isEmpty())
        {
            return null;
        }

        try
        {
            Identifier id = Identifier.tryParse(blockId);

            if (id == null)
            {
                return null;
            }

            net.minecraft.block.Block block = net.minecraft.registry.Registries.BLOCK.get(id);

            if (block == null || block == net.minecraft.block.Blocks.AIR
                || block instanceof mchorse.mappet.blocks.BlockCustom)
            {
                return null;
            }

            mchorse.mappet.client.renders.block.FacadeBakedModel.FaceTexture faceTexture =
                mchorse.mappet.client.renders.block.FacadeBakedModel.resolveFaceTexture(
                    block.getDefaultState(), side, net.minecraft.util.math.random.Random.create(42L));

            if (faceTexture != null && faceTexture.sprite() != null
                && faceTexture.sprite().getContents() != null
                && faceTexture.sprite().getContents().getId() != null)
            {
                return faceTexture.sprite().getContents().getId().toString();
            }
        }
        catch (Exception ignored)
        {
        }

        return null;
    }

    /** Converts a resourcepack texture identifier to the model texture reference format. */
    private static String modelTexture(String value)
    {
        if (value == null || value.isEmpty())
        {
            return "minecraft:block/stone";
        }

        String namespace = "minecraft";
        String path = value;
        int colon = value.indexOf(':');

        if (colon >= 0)
        {
            namespace = value.substring(0, colon);
            path = value.substring(colon + 1);
        }

        if (path.startsWith("textures/"))
        {
            path = path.substring("textures/".length());
        }

        if (path.endsWith(".png"))
        {
            path = path.substring(0, path.length() - 4);
        }

        return namespace + ":" + path;
    }

    /**
     * Returns the texture identifier used in baked models for a config file.
     * Vanilla only stitches resolution/minecraft textures located under
     * {@code textures/block} (directory atlas sources are namespace-agnostic),
     * so config images are exposed below that folder with the {@code mp/} prefix.
     */
    public static String modelTextureReference(String textureId)
    {
        String value = modelTexture(textureId);

        if (value.startsWith(MODEL_NS + ":") && !value.startsWith(MODEL_NS + ":block/mp/"))
        {
            String path = value.substring((MODEL_NS + ":").length());

            if (!path.startsWith("models/") && !path.startsWith("blockbuster/") && !path.startsWith("chameleon/"))
            {
                path = "models/" + path;
            }

            value = MODEL_NS + ":block/mp/" + path;
        }

        return value;
    }

    private File modelFile(String model)
    {
        String path = model.trim().replace('\\', '/');

        if (path.startsWith("/") || path.contains(".."))
        {
            return null;
        }

        if (!path.endsWith(".json"))
        {
            path += ".json";
        }

        try
        {
            File file = new File(this.modelsDir, path);

            if (file.getCanonicalPath().startsWith(this.modelsDir.getCanonicalPath()))
            {
                return file;
            }
        }
        catch (IOException ignored)
        {
        }

        return null;
    }

    private File textureFile(String relative)
    {
        if (relative == null || relative.contains(".."))
        {
            return null;
        }

        if (relative.startsWith("models/"))
        {
            return new File(this.modelsDir, relative.substring("models/".length()));
        }

        if (relative.startsWith("blockbuster/"))
        {
            return new File(new File(new File(this.configRoot, "blockbuster"), "models"),
                relative.substring("blockbuster/".length()));
        }

        if (relative.startsWith("chameleon/"))
        {
            return new File(new File(new File(this.configRoot, "chameleon"), "models"),
                relative.substring("chameleon/".length()));
        }

        return null;
    }

    @Override
    public void findResources(ResourceType type, String namespace, String prefix, ResultConsumer consumer)
    {
        if (type != ResourceType.CLIENT_RESOURCES)
        {
            return;
        }

        if (BLOCK_NS.equals(namespace) && Mappet.customBlocks != null)
        {
            for (String registryId : Mappet.customBlocks.getRegisteredRegistryIds())
            {
                List<String> paths = new ArrayList<String>();

                paths.add("blockstates/custom/" + registryId + ".json");
                paths.add("models/block/custom/" + registryId + ".json");
                paths.add("models/item/custom/" + registryId + ".json");

                CustomBlockData data = CustomContentHelper.getBlockByRegistryId(registryId);

                if (data != null && (data.model == null || data.model.isEmpty()))
                {
                    CustomBlockForm form = CustomBlockForm.byName(data.form);

                    if (form == CustomBlockForm.STAIRS)
                    {
                        String[] suffixes = {"_top", "_inner_left", "_inner_right", "_outer_left", "_outer_right",
                            "_top_inner_left", "_top_inner_right", "_top_outer_left", "_top_outer_right"};

                        for (String suffix : suffixes)
                        {
                            paths.add("models/block/custom/" + registryId + suffix + ".json");
                        }
                    }
                    else if (form.usesConnections())
                    {
                        paths.add("models/block/custom/" + registryId + "_post.json");
                        paths.add("models/block/custom/" + registryId + "_side.json");
                        paths.add("models/block/custom/" + registryId + "_inventory.json");
                    }
                }

                for (String path : paths)
                {
                    if (path.startsWith(prefix))
                    {
                        Identifier resourceId = new Identifier(BLOCK_NS, path);
                        InputSupplier<InputStream> supplier = this.open(type, resourceId);

                        if (supplier != null)
                        {
                            consumer.accept(resourceId, supplier);
                        }
                    }
                }
            }

            return;
        }

        if (!MODEL_NS.equals(namespace))
        {
            return;
        }

        String texturePrefix = modelTexturePrefix(prefix);
        Set<String> seen = new HashSet<String>();

        this.collectTextureFiles(this.modelsDir, "models/", MODEL_TEXTURE_PREFIX, texturePrefix, consumer, seen);
        this.collectTextureFiles(new File(new File(this.configRoot, "blockbuster"), "models"), "blockbuster/",
            MODEL_TEXTURE_PREFIX, texturePrefix, consumer, seen);
        this.collectTextureFiles(new File(new File(this.configRoot, "chameleon"), "models"), "chameleon/",
            MODEL_TEXTURE_PREFIX, texturePrefix, consumer, seen);
    }

    private static String modelTexturePrefix(String prefix)
    {
        if (prefix == null || prefix.isEmpty())
        {
            return "textures/";
        }

        if (prefix.equals("textures") || prefix.startsWith("textures/"))
        {
            return prefix;
        }

        return "textures/" + prefix;
    }

    private void collectTextureFiles(File folder, String idPrefix, String resourceRoot, String prefix,
        ResultConsumer consumer, Set<String> seen)
    {
        if (folder == null || !folder.isDirectory())
        {
            return;
        }

        try
        {
            Files.walk(folder.toPath()).filter(Files::isRegularFile)
                .filter(path -> path.toString().toLowerCase().endsWith(".png"))
                .forEach(path -> {
                    String relative = folder.toPath().relativize(path).toString().replace('\\', '/');
                    String resourcePath = resourceRoot + idPrefix + relative;

                    if (!resourcePath.startsWith(prefix))
                    {
                        return;
                    }

                    try
                    {
                        Identifier resourceId = new Identifier(MODEL_NS, resourcePath);

                        if (seen.add(resourceId.toString()))
                        {
                            consumer.accept(resourceId, () -> Files.newInputStream(path));
                        }
                    }
                    catch (Exception ignored)
                    {
                    }
                });
        }
        catch (IOException ignored)
        {
        }
    }

    @Override
    public Set<String> getNamespaces(ResourceType type)
    {
        if (type != ResourceType.CLIENT_RESOURCES)
        {
            return Collections.emptySet();
        }

        Set<String> namespaces = new HashSet<String>();

        namespaces.add(BLOCK_NS);
        namespaces.add(MODEL_NS);

        return namespaces;
    }

    @Override
    public <T> T parseMetadata(ResourceMetadataReader<T> reader)
    {
        return null;
    }

    @Override
    public String getName()
    {
        return "Mappet custom blocks";
    }

    @Override
    public boolean isAlwaysStable()
    {
        return true;
    }

    @Override
    public void close()
    {}
}
