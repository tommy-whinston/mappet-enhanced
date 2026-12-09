package mchorse.mappet.client.renders.tile;

import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import org.joml.Matrix4f;

/**
 * Fallback renderer for clients where Sodium is installed without Indium.
 *
 * <p>Sodium without Indium ignores FabricBakedModel and renders the vanilla
 * fallback quads of the facade, which shows the default facade texture. This
 * block entity renderer paints the actual per-face materials on top, so the
 * block remains usable without asking users to install another mod.</p>
 */
public class FacadeFallbackRenderer implements BlockEntityRenderer<TileFacade>
{
    private static final float OFFSET = 0.001F;

    /**
     * Chunk-baked facades render at normal view distance, so the fallback must
     * not disappear 64 blocks away (the vanilla block entity renderer default).
     */
    @Override
    public int getRenderDistance()
    {
        return 512;
    }

    @Override
    public void render(TileFacade tile, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay)
    {
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f matrix = entry.getPositionMatrix();

        for (Direction side : Direction.values())
        {
            BlockState material = tile.getMaterial(side);

            if (material == null || material.isAir())
            {
                continue;
            }

            FacadeBakedModel.FaceTexture texture = FacadeBakedModel.getFacadeSideTexture(tile, side);

            if (texture == null)
            {
                continue;
            }

            RenderLayer layer = switch (texture.layer())
            {
                case OPAQUE, CUTOUT -> RenderLayer.getCutout();
                case TRANSLUCENT -> RenderLayer.getTranslucent();
            };
            VertexConsumer buffer = consumers.getBuffer(layer);
            Sprite sprite = texture.sprite();
            float[] vertices = faceVertices(side);
            float nx = side.getOffsetX();
            float ny = side.getOffsetY();
            float nz = side.getOffsetZ();
            float ox = nx * OFFSET;
            float oy = ny * OFFSET;
            float oz = nz * OFFSET;

            this.vertex(buffer, entry, matrix, vertices, 0, sprite, side, nx, ny, nz, ox, oy, oz, light, overlay);
            this.vertex(buffer, entry, matrix, vertices, 3, sprite, side, nx, ny, nz, ox, oy, oz, light, overlay);
            this.vertex(buffer, entry, matrix, vertices, 6, sprite, side, nx, ny, nz, ox, oy, oz, light, overlay);
            this.vertex(buffer, entry, matrix, vertices, 9, sprite, side, nx, ny, nz, ox, oy, oz, light, overlay);
        }
    }

    private void vertex(VertexConsumer buffer, MatrixStack.Entry entry, Matrix4f matrix, float[] vertices, int offset,
        Sprite sprite, Direction side, float nx, float ny, float nz, float ox, float oy, float oz, int light, int overlay)
    {
        float x = vertices[offset];
        float y = vertices[offset + 1];
        float z = vertices[offset + 2];
        float[] uv = faceUV(side, x, y, z);
        float shade = faceShade(side);

        buffer.vertex(matrix, x + ox, y + oy, z + oz)
            .color(shade, shade, shade, 1F)
            .texture(sprite.getMinU() + uv[0] * (sprite.getMaxU() - sprite.getMinU()),
                sprite.getMinV() + uv[1] * (sprite.getMaxV() - sprite.getMinV()))
            .overlay(overlay)
            .light(light)
            .normal(entry.getNormalMatrix(), nx, ny, nz)
            .next();
    }

    private static float[] faceVertices(Direction side)
    {
        switch (side)
        {
            case UP:
                return new float[] {0, 1, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0};
            case DOWN:
                return new float[] {0, 0, 1, 0, 0, 0, 1, 0, 0, 1, 0, 1};
            case NORTH:
                return new float[] {1, 1, 0, 1, 0, 0, 0, 0, 0, 0, 1, 0};
            case SOUTH:
                return new float[] {0, 1, 1, 0, 0, 1, 1, 0, 1, 1, 1, 1};
            case WEST:
                return new float[] {0, 1, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1};
            case EAST:
                return new float[] {1, 1, 1, 1, 0, 1, 1, 0, 0, 1, 1, 0};
            default:
                return new float[12];
        }
    }

    private static float[] faceUV(Direction side, float x, float y, float z)
    {
        return switch (side)
        {
            case EAST -> new float[] {1F - z, 1F - y};
            case WEST -> new float[] {z, 1F - y};
            case NORTH -> new float[] {1F - x, 1F - y};
            case SOUTH -> new float[] {x, 1F - y};
            case DOWN -> new float[] {x, z};
            case UP -> new float[] {x, z};
        };
    }

    /** Vanilla directional shading, so the fallback matches surrounding blocks. */
    private static float faceShade(Direction side)
    {
        return switch (side)
        {
            case UP -> 1F;
            case DOWN -> 0.5F;
            case NORTH, SOUTH -> 0.8F;
            case EAST, WEST -> 0.6F;
        };
    }
}
