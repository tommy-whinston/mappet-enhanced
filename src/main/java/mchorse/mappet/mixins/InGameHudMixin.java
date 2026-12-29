package mchorse.mappet.mixins;

import mchorse.mappet.client.scripts.ClientRenderState;
import mchorse.mappet.client.scripts.HudTransform;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.JumpingMount;
import net.minecraft.nbt.NbtCompound;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin
{
    private static void mappet$push(DrawContext context, String... names)
    {
        HudTransform.push(context, names);
    }

    private static void mappet$pop(DrawContext context)
    {
        HudTransform.pop(context);
    }

    private static boolean mappet$hidden(String... names)
    {
        return HudTransform.anyHidden(names);
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void mappet$pushAll(DrawContext context, float tickDelta, CallbackInfo ci)
    {
        if (mappet$hidden("ALL"))
        {
            ci.cancel();
            return;
        }

        mappet$push(context, "ALL");
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void mappet$popAll(DrawContext context, float tickDelta, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void mappet$pushCrosshair(DrawContext context, CallbackInfo ci)
    {
        if (mappet$hidden("CROSSHAIRS"))
        {
            ci.cancel();
            return;
        }

        mappet$push(context, "CROSSHAIRS");
    }

    @Inject(method = "renderCrosshair", at = @At("RETURN"))
    private void mappet$popCrosshair(DrawContext context, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderStatusBars", at = @At("HEAD"), cancellable = true)
    private void mappet$pushStatusBars(DrawContext context, CallbackInfo ci)
    {
        if (mappet$hidden("HEALTH", "ARMOR", "FOOD", "AIR"))
        {
            ci.cancel();
            return;
        }

        HudTransform.push(context, "HEALTH", "ARMOR", "FOOD", "AIR");
    }

    @Inject(method = "renderStatusBars", at = @At("RETURN"))
    private void mappet$popStatusBars(DrawContext context, CallbackInfo ci)
    {
        HudTransform.pop(context);
    }

    @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
    private void mappet$pushExperience(DrawContext context, int x, CallbackInfo ci)
    {
        if (mappet$hidden("EXPERIENCE"))
        {
            ci.cancel();
            return;
        }

        mappet$push(context, "EXPERIENCE");
    }

    @Inject(method = "renderExperienceBar", at = @At("RETURN"))
    private void mappet$popExperience(DrawContext context, int x, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void mappet$pushHotbar(float tickDelta, DrawContext context, CallbackInfo ci)
    {
        if (mappet$hidden("HOTBAR"))
        {
            ci.cancel();
            return;
        }

        mappet$push(context, "HOTBAR");
    }

    @Inject(method = "renderHotbar", at = @At("RETURN"))
    private void mappet$popHotbar(float tickDelta, DrawContext context, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderMountHealth", at = @At("HEAD"), cancellable = true)
    private void mappet$pushMountHealth(DrawContext context, CallbackInfo ci)
    {
        if (mappet$hidden("HEALTHMOUNT"))
        {
            ci.cancel();
            return;
        }

        mappet$push(context, "HEALTHMOUNT");
    }

    @Inject(method = "renderMountHealth", at = @At("RETURN"))
    private void mappet$popMountHealth(DrawContext context, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderMountJumpBar", at = @At("HEAD"), cancellable = true)
    private void mappet$pushJumpBar(JumpingMount mount, DrawContext context, int x, CallbackInfo ci)
    {
        if (mappet$hidden("JUMPBAR"))
        {
            ci.cancel();
            return;
        }

        mappet$push(context, "JUMPBAR");
    }

    @Inject(method = "renderMountJumpBar", at = @At("RETURN"))
    private void mappet$popJumpBar(JumpingMount mount, DrawContext context, int x, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    private void mappet$pushPotionIcons(DrawContext context, CallbackInfo ci)
    {
        if (mappet$hidden("POTION_ICONS"))
        {
            ci.cancel();
            return;
        }

        mappet$push(context, "POTION_ICONS");
    }

    @Inject(method = "renderStatusEffectOverlay", at = @At("RETURN"))
    private void mappet$popPotionIcons(DrawContext context, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true)
    private void mappet$pushVignette(DrawContext context, Entity entity, CallbackInfo ci)
    {
        if (mappet$hidden("VIGNETTE"))
        {
            ci.cancel();
            return;
        }

        mappet$push(context, "VIGNETTE");
    }

    @Inject(method = "renderVignetteOverlay", at = @At("RETURN"))
    private void mappet$popVignette(DrawContext context, Entity entity, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
    private void mappet$pushPortal(DrawContext context, float nauseaStrength, CallbackInfo ci)
    {
        if (mappet$hidden("PORTAL"))
        {
            ci.cancel();
            return;
        }

        mappet$push(context, "PORTAL");
    }

    @Inject(method = "renderPortalOverlay", at = @At("RETURN"))
    private void mappet$popPortal(DrawContext context, float nauseaStrength, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderHeldItemTooltip", at = @At("HEAD"), cancellable = true)
    private void mappet$pushText(DrawContext context, CallbackInfo ci)
    {
        if (mappet$hidden("TEXT"))
        {
            ci.cancel();
            return;
        }

        mappet$push(context, "TEXT");
    }

    @Inject(method = "renderHeldItemTooltip", at = @At("RETURN"))
    private void mappet$popText(DrawContext context, CallbackInfo ci)
    {
        mappet$pop(context);
    }
}
