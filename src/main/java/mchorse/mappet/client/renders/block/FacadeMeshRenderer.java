package mchorse.mappet.client.renders.block;

import mchorse.mappet.client.CustomBlockPack;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import mchorse.mappet.utils.FacadeRotation;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.renderer.v1.mesh.MeshBuilder;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.texture.Sprite;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Renders vanilla JSON, OBJ, Blockbuster and Chameleon geo models selected on
 * a texture block (facade), using its per-face materials/textures and tints.
 *
 * <p>Geometry is parsed once per file, transformed once per model/form/rotation
 * and cached; per-frame item rendering reuses cached face slots keyed by the
 * item's NBT identity.</p>
 */
public final class FacadeMeshRenderer
{
    public static final class SlotSnapshot
    {
        public final Sprite[] sprites = new Sprite[6];
        public final int[] tints = new int[6];
        public final FacadeBakedModel.FaceLayer[] layers = new FacadeBakedModel.FaceLayer[6];
    }

    /** Immutable prepared quad: block-local positions, normalized UVs and face directions. */
    public record PreviewQuad(Direction slot, Direction face, Direction cullFace, float[] positions, float[] uvs) {}

    private record PreparedKey(String model, FacadeForm form, int x, int y, int orientation) {}

    private record SlotKey(Sprite sprite, FacadeBakedModel.FaceLayer layer, int tint) {}

    private record SlotsKey(SlotKey slot0, SlotKey slot1, SlotKey slot2, SlotKey slot3, SlotKey slot4, SlotKey slot5) {}

    private record MeshKey(PreparedKey prepared, SlotsKey slots) {}

    private record CachedMesh(Mesh mesh, boolean nonEmpty) {}

    private record TileCacheEntry(int generation, int stateKey, Mesh mesh, boolean hasGeometry, List<PreviewQuad> quads,
        SlotSnapshot slots) {}

    private static final class TileMeshCache
    {
        volatile TileCacheEntry entry;
    }

    private static final class ItemCacheEntry
    {
        NbtCompound tag;
        int hash;
        String model;
        FacadeForm form;
        int generation = -1;
        final SlotSnapshot slots = new SlotSnapshot();
    }

    private static final Map<String, ConfigMesh> MESH_CACHE = new ConcurrentHashMap<String, ConfigMesh>();
    private static final Set<String> MISSES = ConcurrentHashMap.newKeySet();
    private static final ConfigMesh MISSING = new ConfigMesh(Collections.emptyList(), 0F, 0F, 0F, 0F, 0F, 0F);
    private static final Map<PreparedKey, List<PreviewQuad>> PREPARED_CACHE = new ConcurrentHashMap<PreparedKey, List<PreviewQuad>>();
    private static final Map<MeshKey, CachedMesh> PREPARED_MESH_CACHE = new ConcurrentHashMap<MeshKey, CachedMesh>();
    private static final CachedMesh NO_GEOMETRY = new CachedMesh(null, false);
    private static final ThreadLocal<Vector3f> SCRATCH = ThreadLocal.withInitial(Vector3f::new);
    private static final ThreadLocal<Vector3f> SCRATCH_ORIGIN = ThreadLocal.withInitial(Vector3f::new);
    private static final ThreadLocal<ItemCacheEntry[]> ITEM_CACHE = ThreadLocal.withInitial(() -> new ItemCacheEntry[8]);
    private static final ThreadLocal<Integer> ITEM_CACHE_NEXT = ThreadLocal.withInitial(() -> 0);
    private static volatile int GENERATION;

    private FacadeMeshRenderer() {}

    public static void clearCache()
    {
        MESH_CACHE.clear();
        MISSES.clear();
        PREPARED_CACHE.clear();
        PREPARED_MESH_CACHE.clear();
        GENERATION++;
    }

    public static ConfigMesh getMesh(String model)
    {
        if (model == null || model.trim().isEmpty())
        {
            return null;
        }

        ConfigMesh cached = MESH_CACHE.get(model);

        if (cached != null)
        {
            return cached == MISSING ? null : cached;
        }

        if (MISSES.contains(model))
        {
            return null;
        }

        try
        {
            File file = CustomBlockPack.resolveModelFile(model, false);
            ConfigMesh mesh = file == null || !file.isFile() ? null : ConfigMeshParser.parseMesh(file);

            if (mesh == null || mesh.quads.isEmpty())
            {
                MISSES.add(model);
                return null;
            }

            MESH_CACHE.put(model, mesh);

            return mesh;
        }
        catch (Throwable ignored)
        {
            MISSES.add(model);
            return null;
        }
    }

