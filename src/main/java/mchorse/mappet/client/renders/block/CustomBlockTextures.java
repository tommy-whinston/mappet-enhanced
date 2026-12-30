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
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Collects textures selectable for custom blocks and texture blocks. */
public final class CustomBlockTextures
{
    private static final Map<String, Boolean> ALPHA_CACHE = new HashMap<String, Boolean>();
    private static final String[] MODEL_PICKER_PREFIXES = {
        "JSON: ", "OBJ: ", "Blockbuster: ", "Chameleon: "
    };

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

        File configRoot = CustomBlockPack.configRootFolder();

        collect(result, models, "models/");
        collect(result, new File(new File(configRoot, "blockbuster"), "models"), "blockbuster/");
        collect(result, new File(new File(configRoot, "chameleon"), "models"), "chameleon/");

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
            try (java.util.stream.Stream<java.nio.file.Path> paths = Files.walk(folder.toPath()))
            {
                paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().toLowerCase().endsWith(".png"))
                    .forEach(path -> {
                        String relative = folder.toPath().relativize(path).toString().replace('\\', '/');

                        try
                        {
                            Identifier id = CustomBlockPack.modelTextureIdentifier("models/", "armor/" + relative);

                            if (id != null)
                            {
                                result.add(id);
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

        return result;
    }

    public static List<String> getModels()
    {
        List<String> models = new ArrayList<String>();
        File config = CommonProxy.configFolder;

        if (config == null)
        {
            return models;
        }

        File configRoot = CustomBlockPack.configRootFolder();

        collectModels(models, new File(config, "models"), "", true, false);
        collectModels(models, new File(new File(configRoot, "blockbuster"), "models"), "blockbuster/", true, true);
        collectModels(models, new File(new File(configRoot, "chameleon"), "models"), "chameleon/", false, true);

        Collections.sort(models);

        return models;
    }

    private static void collectModels(List<String> models, File folder, String prefix, boolean allowObj, boolean requireKnown)
    {
        if (folder == null || !folder.isDirectory())
        {
            return;
        }

        try (java.util.stream.Stream<java.nio.file.Path> paths = Files.walk(folder.toPath()))
        {
            paths.filter(Files::isRegularFile)
                .forEach(path -> {
                    File file = path.toFile();
                    String lower = file.getName().toLowerCase(Locale.ROOT);
                    boolean json = lower.endsWith(".json");
                    boolean obj = lower.endsWith(".obj");

                    if (!json && !(allowObj && obj))
                    {
                        return;
                    }

                    if (requireKnown && ConfigMeshParser.detect(file) == ConfigMeshParser.Kind.UNKNOWN)
                    {
                        return;
                    }

                    models.add(prefix + folder.toPath().relativize(path).toString().replace('\\', '/'));
                });
        }
        catch (IOException ignored)
        {
        }
    }

    private static void collect(Set<Identifier> result, File folder, String prefix)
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

                    try
                    {
                        Identifier id = CustomBlockPack.modelTextureIdentifier(prefix, relative);

                        if (id != null)
                        {
                            result.add(id);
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

    /**
     * Finds the PNG that belongs to a config model: OBJ material libs, Chameleon
     * skins, Blockbuster default/textures, or vanilla JSON textures, followed by
     * same-name and folder fallbacks.
     */
    public static Identifier getModelTexture(String model)
    {
        File config = CommonProxy.configFolder;

        if (config == null || model == null || model.trim().isEmpty())
        {
            return null;
        }

        String normalized = model.trim().replace('\\', '/');
        File configRoot = CustomBlockPack.configRootFolder();
        File root;
        String rootPrefix;

        if (normalized.startsWith("blockbuster/"))
        {
            root = new File(new File(configRoot, "blockbuster"), "models");
            rootPrefix = "blockbuster/";
        }
        else if (normalized.startsWith("chameleon/"))
        {
            root = new File(new File(configRoot, "chameleon"), "models");
            rootPrefix = "chameleon/";
        }
        else
        {
            root = new File(config, "models");
            rootPrefix = "models/";
        }

        File modelFile = CustomBlockPack.resolveModelFile(model, false);

        if ((modelFile == null || !modelFile.isFile()) && "models/".equals(rootPrefix))
        {
            modelFile = safeChild(new File(root, "blocks"), normalized);

            if (modelFile == null || !modelFile.isFile())
            {
                modelFile = null;
            }
        }

        if (modelFile == null || !modelFile.isFile())
        {
            return null;
        }

        File folder = modelFile.getParentFile();

        if (folder == null)
        {
            return null;
        }

        ConfigMeshParser.Kind kind = ConfigMeshParser.detect(modelFile);
        File found;

        if (kind == ConfigMeshParser.Kind.OBJ)
        {
            found = findObjTexture(root, folder, modelFile);
        }
        else if (kind == ConfigMeshParser.Kind.CHAMELEON)
        {
            found = findChameleonTexture(root, folder, modelFile);
        }
        else if (kind == ConfigMeshParser.Kind.BLOCKBUSTER)
        {
            found = findBlockbusterTexture(root, folder, modelFile);
        }
        else
        {
            found = findVanillaTexture(root, folder, modelFile);
        }

        if (found == null)
        {
            return null;
        }

        try
        {
            String relative = root.toPath().relativize(found.toPath()).toString().replace('\\', '/');

            return CustomBlockPack.modelTextureIdentifier(rootPrefix, relative);
        }
        catch (Exception ignored)
        {
            return null;
        }
    }

    private static File findVanillaTexture(File root, File folder, File modelFile)
    {
        File found = null;
        JsonObject object = readJsonObject(modelFile);

        if (object != null)
        {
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

        if (found != null)
        {
            return found;
        }

        found = findSameNamePng(folder, root, modelFile, true);

        if (found != null)
        {
            return found;
        }

        found = pickPng(new File(folder, "skins"));

        if (found != null)
        {
            return found;
        }

        return pickPng(folder);
    }

    private static File findChameleonTexture(File root, File folder, File modelFile)
    {
        File found = pickPng(new File(folder, "skins"));

        if (found != null)
        {
            return found;
        }

        found = findSameNamePng(folder, root, modelFile, false);

        if (found != null)
        {
            return found;
        }

        return pickPng(folder);
    }

    private static File findBlockbusterTexture(File root, File folder, File modelFile)
    {
        File found = null;
        JsonObject object = readJsonObject(modelFile);

        if (object != null)
        {
            JsonElement defaultElement = object.get("default");

            if (defaultElement != null && defaultElement.isJsonPrimitive())
            {
                try
                {
                    found = resolveBlockbusterDefault(root, folder, defaultElement.getAsString());
                }
                catch (Exception ignored)
                {
                }
            }

            if (found == null)
            {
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

        if (found != null)
        {
            return found;
        }

        found = findSameNamePng(folder, root, modelFile, true);

        if (found != null)
        {
            return found;
        }

        found = pickPng(new File(folder, "skins"));

        if (found != null)
        {
            return found;
        }

        return pickPng(folder);
    }

    private static File findObjTexture(File root, File folder, File modelFile)
    {
        File found = findObjMaterialTexture(root, folder, modelFile);

        if (found != null)
        {
            return found;
        }

        found = findSameNamePng(folder, root, modelFile, false);

        if (found != null)
        {
            return found;
        }

        found = pickPng(new File(folder, "skins"));

        if (found != null)
        {
            return found;
        }

        return pickPng(folder);
    }

    private static File findObjMaterialTexture(File root, File modelFolder, File objFile)
    {
        List<String> lines;

        try
        {
            lines = Files.readAllLines(objFile.toPath(), StandardCharsets.UTF_8);
        }
        catch (Exception ignored)
        {
            return null;
        }

        for (String rawLine : lines)
        {
            String line = rawLine == null ? "" : rawLine.trim();

            if (!line.startsWith("mtllib"))
            {
                continue;
            }

            if (line.length() > "mtllib".length() && !Character.isWhitespace(line.charAt("mtllib".length())))
            {
                continue;
            }

            String rest = stripQuotes(line.substring("mtllib".length()));

            if (rest.isEmpty())
            {
                continue;
            }

            List<File> mtlFiles = new ArrayList<File>();
            File direct = resolveObjFile(root, modelFolder, rest);

            if (direct != null)
            {
                mtlFiles.add(direct);
            }
            else
            {
                for (String token : rest.split("\\s+"))
                {
                    File mtlFile = resolveObjFile(root, modelFolder, token);

                    if (mtlFile != null && !mtlFiles.contains(mtlFile))
                    {
                        mtlFiles.add(mtlFile);
                    }
                }
            }

            for (File mtlFile : mtlFiles)
            {
                File texture = findMtlTexture(root, modelFolder, mtlFile);

                if (texture != null)
                {
                    return texture;
                }
            }
        }

        return null;
    }

    private static File resolveObjFile(File root, File modelFolder, String raw)
    {
        String value = stripQuotes(raw).replace('\\', '/');

        if (value.isEmpty() || value.contains(".."))
        {
            return null;
        }

        String fileName = value.substring(value.lastIndexOf('/') + 1);
        File[] candidates = {
            safeChild(modelFolder, value),
            safeChild(modelFolder, fileName),
            safeChild(root, value),
            safeChild(root, fileName)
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

    private static File findMtlTexture(File root, File modelFolder, File mtlFile)
    {
        List<String> lines;

        try
        {
            lines = Files.readAllLines(mtlFile.toPath(), StandardCharsets.UTF_8);
        }
        catch (Exception ignored)
        {
            return null;
        }

        for (String rawLine : lines)
        {
            String line = rawLine == null ? "" : rawLine.trim();

            if (!line.startsWith("map_Kd"))
            {
                continue;
            }

            if (line.length() > "map_Kd".length() && !Character.isWhitespace(line.charAt("map_Kd".length())))
            {
                continue;
            }

            String rest = stripQuotes(line.substring("map_Kd".length()));

            if (rest.isEmpty())
            {
                continue;
            }

            File found = resolveObjTexture(root, modelFolder, rest);

            if (found != null)
            {
                return found;
            }
        }

        return null;
    }

    private static File resolveObjTexture(File root, File modelFolder, String raw)
    {
        String value = stripQuotes(raw).replace('\\', '/');

        if (value.isEmpty() || value.startsWith("#"))
        {
            return null;
        }

        File found = resolveObjTexturePath(root, modelFolder, value);

        if (found != null)
        {
            return found;
        }

        for (String token : value.split("\\s+"))
        {
            found = resolveObjTexturePath(root, modelFolder, token);

            if (found != null)
            {
                return found;
            }
        }

        return null;
    }

    private static File resolveObjTexturePath(File root, File modelFolder, String raw)
    {
        String value = stripQuotes(raw).replace('\\', '/');

        while (value.startsWith("./"))
        {
            value = value.substring(2);
        }

        while (value.startsWith("/"))
        {
            value = value.substring(1);
        }

        if (value.isEmpty() || value.contains(".."))
        {
            return null;
        }

        String fileName = value.substring(value.lastIndexOf('/') + 1);
        List<String> names = new ArrayList<String>();

        names.add(value);

        if (!value.toLowerCase(Locale.ROOT).endsWith(".png"))
        {
            names.add(value + ".png");
        }

        if (!fileName.isEmpty() && !names.contains(fileName))
        {
            names.add(fileName);

            if (!fileName.toLowerCase(Locale.ROOT).endsWith(".png"))
            {
                names.add(fileName + ".png");
            }
        }

        File[] folders = {
            modelFolder,
            new File(modelFolder, "skins"),
            root,
            new File(root, "skins")
        };

        for (File folder : folders)
        {
            for (String name : names)
            {
                File candidate = safeChild(folder, name);

                if (candidate != null && candidate.isFile()
                    && candidate.getName().toLowerCase(Locale.ROOT).endsWith(".png"))
                {
                    return candidate;
                }
            }
        }

        return null;
    }

    private static File resolveBlockbusterDefault(File root, File modelFolder, String raw)
    {
        if (raw == null)
        {
            return null;
        }

        String value = stripQuotes(raw).replace('\\', '/');

        if (value.isEmpty() || value.startsWith("#"))
        {
            return null;
        }

        int colon = value.indexOf(':');

        if (colon >= 0)
        {
            value = value.substring(colon + 1);
        }

        while (value.startsWith("/"))
        {
            value = value.substring(1);
        }

        if (value.isEmpty() || value.contains(".."))
        {
            return null;
        }

        String fileName = value.substring(value.lastIndexOf('/') + 1);
        List<String> names = new ArrayList<String>();

        names.add(value);

        if (!value.toLowerCase(Locale.ROOT).endsWith(".png"))
        {
            names.add(value + ".png");
        }

        if (!fileName.isEmpty() && !names.contains(fileName))
        {
            names.add(fileName);

            if (!fileName.toLowerCase(Locale.ROOT).endsWith(".png"))
            {
                names.add(fileName + ".png");
            }
        }

        File[] folders = {
            root,
            modelFolder,
            new File(modelFolder, "skins"),
            new File(root, "skins")
        };

        for (File folder : folders)
        {
            for (String name : names)
            {
                File candidate = safeChild(folder, name);

                if (candidate != null && candidate.isFile()
                    && candidate.getName().toLowerCase(Locale.ROOT).endsWith(".png"))
                {
                    return candidate;
                }
            }
        }

        return null;
    }

    private static File findSameNamePng(File modelFolder, File root, File modelFile, boolean includeRoot)
    {
        if (modelFile == null)
        {
            return null;
        }

        String name = modelFile.getName();
        String lowerName = name.toLowerCase(Locale.ROOT);

        if (lowerName.endsWith(".geo.json"))
        {
            name = name.substring(0, name.length() - ".geo.json".length());
        }
        else
        {
            int dot = name.lastIndexOf('.');

            if (dot > 0)
            {
                name = name.substring(0, dot);
            }
        }

        String stripped = name.replaceFirst("\\s*\\(\\d+\\)$", "");
        List<File> candidates = new ArrayList<File>();

        candidates.add(safeChild(modelFolder, name + ".png"));
        candidates.add(safeChild(modelFolder, stripped + ".png"));

        if (includeRoot)
        {
            candidates.add(safeChild(root, name + ".png"));
            candidates.add(safeChild(root, stripped + ".png"));
        }

        for (File candidate : candidates)
        {
            if (candidate != null && candidate.isFile())
            {
                return candidate;
            }
        }

        return null;
    }

    private static File pickPng(File folder)
    {
        if (folder == null || !folder.isDirectory())
        {
            return null;
        }

        File[] files = folder.listFiles();

        if (files == null)
        {
            return null;
        }

        List<File> pngs = new ArrayList<File>();

        for (File file : files)
        {
            if (file != null && file.isFile() && file.getName().toLowerCase(Locale.ROOT).endsWith(".png"))
            {
                pngs.add(file);
            }
        }

        if (pngs.isEmpty())
        {
            return null;
        }

        Collections.sort(pngs, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));

        for (File file : pngs)
        {
            if ("texture.png".equals(file.getName().toLowerCase(Locale.ROOT)))
            {
                return file;
            }
        }

        for (File file : pngs)
        {
            if (file.getName().toLowerCase(Locale.ROOT).contains("close"))
            {
                return file;
            }
        }

        return pngs.get(0);
    }

    private static JsonObject readJsonObject(File file)
    {
        try
        {
            String text = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            JsonElement parsed = new JsonParser().parse(text);

            if (parsed != null && parsed.isJsonObject())
            {
                return parsed.getAsJsonObject();
            }
        }
        catch (Exception ignored)
        {
        }

        return null;
    }

    private static String stripQuotes(String raw)
    {
        if (raw == null)
        {
            return "";
        }

        String value = raw.trim();

        if (value.length() >= 2)
        {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);

            if ((first == '"' && last == '"') || (first == '\'' && last == '\''))
            {
                value = value.substring(1, value.length() - 1).trim();
            }
        }

        return value;
    }

    public static String modelKindLabel(String model)
    {
        String value = model == null ? "" : model.trim();
        String lower = value.toLowerCase(Locale.ROOT);

        if (lower.endsWith(".obj"))
        {
            return "OBJ";
        }

        if (!value.isEmpty())
        {
            File file = CustomBlockPack.resolveModelFile(value, false);

            if (file != null && file.isFile())
            {
                ConfigMeshParser.Kind kind = ConfigMeshParser.detect(file);

                if (kind == ConfigMeshParser.Kind.CHAMELEON)
                {
                    return "Chameleon";
                }
                else if (kind == ConfigMeshParser.Kind.BLOCKBUSTER)
                {
                    return "Blockbuster";
                }
                else if (kind == ConfigMeshParser.Kind.VANILLA_JSON)
                {
                    return "JSON";
                }
                else if (kind == ConfigMeshParser.Kind.OBJ)
                {
                    return "OBJ";
                }
            }
        }

        if (lower.startsWith("chameleon/") || lower.endsWith(".geo.json"))
        {
            return "Chameleon";
        }

        if (lower.startsWith("blockbuster/"))
        {
            return "Blockbuster";
        }

        return "JSON";
    }

    public static String modelPickerLabel(String model)
    {
        String value = model == null ? "" : model;

        return modelKindLabel(value) + ": " + value;
    }

    public static boolean isModelPickerLabel(String label)
    {
        if (label == null)
        {
            return false;
        }

        for (String prefix : MODEL_PICKER_PREFIXES)
        {
            if (label.startsWith(prefix))
            {
                return true;
            }
        }

        return false;
    }

    public static String parseModelPickerLabel(String label)
    {
        if (label == null)
        {
            return null;
        }

        for (String prefix : MODEL_PICKER_PREFIXES)
        {
            if (label.startsWith(prefix))
            {
                return label.substring(prefix.length());
            }
        }

        return label;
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

        if (CommonProxy.configFolder == null)
        {
            return false;
        }

        String rel = path.substring(CustomBlockPack.MODEL_TEXTURE_PREFIX.length());

        if (!rel.toLowerCase(Locale.ROOT).endsWith(".png"))
        {
            rel += ".png";
        }

        File file = CustomBlockPack.configTextureFile(rel);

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
