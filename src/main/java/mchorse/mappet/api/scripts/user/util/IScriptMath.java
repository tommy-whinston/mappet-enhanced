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

    /** Clamps the value between the given minimum and maximum. */
    double clamp(double value, double min, double max);

    /** Linearly interpolates between a and b by factor t. */
    double lerp(double a, double b, double t);

    /** Maps a value from one input range into another output range. */
    double map(double value, double inMin, double inMax, double outMin, double outMax);

    /** Returns the mathematical modulo of a by b (result has the sign of b). */
    double mod(double a, double b);

    /** Rounds the value to the given number of decimal places. */
    double round(double value, int decimals);

    /** Returns a random integer in the range [min, max). */
    int randomInt(int min, int max);
}
