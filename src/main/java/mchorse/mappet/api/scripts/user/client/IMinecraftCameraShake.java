package mchorse.mappet.api.scripts.user.client;

import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.data.ScriptVectorAngle;

/**
 * Controller for procedural camera shake applied to the first-person camera.
 *
 * <p>On the server side obtain it from a player's camera using
 * {@code c.getPlayer().getCamera().getShake()}, and on the client side using
 * {@code c.getClient().getCamera().getShake()}. The controller configures the
 * rotation axis and amplitude, zoom, oscillation speed and active state of the
 * shake. The client-side {@link mchorse.mappet.api.scripts.client.user.IClientCameraShake}
 * extends this interface with one-shot timed shakes and positional offsets.</p>
 *
 * <!-- SERVER -->
 * <pre>{@code
 * function main(c)
 * {
 *     var shake = c.getPlayer().getCamera().getShake();
 *
 *     shake.setRotate(1.5, 0, 0, 1);
 *     shake.setRotation(4);
 *     shake.setSpeed(6);
 *     shake.setActive(true);
 * }
 * }</pre>
 * <!-- /SERVER -->
 * <!-- CLIENT -->
 * <pre>{@code
 * function main(c)
 * {
 *     var shake = c.getClient().getCamera().getShake();
 *
 *     shake.setRotate(1.5, 0, 0, 1);
 *     shake.setRotation(4);
 *     shake.setSpeed(6);
 *     shake.setActive(true);
 * }
 * }</pre>
 * <!-- /CLIENT -->
 */
public interface IMinecraftCameraShake
{
    /**
     * Enable or disable the procedural camera shake.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getPlayer().getCamera().getShake();
     *
     *     shake.setActive(true);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *
     *     shake.setActive(true);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param active true to enable the shake, false to disable it
     */
    void setActive(boolean active);

    /**
     * Check whether the procedural camera shake is currently active.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getPlayer().getCamera().getShake();
     *
     *     c.send("Shake active: " + shake.isActive());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *
     *     c.send("Shake active: " + shake.isActive());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return true if the shake is active
     */
    boolean isActive();

    /**
     * Sets the base rotation angle and the rotation axis used by the camera
     * shake. The axis is defined by the vector {@code (x, y, z)} and the shake
     * oscillates around the given angle in degrees.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getPlayer().getCamera().getShake();
     *
     *     shake.setRotate(1.5, 0, 0, 1);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *
     *     shake.setRotate(1.5, 0, 0, 1);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param angle base rotation angle in degrees
     * @param x X component of the rotation axis
     * @param y Y component of the rotation axis
     * @param z Z component of the rotation axis
     */
    void setRotate(double angle, double x, double y, double z);

    /**
     * Get the current shake rotation angle and axis as a script vector angle.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getPlayer().getCamera().getShake();
     *     var rot = shake.getRotate();
     *
     *     c.send("Angle: " + rot.angle + ", axis: " + rot.x + ", " + rot.y + ", " + rot.z);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *     var rot = shake.getRotate();
     *
     *     c.send("Angle: " + rot.angle + ", axis: " + rot.x + ", " + rot.y + ", " + rot.z);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return rotation angle and axis vector
     */
    ScriptVectorAngle getRotate();

    /**
     * Sets the shake rotation amplitude in degrees. This value is combined with
     * the base angle from {@link #setRotate(double, double, double, double)} to
     * determine how far the camera rotates during the shake.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getPlayer().getCamera().getShake();
     *
     *     shake.setRotation(4);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *
     *     shake.setRotation(4);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param rotation rotation amplitude in degrees
     */
    void setRotation(double rotation);

    /**
     * Get the current shake rotation amplitude in degrees.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getPlayer().getCamera().getShake();
     *
     *     c.send("Rotation amplitude: " + shake.getRotation());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *
     *     c.send("Rotation amplitude: " + shake.getRotation());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return rotation amplitude in degrees
     */
    double getRotation();

    /**
     * Sets the zoom amount applied while the shake is active. Positive values
     * narrow the field of view (zoom in), while negative values widen it.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getPlayer().getCamera().getShake();
     *
     *     shake.setZoom(1.5);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *
     *     shake.setZoom(1.5);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param zoom zoom amount used during the shake
     */
    void setZoom(double zoom);

    /**
     * Get the current shake zoom amount.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getPlayer().getCamera().getShake();
     *
     *     c.send("Zoom: " + shake.getZoom());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *
     *     c.send("Zoom: " + shake.getZoom());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return zoom amount used during the shake
     */
    double getZoom();

    /**
     * Sets separate minus and plus speeds for the shake oscillation. The
     * oscillation frequency is driven by the average of their absolute values.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getPlayer().getCamera().getShake();
     *
     *     shake.setSpeed(5, 7);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *
     *     shake.setSpeed(5, 7);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param minus speed for the negative swing
     * @param plus speed for the positive swing
     */
    void setSpeed(double minus, double plus);

    /**
     * Sets the shake oscillation speed, using the same value for both the
     * negative and positive swings.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getPlayer().getCamera().getShake();
     *
     *     shake.setSpeed(6);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *
     *     shake.setSpeed(6);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param speed shake oscillation speed
     */
    void setSpeed(double speed);

    /**
     * Get the current shake speeds as a vector, where {@code x} is the minus
     * speed, {@code y} is the plus speed and {@code z} is 0.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getPlayer().getCamera().getShake();
     *     var speed = shake.getSpeed();
     *
     *     c.send("Speed: " + speed.x + " / " + speed.y);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *     var speed = shake.getSpeed();
     *
     *     c.send("Speed: " + speed.x + " / " + speed.y);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return vector containing minus and plus speeds
     */
    ScriptVector getSpeed();

    /**
     * Reset the camera shake settings to their defaults: rotation, zoom and
     * speed are set to zero and the shake is deactivated.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getPlayer().getCamera().getShake();
     *
     *     shake.setActive(true);
     *     shake.reset();
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var shake = c.getClient().getCamera().getShake();
     *
     *     shake.setActive(true);
     *     shake.reset();
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    void reset();
}
