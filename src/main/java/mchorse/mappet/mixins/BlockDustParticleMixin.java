package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.BlockState;
import net.minecraft.client.particle.BlockDustParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.texture.Sprite;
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
        if (!state.isOf(Mappet.facadeBlock))
        {
            return;
        }

        TileFacade tile = null;

        if (world.getBlockEntity(pos) instanceof TileFacade existing)
        {
            tile = existing;
        }
        else if (world.getBlockEntity(pos.down()) instanceof TileFacade below)
        {
            /* Walking case: pos points at the air block right above the facade. */
            tile = below;
        }

        if (tile == null)
        {
            return;
        }

        Sprite sprite = FacadeBakedModel.getFacadeParticleSprite(tile, Direction.UP);

        if (sprite != null)
        {
            ((SpriteBillboardParticleAccessor) (Object) this).setSprite(sprite);
        }
    }
}
