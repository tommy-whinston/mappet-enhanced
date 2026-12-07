package mchorse.mappet.mixins;

import mchorse.mappet.utils.ClientLanguage;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerPlayNetworkHandlerMixin
{
    @Inject(method = "onClientSettings", at = @At("TAIL"))
    private void mappet$storeLanguage(ClientSettingsC2SPacket packet, CallbackInfo ci)
    {
        ServerPlayNetworkHandler handler = (ServerPlayNetworkHandler) (Object) this;

        ClientLanguage.set(handler.player.getUuid(), packet.language());
    }
}
