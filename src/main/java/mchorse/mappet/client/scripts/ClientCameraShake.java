package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.user.client.IMinecraftCameraShake;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.data.ScriptVectorAngle;
import net.minecraft.nbt.NbtCompound;

public class ClientCameraShake implements IMinecraftCameraShake
{
    private NbtCompound state()
    {
        return ClientRenderState.SHAKE;
    }

    @Override
    public void setActive(boolean active)
    {
        this.state().putBoolean("active", active);
    }

    @Override
    public boolean isActive()
    {
        return this.state().getBoolean("active");
    }

    @Override
    public void setRotate(double angle, double x, double y, double z)
    {
        NbtCompound state = this.state();
        state.putDouble("angle", angle);
        state.putDouble("x", x);
        state.putDouble("y", y);
        state.putDouble("z", z);
    }

    @Override
    public ScriptVectorAngle getRotate()
    {
        NbtCompound state = this.state();

        return new ScriptVectorAngle(state.getDouble("angle"), state.getDouble("x"), state.getDouble("y"), state.getDouble("z"));
    }

    @Override
    public void setRotation(double rotation)
    {
        this.state().putDouble("rotation", rotation);
    }

    @Override
    public double getRotation()
    {
        return this.state().getDouble("rotation");
    }

    @Override
    public void setZoom(double zoom)
    {
        this.state().putDouble("zoom", zoom);
    }

    @Override
    public double getZoom()
    {
        return this.state().getDouble("zoom");
    }

    @Override
    public void setSpeed(double minus, double plus)
    {
        NbtCompound state = this.state();
        state.putDouble("minus", minus);
        state.putDouble("plus", plus);
    }

    @Override
    public void setSpeed(double speed)
    {
        this.setSpeed(speed, speed);
    }

    @Override
    public ScriptVector getSpeed()
    {
        NbtCompound state = this.state();

        return new ScriptVector(state.getDouble("minus"), state.getDouble("plus"), 0);
    }

    @Override
    public void reset()
    {
        this.setRotate(0, 0, 0, 0);
        this.setRotation(0);
        this.setZoom(0);
        this.setSpeed(0);
        this.setActive(false);
    }
}
