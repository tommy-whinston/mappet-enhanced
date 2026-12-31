package mchorse.mappet.client.renders.block;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mchorse.mappet.CommonProxy;
import net.minecraft.util.math.Direction;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Parses non-vanilla config model files (Wavefront OBJ, Blockbuster limbs JSON
 * and Chameleon/Bedrock geo JSON) into a static mesh in block units.
 */
public final class ConfigMeshParser
{
    public enum Kind
    {
        VANILLA_JSON, OBJ, BLOCKBUSTER, CHAMELEON, UNKNOWN
    }

    private record CachedMesh(long modified, long size, ConfigMesh mesh) {}

    private record CachedKind(long modified, long size, Kind kind) {}

    private static final Map<String, CachedMesh> MESH_CACHE = new ConcurrentHashMap<String, CachedMesh>();
    private static final Map<String, CachedKind> KIND_CACHE = new ConcurrentHashMap<String, CachedKind>();
    private static final Map<String, Boolean> OVERSIZED_CACHE = new ConcurrentHashMap<String, Boolean>();
    private static final Map<String, Boolean> FULL_CUBE_CACHE = new ConcurrentHashMap<String, Boolean>();

    private ConfigMeshParser() {}

    public static void clearCache()
    {
        MESH_CACHE.clear();
        KIND_CACHE.clear();
        OVERSIZED_CACHE.clear();
        FULL_CUBE_CACHE.clear();
    }

    /** Whether the model fills the whole 0..1 block cell (missing/unparseable models count as full). */
    public static boolean isModelFullCube(String model)
    {
        String key = model == null ? "" : model.trim();

        if (key.isEmpty())
        {
            return true;
        }

        Boolean cached = FULL_CUBE_CACHE.get(key);

        if (cached != null)
        {
            return cached;
        }

        boolean result = true;

        try
        {
            File file = CommonProxy.resolveModelFile(key, false);

            if (file != null && file.isFile())
            {
                ConfigMesh mesh = parseMesh(file);

                if (mesh != null)
                {
                    final float eps = 1.0E-4F;

                    result = mesh.minX <= eps && mesh.minY <= eps && mesh.minZ <= eps
                        && mesh.maxX >= 1F - eps && mesh.maxY >= 1F - eps && mesh.maxZ >= 1F - eps;
                }
            }
        }
        catch (Throwable ignored)
        {
        }

        FULL_CUBE_CACHE.put(key, result);

        return result;
    }

    /** Whether the model extends outside one block cell; works on client and server. */
    public static boolean isModelOversized(String model)
    {
        String key = model == null ? "" : model.trim();

        if (key.isEmpty())
        {
            return false;
        }

        Boolean cached = OVERSIZED_CACHE.get(key);

        if (cached != null)
        {
            return cached;
        }

        boolean result = false;

        try
        {
            File file = CommonProxy.resolveModelFile(key, false);

            if (file != null && file.isFile())
            {
                ConfigMesh mesh = parseMesh(file);
                result = mesh != null && mesh.isOversized();
            }
        }
        catch (Throwable ignored)
        {
        }

        OVERSIZED_CACHE.put(key, result);

        return result;
    }

    public static Kind detect(File file)
    {
        if (file == null || !file.isFile())
        {
            return Kind.UNKNOWN;
        }

        String lower = file.getName().toLowerCase(Locale.ROOT);

        if (lower.endsWith(".obj"))
        {
            return Kind.OBJ;
        }

        if (!lower.endsWith(".json"))
        {
            return Kind.UNKNOWN;
        }

        if (lower.endsWith(".geo.json"))
        {
            return Kind.CHAMELEON;
        }

        String key = file.getAbsolutePath();
        long modified = file.lastModified();
        long size = file.length();
        CachedKind cached = KIND_CACHE.get(key);

        if (cached != null && cached.modified == modified && cached.size == size)
        {
            return cached.kind();
        }

        Kind kind = Kind.UNKNOWN;
        JsonObject root = readJson(file);

        if (root != null)
        {
            if (root.has("minecraft:geometry") && root.get("minecraft:geometry").isJsonArray())
            {
                kind = Kind.CHAMELEON;
            }
            else if (root.has("limbs") && root.get("limbs").isJsonObject())
            {
                kind = Kind.BLOCKBUSTER;
            }
            else if ((root.has("elements") && root.get("elements").isJsonArray()) || root.has("parent"))
            {
                kind = Kind.VANILLA_JSON;
            }
        }

        KIND_CACHE.put(key, new CachedKind(modified, size, kind));

        return kind;
    }

    public static boolean isMeshKind(Kind kind)
    {
        return kind == Kind.OBJ || kind == Kind.BLOCKBUSTER || kind == Kind.CHAMELEON;
    }

    /** Parsed mesh of a config model, or null when the file is not a supported model or cannot be parsed. */
    public static ConfigMesh parseMesh(File file)
    {
        Kind kind = detect(file);

        if (kind == Kind.UNKNOWN)
        {
            return null;
        }

        String key = file.getAbsolutePath();
        long modified = file.lastModified();
        long size = file.length();
        CachedMesh cached = MESH_CACHE.get(key);

        if (cached != null && cached.modified == modified && cached.size == size)
        {
            return cached.mesh;
        }

        ConfigMesh mesh;

        try
        {
            if (kind == Kind.OBJ)
            {
                mesh = parseObj(file);
            }
            else if (kind == Kind.CHAMELEON)
            {
                mesh = parseChameleon(file);
            }
            else if (kind == Kind.BLOCKBUSTER)
            {
                mesh = parseBlockbuster(file);
            }
            else
            {
                mesh = parseVanillaJson(file);
            }
        }
        catch (Throwable ignored)
        {
            mesh = null;
        }

        MESH_CACHE.put(key, new CachedMesh(modified, size, mesh));

        return mesh;
    }

    /* ------------------------------------------------------------------ */
    /* Shared mesh building                                                */
    /* ------------------------------------------------------------------ */

    /**
     * How raw model coordinates are mapped onto a block cell.
     */
    private enum OriginAnchor
    {
        /** Center the geometry bounds in X/Z and put its lowest point on Y=0. */
        BOUNDS,
        /** Blockbench Free/Generic model: origin is the block center in X/Z and the ground in Y. */
        BLOCKBENCH_FREE,
        /** Blockbench Java block/item model: coordinates already live in the 0..1 block cell. */
        BLOCKBENCH_BLOCK
    }

    private static final class MeshBuilder
    {
        final List<ConfigMesh.Quad> quads = new ArrayList<ConfigMesh.Quad>();

