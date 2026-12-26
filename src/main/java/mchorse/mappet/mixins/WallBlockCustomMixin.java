package mchorse.mappet.mixins;

import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.api.blocks.CustomContentHelper;
import net.minecraft.block.BlockState;
import net.minecraft.block.WallBlock;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets vanilla walls connect to custom walls/panes/gates and keep posts under custom walls. */
@Mixin(WallBlock.class)
public abstract class WallBlockCustomMixin
{
    @Inject(method = "shouldConnectTo", at = @At("RETURN"), cancellable = true)
    private void mappet$connectCustom(BlockState state, boolean sideSolid, Direction direction,
        CallbackInfoReturnable<Boolean> cir)
    {
        if (cir.getReturnValueZ())
        {
            return;
        }

        if (CustomContentHelper.isCustomForm(state, CustomBlockForm.WALL)
            || CustomContentHelper.isCustomForm(state, CustomBlockForm.PANE))
        {
            cir.setReturnValue(true);
            return;
        }

        if (CustomContentHelper.isCustomForm(state, CustomBlockForm.FENCE_GATE)
            && state.contains(Properties.HORIZONTAL_FACING)
            && state.get(Properties.HORIZONTAL_FACING).getAxis() == direction.rotateYClockwise().getAxis())
        {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "shouldHavePost", at = @At("HEAD"), cancellable = true)
    private void mappet$postBelowCustomWall(BlockState state, BlockState aboveState, VoxelShape aboveFace,
        CallbackInfoReturnable<Boolean> cir)
    {
        if (CustomContentHelper.isCustomForm(aboveState, CustomBlockForm.WALL)
            && aboveState.contains(Properties.UP) && aboveState.get(Properties.UP))
        {
            cir.setReturnValue(true);
        }
    }
}
