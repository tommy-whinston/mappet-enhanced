package mchorse.mappet.mixins;

import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.toast.Toast;
import net.minecraft.client.toast.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The "chat messages can't be verified" toast for offline/unsigned servers is
 * noise for Mappet players and is not actionable. Hide only that system toast.
 */
@Mixin(ToastManager.class)
public abstract class ToastManagerMixin
{
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void mappet$hideUnsecureServerToast(Toast toast, CallbackInfo ci)
    {
        if (toast instanceof SystemToast system && system.getType() == SystemToast.Type.UNSECURE_SERVER_WARNING)
        {
            ci.cancel();
        }
    }
}