    public static int defaultYaw(FacadeForm form)
    {
        if (form == null)
        {
            return 0;
        }

        return switch (form)
        {
            case STAIRS, DOOR -> 270;
            case FENCE_GATE -> 180;
            default -> 0;
        };
    }

    public static Direction rotateDirection(Direction face, int yaw)
    {
        int steps = (((yaw / 90) % 4) + 4) % 4;

        if (steps == 0 || face == null || face.getAxis().isVertical())
        {
            return face == null ? Direction.NORTH : face;
        }

        int index = switch (face)
        {
            case NORTH -> 0;
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        };

        return switch ((index + steps) % 4)
        {
            case 0 -> Direction.NORTH;
            case 1 -> Direction.EAST;
            case 2 -> Direction.SOUTH;
            default -> Direction.WEST;
        };
    }

    private static Direction safeFront(Direction front, Direction up)
    {
        return front == null || up == null || front.getAxis() == up.getAxis() ? Direction.NORTH : front;
    }

    private static Direction safeUp(Direction front, Direction up)
    {
        return front == null || up == null || front.getAxis() == up.getAxis() ? Direction.UP : up;
    }

    private static Direction[] orientationMapping(Direction front, Direction up)
    {
        Direction safeF = safeFront(front, up);
        Direction safeU = safeUp(front, up);

        return FacadeRotation.mappingFromBasis(safeF, safeU);
    }

    private static List<PreviewQuad> preparedQuads(String model, FacadeForm form, int x, int y, Direction front,
        Direction up)
    {
        Direction safeF = safeFront(front, up);
        Direction safeU = safeUp(front, up);
        PreparedKey key = new PreparedKey(model, form, x, y, safeF.getId() * 6 + safeU.getId());

        return preparedQuads(key, safeF, safeU);
    }

    private static List<PreviewQuad> preparedQuads(PreparedKey key, Direction safeF, Direction safeU)
    {
        List<PreviewQuad> cached = PREPARED_CACHE.get(key);

        if (cached != null)
        {
            return cached;
        }

        ConfigMesh mesh = getMesh(key.model());

        if (mesh == null || mesh.quads.isEmpty())
        {
            PREPARED_CACHE.put(key, Collections.emptyList());
            return Collections.emptyList();
        }

        int x = key.x();
        int y = key.y();
        FacadeForm form = key.form();
        Matrix4f matrix = FacadeRotation.buildMatrix(x, y);
        Direction[] mapping = orientationMapping(safeF, safeU);
        boolean identityOrientation = safeF == Direction.NORTH && safeU == Direction.UP;
        int yaw = defaultYaw(form);
        Vector3f scratch = SCRATCH.get();
        Vector3f origin = SCRATCH_ORIGIN.get();
        List<PreviewQuad> result = new ArrayList<PreviewQuad>(mesh.quads.size());

        if (matrix != null)
        {
            origin.set(0F, 0F, 0F);
            matrix.transformPosition(origin);
        }

        Direction eastDir = mapping[Direction.EAST.getId()];
        Direction upDir = mapping[Direction.UP.getId()];
        Direction southDir = mapping[Direction.SOUTH.getId()];

        for (ConfigMesh.Quad quad : mesh.quads)
        {
            Direction slotCanonical = rotateDirection(quad.face(), yaw);
            Direction slotDir = identityOrientation ? slotCanonical : mapping[slotCanonical.getId()];
            float[] positions = new float[12];
            float[] uvs = new float[8];
            ConfigMesh.Vertex[] vertices = quad.vertices();

            for (int i = 0; i < 4; i++)
            {
                ConfigMesh.Vertex vertex = vertices[i];
                float px = vertex.x();
                float py = vertex.y();
                float pz = vertex.z();

                if (matrix != null)
                {
                    scratch.set(px, py, pz);
                    matrix.transformPosition(scratch);
                    px = scratch.x;
                    py = scratch.y;
                    pz = scratch.z;
                }

                if (!identityOrientation)
                {
                    float cx = px - 0.5F;
                    float cy = py - 0.5F;
                    float cz = pz - 0.5F;
                    px = 0.5F + cx * eastDir.getOffsetX() + cy * upDir.getOffsetX() + cz * southDir.getOffsetX();
                    py = 0.5F + cx * eastDir.getOffsetY() + cy * upDir.getOffsetY() + cz * southDir.getOffsetY();
                    pz = 0.5F + cx * eastDir.getOffsetZ() + cy * upDir.getOffsetZ() + cz * southDir.getOffsetZ();
                }

                positions[i * 3] = px;
                positions[i * 3 + 1] = py;
                positions[i * 3 + 2] = pz;
                uvs[i * 2] = vertex.u();
                uvs[i * 2 + 1] = vertex.v();
            }

            Direction face = matrix == null ? quad.face() : rotatedFace(matrix, quad.face(), origin, scratch);

            if (!identityOrientation)
            {
                face = mapping[face.getId()];
            }

            Direction cullFace = boundaryCullFace(positions, face);

            result.add(new PreviewQuad(slotDir, face, cullFace, positions, uvs));
        }

        List<PreviewQuad> immutable = Collections.unmodifiableList(result);

        if (PREPARED_CACHE.size() > 4096)
        {
            PREPARED_CACHE.clear();
        }

        PREPARED_CACHE.put(key, immutable);

        return immutable;
    }

