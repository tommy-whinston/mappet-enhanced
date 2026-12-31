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

    /**
     * Client-script overload that accepts a client-side entity wrapper.
     */
    default void setRenderWithEntity(mchorse.mappet.api.scripts.client.user.IScriptEntity entity)
    {
        throw new UnsupportedOperationException("Client entities can only be used from client scripts");
    }

    void rotateTo(String interpolation, int durationTicks, double pitch, double yaw, double roll);

    void reset();
}
