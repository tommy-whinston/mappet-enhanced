package mchorse.mappet.client.renders.block;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mchorse.mappet.CommonProxy;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Computes one bounding box per element of a config JSON model, in block units
 * (0..1 for a 16x16x16 pixel model), matching vanilla's element rotations and
 * rescale behavior from {@code BakedQuadFactory#rotateVertex}. Zero-thickness
 * elements (such as flat decals) are skipped, like CustomVehicles' fuel pump
 * hitbox.
 */
public final class CustomModelBounds
{
    private static final double MIN_COORD = -1D;
    private static final double MAX_COORD = 2D;
    private static final double DEGENERATE_EPSILON = 1.0E-6D;

    private CustomModelBounds() {}

    public record Bounds(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {}

    /**
     * Returns the per-element boxes of the model, or null when the model is
     * missing, has no elements or cannot be parsed.
     */
    public static List<Bounds> computeBoxes(String model)
    {
        File config = CommonProxy.configFolder;

        if (config == null || model == null || model.trim().isEmpty())
        {
            return null;
        }

        File root = new File(config, "models/blocks");
        String path = model.trim().replace('\\', '/');

        if (path.startsWith("/") || path.contains(".."))
        {
            return null;
        }

        File configRoot = mchorse.mappet.client.CustomBlockPack.configRootFolder();

        if (path.startsWith("blockbuster/"))
        {
            root = new File(new File(configRoot, "blockbuster"), "models");
        }
        else if (path.startsWith("chameleon/"))
        {
            root = new File(new File(configRoot, "chameleon"), "models");
        }

        /* Model paths chosen in the editor are relative to config/mappet/models
           (e.g. "blocks/benz.json"), while older configs store them relative to
           models/blocks ("benz.json"). resolveModelFile handles both layouts. */
        File file = mchorse.mappet.client.CustomBlockPack.resolveModelFile(model, false);

        if (file == null || !file.isFile())
        {
            return null;
        }

        if (ConfigMeshParser.isMeshKind(ConfigMeshParser.detect(file)))
        {
            ConfigMesh mesh = ConfigMeshParser.parseMesh(file);

            if (mesh == null)
            {
                return null;
            }

            double minX = floorClamp(mesh.minX);
            double minY = floorClamp(mesh.minY);
            double minZ = floorClamp(mesh.minZ);
            double maxX = ceilClamp(mesh.maxX);
            double maxY = ceilClamp(mesh.maxY);
            double maxZ = ceilClamp(mesh.maxZ);

            return maxX > minX && maxY > minY && maxZ > minZ
                ? List.of(new Bounds(minX, minY, minZ, maxX, maxY, maxZ)) : null;
        }

        try
        {
            String text = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            JsonElement parsed = new JsonParser().parse(text);

            if (parsed == null || !parsed.isJsonObject())
            {
                return null;
            }

            Set<String> visited = new HashSet<String>();
            visited.add("root:" + path.toLowerCase(Locale.ROOT));

            JsonArray elements = findElements(root, parsed.getAsJsonObject(), visited, 0);

            if (elements == null)
            {
                return null;
            }

            List<Bounds> boxes = new ArrayList<Bounds>();
            boolean any = false;

            for (JsonElement rawElement : elements)
            {
                if (rawElement == null || !rawElement.isJsonObject())
                {
                    continue;
                }

                JsonObject element = rawElement.getAsJsonObject();
                double[] from = readVector(element.get("from"));
                double[] to = readVector(element.get("to"));

                if (from == null || to == null)
                {
                    continue;
                }

                double x0 = Math.min(from[0], to[0]);
                double y0 = Math.min(from[1], to[1]);
                double z0 = Math.min(from[2], to[2]);
                double x1 = Math.max(from[0], to[0]);
                double y1 = Math.max(from[1], to[1]);
                double z1 = Math.max(from[2], to[2]);

                any = true;

                /* Flat planes (zero size on an axis) have no volume even after
                   rotation and should not add collision boxes. */
                if (x1 - x0 <= DEGENERATE_EPSILON
                    || y1 - y0 <= DEGENERATE_EPSILON
                    || z1 - z0 <= DEGENERATE_EPSILON)
                {
                    continue;
                }

                ElementRotation rotation = readRotation(element.get("rotation"));
                double minX = Double.POSITIVE_INFINITY;
                double minY = Double.POSITIVE_INFINITY;
                double minZ = Double.POSITIVE_INFINITY;
                double maxX = Double.NEGATIVE_INFINITY;
                double maxY = Double.NEGATIVE_INFINITY;
                double maxZ = Double.NEGATIVE_INFINITY;

                for (int corner = 0; corner < 8; corner++)
                {
                    double px = (corner & 1) != 0 ? x1 : x0;
                    double py = (corner & 2) != 0 ? y1 : y0;
                    double pz = (corner & 4) != 0 ? z1 : z0;

                    if (rotation != null)
                    {
                        double[] rotated = rotation.apply(px, py, pz);
                        px = rotated[0];
                        py = rotated[1];
                        pz = rotated[2];
                    }

                    px /= 16D;
                    py /= 16D;
                    pz /= 16D;

                    minX = Math.min(minX, px);
                    minY = Math.min(minY, py);
                    minZ = Math.min(minZ, pz);
                    maxX = Math.max(maxX, px);
                    maxY = Math.max(maxY, py);
                    maxZ = Math.max(maxZ, pz);
                }

                minX = floorClamp(minX);
                minY = floorClamp(minY);
                minZ = floorClamp(minZ);
                maxX = ceilClamp(maxX);
                maxY = ceilClamp(maxY);
                maxZ = ceilClamp(maxZ);

                if (maxX > minX && maxY > minY && maxZ > minZ)
                {
                    boxes.add(new Bounds(minX, minY, minZ, maxX, maxY, maxZ));
                }
            }

            return any ? boxes : null;
        }
        catch (Throwable ignored)
        {
            return null;
        }
    }

    private static double floorClamp(double value)
    {
        double rounded = Math.floor(value * 10000D + 1.0E-7D) / 10000D;

        return Math.max(MIN_COORD, Math.min(MAX_COORD, rounded));
    }

    private static double ceilClamp(double value)
    {
        double rounded = Math.ceil(value * 10000D - 1.0E-7D) / 10000D;

        return Math.max(MIN_COORD, Math.min(MAX_COORD, rounded));
    }

    private static JsonArray findElements(File root, JsonObject model, Set<String> visited, int depth)
    {
        if (model == null || depth > 32)
        {
            return null;
        }

        JsonElement elements = model.get("elements");

        if (elements != null && elements.isJsonArray())
        {
            return elements.getAsJsonArray();
        }

        JsonElement parentElement = model.get("parent");

        if (parentElement == null || !parentElement.isJsonPrimitive())
        {
            return null;
        }

        String parent = parentElement.getAsString();
        JsonObject parentModel = loadParent(root, parent, visited);

        return findElements(root, parentModel, visited, depth + 1);
    }

    private static JsonObject loadParent(File root, String parent, Set<String> visited)
    {
        if (parent == null)
        {
            return null;
        }

        String value = parent.trim();

        if (value.isEmpty() || !visited.add(value.toLowerCase(Locale.ROOT)))
        {
            return null;
        }

        if (value.startsWith("mappet:block/custom/") || value.startsWith("block/custom/"))
        {
            return null;
        }

        Identifier parentId = Identifier.tryParse(value.contains(":") ? value : "minecraft:" + value);

        if (mchorse.mappet.api.blocks.CustomContentHelper.isGeneratedBlockModelId(parentId))
        {
            return null;
        }

        String namespace = "minecraft";
        String path = value;
        int colon = value.indexOf(':');

        if (colon >= 0)
        {
            namespace = value.substring(0, colon);
            path = value.substring(colon + 1);
        }

        while (path.startsWith("/"))
        {
            path = path.substring(1);
        }

        if (path.endsWith(".json"))
        {
            path = path.substring(0, path.length() - 5);
        }

        if (path.isEmpty() || path.contains(".."))
        {
            return null;
        }

        /* A parent stored next to the config model (models/blocks) or directly in models/. */
        if (colon < 0 || "minecraft".equals(namespace) || "mp.models".equals(namespace))
        {
            JsonObject parsed = parseFile(safeChild(root, path + ".json"));

            if (parsed == null && CommonProxy.configFolder != null)
            {
                parsed = parseFile(safeChild(new File(CommonProxy.configFolder, "models"), path + ".json"));
            }

            if (parsed != null)
            {
                return parsed;
            }
        }

        try
        {
            MinecraftClient mc = MinecraftClient.getInstance();

            if (mc == null || mc.getResourceManager() == null)
            {
                return null;
            }

            Identifier id = new Identifier(namespace, "models/" + path + ".json");
            Optional<Resource> resource = mc.getResourceManager().getResource(id);

            if (resource.isEmpty())
            {
                return null;
            }

            try (java.io.Reader reader = resource.get().getReader())
            {
                JsonElement parsed = new JsonParser().parse(reader);

                return parsed != null && parsed.isJsonObject() ? parsed.getAsJsonObject() : null;
            }
        }
        catch (Throwable ignored)
        {
            return null;
        }
    }

    private static JsonObject parseFile(File file)
    {
        if (file == null || !file.isFile())
        {
            return null;
        }

        try
        {
            String text = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            JsonElement parsed = new JsonParser().parse(text);

            return parsed != null && parsed.isJsonObject() ? parsed.getAsJsonObject() : null;
        }
        catch (Throwable ignored)
        {
            return null;
        }
    }

    private static double[] readVector(JsonElement element)
    {
        if (element == null || !element.isJsonArray())
        {
            return null;
        }

        JsonArray array = element.getAsJsonArray();

        if (array.size() < 3)
        {
            return null;
        }

        try
        {
            return new double[] {
                array.get(0).getAsDouble(),
                array.get(1).getAsDouble(),
                array.get(2).getAsDouble()
            };
        }
        catch (Throwable ignored)
        {
            return null;
        }
    }

    private static ElementRotation readRotation(JsonElement element)
    {
        if (element == null || !element.isJsonObject())
        {
            return null;
        }

        JsonObject object = element.getAsJsonObject();
        double[] origin = readVector(object.get("origin"));

        if (origin == null)
        {
            return null;
        }

        JsonElement axisElement = object.get("axis");

        if (axisElement == null || !axisElement.isJsonPrimitive())
        {
            return null;
        }

        String axis = axisElement.getAsString().toLowerCase(Locale.ROOT);

        if (!"x".equals(axis) && !"y".equals(axis) && !"z".equals(axis))
        {
            return null;
        }

        double angle = 0D;

        try
        {
            JsonElement angleElement = object.get("angle");

            if (angleElement != null && angleElement.isJsonPrimitive())
            {
                angle = angleElement.getAsDouble();
            }
        }
        catch (Throwable ignored)
        {
            angle = 0D;
        }

        if (angle == 0D)
        {
            return null;
        }

        boolean rescale = false;

        try
        {
            JsonElement rescaleElement = object.get("rescale");

            if (rescaleElement != null && rescaleElement.isJsonPrimitive())
            {
                rescale = rescaleElement.getAsBoolean();
            }
        }
        catch (Throwable ignored)
        {
            rescale = false;
        }

        return new ElementRotation(origin, axis, angle, rescale);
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

    private record ElementRotation(double[] origin, String axis, double angle, boolean rescale)
    {
        double[] apply(double px, double py, double pz)
        {
            double x = px - this.origin[0];
            double y = py - this.origin[1];
            double z = pz - this.origin[2];
            double radians = Math.toRadians(this.angle);
            double cos = Math.cos(radians);
            double sin = Math.sin(radians);
            double rx;
            double ry;
            double rz;

            switch (this.axis)
            {
                case "x" ->
                {
                    rx = x;
                    ry = y * cos - z * sin;
                    rz = y * sin + z * cos;
                }
                case "y" ->
                {
                    rx = x * cos + z * sin;
                    ry = y;
                    rz = -x * sin + z * cos;
                }
                default ->
                {
                    rx = x * cos - y * sin;
                    ry = x * sin + y * cos;
                    rz = z;
                }
            }

            /* Vanilla BakedQuadFactory rotates first and then rescales the
               two axes perpendicular to the rotation axis. */
            if (this.rescale)
            {
                double reference = Math.abs(Math.abs(this.angle) - 22.5D) < 1.0E-4D ? 22.5D : 45D;
                double factor = 1D / Math.cos(Math.toRadians(reference));

                switch (this.axis)
                {
                    case "x" ->
                    {
                        ry *= factor;
                        rz *= factor;
                    }
                    case "y" ->
                    {
                        rx *= factor;
                        rz *= factor;
                    }
                    default ->
                    {
                        rx *= factor;
                        ry *= factor;
                    }
                }
            }

            return new double[] {rx + this.origin[0], ry + this.origin[1], rz + this.origin[2]};
        }
    }
}
