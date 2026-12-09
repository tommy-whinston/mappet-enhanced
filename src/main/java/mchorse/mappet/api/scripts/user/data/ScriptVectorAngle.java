package mchorse.mappet.api.scripts.user.data;

/**
 * Vector with an additional angle component.
 *
 * <p>Used by camera shake, HUD and arm render APIs where a rotation angle is
 * combined with an XYZ vector.</p>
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