        void addQuad(ConfigMesh.Vertex[] vertices)
        {
            if (vertices == null || vertices.length != 4)
            {
                return;
            }

            float[] normal = faceNormal(vertices);

            if (normal == null)
            {
                return;
            }

            this.quads.add(new ConfigMesh.Quad(vertices, nearestDirection(normal[0], normal[1], normal[2])));
        }

        /** Whether the raw geometry fits into the regular 0..1 block cell in X/Z. */
        boolean fitsBlockCellXZ()
        {
            final float eps = 1.0E-4F;

            for (ConfigMesh.Quad quad : this.quads)
            {
                for (ConfigMesh.Vertex v : quad.vertices())
                {
                    if (v.x() < -eps || v.x() > 1F + eps || v.z() < -eps || v.z() > 1F + eps)
                    {
                        return false;
                    }
                }
            }

            return true;
        }

        ConfigMesh build(boolean normalize, boolean autoScalePixels)
        {
            return this.build(normalize, autoScalePixels, OriginAnchor.BOUNDS);
        }

        ConfigMesh build(boolean normalize, boolean autoScalePixels, OriginAnchor anchor)
        {
            if (this.quads.isEmpty())
            {
                return null;
            }

            float minX = Float.POSITIVE_INFINITY;
            float minY = Float.POSITIVE_INFINITY;
            float minZ = Float.POSITIVE_INFINITY;
            float maxX = Float.NEGATIVE_INFINITY;
            float maxY = Float.NEGATIVE_INFINITY;
            float maxZ = Float.NEGATIVE_INFINITY;

            for (ConfigMesh.Quad quad : this.quads)
            {
                for (ConfigMesh.Vertex v : quad.vertices())
                {
                    minX = Math.min(minX, v.x());
                    minY = Math.min(minY, v.y());
                    minZ = Math.min(minZ, v.z());
                    maxX = Math.max(maxX, v.x());
                    maxY = Math.max(maxY, v.y());
                    maxZ = Math.max(maxZ, v.z());
                }
            }

            float scale = 1F;
            float dx = 0F;
            float dy = 0F;
            float dz = 0F;

            if (normalize)
            {
                /*
                 * Models exported from Blockbench (and geo/Blockbuster models,
                 * converted while parsing) are already in block units. Other OBJ
                 * files in raw pixel units (16 units per block) are scaled down.
                 */
                float extent = Math.max(maxX - minX, Math.max(maxY - minY, maxZ - minZ));
                scale = autoScalePixels && extent > 12F ? 0.0625F : 1F;

                if (anchor == OriginAnchor.BLOCKBENCH_FREE)
                {
                    /* Blockbench Free models use the center of the block grid in X/Z and ground Y=0. */
                    dx = 0.5F;
                    dy = 0F;
                    dz = 0.5F;
                }
                else if (anchor == OriginAnchor.BLOCKBENCH_BLOCK)
                {
                    /* Blockbench block/item models already use the 0..1 block cell coordinates. */
                    dx = 0F;
                    dy = 0F;
                    dz = 0F;
                }
                else
                {
                    dx = 0.5F - (minX + maxX) * 0.5F * scale;
                    dy = -minY * scale;
                    dz = 0.5F - (minZ + maxZ) * 0.5F * scale;
                }
            }

            List<ConfigMesh.Quad> normalized = new ArrayList<ConfigMesh.Quad>(this.quads.size());
            minX = Float.POSITIVE_INFINITY;
            minY = Float.POSITIVE_INFINITY;
            minZ = Float.POSITIVE_INFINITY;
            maxX = Float.NEGATIVE_INFINITY;
            maxY = Float.NEGATIVE_INFINITY;
            maxZ = Float.NEGATIVE_INFINITY;

            for (ConfigMesh.Quad quad : this.quads)
            {
                ConfigMesh.Vertex[] vs = new ConfigMesh.Vertex[4];

                for (int i = 0; i < 4; i++)
                {
                    ConfigMesh.Vertex v = quad.vertices()[i];

                    vs[i] = new ConfigMesh.Vertex(v.x() * scale + dx, v.y() * scale + dy, v.z() * scale + dz,
                        v.u(), v.v());
                    minX = Math.min(minX, vs[i].x());
                    minY = Math.min(minY, vs[i].y());
                    minZ = Math.min(minZ, vs[i].z());
                    maxX = Math.max(maxX, vs[i].x());
                    maxY = Math.max(maxY, vs[i].y());
                    maxZ = Math.max(maxZ, vs[i].z());
                }

                normalized.add(new ConfigMesh.Quad(vs, quad.face()));
            }

            return new ConfigMesh(normalized, minX, minY, minZ, maxX, maxY, maxZ);
        }
    }

    private static float[] faceNormal(ConfigMesh.Vertex[] v)
    {
        float ax = v[1].x() - v[0].x();
        float ay = v[1].y() - v[0].y();
        float az = v[1].z() - v[0].z();
        float bx = v[2].x() - v[0].x();
        float by = v[2].y() - v[0].y();
        float bz = v[2].z() - v[0].z();
        float nx = ay * bz - az * by;
        float ny = az * bx - ax * bz;
        float nz = ax * by - ay * bx;

        if (nx * nx + ny * ny + nz * nz < 1.0E-12F)
        {
            ax = v[2].x() - v[0].x();
            ay = v[2].y() - v[0].y();
            az = v[2].z() - v[0].z();
            bx = v[3].x() - v[0].x();
            by = v[3].y() - v[0].y();
            bz = v[3].z() - v[0].z();
            nx = ay * bz - az * by;
            ny = az * bx - ax * bz;
            nz = ax * by - ay * bx;

            if (nx * nx + ny * ny + nz * nz < 1.0E-12F)
            {
                return null;
            }
        }

        return new float[] {nx, ny, nz};
    }

