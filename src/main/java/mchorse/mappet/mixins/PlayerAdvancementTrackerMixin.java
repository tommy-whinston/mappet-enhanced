package mchorse.mappet.mixins;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.PlayerAdvancementTracker;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerAdvancementTracker.class)
public abstract class PlayerAdvancementTrackerMixin
{
    @Shadow private ServerPlayerEntity owner;

    @Inject(method = "grantCriterion", at = @At("RETURN"))
    private void mappet$grantCriterion(Advancement advancement, String criterion, CallbackInfoReturnable<Boolean> cir)
    {
        if (!cir.getReturnValueZ() || this.owner == null || Mappet.settings == null || Mappet.settings.playerAdvancement.isEmpty())
        {
            return;
        }

        PlayerAdvancementTracker tracker = (PlayerAdvancementTracker) (Object) this;

        if (!tracker.getProgress(advancement).isDone())
        {
            return;
        }

        DataContext context = new DataContext(this.owner)
                .set("advancement", advancement.getId().toString());

        if (advancement.getDisplay() != null)
        {
            context.set("title", advancement.getDisplay().getTitle().getString());
        }

        Mappet.settings.playerAdvancement.trigger(context);
    }
}
