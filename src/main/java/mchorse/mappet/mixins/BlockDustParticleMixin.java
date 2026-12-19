package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.BlockState;
import net.minecraft.client.particle.BlockDustParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla block crumb particles (walking, falling onto, digging and breaking)
 * resolve their sprite through {@code BakedModel#getParticleSprite()}, which
 * has no block position and therefore can't know which materials a facade
 * block shows. The result was the facade's own fallback texture, unrelated to
 * what the block actually displays.
 *
 * <p>This injection swaps the sprite for the one painted on the facade's top
 * face. When walking on a facade the vanilla constructor receives the position
 * of the air block above it ({@code Entity#getLandingPos()}), so the tile is
 * also looked up one block below as a fallback.</p>
 */
@Mixin(BlockDustParticle.class)
public abstract class BlockDustParticleMixin
{
    @Inject(
        method = "<init>(Lnet/minecraft/client/world/ClientWorld;DDDDDDLnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;)V",
        at = @At("TAIL")
    )
    private void mappet$facadeTopFaceParticles(ClientWorld world, double x, double y, double z,
        double velocityX, double velocityY, double velocityZ, BlockState state, BlockPos pos, CallbackInfo ci)
    {
        TileFacade tile;

        if (!(state.getBlock() instanceof mchorse.mappet.blocks.IFacadeBlock))
        {
            if (!state.isAir())
            {
                return;
            }

            /*
             * A particle above a top slab is created in the air block above
             * the slab, so the facade itself is one block down.
             */
            if (!(world.getBlockEntity(pos.down()) instanceof TileFacade below))
            {
                return;
            }

            tile = below;
        }
        else
        {
            tile = this.findFacade(world, pos, x, z);

            if (tile == null)
            {
                return;
            }
        }

        FacadeBakedModel.FacadeParticle particle = FacadeBakedModel.getFacadeParticle(tile, Direction.UP);

        if (particle == null)
        {
            return;
        }

        ((SpriteBillboardParticleAccessor) (Object) this).setSprite(particle.sprite());
        this.mappet$applyFacadeTint(particle.tint());
    }

    /** Matches vanilla block crumb brightness while applying the face's biome/block tint. */
    private void mappet$applyFacadeTint(int tint)
    {
        float shade = 0.6F;

        if (tint == -1)
        {
            ((Particle) (Object) this).setColor(shade, shade, shade);
            return;
        }

        float red = shade * ((tint >> 16) & 0xFF) / 255F;
        float green = shade * ((tint >> 8) & 0xFF) / 255F;
        float blue = shade * (tint & 0xFF) / 255F;

        ((Particle) (Object) this).setColor(red, green, blue);
    }

    /**
     * Sprinting particles at the edge of a block can be clamped to the
     * neighbour's coordinate (x == blockX + 1), so {@code pos.down()} may point
     * at the neighbouring block instead of the facade. Look around the landing
     * block and pick the nearest facade.
     */
    private TileFacade findFacade(ClientWorld world, BlockPos pos, double x, double z)
    {
        if (world.getBlockEntity(pos) instanceof TileFacade inside)
        {
            return inside;
        }

        BlockPos below = pos.down();
        TileFacade direct = world.getBlockEntity(below) instanceof TileFacade tile ? tile : null;

        /*
         * In the common case the particle is directly above the facade. Only
         * do the wider lookup when the clamped particle coordinate sits on a
         * block edge and may have floored into the neighbouring column.
         */
        double fx = x - Math.floor(x);
        double fz = z - Math.floor(z);
        boolean nearEdge = fx < 0.02D || fx > 0.98D || fz < 0.02D || fz > 0.98D;

        if (direct != null && !nearEdge)
        {
            return direct;
        }

        TileFacade best = null;
        double bestDistance = Double.MAX_VALUE;

        for (int dx = -1; dx <= 1; dx++)
        {
            for (int dz = -1; dz <= 1; dz++)
            {
                BlockPos candidate = below.add(dx, 0, dz);

                if (world.getBlockEntity(candidate) instanceof TileFacade candidateTile)
                {
                    double cx = candidate.getX() + 0.5D;
                    double cz = candidate.getZ() + 0.5D;
                    double distance = (cx - x) * (cx - x) + (cz - z) * (cz - z);

                    if (distance < bestDistance)
                    {
                        bestDistance = distance;
                        best = candidateTile;
                    }
                }
            }
        }

        return best != null ? best : direct;
    }
}
