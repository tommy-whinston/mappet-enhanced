package mchorse.mappet.api.scripts.user.data;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Script vector (position) represents a position in the space
 *
 * <p>Create new vectors with {@code mappet.vector(x, y, z)} or receive them
 * from position, look and HUD methods. The class provides arithmetic helpers
 * that return new vectors as well as distance, rotation and interpolation
 * helpers.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var start = mappet.vector(10, 64, -5);
 *     var target = mappet.vector(13, 68, -1);
 *     var midpoint = start.interpolation(target, 0.5);
 *     var direction = target.subtract(start).normalize();
 *     var rotations = start.toRotations(target);
 *
 *     c.send("Distance: " + start.distanceTo(target));
 *     c.send("Midpoint: " + midpoint + ", direction: " + direction.toArrayString());
 *     c.send("Pitch: " + rotations.x + ", yaw: " + rotations.y);
 * }
 * }</pre>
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

    /**
     * Returns a string representation of this vector in the form
     * {@code ScriptVector(x, y, z)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = mappet.vector(10, 64, -5);
     *
     *     c.send(pos.toString());
     * }
     * }</pre>
     */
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
     * <pre>{@code
     * function main(c)
     * {
     *     var a = mappet.vector(0, 64, 0);
     *     var b = mappet.vector(3, 68, 0);
     *
     *     c.send("Distance: " + a.distanceTo(b));
     * }
     * }</pre>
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
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = mappet.vector(0, 0, 0);
     *
     *     pos.set(10, 64, -5);
     *     c.send("New position: " + pos.x + ", " + pos.y + ", " + pos.z);
     * }
     * }</pre>
     *
     * @param x new X coordinate
     * @param y new Y coordinate
     * @param z new Z coordinate
     * @return this vector after modification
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
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = mappet.vector(10.7, 64.2, -5.9);
     *     var floored = pos.floor();
     *
     *     c.send("Floored: " + floored.x + ", " + floored.y + ", " + floored.z);
     * }
     * }</pre>
     *
     * @return new vector with floored coordinates
     */
    public ScriptVector floor()
    {
        return new ScriptVector(Math.floor(this.x), Math.floor(this.y), Math.floor(this.z));
    }

    /**
     * Returns this vector converted to integer block coordinates (rounded down).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition().blockPos();
     *
     *     c.send("Block: " + pos.x + ", " + pos.y + ", " + pos.z);
     * }
     * }</pre>
     *
     * @return new vector with integer block coordinates
     */
    public ScriptVector blockPos()
    {
        return this.floor();
    }

    /**
     * Returns the squared distance between this vector and another vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var a = mappet.vector(0, 64, 0);
     *     var b = mappet.vector(3, 68, 0);
     *
     *     c.send("Squared distance: " + a.distanceSquaredTo(b));
     * }
     * }</pre>
     *
     * @param other vector to measure the distance to
     * @return squared distance between the two vectors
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
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var a = mappet.vector(0, 64, 0);
     *     var b = mappet.vector(3, 80, 4);
     *
     *     c.send("Horizontal distance: " + a.horizontalDistanceTo(b));
     * }
     * }</pre>
     *
     * @param other vector to measure the horizontal distance to
     * @return distance in the X/Z plane
     */
    public double horizontalDistanceTo(ScriptVector other)
    {
        double dx = this.x - other.x;
        double dz = this.z - other.z;

        return Math.sqrt(dx * dx + dz * dz);
    }

    /**
     * Returns a new vector with the coordinates of this vector plus the
     * coordinates of the given vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = mappet.vector(10, 64, -5);
     *     var offset = mappet.vector(0, 2, 0);
     *     var result = pos.add(offset);
     *
     *     c.send("Result: " + result.x + ", " + result.y + ", " + result.z);
     * }
     * }</pre>
     *
     * @param other vector to add
     * @return new sum vector
     */
    public ScriptVector add(ScriptVector other)
    {
        return new ScriptVector(this.x + other.x, this.y + other.y, this.z + other.z);
    }

    /**
     * Returns a new vector with the coordinates of this vector minus the
     * coordinates of the given vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var target = mappet.vector(10, 70, 5);
     *     var origin = mappet.vector(4, 64, 5);
     *     var delta = target.subtract(origin);
     *
     *     c.send("Delta: " + delta.x + ", " + delta.y + ", " + delta.z);
     * }
     * }</pre>
     *
     * @param other vector to subtract
     * @return new difference vector
     */
    public ScriptVector subtract(ScriptVector other)
    {
        return new ScriptVector(this.x - other.x, this.y - other.y, this.z - other.z);
    }

    /**
     * Returns a new vector with each coordinate of this vector multiplied by
     * the given scalar.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var look = c.getPlayer().getLook();
     *     var step = look.multiply(2.5);
     *
     *     c.send("Step: " + step.x + ", " + step.y + ", " + step.z);
     * }
     * }</pre>
     *
     * @param scalar scalar multiplier
     * @return new scaled vector
     */
    public ScriptVector multiply(double scalar)
    {
        return new ScriptVector(this.x * scalar, this.y * scalar, this.z * scalar);
    }

    /**
     * Returns the length (magnitude) of this vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var velocity = mappet.vector(3, 4, 0);
     *
     *     c.send("Length: " + velocity.length());
     * }
     * }</pre>
     *
     * @return vector length
     */
    public double length()
    {
        return Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
    }

    /**
     * Returns a new unit-length vector pointing in the same direction as this
     * vector, or a zero vector when this vector has zero length.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var direction = mappet.vector(3, 4, 0).normalize();
     *
     *     c.send("Unit vector: " + direction.x + ", " + direction.y + ", " + direction.z);
     * }
     * }</pre>
     *
     * @return new normalized vector
     */
    public ScriptVector normalize()
    {
        double length = this.length();

        if (length == 0)
        {
            return new ScriptVector(0, 0, 0);
        }

        return new ScriptVector(this.x / length, this.y / length, this.z / length);
    }

    /**
     * Computes the dot product with another vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var a = mappet.vector(1, 2, 3);
     *     var b = mappet.vector(4, -5, 6);
     *
     *     c.send("Dot product: " + a.dotProduct(b));
     * }
     * }</pre>
     *
     * @param other vector to compute the dot product with
     * @return dot product of the two vectors
     */
    public double dotProduct(ScriptVector other)
    {
        return this.x * other.x + this.y * other.y + this.z * other.z;
    }

    /**
     * Computes the cross product with another vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var forward = mappet.vector(1, 0, 0);
     *     var up = mappet.vector(0, 1, 0);
     *     var side = forward.crossProduct(up);
     *
     *     c.send("Cross product: " + side.x + ", " + side.y + ", " + side.z);
     * }
     * }</pre>
     *
     * @param other vector to compute the cross product with
     * @return new cross product vector
     */
    public ScriptVector crossProduct(ScriptVector other)
    {
        return new ScriptVector(
            this.y * other.z - this.z * other.y,
            this.z * other.x - this.x * other.z,
            this.x * other.y - this.y * other.x
        );
    }

    /**
     * Converts the direction from this vector to the target into pitch and yaw.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var from = mappet.vector(0, 64, 0);
     *     var to = mappet.vector(10, 70, 5);
     *     var rotations = from.toRotations(to);
     *
     *     c.send("Pitch: " + rotations.x + ", yaw: " + rotations.y);
     * }
     * }</pre>
     *
     * @param target target position
     * @return vector with pitch in {@code x}, yaw in {@code y} and 0 in {@code z}
     */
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

    /**
     * Returns the angle between this vector and another vector in degrees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var a = mappet.vector(1, 0, 0);
     *     var b = mappet.vector(0, 0, 1);
     *
     *     c.send("Angle: " + a.getAngle(b) + " degrees");
     * }
     * }</pre>
     *
     * @param other vector to measure the angle to
     * @return angle in degrees, or NaN when either vector has zero length
     */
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

    /**
     * Rotates this vector by pitch and yaw in degrees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var look = c.getPlayer().getLook();
     *     var turned = look.rotate(0, 90);
     *
     *     c.send("Turned look: " + turned.x + ", " + turned.y + ", " + turned.z);
     * }
     * }</pre>
     *
     * @param pitch rotation around the X axis in degrees
     * @param yaw rotation around the Y axis in degrees
     * @return new rotated vector
     */
    public ScriptVector rotate(double pitch, double yaw)
    {
        Vec3d rotated = new Vec3d(this.x, this.y, this.z)
            .rotateX((float) Math.toRadians(pitch))
            .rotateY((float) Math.toRadians(yaw));

        return new ScriptVector(rotated);
    }

    /**
     * Linearly interpolates between this vector and the target.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var start = mappet.vector(0, 64, 0);
     *     var end = mappet.vector(10, 70, 0);
     *     var midpoint = start.interpolation(end, 0.5);
     *
     *     c.send("Midpoint: " + midpoint.x + ", " + midpoint.y + ", " + midpoint.z);
     * }
     * }</pre>
     *
     * @param target target vector
     * @param coefficient interpolation factor, 0 is this vector and 1 is target
     * @return new interpolated vector
     */
    public ScriptVector interpolation(ScriptVector target, double coefficient)
    {
        return new ScriptVector(
            this.x + (target.x - this.x) * coefficient,
            this.y + (target.y - this.y) * coefficient,
            this.z + (target.z - this.z) * coefficient
        );
    }

    /**
     * Multiplies this vector by components of another vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var a = mappet.vector(2, 3, 4);
     *     var b = mappet.vector(5, 6, 7);
     *     var result = a.vectorMultiply(b);
     *
     *     c.send("Result: " + result.x + ", " + result.y + ", " + result.z);
     * }
     * }</pre>
     *
     * @param other vector whose coordinates are used as multipliers
     * @return new component-wise multiplied vector
     */
    public ScriptVector vectorMultiply(ScriptVector other)
    {
        return new ScriptVector(this.x * other.x, this.y * other.y, this.z * other.z);
    }

    /**
     * Divides this vector by components of another vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var a = mappet.vector(10, 20, 30);
     *     var b = mappet.vector(2, 4, 5);
     *     var result = a.divide(b);
     *
     *     c.send("Result: " + result.x + ", " + result.y + ", " + result.z);
     * }
     * }</pre>
     *
     * @param other vector whose coordinates are used as divisors
     * @return new component-wise divided vector
     */
    public ScriptVector divide(ScriptVector other)
    {
        return new ScriptVector(this.x / other.x, this.y / other.y, this.z / other.z);
    }

    /**
     * Creates a copy of this vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var original = mappet.vector(1, 2, 3);
     *     var copy = original.copy();
     *
     *     copy.set(4, 5, 6);
     *     c.send("Original: " + original + ", copy: " + copy);
     * }
     * }</pre>
     *
     * @return new vector with the same coordinates
     */
    public ScriptVector copy()
    {
        return new ScriptVector(this.x, this.y, this.z);
    }

    /**
     * Checks whether this vector equals another vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var a = mappet.vector(1, 2, 3);
     *     var b = mappet.vector(1, 2, 3);
     *
     *     c.send("Equal: " + a.equals(b));
     * }
     * }</pre>
     *
     * @param other vector to compare with
     * @return true when both vectors have exactly equal coordinates
     */
    public boolean equals(ScriptVector other)
    {
        return other != null && this.x == other.x && this.y == other.y && this.z == other.z;
    }

    /**
     * Checks whether the given object is a {@link ScriptVector} with exactly
     * the same coordinates as this vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var a = mappet.vector(1, 2, 3);
     *     var b = mappet.vector(1, 2, 3);
     *
     *     c.send("Equal: " + a.equals(b));
     * }
     * }</pre>
     *
     * @param object object to compare with
     * @return true when the object is a vector with the same coordinates
     */
    @Override
    public boolean equals(Object object)
    {
        return object instanceof ScriptVector other && this.equals(other);
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = mappet.vector(1, 2, 3);
     *
     *     c.send("Hash code: " + pos.hashCode());
     * }
     * }</pre>
     *
     * @return hash code of this vector
     */
    @Override
    public int hashCode()
    {
        int result = Double.hashCode(this.x);

        result = 31 * result + Double.hashCode(this.y);
        result = 31 * result + Double.hashCode(this.z);

        return result;
    }

    /**
     * Checks whether this vector equals the given coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = mappet.vector(1, 2, 3);
     *
     *     c.send("At 1, 2, 3: " + pos.equals(1, 2, 3));
     * }
     * }</pre>
     *
     * @param x X coordinate to compare with
     * @param y Y coordinate to compare with
     * @param z Z coordinate to compare with
     * @return true when all three coordinates are equal
     */
    public boolean equals(double x, double y, double z)
    {
        return this.x == x && this.y == y && this.z == z;
    }

    /**
     * Computes the distance to another vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var a = mappet.vector(0, 64, 0);
     *     var b = mappet.vector(0, 70, 0);
     *
     *     c.send("Distance: " + a.distance(b));
     * }
     * }</pre>
     *
     * @param other vector to measure the distance to
     * @return distance between the two vectors
     */
    public double distance(ScriptVector other)
    {
        return this.distanceTo(other);
    }

    /**
     * Computes the distance to the given coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *
     *     c.send("Distance to origin: " + pos.distance(0, 64, 0));
     * }
     * }</pre>
     *
     * @param x X coordinate of the other point
     * @param y Y coordinate of the other point
     * @param z Z coordinate of the other point
     * @return distance to the given point
     */
    public double distance(double x, double y, double z)
    {
        double dx = this.x - x;
        double dy = this.y - y;
        double dz = this.z - z;

        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /**
     * Creates a normalized vector from pitch and yaw in degrees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var look = mappet.vector(0, 0, 0).getVectorForRotation(-45, 90);
     *
     *     c.send("Look direction: " + look.x + ", " + look.y + ", " + look.z);
     * }
     * }</pre>
     *
     * @param pitch pitch angle in degrees
     * @param yaw yaw angle in degrees
     * @return new normalized direction vector
     */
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