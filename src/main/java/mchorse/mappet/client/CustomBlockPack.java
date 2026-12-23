package mchorse.mappet.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import mchorse.mappet.CommonProxy;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.blocks.BlockCustom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.InputSupplier;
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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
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

    private final File modelsDir;
    private final File configRoot;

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
                String registryId = this.parseRegisteredId(path, "models/block/custom/", ".json");

                if (registryId != null)
                {
                    return this.blockModel(registryId);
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

    private JsonObject blockstateJson(String registryId)
    {
        CustomBlockData data = CustomContentHelper.getBlockByRegistryId(registryId);
        JsonObject root = new JsonObject();
        JsonObject variants = new JsonObject();
        List<String> keys = new ArrayList<String>();

        keys.add("");

        if (data != null)
        {
            List<Property<?>> properties = new ArrayList<Property<?>>();
            BlockCustom block = Mappet.customBlocks == null ? null : Mappet.customBlocks.getBlockInstance(registryId);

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

            variant.addProperty("model", "mappet:block/custom/" + registryId);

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

            variants.add(key, variant);
        }

        root.add("variants", variants);

        return root;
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

            if (output.size() > mchorse.mappet.api.blocks.StatePropertyData.MAX_COMBINATIONS)
            {
                return;
            }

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
            root.addProperty("parent", "mappet:block/custom/" + registryId);
        }

        return root;
    }

    private InputSupplier<InputStream> blockModel(String registryId)
    {
        CustomBlockData data = CustomContentHelper.getBlockByRegistryId(registryId);

        if (data != null && data.model != null && !data.model.isEmpty())
        {
            File file = this.modelFile(data.model);

            if (file != null && file.isFile())
            {
                return () -> new FileInputStream(file);
            }
        }

        if (data == null)
        {
            JsonObject fallback = new JsonObject();

            fallback.addProperty("parent", "minecraft:block/stone");

            return () -> this.jsonStream(fallback);
        }

        JsonObject root = new JsonObject();
        JsonObject textures = new JsonObject();
        String[] refs = new String[6];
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
                ref = resolveBlockTexture(block, data.getSourceFace(side));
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

        textures.addProperty("particle", isUsableTexture(data.particleTexture)
            ? modelTextureReference(data.particleTexture) : fallback);

        JsonObject faces = new JsonObject();

        for (Direction side : Direction.values())
        {
            String ref = refs[side.getId()];

            if (ref == null)
            {
                /*
                 * A cleared face (or minecraft:air as its material) is simply
                 * omitted from the model, making that side transparent.
                 */
                continue;
            }

            textures.addProperty(side.getName(), ref);

            JsonObject face = new JsonObject();
            JsonArray uv = new JsonArray();

            uv.add(0);
            uv.add(0);
            uv.add(16);
            uv.add(16);
            face.add("uv", uv);
            face.addProperty("texture", "#" + side.getName());
            if (data == null || !data.bothSides)
            {
                face.addProperty("cullface", side.getName());
            }
            if (data.tintType != null && !"No tint".equals(data.tintType))
            {
                face.addProperty("tintindex", 0);
            }

            faces.add(side.getName(), face);
        }

        root.add("textures", textures);

        if (faces.size() > 0)
        {
            JsonObject element = new JsonObject();
            JsonArray from = new JsonArray();
            JsonArray to = new JsonArray();

            from.add(0);
            from.add(0);
            from.add(0);
            to.add(16);
            to.add(16);
            to.add(16);
            element.add("from", from);
            element.add("to", to);
            element.add("faces", faces);

            JsonArray elements = new JsonArray();

            elements.add(element);
            root.add("elements", elements);
        }

        return () -> this.jsonStream(root);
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
                String[] paths = {
                    "blockstates/custom/" + registryId + ".json",
                    "models/block/custom/" + registryId + ".json",
                    "models/item/custom/" + registryId + ".json"
                };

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
