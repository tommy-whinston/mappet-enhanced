package mchorse.mappet.mixins;

import mchorse.mappet.blocks.IFacadeBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla caches face culling results per pair of block states. Facade face
 * opacity lives in the block entity, so editing a face texture does not change
 * the state and the cached answer could keep a hidden face visible or cull a
 * newly opaque one. Recompute the vanilla rule for any pair involving a facade
 * without writing to the cache; every other pair keeps using the cache.
 */
@Mixin(Block.class)
public abstract class FacadeSideCullingMixin
{
    @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true)
    private static void mappet$shouldDrawFacadeSide(BlockState state, BlockView world, BlockPos pos, Direction side,
        BlockPos otherPos, CallbackInfoReturnable<Boolean> cir)
    {
        BlockState neighbour = world.getBlockState(otherPos);

        if (!(state.getBlock() instanceof IFacadeBlock) && !(neighbour.getBlock() instanceof IFacadeBlock))
        {
            return;
        }

        if (state.isSideInvisible(neighbour, side))
        {
            cir.setReturnValue(false);
            return;
        }

        if (!neighbour.isOpaque())
        {
            cir.setReturnValue(true);
            return;
        }

        VoxelShape own = state.getCullingFace(world, pos, side);

        if (own.isEmpty())
        {
            cir.setReturnValue(true);
            return;
        }

        VoxelShape other = neighbour.getCullingFace(world, otherPos, side.getOpposite());

        cir.setReturnValue(VoxelShapes.matchesAnywhere(own, other, BooleanBiFunction.ONLY_FIRST));
    }
}