    /** Transformed mesh quads for world/preview rendering. */
    public static List<PreviewQuad> previewQuads(String model, FacadeForm form, BlockState templateState,
        Direction rotationFront, Direction rotationUp)
    {
        int[] rotation = FacadeRotation.rotationParams(templateState, form);

        return preparedQuads(model, form, rotation[0], rotation[1], rotationFront, rotationUp);
    }

    /** Untransformed mesh quads for item rendering (no blockstate/form rotation). */
    public static List<PreviewQuad> rawQuads(String model, FacadeForm form, Direction rotationFront,
        Direction rotationUp)
    {
        return preparedQuads(model, form, 0, 0, rotationFront, rotationUp);
    }

    /* ------------------------------------------------------------------ */
    /* Face slot resolution                                                */
    /* ------------------------------------------------------------------ */

    private static void clearSlots(SlotSnapshot out)
    {
        for (int i = 0; i < 6; i++)
        {
            out.sprites[i] = null;
            out.tints[i] = -1;
            out.layers[i] = null;
        }
    }

    private static void resolveSlotsInto(TileFacade.FaceRenderData[] faces, BlockRenderView view, BlockPos pos,
        Random random, SlotSnapshot out)
    {
        clearSlots(out);
        BlockState fallbackState = null;
        Direction fallbackSource = null;

        if (faces != null)
        {
            for (Direction side : Direction.values())
            {
                TileFacade.FaceRenderData face = faces[side.getId()];

                if (face != null && face.texture() == null && face.state() != null && !face.state().isAir())
                {
                    fallbackState = face.state();
                    fallbackSource = face.sourceFace() == null ? side : face.sourceFace();
                    break;
                }
            }
        }

        for (Direction side : Direction.values())
        {
            TileFacade.FaceRenderData face = faces == null ? null : faces[side.getId()];

            if (face != null)
            {
                if (face.texture() != null)
                {
                    FacadeBakedModel.FaceTexture texture = FacadeBakedModel.resolveDirectTexture(face.texture());

                    if (texture != null)
                    {
                        out.sprites[side.getId()] = texture.sprite();
                        out.layers[side.getId()] = texture.layer();
                        out.tints[side.getId()] = -1;
                    }
                }
                else
                {
                    BlockState material = face.state();
                    Direction source = face.sourceFace() == null ? side : face.sourceFace();

                    if ((material == null || material.isAir()) && fallbackState != null)
                    {
                        material = fallbackState;
                        source = fallbackSource == null ? side : fallbackSource;
                    }

                    resolveMaterialInto(out, side.getId(), material, source, view, pos, random);
                }
            }

            if (out.sprites[side.getId()] == null && (face == null || face.texture() == null) && fallbackState != null)
            {
                resolveMaterialInto(out, side.getId(), fallbackState, fallbackSource == null ? side : fallbackSource,
                    view, pos, random);
            }
        }
    }

    private static void resolveMaterialInto(SlotSnapshot out, int index, BlockState material, Direction sourceFace,
        BlockRenderView view, BlockPos pos, Random random)
    {
        if (material == null || material.isAir())
        {
            return;
        }

        FacadeBakedModel.FaceTexture texture = FacadeBakedModel.resolveFaceTexture(material, sourceFace, random);

        if (texture == null || texture.sprite() == null)
        {
            return;
        }

        out.sprites[index] = texture.sprite();
        out.layers[index] = texture.layer();
        out.tints[index] = FacadeBakedModel.resolveTintColor(material, texture, view, pos);
    }

