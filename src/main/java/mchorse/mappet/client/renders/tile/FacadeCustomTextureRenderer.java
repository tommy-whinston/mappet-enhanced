package mchorse.mappet.client.renders.tile;

import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.client.renders.block.FacadeMeshRenderer;
import mchorse.mappet.client.renders.block.FacadeTextures;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Draws facade faces that use a direct texture chosen through McLib's texture
 * picker (Blockbuster/Chameleon config images and arbitrary resource-pack
 * textures).
 *
 * <p>Such images are not stitched into the block atlas, so they can't be baked
 * into chunk meshes like block-material faces. Everything else about the
 * facade (shape, collision, other faces) still goes through the normal block
 * path; this renderer only fills in the custom-texture quads on top.</p>
 */
public class FacadeCustomTextureRenderer implements BlockEntityRenderer<TileFacade>
{
    /*
     * Entity render layers run minecraft_mix_light in their vertex shader:
     * the vertex color is multiplied by a directional light factor derived
     * from the normal (0.4 + 0.6 * |L . n| for world rendering). Passing the
     * world light direction itself as the normal makes that factor exactly 1,
     * so the smooth lighting applied in the vertex color and lightmap is not
     * darkened a second time.
     */
    private static final float LIGHT_DIR_X;
    private static final float LIGHT_DIR_Y;
    private static final float LIGHT_DIR_Z;

    /*
     * Sodium/Indium's terrain shader samples the lightmap a little below the
     * centre of the brightest texel, so full-sky chunk-mesh faces come out a
     * few percent darker than the entity shader's exact texel lookup. This
     * compensation keeps custom-texture faces at the same brightness as the
     * chunk-mesh blocks next to them.
     */
    private static final float SHADE_COMPENSATION = 0.9673F;

    static
    {
        float x = 0.2F;
        float y = 1F;
        float z = -0.7F;
        float length = (float) Math.sqrt(x * x + y * y + z * z);

        LIGHT_DIR_X = x / length;
        LIGHT_DIR_Y = y / length;
        LIGHT_DIR_Z = z / length;
    }

    private static final Map<BlockState, List<BakedQuad>> TEMPLATE_CACHE = new ConcurrentHashMap<>();
    private static final Map<TemplateQuadKey, List<RenderQuad>> RENDER_QUADS_CACHE = new ConcurrentHashMap<>();
    private static final ThreadLocal<RenderScratch> SCRATCH = ThreadLocal.withInitial(RenderScratch::new);

    private record TemplateQuadKey(BlockState templateState, FacadeForm form) {}
    private record RenderQuad(Direction face, Direction cullFace, float[] positions, float[] uvs, boolean onBlockFace) {}

    private static final class RenderScratch
    {
        final FacadeSmoothLighting.Workspace lighting = new FacadeSmoothLighting.Workspace();
        final FacadeSmoothLighting.Workspace[] meshLighting = new FacadeSmoothLighting.Workspace[6];
        final boolean[] meshLightValid = new boolean[6];
        final byte[] sideVisible = new byte[6];
        final RenderLayer[] layers = new RenderLayer[6];
        final VertexConsumer[] buffers = new VertexConsumer[6];
        boolean lightValid;
        Direction lightFace;
        boolean lightOnFace;
    }

    private static boolean shouldDrawCached(RenderScratch scratch, TileFacade tile, BlockState state, BlockPos pos,
        Direction side)
    {
        int id = side.getId();
        byte cached = scratch.sideVisible[id];

        if (cached == 0)
        {
            cached = shouldDrawSide(tile, state, pos, side) ? (byte) 2 : (byte) 1;
            scratch.sideVisible[id] = cached;
        }

        return cached == 2;
    }

    @Override
    public int getRenderDistance()
    {
        return 512;
    }

