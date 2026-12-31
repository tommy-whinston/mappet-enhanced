package mchorse.mappet.mixins;

import mchorse.mappet.client.scripts.ClientRenderState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin
{
    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Shadow
    protected abstract void setPos(double x, double y, double z);

    @Shadow
    public abstract Vec3d getPos();

    @Shadow
    public abstract float getYaw();

    @Shadow
    public abstract float getPitch();

    @Shadow
    public abstract org.joml.Quaternionf getRotation();

    @ModifyVariable(method = "update", at = @At("HEAD"), argsOnly = true)
    private Entity mappet$renderWithEntity(Entity entity)
    {
        int id = ClientRenderState.CAMERA.getInt("renderWithEntity");

        if (id >= 0)
        {
            MinecraftClient client = MinecraftClient.getInstance();
            Entity target = client.world == null ? null : client.world.getEntityById(id);

            if (target != null)
            {
                return target;
            }
        }

        return entity;
    }

    @Inject(method = "update", at = @At("TAIL"))
    private void mappet$applyCameraState(CallbackInfo ci)
    {
        MinecraftClient client = MinecraftClient.getInstance();
        float tickDelta = client == null ? 0f : client.getTickDelta();

        ClientRenderState.applyCameraAnimation(tickDelta);

        NbtCompound camera = ClientRenderState.CAMERA;
        boolean positionChanged = false;
        Vec3d current = this.getPos();
        double px = current.x;
        double py = current.y;
        double pz = current.z;

        if (camera.getBoolean("positionSet"))
        {
            px = camera.getDouble("posX");
            py = camera.getDouble("posY");
            pz = camera.getDouble("posZ");
            positionChanged = true;
        }
        else if (camera.getBoolean("offsetSet"))
        {
            px += camera.getDouble("offsetX");
            py += camera.getDouble("offsetY");
            pz += camera.getDouble("offsetZ");
            positionChanged = true;
        }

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
            boolean timed = shake.getBoolean("timed");
            double time;
            double amount;
            double positionalScale = 1.0;

            if (timed)
            {
                int elapsedTicks = shake.getInt("elapsed");
                double duration = Math.max(1, shake.getInt("duration"));
                double elapsed = elapsedTicks + tickDelta;
                double progress = Math.min(1.0, elapsed / duration);
                double decay = shake.getDouble("decay");
                double envelope = 1.0;

                if (decay > 0)
                {
                    double decayStart = 1.0 - decay;

                    if (progress > decayStart)
                    {
                        envelope = Math.max(0, (1.0 - progress) / decay);
                    }
                }

                double frequency = shake.getDouble("frequency");
                double seconds = elapsed / 20.0;

                time = seconds * frequency * Math.PI * 2.0;
                amount = shake.getDouble("amplitude") * envelope * Math.sin(time);
                positionalScale = envelope;
            }
            else
            {
                double minus = shake.getDouble("minus");
                double plus = shake.getDouble("plus");
                double speed = (Math.abs(minus) + Math.abs(plus)) / 2.0;

                if (speed == 0)
                {
                    speed = 0.1;
                }

                double seconds = (System.currentTimeMillis() % 1_000_000L) / 1000.0;
                double phase = seconds * speed;

                time = phase * Math.PI * 2.0;
                amount = Math.sin(phase) * (shake.getDouble("rotation") - shake.getDouble("angle"));
            }

            if (amount != 0)
            {
                float x = shake.getFloat("x");
                float y = shake.getFloat("y");
                float z = shake.getFloat("z");

                if (x == 0 && y == 0 && z == 0)
                {
                    x = 1;
                }

                this.getRotation().rotateAxis((float) Math.toRadians(amount), x, y, z);
            }

            double ox = shake.getDouble("offsetX");
            double oy = shake.getDouble("offsetY");
            double oz = shake.getDouble("offsetZ");

            if (ox != 0 || oy != 0 || oz != 0)
            {
                px += Math.sin(time) * ox * positionalScale;
                py += Math.cos(time * 1.3) * oy * positionalScale;
                pz += Math.sin(time * 0.7 + 0.5) * oz * positionalScale;
                positionChanged = true;
            }
        }

        if (positionChanged)
        {
            this.setPos(px, py, pz);
        }
    }
}
