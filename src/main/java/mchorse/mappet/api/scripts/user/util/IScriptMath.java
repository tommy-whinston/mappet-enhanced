package mchorse.mappet.api.scripts.user.util;

/**
 * Common math helpers exposed to scripts.
 */
public interface IScriptMath
{
    /** Converts radians to degrees. */
    double toDegrees(double radians);

    /** Converts degrees to radians. */
    double toRadians(double degrees);

    /** Returns the sign of the given number. */
    double sign(double number);

    /** Calculates the factorial of the given number. */
    double factorial(double number);

    /** Calculates the greatest common divisor of the given numbers. */
    double gcd(double a, double b);

    /** Calculates the least common multiple of the given numbers. */
    double lcm(double a, double b);
}
