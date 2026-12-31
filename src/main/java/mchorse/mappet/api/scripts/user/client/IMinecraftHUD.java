package mchorse.mappet.api.scripts.user.client;

import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.data.ScriptVectorAngle;

/**
 * Controller for a vanilla Minecraft HUD element.
 *
 * <p>Allows scripts to offset, scale, rotate, hide or animate a HUD element by
 * its name (for example {@code "HOTBAR"}, {@code "CROSSHAIRS"}, {@code "HEALTH"}
 * or {@code "ALL"}). Server scripts get controls for a player using
 * {@code player.getMinecraftHUD("HOTBAR")} or
 * {@code c.getPlayer().getMinecraftHUD("HOTBAR")}, while client scripts use
 * {@code c.getClient().getMinecraftHUD("HOTBAR")}.</p>
 *
 * <!-- SERVER -->
 * <pre>{@code
 * function main(c)
 * {
 *     var hud = c.getPlayer().getMinecraftHUD("HOTBAR");
 *
 *     hud.setPosition(0, 20);
 *     hud.setScale(1.25, 1.25);
 *     hud.setRotate(5, 0, 0, 1);
 *     hud.moveTo("quad_out", 10, 20, 0);
 *     c.send("Hotbar offset: " + hud.getPosition().x + ", " + hud.getPosition().y);
 * }
 * }</pre>
 * <!-- /SERVER -->
 * <!-- CLIENT -->
 * <pre>{@code
 * function main(c)
 * {
 *     var hud = c.getClient().getMinecraftHUD("HOTBAR");
 *
 *     hud.setPosition(0, 20);
 *     hud.setScale(1.25, 1.25);
 *     hud.setRotate(5, 0, 0, 1);
 *     hud.moveTo("quad_out", 10, 20, 0);
 *     c.send("Hotbar offset: " + hud.getPosition().x + ", " + hud.getPosition().y);
 * }
 * }</pre>
 * <!-- /CLIENT -->
 */
public interface IMinecraftHUD
{
    /**
     * Set the HUD element's pixel offset from its default screen position.
     * Positive X moves it right and positive Y moves it down.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getPlayer().getMinecraftHUD("HOTBAR");
     *
     *     hud.setPosition(0, 20);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().getMinecraftHUD("HOTBAR");
     *
     *     hud.setPosition(0, 20);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param x horizontal offset in pixels
     * @param y vertical offset in pixels
     */
    void setPosition(double x, double y);

    /**
     * Set the HUD element's horizontal and vertical scale. A value of 1.0
     * keeps the original size.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getPlayer().getMinecraftHUD("CROSSHAIRS");
     *
     *     hud.setScale(1.5, 1.5);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().getMinecraftHUD("CROSSHAIRS");
     *
     *     hud.setScale(1.5, 1.5);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param x horizontal scale factor
     * @param y vertical scale factor
     */
    void setScale(double x, double y);

    /**
     * Set the HUD element's rotation to the given angle in degrees around the
     * axis vector {@code (x, y, z)}.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getPlayer().getMinecraftHUD("HOTBAR");
     *
     *     hud.setRotate(15, 0, 0, 1);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().getMinecraftHUD("HOTBAR");
     *
     *     hud.setRotate(15, 0, 0, 1);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param angle rotation angle in degrees
     * @param x X component of the rotation axis
     * @param y Y component of the rotation axis
     * @param z Z component of the rotation axis
     */
    void setRotate(double angle, double x, double y, double z);

    /**
     * Get the HUD element's current offset as a vector, where {@code x} is
     * horizontal offset, {@code y} is vertical offset and {@code z} is 0.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getPlayer().getMinecraftHUD("HOTBAR");
     *     var pos = hud.getPosition();
     *
     *     c.send("HUD offset: " + pos.x + ", " + pos.y);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().getMinecraftHUD("HOTBAR");
     *     var pos = hud.getPosition();
     *
     *     c.send("HUD offset: " + pos.x + ", " + pos.y);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return vector with horizontal and vertical offset
     */
    ScriptVector getPosition();

    /**
     * Get the HUD element's current scale as a vector, where {@code x} is
     * horizontal scale, {@code y} is vertical scale and {@code z} is 0.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getPlayer().getMinecraftHUD("CROSSHAIRS");
     *     var scale = hud.getScale();
     *
     *     c.send("HUD scale: " + scale.x + " x " + scale.y);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().getMinecraftHUD("CROSSHAIRS");
     *     var scale = hud.getScale();
     *
     *     c.send("HUD scale: " + scale.x + " x " + scale.y);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return vector with horizontal and vertical scale
     */
    ScriptVector getScale();

