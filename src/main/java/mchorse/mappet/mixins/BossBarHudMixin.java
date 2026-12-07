package mchorse.mappet.mixins;

import mchorse.mappet.client.scripts.HudTransform;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossBarHud.class)
public abstract class BossBarHudMixin
{
    @Inject(method = "render", at = @At("HEAD"))
    private void mappet$push(DrawContext context, CallbackInfo ci)
    {
        HudTransform.push(context, "BOSSHEALTH", "BOSSINFO");
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void mappet$pop(DrawContext context, CallbackInfo ci)
    {
        HudTransform.pop(context);
    }
}