    /* ------------------------------------------------------------------ */
    /* Rendering                                                           */
    /* ------------------------------------------------------------------ */

    private static int cacheStateKey(FacadeForm form, int packedRotation, Direction front, Direction up)
    {
        return (form == null ? 0 : form.ordinal() + 1)
            | (front.getId() << 5)
            | (up.getId() << 8)
            | (packedRotation << 11);
    }

    private static TileMeshCache tileMeshCache(TileFacade.RenderCache renderCache)
    {
        Object value = renderCache.meshCache;

        if (value instanceof TileMeshCache cache)
        {
            return cache;
        }

        synchronized (renderCache)
        {
            if (renderCache.meshCache instanceof TileMeshCache existing)
            {
                return existing;
            }

            TileMeshCache created = new TileMeshCache();

            renderCache.meshCache = created;

            return created;
        }
    }

    private static SlotsKey slotsKey(SlotSnapshot slots)
    {
        return new SlotsKey(
            new SlotKey(slots.sprites[0], slots.layers[0], slots.tints[0]),
            new SlotKey(slots.sprites[1], slots.layers[1], slots.tints[1]),
            new SlotKey(slots.sprites[2], slots.layers[2], slots.tints[2]),
            new SlotKey(slots.sprites[3], slots.layers[3], slots.tints[3]),
            new SlotKey(slots.sprites[4], slots.layers[4], slots.tints[4]),
            new SlotKey(slots.sprites[5], slots.layers[5], slots.tints[5]));
    }

    private static boolean hasAnySprite(List<PreviewQuad> quads, SlotSnapshot slots)
    {
        for (int i = 0; i < quads.size(); i++)
        {
            if (slots.sprites[quads.get(i).slot().getId()] != null)
            {
                return true;
            }
        }

        return false;
    }

    private static CachedMesh buildFabricMesh(List<PreviewQuad> quads, SlotSnapshot slots)
    {
        try
        {
            Renderer renderer = RendererAccess.INSTANCE.getRenderer();

            if (renderer == null)
            {
                return null;
            }

            RenderMaterial[] materials = new RenderMaterial[6];

            for (Direction side : Direction.values())
            {
                FacadeBakedModel.FaceLayer layer = slots.layers[side.getId()];
                materials[side.getId()] = layer == null ? null : FacadeBakedModel.materialFor(layer);
            }

            MeshBuilder builder = renderer.meshBuilder();
            QuadEmitter emitter = builder.getEmitter();
            boolean any = false;

            for (int q = 0; q < quads.size(); q++)
            {
                PreviewQuad quad = quads.get(q);
                int faceId = quad.slot().getId();
                Sprite sprite = slots.sprites[faceId];

                if (sprite == null)
                {
                    continue;
                }

                RenderMaterial material = materials[faceId];

                if (material != null)
                {
                    emitter.material(material);
                }

                float[] positions = quad.positions();
                float[] uvs = quad.uvs();

                for (int i = 0; i < 4; i++)
                {
                    emitter.pos(i, positions[i * 3], positions[i * 3 + 1], positions[i * 3 + 2])
                        .uv(i, uvs[i * 2], uvs[i * 2 + 1]);
                }

                int tint = slots.tints[faceId];
                emitter.cullFace(quad.cullFace());
                emitter.nominalFace(quad.face());
                emitter.spriteBake(sprite, MutableQuadView.BAKE_NORMALIZED);
                emitter.color(tint, tint, tint, tint);
                emitter.colorIndex(-1);
                emitter.emit();
                any = true;
            }

            if (!any)
            {
                return NO_GEOMETRY;
            }

            Mesh mesh = builder.build();

            return mesh == null ? null : new CachedMesh(mesh, true);
        }
        catch (Throwable ignored)
        {
            return null;
        }
    }

