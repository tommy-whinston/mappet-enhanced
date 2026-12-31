package mchorse.mappet.api.scripts.user.client;

import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.data.ScriptVectorAngle;

/**
 * Script control over the first-person rendering of a hand and its held item.
 *
 * <p>Each controller edits either the main hand ({@code 0}) or the off hand
 * ({@code 1}) on the client. On the server side obtain it with
 * {@code c.getPlayer().getArmRender(hand)}, and on the client side with
 * {@code c.getClient().getArmRender(hand)}.</p>
 *
 * <p>Position, rotation and visibility of the selected arm can be changed
 * instantly or animated smoothly, and reset back to vanilla defaults.</p>
 *
 * <!-- SERVER -->
 * <pre>{@code
 * function main(c)
 * {
 *     var arm = c.getPlayer().getArmRender(0);
 *
 *     arm.setRotations(15, -30, 10);
 *     arm.setPosition(0.1, -0.05, 0.2);
 *     arm.setRender(true);
 *     arm.rotateTo("quad_out", 20, 35, 0, 1, 0);
 *
 *     c.send("Arm rendered: " + arm.isRender() + ", offset: " + arm.getPosition());
 * }
 * }</pre>
 * <!-- /SERVER -->
 * <!-- CLIENT -->
 * <pre>{@code
 * function main(c)
 * {
 *     var arm = c.getClient().getArmRender(0);
 *
 *     arm.setRotations(15, -30, 10);
 *     arm.setPosition(0.1, -0.05, 0.2);
 *     arm.setRender(true);
 *     arm.rotateTo("quad_out", 20, 35, 0, 1, 0);
 *
 *     c.send("Arm rendered: " + arm.isRender() + ", offset: " + arm.getPosition());
 * }
 * }</pre>
 * <!-- /CLIENT -->
 */
public interface IMinecraftArmRender
{
    /**
     * Set the arm's rotation using an axis-angle rotation: rotate by
     * {@code angle} degrees around the axis vector {@code (x, y, z)}.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getPlayer().getArmRender(0);
     *
     *     arm.setRotate(25, 0, 1, 0);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getClient().getArmRender(0);
     *
     *     arm.setRotate(25, 0, 1, 0);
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
     * Set the arm's rotation from entity-style pitch, yaw and head yaw angles
     * in degrees. These values are converted internally into an axis-angle
     * rotation where {@code yawHead} is used as the rotation angle.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getPlayer().getArmRender(0);
     *
     *     arm.setRotations(15, -30, 10);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getClient().getArmRender(0);
     *
     *     arm.setRotations(15, -30, 10);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param pitch pitch angle in degrees
     * @param yaw yaw angle in degrees
     * @param yawHead head yaw angle in degrees, used as roll angle
     */
    void setRotations(float pitch, float yaw, float yawHead);

    /**
     * Get the arm's rotation converted back to pitch, yaw and head yaw angles
     * in degrees.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getPlayer().getArmRender(0);
     *     var rot = arm.getRotations();
     *
     *     c.send("Pitch: " + rot.x + ", yaw: " + rot.y + ", head yaw: " + rot.z);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getClient().getArmRender(0);
     *     var rot = arm.getRotations();
     *
     *     c.send("Pitch: " + rot.x + ", yaw: " + rot.y + ", head yaw: " + rot.z);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return vector with pitch in {@code x}, yaw in {@code y} and head yaw in {@code z}
     */
    ScriptVector getRotations();

    /**
     * Get the current raw axis-angle rotation of the arm. The returned
     * {@link ScriptVectorAngle} contains the angle in degrees and the X, Y and
     * Z components of the rotation axis.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getPlayer().getArmRender(0);
     *     var rot = arm.getRotate();
     *
     *     c.send("Angle: " + rot.angle + ", axis: " + rot.x + ", " + rot.y + ", " + rot.z);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getClient().getArmRender(0);
     *     var rot = arm.getRotate();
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
     * Set the local offset of this arm in first-person rendering space. The
     * offset is applied before the hand and item are drawn, in render units
     * where roughly one unit equals one block.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getPlayer().getArmRender(0);
     *
     *     arm.setPosition(0.1, -0.05, 0.2);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getClient().getArmRender(0);
     *
     *     arm.setPosition(0.1, -0.05, 0.2);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param x X offset
     * @param y Y offset
     * @param z Z offset
     */
    void setPosition(double x, double y, double z);