    @Override
    public void render(TileFacade tile, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay)
    {
        if (tile.getWorld() == null || !tile.hasCustomTextures())
        {
            return;
        }

        int customMask = customRenderMask(tile);

        if (customMask == 0)
        {
            /* Every custom texture is stitched into the block atlas and baked into the chunk mesh. */
            return;
        }

        BlockState state = tile.getCachedState();
        FacadeForm form = FacadeForm.of(state);
        String model = tile.getModel();

        if (model != null && !model.isEmpty() && FacadeMeshRenderer.getMesh(model) != null)
        {
            this.renderMesh(tile, state, form, model, customMask, matrices, consumers, overlay);
            return;
        }

        List<RenderQuad> quads = renderQuads(BlockFacade.template(state), form);

        if (quads.isEmpty())
        {
            return;
        }

        MatrixStack.Entry entry = matrices.peek();
        Matrix4f matrix = entry.getPositionMatrix();
        BlockPos pos = tile.getPos();
        RenderScratch scratch = SCRATCH.get();
        scratch.lightValid = false;
        RenderLayer[] layers = scratch.layers;
        VertexConsumer[] buffers = scratch.buffers;

        for (int i = 0; i < 6; i++)
        {
            layers[i] = null;
            buffers[i] = null;
            scratch.sideVisible[i] = 0;
        }

        for (RenderQuad quad : quads)
        {
            Direction face = quad.face();
            int faceId = face.getId();

            if ((customMask & (1 << faceId)) == 0)
            {
                continue;
            }

            Identifier texture = tile.getTexture(face);

            if (texture == null)
            {
                continue;
            }

            Direction cullFace = quad.cullFace();

            if (cullFace != null && !shouldDrawCached(scratch, tile, state, pos, cullFace))
            {
                continue;
            }

            RenderLayer layer = layers[faceId];

            if (layer == null)
            {
                layer = FacadeTextures.layerFor(texture, false);
                layers[faceId] = layer;
            }

            VertexConsumer buffer = buffers[faceId];

            if (buffer == null)
            {
                buffer = consumers.getBuffer(layer);
                buffers[faceId] = buffer;
            }

            float[] positions = quad.positions();
            float[] uvs = quad.uvs();
            FacadeSmoothLighting.Workspace lighting = scratch.lighting;

            if (!scratch.lightValid || scratch.lightFace != face || scratch.lightOnFace != quad.onBlockFace())
            {
                FacadeSmoothLighting.compute(lighting, tile.getWorld(), pos, face, quad.onBlockFace(), true);
                scratch.lightFace = face;
                scratch.lightOnFace = quad.onBlockFace();
                scratch.lightValid = true;
            }

            float[] weights = lighting.weights;

            for (int i = 0; i < 4; i++)
            {
                float x = positions[i * 3];
                float y = positions[i * 3 + 1];
                float z = positions[i * 3 + 2];

                FacadeSmoothLighting.weights(face, x, y, z, weights);

                float shade = FacadeSmoothLighting.ao(lighting, weights) * SHADE_COMPENSATION;
                int vertexLight = FacadeSmoothLighting.light(lighting, weights);

                /* Keep the exact template coordinates: an outward offset opens
                   a see-through hairline gap at seams with neighbours. */
                buffer.vertex(matrix, x, y, z)
                    .color(shade, shade, shade, 1F)
                    .texture(uvs[i * 2], uvs[i * 2 + 1])
                    .overlay(overlay)
                    .light(vertexLight)
                    .normal(entry.getNormalMatrix(), LIGHT_DIR_X, LIGHT_DIR_Y, LIGHT_DIR_Z)
                    .next();
            }
        }
    }

