package mchorse.mappet.client.renders.block;

import net.minecraft.util.math.BlockPos;

/**
 * Carries the landing block position from {@code Entity.spawnSprintingParticles}
 * into the block crumb particle constructor. Sprint particles are spawned from
 * the landing block state, but their offset position may lie in a neighboring
 * column, so the particle must resolve its tile through the landing position.
 */
public final class FacadeParticleContext
{
    private static final ThreadLocal<BlockPos> SPRINT_LANDING = new ThreadLocal<>();

    private FacadeParticleContext() {}

    public static void setSprintLanding(BlockPos pos)
    {
        SPRINT_LANDING.set(pos);
    }

    public static BlockPos getSprintLanding()
    {
        return SPRINT_LANDING.get();
    }

    public static void clearSprintLanding()
    {
        SPRINT_LANDING.remove();
    }
}
