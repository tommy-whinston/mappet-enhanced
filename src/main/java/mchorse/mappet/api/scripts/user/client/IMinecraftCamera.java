package mchorse.mappet.api.scripts.user.client;

import mchorse.mappet.api.scripts.user.entities.IScriptEntity;

public interface IMinecraftCamera
{
    IMinecraftCameraShake getShake();

    void setYaw(float yaw);

    float getYaw();

    void setPitch(float pitch);

    float getPitch();

    void setRoll(float roll);

    float getRoll();

    void setEnabled(boolean enabled);

    boolean isEnabled();

    void setRenderWithEntity(IScriptEntity entity);

    void rotateTo(String interpolation, int durationTicks, double pitch, double yaw, double roll);

    void reset();
}
