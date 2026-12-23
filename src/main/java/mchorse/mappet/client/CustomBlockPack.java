package mchorse.mappet.client;

import com.google.gson.JsonObject;
import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.blocks.CustomBlockManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.metadata.ResourceMetadataReader;
import net.minecraft.util.Identifier;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Runtime resource pack exposing custom block models, textures and blockstates. */
@Environment(EnvType.CLIENT)
public class CustomBlockPack implements ResourcePack
{
    public static final String BLOCK_NS = "mappet";
    public static final String MODEL_NS = "mp.models";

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
            if (path.startsWith("blockstates/custom_block_") && path.endsWith(".json"))
            {
                int slot = this.parseSlot(path, "blockstates/custom_block_", ".json");

                if (slot >= 0)
                {
                    return () -> this.jsonStream(this.blockstateJson(slot));
                }
            }

            if (path.startsWith("models/block/custom_block_") && path.endsWith(".json"))
            {
                int slot = this.parseSlot(path, "models/block/custom_block_", ".json");

                if (slot >= 0)
                {
                    return this.blockModel(slot);
                }
            }

            if (path.startsWith("models/item/custom_block_") && path.endsWith(".json"))
            {
                int slot = this.parseSlot(path, "models/item/custom_block_", ".json");

                if (slot >= 0)
                {
                    return () -> this.jsonStream(this.itemModelJson(slot));
                }
            }

            if (path.startsWith("textures/") && path.endsWith(".png"))
            {
                File file = new File(this.modelsDir, path.substring("textures/".length(), path.length() - 4) + ".png");

                if (file.isFile())
                {
                    return () -> new FileInputStream(file);
                }
            }
        }
        else if (MODEL_NS.equals(namespace) && path.startsWith("textures/") && path.endsWith(".png"))
        {
            File file = this.textureFile(path.substring("textures/".length(), path.length() - 4) + ".png");

            if (file != null && file.isFile())
            {
                return () -> new FileInputStream(file);
            }
        }

        return null;
    }

    private int parseSlot(String path, String prefix, String suffix)
    {
        try
        {
            int slot = Integer.parseInt(path.substring(prefix.length(), path.length() - suffix.length())) - 1;

            return slot >= 0 && slot < CustomBlockManager.POOL_SIZE ? slot : -1;
        }
        catch (Exception ignored)
        {
            return -1;
        }
    }

    private JsonObject blockstateJson(int slot)
    {
        JsonObject root = new JsonObject();
        JsonObject variants = new JsonObject();
        JsonObject variant = new JsonObject();

        variant.addProperty("model", "mappet:block/custom_block_" + (slot + 1));
        variants.add("", variant);
        root.add("variants", variants);

        return root;
    }

    private JsonObject itemModelJson(int slot)
    {
        JsonObject root = new JsonObject();

        root.addProperty("parent", "mappet:block/custom_block_" + (slot + 1));

        return root;
    }

    private InputSupplier<InputStream> blockModel(int slot)
    {
        CustomBlockData data = CustomContentHelper.getBlock(slot);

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

        root.addProperty("parent", "minecraft:block/cube");

        String firstTexture = null;

        for (net.minecraft.util.math.Direction side : net.minecraft.util.math.Direction.values())
        {
            String texture = data.getTexture(side);

            if (texture != null && !texture.isEmpty())
            {
                firstTexture = texture;
                break;
            }
        }

        String fallback = modelTexture(firstTexture == null ? "minecraft:textures/block/stone.png" : firstTexture);

        textures.addProperty("particle", fallback);
        textures.addProperty("down", modelTexture(textureOr(data.getTexture(net.minecraft.util.math.Direction.DOWN), firstTexture, fallback)));
        textures.addProperty("up", modelTexture(textureOr(data.getTexture(net.minecraft.util.math.Direction.UP), firstTexture, fallback)));
        textures.addProperty("north", modelTexture(textureOr(data.getTexture(net.minecraft.util.math.Direction.NORTH), firstTexture, fallback)));
        textures.addProperty("south", modelTexture(textureOr(data.getTexture(net.minecraft.util.math.Direction.SOUTH), firstTexture, fallback)));
        textures.addProperty("west", modelTexture(textureOr(data.getTexture(net.minecraft.util.math.Direction.WEST), firstTexture, fallback)));
        textures.addProperty("east", modelTexture(textureOr(data.getTexture(net.minecraft.util.math.Direction.EAST), firstTexture, fallback)));
        root.add("textures", textures);

        return () -> this.jsonStream(root);
    }

    private static String textureOr(String value, String first, String fallback)
    {
        if (value != null && !value.isEmpty())
        {
            return value;
        }

        return first == null || first.isEmpty() ? fallback : first;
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

        return new File(this.modelsDir, relative);
    }

    @Override
    public void findResources(ResourceType type, String namespace, String prefix, ResultConsumer consumer)
    {
        if (type != ResourceType.CLIENT_RESOURCES)
        {
            return;
        }

        if (BLOCK_NS.equals(namespace))
        {
            for (int i = 0; i < CustomBlockManager.POOL_SIZE; i++)
            {
                String[] paths = {
                    "blockstates/custom_block_" + (i + 1) + ".json",
                    "models/block/custom_block_" + (i + 1) + ".json",
                    "models/item/custom_block_" + (i + 1) + ".json"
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

            String texturePrefix = prefix.startsWith("textures/") ? prefix : "textures/" + prefix;
            Set<String> seen = new HashSet<String>();

            this.collectTextureFiles(this.modelsDir, "", texturePrefix, consumer, seen);
        }

        if (!MODEL_NS.equals(namespace))
        {
            return;
        }

        String texturePrefix = prefix.startsWith("textures/") ? prefix : "textures/" + prefix;
        Set<String> seen = new HashSet<String>();

        this.collectTextureFiles(this.modelsDir, "", texturePrefix, consumer, seen);

        File blockbuster = new File(new File(this.configRoot, "blockbuster"), "models");
        File chameleon = new File(new File(this.configRoot, "chameleon"), "models");

        this.collectTextureFiles(blockbuster, "blockbuster/", texturePrefix, consumer, seen);
        this.collectTextureFiles(chameleon, "chameleon/", texturePrefix, consumer, seen);
    }

    private void collectTextureFiles(File folder, String idPrefix, String prefix,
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
                    String resourcePath = "textures/" + idPrefix + relative;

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
