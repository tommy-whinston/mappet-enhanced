package mchorse.mappet.api.scripts.user.data;

/**
 * Vector with an additional angle component.
 *
 * <p>Used by camera shake, HUD and arm render APIs where a rotation angle is
 * combined with an XYZ vector. Such objects are returned, for example, by
 * {@code IMinecraftHUD.getRotate()}; the rotation angle is stored in the
 * public {@code angle} field and the axis in {@code x}, {@code y} and
 * {@code z}.</p>
 *
 * <!-- SERVER -->
 * <pre>{@code
 * function main(c)
 * {
 *     var hud = c.getPlayer().getMinecraftHUD("HOTBAR");
 *
 *     hud.setRotate(15, 0, 0, 1);
 *
 *     var rotate = hud.getRotate();
 *
 *     rotate.angle += 15;
 *     hud.setRotate(rotate.angle, rotate.x, rotate.y, rotate.z);
 *     c.send("Angle: " + rotate.angle + ", axis: " + rotate.x + ", " + rotate.y + ", " + rotate.z);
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
 *
 *     var rotate = hud.getRotate();
 *
 *     rotate.angle += 15;
 *     hud.setRotate(rotate.angle, rotate.x, rotate.y, rotate.z);
 *     c.send("Angle: " + rotate.angle + ", axis: " + rotate.x + ", " + rotate.y + ", " + rotate.z);
 * }
 * }</pre>
 * <!-- /CLIENT -->
 */
public class ScriptVectorAngle extends ScriptVector
{
    /** Rotation angle in degrees. */
    public double angle;

    public ScriptVectorAngle(double angle, double x, double y, double z)
    {
        super(x, y, z);

        this.angle = angle;
    }

    public ScriptVectorAngle(double angle, ScriptVector vector)
    {
        this(angle, vector.x, vector.y, vector.z);
    }
}