    /**
     * Get the HUD element's current rotation as a vector with an additional
     * {@code angle} field in degrees and the rotation axis in {@code x},
     * {@code y} and {@code z}.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getPlayer().getMinecraftHUD("HOTBAR");
     *     var rotate = hud.getRotate();
     *
     *     c.send("Angle: " + rotate.angle + ", axis: " + rotate.x + ", " + rotate.y + ", " + rotate.z);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().getMinecraftHUD("HOTBAR");
     *     var rotate = hud.getRotate();
     *
     *     c.send("Angle: " + rotate.angle + ", axis: " + rotate.x + ", " + rotate.y + ", " + rotate.z);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return rotation angle and axis
     */
    ScriptVectorAngle getRotate();

    /**
     * Check whether this HUD element is currently being rendered.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getPlayer().getMinecraftHUD("HOTBAR");
     *
     *     if (!hud.isRender())
     *     {
     *         hud.setRender(true);
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().getMinecraftHUD("HOTBAR");
     *
     *     if (!hud.isRender())
     *     {
     *         hud.setRender(true);
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return whether the HUD element is rendered
     */
    boolean isRender();

    /**
     * Enable or disable rendering of this HUD element. Disabled elements stay
     * disabled while their transform settings are kept.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getPlayer().getMinecraftHUD("HOTBAR");
     *
     *     hud.setRender(false);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().getMinecraftHUD("HOTBAR");
     *
     *     hud.setRender(false);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param render whether the HUD element should be rendered
     */
    void setRender(boolean render);

    /**
     * Set the HUD element's rotation using pitch, yaw and yawHead angles in
     * degrees, converting them into an axis-angle rotation.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getPlayer().getMinecraftHUD("HOTBAR");
     *
     *     hud.setRotations(15, 90, 90);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().getMinecraftHUD("HOTBAR");
     *
     *     hud.setRotations(15, 90, 90);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param pitch pitch angle in degrees
     * @param yaw yaw angle in degrees
     * @param yawHead yaw head angle in degrees, used as the rotation angle
     */
    void setRotations(float pitch, float yaw, float yawHead);

    /**
     * Get the HUD element's rotation converted back to pitch, yaw and yawHead
     * angles in degrees, stored in the returned vector's {@code x},
     * {@code y} and {@code z} fields.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getPlayer().getMinecraftHUD("HOTBAR");
     *     var rotations = hud.getRotations();
     *
     *     c.send("Pitch: " + rotations.x + ", yaw: " + rotations.y + ", yaw head: " + rotations.z);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().getMinecraftHUD("HOTBAR");
     *     var rotations = hud.getRotations();
     *
     *     c.send("Pitch: " + rotations.x + ", yaw: " + rotations.y + ", yaw head: " + rotations.z);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return vector with pitch, yaw and yawHead angles
     */
    ScriptVector getRotations();

    /**
     * Animate the HUD element's offset to the given position over the specified
     * duration using the given interpolation (for example {@code "linear"} or
     * {@code "quad_out"}). A duration of zero or less applies immediately.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getPlayer().getMinecraftHUD("HOTBAR");
     *
     *     hud.moveTo("quad_out", 20, 0, 20);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().getMinecraftHUD("HOTBAR");
     *
     *     hud.moveTo("quad_out", 20, 0, 20);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param interpolation interpolation name
     * @param durationTicks animation duration in ticks
     * @param x target horizontal offset in pixels
     * @param y target vertical offset in pixels
     */
    void moveTo(String interpolation, int durationTicks, double x, double y);

    /**
     * Animate the HUD element's rotation to the given angle and axis over the
     * specified duration using the given interpolation. A duration of zero or
     * less applies immediately.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getPlayer().getMinecraftHUD("HOTBAR");
     *
     *     hud.rotateTo("quad_out", 15, 10, 0, 0, 1);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().getMinecraftHUD("HOTBAR");
     *
     *     hud.rotateTo("quad_out", 15, 10, 0, 0, 1);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param interpolation interpolation name
     * @param durationTicks animation duration in ticks
     * @param angle target rotation angle in degrees
     * @param x X component of the rotation axis
     * @param y Y component of the rotation axis
     * @param z Z component of the rotation axis
     */
    void rotateTo(String interpolation, int durationTicks, double angle, double x, double y, double z);

    /**
     * Reset the HUD element to its default state: offset {@code (0, 0)},
     * scale {@code (1, 1)}, zero rotation and rendering enabled.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getPlayer().getMinecraftHUD("HOTBAR");
     *
     *     hud.reset();
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var hud = c.getClient().getMinecraftHUD("HOTBAR");
     *
     *     hud.reset();
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    void reset();
}
