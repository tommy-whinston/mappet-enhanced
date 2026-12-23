package mchorse.mappet.mixins;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.blocks.BlockCustom;
import net.minecraft.block.BlockState;
import net.minecraft.block.FireBlock;
import net.minecraft.state.property.Properties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies burn chance and configured fire spread speed to custom blocks. */
@Mixin(FireBlock.class)
public abstract class FireBlockCustomMixin
{
    @Inject(method = "getBurnChance(Lnet/minecraft/block/BlockState;)I", at = @At("HEAD"), cancellable = true)
    private void mappet$customBurnChance(BlockState state, CallbackInfoReturnable<Integer> cir)
    {
        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                boolean water = state.contains(Properties.WATERLOGGED) && state.get(Properties.WATERLOGGED);

                cir.setReturnValue(data.burnable && !water ? 5 : 0);
            }
        }
    }

    @Inject(method = "getSpreadChance(Lnet/minecraft/block/BlockState;)I", at = @At("HEAD"), cancellable = true)
    private void mappet$customSpreadChance(BlockState state, CallbackInfoReturnable<Integer> cir)
    {
        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                boolean water = state.contains(Properties.WATERLOGGED) && state.get(Properties.WATERLOGGED);

                cir.setReturnValue(data.burnable && !water
                    ? Math.max(0, Math.min(100, data.fireSpreadSpeed)) : 0);
            }
        }
    }
}
