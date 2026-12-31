package mchorse.mappet.api.scripts.code.client;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.scripts.user.client.IMinecraftCamera;
import mchorse.mappet.api.scripts.user.client.IMinecraftCameraShake;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.utils.InterpolationUtils;
import mchorse.mappet.utils.RunnableExecutionFork;
import mchorse.mclib.utils.Interpolation;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

public class MinecraftCamera implements IMinecraftCamera
{
    private final ServerPlayerEntity player;

    public MinecraftCamera(ServerPlayerEntity player)
    {
        this.player = player;
    }

    private NbtCompound state()
    {
        return ClientRenderStates.camera(this.player.getUuid());
    }

    private void send()
    {
        ClientRenderStates.send(this.player, "camera", this.state());
    }

    @Override
    public IMinecraftCameraShake getShake()
    {
        return new MinecraftCameraShake(this.player);
    }

    @Override
    public void setYaw(float yaw)
    {
        this.state().putFloat("yaw", yaw);
        this.send();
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
        this.send();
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
        this.send();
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
        this.send();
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
        this.send();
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

            CommonProxy.eventHandler.addExecutable(new RunnableExecutionFork(i, () -> {
                this.setPitch(nextPitch);
                this.setYaw(nextYaw);
                this.setRoll(nextRoll);
            }));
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
        this.send();
    }
}
