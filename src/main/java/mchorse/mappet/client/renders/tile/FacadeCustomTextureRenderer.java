package mchorse.mappet.client.renders.tile;

import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.client.renders.block.FacadeTextures;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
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
    private static final float OFFSET = 0.001F;
    private static final Map<BlockState, List<BakedQuad>> TEMPLATE_CACHE = new ConcurrentHashMap<>();

    @Override
    public int getRenderDistance()
    {
        return 512;
    }

    @Override
    public void render(TileFacade tile, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay)
    {
        if (tile.getWorld() == null)
        {
            return;
        }

        BlockState state = tile.getCachedState();
        List<BakedQuad> quads = templateQuads(BlockFacade.template(state));

        if (quads.isEmpty())
        {
            return;
        }

        MatrixStack.Entry entry = matrices.peek();
        Matrix4f matrix = entry.getPositionMatrix();
        BlockPos pos = tile.getPos();

        for (BakedQuad quad : quads)
        {
            Direction face = FacadeBakedModel.quadDirection(quad);

            if (face == null)
            {
                continue;
            }

            Identifier texture = tile.getTexture(face);

            if (texture == null)
            {
                continue;
            }

            Direction cullFace = quad.getFace();

            if (cullFace != null && isNeighbourOpaque(tile, pos, cullFace))
            {
                continue;
            }

            RenderLayer layer = FacadeTextures.layerFor(texture, false);
            VertexConsumer buffer = consumers.getBuffer(layer);
            float shade = FacadeBakedModel.faceShade(face);
            float nx = face.getOffsetX();
            float ny = face.getOffsetY();
            float nz = face.getOffsetZ();
            float[] uv = uv(quad, FacadeForm.of(state), face);
            int faceLight = cullFace != null ? lightAt(tile, pos.offset(cullFace), light) : light;

            for (int i = 0; i < 4; i++)
            {
                float x = FacadeBakedModel.quadX(quad, i) + nx * OFFSET;
                float y = FacadeBakedModel.quadY(quad, i) + ny * OFFSET;
                float z = FacadeBakedModel.quadZ(quad, i) + nz * OFFSET;

                buffer.vertex(matrix, x, y, z)
                    .color(shade, shade, shade, 1F)
                    .texture(uv[i * 2], uv[i * 2 + 1])
                    .overlay(overlay)
                    .light(faceLight)
                    .normal(entry.getNormalMatrix(), nx, ny, nz)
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

    /** Light of the cell in front of the face, matching vanilla block lighting. */
    private static int lightAt(TileFacade tile, BlockPos pos, int fallback)
    {
        try
        {
            BlockState state = tile.getWorld().getBlockState(pos);

            return WorldRenderer.getLightmapCoordinates(tile.getWorld(), state, pos);
        }
        catch (Exception ignored)
        {
            return fallback;
        }
    }

    private static boolean isNeighbourOpaque(TileFacade tile, BlockPos pos, Direction side)
    {
        BlockPos neighbour = pos.offset(side);
        BlockState state = tile.getWorld().getBlockState(neighbour);

        try
        {
            if (state.getBlock() instanceof mchorse.mappet.blocks.IFacadeBlock)
            {
                /*
                 * Only a full facade block covers the whole adjacent face.
                 * Slabs and stairs have partial shapes; treating them as a
                 * full opaque cover leaves holes on corner stairs.
                 */
                if (state.getBlock() != mchorse.mappet.Mappet.facadeBlock)
                {
                    return false;
                }

                if (tile.getWorld().getBlockEntity(neighbour) instanceof TileFacade other)
                {
                    return FacadeBakedModel.isFaceOpaque(other, side.getOpposite());
                }

                return false;
            }

            return state.isOpaqueFullCube(tile.getWorld(), neighbour);
        }
        catch (Exception ignored)
        {
            return false;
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

    /** Called when models are reloaded, so cached template quads never outlive their sprites. */
    public static void clearCache()
    {
        TEMPLATE_CACHE.clear();
    }
}
