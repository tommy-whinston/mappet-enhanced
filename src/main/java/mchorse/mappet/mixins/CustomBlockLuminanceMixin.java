package mchorse.mappet.mixins;

import mchorse.mappet.api.blocks.CustomBlockData;
import mchorse.mappet.blocks.BlockCustom;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Reads custom block luminance and hardness from the config definition live. */
@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class CustomBlockLuminanceMixin
{
    @Inject(method = "getLuminance", at = @At("HEAD"), cancellable = true)
    private void mappet$customLuminance(CallbackInfoReturnable<Integer> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(Math.max(0, Math.min(15, data.luminance)));
            }
        }
    }

    @Inject(method = "getHardness", at = @At("HEAD"), cancellable = true)
    private void mappet$customHardness(BlockView world, BlockPos pos, CallbackInfoReturnable<Float> cir)
    {
        BlockState state = (BlockState) (Object) this;

        if (state.getBlock() instanceof BlockCustom custom)
        {
            CustomBlockData data = custom.getDefinition();

            if (data != null)
            {
                cir.setReturnValue(data.unbreakable ? -1F : (float) data.hardness);
            }
        }
    }
}
