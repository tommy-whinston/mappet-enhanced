package mchorse.mappet.mixins;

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

    @Inject(method = "doAttack", at = @At("HEAD"))
    private void mappet$leftClickEmpty(CallbackInfoReturnable<Boolean> cir)
    {
        if (this.crosshairTarget != null && this.crosshairTarget.getType() == HitResult.Type.MISS)
        {
            Dispatcher.sendToServer(new PacketClick(Hand.MAIN_HAND));
        }
    }

    @Inject(method = "doItemUse", at = @At("HEAD"))
    private void mappet$rightClickEmpty(CallbackInfo ci)
    {
        if (this.crosshairTarget != null && this.crosshairTarget.getType() == HitResult.Type.MISS)
        {
            Dispatcher.sendToServer(new PacketClick(Hand.OFF_HAND));
        }
    }
}
