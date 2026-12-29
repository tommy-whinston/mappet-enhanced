package mchorse.mappet.mixins;

import mchorse.mappet.client.scripts.HudTransform;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.SubtitlesHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SubtitlesHud.class)
public abstract class SubtitlesHudMixin
{
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void mappet$push(DrawContext context, CallbackInfo ci)
    {
        if (HudTransform.anyHidden("SUBTITLES"))
        {
            ci.cancel();
            return;
        }

        HudTransform.push(context, "SUBTITLES");
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void mappet$pop(DrawContext context, CallbackInfo ci)
    {
        HudTransform.pop(context);
    }
}