    private void renderMesh(TileFacade tile, BlockState state, FacadeForm form, String model, int customMask,
        MatrixStack matrices, VertexConsumerProvider consumers, int overlay)
    {
        BlockPos pos = tile.getPos();
        List<FacadeMeshRenderer.PreviewQuad> quads = FacadeMeshRenderer.previewQuads(model, form, state,
            tile.getRotationFront(), tile.getRotationUp());

        if (quads.isEmpty())
        {
            return;
        }

        MatrixStack.Entry entry = matrices.peek();
        Matrix4f matrix = entry.getPositionMatrix();
        RenderScratch scratch = SCRATCH.get();
        scratch.lightValid = false;
        RenderLayer[] layers = scratch.layers;
        VertexConsumer[] buffers = scratch.buffers;

        for (int i = 0; i < 6; i++)
        {
            layers[i] = null;
            buffers[i] = null;
            scratch.sideVisible[i] = 0;
            scratch.meshLightValid[i] = false;
        }

        for (FacadeMeshRenderer.PreviewQuad quad : quads)
        {
            Direction slot = quad.slot();
            int faceId = slot.getId();

            if ((customMask & (1 << faceId)) == 0)
            {
                continue;
            }

            Identifier texture = tile.getTexture(slot);

            if (texture == null)
            {
                continue;
            }

            Direction cullFace = quad.cullFace();

            if (cullFace != null && !shouldDrawCached(scratch, tile, state, pos, cullFace))
            {
                continue;
            }

            RenderLayer layer = layers[faceId];

            if (layer == null)
            {
                layer = FacadeTextures.layerFor(texture, false);
                layers[faceId] = layer;
            }

            VertexConsumer buffer = buffers[faceId];

            if (buffer == null)
            {
                buffer = consumers.getBuffer(layer);
                buffers[faceId] = buffer;
            }

            float[] positions = quad.positions();
            float[] uvs = quad.uvs();
            Direction lightFace = quad.face() == null ? Direction.UP : quad.face();
            int lightFaceId = lightFace.getId();
            FacadeSmoothLighting.Workspace lighting = scratch.meshLighting[lightFaceId];

            if (!scratch.meshLightValid[lightFaceId])
            {
                if (lighting == null)
                {
                    lighting = new FacadeSmoothLighting.Workspace();
                    scratch.meshLighting[lightFaceId] = lighting;
                }

                FacadeSmoothLighting.compute(lighting, tile.getWorld(), pos, lightFace, false, true);
                scratch.meshLightValid[lightFaceId] = true;
            }

            float[] weights = lighting.weights;

            for (int i = 0; i < 4; i++)
            {
                float x = positions[i * 3];
                float y = positions[i * 3 + 1];
                float z = positions[i * 3 + 2];

                FacadeSmoothLighting.weights(lightFace, x, y, z, weights);

                float shade = FacadeSmoothLighting.ao(lighting, weights) * SHADE_COMPENSATION;
                int vertexLight = FacadeSmoothLighting.light(lighting, weights);

                buffer.vertex(matrix, x, y, z)
                    .color(shade, shade, shade, 1F)
                    .texture(uvs[i * 2], uvs[i * 2 + 1])
                    .overlay(overlay)
                    .light(vertexLight)
                    .normal(entry.getNormalMatrix(), LIGHT_DIR_X, LIGHT_DIR_Y, LIGHT_DIR_Z)
                    .next();
            }
        }
    }

    /**
     * Full cubes map the image by vertex position, exactly like the block
     * atlas UV lock used by material faces. Shaped forms keep vanilla template
     * UVs, so slabs and stairs look like their vanilla counterparts.
     */
    public static float[] uv(BakedQuad quad, FacadeForm form, Direction face)
    {
        if (form == FacadeForm.FULL || form == FacadeForm.SLAB_DOUBLE)
        {
            float[] result = new float[8];

            for (int i = 0; i < 4; i++)
            {
                float x = FacadeBakedModel.quadX(quad, i);
                float y = FacadeBakedModel.quadY(quad, i);
                float z = FacadeBakedModel.quadZ(quad, i);

                switch (face)
                {
                    case EAST -> { result[i * 2] = 1F - z; result[i * 2 + 1] = 1F - y; }
                    case WEST -> { result[i * 2] = z; result[i * 2 + 1] = 1F - y; }
                    case NORTH -> { result[i * 2] = 1F - x; result[i * 2 + 1] = 1F - y; }
                    case SOUTH -> { result[i * 2] = x; result[i * 2 + 1] = 1F - y; }
                    case DOWN -> { result[i * 2] = x; result[i * 2 + 1] = 1F - z; }
                    case UP -> { result[i * 2] = x; result[i * 2 + 1] = z; }
                }
            }

            return result;
        }

        float[] result = new float[8];

        for (int i = 0; i < 4; i++)
        {
            result[i * 2] = FacadeBakedModel.quadRelU(quad, i);
            result[i * 2 + 1] = FacadeBakedModel.quadRelV(quad, i);
        }

        return result;
    }

