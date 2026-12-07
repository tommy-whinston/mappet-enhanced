package mchorse.mappet.api.scripts.user.data;

/** Vector with an additional angle component. */
public class ScriptVectorAngle extends ScriptVector
{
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