    private static Direction nearestDirection(float nx, float ny, float nz)
    {
        float ax = Math.abs(nx);
        float ay = Math.abs(ny);
        float az = Math.abs(nz);

        if (ax >= ay && ax >= az)
        {
            return nx > 0 ? Direction.EAST : Direction.WEST;
        }

        if (ay >= az)
        {
            return ny > 0 ? Direction.UP : Direction.DOWN;
        }

        return nz > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    /* ------------------------------------------------------------------ */
    /* Wavefront OBJ                                                       */
    /* ------------------------------------------------------------------ */

    private static ConfigMesh parseObj(File file) throws IOException
    {
        List<float[]> positions = new ArrayList<float[]>();
        List<float[]> uvs = new ArrayList<float[]>();
        MeshBuilder builder = new MeshBuilder();
        boolean blockbench = false;

        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8))
        {
            String line;

            while ((line = reader.readLine()) != null)
            {
                String trimmed = line.trim();

                if (trimmed.startsWith("#"))
                {
                    if (trimmed.toLowerCase(Locale.ROOT).contains("blockbench"))
                    {
                        blockbench = true;
                    }

                    continue;
                }

                if (trimmed.isEmpty())
                {
                    continue;
                }

                String[] tokens = trimmed.split("\\s+");

                if (tokens.length < 2)
                {
                    continue;
                }

                if ("v".equals(tokens[0]) && tokens.length >= 4)
                {
                    positions.add(new float[] {parseFloat(tokens[1]), parseFloat(tokens[2]), parseFloat(tokens[3])});
                }
                else if ("vt".equals(tokens[0]) && tokens.length >= 3)
                {
                    uvs.add(new float[] {parseFloat(tokens[1]), parseFloat(tokens[2])});
                }
                else if ("f".equals(tokens[0]) && tokens.length >= 4)
                {
                    List<ConfigMesh.Vertex> face = new ArrayList<ConfigMesh.Vertex>(tokens.length - 1);
                    boolean hasUv = false;

                    for (int i = 1; i < tokens.length; i++)
                    {
                        String[] parts = tokens[i].split("/", -1);
                        int vi = parseIndex(parts[0], positions.size());

                        if (vi < 0)
                        {
                            continue;
                        }

                        float[] pos = positions.get(vi);
                        float u = 0F;
                        float v = 0F;

                        if (parts.length > 1 && !parts[1].isEmpty())
                        {
                            int ti = parseIndex(parts[1], uvs.size());

                            if (ti >= 0)
                            {
                                float[] uv = uvs.get(ti);

                                u = uv[0];
                                /* OBJ texture origin is bottom-left, Minecraft uses top-left. */
                                v = 1F - uv[1];
                                hasUv = true;
                            }
                        }

                        face.add(new ConfigMesh.Vertex(pos[0], pos[1], pos[2], u, v));
                    }

                    if (!hasUv && !face.isEmpty())
                    {
                        for (int i = 0; i < face.size(); i++)
                        {
                            ConfigMesh.Vertex v = face.get(i);
                            float u = i == 0 || i == 3 ? 0F : 1F;
                            float w = i < 2 ? 0F : 1F;
                            face.set(i, new ConfigMesh.Vertex(v.x(), v.y(), v.z(), u, w));
                        }
                    }

                    if (face.size() == 3)
                    {
                        builder.addQuad(new ConfigMesh.Vertex[] {face.get(0), face.get(1), face.get(2), face.get(2)});
                    }
                    else if (face.size() == 4)
                    {
                        builder.addQuad(new ConfigMesh.Vertex[] {face.get(0), face.get(1), face.get(2), face.get(3)});
                    }
                    else if (face.size() > 4)
                    {
                        for (int i = 1; i < face.size() - 1; i++)
                        {
                            builder.addQuad(new ConfigMesh.Vertex[] {
                                face.get(0), face.get(i), face.get(i + 1), face.get(i + 1)
                            });
                        }
                    }
                }
            }
        }

        if (!blockbench)
        {
            return builder.build(true, true, OriginAnchor.BOUNDS);
        }

