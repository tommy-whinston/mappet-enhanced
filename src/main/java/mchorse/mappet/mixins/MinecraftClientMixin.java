package mchorse.mappet.mixins;

import mchorse.mappet.client.scripts.ClientScriptManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Pushes the latest client states before the connection is closed, so a normal
 * "save and quit" doesn't lose changes that happened between periodic syncs.
 */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin
{
    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screen/Screen;)V", at = @At("HEAD"))
    private void mappet$pushStatesBeforeDisconnect(Screen screen, CallbackInfo ci)
    {
        ClientScriptManager.get().pushStates();
    }
}
