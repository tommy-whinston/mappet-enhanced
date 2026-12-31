package mchorse.mappet.api.scripts.user.data;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Script vector (position) represents a position in the space
 */
public class ScriptVector
{
    /**
     * X coordinate
     */
    public double x;

    /**
     * Y coordinate
     */
    public double y;

    /**
     * Z coordinate
     */
    public double z;

    public ScriptVector(double x, double y, double z)
    {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public ScriptVector(Vec3d vector)
    {
        this.x = vector.x;
        this.y = vector.y;
        this.z = vector.z;
    }

    public ScriptVector(BlockPos pos)
    {
        this.x = pos.getX();
        this.y = pos.getY();
        this.z = pos.getZ();
    }

    @Override
    public String toString()
    {
        return "ScriptVector(" + this.x + ", " + this.y + ", " + this.z + ")";
    }

    /**
     * Convert this vector to an array string
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *     var subjectPosition = subject.getPosition();
     *     c.send("The player is at " + subjectPosition.toArrayString() + "!");
     *     // The player is at [x, y, z]!
     * }
     * }</pre>
     */
    public String toArrayString()
    {
        return "[" + this.x + ", " + this.y + ", " + this.z + "]";
    }

    /**
     * Calculates the Euclidean distance between this vector and another vector.
     *
     * @param other vector to measure the distance to
     * @return distance between the two vectors
     */
    public double distanceTo(ScriptVector other)
    {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        double dz = this.z - other.z;

        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /**
     * Changes this vector's coordinates in place and returns this vector.
     */
    public ScriptVector set(double x, double y, double z)
    {
        this.x = x;
        this.y = y;
        this.z = z;

        return this;
    }

    /**
     * Returns a new vector with each coordinate rounded down to an integer
     * (using {@link Math#floor(double)}).
     */
    public ScriptVector floor()
    {
        return new ScriptVector(Math.floor(this.x), Math.floor(this.y), Math.floor(this.z));
    }

    /**
     * Returns this vector converted to integer block coordinates (rounded down).
     */
    public ScriptVector blockPos()
    {
        return this.floor();
    }

    /**
     * Returns the squared distance between this vector and another vector.
     */
    public double distanceSquaredTo(ScriptVector other)
    {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        double dz = this.z - other.z;

        return dx * dx + dy * dy + dz * dz;
    }

    /**
     * Returns the horizontal (X/Z) distance between this vector and another.
     */
    public double horizontalDistanceTo(ScriptVector other)
    {
        double dx = this.x - other.x;
        double dz = this.z - other.z;

        return Math.sqrt(dx * dx + dz * dz);
    }

    public ScriptVector add(ScriptVector other)
    {
        return new ScriptVector(this.x + other.x, this.y + other.y, this.z + other.z);
    }

    public ScriptVector subtract(ScriptVector other)
    {
        return new ScriptVector(this.x - other.x, this.y - other.y, this.z - other.z);
    }

    public ScriptVector multiply(double scalar)
    {
        return new ScriptVector(this.x * scalar, this.y * scalar, this.z * scalar);
    }

    public double length()
    {
        return Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
    }

    public ScriptVector normalize()
    {
        double length = this.length();

        if (length == 0)
        {
            return new ScriptVector(0, 0, 0);
        }

        return new ScriptVector(this.x / length, this.y / length, this.z / length);
    }

    /** Computes the dot product with another vector. */
    public double dotProduct(ScriptVector other)
    {
        return this.x * other.x + this.y * other.y + this.z * other.z;
    }

    /** Computes the cross product with another vector. */
    public ScriptVector crossProduct(ScriptVector other)
    {
        return new ScriptVector(
            this.y * other.z - this.z * other.y,
            this.z * other.x - this.x * other.z,
            this.x * other.y - this.y * other.x
        );
    }

    /** Converts the direction from this vector to the target into pitch and yaw. */
    public ScriptVector toRotations(ScriptVector target)
    {
        double dx = target.x - this.x;
        double dy = target.y - this.y;
        double dz = target.z - this.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double yaw = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
        double pitch = -Math.toDegrees(Math.atan2(dy, horizontal));

        return new ScriptVector(pitch, yaw, 0);
    }

    /** Returns the angle between this vector and another vector in degrees. */
    public double getAngle(ScriptVector other)
    {
        double length = this.length();
        double otherLength = other == null ? 0 : other.length();

        if (length == 0 || otherLength == 0)
        {
            return Double.NaN;
        }

        double dot = Math.max(-1, Math.min(1, this.dotProduct(other) / (length * otherLength)));

        return Math.toDegrees(Math.acos(dot));
    }

    /** Rotates this vector by pitch and yaw in degrees. */
    public ScriptVector rotate(double pitch, double yaw)
    {
        Vec3d rotated = new Vec3d(this.x, this.y, this.z)
            .rotateX((float) Math.toRadians(pitch))
            .rotateY((float) Math.toRadians(yaw));

        return new ScriptVector(rotated);
    }

    /** Linearly interpolates between this vector and the target. */
    public ScriptVector interpolation(ScriptVector target, double coefficient)
    {
        return new ScriptVector(
            this.x + (target.x - this.x) * coefficient,
            this.y + (target.y - this.y) * coefficient,
            this.z + (target.z - this.z) * coefficient
        );
    }

    /** Multiplies this vector by components of another vector. */
    public ScriptVector vectorMultiply(ScriptVector other)
    {
        return new ScriptVector(this.x * other.x, this.y * other.y, this.z * other.z);
    }

    /** Divides this vector by components of another vector. */
    public ScriptVector divide(ScriptVector other)
    {
        return new ScriptVector(this.x / other.x, this.y / other.y, this.z / other.z);
    }

    /** Creates a copy of this vector. */
    public ScriptVector copy()
    {
        return new ScriptVector(this.x, this.y, this.z);
    }

    /** Checks whether this vector equals another vector. */
    public boolean equals(ScriptVector other)
    {
        return other != null && this.x == other.x && this.y == other.y && this.z == other.z;
    }

    @Override
    public boolean equals(Object object)
    {
        return object instanceof ScriptVector other && this.equals(other);
    }

    @Override
    public int hashCode()
    {
        int result = Double.hashCode(this.x);

        result = 31 * result + Double.hashCode(this.y);
        result = 31 * result + Double.hashCode(this.z);

        return result;
    }

    /** Checks whether this vector equals the given coordinates. */
    public boolean equals(double x, double y, double z)
    {
        return this.x == x && this.y == y && this.z == z;
    }

    /** Computes the distance to another vector. */
    public double distance(ScriptVector other)
    {
        return this.distanceTo(other);
    }

    /** Computes the distance to the given coordinates. */
    public double distance(double x, double y, double z)
    {
        double dx = this.x - x;
        double dy = this.y - y;
        double dz = this.z - z;

        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Creates a normalized vector from pitch and yaw in degrees. */
    public ScriptVector getVectorForRotation(double pitch, double yaw)
    {
        return fromRotation(pitch, yaw);
    }

    /** Static helper to create a normalized direction vector from pitch and yaw in degrees. */
    public static ScriptVector fromRotation(double pitch, double yaw)
    {
        return new ScriptVector(Vec3d.fromPolar((float) pitch, (float) yaw));
    }
}