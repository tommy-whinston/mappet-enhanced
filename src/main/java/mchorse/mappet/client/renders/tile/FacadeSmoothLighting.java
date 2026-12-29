package mchorse.mappet.client.renders.tile;

import net.minecraft.block.BlockState;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.LightType;

/**
 * Per-vertex smooth lighting and ambient occlusion for facade faces that use a
 * custom texture. The math mirrors the vanilla chunk mesher as used by Indium
 * (Sodium), so custom-texture faces receive the same face shade, corner
 * ambient occlusion and smooth lightmap as the block faces around them.
 */
final class FacadeSmoothLighting
{
    private static final Direction[][] NEIGHBORS = new Direction[6][];

    static
    {
        NEIGHBORS[Direction.DOWN.getId()] = new Direction[] { Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH };
        NEIGHBORS[Direction.UP.getId()] = new Direction[] { Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH };
        NEIGHBORS[Direction.NORTH.getId()] = new Direction[] { Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST };
        NEIGHBORS[Direction.SOUTH.getId()] = new Direction[] { Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP };
        NEIGHBORS[Direction.WEST.getId()] = new Direction[] { Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH };
        NEIGHBORS[Direction.EAST.getId()] = new Direction[] { Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH };
    }

    private static final class Cell
    {
        int light;
        float ao;
        boolean opaque;
        boolean fullOpaque;
        boolean emissive;
    }

    static final class FaceData
    {
        final float[] ao = new float[4];
        final int[] light = new int[4];

        float ao(float[] weights)
        {
            return this.ao[0] * weights[0] + this.ao[1] * weights[1] + this.ao[2] * weights[2] + this.ao[3] * weights[3];
        }

        int light(float[] weights)
        {
            float block = 0F;
            float sky = 0F;

            for (int i = 0; i < 4; i++)
            {
                block += (this.light[i] & 0xFFFF) * weights[i];
                sky += ((this.light[i] >>> 16) & 0xFFFF) * weights[i];
            }

            return (((int) sky) & 0xFF) << 16 | (((int) block) & 0xFF);
        }
    }

    private FacadeSmoothLighting()
    {}

    static FaceData compute(BlockRenderView world, BlockPos pos, Direction face, boolean onBlockFace, boolean shaded)
    {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        int lx = x + (onBlockFace ? face.getOffsetX() : 0);
        int ly = y + (onBlockFace ? face.getOffsetY() : 0);
        int lz = z + (onBlockFace ? face.getOffsetZ() : 0);
        Direction[] n = NEIGHBORS[face.getId()];

        Cell c0 = sample(world, lx + n[0].getOffsetX(), ly + n[0].getOffsetY(), lz + n[0].getOffsetZ());
        Cell c1 = sample(world, lx + n[1].getOffsetX(), ly + n[1].getOffsetY(), lz + n[1].getOffsetZ());
        Cell c2 = sample(world, lx + n[2].getOffsetX(), ly + n[2].getOffsetY(), lz + n[2].getOffsetZ());
        Cell c3 = sample(world, lx + n[3].getOffsetX(), ly + n[3].getOffsetY(), lz + n[3].getOffsetZ());

        Cell corner0 = c2.opaque && c0.opaque ? c0 : sample(world,
            lx + n[0].getOffsetX() + n[2].getOffsetX(), ly + n[0].getOffsetY() + n[2].getOffsetY(), lz + n[0].getOffsetZ() + n[2].getOffsetZ());
        Cell corner1 = c3.opaque && c0.opaque ? c0 : sample(world,
            lx + n[0].getOffsetX() + n[3].getOffsetX(), ly + n[0].getOffsetY() + n[3].getOffsetY(), lz + n[0].getOffsetZ() + n[3].getOffsetZ());
        Cell corner2 = c2.opaque && c1.opaque ? c1 : sample(world,
            lx + n[1].getOffsetX() + n[2].getOffsetX(), ly + n[1].getOffsetY() + n[2].getOffsetY(), lz + n[1].getOffsetZ() + n[2].getOffsetZ());
        Cell corner3 = c3.opaque && c1.opaque ? c1 : sample(world,
            lx + n[1].getOffsetX() + n[3].getOffsetX(), ly + n[1].getOffsetY() + n[3].getOffsetY(), lz + n[1].getOffsetZ() + n[3].getOffsetZ());

        Cell center = sample(world, lx, ly, lz);
        int centerLight;
        boolean centerEmissive;

        if (onBlockFace && center.fullOpaque)
        {
            Cell origin = sample(world, x, y, z);

            centerLight = origin.light;
            centerEmissive = origin.emissive;
        }
        else
        {
            centerLight = center.light;
            centerEmissive = center.emissive;
        }

        float aoCenter = center.ao;
        float worldBrightness = world.getBrightness(face, shaded);
        FaceData data = new FaceData();

        data.ao[0] = ((c3.ao + c0.ao + corner1.ao + aoCenter) * 0.25F) * worldBrightness;
        data.ao[1] = ((c2.ao + c0.ao + corner0.ao + aoCenter) * 0.25F) * worldBrightness;
        data.ao[2] = ((c2.ao + c1.ao + corner2.ao + aoCenter) * 0.25F) * worldBrightness;
        data.ao[3] = ((c3.ao + c1.ao + corner3.ao + aoCenter) * 0.25F) * worldBrightness;

        data.light[0] = cornerBrightness(c3.light, c0.light, corner1.light, centerLight,
            c3.emissive, c0.emissive, corner1.emissive, centerEmissive);
        data.light[1] = cornerBrightness(c2.light, c0.light, corner0.light, centerLight,
            c2.emissive, c0.emissive, corner0.emissive, centerEmissive);
        data.light[2] = cornerBrightness(c2.light, c1.light, corner2.light, centerLight,
            c2.emissive, c1.emissive, corner2.emissive, centerEmissive);
        data.light[3] = cornerBrightness(c3.light, c1.light, corner3.light, centerLight,
            c3.emissive, c1.emissive, corner3.emissive, centerEmissive);

        return data;
    }