    /**
     * Bitmask of faces whose direct texture is not in the block atlas and has
     * to be drawn by this renderer. Cached on the tile and invalidated when
     * the tile data or the atlas changes.
     */
    private static int customRenderMask(TileFacade tile)
    {
        int generation = FacadeBakedModel.spriteGeneration();

        if (!tile.isCustomRenderMaskValid(generation))
        {
            int mask = 0;

            for (Direction side : Direction.values())
            {
                Identifier texture = tile.getTexture(side);

                if (texture != null && !FacadeBakedModel.isDirectTextureBaked(texture))
                {
                    mask |= 1 << side.getId();
                }
            }

            tile.setCustomRenderMask(mask, generation);
        }

        return tile.getCustomRenderMask();
    }

    /**
     * Culling for a custom-texture quad group, using the same vanilla rule as
     * baked chunk meshes. The facade's own culling face already reflects the
     * opacity of this face; the neighbour keeps its real partial shape.
     */
    private static boolean shouldDrawSide(TileFacade tile, BlockState state, BlockPos pos, Direction side)
    {
        try
        {
            return Block.shouldDrawSide(state, tile.getWorld(), pos, side, pos.offset(side));
        }
        catch (Exception ignored)
        {
            return true;
        }
    }

    public static List<BakedQuad> templateQuads(BlockState templateState)
    {
        return TEMPLATE_CACHE.computeIfAbsent(templateState, state -> {
            List<BakedQuad> result = new ArrayList<>();
            MinecraftClient mc = MinecraftClient.getInstance();
            BakedModel model = mc.getBlockRenderManager().getModel(state);
            Random random = Random.create(42L);

            for (Direction direction : Direction.values())
            {
                result.addAll(model.getQuads(state, direction, random));
            }

            result.addAll(model.getQuads(state, null, random));

            return result;
        });
    }

    private static List<RenderQuad> renderQuads(BlockState templateState, FacadeForm form)
    {
        TemplateQuadKey key = new TemplateQuadKey(templateState, form);
        List<RenderQuad> cached = RENDER_QUADS_CACHE.get(key);

        if (cached != null)
        {
            return cached;
        }

        BakedModel model = MinecraftClient.getInstance().getBlockRenderManager().getModel(templateState);
        Random random = Random.create(42L);
        List<RenderQuad> result = new ArrayList<>();

        /*
         * Keep the quad groups of the template model. A quad only has a
         * culling face when its JSON declared one; quads from the general list
         * (face not touching a block boundary) must never be culled.
         */
        for (Direction group : Direction.values())
        {
            for (BakedQuad quad : model.getQuads(templateState, group, random))
            {
                addRenderQuad(result, quad, group, form);
            }
        }

        for (BakedQuad quad : model.getQuads(templateState, null, random))
        {
            addRenderQuad(result, quad, null, form);
        }

        if (RENDER_QUADS_CACHE.size() > 4096)
        {
            RENDER_QUADS_CACHE.clear();
        }

        RENDER_QUADS_CACHE.put(key, result);

        return result;
    }

    private static void addRenderQuad(List<RenderQuad> result, BakedQuad quad, Direction cullFace, FacadeForm form)
    {
        Direction face = FacadeBakedModel.quadDirection(quad);

        if (face == null)
        {
            return;
        }

        float[] positions = new float[12];

        for (int i = 0; i < 4; i++)
        {
            positions[i * 3] = FacadeBakedModel.quadX(quad, i);
            positions[i * 3 + 1] = FacadeBakedModel.quadY(quad, i);
            positions[i * 3 + 2] = FacadeBakedModel.quadZ(quad, i);
        }

        result.add(new RenderQuad(face, cullFace, positions, uv(quad, form, face),
            FacadeSmoothLighting.isOnBlockFace(positions, face)));
    }

    /** Called when models are reloaded, so cached template quads never outlive their sprites. */
    public static void clearCache()
    {
        TEMPLATE_CACHE.clear();
        RENDER_QUADS_CACHE.clear();
    }
}
