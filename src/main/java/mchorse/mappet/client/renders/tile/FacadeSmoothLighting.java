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
 *
 * <p>All scratch storage lives in {@link Workspace}, so rendering a face does
 * not allocate anything.</p>
 */
final class FacadeSmoothLighting
{
    private static final Direction[][] NEIGHBORS = new Direction[6][];

    private static final int C0 = 0;
    private static final int C1 = 1;
    private static final int C2 = 2;
    private static final int C3 = 3;
    private static final int K0 = 4;
    private static final int K1 = 5;
    private static final int K2 = 6;
    private static final int K3 = 7;
    private static final int CENTER = 8;
    private static final int ORIGIN = 9;

    static
    {
        NEIGHBORS[Direction.DOWN.getId()] = new Direction[] { Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH };
        NEIGHBORS[Direction.UP.getId()] = new Direction[] { Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH };
        NEIGHBORS[Direction.NORTH.getId()] = new Direction[] { Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST };
        NEIGHBORS[Direction.SOUTH.getId()] = new Direction[] { Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP };
        NEIGHBORS[Direction.WEST.getId()] = new Direction[] { Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH };
        NEIGHBORS[Direction.EAST.getId()] = new Direction[] { Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH };
    }

    static final class Workspace
    {
        final BlockPos.Mutable pos = new BlockPos.Mutable();
        final float[] weights = new float[4];
        final float[] ao = new float[4];
        final int[] light = new int[4];
        private final int[] cellLight = new int[10];
        private final float[] cellAo = new float[10];
        private final boolean[] cellOpaque = new boolean[10];
        private final boolean[] cellFullOpaque = new boolean[10];
        private final boolean[] cellEmissive = new boolean[10];
    }

    private FacadeSmoothLighting()
    {}

    static void compute(Workspace ws, BlockRenderView world, BlockPos pos, Direction face, boolean onBlockFace, boolean shaded)
    {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        int lx = x + (onBlockFace ? face.getOffsetX() : 0);
        int ly = y + (onBlockFace ? face.getOffsetY() : 0);
        int lz = z + (onBlockFace ? face.getOffsetZ() : 0);
        Direction[] n = NEIGHBORS[face.getId()];
        int n0x = n[0].getOffsetX();
        int n0y = n[0].getOffsetY();
        int n0z = n[0].getOffsetZ();
        int n1x = n[1].getOffsetX();
        int n1y = n[1].getOffsetY();
        int n1z = n[1].getOffsetZ();
        int n2x = n[2].getOffsetX();
        int n2y = n[2].getOffsetY();
        int n2z = n[2].getOffsetZ();
        int n3x = n[3].getOffsetX();
        int n3y = n[3].getOffsetY();
        int n3z = n[3].getOffsetZ();

        sample(ws, world, lx + n0x, ly + n0y, lz + n0z, C0);
        sample(ws, world, lx + n1x, ly + n1y, lz + n1z, C1);
        sample(ws, world, lx + n2x, ly + n2y, lz + n2z, C2);
        sample(ws, world, lx + n3x, ly + n3y, lz + n3z, C3);

        if (ws.cellOpaque[C2] && ws.cellOpaque[C0])
        {
            copyCell(ws, C0, K0);
        }
        else
        {
            sample(ws, world, lx + n0x + n2x, ly + n0y + n2y, lz + n0z + n2z, K0);
        }

        if (ws.cellOpaque[C3] && ws.cellOpaque[C0])
        {
            copyCell(ws, C0, K1);
        }
        else
        {
            sample(ws, world, lx + n0x + n3x, ly + n0y + n3y, lz + n0z + n3z, K1);
        }

        if (ws.cellOpaque[C2] && ws.cellOpaque[C1])
        {
            copyCell(ws, C1, K2);
        }
        else
        {
            sample(ws, world, lx + n1x + n2x, ly + n1y + n2y, lz + n1z + n2z, K2);
        }

        if (ws.cellOpaque[C3] && ws.cellOpaque[C1])
        {
            copyCell(ws, C1, K3);
        }
        else
        {
            sample(ws, world, lx + n1x + n3x, ly + n1y + n3y, lz + n1z + n3z, K3);
        }

        sample(ws, world, lx, ly, lz, CENTER);

        int centerLight;
        boolean centerEmissive;

        if (onBlockFace && ws.cellFullOpaque[CENTER])
        {
            sample(ws, world, x, y, z, ORIGIN);
            centerLight = ws.cellLight[ORIGIN];
            centerEmissive = ws.cellEmissive[ORIGIN];
        }
        else
        {
            centerLight = ws.cellLight[CENTER];
            centerEmissive = ws.cellEmissive[CENTER];
        }

        float aoCenter = ws.cellAo[CENTER];
        float worldBrightness = world.getBrightness(face, shaded);

        ws.ao[0] = ((ws.cellAo[C3] + ws.cellAo[C0] + ws.cellAo[K1] + aoCenter) * 0.25F) * worldBrightness;
        ws.ao[1] = ((ws.cellAo[C2] + ws.cellAo[C0] + ws.cellAo[K0] + aoCenter) * 0.25F) * worldBrightness;
        ws.ao[2] = ((ws.cellAo[C2] + ws.cellAo[C1] + ws.cellAo[K2] + aoCenter) * 0.25F) * worldBrightness;
        ws.ao[3] = ((ws.cellAo[C3] + ws.cellAo[C1] + ws.cellAo[K3] + aoCenter) * 0.25F) * worldBrightness;

        ws.light[0] = cornerBrightness(ws.cellLight[C3], ws.cellLight[C0], ws.cellLight[K1], centerLight,
            ws.cellEmissive[C3], ws.cellEmissive[C0], ws.cellEmissive[K1], centerEmissive);
        ws.light[1] = cornerBrightness(ws.cellLight[C2], ws.cellLight[C0], ws.cellLight[K0], centerLight,
            ws.cellEmissive[C2], ws.cellEmissive[C0], ws.cellEmissive[K0], centerEmissive);
        ws.light[2] = cornerBrightness(ws.cellLight[C2], ws.cellLight[C1], ws.cellLight[K2], centerLight,
            ws.cellEmissive[C2], ws.cellEmissive[C1], ws.cellEmissive[K2], centerEmissive);
        ws.light[3] = cornerBrightness(ws.cellLight[C3], ws.cellLight[C1], ws.cellLight[K3], centerLight,
            ws.cellEmissive[C3], ws.cellEmissive[C1], ws.cellEmissive[K3], centerEmissive);
    }

