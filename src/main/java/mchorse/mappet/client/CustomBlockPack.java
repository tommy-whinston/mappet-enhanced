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
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.api.items.ItemStateDefinition;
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
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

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
    private static final String[] MODEL_SUFFIXES = buildModelSuffixes();

    private static String[] buildModelSuffixes()
    {
        java.util.Set<String> set = new java.util.LinkedHashSet<String>();

        set.add("_top_inner_left");
        set.add("_top_inner_right");
        set.add("_top_outer_left");
        set.add("_top_outer_right");

        for (String side : new String[] {"north", "east", "south", "west"})
        {
            set.add("_side_tall_" + side);
            set.add("_noside_" + side);
            set.add("_side_" + side);
        }

        set.add("_left_open_top");
        set.add("_right_open_top");
        set.add("_left_top");
        set.add("_right_top");
        set.add("_left_open");
        set.add("_right_open");
        set.add("_wall_open");
        set.add("_outer_left");
        set.add("_outer_right");
        set.add("_inner_left");
        set.add("_inner_right");
        set.add("_inventory");
        set.add("_side_tall");
        set.add("_double");
        set.add("_pressed");
        set.add("_inner");
        set.add("_outer");
        set.add("_post");
        set.add("_side");
        set.add("_wall");
        set.add("_left");
        set.add("_right");
        set.add("_open");
        set.add("_top");

        String[] suffixes = set.toArray(new String[0]);

        java.util.Arrays.sort(suffixes, (a, b) -> Integer.compare(b.length(), a.length()));

        return suffixes;
    }

    private static final Map<String, File> CONFIG_TEXTURE_FILES = new ConcurrentHashMap<String, File>();

    private static volatile boolean unresolvedBlockMaterials;
    private static volatile boolean materialRetryScheduled;

    private record TextureEntry(String relative, String resourcePath, Identifier id, java.nio.file.Path path) {}

    private final File modelsDir;
    private final File configRoot;
    private List<TextureEntry> textureEntries;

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

        File itemModelsDir = modelsDir.getParentFile() == null ? null : new File(modelsDir.getParentFile(), "items");

        if (itemModelsDir != null)
        {
            itemModelsDir.mkdirs();
        }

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

        if (CustomContentHelper.resourceNamespace().equals(namespace))
        {
            if (CustomContentHelper.usesLegacyIds())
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
                    String[] parsed = this.parseCustomModelPath(path, "models/block/custom/");

                    if (parsed != null)
                    {
                        return this.blockModel(parsed[0], parsed[1]);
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

                if (path.startsWith("models/item/custom_item/") && path.endsWith(".json"))
                {
                    String registryId = this.parseRegisteredItemId(path, "models/item/custom_item/", ".json");

                    if (registryId != null)
                    {
                        return () -> this.jsonStream(this.customItemModelJson(registryId, -1));
                    }
                }

                if (path.startsWith("models/item/custom_item_state/") && path.endsWith(".json"))
                {
                    String rest = path.substring("models/item/custom_item_state/".length(), path.length() - ".json".length());
                    int slash = rest.lastIndexOf('/');

                    if (slash > 0 && Mappet.customItems != null)
                    {
                        String registryId = rest.substring(0, slash);
                        String index = rest.substring(slash + 1);

                        if (registryId.indexOf('/') < 0 && registryId.indexOf("..") < 0
                            && Mappet.customItems.isRegistered(registryId))
                        {
                            try
                            {
                                int stateIndex = Integer.parseInt(index);

                                return () -> this.jsonStream(this.customItemModelJson(registryId, stateIndex));
                            }
                            catch (Exception ignored)
                            {
                            }
                        }
                    }
                }
            }
            else
            {
                InputSupplier<InputStream> configured = this.openConfiguredResources(path);

                if (configured != null)
                {
                    return configured;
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

    private String parseRegisteredItemId(String path, String prefix, String suffix)
    {
        String registryId = path.substring(prefix.length(), path.length() - suffix.length());

        if (registryId.isEmpty() || registryId.contains("/") || registryId.contains(".."))
        {
            return null;
        }

        return Mappet.customItems != null && Mappet.customItems.isRegistered(registryId) ? registryId : null;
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

    /** Serves generated resources in the configured ID namespace (without custom/ path prefixes). */
    private InputSupplier<InputStream> openConfiguredResources(String path)
    {
        if (path.startsWith("blockstates/") && path.endsWith(".json") && path.indexOf('/', "blockstates/".length()) < 0)
        {
            String registryId = this.parseRegisteredId(path, "blockstates/", ".json");

            if (registryId != null)
            {
                return () -> this.jsonStream(this.blockstateJson(registryId));
            }
        }

        if (path.startsWith("models/block/") && path.endsWith(".json"))
        {
            String[] parsed = this.parseCustomModelPath(path, "models/block/");

            if (parsed != null)
            {
                return this.blockModel(parsed[0], parsed[1]);
            }
        }

        if (path.startsWith("models/item/") && path.endsWith(".json"))
        {
            String rest = path.substring("models/item/".length(), path.length() - ".json".length());
            int slash = rest.indexOf('/');

            if (slash > 0)
            {
                String itemPath = rest.substring(0, slash);
                String state = rest.substring(slash + 1);

                if (state.startsWith("state_"))
                {
                    String registryId = this.findItemRegistryIdByPath(itemPath);

                    if (registryId != null)
                    {
                        try
                        {
                            int stateIndex = Integer.parseInt(state.substring("state_".length()));

                            if (stateIndex >= 0)
                            {
                                return () -> this.jsonStream(this.customItemModelJson(registryId, stateIndex));
                            }
                        }
                        catch (Exception ignored)
                        {
                        }
                    }
                }

                return null;
            }

            if (Mappet.customBlocks != null && Mappet.customBlocks.isRegistered(rest))
            {
                return () -> this.jsonStream(this.itemModelJson(rest));
            }

            String itemRegistryId = this.findItemRegistryIdByPath(rest);

            if (itemRegistryId != null)
            {
                return () -> this.jsonStream(this.customItemModelJson(itemRegistryId, -1));
            }
        }

        return null;
    }

    private String findItemRegistryIdByPath(String itemPath)
    {
        if (Mappet.customItems == null || itemPath == null || itemPath.contains(".."))
        {
            return null;
        }

        for (String registryId : Mappet.customItems.getRegisteredRegistryIds())
        {
            if (CustomContentHelper.customItemPath(registryId).equals(itemPath))
            {
                return registryId;
            }
        }

        return null;
    }

    /** Parses {@code <prefix><id><suffix>.json} into registry id and model suffix. */
    private String[] parseCustomModelPath(String path, String prefix)
    {
        String rest = path.substring(prefix.length(), path.length() - ".json".length());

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

    private static boolean isMeshModel(String model)
    {
        File file = resolveModelFile(model, false);

        return file != null && file.isFile()
            && mchorse.mappet.client.renders.block.ConfigMeshParser.isMeshKind(
                mchorse.mappet.client.renders.block.ConfigMeshParser.detect(file));
    }

    private JsonObject blockstateJson(String registryId)
    {
        CustomBlockData data = CustomContentHelper.getBlockByRegistryId(registryId);
        CustomBlockForm form = data == null ? CustomBlockForm.FULL : CustomBlockForm.byName(data.form);
        boolean customModel = data != null && data.model != null && !data.model.isEmpty();
        boolean meshModel = customModel && isMeshModel(data.model);
        BlockCustom block = Mappet.customBlocks == null ? null : Mappet.customBlocks.getBlockInstance(registryId);

        if (!customModel && form.usesConnections())
        {
            boolean connected = block != null && block.getStateManager().getProperty("north") != null;

            return this.multipartBlockstate(registryId, form, connected);
        }

        JsonObject root = new JsonObject();
        JsonObject variants = new JsonObject();
        List<String> keys = new ArrayList<String>();
        String base = CustomContentHelper.blockModelId(registryId);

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

            switch (form)
            {
                case STAIRS:
                    if (customModel)
                    {
                        /* MCreator custom model convention: model faces east. */
                        this.putStairsVariant(variant, base, key, true);

                        if (meshModel)
                        {
                            /* Mesh models already bake the variant rotation; UV locking is unsupported for them. */
                            variant.remove("uvlock");
                        }
                    }
                    else
                    {
                        /* Generated stairs models are authored in the default
                           state orientation (facing north, bottom). */
                        boolean top = key.contains("half=top");
                        String suffix = "";
                        String shape = "";

                        if (key.contains("shape=inner_left"))
                        {
                            shape = "_inner_left";
                        }
                        else if (key.contains("shape=inner_right"))
                        {
                            shape = "_inner_right";
                        }
                        else if (key.contains("shape=outer_left"))
                        {
                            shape = "_outer_left";
                        }
                        else if (key.contains("shape=outer_right"))
                        {
                            shape = "_outer_right";
                        }

                        if (top)
                        {
                            suffix = "_top" + shape;
                        }
                        else
                        {
                            suffix = shape;
                        }

                        int y = facingDegrees(key);

                        variant.addProperty("model", base + suffix);

                        if (y != 0)
                        {
                            variant.addProperty("y", y);
                            variant.addProperty("uvlock", true);
                        }
                    }
                    break;

                case SLAB:
                    variant.addProperty("model", base);

                    if (customModel)
                    {
                        if (key.contains("type=top"))
                        {
                            variant.addProperty("x", 180);
                        }
                    }
                    else if (key.contains("type=top"))
                    {
                        variant.addProperty("model", base + "_top");
                    }
                    else if (key.contains("type=double"))
                    {
                        variant.addProperty("model", base + "_double");
                    }
                    break;

                case DOOR:
                    boolean doorUpper = key.contains("half=upper");

                    if (customModel)
                    {
                        /* MCreator custom model convention: panel on the west
                           edge, vanilla door blockstate rotations. */
                        variant.addProperty("model", base + (doorUpper ? "_top" : ""));

                        int doorY = (facingDegrees(key) + 270) % 360;

                        if (key.contains("open=true"))
                        {
                            doorY = (doorY + (key.contains("hinge=right") ? 270 : 90)) % 360;
                        }

                        if (doorY != 0)
                        {
                            variant.addProperty("y", doorY);
                        }
                    }
                    else
                    {
                        boolean right = key.contains("hinge=right");
                        boolean open = key.contains("open=true");
                        String suffix = right ? "_right" : "_left";

                        if (open)
                        {
                            suffix += "_open";
                        }

                        if (doorUpper)
                        {
                            suffix += "_top";
                        }

                        variant.addProperty("model", base + suffix);

                        int y = facingDegrees(key);

                        if (y != 0)
                        {
                            variant.addProperty("y", y);
                        }
                    }
                    break;

                case TRAPDOOR:
                    variant.addProperty("model", base);

                    boolean trapdoorTop = key.contains("half=top");
                    boolean trapdoorOpen = key.contains("open=true");
                    int trapdoorYaw = facingDegrees(key);

                    if (customModel)
                    {
                        if (trapdoorOpen)
                        {
                            variant.addProperty("x", 90);
                        }
                        else if (trapdoorTop)
                        {
                            variant.addProperty("x", 180);
                        }

                        if (trapdoorYaw != 0)
                        {
                            variant.addProperty("y", trapdoorYaw);
                        }
                    }
                    else if (trapdoorOpen)
                    {
                        variant.addProperty("model", base + "_open");

                        /* MCreator trapdoor states: the open model is hinged at
                           the south edge; a top-half open trapdoor is flipped
                           upside down and faces the opposite way. */
                        if (trapdoorTop)
                        {
                            variant.addProperty("x", 180);
                            trapdoorYaw = (trapdoorYaw + 180) % 360;
                        }

                        if (trapdoorYaw != 0)
                        {
                            variant.addProperty("y", trapdoorYaw);
                        }
                    }
                    else
                    {
                        if (trapdoorTop)
                        {
                            variant.addProperty("model", base + "_top");
                        }

                        /* Closed trapdoors also rotate with their facing
                           (MCreator trapdoor states do the same). */
                        if (trapdoorYaw != 0)
                        {
                            variant.addProperty("y", trapdoorYaw);
                        }
                    }
                    break;

                case FENCE_GATE:
                    if (!customModel)
                    {
                        /* Generated gate models are authored in the default
                           north-facing orientation. */
                        boolean open = key.contains("open=true");
                        boolean inWall = key.contains("in_wall=true");
                        String suffix = open ? (inWall ? "_wall_open" : "_open") : (inWall ? "_wall" : "");

                        variant.addProperty("model", base + suffix);

                        int gateY = facingDegrees(key);

                        if (gateY != 0)
                        {
                            variant.addProperty("y", gateY);
                        }

                        variant.addProperty("uvlock", true);
                    }
                    else
                    {
                        /* MCreator custom model convention: vanilla gate states. */
                        variant.addProperty("model", base);

                        int gateY = (facingDegrees(key) + 180) % 360;

                        if (gateY != 0)
                        {
                            variant.addProperty("y", gateY);
                        }

                        if (!meshModel)
                        {
                            variant.addProperty("uvlock", true);
                        }
                    }
                    break;

                case END_ROD:
                    variant.addProperty("model", base);

                    if (key.contains("facing=down"))
                    {
                        variant.addProperty("x", 180);
                    }
                    else if (key.contains("facing=east"))
                    {
                        variant.addProperty("x", 90);
                        variant.addProperty("y", 90);
                    }
                    else if (key.contains("facing=north"))
                    {
                        variant.addProperty("x", 90);
                    }
                    else if (key.contains("facing=south"))
                    {
                        variant.addProperty("x", 90);
                        variant.addProperty("y", 180);
                    }
                    else if (key.contains("facing=west"))
                    {
                        variant.addProperty("x", 90);
                        variant.addProperty("y", 270);
                    }
                    break;

                case PRESSURE_PLATE:
                    variant.addProperty("model",
                        !customModel && key.contains("powered=true") ? base + "_pressed" : base);
                    break;

                case BUTTON:
                    variant.addProperty("model",
                        !customModel && key.contains("powered=true") ? base + "_pressed" : base);

                    int buttonFacing = facingDegrees(key);
                    int buttonX = 0;
                    int buttonY = buttonFacing;

                    if (key.contains("face=ceiling"))
                    {
                        buttonX = 180;
                        buttonY = (buttonFacing + 180) % 360;
                    }
                    else if (key.contains("face=wall"))
                    {
                        buttonX = 90;

                        if (!meshModel)
                        {
                            variant.addProperty("uvlock", true);
                        }
                    }

                    if (buttonX != 0)
                    {
                        variant.addProperty("x", buttonX);
                    }

                    if (buttonY != 0)
                    {
                        variant.addProperty("y", buttonY);
                    }
                    break;

                case FULL:
                    variant.addProperty("model", base);
                    this.applyLegacyRotation(variant, key);
                    break;

                default:
                    variant.addProperty("model", base);
                    break;
            }

            variants.add(key, variant);
        }

        root.add("variants", variants);

        return root;
    }

    /** Writes a vanilla-style stairs model rotation for the given state key. */
    private void putStairsVariant(JsonObject variant, String model, String key, boolean customModel)
    {
        boolean top = key.contains("half=top");
        int baseY = (facingDegrees(key) + 270) % 360;
        int y;

        if (customModel)
        {
            y = baseY;
        }
        else
        {
            boolean left = key.contains("shape=inner_left") || key.contains("shape=outer_left");
            boolean right = key.contains("shape=inner_right") || key.contains("shape=outer_right");

            if (!top && left)
            {
                y = (baseY + 270) % 360;
            }
            else if (top && right)
            {
                y = (baseY + 90) % 360;
            }
            else
            {
                y = baseY;
            }
        }

        variant.addProperty("model", model);

        if (top)
        {
            variant.addProperty("x", 180);
        }

        if (y != 0)
        {
            variant.addProperty("y", y);
        }

        if (top || y != 0)
        {
            variant.addProperty("uvlock", true);
        }
    }

    private JsonObject multipartBlockstate(String registryId, CustomBlockForm form, boolean connected)
    {
        JsonObject root = new JsonObject();
        JsonArray multipart = new JsonArray();
        String base = CustomContentHelper.blockModelId(registryId);
        String[] sides = {"north", "east", "south", "west"};

        if (form == CustomBlockForm.WALL)
        {
            JsonObject post = new JsonObject();
            JsonObject when = new JsonObject();
            JsonObject apply = new JsonObject();

            when.addProperty("up", "true");
            apply.addProperty("model", base + "_post");
            post.add("when", when);
            post.add("apply", apply);
            multipart.add(post);
        }
        else
        {
            JsonObject post = new JsonObject();
            JsonObject apply = new JsonObject();

            apply.addProperty("model", base + "_post");
            post.add("apply", apply);
            multipart.add(post);
        }

        if (connected)
        {
            for (String side : sides)
            {
                if (form == CustomBlockForm.WALL)
                {
                    multipart.add(this.multipartSide(base + "_side_" + side, side, "low"));
                    multipart.add(this.multipartSide(base + "_side_tall_" + side, side, "tall"));
                }
                else if (form == CustomBlockForm.PANE)
                {
                    /* Vanilla glass pane layout: a side arm when connected and
                       a single face when not connected. */
                    multipart.add(this.multipartSide(base + "_side_" + side, side, "true"));
                    multipart.add(this.multipartSide(base + "_noside_" + side, side, "false"));
                }
                else
                {
                    multipart.add(this.multipartSide(base + "_side_" + side, side, "true"));
                }
            }
        }

        root.add("multipart", multipart);

        return root;
    }

    private JsonObject multipartSide(String model, String side, String value)
    {
        JsonObject part = new JsonObject();
        JsonObject when = new JsonObject();
        JsonObject apply = new JsonObject();

        when.addProperty(side, value);
        part.add("when", when);
        apply.addProperty("model", model);
        part.add("apply", apply);

        return part;
    }

    /** Vanilla horizontal facing rotation: north 0, east 90, south 180, west 270. */
    private static int facingDegrees(String key)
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
        /* MCreator full block rotation blockstates. */
        if (key.contains("facing=east"))
        {
            int x = facePitch(key, 90);

            if (x != 0)
            {
                variant.addProperty("x", x);
            }

            variant.addProperty("y", faceYaw(key, 90));
            return;
        }

        if (key.contains("facing=south"))
        {
            int x = facePitch(key, 180);

            if (x != 0)
            {
                variant.addProperty("x", x);
            }

            int y = faceYaw(key, 180);

            if (y != 0)
            {
                variant.addProperty("y", y);
            }

            return;
        }

        if (key.contains("facing=west"))
        {
            int x = facePitch(key, 270);

            if (x != 0)
            {
                variant.addProperty("x", x);
            }

            int y = faceYaw(key, 270);

            if (y != 0)
            {
                variant.addProperty("y", y);
            }

            return;
        }

        if (key.contains("facing=up"))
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
        else if (key.contains("face=wall"))
        {
            variant.addProperty("x", 90);
        }
        else if (key.contains("face=ceiling"))
        {
            variant.addProperty("x", 180);
            variant.addProperty("y", 180);
        }
    }

    private static int facePitch(String key, int yaw)
    {
        if (key.contains("face=wall"))
        {
            return 90;
        }

        if (key.contains("face=ceiling"))
        {
            return 180;
        }

        return 0;
    }

    private static int faceYaw(String key, int yaw)
    {
        return key.contains("face=ceiling") ? (yaw + 180) % 360 : yaw;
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
        CustomBlockForm form = data == null ? CustomBlockForm.FULL : CustomBlockForm.byName(data.form);
        boolean customModel = data != null && data.model != null && !data.model.isEmpty();
        boolean flatSprite = data != null && !customModel && (form.isPane() || form.isPlant());

        if (data != null && isUsableTexture(data.itemTexture))
        {
            JsonObject textures = new JsonObject();

            root.addProperty("parent", "minecraft:item/generated");
            textures.addProperty("layer0", modelTextureReference(data.itemTexture));
            root.add("textures", textures);

            /* MCreator txblock item templates mark generated item sprites
               translucent for these bases. */
            if (form.isDoor() || form.isPane() || form.isFence() || form.isWall()
                || form.isFenceGate() || form.isButton() || form.isPressurePlate())
            {
                root.addProperty("render_type", "translucent");
            }
        }
        else if (data != null && !customModel && form.isDoor())
        {
            return this.doorItemModel(data);
        }
        else if (flatSprite)
        {
            /* MCreator pane item template: flat generated sprite using
               the block's main texture, rendered with the block layer. */
            JsonObject textures = new JsonObject();
            String ref = this.itemTextureReference(data);

            root.addProperty("parent", "minecraft:item/generated");
            textures.addProperty("layer0", ref == null ? "mappet:block/facade" : ref);
            root.add("textures", textures);
            root.addProperty("render_type",
                mchorse.mappet.MappetClient.customBlockRenderLayerKey(data)
                    .toLowerCase(java.util.Locale.ROOT));
        }
        else
        {
            String parent = CustomContentHelper.blockModelId(registryId);

            if (!customModel && form.isDoor())
            {
                /* Default door model (facing north, left hinge, closed). */
                parent += "_left";
            }
            else if (!customModel && (form.usesConnections() || form.isButton()))
            {
                parent += "_inventory";
            }

            root.addProperty("parent", parent);

            /* MCreator block_item.json.ftl third-person display for bases using
               the regular block item template. */
            if (!customModel && usesBlockItemDisplay(form))
            {
                JsonObject display = new JsonObject();

                display.add("thirdperson", displayTransform(10, -45, 170, 0, 1.5, -2.75, 0.375));
                root.add("display", display);
            }
        }

        return root;
    }

    /**
     * Generated door item model: both halves stacked into a two-block-tall
     * door standing upright in the inventory, with each half using its own
     * face textures (same as the in-world door models).
     */
    private JsonObject doorItemModel(CustomBlockData data)
    {
        ResolvedFaceRefs lower = resolveFaceRefs(data, false);
        ResolvedFaceRefs upper = resolveFaceRefs(data, true);
        boolean any = false;

        for (Direction side : Direction.values())
        {
            any |= lower.refs[side.getId()] != null || upper.refs[side.getId()] != null;
        }

        if (!any)
        {
            for (Direction side : Direction.values())
            {
                lower.refs[side.getId()] = "mappet:block/facade";
                upper.refs[side.getId()] = "mappet:block/facade";
            }
        }

        JsonObject root = new JsonObject();
        JsonObject textures = new JsonObject();
        String particle = isUsableTexture(data.particleTexture)
            ? modelTextureReference(data.particleTexture) : lower.fallback;

        root.addProperty("parent", "minecraft:block/block");
        textures.addProperty("particle", particle);

        for (Direction side : Direction.values())
        {
            if (lower.refs[side.getId()] != null)
            {
                textures.addProperty("lower_" + side.getName(), lower.refs[side.getId()]);
            }

            if (upper.refs[side.getId()] != null)
            {
                textures.addProperty("upper_" + side.getName(), upper.refs[side.getId()]);
            }
        }

        JsonArray elements = new JsonArray();

        /* Centred around the 8,8,8 model pivot: the two halves span y -8..24
           and the panel sits on the model's centre line. */
        this.addDoorItemBox(elements, lower.refs, -8D, 8D, "lower");
        this.addDoorItemBox(elements, upper.refs, 8D, 24D, "upper");

        JsonObject display = new JsonObject();

        display.add("gui", displayTransform(20, 20, 0, 0, 0, 0, 0.45));
        display.add("ground", displayTransform(90, 0, 0, 0, 3, 0, 0.25));
        display.add("fixed", displayTransform(0, 0, 0, 0, 0, 0, 0.4));
        display.add("thirdperson_righthand", displayTransform(75, 45, 0, 0, 2.5, 0, 0.375));
        display.add("firstperson_righthand", displayTransform(0, 45, 0, 0, 0, 0, 0.4));
        display.add("firstperson_lefthand", displayTransform(0, 225, 0, 0, 0, 0, 0.4));

        root.add("textures", textures);
        root.add("elements", elements);
        root.add("display", display);

        return root;
    }

    private void addDoorItemBox(JsonArray elements, String[] refs, double fromY, double toY, String prefix)
    {
        /* UVs match the block model panel (facing north, left hinge, closed). */
        double[] uvFrom = {0D, 0D, 13D};
        double[] uvTo = {16D, 16D, 16D};
        double[] from = {0D, fromY, 6.5D};
        double[] to = {16D, toY, 9.5D};
        JsonObject faces = new JsonObject();

        for (String faceName : new String[] {"down", "up", "north", "south", "west", "east"})
        {
            Direction side = faceDirection(faceName);
            String ref = refs[side.getId()];

            if (ref == null)
            {
                continue;
            }

            JsonObject face = new JsonObject();
            JsonArray uv = new JsonArray();
            double[] uvValues = faceUv(faceName, uvFrom, uvTo);

            for (double value : uvValues)
            {
                addNumber(uv, value);
            }

            face.add("uv", uv);
            face.addProperty("texture", "#" + prefix + "_" + faceName);
            face.addProperty("tintindex", 6 + side.getId());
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
            addNumber(fromArray, from[i]);
            addNumber(toArray, to[i]);
        }

        element.add("from", fromArray);
        element.add("to", toArray);
        element.add("faces", faces);
        elements.add(element);
    }

    /** Item model JSON for a custom item and optional visual state index. */
    private JsonObject customItemModelJson(String registryId, int stateIndex)
    {
        CustomItemData data = CustomContentHelper.getItemByRegistryId(registryId);

        if (data == null)
        {
            JsonObject fallback = new JsonObject();
            JsonObject textures = new JsonObject();

            fallback.addProperty("parent", "minecraft:item/generated");
            textures.addProperty("layer0", "minecraft:item/paper");
            fallback.add("textures", textures);

            return fallback;
        }

        ItemStateDefinition state = stateIndex >= 0 && stateIndex < data.stateDefinitions.size()
            ? data.stateDefinitions.get(stateIndex) : null;
        String texture = state != null && isUsableTexture(state.texture) ? state.texture : data.texture;
        String modelType = state != null && state.modelType != null && !state.modelType.isEmpty()
            ? CustomItemData.normalizeModelType(state.modelType)
            : CustomItemData.normalizeModelType(data.modelType);
        String model = state != null && state.model != null && !state.model.isEmpty() ? state.model : data.model;

        if (modelType.equals("custom") && model != null && !model.isEmpty())
        {
            JsonObject loaded = this.loadCustomItemModel(model);

            if (loaded != null)
            {
                JsonObject built = this.buildCustomItemModel(loaded, texture);

                if (built != null)
                {
                    return built;
                }
            }
        }

        JsonObject root = new JsonObject();
        JsonObject textures = new JsonObject();

        root.addProperty("parent", "tool".equals(modelType) ? "minecraft:item/handheld" : "minecraft:item/generated");
        textures.addProperty("layer0", modelTextureReference(isUsableTexture(texture) ? texture : CustomItemData.DEFAULT_TEXTURE));
        root.add("textures", textures);

        return root;
    }

    /**
     * Converts a config JSON model with elements into an item model using the
     * item's selected texture on every face and vanilla block-item display
     * transforms.
     */
    private JsonObject buildCustomItemModel(JsonObject model, String texture)
    {
        try
        {
            JsonArray elements = this.findCustomModelElements(model, new HashSet<String>(), 0);

            if (elements == null || elements.size() == 0)
            {
                return null;
            }

            String ref = modelTextureReference(isUsableTexture(texture) ? texture : CustomItemData.DEFAULT_TEXTURE);
            JsonArray patched = new JsonArray();

            for (JsonElement rawElement : elements)
            {
                if (!rawElement.isJsonObject())
                {
                    continue;
                }

                JsonObject element = rawElement.getAsJsonObject().deepCopy();
                JsonElement rawFaces = element.get("faces");

                if (rawFaces != null && rawFaces.isJsonObject())
                {
                    JsonObject faces = new JsonObject();

                    for (java.util.Map.Entry<String, JsonElement> entry : rawFaces.getAsJsonObject().entrySet())
                    {
                        if (!entry.getValue().isJsonObject())
                        {
                            continue;
                        }

                        JsonObject face = entry.getValue().getAsJsonObject().deepCopy();

                        face.addProperty("texture", "#mappet_item");
                        faces.add(entry.getKey(), face);
                    }

                    element.add("faces", faces);
                }

                patched.add(element);
            }

            if (patched.size() == 0)
            {
                return null;
            }

            JsonObject root = new JsonObject();
            JsonObject textures = new JsonObject();
            JsonElement display = model.get("display");

            root.addProperty("parent", "minecraft:block/block");
            textures.addProperty("mappet_item", ref);
            textures.addProperty("particle", ref);
            root.add("textures", textures);
            root.add("elements", patched);

            if (display != null && display.isJsonObject())
            {
                root.add("display", display.deepCopy());
            }

            return root;
        }
        catch (Exception ignored)
        {
            return null;
        }
    }

    private JsonObject loadCustomItemModel(String model)
    {
        try
        {
            File file = resolveModelFile(model, true);

            if (file == null || !file.isFile())
            {
                return null;
            }

            String text = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            JsonElement parsed = new JsonParser().parse(text);

            return parsed != null && parsed.isJsonObject() ? parsed.getAsJsonObject() : null;
        }
        catch (Exception ignored)
        {
            return null;
        }
    }

    /** First usable side texture/block material, used for flat generated item sprites. */
    private String itemTextureReference(CustomBlockData data)
    {
        Direction[] order = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST,
            Direction.UP, Direction.DOWN};

        for (Direction side : order)
        {
            String texture = data.getTexture(side);

            if (isUsableTexture(texture))
            {
                return modelTextureReference(texture);
            }

            String block = data.getBlockMaterial(side);

            if (block != null && !block.isEmpty() && !isAirId(block))
            {
                String ref = resolveBlockTexture(block, data.getSourceFace(side));

                if (ref != null)
                {
                    return ref;
                }
            }
        }

        return null;
    }

    private static boolean usesBlockItemDisplay(CustomBlockForm form)
    {
        return switch (form)
        {
            case FULL, STAIRS, SLAB, LEAVES, TRAPDOOR, END_ROD -> true;
            default -> false;
        };
    }

    private static final class ResolvedFaceRefs
    {
        final String[] refs = new String[6];
        final boolean[] materialFaces = new boolean[6];
        String fallback = "mappet:block/facade";
    }

    /** Sprite references and particle texture for a block model in a mesh format. */
    public record ResolvedModelTextures(String[] faceRefs, String particleRef) {}

    /** Resolves the face sprites of a block (or a door upper half) for generated models. */
    public static ResolvedModelTextures resolveModelTextures(CustomBlockData data, boolean upperDoor)
    {
        ResolvedFaceRefs resolved = resolveFaceRefs(data, upperDoor);
        String particle = isUsableTexture(data.particleTexture)
            ? modelTextureReference(data.particleTexture) : resolved.fallback;

        return new ResolvedModelTextures(resolved.refs, particle);
    }

    /** Resolves the face sprites of a block (or a door upper half) for generated models. */
    private static ResolvedFaceRefs resolveFaceRefs(CustomBlockData data, boolean upperDoor)
    {
        ResolvedFaceRefs resolved = new ResolvedFaceRefs();
        String fallback = null;

        for (Direction side : Direction.values())
        {
            String texture = data.getTexture(side, upperDoor);
            String block = data.getBlockMaterial(side, upperDoor);
            String ref = null;

            if (isUsableTexture(texture))
            {
                ref = modelTextureReference(texture);
            }
            else if (block != null && !block.isEmpty() && !isAirId(block))
            {
                resolved.materialFaces[side.getId()] = true;
                ref = resolveBlockTexture(block, data.getSourceFace(side, upperDoor));

                if (ref == null)
                {
                    unresolvedBlockMaterials = true;
                }
            }

            resolved.refs[side.getId()] = ref;

            if (fallback == null && ref != null)
            {
                fallback = ref;
            }
        }

        if (fallback != null)
        {
            resolved.fallback = fallback;
        }

        for (Direction side : Direction.values())
        {
            if (resolved.refs[side.getId()] == null && resolved.materialFaces[side.getId()])
            {
                resolved.refs[side.getId()] = resolved.fallback;
            }
        }

        return resolved;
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
        boolean upperDoor = form.isDoor() && suffix.endsWith("_top");
        ResolvedFaceRefs faceRefs = resolveFaceRefs(data, upperDoor);
        String[] refs = faceRefs.refs;
        String fallback = faceRefs.fallback;
        String particleRef = isUsableTexture(data.particleTexture)
            ? modelTextureReference(data.particleTexture) : fallback;

        boolean customModelSuffix = suffix.isEmpty() || (form.isDoor() && "_top".equals(suffix));

        if (customModelSuffix && data.model != null && !data.model.isEmpty())
        {
            File file = this.modelFile(data.model);

            if (file != null && file.isFile())
            {
                JsonObject custom = this.customModelJson(file, refs, particleRef,
                    customModelDefaultYaw(form));

                if (custom != null)
                {
                    return () -> this.jsonStream(custom);
                }
            }
        }

        if (form == CustomBlockForm.PLANT)
        {
            JsonObject root = new JsonObject();
            boolean tinted = data.tintType != null && !"No tint".equals(data.tintType);
            root.addProperty("parent", tinted ? "minecraft:block/tinted_cross" : "minecraft:block/cross");
            JsonObject textures = new JsonObject();
            String crossRef = null;

            for (Direction side : new Direction[] {Direction.UP, Direction.NORTH, Direction.SOUTH,
                Direction.EAST, Direction.WEST, Direction.DOWN})
            {
                if (refs[side.getId()] != null)
                {
                    crossRef = refs[side.getId()];
                    break;
                }
            }

            textures.addProperty("cross", crossRef == null ? "mappet:block/facade" : crossRef);
            textures.addProperty("particle", particleRef);
            root.add("textures", textures);

            return () -> this.jsonStream(root);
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
        else if (form == CustomBlockForm.FENCE_GATE && suffix.isEmpty())
        {
            addFenceGateDisplay(root);
        }
        else if ("_inventory".equals(suffix) && form.usesConnections())
        {
            addInventoryDisplay(root);
        }
        else if (form.isPressurePlate() && suffix.isEmpty())
        {
            addPressurePlateDisplay(root);
        }

        if (elements.size() > 0)
        {
            root.add("elements", elements);
        }

        return () -> this.jsonStream(root);
    }

    /**
     * Rotation the blockstate applies to the block's default state. Custom
     * models follow the same vanilla/MCreator convention as the built-in
     * generated shapes, so face texture slots are remapped by this yaw to make
     * the default state's world faces match the editor's face buttons.
     */
    public static int customModelDefaultYaw(CustomBlockForm form)
    {
        return switch (form)
        {
            case STAIRS, DOOR -> 270;
            case FENCE_GATE -> 180;
            default -> 0;
        };
    }

    /**
     * Applies the block's face textures to a user supplied JSON model. Faces
     * are matched by their geometric direction (up/down/north/south/east/west)
     * so custom models use the same texture slots as generated shapes.
     */
    private JsonObject customModelJson(File file, String[] refs, String particleRef, int defaultYaw)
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

                    if (side == null || !entry.getValue().isJsonObject())
                    {
                        continue;
                    }

                    Direction slot = faceDirection(rotateFace(entry.getKey(), defaultYaw));

                    if (slot == null || refs[slot.getId()] == null)
                    {
                        continue;
                    }

                    JsonObject face = entry.getValue().getAsJsonObject().deepCopy();
                    face.addProperty("texture", "#mappet_" + slot.getName());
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

            if (id == null || CustomContentHelper.isGeneratedBlockModelId(id))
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

    /**
     * Vanilla block/stairs display transforms shifted by -90 degrees around Y.
     * Generated stairs models face north while vanilla stairs face east (a
     * 90 degree model yaw difference), so every Y angle is shifted by -90 to
     * keep the same GUI, held and item-frame orientation.
     */
    private static void addStairsDisplay(JsonObject root)
    {
        JsonObject display = new JsonObject();

        display.add("gui", displayTransform(30, 45, 0, 0, 0, 0, 0.625));
        display.add("ground", displayTransform(0, -90, 0, 0, 3, 0, 0.25));
        display.add("fixed", displayTransform(0, -90, 0, 0, 0, 0, 0.5));
        display.add("head", displayTransform(0, -180, 0, 0, 0, 0, 1));
        display.add("thirdperson_righthand", displayTransform(75, -45, 0, 0, 2.5, 0, 0.375));
        display.add("thirdperson_lefthand", displayTransform(75, 135, 0, 0, 2.5, 0, 0.375));
        display.add("firstperson_righthand", displayTransform(0, -45, 0, 0, 0, 0, 0.4));
        display.add("firstperson_lefthand", displayTransform(0, 135, 0, 0, 0, 0, 0.4));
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

    private static void addFenceGateDisplay(JsonObject root)
    {
        JsonObject display = new JsonObject();

        display.add("gui", displayTransform(30, 45, 0, 0, -1, 0, 0.8));
        display.add("head", displayTransform(0, 0, 0, 0, -3, -6, 1));
        root.add("display", display);
    }

    /** Vanilla block/thin_block display used by pressure plate and button items. */
    private static void addPressurePlateDisplay(JsonObject root)
    {
        JsonObject display = new JsonObject();

        display.add("thirdperson_righthand", displayTransform(75, 45, 0, 0, 2.5, 2, 0.375));
        display.add("firstperson_righthand", displayTransform(0, 45, 0, 0, 4.2, 0, 0.4));
        display.add("firstperson_lefthand", displayTransform(0, 225, 0, 0, 4.2, 0, 0.4));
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
        switch (form)
        {
            case STAIRS:
                this.addStairsElements(elements, data, suffix, refs);
                break;
            case SLAB:
                if ("_double".equals(suffix))
                {
                    this.addBox(elements, box(0, 0, 0, 16, 16, 16), data, refs);
                }
                else if ("_top".equals(suffix))
                {
                    this.addBox(elements, box(0, 8, 0, 16, 16, 16), data, refs);
                }
                else
                {
                    this.addBox(elements, box(0, 0, 0, 16, 8, 16), data, refs);
                }
                break;
            case FENCE:
            case WALL:
            case PANE:
                this.addConnectionElements(elements, data, form, suffix, refs);
                break;
            case DOOR:
                /* Models are authored in the default door state orientation
                   (facing north, hinge left, closed): panel on the south edge. */
                if (suffix.contains("_right_open"))
                {
                    this.addBox(elements, box(13, 0, 0, 16, 16, 16), data, refs);
                }
                else if (suffix.contains("_left_open"))
                {
                    this.addBox(elements, box(0, 0, 0, 3, 16, 16), data, refs);
                }
                else
                {
                    /* Closed doors (either hinge) lie on the south edge in
                       the default north-facing orientation. */
                    this.addBox(elements, box(0, 0, 13, 16, 16, 16), data, refs);
                }
                break;
            case TRAPDOOR:
                if ("_open".equals(suffix))
                {
                    this.addBox(elements, box(0, 0, 13, 16, 16, 16), data, refs);
                }
                else if ("_top".equals(suffix))
                {
                    this.addBox(elements, box(0, 13, 0, 16, 16, 16), data, refs);
                }
                else
                {
                    this.addBox(elements, box(0, 0, 0, 16, 3, 16), data, refs);
                }
                break;
            case FENCE_GATE:
                this.addFenceGateElements(elements, data, suffix, refs);
                break;
            case END_ROD:
                this.addBox(elements, box(6, 0, 6, 10, 1, 10), data, refs);
                this.addBox(elements, box(7, 1, 7, 9, 16, 9), data, refs, "down");
                break;
            case PRESSURE_PLATE:
                if ("_pressed".equals(suffix))
                {
                    this.addBox(elements, box(1, 0, 1, 15, 0.5, 15), data, refs);
                }
                else
                {
                    this.addBox(elements, box(1, 0, 1, 15, 1, 15), data, refs);
                }
                break;
            case BUTTON:
                if ("_inventory".equals(suffix))
                {
                    this.addButtonInventoryElements(elements, data, refs);
                }
                else if ("_pressed".equals(suffix))
                {
                    this.addBox(elements, box(5, 0, 6, 11, 1.02D, 10), data, refs);
                }
                else
                {
                    this.addBox(elements, box(5, 0, 6, 11, 2, 10), data, refs);
                }
                break;
            default:
                this.addBox(elements, box(0, 0, 0, 16, 16, 16), data, refs);
                break;
        }
    }

    /**
     * Vanilla block/button_inventory layout: the button block centered in the
     * item model with the standard inventory UV regions.
     */
    private void addButtonInventoryElements(JsonArray elements, CustomBlockData data, String[] refs)
    {
        JsonObject element = new JsonObject();
        JsonArray from = new JsonArray();
        JsonArray to = new JsonArray();
        double[] fromValues = {5, 6, 6};
        double[] toValues = {11, 10, 10};

        for (double value : fromValues)
        {
            addNumber(from, value);
        }

        for (double value : toValues)
        {
            addNumber(to, value);
        }

        element.add("from", from);
        element.add("to", to);

        JsonObject faces = new JsonObject();
        String[] faceNames = {"down", "up", "north", "south", "west", "east"};
        double[][] uvs = {
            {5, 6, 11, 10}, {5, 10, 11, 6}, {5, 12, 11, 16},
            {5, 12, 11, 16}, {6, 12, 10, 16}, {6, 12, 10, 16}
        };

        for (int i = 0; i < faceNames.length; i++)
        {
            String faceName = faceNames[i];
            Direction side = faceDirection(faceName);
            String ref = refs[side.getId()];

            if (ref == null)
            {
                continue;
            }

            JsonObject face = new JsonObject();
            JsonArray uv = new JsonArray();

            for (double value : uvs[i])
            {
                addNumber(uv, value);
            }

            face.add("uv", uv);
            face.addProperty("texture", "#" + faceName);
            face.addProperty("tintindex", 6 + side.getId());
            faces.add(faceName, face);
        }

        if (faces.size() > 0)
        {
            element.add("faces", faces);
            elements.add(element);
        }
    }

    /**
     * Stairs are authored facing north (high side on the north half) for both
     * halves and every corner shape, so face textures map to the same world
     * sides shown in the editor preview. Other facings rotate the model with
     * the blockstate.
     */
    private void addStairsElements(JsonArray elements, CustomBlockData data, String suffix, String[] refs)
    {
        boolean top = suffix.startsWith("_top");
        String shape = top ? suffix.substring("_top".length()) : suffix;
        String baseSkip = top ? "up" : "down";
        double baseMin = top ? 8D : 0D;
        double baseMax = top ? 16D : 8D;
        double stepMin = top ? 0D : 8D;
        double stepMax = top ? 8D : 16D;

        this.addBox(elements, box(0, baseMin, 0, 16, baseMax, 16), data, refs);

        switch (shape)
        {
            case "_inner_left":
                this.addBox(elements, box(0, stepMin, 0, 16, stepMax, 8), data, refs, baseSkip);
                this.addBox(elements, box(0, stepMin, 8, 8, stepMax, 16), data, refs, baseSkip + ",north");
                break;
            case "_inner_right":
                this.addBox(elements, box(0, stepMin, 0, 16, stepMax, 8), data, refs, baseSkip);
                this.addBox(elements, box(8, stepMin, 8, 16, stepMax, 16), data, refs, baseSkip + ",north");
                break;
            case "_outer_left":
                this.addBox(elements, box(0, stepMin, 0, 8, stepMax, 8), data, refs, baseSkip);
                break;
            case "_outer_right":
                this.addBox(elements, box(8, stepMin, 0, 16, stepMax, 8), data, refs, baseSkip);
                break;
            default:
                this.addBox(elements, box(0, stepMin, 0, 16, stepMax, 8), data, refs, baseSkip);
                break;
        }
    }

    private void addFenceGateElements(JsonArray elements, CustomBlockData data, String suffix, String[] refs)
    {
        boolean open = "_open".equals(suffix) || "_wall_open".equals(suffix);
        double yOff = suffix.startsWith("_wall") ? -3D : 0D;

        if (open)
        {
            /* Vanilla open gate template mirrored to the north side so the
               gate swings north in the default (north facing) state. */
            this.addYRotatedBox(elements, box(0, 5 + yOff, 7, 2, 16 + yOff, 9), data, refs, 180, "");
            this.addYRotatedBox(elements, box(14, 5 + yOff, 7, 16, 16 + yOff, 9), data, refs, 180, "");
            this.addYRotatedBox(elements, box(0, 6 + yOff, 13, 2, 15 + yOff, 15), data, refs, 180, "");
            this.addYRotatedBox(elements, box(14, 6 + yOff, 13, 16, 15 + yOff, 15), data, refs, 180, "");
            this.addYRotatedBox(elements, box(0, 6 + yOff, 9, 2, 9 + yOff, 13), data, refs, 180, "");
            this.addYRotatedBox(elements, box(0, 12 + yOff, 9, 2, 15 + yOff, 13), data, refs, 180, "");
            this.addYRotatedBox(elements, box(14, 6 + yOff, 9, 16, 9 + yOff, 13), data, refs, 180, "");
            this.addYRotatedBox(elements, box(14, 12 + yOff, 9, 16, 15 + yOff, 13), data, refs, 180, "");
        }
        else
        {
            this.addGateBox(elements, 0, 5, 7, 2, 16, 9, yOff, data, refs);
            this.addGateBox(elements, 14, 5, 7, 16, 16, 9, yOff, data, refs);
            this.addGateBox(elements, 6, 6, 7, 8, 15, 9, yOff, data, refs);
            this.addGateBox(elements, 8, 6, 7, 10, 15, 9, yOff, data, refs);
            this.addGateBox(elements, 2, 6, 7, 6, 9, 9, yOff, data, refs);
            this.addGateBox(elements, 2, 12, 7, 6, 15, 9, yOff, data, refs);
            this.addGateBox(elements, 10, 6, 7, 14, 9, 9, yOff, data, refs);
            this.addGateBox(elements, 10, 12, 7, 14, 15, 9, yOff, data, refs);
        }
    }

    private void addGateBox(JsonArray elements, double x1, double y1, double z1, double x2, double y2, double z2,
        double yOff, CustomBlockData data, String[] refs)
    {
        this.addBox(elements, box(x1, y1 + yOff, z1, x2, y2 + yOff, z2), data, refs);
    }

    private void addConnectionElements(JsonArray elements, CustomBlockData data, CustomBlockForm form, String suffix,
        String[] refs)
    {
        if ("_inventory".equals(suffix))
        {
            this.addConnectionInventory(elements, data, form, refs);
            return;
        }

        if (form == CustomBlockForm.FENCE)
        {
            if (suffix.startsWith("_side_"))
            {
                int yRot = sideYaw(suffix.substring("_side_".length()));

                this.addYRotatedBox(elements, box(7, 6, 0, 9, 9, 9), data, refs, yRot, "south");
                this.addYRotatedBox(elements, box(7, 12, 0, 9, 15, 9), data, refs, yRot, "south");
            }
            else
            {
                this.addBox(elements, box(6, 0, 6, 10, 16, 10), data, refs);
            }
        }
        else if (form == CustomBlockForm.WALL)
        {
            if (suffix.startsWith("_side_tall_"))
            {
                int yRot = sideYaw(suffix.substring("_side_tall_".length()));

                this.addYRotatedBox(elements, box(5, 0, 0, 11, 16, 8), data, refs, yRot, "south");
            }
            else if (suffix.startsWith("_side_"))
            {
                int yRot = sideYaw(suffix.substring("_side_".length()));

                this.addYRotatedBox(elements, box(5, 0, 0, 11, 14, 8), data, refs, yRot, "south");
            }
            else
            {
                this.addBox(elements, box(4, 0, 4, 12, 16, 12), data, refs);
            }
        }
        else if (form == CustomBlockForm.PANE)
        {
            if (suffix.startsWith("_side_"))
            {
                int yRot = sideYaw(suffix.substring("_side_".length()));

                this.addYRotatedBox(elements, box(7, 0, 0, 9, 16, 7), data, refs, yRot, "south");
            }
            else if (suffix.startsWith("_noside_"))
            {
                String direction = suffix.substring("_noside_".length());

                /* Single exposed face of the central bar (vanilla pane noside). */
                this.addBox(elements, box(7, 0, 7, 9, 16, 9), data, refs, "", direction);
            }
            else
            {
                /* Central bar: only top and bottom caps; sides come either
                   from a connecting arm or a noside face. */
                this.addBox(elements, box(7, 0, 7, 9, 16, 9), data, refs, "", "down,up");
            }
        }
    }

    private static int sideYaw(String side)
    {
        return switch (side)
        {
            case "east" -> 90;
            case "south" -> 180;
            case "west" -> 270;
            default -> 0;
        };
    }

    private void addConnectionInventory(JsonArray elements, CustomBlockData data, CustomBlockForm form, String[] refs)
    {
        if (form == CustomBlockForm.WALL)
        {
            /* Same layout as vanilla block/wall_inventory. */
            this.addBox(elements, box(4, 0, 4, 12, 16, 12), data, refs);
            this.addBox(elements, box(5, 0, 0, 11, 13, 16), data, refs);
        }
        else if (form == CustomBlockForm.PANE)
        {
            this.addBox(elements, box(7, 0, 0, 9, 16, 16), data, refs);
        }
        else
        {
            /* Exact vanilla block/fence_inventory layout and UV regions
               (the rail stubs extend outside 0..16, so plain box UV
               projection would sample outside the sprite). */
            this.addFenceInventoryElements(elements, refs);
        }
    }

    private void addFenceInventoryElements(JsonArray elements, String[] refs)
    {
        double[][] faces = {
            {6, 0, 10, 4}, {6, 0, 10, 4}, {6, 0, 10, 16}, {6, 0, 10, 16}, {0, 0, 4, 16}, {0, 0, 4, 16}
        };
        this.addFenceInventoryBox(elements, box(6, 0, 0, 10, 16, 4), refs, faces, "down");

        faces = new double[][] {
            {6, 12, 10, 16}, {6, 12, 10, 16}, {6, 0, 10, 16}, {6, 0, 10, 16}, {12, 0, 16, 16}, {12, 0, 16, 16}
        };
        this.addFenceInventoryBox(elements, box(6, 0, 12, 10, 16, 16), refs, faces, "down");

        faces = new double[][] {
            {7, 0, 9, 16}, {7, 0, 9, 16}, null, null, {0, 1, 16, 4}, {0, 1, 16, 4}
        };
        this.addFenceInventoryBox(elements, box(7, 12, 0, 9, 15, 16), refs, faces, "");

        faces = new double[][] {
            {7, 0, 9, 2}, {7, 14, 9, 16}, {7, 1, 9, 4}, null, {14, 1, 16, 4}, {0, 1, 2, 4}
        };
        this.addFenceInventoryBox(elements, box(7, 12, -2, 9, 15, 0), refs, faces, "");

        faces = new double[][] {
            {7, 14, 9, 16}, {7, 0, 9, 2}, null, {7, 1, 9, 4}, {0, 1, 2, 4}, {14, 1, 16, 4}
        };
        this.addFenceInventoryBox(elements, box(7, 12, 16, 9, 15, 18), refs, faces, "");

        faces = new double[][] {
            {7, 0, 9, 16}, {7, 0, 9, 16}, null, null, {0, 7, 16, 10}, {0, 7, 16, 10}
        };
        this.addFenceInventoryBox(elements, box(7, 6, 0, 9, 9, 16), refs, faces, "");

        faces = new double[][] {
            {7, 0, 9, 2}, {7, 14, 9, 16}, {7, 7, 9, 10}, null, {14, 7, 16, 10}, {0, 7, 2, 10}
        };
        this.addFenceInventoryBox(elements, box(7, 6, -2, 9, 9, 0), refs, faces, "");

        faces = new double[][] {
            {7, 14, 9, 16}, {7, 0, 9, 2}, null, {7, 7, 9, 10}, {0, 7, 2, 10}, {14, 7, 16, 10}
        };
        this.addFenceInventoryBox(elements, box(7, 6, 16, 9, 9, 18), refs, faces, "");
    }

    private void addFenceInventoryBox(JsonArray elements, double[][] bounds, String[] refs, double[][] uvs,
        String cullFaces)
    {
        double[] from = bounds[0];
        double[] to = bounds[1];
        JsonObject faces = new JsonObject();
        String[] faceNames = {"down", "up", "north", "south", "west", "east"};
        String cull = "," + cullFaces + ",";

        for (int i = 0; i < faceNames.length; i++)
        {
            if (uvs[i] == null)
            {
                continue;
            }

            String faceName = faceNames[i];
            Direction side = faceDirection(faceName);
            String ref = refs[side.getId()];

            if (ref == null)
            {
                continue;
            }

            JsonObject face = new JsonObject();
            JsonArray uv = new JsonArray();

            for (double value : uvs[i])
            {
                addNumber(uv, value);
            }

            face.add("uv", uv);
            face.addProperty("texture", "#" + faceName);
            face.addProperty("tintindex", 6 + side.getId());

            if (cull.contains("," + faceName + ","))
            {
                face.addProperty("cullface", faceName);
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
            addNumber(fromArray, from[i]);
            addNumber(toArray, to[i]);
        }

        element.add("from", fromArray);
        element.add("to", toArray);
        element.add("faces", faces);
        elements.add(element);
    }

    private static double[][] box(double x1, double y1, double z1, double x2, double y2, double z2)
    {
        return new double[][] {{x1, y1, z1}, {x2, y2, z2}};
    }

    private void addBox(JsonArray elements, double[][] bounds, CustomBlockData data, String[] refs)
    {
        this.addBox(elements, bounds, data, refs, "", "");
    }

    private void addBox(JsonArray elements, double[][] bounds, CustomBlockData data, String[] refs, String skipFaces)
    {
        this.addBox(elements, bounds, data, refs, skipFaces, "");
    }

    private void addBox(JsonArray elements, double[][] bounds, CustomBlockData data, String[] refs, String skipFaces,
        String onlyFaces)
    {
        double[] from = bounds[0];
        double[] to = bounds[1];
        JsonObject faces = new JsonObject();
        String[] faceNames = {"down", "up", "north", "south", "west", "east"};
        String skip = "," + skipFaces + ",";
        String only = "," + onlyFaces + ",";

        for (String faceName : faceNames)
        {
            if (skip.contains("," + faceName + ","))
            {
                continue;
            }

            if (!onlyFaces.isEmpty() && !only.contains("," + faceName + ","))
            {
                continue;
            }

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
                addNumber(uv, value);
            }

            face.add("uv", uv);
            face.addProperty("texture", "#" + faceName);

            if (isOuterFace(faceName, from, to))
            {
                face.addProperty("cullface", faceName);
            }

            /* Per-face tint index 6..11: the block colour provider resolves
               the tint type for custom textures, or the source block's own
               tint for block materials on that face. */
            face.addProperty("tintindex", 6 + side.getId());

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
            addNumber(fromArray, from[i]);
            addNumber(toArray, to[i]);
        }

        element.add("from", fromArray);
        element.add("to", toArray);
        element.add("faces", faces);
        elements.add(element);
    }

    /**
     * Adds a box described in the north-facing orientation, rotated around Y
     * (0, 90, 180 or 270 degrees) and retextured for the resulting world-facing
     * sides. Used by fence/wall/pane arms and open fence gate leaves.
     */
    private void addYRotatedBox(JsonArray elements, double[][] bounds, CustomBlockData data, String[] refs, int yRot,
        String baseSkipFaces)
    {
        int rotation = ((yRot % 360) + 360) % 360;

        if (rotation == 0)
        {
            this.addBox(elements, bounds, data, refs, baseSkipFaces);
            return;
        }

        double[] from = bounds[0];
        double[] to = bounds[1];
        double x1 = from[0] / 16D;
        double y1 = from[1] / 16D;
        double z1 = from[2] / 16D;
        double x2 = to[0] / 16D;
        double y2 = to[1] / 16D;
        double z2 = to[2] / 16D;
        double nx1;
        double nx2;
        double nz1;
        double nz2;

        if (rotation == 90)
        {
            nx1 = 1D - z2;
            nx2 = 1D - z1;
            nz1 = x1;
            nz2 = x2;
        }
        else if (rotation == 180)
        {
            nx1 = 1D - x2;
            nx2 = 1D - x1;
            nz1 = 1D - z2;
            nz2 = 1D - z1;
        }
        else
        {
            nx1 = z1;
            nx2 = z2;
            nz1 = 1D - x2;
            nz2 = 1D - x1;
        }

        this.addBox(elements, box(nx1 * 16D, y1 * 16D, nz1 * 16D, nx2 * 16D, y2 * 16D, nz2 * 16D), data, refs,
            rotateFaceList(baseSkipFaces, rotation));
    }

    private static String rotateFaceList(String faces, int yRot)
    {
        if (faces == null || faces.isEmpty())
        {
            return "";
        }

        StringBuilder result = new StringBuilder();

        for (String face : faces.split(","))
        {
            String trimmed = face.trim();

            if (trimmed.isEmpty())
            {
                continue;
            }

            if (result.length() > 0)
            {
                result.append(',');
            }

            result.append(rotateFace(trimmed, yRot));
        }

        return result.toString();
    }

    private static String rotateFace(String face, int yRot)
    {
        int steps = (((yRot / 90) % 4) + 4) % 4;
        String[] horizontal = {"north", "east", "south", "west"};
        int index = -1;

        for (int i = 0; i < horizontal.length; i++)
        {
            if (horizontal[i].equals(face))
            {
                index = i;
                break;
            }
        }

        return index < 0 ? face : horizontal[(index + steps) % 4];
    }

    private static void addNumber(JsonArray array, double value)
    {
        if (value == Math.rint(value))
        {
            array.add((int) Math.round(value));
        }
        else
        {
            array.add(value);
        }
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

    /**
     * Resolves a config model file. Models prefixed with {@code blockbuster/}
     * or {@code chameleon/} live in those mods' config model folders; other
     * paths are relative to config/mappet/models, then the legacy blocks/ or
     * items/ subfolders.
     */
    public static File resolveModelFile(String model, boolean forItem)
    {
        if (model == null || model.trim().isEmpty() || CommonProxy.configFolder == null)
        {
            return null;
        }

        String path = model.trim().replace('\\', '/');

        if (path.startsWith("/") || path.contains(".."))
        {
            return null;
        }

        File config = CommonProxy.configFolder;
        File configRoot = configRootFolder();
        File root;
        boolean external = false;

        if (path.startsWith("blockbuster/"))
        {
            root = new File(new File(configRoot, "blockbuster"), "models");
            path = path.substring("blockbuster/".length());
            external = true;
        }
        else if (path.startsWith("chameleon/"))
        {
            root = new File(new File(configRoot, "chameleon"), "models");
            path = path.substring("chameleon/".length());
            external = true;
        }
        else
        {
            root = new File(config, "models");
        }

        if (path.isEmpty())
        {
            return null;
        }

        if (!hasFileExtension(path))
        {
            path += ".json";
        }

        File file = safeChildFile(root, path);

        if (file != null && file.isFile())
        {
            return file;
        }

        if (external)
        {
            return null;
        }

        File first = new File(root, forItem ? "items" : "blocks");
        File second = new File(root, forItem ? "blocks" : "items");

        file = safeChildFile(first, path);

        if (file != null && file.isFile())
        {
            return file;
        }

        file = safeChildFile(second, path);

        return file != null && file.isFile() ? file : null;
    }

    private static boolean hasFileExtension(String path)
    {
        int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        return path.indexOf('.', slash + 1) >= 0;
    }

    /** Common config folder: config/mappet's parent is the game's config directory. */
    public static File configRootFolder()
    {
        File config = CommonProxy.configFolder;

        if (config == null)
        {
            return null;
        }

        File parent = config.getParentFile();
        return parent == null ? config : parent;
    }

    private static File safeChildFile(File root, String path)
    {
        if (root == null || path == null || path.isEmpty() || path.contains(".."))
        {
            return null;
        }

        try
        {
            File file = new File(root, path);
            String rootPath = root.getCanonicalPath();
            String filePath = file.getCanonicalPath();

            if (!filePath.equals(rootPath) && !filePath.startsWith(rootPath + File.separator))
            {
                return null;
            }

            return file;
        }
        catch (IOException ignored)
        {
            return null;
        }
    }

    private File modelFile(String model)
    {
        File resolved = resolveModelFile(model, false);

        if (resolved != null)
        {
            return resolved;
        }

        String path = model == null ? "" : model.trim().replace('\\', '/');

        if (path.isEmpty() || path.startsWith("/") || path.contains(".."))
        {
            return null;
        }

        if (!hasFileExtension(path))
        {
            path += ".json";
        }

        File file = safeChildFile(this.modelsDir, path);

        return file;
    }

    private File textureFile(String relative)
    {
        return configTextureFile(relative);
    }

    /**
     * Maps a sanitized model texture path (after {@link #MODEL_TEXTURE_PREFIX})
     * back to the PNG file in config/mappet, config/blockbuster or
     * config/chameleon. Paths with characters invalid in resource identifiers
     * are sanitized with a hash suffix and registered while collecting files.
     */
    public static File configTextureFile(String relative)
    {
        if (relative == null || relative.contains("..") || CommonProxy.configFolder == null)
        {
            return null;
        }

        File mapped = CONFIG_TEXTURE_FILES.get(relative);

        if (mapped != null && mapped.isFile())
        {
            return mapped;
        }

        File config = CommonProxy.configFolder;
        File configRoot = configRootFolder();

        if (relative.startsWith("models/"))
        {
            String path = relative.substring("models/".length());
            File root = new File(config, "models");
            File file = safeChildFile(root, path);

            if (file != null && file.isFile())
            {
                return file;
            }

            return safeChildFile(new File(root, "blocks"), path);
        }

        if (relative.startsWith("blockbuster/"))
        {
            return safeChildFile(new File(new File(configRoot, "blockbuster"), "models"),
                relative.substring("blockbuster/".length()));
        }

        if (relative.startsWith("chameleon/"))
        {
            return safeChildFile(new File(new File(configRoot, "chameleon"), "models"),
                relative.substring("chameleon/".length()));
        }

        return null;
    }

    /** Makes a config texture path valid for a resource identifier, keeping valid paths unchanged. */
    public static String sanitizeModelTexturePath(String path)
    {
        if (path == null || path.isEmpty())
        {
            return path;
        }

        StringBuilder builder = new StringBuilder(path.length());
        boolean changed = false;
        boolean needsHash = false;

        for (int i = 0; i < path.length(); i++)
        {
            char c = path.charAt(i);

            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '/' || c == '_' || c == '-' || c == '.')
            {
                builder.append(c);
            }
            else
            {
                char lower = Character.toLowerCase(c);

                if ((lower >= 'a' && lower <= 'z') || (lower >= '0' && lower <= '9'))
                {
                    builder.append(lower);
                }
                else
                {
                    builder.append('_');
                    needsHash = true;
                }

                changed = true;
            }
        }

        String sanitized = builder.toString();

        if (!changed && sanitized.equals(path))
        {
            return path;
        }

        if (!needsHash)
        {
            /* Case-only differences just lowercase cleanly; Filesystem names cannot collide on Windows. */
            return sanitized;
        }

        return appendLegacyHash(sanitized, path);
    }

    private static String legacySanitizeModelTexturePath(String path)
    {
        if (path == null || path.isEmpty())
        {
            return path;
        }

        StringBuilder builder = new StringBuilder(path.length());
        boolean changed = false;

        for (int i = 0; i < path.length(); i++)
        {
            char c = path.charAt(i);

            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '/' || c == '_' || c == '-' || c == '.')
            {
                builder.append(c);
            }
            else
            {
                char lower = Character.toLowerCase(c);

                if ((lower >= 'a' && lower <= 'z') || (lower >= '0' && lower <= '9'))
                {
                    builder.append(lower);
                }
                else
                {
                    builder.append('_');
                }

                changed = true;
            }
        }

        String sanitized = builder.toString();

        return !changed && sanitized.equals(path) ? path : appendLegacyHash(sanitized, path);
    }

    private static String appendLegacyHash(String sanitized, String original)
    {
        int dot = sanitized.lastIndexOf('.');
        int slash = sanitized.lastIndexOf('/');
        String hash = Integer.toHexString(original.hashCode());

        if (dot > slash)
        {
            return sanitized.substring(0, dot) + "_" + hash + sanitized.substring(dot);
        }

        return sanitized + "_" + hash;
    }

    /** Identifier for a config model texture under the block atlas. */
    public static Identifier modelTextureIdentifier(String rootPrefix, String relative)
    {
        if (relative == null || relative.isEmpty())
        {
            return null;
        }

        String combined = (rootPrefix == null ? "" : rootPrefix) + relative;

        try
        {
            return new Identifier(MODEL_NS, MODEL_TEXTURE_PREFIX + sanitizeModelTexturePath(combined));
        }
        catch (Exception ignored)
        {
            return null;
        }
    }

    @Override
    public void findResources(ResourceType type, String namespace, String prefix, ResultConsumer consumer)
    {
        if (type != ResourceType.CLIENT_RESOURCES)
        {
            return;
        }

        String contentNamespace = CustomContentHelper.resourceNamespace();

        if (contentNamespace.equals(namespace))
        {
            if (Mappet.customBlocks != null)
            {
                for (String registryId : Mappet.customBlocks.getRegisteredRegistryIds())
                {
                    List<String> paths = new ArrayList<String>();

                    paths.add(CustomContentHelper.blockstatePath(registryId));
                    paths.add(CustomContentHelper.blockModelPath(registryId, ""));
                    paths.add(CustomContentHelper.blockItemModelPath(registryId));

                    CustomBlockData data = CustomContentHelper.getBlockByRegistryId(registryId);

                    if (data != null && CustomBlockForm.byName(data.form) == CustomBlockForm.DOOR)
                    {
                        paths.add(CustomContentHelper.blockModelPath(registryId, "_top"));
                    }

                    if (data != null && (data.model == null || data.model.isEmpty()))
                    {
                        CustomBlockForm form = CustomBlockForm.byName(data.form);
                        String[] suffixes = switch (form)
                        {
                            case STAIRS -> new String[] {
                                "_inner_left", "_inner_right", "_outer_left", "_outer_right",
                                "_top", "_top_inner_left", "_top_inner_right", "_top_outer_left", "_top_outer_right"
                            };
                            case SLAB -> new String[] {"_top", "_double"};
                            case DOOR -> new String[] {
                                "_left", "_right", "_left_open", "_right_open",
                                "_left_top", "_right_top", "_left_open_top", "_right_open_top"
                            };
                            case FENCE -> new String[] {
                                "_post", "_side_north", "_side_east", "_side_south", "_side_west", "_inventory"
                            };
                            case PANE -> new String[] {
                                "_post", "_side_north", "_side_east", "_side_south", "_side_west",
                                "_noside_north", "_noside_east", "_noside_south", "_noside_west", "_inventory"
                            };
                            case WALL -> new String[] {
                                "_post", "_side_north", "_side_east", "_side_south", "_side_west",
                                "_side_tall_north", "_side_tall_east", "_side_tall_south", "_side_tall_west", "_inventory"
                            };
                            case TRAPDOOR -> new String[] {"_top", "_open"};
                            case FENCE_GATE -> new String[] {"_open", "_wall", "_wall_open"};
                            case PRESSURE_PLATE -> new String[] {"_pressed"};
                            case BUTTON -> new String[] {"_pressed", "_inventory"};
                            default -> new String[0];
                        };

                        for (String suffix : suffixes)
                        {
                            paths.add(CustomContentHelper.blockModelPath(registryId, suffix));
                        }
                    }

                    for (String path : paths)
                    {
                        if (path.startsWith(prefix))
                        {
                            Identifier resourceId = new Identifier(contentNamespace, path);
                            InputSupplier<InputStream> supplier = this.open(type, resourceId);

                            if (supplier != null)
                            {
                                consumer.accept(resourceId, supplier);
                            }
                        }
                    }
                }
            }

            if (Mappet.customItems != null)
            {
                for (String registryId : Mappet.customItems.getRegisteredRegistryIds())
                {
                    List<String> paths = new ArrayList<String>();

                    paths.add(CustomContentHelper.customItemModelPath(registryId));

                    CustomItemData itemData = CustomContentHelper.getItemByRegistryId(registryId);

                    if (itemData != null)
                    {
                        for (int i = 0; i < itemData.stateDefinitions.size(); i++)
                        {
                            paths.add(CustomContentHelper.customItemStateModelPath(registryId, i));
                        }
                    }

                    for (String path : paths)
                    {
                        if (path.startsWith(prefix))
                        {
                            Identifier resourceId = new Identifier(contentNamespace, path);
                            InputSupplier<InputStream> supplier = this.open(type, resourceId);

                            if (supplier != null)
                            {
                                consumer.accept(resourceId, supplier);
                            }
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

        if (!MODEL_TEXTURE_PREFIX.startsWith(texturePrefix) && !texturePrefix.startsWith(MODEL_TEXTURE_PREFIX))
        {
            return;
        }

        for (TextureEntry entry : this.getTextureEntries())
        {
            if (entry.resourcePath.startsWith(prefix))
            {
                consumer.accept(entry.id, () -> Files.newInputStream(entry.path));
            }
        }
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

    private synchronized List<TextureEntry> getTextureEntries()
    {
        if (this.textureEntries == null)
        {
            List<TextureEntry> entries = new ArrayList<TextureEntry>();
            Set<String> seen = new HashSet<String>();

            this.scanTextureEntries(entries, seen, this.modelsDir.getParentFile(), "models/");
            this.scanTextureEntries(entries, seen, this.modelsDir, "models/");
            this.scanTextureEntries(entries, seen, new File(new File(this.configRoot, "blockbuster"), "models"),
                "blockbuster/");
            this.scanTextureEntries(entries, seen, new File(new File(this.configRoot, "chameleon"), "models"),
                "chameleon/");
            this.textureEntries = entries;
        }

        return this.textureEntries;
    }

    private void scanTextureEntries(List<TextureEntry> entries, Set<String> seen, File folder, String idPrefix)
    {
        if (folder == null || !folder.isDirectory())
        {
            return;
        }

        try (java.util.stream.Stream<java.nio.file.Path> paths = Files.walk(folder.toPath()))
        {
            paths.filter(Files::isRegularFile)
                .filter(path -> path.toString().toLowerCase().endsWith(".png"))
                .forEach(path -> {
                    String relative = folder.toPath().relativize(path).toString().replace('\\', '/');
                    String combined = idPrefix + relative;
                    String sanitized = sanitizeModelTexturePath(combined);
                    String legacy = legacySanitizeModelTexturePath(combined);

                    if (!legacy.equals(sanitized))
                    {
                        this.addTextureEntry(entries, seen, relative, legacy, path);
                    }

                    this.addTextureEntry(entries, seen, relative, sanitized, path);
                });
        }
        catch (IOException ignored)
        {
        }
    }

    private void addTextureEntry(List<TextureEntry> entries, Set<String> seen, String relative, String sanitized,
        java.nio.file.Path path)
    {
        String resourcePath = MODEL_TEXTURE_PREFIX + sanitized;

        try
        {
            Identifier resourceId = new Identifier(MODEL_NS, resourcePath);

            if (seen.add(resourceId.toString()))
            {
                CONFIG_TEXTURE_FILES.put(sanitized, path.toFile());
                entries.add(new TextureEntry(relative, resourcePath, resourceId, path));
            }
        }
        catch (Exception ignored)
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

        namespaces.add(CustomContentHelper.resourceNamespace());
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
