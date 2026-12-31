package mchorse.mappet.api.scripts.user.client;

import mchorse.mappet.api.scripts.user.entities.IScriptEntity;

/**
 * Camera controller that allows scripts to override the vanilla game camera.
 *
 * <p>Server scripts obtain a controller for a specific player using
 * {@link mchorse.mappet.api.scripts.user.entities.IScriptPlayer#getCamera()} and
 * apply camera changes to that player's client. Client scripts obtain the local
 * camera through
 * {@link mchorse.mappet.api.scripts.client.user.IScriptClient#getCamera()},
 * which also exposes extended client-only camera controls.</p>
 *
 * <p>Enable the controller to apply custom rotation, target entity rendering
 * and camera shake, animate rotation changes with {@code rotateTo}, and call
 * {@code reset()} to restore the vanilla camera.</p>
 *
 * <!-- SERVER -->
 * <pre>{@code
 * function main(c)
 * {
 *     var camera = c.getPlayer().getCamera();
 *
 *     camera.setEnabled(true);
 *     camera.setYaw(90);
 *     camera.setPitch(15);
 *     camera.setRoll(0);
 *     camera.rotateTo("quad_out", 20, 10, 180, 0);
 *     camera.getShake().setActive(true);
 *     camera.getShake().setSpeed(0.5);
 *
 *     c.send("Camera enabled: " + camera.isEnabled() + ", yaw: " + camera.getYaw());
 * }
 * }</pre>
 * <!-- /SERVER -->
 * <!-- CLIENT -->
 * <pre>{@code
 * function main(c)
 * {
 *     var camera = c.getClient().getCamera();
 *
 *     camera.setEnabled(true);
 *     camera.setYaw(90);
 *     camera.setPitch(15);
 *     camera.setRoll(0);
 *     camera.rotateTo("quad_out", 20, 10, 180, 0);
 *     camera.getShake().setActive(true);
 *     camera.getShake().setSpeed(0.5);
 *
 *     c.send("Camera enabled: " + camera.isEnabled() + ", yaw: " + camera.getYaw());
 * }
 * }</pre>
 * <!-- /CLIENT -->
 */
public interface IMinecraftCamera
{
    /**
     * Get the camera shake controller associated with this camera. The returned
     * controller allows enabling and configuring procedural camera shake.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getPlayer().getCamera();
     *    var shake = camera.getShake();
     *
     *    shake.setActive(true);
     *    shake.setSpeed(0.5);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getClient().getCamera();
     *    var shake = camera.getShake();
     *
     *    shake.setActive(true);
     *    shake.setSpeed(0.5);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return camera shake controller
     */
    IMinecraftCameraShake getShake();

    /**
     * Set the camera yaw rotation. The new value is applied when the custom camera
     * override is enabled.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getPlayer().getCamera();
     *
     *    camera.setEnabled(true);
     *    camera.setYaw(90);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getClient().getCamera();
     *
     *    camera.setEnabled(true);
     *    camera.setYaw(90);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param yaw camera yaw in degrees
     */
    void setYaw(float yaw);

    /**
     * Get the current camera yaw rotation.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getPlayer().getCamera();
     *
     *    c.send("Camera yaw: " + camera.getYaw());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getClient().getCamera();
     *
     *    c.send("Camera yaw: " + camera.getYaw());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return camera yaw in degrees
     */
    float getYaw();

    /**
     * Set the camera pitch rotation. The new value is applied when the custom
     * camera override is enabled.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getPlayer().getCamera();
     *
     *    camera.setEnabled(true);
     *    camera.setPitch(15);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getClient().getCamera();
     *
     *    camera.setEnabled(true);
     *    camera.setPitch(15);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param pitch camera pitch in degrees
     */
    void setPitch(float pitch);

    /**
     * Get the current camera pitch rotation.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getPlayer().getCamera();
     *
     *    c.send("Camera pitch: " + camera.getPitch());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getClient().getCamera();
     *
     *    c.send("Camera pitch: " + camera.getPitch());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return camera pitch in degrees
     */
    float getPitch();

    /**
     * Set the camera roll rotation. The new value is applied when the custom camera
     * override is enabled.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getPlayer().getCamera();
     *
     *    camera.setEnabled(true);
     *    camera.setRoll(10);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getClient().getCamera();
     *
     *    camera.setEnabled(true);
     *    camera.setRoll(10);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param roll camera roll in degrees
     */
    void setRoll(float roll);

