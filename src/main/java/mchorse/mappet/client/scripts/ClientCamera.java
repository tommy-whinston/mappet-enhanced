package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IClientCamera;
import mchorse.mappet.api.scripts.client.user.IClientCameraShake;
import mchorse.mappet.api.scripts.client.user.IScriptEntity;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.utils.InterpolationUtils;
import mchorse.mclib.utils.Interpolation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class ClientCamera implements IClientCamera
{
    private NbtCompound state()
    {
        return ClientRenderState.CAMERA;
    }

    @Override
    public IClientCameraShake getShake()
    {
        return new ClientCameraShake();
    }

    @Override
    public void setYaw(float yaw)
    {
        this.state().putFloat("yaw", yaw);
    }

    @Override
    public float getYaw()
    {
        return this.state().getFloat("yaw");
    }

    @Override
    public void setPitch(float pitch)
    {
        this.state().putFloat("pitch", pitch);
    }

    @Override
    public float getPitch()
    {
        return this.state().getFloat("pitch");
    }

    @Override
    public void setRoll(float roll)
    {
        this.state().putFloat("roll", roll);
    }

    @Override
    public float getRoll()
    {
        return this.state().getFloat("roll");
    }

    @Override
    public void setEnabled(boolean enabled)
    {
        this.state().putBoolean("enabled", enabled);
    }

    @Override
    public boolean isEnabled()
    {
        return this.state().getBoolean("enabled");
    }

    @Override
    public void setRenderWithEntity(mchorse.mappet.api.scripts.user.entities.IScriptEntity entity)
    {
        this.state().putInt("renderWithEntity", entity == null ? -1 : entity.getMinecraftEntity().getId());
    }

    @Override
    public void setRenderWithEntity(IScriptEntity entity)
    {
        this.state().putInt("renderWithEntity", entity == null ? -1 : entity.getMinecraftEntity().getId());
    }

    @Override
    public void setRenderWithEntity(IScriptEntity entity, double offsetX, double offsetY, double offsetZ)
    {
        this.setRenderWithEntity(entity);
        this.setOffset(offsetX, offsetY, offsetZ);
    }

    @Override
    public IScriptEntity getRenderWithEntity()
    {
        int id = this.state().getInt("renderWithEntity");

        if (id < 0)
        {
            return null;
        }

        MinecraftClient mc = MinecraftClient.getInstance();
        ClientWorld world = mc.world;

        if (world == null)
        {
            return null;
        }

        Entity entity = world.getEntityById(id);

        if (entity == null)
        {
            return null;
        }

        return entity instanceof ClientPlayerEntity player ? new ClientScriptPlayer(player) : new ClientScriptEntity(entity);
    }

    @Override
    public void clearRenderWithEntity()
    {
        this.state().putInt("renderWithEntity", -1);
    }

    @Override
    public void setFov(double fov)
    {
        NbtCompound state = this.state();

        state.putString("fovMode", "absolute");
        state.putDouble("fov", fov);
    }

    @Override
    public void setFovModifier(double multiplier)
    {
        NbtCompound state = this.state();

        state.putString("fovMode", "modifier");
        state.putDouble("fovModifier", multiplier);
    }

    @Override
    public void resetFov()
    {
        NbtCompound state = this.state();

        state.remove("fovMode");
        state.remove("fov");
        state.remove("fovModifier");
        state.putString("fovMode", "none");
        state.putDouble("fov", 70);
        state.putDouble("fovModifier", 1);
    }

    @Override
    public void setPosition(double x, double y, double z)
    {
        NbtCompound state = this.state();

        state.putBoolean("positionSet", true);
        state.putDouble("posX", x);
        state.putDouble("posY", y);
        state.putDouble("posZ", z);
    }

    @Override
    public void setPosition(ScriptVector pos)
    {
        if (pos != null)
        {
            this.setPosition(pos.x, pos.y, pos.z);
        }
    }

    @Override
    public void setOffset(double x, double y, double z)
    {
        NbtCompound state = this.state();

        state.putBoolean("offsetSet", true);
        state.putDouble("offsetX", x);
        state.putDouble("offsetY", y);
        state.putDouble("offsetZ", z);
    }

    @Override
    public ScriptVector getOffset()
    {
        NbtCompound state = this.state();

        return new ScriptVector(state.getDouble("offsetX"), state.getDouble("offsetY"), state.getDouble("offsetZ"));
    }

    @Override
    public void clearPosition()
    {
        NbtCompound state = this.state();

        state.putBoolean("positionSet", false);
        state.putBoolean("offsetSet", false);
        state.putDouble("posX", 0);
        state.putDouble("posY", 0);
        state.putDouble("posZ", 0);
        state.putDouble("offsetX", 0);
        state.putDouble("offsetY", 0);
        state.putDouble("offsetZ", 0);
    }

    @Override
    public void lookAt(double x, double y, double z)
    {
        double eyeX;
        double eyeY;
        double eyeZ;

        NbtCompound state = this.state();

        if (state.getBoolean("positionSet"))
        {
            eyeX = state.getDouble("posX");
            eyeY = state.getDouble("posY");
            eyeZ = state.getDouble("posZ");
        }
        else
        {
            Entity target = null;
            int id = state.getInt("renderWithEntity");

            if (id >= 0)
            {
                MinecraftClient mc = MinecraftClient.getInstance();

                if (mc.world != null)
                {
                    target = mc.world.getEntityById(id);
                }
            }

            if (target == null)
            {
                target = MinecraftClient.getInstance().player;
            }

            if (target == null)
            {
                return;
            }

            Vec3d eye = target.getEyePos();

            eyeX = eye.x;
            eyeY = eye.y;
            eyeZ = eye.z;

            if (state.getBoolean("offsetSet"))
            {
                eyeX += state.getDouble("offsetX");
                eyeY += state.getDouble("offsetY");
                eyeZ += state.getDouble("offsetZ");
            }
        }

        double dx = x - eyeX;
        double dy = y - eyeY;
        double dz = z - eyeZ;

        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float pitch = (float) Math.toDegrees(-Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));

        this.setYaw(yaw);
        this.setPitch(pitch);
        this.setEnabled(true);
    }

    @Override
    public void rotateTo(String interpolation, int durationTicks, double pitch, double yaw, double roll)
    {
        this.rotateTo(interpolation, durationTicks, pitch, yaw, roll, false);
    }

    @Override
    public void rotateTo(String interpolation, int durationTicks, double pitch, double yaw, double roll, boolean shortestPath)
    {
        float startPitch = this.getPitch();
        float startYaw = this.getYaw();
        float startRoll = this.getRoll();
        float targetYaw = (float) yaw;

        if (shortestPath)
        {
            targetYaw = startYaw + MathHelper.wrapDegrees(targetYaw - startYaw);
        }

        if (durationTicks <= 0)
        {
            ClientRenderState.stopCameraAnimation();
            this.setPitch((float) pitch);
            this.setYaw(targetYaw);
            this.setRoll((float) roll);

            return;
        }

        Interpolation interp = InterpolationUtils.parse(interpolation);

        ClientRenderState.startCameraAnimation(interp, durationTicks,
            startPitch, startYaw, startRoll,
            (float) pitch, targetYaw, (float) roll);
    }

    @Override
    public void stopAnimation()
    {
        ClientRenderState.stopCameraAnimation();
    }

    @Override
    public boolean isAnimating()
    {
        return ClientRenderState.isCameraAnimating();
    }

    @Override
    public void reset()
    {
        ClientRenderState.stopCameraAnimation();
        this.setPitch(0);
        this.setYaw(0);
        this.setRoll(0);
        this.setEnabled(false);
        this.clearRenderWithEntity();
        this.clearPosition();
        this.resetFov();
    }
}
