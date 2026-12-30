package mchorse.mappet.client.renders.block;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mchorse.mappet.CommonProxy;
import mchorse.mappet.client.CustomBlockPack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Collects textures selectable for custom blocks and texture blocks. */
public final class CustomBlockTextures
{
    private static final Map<String, Boolean> ALPHA_CACHE = new HashMap<String, Boolean>();

    private CustomBlockTextures() {}

    public static Set<Identifier> getAvailable()
    {
        return getAvailable(false);
    }

    /** Textures for item sprites: both item and block textures plus config model textures. */
    public static Set<Identifier> getAvailableForItems()
    {
        return getAvailable(true);
    }

    private static Set<Identifier> getAvailable(boolean includeItemTextures)
    {
        Set<Identifier> result = new HashSet<Identifier>();
        MinecraftClient mc = MinecraftClient.getInstance();

        try
        {
            for (Identifier resource : mc.getResourceManager()
                .findResources("textures/block", id -> id.getPath().endsWith(".png")).keySet())
            {
                result.add(resource);
            }

            if (includeItemTextures)
            {
                for (Identifier resource : mc.getResourceManager()
                    .findResources("textures/item", id -> id.getPath().endsWith(".png")).keySet())
                {
                    result.add(resource);
                }
            }
        }
        catch (Exception ignored)
        {
        }

        File config = CommonProxy.configFolder;
        File models = new File(config, "models");

        collect(result, models, "models/");
        collect(result, new File(new File(config, "blockbuster"), "models"), "blockbuster/");
        collect(result, new File(new File(config, "chameleon"), "models"), "chameleon/");

        return result;
    }

