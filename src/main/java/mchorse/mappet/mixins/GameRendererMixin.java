package mchorse.mappet.mixins;

import mchorse.mappet.client.scripts.ClientRenderState;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin
{
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void mappet$applyShakeZoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir)
    {
        NbtCompound shake = ClientRenderState.SHAKE;

        if (shake.getBoolean("active") && shake.getDouble("zoom") != 0)
        {
            double factor = Math.max(0.1, 1.0 - shake.getDouble("zoom") / 10.0);

            cir.setReturnValue(cir.getReturnValue() * factor);
        }
    }
}
