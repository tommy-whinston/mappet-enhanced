package mchorse.mappet.api.scripts.user.util;

/**
 * Common math helpers exposed to scripts. Obtain it through
 * {@code mappet.getMath()}.
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var math = mappet.getMath();
 *     var value = math.clamp(math.round(3.14159, 2), 0, 10);
 *     var mapped = math.map(value, 0, 3.14, 0, 100);
 *
 *     c.send("Clamped: " + value + ", mapped: " + math.round(mapped, 1));
 *     c.send("GCD(48, 18): " + math.gcd(48, 18) + ", roll: " + math.randomInt(1, 7));
 * }
 * }</pre>
 */
public interface IScriptMath
{
    /**
     * Converts radians to degrees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var math = mappet.getMath();
     *
     *     c.send("Degrees: " + math.toDegrees(Math.PI));
     * }
     * }</pre>
     *
     * @param radians angle in radians
     * @return angle in degrees
     */
    double toDegrees(double radians);

    /**
     * Converts degrees to radians.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var math = mappet.getMath();
     *
     *     c.send("Radians: " + math.toRadians(180));
     * }
     * }</pre>
     *
     * @param degrees angle in degrees
     * @return angle in radians
     */
    double toRadians(double degrees);

    /**
     * Returns the sign of the given number.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var math = mappet.getMath();
     *
     *     c.send("Sign of -42: " + math.sign(-42));
     * }
     * }</pre>
     *
     * @param number number whose sign is calculated
     * @return {@code -1}, {@code 0} or {@code 1} depending on the sign
     */
    double sign(double number);

    /**
     * Calculates the factorial of the given number.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var math = mappet.getMath();
     *
     *     c.send("5! = " + math.factorial(5));
     * }
     * }</pre>
     *
     * @param number non-negative integer number
     * @return factorial of the number, {@code NaN} for invalid input or positive infinity on overflow
     */
    double factorial(double number);

    /**
     * Calculates the greatest common divisor of the given numbers.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var math = mappet.getMath();
     *
     *     c.send("GCD of 48 and 18: " + math.gcd(48, 18));
     * }
     * }</pre>
     *
     * @param a first number
     * @param b second number
     * @return greatest common divisor of the absolute values
     */
    double gcd(double a, double b);

    /**
     * Calculates the least common multiple of the given numbers.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var math = mappet.getMath();
     *
     *     c.send("LCM of 4 and 6: " + math.lcm(4, 6));
     * }
     * }</pre>
     *
     * @param a first number
     * @param b second number
     * @return least common multiple, or {@code 0} when either number is {@code 0}
     */
    double lcm(double a, double b);

    /**
     * Clamps the value between the given minimum and maximum.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var math = mappet.getMath();
     *
     *     c.send("Clamped: " + math.clamp(15, 0, 10));
     * }
     * }</pre>
     *
     * @param value value to clamp
     * @param min minimum bound
     * @param max maximum bound
     * @return clamped value
     */
    double clamp(double value, double min, double max);

    /**
     * Linearly interpolates between a and b by factor t.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var math = mappet.getMath();
     *
     *     c.send("Halfway: " + math.lerp(10, 20, 0.5));
     * }
     * }</pre>
     *
     * @param a start value
     * @param b end value
     * @param t interpolation factor, normally in the {@code 0..1} range
     * @return interpolated value
     */
    double lerp(double a, double b, double t);

    /**
     * Maps a value from one input range into another output range.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var math = mappet.getMath();
     *
     *     c.send("Mapped: " + math.map(5, 0, 10, 0, 100));
     * }
     * }</pre>
     *
     * @param value value to map
     * @param inMin input range minimum
     * @param inMax input range maximum
     * @param outMin output range minimum
     * @param outMax output range maximum
     * @return mapped value, or {@code outMin} when the input range is empty
     */
    double map(double value, double inMin, double inMax, double outMin, double outMax);

    /**
     * Returns the mathematical modulo of a by b (result has the sign of b).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var math = mappet.getMath();
     *
     *     c.send("Modulo: " + math.mod(-1, 5));
     * }
     * }</pre>
     *
     * @param a dividend
     * @param b divisor
     * @return mathematical modulo, or {@code NaN} when divisor is {@code 0}
     */
    double mod(double a, double b);

    /**
     * Rounds the value to the given number of decimal places.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var math = mappet.getMath();
     *
     *     c.send("Rounded: " + math.round(3.14159, 2));
     * }
     * }</pre>
     *
     * @param value value to round
     * @param decimals number of decimal places
     * @return rounded value
     */
    double round(double value, int decimals);

    /**
     * Returns a random integer in the range [min, max).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var math = mappet.getMath();
     *
     *     c.send("Rolled: " + math.randomInt(1, 7));
     * }
     * }</pre>
     *
     * @param min minimum value (inclusive)
     * @param max maximum value (exclusive)
     * @return random integer, or {@code min} when {@code max} is not greater than {@code min}
     */
    int randomInt(int min, int max);
}
