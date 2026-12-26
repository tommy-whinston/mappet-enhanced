package mchorse.mappet.mixins;

import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.api.blocks.CustomContentHelper;
import net.minecraft.block.BlockState;
import net.minecraft.block.FenceGateBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets vanilla fence gates detect custom walls for their in-wall state. */
@Mixin(FenceGateBlock.class)
public abstract class FenceGateBlockCustomMixin
{
    @Inject(method = "isWall", at = @At("HEAD"), cancellable = true)
    private void mappet$isCustomWall(BlockState state, CallbackInfoReturnable<Boolean> cir)
    {
        if (CustomContentHelper.isCustomForm(state, CustomBlockForm.WALL))
        {
            cir.setReturnValue(true);
        }
    }
}
