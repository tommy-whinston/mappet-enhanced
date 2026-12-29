package mchorse.mappet.mixins;

import mchorse.mappet.client.scripts.HudTransform;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin
{
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void mappet$push(DrawContext context, int scaledWindowWidth, Scoreboard scoreboard, ScoreboardObjective objective, CallbackInfo ci)
    {
        if (HudTransform.anyHidden("PLAYER_LIST"))
        {
            ci.cancel();
            return;
        }

        HudTransform.push(context, "PLAYER_LIST");
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void mappet$pop(DrawContext context, int scaledWindowWidth, Scoreboard scoreboard, ScoreboardObjective objective, CallbackInfo ci)
    {
        HudTransform.pop(context);
    }
}
