package mchorse.mappet.client.renders.block;

import mchorse.mappet.client.CustomBlockPack;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.WallMountedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.WallMountLocation;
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
 */
public final class FacadeMeshRenderer
{
    public record Slot(Sprite sprite, int tint, FacadeBakedModel.FaceLayer layer) {}

    public record PreviewQuad(Direction slot, float[] positions, float[] uvs) {}

    private static final Map<String, ConfigMesh> MESH_CACHE = new ConcurrentHashMap<String, ConfigMesh>();
    private static final Set<String> MISSES = ConcurrentHashMap.newKeySet();
    private static final ConfigMesh MISSING = new ConfigMesh(Collections.emptyList(), 0F, 0F, 0F, 0F, 0F, 0F);
    private static final ThreadLocal<Vector3f> SCRATCH = ThreadLocal.withInitial(Vector3f::new);
    private static final ThreadLocal<Vector3f> SCRATCH_ORIGIN = ThreadLocal.withInitial(Vector3f::new);

    private FacadeMeshRenderer() {}

    public static void clearCache()
    {
        MESH_CACHE.clear();
        MISSES.clear();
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

    private static int facingDegrees(Direction facing)
    {
        if (facing == null)
        {
            return 0;
        }

        return switch (facing)
        {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
    }

    /** Same orientation conventions as custom block custom JSON models. */
    public static Matrix4f rotationMatrix(BlockState state, FacadeForm form)
    {
        if (state == null || form == null)
        {
            return null;
        }

        int x = 0;
        int y = 0;

        switch (form)
        {
            case STAIRS -> {
                if (state.contains(HorizontalFacingBlock.FACING))
                {
                    y = facingDegrees(state.get(HorizontalFacingBlock.FACING)) + 270;
                }

                if (state.contains(StairsBlock.HALF) && state.get(StairsBlock.HALF) == BlockHalf.TOP)
                {
                    x = 180;
                }
            }
            case SLAB_TOP -> x = 180;
            case DOOR -> {
                if (state.contains(HorizontalFacingBlock.FACING))
                {
                    y = facingDegrees(state.get(HorizontalFacingBlock.FACING)) + 270;

                    if (state.contains(DoorBlock.OPEN) && state.get(DoorBlock.OPEN))
                    {
                        boolean right = state.contains(DoorBlock.HINGE) && state.get(DoorBlock.HINGE) == DoorHinge.RIGHT;
                        y += right ? 270 : 90;
                    }
                }
            }
            case TRAPDOOR -> {
                if (state.contains(HorizontalFacingBlock.FACING))
                {
                    y = facingDegrees(state.get(HorizontalFacingBlock.FACING));
                }

                if (state.contains(TrapdoorBlock.OPEN) && state.get(TrapdoorBlock.OPEN))
                {
                    x = 90;
                }
                else if (state.contains(TrapdoorBlock.HALF) && state.get(TrapdoorBlock.HALF) == BlockHalf.TOP)
                {
                    x = 180;
                }
            }
            case FENCE_GATE -> {
                if (state.contains(HorizontalFacingBlock.FACING))
                {
                    y = facingDegrees(state.get(HorizontalFacingBlock.FACING)) + 180;
                }
            }
            case BUTTON -> {
                if (state.contains(HorizontalFacingBlock.FACING))
                {
                    y = facingDegrees(state.get(HorizontalFacingBlock.FACING));
                }

                if (state.contains(WallMountedBlock.FACE))
                {
                    WallMountLocation location = state.get(WallMountedBlock.FACE);

                    if (location == WallMountLocation.CEILING)
                    {
                        x = 180;
                        y = (y + 180) % 360;
                    }
                    else if (location == WallMountLocation.WALL)
                    {
                        x = 90;
                    }
                }
            }
            default -> {
            }
        }

        x = ((x % 360) + 360) % 360;
        y = ((y % 360) + 360) % 360;

        if (x == 0 && y == 0)
        {
            return null;
        }

        Matrix4f matrix = new Matrix4f();
        matrix.translate(0.5F, 0.5F, 0.5F);

        if (x != 0)
        {
            matrix.rotateX((float) Math.toRadians(x));
        }

        if (y != 0)
        {
            matrix.rotateY((float) Math.toRadians(y));
        }

        matrix.translate(-0.5F, -0.5F, -0.5F);

        return matrix;
    }

    public static Slot[] resolveSlots(TileFacade.FaceRenderData[] faces, BlockRenderView view, BlockPos pos,
        Random random)
    {
        Slot[] slots = new Slot[6];
        BlockState fallbackState = null;
        Direction fallbackSource = null;

        for (Direction side : Direction.values())
        {
            TileFacade.FaceRenderData face = faces == null ? null : faces[side.getId()];

            if (face != null && face.texture() == null && face.state() != null && !face.state().isAir())
            {
                fallbackState = face.state();
                fallbackSource = face.sourceFace() == null ? side : face.sourceFace();
                break;
            }
        }

        for (Direction side : Direction.values())
        {
            TileFacade.FaceRenderData face = faces == null ? null : faces[side.getId()];
            Slot slot = null;

            if (face != null)
            {
                if (face.texture() != null)
                {
                    FacadeBakedModel.FaceTexture texture = FacadeBakedModel.resolveDirectTexture(face.texture());

                    if (texture != null)
                    {
                        slot = new Slot(texture.sprite(), -1, texture.layer());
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

                    slot = resolveMaterialSlot(material, source, view, pos, random);
                }
            }

            if (slot == null && (face == null || face.texture() == null) && fallbackState != null)
            {
                slot = resolveMaterialSlot(fallbackState, fallbackSource == null ? side : fallbackSource, view, pos, random);
            }

            slots[side.getId()] = slot;
        }

        return slots;
    }

    private static Slot resolveMaterialSlot(BlockState material, Direction sourceFace, BlockRenderView view, BlockPos pos,
        Random random)
    {
        if (material == null || material.isAir())
        {
            return null;
        }

        FacadeBakedModel.FaceTexture texture = FacadeBakedModel.resolveFaceTexture(material, sourceFace, random);

        if (texture == null || texture.sprite() == null)
        {
            return null;
        }

        int tint = FacadeBakedModel.resolveTintColor(material, texture, view, pos);

        return new Slot(texture.sprite(), tint, texture.layer());
    }

    public static boolean emitBlock(QuadEmitter emitter, TileFacade.FacadeRenderData data, BlockState state,
        BlockRenderView view, BlockPos pos, Supplier<Random> randomSupplier)
    {
        if (data == null)
        {
            return false;
        }

        ConfigMesh mesh = getMesh(data.model());

        if (mesh == null || mesh.quads.isEmpty())
        {
            return false;
        }

        FacadeForm form = FacadeForm.of(state);
        Random random = randomSupplier == null ? Random.create() : randomSupplier.get();
        Slot[] slots = resolveSlots(data.faces(), view, pos, random);
        boolean any = false;

        for (Slot slot : slots)
        {
            if (slot != null)
            {
                any = true;
                break;
            }
        }

        if (!any)
        {
            return false;
        }

        Matrix4f matrix = rotationMatrix(state, form);
        int yaw = defaultYaw(form);
        Vector3f scratch = matrix == null ? null : SCRATCH.get();
        Vector3f origin = matrix == null ? null : SCRATCH_ORIGIN.get();
        int emitted = 0;

        if (matrix != null)
        {
            origin.set(0F, 0F, 0F);
            matrix.transformPosition(origin);
        }

        for (ConfigMesh.Quad quad : mesh.quads)
        {
            Direction slotDir = rotateDirection(quad.face(), yaw);
            Slot slot = slots[slotDir.getId()];

            if (slot == null)
            {
                continue;
            }

            RenderMaterial material = FacadeBakedModel.materialFor(slot.layer());

            if (material != null)
            {
                emitter.material(material);
            }

            ConfigMesh.Vertex[] vertices = quad.vertices();

            for (int i = 0; i < 4; i++)
            {
                ConfigMesh.Vertex vertex = vertices[i];
                float x = vertex.x();
                float y = vertex.y();
                float z = vertex.z();

                if (matrix != null)
                {
                    scratch.set(x - 0.5F, y - 0.5F, z - 0.5F);
                    matrix.transformPosition(scratch);
                    x = scratch.x + 0.5F;
                    y = scratch.y + 0.5F;
                    z = scratch.z + 0.5F;
                }

                emitter.pos(i, x, y, z).uv(i, vertex.u(), vertex.v());
            }

            Direction face = matrix == null ? quad.face() : rotatedFace(matrix, quad.face(), origin);
            emitter.cullFace(null);
            emitter.nominalFace(face);
            emitter.spriteBake(slot.sprite(), MutableQuadView.BAKE_NORMALIZED);
            emitter.color(slot.tint(), slot.tint(), slot.tint(), slot.tint());
            emitter.colorIndex(-1);
            emitter.emit();
            emitted++;
        }

        return emitted > 0;
    }

    public static boolean emitItem(QuadEmitter emitter, NbtCompound tag, FacadeForm form, RenderContext context)
    {
        if (tag == null)
        {
            return false;
        }

        String model = tag.getString("Model");
        ConfigMesh mesh = getMesh(model);

        if (mesh == null || mesh.quads.isEmpty())
        {
            return false;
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

        Random random = Random.create(42L);
        Slot[] slots = resolveSlots(faces, null, null, random);
        int yaw = defaultYaw(form);
        int emitted = 0;

        for (ConfigMesh.Quad quad : mesh.quads)
        {
            Direction slotDir = rotateDirection(quad.face(), yaw);
            Slot slot = slots[slotDir.getId()];

            if (slot == null)
            {
                continue;
            }

            RenderMaterial material = FacadeBakedModel.materialFor(slot.layer());

            if (material != null)
            {
                emitter.material(material);
            }

            ConfigMesh.Vertex[] vertices = quad.vertices();

            for (int i = 0; i < 4; i++)
            {
                ConfigMesh.Vertex vertex = vertices[i];

                emitter.pos(i, vertex.x(), vertex.y(), vertex.z()).uv(i, vertex.u(), vertex.v());
            }

            emitter.cullFace(null);
            emitter.nominalFace(quad.face());
            emitter.spriteBake(slot.sprite(), MutableQuadView.BAKE_NORMALIZED);
            emitter.color(slot.tint(), slot.tint(), slot.tint(), slot.tint());
            emitter.colorIndex(-1);
            emitter.emit();
            emitted++;
        }

        return emitted > 0;
    }

    public static List<PreviewQuad> previewQuads(String model, FacadeForm form, BlockState templateState)
    {
        ConfigMesh mesh = getMesh(model);

        if (mesh == null || mesh.quads.isEmpty())
        {
            return Collections.emptyList();
        }

        Matrix4f matrix = rotationMatrix(templateState, form);
        int yaw = defaultYaw(form);
        List<PreviewQuad> result = new ArrayList<PreviewQuad>(mesh.quads.size());
        Vector3f scratch = matrix == null ? null : SCRATCH.get();

        for (ConfigMesh.Quad quad : mesh.quads)
        {
            Direction slotDir = rotateDirection(quad.face(), yaw);
            float[] positions = new float[12];
            float[] uvs = new float[8];
            ConfigMesh.Vertex[] vertices = quad.vertices();

            for (int i = 0; i < 4; i++)
            {
                ConfigMesh.Vertex vertex = vertices[i];
                float x = vertex.x();
                float y = vertex.y();
                float z = vertex.z();

                if (matrix != null)
                {
                    scratch.set(x - 0.5F, y - 0.5F, z - 0.5F);
                    matrix.transformPosition(scratch);
                    x = scratch.x + 0.5F;
                    y = scratch.y + 0.5F;
                    z = scratch.z + 0.5F;
                }

                positions[i * 3] = x;
                positions[i * 3 + 1] = y;
                positions[i * 3 + 2] = z;
                uvs[i * 2] = vertex.u();
                uvs[i * 2 + 1] = vertex.v();
            }

            result.add(new PreviewQuad(slotDir, positions, uvs));
        }

        return result;
    }

    /** Untransformed mesh quads for item rendering (no blockstate/form rotation). */
    public static List<PreviewQuad> rawQuads(String model, FacadeForm form)
    {
        ConfigMesh mesh = getMesh(model);

        if (mesh == null || mesh.quads.isEmpty())
        {
            return Collections.emptyList();
        }

        int yaw = defaultYaw(form);
        List<PreviewQuad> result = new ArrayList<PreviewQuad>(mesh.quads.size());

        for (ConfigMesh.Quad quad : mesh.quads)
        {
            Direction slotDir = rotateDirection(quad.face(), yaw);
            float[] positions = new float[12];
            float[] uvs = new float[8];
            ConfigMesh.Vertex[] vertices = quad.vertices();

            for (int i = 0; i < 4; i++)
            {
                ConfigMesh.Vertex vertex = vertices[i];

                positions[i * 3] = vertex.x();
                positions[i * 3 + 1] = vertex.y();
                positions[i * 3 + 2] = vertex.z();
                uvs[i * 2] = vertex.u();
                uvs[i * 2 + 1] = vertex.v();
            }

            result.add(new PreviewQuad(slotDir, positions, uvs));
        }

        return result;
    }

    private static Direction rotatedFace(Matrix4f matrix, Direction face, Vector3f origin)
    {
        Vector3f normal = SCRATCH.get();
        normal.set(face.getOffsetX(), face.getOffsetY(), face.getOffsetZ());
        matrix.transformPosition(normal);
        normal.sub(origin);
        float ax = Math.abs(normal.x);
        float ay = Math.abs(normal.y);
        float az = Math.abs(normal.z);

        if (ax >= ay && ax >= az)
        {
            return normal.x > 0F ? Direction.EAST : Direction.WEST;
        }

        if (ay >= az)
        {
            return normal.y > 0F ? Direction.UP : Direction.DOWN;
        }

        return normal.z > 0F ? Direction.SOUTH : Direction.NORTH;
    }
}