    /**
     * Get the current camera roll rotation.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getPlayer().getCamera();
     *
     *    c.send("Camera roll: " + camera.getRoll());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getClient().getCamera();
     *
     *    c.send("Camera roll: " + camera.getRoll());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return camera roll in degrees
     */
    float getRoll();

    /**
     * Enable or disable the custom camera override. While enabled, rotation and
     * other settings configured through this controller replace the vanilla camera.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getPlayer().getCamera();
     *
     *    camera.setEnabled(true);
     *    camera.setYaw(45);
     *    camera.setPitch(-10);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getClient().getCamera();
     *
     *    camera.setEnabled(true);
     *    camera.setYaw(45);
     *    camera.setPitch(-10);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param enabled true to enable the custom camera override, false to disable it
     */
    void setEnabled(boolean enabled);

    /**
     * Check whether the custom camera override is currently enabled.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getPlayer().getCamera();
     *
     *    c.send("Camera enabled: " + camera.isEnabled());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getClient().getCamera();
     *
     *    c.send("Camera enabled: " + camera.isEnabled());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return true if the custom camera override is enabled
     */
    boolean isEnabled();

    /**
     * Render the camera from the perspective of the given entity. Pass null to
     * detach the camera from any entity.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getPlayer().getCamera();
     *    var target = c.getServer().getPlayer("Notch");
     *
     *    if (target !== null)
     *    {
     *        camera.setEnabled(true);
     *        camera.setRenderWithEntity(target);
     *    }
     *
     *    // Pass null to stop rendering from an entity
     *    camera.setRenderWithEntity(null);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getClient().getCamera();
     *    var player = c.getPlayer();
     *
     *    if (player !== null)
     *    {
     *        camera.setEnabled(true);
     *        camera.setRenderWithEntity(player);
     *    }
     *
     *    // Pass null to stop rendering from an entity
     *    camera.setRenderWithEntity(null);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param entity entity to render the camera from, or null to detach
     */
    void setRenderWithEntity(IScriptEntity entity);

    /**
     * Client-script overload that accepts a client-side entity wrapper.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getPlayer().getCamera();
     *    var target = c.getServer().getPlayer("Notch");
     *
     *    if (target !== null)
     *    {
     *        camera.setEnabled(true);
     *        camera.setRenderWithEntity(target);
     *    }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getClient().getCamera();
     *    var pos = c.getPlayer().getPosition();
     *    var entities = c.getWorld().getEntitiesInRadius(pos.x, pos.y, pos.z, 10);
     *
     *    if (entities.size() > 0)
     *    {
     *        camera.setEnabled(true);
     *        camera.setRenderWithEntity(entities.get(0));
     *    }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param entity client-side entity to render the camera from, or null to detach
     */
    default void setRenderWithEntity(mchorse.mappet.api.scripts.client.user.IScriptEntity entity)
    {
        throw new UnsupportedOperationException("Client entities can only be used from client scripts");
    }

    /**
     * Smoothly rotate the camera to the given pitch, yaw and roll over the given
     * duration using the specified interpolation. Unknown interpolation names fall
     * back to linear interpolation, and non-positive durations apply the rotation
     * immediately.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getPlayer().getCamera();
     *
     *    camera.setEnabled(true);
     *    camera.rotateTo("quad_out", 20, 15, 180, 0);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getClient().getCamera();
     *
     *    camera.setEnabled(true);
     *    camera.rotateTo("quad_out", 20, 15, 180, 0);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param interpolation interpolation type name, for example {@code "quad_out"}
     * @param durationTicks duration of the rotation animation in ticks
     * @param pitch target camera pitch in degrees
     * @param yaw target camera yaw in degrees
     * @param roll target camera roll in degrees
     */
    void rotateTo(String interpolation, int durationTicks, double pitch, double yaw, double roll);

    /**
     * Reset the camera override to vanilla behavior: resets rotation to zero,
     * disables the custom camera and detaches it from any entity. On the client it
     * also stops active camera animations and clears position and FOV overrides.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getPlayer().getCamera();
     *
     *    camera.setEnabled(true);
     *    camera.setYaw(45);
     *
     *    // Restore vanilla camera
     *    camera.reset();
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var camera = c.getClient().getCamera();
     *
     *    camera.setEnabled(true);
     *    camera.setYaw(45);
     *
     *    // Restore vanilla camera
     *    camera.reset();
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    void reset();
}
