package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.user.client.IMinecraftCamera;
import mchorse.mappet.api.scripts.user.client.IMinecraftCameraShake;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.utils.InterpolationUtils;
import mchorse.mclib.utils.Interpolation;
import net.minecraft.nbt.NbtCompound;

public class ClientCamera implements IMinecraftCamera
{
    private NbtCompound state()
    {
        return ClientRenderState.CAMERA;
    }

    @Override
    public IMinecraftCameraShake getShake()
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
    public void setRenderWithEntity(IScriptEntity entity)
    {
        this.state().putInt("renderWithEntity", entity == null ? -1 : entity.getMinecraftEntity().getId());
    }

    @Override
    public void setRenderWithEntity(mchorse.mappet.api.scripts.client.user.IScriptEntity entity)
    {
        this.state().putInt("renderWithEntity", entity == null ? -1 : entity.getMinecraftEntity().getId());
    }

    @Override
    public void rotateTo(String interpolation, int durationTicks, double pitch, double yaw, double roll)
    {
        Interpolation interp = InterpolationUtils.parse(interpolation);
        float startPitch = this.getPitch();
        float startYaw = this.getYaw();
        float startRoll = this.getRoll();

        if (durationTicks <= 0)
        {
            this.setPitch((float) pitch);
            this.setYaw((float) yaw);
            this.setRoll((float) roll);

            return;
        }

        for (int i = 0; i <= durationTicks; i++)
        {
            float progress = (float) i / (float) durationTicks;
            float nextPitch = (float) interp.interpolate(startPitch, pitch, progress);
            float nextYaw = (float) interp.interpolate(startYaw, yaw, progress);
            float nextRoll = (float) interp.interpolate(startRoll, roll, progress);

            ClientRenderState.schedule(i, () -> {
                this.setPitch(nextPitch);
                this.setYaw(nextYaw);
                this.setRoll(nextRoll);
            });
        }
    }

    @Override
    public void reset()
    {
        this.setPitch(0);
        this.setYaw(0);
        this.setRoll(0);
        this.setEnabled(false);
        this.state().putInt("renderWithEntity", -1);
    }
}
