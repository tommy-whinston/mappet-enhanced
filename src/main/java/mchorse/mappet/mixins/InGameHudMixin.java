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
    private static void mappet$push(DrawContext context, String name)
    {
        NbtCompound hud = ClientRenderState.hud(name);
        MatrixStack matrices = context.getMatrices();

        matrices.push();

        if (!hud.getBoolean("render"))
        {
            matrices.scale(0, 0, 0);
            return;
        }

        double x = hud.getDouble("positionX");
        double y = hud.getDouble("positionY");
        float sx = (float) hud.getDouble("scaleX");
        float sy = (float) hud.getDouble("scaleY");
        double angle = hud.getDouble("angle");
        float rx = (float) hud.getDouble("rotateX");
        float ry = (float) hud.getDouble("rotateY");
        float rz = (float) hud.getDouble("rotateZ");

        matrices.translate(x, y, 0);
        matrices.scale(sx, sy, 1);

        if (angle != 0)
        {
            matrices.multiply(new Quaternionf().rotateAxis((float) Math.toRadians(angle), rx, ry, rz));
        }
    }

    private static void mappet$pop(DrawContext context)
    {
        context.getMatrices().pop();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void mappet$pushAll(DrawContext context, float tickDelta, CallbackInfo ci)
    {
        mappet$push(context, "ALL");
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void mappet$popAll(DrawContext context, float tickDelta, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"))
    private void mappet$pushCrosshair(DrawContext context, CallbackInfo ci)
    {
        mappet$push(context, "CROSSHAIRS");
    }

    @Inject(method = "renderCrosshair", at = @At("RETURN"))
    private void mappet$popCrosshair(DrawContext context, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderStatusBars", at = @At("HEAD"))
    private void mappet$pushStatusBars(DrawContext context, CallbackInfo ci)
    {
        HudTransform.push(context, "HEALTH", "ARMOR", "FOOD", "AIR");
    }

    @Inject(method = "renderStatusBars", at = @At("RETURN"))
    private void mappet$popStatusBars(DrawContext context, CallbackInfo ci)
    {
        HudTransform.pop(context);
    }

    @Inject(method = "renderExperienceBar", at = @At("HEAD"))
    private void mappet$pushExperience(DrawContext context, int x, CallbackInfo ci)
    {
        mappet$push(context, "EXPERIENCE");
    }

    @Inject(method = "renderExperienceBar", at = @At("RETURN"))
    private void mappet$popExperience(DrawContext context, int x, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderHotbar", at = @At("HEAD"))
    private void mappet$pushHotbar(float tickDelta, DrawContext context, CallbackInfo ci)
    {
        mappet$push(context, "HOTBAR");
    }

    @Inject(method = "renderHotbar", at = @At("RETURN"))
    private void mappet$popHotbar(float tickDelta, DrawContext context, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderMountHealth", at = @At("HEAD"))
    private void mappet$pushMountHealth(DrawContext context, CallbackInfo ci)
    {
        mappet$push(context, "HEALTHMOUNT");
    }

    @Inject(method = "renderMountHealth", at = @At("RETURN"))
    private void mappet$popMountHealth(DrawContext context, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderMountJumpBar", at = @At("HEAD"))
    private void mappet$pushJumpBar(JumpingMount mount, DrawContext context, int x, CallbackInfo ci)
    {
        mappet$push(context, "JUMPBAR");
    }

    @Inject(method = "renderMountJumpBar", at = @At("RETURN"))
    private void mappet$popJumpBar(JumpingMount mount, DrawContext context, int x, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"))
    private void mappet$pushPotionIcons(DrawContext context, CallbackInfo ci)
    {
        mappet$push(context, "POTION_ICONS");
    }

    @Inject(method = "renderStatusEffectOverlay", at = @At("RETURN"))
    private void mappet$popPotionIcons(DrawContext context, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderVignetteOverlay", at = @At("HEAD"))
    private void mappet$pushVignette(DrawContext context, Entity entity, CallbackInfo ci)
    {
        mappet$push(context, "VIGNETTE");
    }

    @Inject(method = "renderVignetteOverlay", at = @At("RETURN"))
    private void mappet$popVignette(DrawContext context, Entity entity, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderPortalOverlay", at = @At("HEAD"))
    private void mappet$pushPortal(DrawContext context, float nauseaStrength, CallbackInfo ci)
    {
        mappet$push(context, "PORTAL");
    }

    @Inject(method = "renderPortalOverlay", at = @At("RETURN"))
    private void mappet$popPortal(DrawContext context, float nauseaStrength, CallbackInfo ci)
    {
        mappet$pop(context);
    }

    @Inject(method = "renderHeldItemTooltip", at = @At("HEAD"))
    private void mappet$pushText(DrawContext context, CallbackInfo ci)
    {
        mappet$push(context, "TEXT");
    }

    @Inject(method = "renderHeldItemTooltip", at = @At("RETURN"))
    private void mappet$popText(DrawContext context, CallbackInfo ci)
    {
        mappet$pop(context);
    }
}
