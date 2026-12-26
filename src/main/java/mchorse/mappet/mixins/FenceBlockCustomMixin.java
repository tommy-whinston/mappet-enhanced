package mchorse.mappet.mixins;

import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.api.blocks.CustomContentHelper;
import net.minecraft.block.BlockState;
import net.minecraft.block.FenceBlock;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets vanilla fences connect to custom fences and custom fence gates. */
@Mixin(FenceBlock.class)
public abstract class FenceBlockCustomMixin
{
    @Inject(method = "canConnectToFence", at = @At("HEAD"), cancellable = true)
    private void mappet$connectCustomFence(BlockState state, CallbackInfoReturnable<Boolean> cir)
    {
        if (CustomContentHelper.isCustomForm(state, CustomBlockForm.FENCE))
        {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "canConnect", at = @At("RETURN"), cancellable = true)
    private void mappet$connectCustomGate(BlockState state, boolean neighborIsFullSquare, Direction direction,
        CallbackInfoReturnable<Boolean> cir)
    {
        if (cir.getReturnValueZ() || !CustomContentHelper.isCustomForm(state, CustomBlockForm.FENCE_GATE))
        {
            return;
        }

        if (state.contains(Properties.HORIZONTAL_FACING)
            && state.get(Properties.HORIZONTAL_FACING).getAxis() == direction.rotateYClockwise().getAxis())
        {
            cir.setReturnValue(true);
        }
    }
}
