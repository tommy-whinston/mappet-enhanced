package mchorse.mappet.mixins;

import mchorse.mappet.client.scripts.ClientTriggerManager;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketClick;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class ClientInteractionMixin
{
    @Shadow public HitResult crosshairTarget;

    @Inject(method = "doAttack", at = @At("HEAD"), cancellable = true)
    private void mappet$leftClick(CallbackInfoReturnable<Boolean> cir)
    {
        if (ClientTriggerManager.get().run("client_lmb", null))
        {
            cir.setReturnValue(false);
            cir.cancel();

            return;
        }

        if (this.crosshairTarget != null && this.crosshairTarget.getType() == HitResult.Type.MISS)
        {
            Dispatcher.sendToServer(new PacketClick(Hand.MAIN_HAND));
        }
    }

    @Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
    private void mappet$rightClick(CallbackInfo ci)
    {
        if (ClientTriggerManager.get().run("client_rmb", null))
        {
            ci.cancel();

            return;
        }

        if (this.crosshairTarget != null && this.crosshairTarget.getType() == HitResult.Type.MISS)
        {
            Dispatcher.sendToServer(new PacketClick(Hand.OFF_HAND));
        }
    }
}
