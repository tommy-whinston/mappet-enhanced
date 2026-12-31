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
    private void mappet$applyCameraFov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir)
    {
        double value = cir.getReturnValue();
        NbtCompound cameraState = ClientRenderState.CAMERA;
        String mode = cameraState.getString("fovMode");

        if ("absolute".equals(mode))
        {
            value = cameraState.getDouble("fov");
        }
        else if ("modifier".equals(mode))
        {
            value *= cameraState.getDouble("fovModifier");
        }

        NbtCompound shake = ClientRenderState.SHAKE;

        if (shake.getBoolean("active") && shake.getDouble("zoom") != 0)
        {
            double factor = Math.max(0.1, 1.0 - shake.getDouble("zoom") / 10.0);

            value *= factor;
        }

        cir.setReturnValue(value);
    }
}