    private static TileCacheEntry buildEntry(TileFacade.FacadeRenderData data, FacadeForm form, int packedRotation,
        Direction front, Direction up, int stateKey, int generation, BlockRenderView view, BlockPos pos,
        Supplier<Random> randomSupplier)
    {
        int rotationX = packedRotation & 0x1FF;
        int rotationY = (packedRotation >>> 9) & 0x1FF;
        PreparedKey preparedKey = new PreparedKey(data.model(), form, rotationX, rotationY,
            front.getId() * 6 + up.getId());
        List<PreviewQuad> quads = preparedQuads(preparedKey, front, up);

        if (quads.isEmpty())
        {
            return new TileCacheEntry(generation, stateKey, null, false, quads, null);
        }

        SlotSnapshot slots = new SlotSnapshot();
        Random random = randomSupplier == null ? Random.create() : randomSupplier.get();
        resolveSlotsInto(data.faces(), view, pos, random, slots);

        MeshKey meshKey = new MeshKey(preparedKey, slotsKey(slots));
        CachedMesh cached = PREPARED_MESH_CACHE.get(meshKey);

        if (cached == null)
        {
            cached = buildFabricMesh(quads, slots);

            if (cached == null)
            {
                /* No Fabric renderer available: keep the manual emitter path. */
                return new TileCacheEntry(generation, stateKey, null, hasAnySprite(quads, slots), quads, slots);
            }

            if (PREPARED_MESH_CACHE.size() > 256)
            {
                PREPARED_MESH_CACHE.clear();
            }

            CachedMesh previous = PREPARED_MESH_CACHE.putIfAbsent(meshKey, cached);

            if (previous != null)
            {
                cached = previous;
            }
        }

        if (cached.mesh() != null)
        {
            return new TileCacheEntry(generation, stateKey, cached.mesh(), cached.nonEmpty(), null, null);
        }

        return new TileCacheEntry(generation, stateKey, null, cached.nonEmpty(), quads, slots);
    }

    private static boolean emitManual(QuadEmitter emitter, List<PreviewQuad> quads, SlotSnapshot slots)
    {
        int emitted = 0;

        for (int q = 0; q < quads.size(); q++)
        {
            PreviewQuad quad = quads.get(q);
            int faceId = quad.slot().getId();
            Sprite sprite = slots.sprites[faceId];

            if (sprite == null)
            {
                continue;
            }

            RenderMaterial material = FacadeBakedModel.materialFor(slots.layers[faceId]);

            if (material != null)
            {
                emitter.material(material);
            }

            float[] positions = quad.positions();
            float[] uvs = quad.uvs();

            for (int i = 0; i < 4; i++)
            {
                emitter.pos(i, positions[i * 3], positions[i * 3 + 1], positions[i * 3 + 2])
                    .uv(i, uvs[i * 2], uvs[i * 2 + 1]);
            }

            int tint = slots.tints[faceId];
            emitter.cullFace(quad.cullFace());
            emitter.nominalFace(quad.face());
            emitter.spriteBake(sprite, MutableQuadView.BAKE_NORMALIZED);
            emitter.color(tint, tint, tint, tint);
            emitter.colorIndex(-1);
            emitter.emit();
            emitted++;
        }

        return emitted > 0;
    }

    public static boolean emitBlock(QuadEmitter emitter, TileFacade.FacadeRenderData data, BlockState state,
        BlockRenderView view, BlockPos pos, Supplier<Random> randomSupplier)
    {
        if (data == null || data.model() == null || data.model().isEmpty())
        {
            return false;
        }

        FacadeForm form = FacadeForm.of(state);
        int packedRotation = FacadeRotation.packedRotation(state, form);
        Direction front = safeFront(data.rotationFront(), data.rotationUp());
        Direction up = safeUp(data.rotationFront(), data.rotationUp());
        int stateKey = cacheStateKey(form, packedRotation, front, up);
        int generation = GENERATION;
        TileMeshCache cache = data.cache() == null ? new TileMeshCache() : tileMeshCache(data.cache());
        TileCacheEntry entry = cache.entry;

        if (entry == null || entry.generation() != generation || entry.stateKey() != stateKey)
        {
            entry = buildEntry(data, form, packedRotation, front, up, stateKey, generation, view, pos, randomSupplier);
            cache.entry = entry;
        }

        if (entry == null || !entry.hasGeometry())
        {
            return false;
        }

        if (entry.mesh() != null)
        {
            entry.mesh().outputTo(emitter);
            return true;
        }

        return emitManual(emitter, entry.quads(), entry.slots());
    }

