package mchorse.mappet.mixins;

import mchorse.mappet.api.blocks.CustomBlockForm;
import mchorse.mappet.api.blocks.CustomContentHelper;
import net.minecraft.block.BlockState;
import net.minecraft.block.PaneBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets vanilla panes connect to custom panes and custom walls. */
@Mixin(PaneBlock.class)
public abstract class PaneBlockCustomMixin
{
    @Inject(method = "connectsTo", at = @At("RETURN"), cancellable = true)
    private void mappet$connectCustom(BlockState state, boolean sideSolid, CallbackInfoReturnable<Boolean> cir)
    {
        if (!cir.getReturnValueZ()
            && (CustomContentHelper.isCustomForm(state, CustomBlockForm.PANE)
                || CustomContentHelper.isCustomForm(state, CustomBlockForm.WALL)))
        {
            cir.setReturnValue(true);
        }
    }
}