    /** Selectable armor layer textures: resource-pack armor sheets and config/mappet/models/armor. */
    public static Set<Identifier> getArmorTextures()
    {
        Set<Identifier> result = new java.util.LinkedHashSet<Identifier>();
        MinecraftClient mc = MinecraftClient.getInstance();

        try
        {
            for (Identifier resource : mc.getResourceManager()
                .findResources("textures/models/armor", id -> id.getPath().endsWith(".png")).keySet())
            {
                result.add(resource);
            }
        }
        catch (Exception ignored)
        {
        }

        File folder = new File(new File(CommonProxy.configFolder, "models"), "armor");

        if (folder.isDirectory())
        {
            try
            {
                Files.walk(folder.toPath()).filter(Files::isRegularFile)
                    .filter(path -> path.toString().toLowerCase().endsWith(".png"))
                    .forEach(path -> {
                        String relative = folder.toPath().relativize(path).toString().replace('\\', '/');

                        try
                        {
                            result.add(new Identifier(CustomBlockPack.MODEL_NS,
                                CustomBlockPack.MODEL_TEXTURE_PREFIX + "models/armor/" + relative));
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

        return result;
    }

    public static List<String> getModels()
    {
        List<String> models = new ArrayList<String>();
        File folder = new File(CommonProxy.configFolder, "models");

        if (folder == null || !folder.isDirectory())
        {
            return models;
        }

        try
        {
            Files.walk(folder.toPath()).filter(Files::isRegularFile)
                .filter(path -> path.toString().toLowerCase().endsWith(".json"))
                .forEach(path -> models.add(folder.toPath().relativize(path).toString().replace('\\', '/')));
        }
        catch (IOException ignored)
        {
        }

        Collections.sort(models);

        return models;
    }

    private static void collect(Set<Identifier> result, File folder, String prefix)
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

                    try
                    {
                        result.add(new Identifier(CustomBlockPack.MODEL_NS, CustomBlockPack.MODEL_TEXTURE_PREFIX + prefix + relative));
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

    /**
     * Finds the PNG that belongs to a config JSON model: first the textures
     * declared inside the model (Blockbench uses paths like "block/benz"),
     * then files next to the model with the same name (including "benz (1).json" -> "benz.png").
     */
    public static Identifier getModelTexture(String model)
    {
        File config = CommonProxy.configFolder;

        if (config == null || model == null || model.trim().isEmpty())
        {
            return null;
        }

        File root = new File(config, "models");
        File modelFile = CustomBlockPack.resolveModelFile(model, false);

        if (modelFile == null || !modelFile.isFile())
        {
            modelFile = safeChild(new File(root, "blocks"), model.trim().replace('\\', '/'));

            if (modelFile == null || !modelFile.isFile())
            {
                return null;
            }
        }

        File folder = modelFile.getParentFile();
        File found = null;

        try
        {
            String text = new String(Files.readAllBytes(modelFile.toPath()), StandardCharsets.UTF_8);
            JsonElement parsed = new JsonParser().parse(text);

            if (parsed != null && parsed.isJsonObject())
            {
                JsonObject object = parsed.getAsJsonObject();
                JsonElement texturesElement = object.get("textures");

                if (texturesElement != null && texturesElement.isJsonObject())
                {
                    for (Map.Entry<String, JsonElement> entry : texturesElement.getAsJsonObject().entrySet())
                    {
                        String value = entry.getValue().isJsonPrimitive()
                            ? entry.getValue().getAsString() : "";

                        found = resolveModelTextureCandidate(root, folder, value);

                        if (found != null)
                        {
                            break;
                        }
                    }
                }
            }
        }
        catch (Exception ignored)
        {
        }

        if (found == null)
        {
            String name = modelFile.getName();
            int dot = name.lastIndexOf('.');

            if (dot > 0)
            {
                name = name.substring(0, dot);
            }

            String stripped = name.replaceFirst("\\s*\\(\\d+\\)$", "");
            File[] candidates = {
                new File(folder, name + ".png"),
                new File(folder, stripped + ".png"),
                new File(root, name + ".png"),
                new File(root, stripped + ".png")
            };

            for (File candidate : candidates)
            {
                if (candidate.isFile())
                {
                    found = candidate;
                    break;
                }
            }
        }

        if (found == null)
        {
            return null;
        }

        try
        {
            String relative = root.toPath().relativize(found.toPath()).toString().replace('\\', '/');

            return new Identifier(CustomBlockPack.MODEL_NS,
                CustomBlockPack.MODEL_TEXTURE_PREFIX + "models/" + relative);
        }
        catch (Exception ignored)
        {
            return null;
        }
    }

    private static File resolveModelTextureCandidate(File root, File modelFolder, String raw)
    {
        if (raw == null)
        {
            return null;
        }

        String value = raw.trim();

        if (value.isEmpty() || value.startsWith("#"))
        {
            return null;
        }

        int colon = value.indexOf(':');

        if (colon >= 0)
        {
            String namespace = value.substring(0, colon);

            /* Models in config/mappet/models/blocks usually use vanilla-style
               relative names without a namespace; skip external mod textures. */
            if (!"minecraft".equals(namespace))
            {
                return null;
            }

            value = value.substring(colon + 1);
        }

        while (value.startsWith("/"))
        {
            value = value.substring(1);
        }

        if (value.startsWith("textures/"))
        {
            value = value.substring("textures/".length());
        }

        if (value.toLowerCase().endsWith(".png"))
        {
            value = value.substring(0, value.length() - 4);
        }

        int slash = value.lastIndexOf('/');
        String fileName = slash >= 0 ? value.substring(slash + 1) : value;
        String withoutBlock = value.startsWith("block/") ? value.substring("block/".length()) : value;
        File[] candidates = {
            safeChild(modelFolder, value + ".png"),
            safeChild(modelFolder, fileName + ".png"),
            safeChild(modelFolder, withoutBlock + ".png"),
            safeChild(root, value + ".png"),
            safeChild(root, fileName + ".png"),
            safeChild(root, withoutBlock + ".png")
        };

        for (File candidate : candidates)
        {
            if (candidate != null && candidate.isFile())
            {
                return candidate;
            }
        }

        return null;
    }

    private static File safeChild(File root, String relative)
    {
        if (root == null || relative == null || relative.isEmpty() || relative.contains(".."))
        {
            return null;
        }

        try
        {
            File file = new File(root, relative);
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

    /** True when a config model PNG contains any non-opaque pixel. */
    public static boolean hasAlpha(Identifier texture)
    {
        if (texture == null || !CustomBlockPack.MODEL_NS.equals(texture.getNamespace()))
        {
            return false;
        }

        String path = texture.getPath();

        if (!path.startsWith(CustomBlockPack.MODEL_TEXTURE_PREFIX))
        {
            return false;
        }

        String relative = path.substring(CustomBlockPack.MODEL_TEXTURE_PREFIX.length());

        if (relative.toLowerCase().endsWith(".png"))
        {
            relative = relative.substring(0, relative.length() - 4);
        }

        File config = CommonProxy.configFolder;

        if (config == null)
        {
            return false;
        }

        File modelsRoot = new File(config, "models");
        File file = null;

        if (relative.startsWith("models/"))
        {
            String texturePath = relative.substring("models/".length()) + ".png";

            file = safeChild(modelsRoot, texturePath);

            if (file == null || !file.isFile())
            {
                file = safeChild(new File(modelsRoot, "blocks"), texturePath);
            }
        }
        else if (relative.startsWith("blockbuster/"))
        {
            file = safeChild(new File(new File(config, "blockbuster"), "models"),
                relative.substring("blockbuster/".length()) + ".png");
        }
        else if (relative.startsWith("chameleon/"))
        {
            file = safeChild(new File(new File(config, "chameleon"), "models"),
                relative.substring("chameleon/".length()) + ".png");
        }

        if (file == null || !file.isFile())
        {
            return false;
        }

        String cacheKey = file.getAbsolutePath() + "|" + file.lastModified() + "|" + file.length();
        Boolean cached;

        synchronized (ALPHA_CACHE)
        {
            cached = ALPHA_CACHE.get(cacheKey);
        }

        if (cached != null)
        {
            return cached;
        }

        boolean result = scanAlpha(file);

        synchronized (ALPHA_CACHE)
        {
            ALPHA_CACHE.put(cacheKey, result);
        }

        return result;
    }

    private static boolean scanAlpha(File file)
    {
        try
        {
            BufferedImage image = javax.imageio.ImageIO.read(file);

            if (image == null || !image.getColorModel().hasAlpha())
            {
                return false;
            }

            for (int y = 0; y < image.getHeight(); y++)
            {
                for (int x = 0; x < image.getWidth(); x++)
                {
                    if ((image.getRGB(x, y) >>> 24) < 255)
                    {
                        return true;
                    }
                }
            }
        }
        catch (Throwable ignored)
        {
            /* If image decoding is unavailable, assume transparency so cutout still renders the model. */
            return true;
        }

        return false;
    }
}