    static float ao(Workspace ws, float[] weights)
    {
        return ws.ao[0] * weights[0] + ws.ao[1] * weights[1] + ws.ao[2] * weights[2] + ws.ao[3] * weights[3];
    }

    static int light(Workspace ws, float[] weights)
    {
        float block = 0F;
        float sky = 0F;

        for (int i = 0; i < 4; i++)
        {
            block += (ws.light[i] & 0xFFFF) * weights[i];
            sky += ((ws.light[i] >>> 16) & 0xFFFF) * weights[i];
        }

        return (((int) sky) & 0xFF) << 16 | (((int) block) & 0xFF);
    }

    private static void sample(Workspace ws, BlockRenderView world, int x, int y, int z, int slot)
    {
        ws.pos.set(x, y, z);

        BlockState state = world.getBlockState(ws.pos);

        if (state.isAir())
        {
            ws.cellFullOpaque[slot] = false;
            ws.cellOpaque[slot] = false;
            ws.cellEmissive[slot] = false;
            ws.cellAo[slot] = 1F;

            int block = world.getLightLevel(LightType.BLOCK, ws.pos);
            int sky = world.getLightLevel(LightType.SKY, ws.pos);

            ws.cellLight[slot] = LightmapTextureManager.pack(block, sky);

            return;
        }

        int luminance = state.getLuminance();
        boolean fullOpaque = state.isOpaqueFullCube(world, ws.pos);

        ws.cellFullOpaque[slot] = fullOpaque;
        ws.cellOpaque[slot] = state.shouldBlockVision(world, ws.pos) && state.getOpacity(world, ws.pos) != 0;
        ws.cellEmissive[slot] = state.hasEmissiveLighting(world, ws.pos);
        ws.cellAo[slot] = luminance == 0 ? state.getAmbientOcclusionLightLevel(world, ws.pos) : 1F;

        if (fullOpaque && luminance == 0)
        {
            ws.cellLight[slot] = 0;
        }
        else
        {
            int block = Math.max(world.getLightLevel(LightType.BLOCK, ws.pos), luminance);
            int sky = world.getLightLevel(LightType.SKY, ws.pos);

            ws.cellLight[slot] = LightmapTextureManager.pack(block, sky);
        }
    }

    private static void copyCell(Workspace ws, int from, int to)
    {
        ws.cellLight[to] = ws.cellLight[from];
        ws.cellAo[to] = ws.cellAo[from];
        ws.cellOpaque[to] = ws.cellOpaque[from];
        ws.cellFullOpaque[to] = ws.cellFullOpaque[from];
        ws.cellEmissive[to] = ws.cellEmissive[from];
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