        /*
         * Blockbench exports both Free models (centered on the grid origin) and
         * regular Java block/item models (0..1 cell) through the same OBJ codec.
         * Geometry reaching outside the 0..1 cell comes from a Free/Generic
         * model, so keep its origin at the block center; a model that already
         * fits the cell keeps its corner origin and is not shifted by half a block.
         */
        return builder.build(true, false,
            builder.fitsBlockCellXZ() ? OriginAnchor.BLOCKBENCH_BLOCK : OriginAnchor.BLOCKBENCH_FREE);
    }

    private static int parseIndex(String raw, int count)
    {
        try
        {
            int index = Integer.parseInt(raw);

            if (index < 0)
            {
                index = count + index;
            }
            else
            {
                index -= 1;
            }

            return index >= 0 && index < count ? index : -1;
        }
        catch (NumberFormatException ignored)
        {
            return -1;
        }
    }

    /* ------------------------------------------------------------------ */
    /* Chameleon / Bedrock geo                                             */
    /* ------------------------------------------------------------------ */

    private static final class GeoBone
    {
        String name = "";
        String parent = "";
        float[] pivot = {0F, 0F, 0F};
        float[] rotation = {0F, 0F, 0F};
        float[] scale = {1F, 1F, 1F};
        List<GeoBone> children = new ArrayList<GeoBone>();
        List<JsonObject> cubes = new ArrayList<JsonObject>();
    }

    private static ConfigMesh parseChameleon(File file)
    {
        JsonObject root = readJson(file);

        if (root == null)
        {
            return null;
        }

        JsonArray geos = root.getAsJsonArray("minecraft:geometry");

        if (geos == null || geos.size() == 0 || !geos.get(0).isJsonObject())
        {
            return null;
        }

        JsonObject geo = geos.get(0).getAsJsonObject();
        int textureWidth = 64;
        int textureHeight = 64;

        if (geo.has("description") && geo.get("description").isJsonObject())
        {
            JsonObject description = geo.getAsJsonObject("description");
            textureWidth = Math.max(1, readInt(description.get("texture_width"), 64));
            textureHeight = Math.max(1, readInt(description.get("texture_height"), 64));
        }

        Map<String, GeoBone> bones = new LinkedHashMap<String, GeoBone>();

        if (geo.has("bones") && geo.get("bones").isJsonArray())
        {
            for (JsonElement raw : geo.getAsJsonArray("bones"))
            {
                if (!raw.isJsonObject())
                {
                    continue;
                }

                JsonObject object = raw.getAsJsonObject();
                GeoBone bone = new GeoBone();
                bone.name = readString(object.get("name"), "");
                bone.parent = readString(object.get("parent"), "");
                bone.pivot = readVector(object.get("pivot"), 0F, 0F, 0F);
                bone.pivot[0] = -bone.pivot[0];
                bone.rotation = readVector(object.get("rotation"), 0F, 0F, 0F);
                bone.rotation[0] = -bone.rotation[0];
                bone.rotation[1] = -bone.rotation[1];
                bone.scale = readVector(object.get("scale"), 1F, 1F, 1F);

                if (object.has("cubes") && object.get("cubes").isJsonArray())
                {
                    for (JsonElement cube : object.getAsJsonArray("cubes"))
                    {
                        if (cube.isJsonObject())
                        {
                            bone.cubes.add(cube.getAsJsonObject());
                        }
                    }
                }

                bones.put(bone.name, bone);
            }
        }

        if (bones.isEmpty())
        {
            return null;
        }

        List<GeoBone> roots = new ArrayList<GeoBone>();

        for (GeoBone bone : bones.values())
        {
            GeoBone parent = bone.parent.isEmpty() ? null : bones.get(bone.parent);

            if (parent != null)
            {
                parent.children.add(bone);
            }
            else
            {
                roots.add(bone);
            }
        }

        MeshBuilder builder = new MeshBuilder();

        for (GeoBone rootBone : roots)
        {
            renderGeoBone(rootBone, new Matrix4f(), builder, textureWidth, textureHeight);
        }

        return builder.build(true, false);
    }

    private static void renderGeoBone(GeoBone bone, Matrix4f parent, MeshBuilder builder, int textureWidth, int textureHeight)
    {
        Matrix4f local = new Matrix4f();
        float px = bone.pivot[0] / 16F;
        float py = bone.pivot[1] / 16F;
        float pz = bone.pivot[2] / 16F;
        local.translate(px, py, pz);
        applyRotation(local, bone.rotation);
        local.scale(bone.scale[0], bone.scale[1], bone.scale[2]);
        local.translate(-px, -py, -pz);
        Matrix4f cumulative = new Matrix4f(parent).mul(local);

        for (JsonObject cube : bone.cubes)
        {
            renderGeoCube(cube, cumulative, builder, textureWidth, textureHeight);
        }

        for (GeoBone child : bone.children)
        {
            renderGeoBone(child, cumulative, builder, textureWidth, textureHeight);
        }
    }

    private static void renderGeoCube(JsonObject object, Matrix4f boneMatrix, MeshBuilder builder, int textureWidth,
        int textureHeight)
    {
        float[] origin = readVector(object.get("origin"), 0F, 0F, 0F);
        float[] size = readVector(object.get("size"), 0F, 0F, 0F);
        origin[0] = -origin[0];
        float inflate = readFloat(object.get("inflate"), 0F);
        boolean mirror = readBoolean(object.get("mirror"), false);
        float[] pivot = object.has("pivot") ? readVector(object.get("pivot"), 0F, 0F, 0F) : origin.clone();

        if (object.has("pivot"))
        {
            pivot[0] = -pivot[0];
        }

        float[] rotation = readVector(object.get("rotation"), 0F, 0F, 0F);
        rotation[0] = -rotation[0];
        rotation[1] = -rotation[1];

        float[][] uvs = new float[6][];

        if (object.has("uv") && object.get("uv").isJsonArray())
        {
            float[] boxUv = readVector2(object.get("uv"), 0F, 0F);
            setupGeoBoxUv(uvs, boxUv[0], boxUv[1], size, mirror);
        }
        else if (object.has("uv") && object.get("uv").isJsonObject())
        {
            JsonObject sides = object.getAsJsonObject("uv");
            /* Order: north, east, south, west, up, down. */
            readGeoFaceUv(uvs, 0, sides.get("north"));
            readGeoFaceUv(uvs, 1, sides.get("east"));
            readGeoFaceUv(uvs, 2, sides.get("south"));
            readGeoFaceUv(uvs, 3, sides.get("west"));
            readGeoFaceUv(uvs, 4, sides.get("up"));
            readGeoFaceUv(uvs, 5, sides.get("down"));
        }

        Matrix4f cubeMatrix = new Matrix4f();
        float cpx = pivot[0] / 16F;
        float cpy = pivot[1] / 16F;
        float cpz = pivot[2] / 16F;
        cubeMatrix.translate(cpx, cpy, cpz);
        applyRotation(cubeMatrix, rotation);
        cubeMatrix.translate(-cpx, -cpy, -cpz);
        Matrix4f matrix = new Matrix4f(boneMatrix).mul(cubeMatrix);

        float tw = 1F / textureWidth;
        float th = 1F / textureHeight;
        float minX = (origin[0] - size[0] - inflate) / 16F;
        float minY = (origin[1] - inflate) / 16F;
        float minZ = (origin[2] - inflate) / 16F;
        float maxX = (origin[0] + inflate) / 16F;
        float maxY = (origin[1] + size[1] + inflate) / 16F;
        float maxZ = (origin[2] + size[2] + inflate) / 16F;

        if (uvs[0] != null)
        {
            float[] uv = uvs[0];
            addTransformedQuad(builder, matrix, new float[][] {
                {maxX, minY, minZ, uv[0] * tw, uv[3] * th},
                {minX, minY, minZ, uv[2] * tw, uv[3] * th},
                {minX, maxY, minZ, uv[2] * tw, uv[1] * th},
                {maxX, maxY, minZ, uv[0] * tw, uv[1] * th}
            });
        }

        if (uvs[1] != null)
        {
            float[] uv = uvs[1];
            addTransformedQuad(builder, matrix, new float[][] {
                {maxX, minY, maxZ, uv[0] * tw, uv[3] * th},
                {maxX, minY, minZ, uv[2] * tw, uv[3] * th},
                {maxX, maxY, minZ, uv[2] * tw, uv[1] * th},
                {maxX, maxY, maxZ, uv[0] * tw, uv[1] * th}
            });
        }

        if (uvs[2] != null)
        {
            float[] uv = uvs[2];
            addTransformedQuad(builder, matrix, new float[][] {
                {minX, minY, maxZ, uv[0] * tw, uv[3] * th},
                {maxX, minY, maxZ, uv[2] * tw, uv[3] * th},
                {maxX, maxY, maxZ, uv[2] * tw, uv[1] * th},
                {minX, maxY, maxZ, uv[0] * tw, uv[1] * th}
            });
        }

        if (uvs[3] != null)
        {
            float[] uv = uvs[3];
            addTransformedQuad(builder, matrix, new float[][] {
                {minX, minY, minZ, uv[0] * tw, uv[3] * th},
                {minX, minY, maxZ, uv[2] * tw, uv[3] * th},
                {minX, maxY, maxZ, uv[2] * tw, uv[1] * th},
                {minX, maxY, minZ, uv[0] * tw, uv[1] * th}
            });
        }

        if (uvs[4] != null)
        {
            float[] uv = uvs[4];
            addTransformedQuad(builder, matrix, new float[][] {
                {maxX, maxY, minZ, uv[0] * tw, uv[3] * th},
                {minX, maxY, minZ, uv[2] * tw, uv[3] * th},
                {minX, maxY, maxZ, uv[2] * tw, uv[1] * th},
                {maxX, maxY, maxZ, uv[0] * tw, uv[1] * th}
            });
        }

        if (uvs[5] != null)
        {
            float[] uv = uvs[5];
            addTransformedQuad(builder, matrix, new float[][] {
                {minX, minY, minZ, uv[2] * tw, uv[1] * th},
                {maxX, minY, minZ, uv[0] * tw, uv[1] * th},
                {maxX, minY, maxZ, uv[0] * tw, uv[3] * th},
                {minX, minY, maxZ, uv[2] * tw, uv[3] * th}
            });
        }
    }

    /** UV rects per face: {startU, startV, endU, endV}, matching Chameleon's box UV layout. */
    private static void setupGeoBoxUv(float[][] uvs, float u, float v, float[] size, boolean mirror)
    {
        float w = (float) Math.floor(size[0]);
        float h = (float) Math.floor(size[1]);
        float d = (float) Math.floor(size[2]);
        float tMinX = u + d;
        float tMinY = v + d;
        float tMaxX = tMinX + w;
        float tMaxY = tMinY + h;

        if (mirror)
        {
            float tmp = tMaxX;
            tMaxX = tMinX;
            tMinX = tmp;
        }

        uvs[0] = new float[] {tMinX, tMinY, tMaxX, tMaxY};
        tMinX = u;
        tMinY = v + d;
        tMaxX = tMinX + d;
        tMaxY = tMinY + h;

        if (mirror)
        {
            tMinX = u + d + w;
            tMinY = v + d;
            tMaxX = tMinX + d;
            tMaxY = tMinY + h;
            float tmp = tMaxX;
            tMaxX = tMinX;
            tMinX = tmp;
        }

        uvs[1] = new float[] {tMinX, tMinY, tMaxX, tMaxY};
        tMinX = u + d * 2F + w;
        tMinY = v + d;
        tMaxX = tMinX + w;
        tMaxY = tMinY + h;

        if (mirror)
        {
            float tmp = tMaxX;
            tMaxX = tMinX;
            tMinX = tmp;
        }

        uvs[2] = new float[] {tMinX, tMinY, tMaxX, tMaxY};
        tMinX = u + d + w;
        tMinY = v + d;
        tMaxX = tMinX + d;
        tMaxY = tMinY + h;

        if (mirror)
        {
            tMinX = u;
            tMinY = v + d;
            tMaxX = tMinX + d;
            tMaxY = tMinY + h;
            float tmp = tMaxX;
            tMaxX = tMinX;
            tMinX = tmp;
        }

        uvs[3] = new float[] {tMinX, tMinY, tMaxX, tMaxY};
        tMinX = u + d;
        tMinY = v;
        tMaxX = tMinX + w;
        tMaxY = tMinY + d;

        if (mirror)
        {
            float tmp = tMaxX;
            tMaxX = tMinX;
            tMinX = tmp;
        }

        uvs[4] = new float[] {tMinX, tMinY, tMaxX, tMaxY};
        tMinX = u + d + w;
        tMinY = v + d;
        tMaxX = tMinX + w;
        tMaxY = v;

        if (mirror)
        {
            float tmp = tMaxX;
            tMaxX = tMinX;
            tMinX = tmp;
        }

        uvs[5] = new float[] {tMinX, tMinY, tMaxX, tMaxY};
    }

    private static void readGeoFaceUv(float[][] uvs, int index, JsonElement element)
    {
        if (element == null || !element.isJsonObject())
        {
            return;
        }

        JsonObject object = element.getAsJsonObject();
        float[] origin = readVector2(object.get("uv"), 0F, 0F);
        float[] size = readVector2(object.get("uv_size"), 0F, 0F);

        uvs[index] = new float[] {origin[0], origin[1], origin[0] + size[0], origin[1] + size[1]};
    }

    private static void addTransformedQuad(MeshBuilder builder, Matrix4f matrix, float[][] raw)
    {
        ConfigMesh.Vertex[] vertices = new ConfigMesh.Vertex[4];

        for (int i = 0; i < 4; i++)
        {
            Vector3f pos = matrix.transformPosition(new Vector3f(raw[i][0], raw[i][1], raw[i][2]));
            vertices[i] = new ConfigMesh.Vertex(pos.x, pos.y, pos.z, raw[i][3], raw[i][4]);
        }

        if (determinant(matrix) < 0F)
        {
            ConfigMesh.Vertex tmp = vertices[1];
            vertices[1] = vertices[3];
            vertices[3] = tmp;
        }

        builder.addQuad(vertices);
    }

    private static float determinant(Matrix4f m)
    {
        return m.determinant();
    }

    private static void applyRotation(Matrix4f matrix, float[] rotation)
    {
        if (rotation[2] != 0F)
        {
            matrix.rotateZ((float) Math.toRadians(rotation[2]));
        }

        if (rotation[1] != 0F)
        {
            matrix.rotateY((float) Math.toRadians(rotation[1]));
        }

        if (rotation[0] != 0F)
        {
            matrix.rotateX((float) Math.toRadians(rotation[0]));
        }
    }

    /* ------------------------------------------------------------------ */
    /* Blockbuster limbs                                                   */
    /* ------------------------------------------------------------------ */

    private static final class BlockbusterLimb
    {
        String name = "";
        String parent = "";
        float[] size = {4F, 4F, 4F};
        float[] anchor = {0.5F, 0.5F, 0.5F};
        float[] texture = {0F, 0F};
        float sizeOffset = 0F;
        float opacity = 1F;
        boolean mirror = false;
        float[] translate = {0F, 0F, 0F};
        float[] rotate = {0F, 0F, 0F};
        float[] scale = {1F, 1F, 1F};
        List<BlockbusterLimb> children = new ArrayList<BlockbusterLimb>();
    }

    private static ConfigMesh parseBlockbuster(File file)
    {
        JsonObject root = readJson(file);

        if (root == null)
        {
            return null;
        }

        JsonObject limbsObject = root.getAsJsonObject("limbs");

        if (limbsObject == null)
        {
            return null;
        }

        float[] texture = readVector2(root.get("texture"), 64F, 32F);
        float textureWidth = Math.max(1F, texture[0]);
        float textureHeight = Math.max(1F, texture[1]);
        float[] modelScale = readVector(root.get("scale"), 1F, 1F, 1F);
        JsonObject pose = choosePose(root.getAsJsonObject("poses"));
        JsonObject poseLimbs = pose != null && pose.has("limbs") && pose.get("limbs").isJsonObject()
            ? pose.getAsJsonObject("limbs") : null;
        Map<String, BlockbusterLimb> limbs = new LinkedHashMap<String, BlockbusterLimb>();

        for (Map.Entry<String, JsonElement> entry : limbsObject.entrySet())
        {
            if (!entry.getValue().isJsonObject())
            {
                continue;
            }

            JsonObject object = entry.getValue().getAsJsonObject();
            BlockbusterLimb limb = new BlockbusterLimb();
            limb.name = entry.getKey();
            limb.parent = readString(object.get("parent"), "");
            limb.size = readVector(object.get("size"), 4F, 4F, 4F);
            limb.anchor = readVector(object.get("anchor"), 0.5F, 0.5F, 0.5F);
            limb.texture = readVector2(object.get("texture"), 0F, 0F);
            limb.sizeOffset = readFloat(object.get("sizeOffset"), 0F);
            limb.opacity = readFloat(object.get("opacity"), 1F);
            limb.mirror = readBoolean(object.get("mirror"), false);

            if (poseLimbs != null && poseLimbs.has(limb.name) && poseLimbs.get(limb.name).isJsonObject())
            {
                JsonObject transform = poseLimbs.getAsJsonObject(limb.name);
                limb.translate = readVector(transform.get("translate"), 0F, 0F, 0F);
                limb.rotate = readVector(transform.get("rotate"), 0F, 0F, 0F);
                limb.scale = readVector(transform.get("scale"), 1F, 1F, 1F);
            }

            limbs.put(limb.name, limb);
        }

        if (limbs.isEmpty())
        {
            return null;
        }

        List<BlockbusterLimb> roots = new ArrayList<BlockbusterLimb>();

        for (BlockbusterLimb limb : limbs.values())
        {
            BlockbusterLimb parent = limb.parent.isEmpty() ? null : limbs.get(limb.parent);

            if (parent != null)
            {
                parent.children.add(limb);
            }
            else
            {
                roots.add(limb);
            }
        }

        MeshBuilder builder = new MeshBuilder();
        Matrix4f world = new Matrix4f()
            .scale(-1F, -1F, 1F)
            .scale(modelScale[0], modelScale[1], modelScale[2])
            .translate(0F, -1.501F, 0F);

        for (BlockbusterLimb rootLimb : roots)
        {
            renderBlockbusterLimb(rootLimb, world, builder, textureWidth, textureHeight);
        }

        return builder.build(true, false);
    }

    private static JsonObject choosePose(JsonObject poses)
    {
        if (poses == null)
        {
            return null;
        }

        if (poses.has("standing") && poses.get("standing").isJsonObject())
        {
            return poses.getAsJsonObject("standing");
        }

        for (Map.Entry<String, JsonElement> entry : poses.entrySet())
        {
            if (entry.getValue().isJsonObject())
            {
                return entry.getValue().getAsJsonObject();
            }
        }

        return null;
    }

    private static void renderBlockbusterLimb(BlockbusterLimb limb, Matrix4f parent, MeshBuilder builder, float textureWidth,
        float textureHeight)
    {
        float tx = limb.translate[0];
        float ty = limb.translate[1];
        float tz = limb.translate[2];
        boolean root = limb.parent.isEmpty();
        float rotationPointX = tx;
        float rotationPointY = root ? -ty + 24F : -ty;
        float rotationPointZ = -tz;
        Matrix4f local = new Matrix4f();
        local.translate(rotationPointX * 0.0625F, rotationPointY * 0.0625F, rotationPointZ * 0.0625F);
        local.rotateZ((float) Math.toRadians(-limb.rotate[2]));
        local.rotateY((float) Math.toRadians(-limb.rotate[1]));
        local.rotateX((float) Math.toRadians(limb.rotate[0]));
        local.scale(limb.scale[0], limb.scale[1], limb.scale[2]);
        Matrix4f cumulative = new Matrix4f(parent).mul(local);

        if (limb.opacity > 0F)
        {
            float w = limb.size[0];
            float h = limb.size[1];
            float d = limb.size[2];
            float ax = 1F - limb.anchor[0];
            float ay = limb.anchor[1];
            float az = limb.anchor[2];
            bakeBlockbusterBox(cumulative, limb.texture[0], limb.texture[1], -ax * w, -ay * h, -az * d,
                (int) w, (int) h, (int) d, limb.sizeOffset, limb.mirror, textureWidth, textureHeight, builder);
        }

        for (BlockbusterLimb child : limb.children)
        {
            renderBlockbusterLimb(child, cumulative, builder, textureWidth, textureHeight);
        }
    }

    private static void bakeBlockbusterBox(Matrix4f matrix, float texU, float texV, float bx, float by, float bz,
        int dx, int dy, int dz, float delta, boolean mirror, float texW, float texH, MeshBuilder builder)
    {
        float x = bx;
        float y = by;
        float z = bz;
        float f = x + dx;
        float f1 = y + dy;
        float f2 = z + dz;
        x -= delta;
        y -= delta;
        z -= delta;
        f += delta;
        f1 += delta;
        f2 += delta;

        if (mirror)
        {
            float tmp = f;
            f = x;
            x = tmp;
        }

        float[][] pos = {
            {x, y, z}, {f, y, z}, {f, f1, z}, {x, f1, z},
            {x, y, f2}, {f, y, f2}, {f, f1, f2}, {x, f1, f2}
        };
        int[][] indices = {
            {5, 1, 2, 6}, {0, 4, 7, 3}, {5, 4, 0, 1},
            {2, 3, 7, 6}, {1, 0, 3, 2}, {4, 5, 6, 7}
        };
        float[][] uv = {
            {texU + dz + dx, texV + dz, texU + dz + dx + dz, texV + dz + dy},
            {texU, texV + dz, texU + dz, texV + dz + dy},
            {texU + dz, texV, texU + dz + dx, texV + dz},
            {texU + dz + dx, texV + dz, texU + dz + dx + dx, texV},
            {texU + dz, texV + dz, texU + dz + dx, texV + dz + dy},
            {texU + dz + dx + dz, texV + dz, texU + dz + dx + dz + dx, texV + dz + dy}
        };

        for (int q = 0; q < 6; q++)
        {
            int[] v = indices[q];
            float u1 = uv[q][0];
            float v1 = uv[q][1];
            float u2 = uv[q][2];
            float v2 = uv[q][3];
            float[][] vu = {
                {u2 / texW, v1 / texH}, {u1 / texW, v1 / texH},
                {u1 / texW, v2 / texH}, {u2 / texW, v2 / texH}
            };
            ConfigMesh.Vertex[] vertices = new ConfigMesh.Vertex[4];

            for (int i = 0; i < 4; i++)
            {
                float[] p = pos[v[i]];
                Vector3f transformed = matrix.transformPosition(
                    new Vector3f(p[0] * 0.0625F, p[1] * 0.0625F, p[2] * 0.0625F));
                vertices[i] = new ConfigMesh.Vertex(transformed.x, transformed.y, transformed.z, vu[i][0], vu[i][1]);
            }

            if (mirror)
            {
                ConfigMesh.Vertex[] flipped = new ConfigMesh.Vertex[4];

                for (int i = 0; i < 4; i++)
                {
                    flipped[i] = vertices[3 - i];
                }

                vertices = flipped;
            }

            if (determinant(matrix) < 0F)
            {
                ConfigMesh.Vertex tmp = vertices[1];
                vertices[1] = vertices[3];
                vertices[3] = tmp;
            }

            builder.addQuad(vertices);
        }
    }

    /* ------------------------------------------------------------------ */
    /* Vanilla Java JSON models (elements)                                 */
    /* ------------------------------------------------------------------ */

    private record VanillaRotation(float originX, float originY, float originZ, int axis, float angle) {}

    private static ConfigMesh parseVanillaJson(File file)
    {
        JsonObject root = readJson(file);

        if (root == null)
        {
            return null;
        }

        JsonArray elements = findVanillaElements(file, root, new HashSet<String>(), 0);

        if (elements == null || elements.size() == 0)
        {
            return null;
        }

        MeshBuilder builder = new MeshBuilder();

        for (JsonElement rawElement : elements)
        {
            if (rawElement == null || !rawElement.isJsonObject())
            {
                continue;
            }

            JsonObject element = rawElement.getAsJsonObject();
            float[] from = readVector(element.get("from"), 0F, 0F, 0F);
            float[] to = readVector(element.get("to"), 0F, 0F, 0F);
            float fx0 = Math.min(from[0], to[0]);
            float fy0 = Math.min(from[1], to[1]);
            float fz0 = Math.min(from[2], to[2]);
            float fx1 = Math.max(from[0], to[0]);
            float fy1 = Math.max(from[1], to[1]);
            float fz1 = Math.max(from[2], to[2]);
            float x0 = fx0 / 16F;
            float y0 = fy0 / 16F;
            float z0 = fz0 / 16F;
            float x1 = fx1 / 16F;
            float y1 = fy1 / 16F;
            float z1 = fz1 / 16F;
            VanillaRotation rotation = readVanillaRotation(element.get("rotation"));
            JsonElement facesElement = element.get("faces");

            if (facesElement == null || !facesElement.isJsonObject())
            {
                continue;
            }

            for (Map.Entry<String, JsonElement> entry : facesElement.getAsJsonObject().entrySet())
            {
                Direction direction = vanillaDirection(entry.getKey());

                if (direction == null || entry.getValue() == null || !entry.getValue().isJsonObject())
                {
                    continue;
                }

                JsonObject face = entry.getValue().getAsJsonObject();
                float u1;
                float v1;
                float u2;
                float v2;
                float[] uv = readVector4(face.get("uv"));

                if (uv != null)
                {
                    u1 = uv[0] / 16F;
                    v1 = uv[1] / 16F;
                    u2 = uv[2] / 16F;
                    v2 = uv[3] / 16F;
                }
                else
                {
                    float[] auto = autoVanillaUv(direction, fx0, fy0, fz0, fx1, fy1, fz1);

                    u1 = auto[0] / 16F;
                    v1 = auto[1] / 16F;
                    u2 = auto[2] / 16F;
                    v2 = auto[3] / 16F;
                }

                int uvRotation = readInt(face.get("rotation"), 0);
                ConfigMesh.Vertex[] vertices = vanillaFaceVertices(direction, x0, y0, z0, x1, y1, z1, u1, v1, u2, v2,
                    uvRotation);

                if (rotation != null)
                {
                    for (int i = 0; i < vertices.length; i++)
                    {
                        vertices[i] = rotateVertex(vertices[i], rotation);
                    }
                }

                builder.addQuad(vertices);
            }
        }

        return builder.build(false, false);
    }

    private static JsonArray findVanillaElements(File modelFile, JsonObject model, Set<String> visited, int depth)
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

        if (parent == null || parent.isEmpty() || !visited.add(parent))
        {
            return null;
        }

        File parentFile = resolveVanillaParent(modelFile, parent);

        if (parentFile == null)
        {
            return null;
        }

        return findVanillaElements(parentFile, readJson(parentFile), visited, depth + 1);
    }

    private static File resolveVanillaParent(File modelFile, String parent)
    {
        String value = parent.trim().replace('\\', '/');

        if (value.isEmpty() || value.contains(".."))
        {
            return null;
        }

        int colon = value.indexOf(':');

        if (colon >= 0)
        {
            value = value.substring(colon + 1);
        }

        if (value.endsWith(".json"))
        {
            value = value.substring(0, value.length() - 5);
        }

        if (value.isEmpty())
        {
            return null;
        }

        List<File> candidates = new ArrayList<File>();
        File folder = modelFile.getParentFile();

        if (folder != null)
        {
            candidates.add(new File(folder, value + ".json"));
            int slash = value.lastIndexOf('/');

            if (slash >= 0)
            {
                candidates.add(new File(folder, value.substring(slash + 1) + ".json"));
            }
        }

        File config = CommonProxy.configFolder;

        if (config != null)
        {
            candidates.add(new File(new File(config, "models"), value + ".json"));
            candidates.add(new File(new File(config, "models/blocks"), value + ".json"));
        }

        File configRoot = CommonProxy.configRootFolder();

        if (configRoot != null)
        {
            candidates.add(new File(new File(configRoot, "blockbuster/models"), value + ".json"));
            candidates.add(new File(new File(configRoot, "chameleon/models"), value + ".json"));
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

    private static VanillaRotation readVanillaRotation(JsonElement element)
    {
        if (element == null || !element.isJsonObject())
        {
            return null;
        }

        JsonObject object = element.getAsJsonObject();
        float angle = readFloat(object.get("angle"), 0F);

        if (angle == 0F)
        {
            return null;
        }

        float[] origin = readVector(object.get("origin"), 8F, 8F, 8F);
        String axisName = readString(object.get("axis"), "y");
        int axis = switch (axisName.toLowerCase(Locale.ROOT))
        {
            case "x" -> 0;
            case "z" -> 2;
            default -> 1;
        };

        return new VanillaRotation(origin[0] / 16F, origin[1] / 16F, origin[2] / 16F, axis, angle);
    }

    private static ConfigMesh.Vertex rotateVertex(ConfigMesh.Vertex vertex, VanillaRotation rotation)
    {
        if (vertex == null || rotation == null)
        {
            return vertex;
        }

        float ox = rotation.originX();
        float oy = rotation.originY();
        float oz = rotation.originZ();
        float x = vertex.x() - ox;
        float y = vertex.y() - oy;
        float z = vertex.z() - oz;
        double radians = Math.toRadians(rotation.angle());
        float cos = (float) Math.cos(radians);
        float sin = (float) Math.sin(radians);

        switch (rotation.axis())
        {
            case 0 -> {
                float ny = y * cos - z * sin;
                float nz = y * sin + z * cos;
                y = ny;
                z = nz;
            }
            case 1 -> {
                float nx = x * cos + z * sin;
                float nz = -x * sin + z * cos;
                x = nx;
                z = nz;
            }
            default -> {
                float nx = x * cos - y * sin;
                float ny = x * sin + y * cos;
                x = nx;
                y = ny;
            }
        }

        return new ConfigMesh.Vertex(x + ox, y + oy, z + oz, vertex.u(), vertex.v());
    }

    private static ConfigMesh.Vertex[] vanillaFaceVertices(Direction face, float x0, float y0, float z0, float x1,
        float y1, float z1, float u1, float v1, float u2, float v2, int uvRotation)
    {
        float[][] pos;
        float[][] uv;

        switch (face)
        {
            case NORTH -> {
                pos = new float[][] {{x1, y0, z0}, {x0, y0, z0}, {x0, y1, z0}, {x1, y1, z0}};
                uv = new float[][] {{u1, v2}, {u2, v2}, {u2, v1}, {u1, v1}};
            }
            case SOUTH -> {
                pos = new float[][] {{x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}};
                uv = new float[][] {{u1, v2}, {u2, v2}, {u2, v1}, {u1, v1}};
            }
            case WEST -> {
                pos = new float[][] {{x0, y0, z0}, {x0, y0, z1}, {x0, y1, z1}, {x0, y1, z0}};
                uv = new float[][] {{u1, v2}, {u2, v2}, {u2, v1}, {u1, v1}};
            }
            case EAST -> {
                pos = new float[][] {{x1, y0, z1}, {x1, y0, z0}, {x1, y1, z0}, {x1, y1, z1}};
                uv = new float[][] {{u1, v2}, {u2, v2}, {u2, v1}, {u1, v1}};
            }
            case UP -> {
                pos = new float[][] {{x1, y1, z0}, {x0, y1, z0}, {x0, y1, z1}, {x1, y1, z1}};
                uv = new float[][] {{u1, v2}, {u2, v2}, {u2, v1}, {u1, v1}};
            }
            default -> {
                pos = new float[][] {{x0, y0, z0}, {x1, y0, z0}, {x1, y0, z1}, {x0, y0, z1}};
                uv = new float[][] {{u2, v1}, {u1, v1}, {u1, v2}, {u2, v2}};
            }
        }

        if (uvRotation != 0)
        {
            float cu = (u1 + u2) * 0.5F;
            float cv = (v1 + v2) * 0.5F;
            int steps = ((uvRotation / 90) % 4 + 4) % 4;

            for (float[] pair : uv)
            {
                float du = pair[0] - cu;
                float dv = pair[1] - cv;

                for (int i = 0; i < steps; i++)
                {
                    float tmp = du;
                    du = -dv;
                    dv = tmp;
                }

                pair[0] = cu + du;
                pair[1] = cv + dv;
            }
        }

        ConfigMesh.Vertex[] vertices = new ConfigMesh.Vertex[4];

        for (int i = 0; i < 4; i++)
        {
            vertices[i] = new ConfigMesh.Vertex(pos[i][0], pos[i][1], pos[i][2], uv[i][0], uv[i][1]);
        }

        return vertices;
    }

    private static float[] autoVanillaUv(Direction face, float x1, float y1, float z1, float x2, float y2, float z2)
    {
        return switch (face)
        {
            case DOWN -> new float[] {x1, 16F - z2, x2, 16F - z1};
            case UP -> new float[] {x1, z1, x2, z2};
            case NORTH -> new float[] {x1, 16F - y2, x2, 16F - y1};
            case SOUTH -> new float[] {16F - x2, 16F - y2, 16F - x1, 16F - y1};
            case WEST -> new float[] {z1, 16F - y2, z2, 16F - y1};
            default -> new float[] {16F - z2, 16F - y2, 16F - z1, 16F - y1};
        };
    }

    private static Direction vanillaDirection(String name)
    {
        return switch (name == null ? "" : name.toLowerCase(Locale.ROOT))
        {
            case "down" -> Direction.DOWN;
            case "up" -> Direction.UP;
            case "north" -> Direction.NORTH;
            case "south" -> Direction.SOUTH;
            case "west" -> Direction.WEST;
            case "east" -> Direction.EAST;
            default -> null;
        };
    }

    /* ------------------------------------------------------------------ */
    /* JSON helpers                                                        */
    /* ------------------------------------------------------------------ */

    private static JsonObject readJson(File file)
    {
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

    private static String readString(JsonElement element, String fallback)
    {
        return element != null && element.isJsonPrimitive() ? element.getAsString() : fallback;
    }

    private static float readFloat(JsonElement element, float fallback)
    {
        try
        {
            return element != null && element.isJsonPrimitive() ? element.getAsFloat() : fallback;
        }
        catch (Throwable ignored)
        {
            return fallback;
        }
    }

    private static int readInt(JsonElement element, int fallback)
    {
        try
        {
            return element != null && element.isJsonPrimitive() ? element.getAsInt() : fallback;
        }
        catch (Throwable ignored)
        {
            return fallback;
        }
    }

    private static boolean readBoolean(JsonElement element, boolean fallback)
    {
        try
        {
            return element != null && element.isJsonPrimitive() ? element.getAsBoolean() : fallback;
        }
        catch (Throwable ignored)
        {
            return fallback;
        }
    }

    private static float parseFloat(String value)
    {
        try
        {
            return Float.parseFloat(value);
        }
        catch (NumberFormatException ignored)
        {
            return 0F;
        }
    }

    private static float[] readVector(JsonElement element, float fx, float fy, float fz)
    {
        if (element != null && element.isJsonArray())
        {
            JsonArray array = element.getAsJsonArray();

            if (array.size() >= 3)
            {
                try
                {
                    return new float[] {array.get(0).getAsFloat(), array.get(1).getAsFloat(), array.get(2).getAsFloat()};
                }
                catch (Throwable ignored)
                {
                }
            }
        }

        return new float[] {fx, fy, fz};
    }

    private static float[] readVector4(JsonElement element)
    {
        if (element != null && element.isJsonArray())
        {
            JsonArray array = element.getAsJsonArray();

            if (array.size() >= 4)
            {
                try
                {
                    return new float[] {
                        array.get(0).getAsFloat(), array.get(1).getAsFloat(),
                        array.get(2).getAsFloat(), array.get(3).getAsFloat()
                    };
                }
                catch (Throwable ignored)
                {
                }
            }
        }

        return null;
    }

    private static float[] readVector2(JsonElement element, float fx, float fy)
    {
        if (element != null && element.isJsonArray())
        {
            JsonArray array = element.getAsJsonArray();

            if (array.size() >= 2)
            {
                try
                {
                    return new float[] {array.get(0).getAsFloat(), array.get(1).getAsFloat()};
                }
                catch (Throwable ignored)
                {
                }
            }
        }

        return new float[] {fx, fy};
    }
}
