package mchorse.mappet.mixins;

import mchorse.mappet.client.scripts.ClientRenderState;
import net.minecraft.client.render.Camera;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin
{
    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Shadow
    public abstract float getYaw();

    @Shadow
    public abstract float getPitch();

    @Shadow
    public abstract org.joml.Quaternionf getRotation();

    @Inject(method = "update", at = @At("TAIL"))
    private void mappet$applyCameraState(CallbackInfo ci)
    {
        NbtCompound camera = ClientRenderState.CAMERA;

        if (camera.getBoolean("enabled"))
        {
            this.setRotation(camera.getFloat("yaw"), camera.getFloat("pitch"));

            float roll = camera.getFloat("roll");

            if (roll != 0)
            {
                this.getRotation().rotateZ((float) Math.toRadians(-roll));
            }
        }

        NbtCompound shake = ClientRenderState.SHAKE;

        if (shake.getBoolean("active"))
        {
            double speed = shake.getDouble("plus");
            double rotation = shake.getDouble("rotation");
            double angle = shake.getDouble("angle");
            double time = (System.currentTimeMillis() % 1_000_000L) / 1000.0;
            double amount = Math.sin(time * Math.max(speed, 0.1)) * (rotation - angle);

            if (amount != 0)
            {
                float x = shake.getFloat("x");
                float y = shake.getFloat("y");
                float z = shake.getFloat("z");

                this.getRotation().rotateAxis((float) Math.toRadians(amount), x, y, z);
            }
        }
    }
}