    private static ItemCacheEntry itemCache(NbtCompound tag, String model, FacadeForm form)
    {
        int hash = tag.hashCode();
        int generation = GENERATION;
        ItemCacheEntry[] entries = ITEM_CACHE.get();

        for (ItemCacheEntry entry : entries)
        {
            if (entry != null && entry.generation == generation && entry.tag == tag && entry.hash == hash
                && entry.form == form && model.equals(entry.model))
            {
                return entry;
            }
        }

        int index = ITEM_CACHE_NEXT.get();
        ITEM_CACHE_NEXT.set((index + 1) & (entries.length - 1));
        ItemCacheEntry entry = entries[index];

        if (entry == null)
        {
            entry = new ItemCacheEntry();
            entries[index] = entry;
        }

        TileFacade.FaceRenderData[] faces = new TileFacade.FaceRenderData[6];

        for (Direction side : Direction.values())
        {
            NbtCompound face = tag.getCompound(side.getName());
            BlockState state = face.contains("State")
                ? NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), face.getCompound("State"))
                : Blocks.AIR.getDefaultState();
            Identifier texture = face.contains("Texture") ? Identifier.tryParse(face.getString("Texture")) : null;
            Direction source = Direction.byId(face.getInt("SourceFace"));

            if (state == null)
            {
                state = Blocks.AIR.getDefaultState();
            }

            if (source == null)
            {
                source = side;
            }

            faces[side.getId()] = new TileFacade.FaceRenderData(state, texture, source);
        }

        resolveSlotsInto(faces, null, null, Random.create(42L), entry.slots);
        entry.tag = tag;
        entry.hash = hash;
        entry.model = model;
        entry.form = form;
        entry.generation = generation;

        return entry;
    }

    public static boolean emitItem(QuadEmitter emitter, NbtCompound tag, FacadeForm form, RenderContext context)
    {
        if (tag == null)
        {
            return false;
        }

        String model = tag.getString("Model");

        if (model.isEmpty())
        {
            return false;
        }

        Direction front = FacadeRotation.directionByName(tag.getString("RotationFront"));
        Direction up = FacadeRotation.directionByName(tag.getString("RotationUp"));
        List<PreviewQuad> quads = rawQuads(model, form, front, up);

        if (quads.isEmpty())
        {
            return false;
        }

        SlotSnapshot slots = itemCache(tag, model, form).slots;
        int emitted = 0;

        for (int q = 0; q < quads.size(); q++)
        {
            PreviewQuad quad = quads.get(q);
            int faceId = quad.slot().getId();
            Sprite sprite = slots.sprites[faceId];

            if (sprite == null)
            {
                continue;
            }

            RenderMaterial material = FacadeBakedModel.materialFor(slots.layers[faceId]);

            if (material != null)
            {
                emitter.material(material);
            }

            float[] positions = quad.positions();
            float[] uvs = quad.uvs();

            for (int i = 0; i < 4; i++)
            {
                emitter.pos(i, positions[i * 3], positions[i * 3 + 1], positions[i * 3 + 2])
                    .uv(i, uvs[i * 2], uvs[i * 2 + 1]);
            }

            int tint = slots.tints[faceId];
            emitter.cullFace(null);
            emitter.nominalFace(quad.face());
            emitter.spriteBake(sprite, MutableQuadView.BAKE_NORMALIZED);
            emitter.color(tint, tint, tint, tint);
            emitter.colorIndex(-1);
            emitter.emit();
            emitted++;
        }

        return emitted > 0;
    }

    private static Direction rotatedFace(Matrix4f matrix, Direction face, Vector3f origin, Vector3f scratch)
    {
        scratch.set(face.getOffsetX(), face.getOffsetY(), face.getOffsetZ());
        matrix.transformPosition(scratch);
        scratch.sub(origin);
        float ax = Math.abs(scratch.x);
        float ay = Math.abs(scratch.y);
        float az = Math.abs(scratch.z);

        if (ax >= ay && ax >= az)
        {
            return scratch.x > 0F ? Direction.EAST : Direction.WEST;
        }

        if (ay >= az)
        {
            return scratch.y > 0F ? Direction.UP : Direction.DOWN;
        }

        return scratch.z > 0F ? Direction.SOUTH : Direction.NORTH;
    }

    private static Direction boundaryCullFace(float[] positions, Direction face)
    {
        if (face == null)
        {
            return null;
        }

        final float eps = 1.0E-4F;

        for (int i = 0; i < 4; i++)
        {
            float x = positions[i * 3];
            float y = positions[i * 3 + 1];
            float z = positions[i * 3 + 2];
            boolean onPlane = switch (face)
            {
                case DOWN -> Math.abs(y) <= eps;
                case UP -> Math.abs(y - 1F) <= eps;
                case NORTH -> Math.abs(z) <= eps;
                case SOUTH -> Math.abs(z - 1F) <= eps;
                case WEST -> Math.abs(x) <= eps;
                case EAST -> Math.abs(x - 1F) <= eps;
            };

            if (!onPlane)
            {
                return null;
            }
        }

        return face;
    }
}
