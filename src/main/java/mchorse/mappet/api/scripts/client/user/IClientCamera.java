package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.client.IMinecraftCamera;
import mchorse.mappet.api.scripts.user.data.ScriptVector;

/**
 * Extended client-only camera controls: FOV, world position, offsets,
 * entity binding and animated rotation.
 */
public interface IClientCamera extends IMinecraftCamera
{
    @Override
    IClientCameraShake getShake();

    /** Sets absolute FOV in degrees. */
    void setFov(double fov);

    /** Sets a multiplier applied to the vanilla FOV. */
    void setFovModifier(double multiplier);

    /** Restores vanilla FOV behaviour. */
    void resetFov();

    /** Sets an absolute world-space camera position. */
    void setPosition(double x, double y, double z);

    /** Sets an absolute world-space camera position. */
    void setPosition(ScriptVector pos);

    /** Sets a camera position offset from the eyes of the bound entity/player. */
    void setOffset(double x, double y, double z);

    ScriptVector getOffset();

    /** Restores vanilla camera position. */
    void clearPosition();

    /** Points the camera at the given world coordinates. */
    void lookAt(double x, double y, double z);

    void setRenderWithEntity(mchorse.mappet.api.scripts.client.user.IScriptEntity entity);

    void setRenderWithEntity(mchorse.mappet.api.scripts.client.user.IScriptEntity entity, double offsetX, double offsetY, double offsetZ);

    mchorse.mappet.api.scripts.client.user.IScriptEntity getRenderWithEntity();

    void clearRenderWithEntity();

    /**
     * Rotates the camera over the given duration using an interpolation name.
     * When {@code shortestPath} is enabled, yaw takes the shortest arc.
     */
    void rotateTo(String interpolation, int durationTicks, double pitch, double yaw, double roll, boolean shortestPath);

    /** Stops the active camera rotation animation. */
    void stopAnimation();

    boolean isAnimating();
}
