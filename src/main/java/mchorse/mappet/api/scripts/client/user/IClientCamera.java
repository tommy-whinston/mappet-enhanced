package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.client.IMinecraftCamera;
import mchorse.mappet.api.scripts.user.data.ScriptVector;

/**
 * Extended client-only camera controls: FOV, world position, offsets,
 * entity binding and animated rotation.
 *
 * <p>Obtain it in client scripts with {@code c.getClient().getCamera()}. The
 * controller extends the regular camera API with client-side positioning,
 * entity binding and rotation animations.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var camera = c.getClient().getCamera();
 *
 *     camera.setEnabled(true);
 *     camera.setFovModifier(1.25);
 *     camera.setRenderWithEntity(c.getPlayer(), 0, 3, -6);
 *     camera.lookAt(0, 64, 0);
 *     camera.rotateTo("quad_out", 40, 10, 180, 0, true);
 *     camera.getShake().play(10, 1.2, 18.0);
 *
 *     if (camera.isAnimating())
 *     {
 *         c.send("Camera animation is running");
 *     }
 * }
 * }</pre>
 */
public interface IClientCamera extends IMinecraftCamera
{
    /**
     * Get the client-side camera shake controller associated with this camera.
     * Besides the base procedural shake settings, the returned controller can
     * play one-shot timed shakes through {@link IClientCameraShake#play(int, double, double)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *     var shake = camera.getShake();
     *
     *     shake.play(20, 2.5, 18.0);
     * }
     * }</pre>
     *
     * @return client-side camera shake controller
     */
    @Override
    IClientCameraShake getShake();

    /**
     * Sets absolute FOV in degrees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *
     *     camera.setEnabled(true);
     *     camera.setFov(90);
     * }
     * }</pre>
     *
     * @param fov field of view in degrees
     */
    void setFov(double fov);

    /**
     * Sets a multiplier applied to the vanilla FOV.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *
     *     camera.setEnabled(true);
     *     camera.setFovModifier(1.5);
     * }
     * }</pre>
     *
     * @param multiplier FOV multiplier applied on top of the vanilla value
     */
    void setFovModifier(double multiplier);

    /**
     * Restores vanilla FOV behaviour.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *
     *     camera.setFov(30);
     *     camera.resetFov();
     * }
     * }</pre>
     */
    void resetFov();

    /**
     * Sets an absolute world-space camera position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *
     *     camera.setEnabled(true);
     *     camera.setPosition(100, 70, -50);
     * }
     * }</pre>
     *
     * @param x world X coordinate
     * @param y world Y coordinate
     * @param z world Z coordinate
     */
    void setPosition(double x, double y, double z);

    /**
     * Sets an absolute world-space camera position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *     var pos = mappet.vector(100, 70, -50);
     *
     *     camera.setEnabled(true);
     *     camera.setPosition(pos);
     * }
     * }</pre>
     *
     * @param pos world-space camera position
     */
    void setPosition(ScriptVector pos);

    /**
     * Sets a camera position offset from the eyes of the bound entity/player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *
     *     camera.setOffset(0, 2, -4);
     * }
     * }</pre>
     *
     * @param x offset along the X axis in blocks
     * @param y offset along the Y axis in blocks
     * @param z offset along the Z axis in blocks
     */
    void setOffset(double x, double y, double z);

    /**
     * Get the current camera position offset relative to the eyes of the bound
     * entity or player, as a script vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var offset = c.getClient().getCamera().getOffset();
     *
     *     c.send("Offset: " + offset.x + ", " + offset.y + ", " + offset.z);
     * }
     * }</pre>
     *
     * @return camera offset vector in blocks
     */
    ScriptVector getOffset();

    /**
     * Restores vanilla camera position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *
     *     camera.setPosition(0, 80, 0);
     *     camera.clearPosition();
     * }
     * }</pre>
     */
    void clearPosition();

    /**
     * Points the camera at the given world coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *
     *     camera.setEnabled(true);
     *     camera.lookAt(0, 64, 0);
     * }
     * }</pre>
     *
     * @param x target world X coordinate
     * @param y target world Y coordinate
     * @param z target world Z coordinate
     */
    void lookAt(double x, double y, double z);

    /**
     * Render the camera from the perspective of the given client-side entity,
     * or pass {@code null} to detach the camera from any entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *
     *     camera.setEnabled(true);
     *     camera.setRenderWithEntity(c.getSubject());
     * }
     * }</pre>
     *
     * @param entity entity to render the camera from, or {@code null} to detach
     */
    void setRenderWithEntity(mchorse.mappet.api.scripts.client.user.IScriptEntity entity);

    /**
     * Render the camera from the perspective of the given client-side entity
     * with an additional position offset relative to the entity's eyes. Passing
     * {@code null} for the entity detaches the camera from any entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *
     *     camera.setEnabled(true);
     *     camera.setRenderWithEntity(c.getPlayer(), 0, 1.5, 0);
     *     camera.lookAt(0, 64, 0);
     * }
     * }</pre>
     *
     * @param entity entity to render the camera from, or {@code null} to detach
     * @param offsetX offset along the X axis in blocks
     * @param offsetY offset along the Y axis in blocks
     * @param offsetZ offset along the Z axis in blocks
     */
    void setRenderWithEntity(mchorse.mappet.api.scripts.client.user.IScriptEntity entity, double offsetX, double offsetY, double offsetZ);

    /**
     * Get the client-side entity the camera is currently rendered from, or
     * {@code null} when the camera is not bound to an entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *     var entity = camera.getRenderWithEntity();
     *
     *     if (entity !== null)
     *     {
     *         c.send("Camera follows " + entity.getName());
     *     }
     * }
     * }</pre>
     *
     * @return bound client entity, or {@code null}
     */
    mchorse.mappet.api.scripts.client.user.IScriptEntity getRenderWithEntity();

    /**
     * Detach the camera from the entity it is currently rendered from and
     * restore normal player-perspective rendering.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *
     *     camera.setRenderWithEntity(c.getSubject());
     *     camera.clearRenderWithEntity();
     * }
     * }</pre>
     */
    void clearRenderWithEntity();

    /**
     * Rotates the camera over the given duration using an interpolation name.
     * When {@code shortestPath} is enabled, yaw takes the shortest arc.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *
     *     camera.setEnabled(true);
     *     camera.rotateTo("quad_out", 30, 10, -90, 0, true);
     * }
     * }</pre>
     *
     * @param interpolation interpolation name, for example {@code "quad_out"}
     * @param durationTicks duration of the rotation animation in ticks
     * @param pitch target camera pitch in degrees
     * @param yaw target camera yaw in degrees
     * @param roll target camera roll in degrees
     * @param shortestPath whether yaw should take the shortest arc
     */
    void rotateTo(String interpolation, int durationTicks, double pitch, double yaw, double roll, boolean shortestPath);

    /**
     * Stops the active camera rotation animation.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *
     *     camera.rotateTo("quad_out", 40, 0, 180, 0, true);
     *     camera.stopAnimation();
     * }
     * }</pre>
     */
    void stopAnimation();

    /**
     * Check whether a camera rotation animation is currently playing. Rotations
     * applied immediately (with a non-positive duration) are not considered
     * animations.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var camera = c.getClient().getCamera();
     *
     *     if (camera.isAnimating())
     *     {
     *         c.send("Camera rotation in progress");
     *     }
     * }
     * }</pre>
     *
     * @return true while a camera rotation animation is active
     */
    boolean isAnimating();
}
