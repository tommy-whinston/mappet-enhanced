package mchorse.mappet.mixins;

import mchorse.mappet.blocks.BlockCustom;
import net.minecraft.block.BlockState;
import net.minecraft.block.StairsBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets vanilla stairs recognise custom stairs for corner shapes. */
@Mixin(StairsBlock.class)
public abstract class StairsBlockMixin
{
    @Inject(method = "isStairs", at = @At("HEAD"), cancellable = true)
    private static void mappet$isStairs(BlockState state, CallbackInfoReturnable<Boolean> cir)
    {
        if (state != null && state.getBlock() instanceof BlockCustom custom && custom.isStairsDefinition())
        {
            cir.setReturnValue(true);
        }
    }
}