    /**
     * Set the local offset of this arm using a script vector.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getPlayer().getArmRender(0);
     *
     *     arm.setPosition(mappet.vector(0.1, -0.05, 0.2));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getClient().getArmRender(0);
     *
     *     arm.setPosition(mappet.vector(0.1, -0.05, 0.2));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param pos vector containing the X, Y and Z offsets
     */
    void setPosition(ScriptVector pos);

    /**
     * Get the current local offset of this arm as a script vector.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getPlayer().getArmRender(0);
     *     var pos = arm.getPosition();
     *
     *     c.send("Arm offset: " + pos.x + ", " + pos.y + ", " + pos.z);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getClient().getArmRender(0);
     *     var pos = arm.getPosition();
     *
     *     c.send("Arm offset: " + pos.x + ", " + pos.y + ", " + pos.z);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return current offset as a vector
     */
    ScriptVector getPosition();

    /**
     * Return whether this arm is currently rendered. When this returns
     * {@code false}, the first-person hand and its held item are hidden.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getPlayer().getArmRender(0);
     *
     *     if (!arm.isRender())
     *     {
     *         c.send("Your main hand is hidden");
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getClient().getArmRender(0);
     *
     *     if (!arm.isRender())
     *     {
     *         c.send("Your main hand is hidden");
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return true if the arm is rendered
     */
    boolean isRender();

    /**
     * Set whether this arm is rendered. Passing {@code false} hides the
     * first-person hand and its held item; passing {@code true} shows them
     * again.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getPlayer().getArmRender(0);
     *
     *     arm.setRender(false);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getClient().getArmRender(0);
     *
     *     arm.setRender(false);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param render true to render the arm, false to hide it
     */
    void setRender(boolean render);

    /**
     * Smoothly animate the arm's local offset to {@code (x, y, z)} over the
     * given duration in ticks using the named easing interpolation, such as
     * {@code "linear"} or {@code "quad_out"}. A non-positive duration applies
     * the new position immediately.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getPlayer().getArmRender(0);
     *
     *     arm.moveTo("quad_out", 20, 0.25, 0.1, -0.1);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getClient().getArmRender(0);
     *
     *     arm.moveTo("quad_out", 20, 0.25, 0.1, -0.1);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param interpolation easing interpolation name, for example {@code "quad_out"}
     * @param durationTicks animation duration in ticks
     * @param x target X offset
     * @param y target Y offset
     * @param z target Z offset
     */
    void moveTo(String interpolation, int durationTicks, double x, double y, double z);

    /**
     * Smoothly animate the arm's axis-angle rotation to the given angle and
     * axis vector over the given duration in ticks using the named easing
     * interpolation. A non-positive duration applies the rotation immediately.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getPlayer().getArmRender(0);
     *
     *     arm.rotateTo("quad_out", 20, 35, 0, 1, 0);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getClient().getArmRender(0);
     *
     *     arm.rotateTo("quad_out", 20, 35, 0, 1, 0);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param interpolation easing interpolation name, for example {@code "quad_out"}
     * @param durationTicks animation duration in ticks
     * @param angle target rotation angle in degrees
     * @param x X component of the target rotation axis
     * @param y Y component of the target rotation axis
     * @param z Z component of the target rotation axis
     */
    void rotateTo(String interpolation, int durationTicks, double angle, double x, double y, double z);

    /**
     * Reset this arm's offset, rotation and visibility back to their defaults:
     * position {@code (0, 0, 0)}, zero rotation and rendering enabled.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getPlayer().getArmRender(0);
     *
     *     arm.reset();
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var arm = c.getClient().getArmRender(0);
     *
     *     arm.reset();
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    void reset();
}
