package mchorse.mappet.mixins;

import mchorse.mappet.client.scripts.ClientScriptManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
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

    @Inject(method = "setScreen(Lnet/minecraft/client/gui/screen/Screen;)V", at = @At("HEAD"))
    private void mappet$pushStatesOnPause(Screen screen, CallbackInfo ci)
    {
        if (screen instanceof GameMenuScreen)
        {
            ClientScriptManager.get().pushStates();
        }
    }

    @Inject(method = "stop()V", at = @At("HEAD"))
    private void mappet$pushStatesOnStop(CallbackInfo ci)
    {
        ClientScriptManager.get().pushStates();
    }

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void mappet$tickRenderState(CallbackInfo ci)
    {
        mchorse.mappet.client.scripts.ClientRenderState.tick();
    }
}
