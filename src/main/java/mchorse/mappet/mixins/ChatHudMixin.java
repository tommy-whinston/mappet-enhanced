package mchorse.mappet.mixins;

import mchorse.mappet.client.scripts.HudTransform;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatHud.class)
public abstract class ChatHudMixin
{
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void mappet$push(DrawContext context, int ticks, int mouseX, int mouseY, CallbackInfo ci)
    {
        if (HudTransform.anyHidden("CHAT"))
        {
            ci.cancel();
            return;
        }

        HudTransform.push(context, "CHAT");
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void mappet$pop(DrawContext context, int ticks, int mouseX, int mouseY, CallbackInfo ci)
    {
        HudTransform.pop(context);
    }
}