    private static Cell sample(BlockRenderView world, int x, int y, int z)
    {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = world.getBlockState(pos);
        int luminance = state.getLuminance();
        boolean fullOpaque = state.isOpaqueFullCube(world, pos);
        Cell cell = new Cell();

        cell.fullOpaque = fullOpaque;
        cell.opaque = state.shouldBlockVision(world, pos) && state.getOpacity(world, pos) != 0;
        cell.emissive = state.hasEmissiveLighting(world, pos);
        cell.ao = luminance == 0 ? state.getAmbientOcclusionLightLevel(world, pos) : 1F;

        if (fullOpaque && luminance == 0)
        {
            cell.light = 0;
        }
        else
        {
            int block = Math.max(world.getLightLevel(LightType.BLOCK, pos), luminance);
            int sky = world.getLightLevel(LightType.SKY, pos);

            cell.light = LightmapTextureManager.pack(block, sky);
        }

        return cell;
    }

    private static int cornerBrightness(int a, int b, int c, int d, boolean aem, boolean bem, boolean cem, boolean dem)
    {
        if (a == 0 || b == 0 || c == 0 || d == 0)
        {
            int min = minNonZero(minNonZero(a, b), minNonZero(c, d));

            a = Math.max(a, min);
            b = Math.max(b, min);
            c = Math.max(c, min);
            d = Math.max(d, min);
        }

        if (aem)
        {
            a = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        }

        if (bem)
        {
            b = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        }

        if (cem)
        {
            c = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        }

        if (dem)
        {
            d = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        }

        return ((a + b + c + d) >> 2) & 0xFF00FF;
    }

    private static int minNonZero(int a, int b)
    {
        if (a == 0)
        {
            return b;
        }

        if (b == 0)
        {
            return a;
        }

        return Math.min(a, b);
    }

    /** True when all four vertices lie on the block boundary plane facing that direction. */
    static boolean isOnBlockFace(float[] positions, Direction face)
    {
        float target = face.getDirection() == Direction.AxisDirection.POSITIVE ? 1F : 0F;

        for (int i = 0; i < 4; i++)
        {
            float coordinate = switch (face.getAxis())
            {
                case X -> positions[i * 3];
                case Y -> positions[i * 3 + 1];
                case Z -> positions[i * 3 + 2];
            };

            if (Math.abs(coordinate - target) > 1E-4F)
            {
                return false;
            }
        }

        return true;
    }

    /** Bilinear corner weights of a point on the light face (matches vanilla AoFace). */
    static void weights(Direction face, float x, float y, float z, float[] w)
    {
        float u;
        float v;

        switch (face)
        {
            case DOWN ->
            {
                u = clamp(x);
                v = clamp(z);
                w[0] = (1F - u) * v;
                w[1] = (1F - u) * (1F - v);
                w[2] = u * (1F - v);
                w[3] = u * v;
            }
            case UP ->
            {
                u = clamp(x);
                v = clamp(z);
                w[0] = u * v;
                w[1] = u * (1F - v);
                w[2] = (1F - u) * (1F - v);
                w[3] = (1F - u) * v;
            }
            case NORTH ->
            {
                u = clamp(y);
                v = clamp(x);
                w[0] = u * (1F - v);
                w[1] = u * v;
                w[2] = (1F - u) * v;
                w[3] = (1F - u) * (1F - v);
            }
            case SOUTH ->
            {
                u = clamp(y);
                v = clamp(x);
                w[0] = u * (1F - v);
                w[1] = (1F - u) * (1F - v);
                w[2] = (1F - u) * v;
                w[3] = u * v;
            }
            case WEST ->
            {
                u = clamp(y);
                v = clamp(z);
                w[0] = u * v;
                w[1] = u * (1F - v);
                w[2] = (1F - u) * (1F - v);
                w[3] = (1F - u) * v;
            }
            case EAST ->
            {
                u = clamp(y);
                v = clamp(z);
                w[0] = (1F - u) * v;
                w[1] = (1F - u) * (1F - v);
                w[2] = u * (1F - v);
                w[3] = u * v;
            }
            default ->
            {
                w[0] = 1F;
                w[1] = 0F;
                w[2] = 0F;
                w[3] = 0F;
            }
        }
    }

    private static float clamp(float value)
    {
        if (value < 0F)
        {
            return 0F;
        }

        if (value > 1F)
        {
            return 1F;
        }

        return value;
    }
}
