package mchorse.mappet.api.scripts.code;

import mchorse.mappet.api.scripts.user.util.IScriptMath;

import java.util.concurrent.ThreadLocalRandom;

public class ScriptMath implements IScriptMath
{
    @Override
    public double toDegrees(double radians)
    {
        return Math.toDegrees(radians);
    }

    @Override
    public double toRadians(double degrees)
    {
        return Math.toRadians(degrees);
    }

    @Override
    public double sign(double number)
    {
        return Math.signum(number);
    }

    @Override
    public double factorial(double number)
    {
        if (Double.isNaN(number) || Double.isInfinite(number) || number < 0 || number != Math.rint(number))
        {
            return Double.NaN;
        }

        if (number > 170)
        {
            return Double.POSITIVE_INFINITY;
        }

        double result = 1;

        for (int i = 2; i <= (int) number; i++)
        {
            result *= i;
        }

        return result;
    }

    @Override
    public double gcd(double a, double b)
    {
        a = Math.abs(a);
        b = Math.abs(b);

        while (b != 0)
        {
            double remainder = a % b;

            a = b;
            b = remainder;
        }

        return a;
    }

    @Override
    public double lcm(double a, double b)
    {
        if (a == 0 || b == 0)
        {
            return 0;
        }

        return Math.abs(a * b) / this.gcd(a, b);
    }

    @Override
    public double clamp(double value, double min, double max)
    {
        if (min > max)
        {
            double swap = min;

            min = max;
            max = swap;
        }

        return Math.max(min, Math.min(max, value));
    }

    @Override
    public double lerp(double a, double b, double t)
    {
        return a + (b - a) * t;
    }

    @Override
    public double map(double value, double inMin, double inMax, double outMin, double outMax)
    {
        if (inMin == inMax)
        {
            return outMin;
        }

        return outMin + (value - inMin) * (outMax - outMin) / (inMax - inMin);
    }

    @Override
    public double mod(double a, double b)
    {
        if (b == 0)
        {
            return Double.NaN;
        }

        double result = a % b;

        if (result != 0 && Math.signum(result) != Math.signum(b))
        {
            result += b;
        }

        return result;
    }

    @Override
    public double round(double value, int decimals)
    {
        if (Double.isNaN(value) || Double.isInfinite(value))
        {
            return value;
        }

        double factor = Math.pow(10, decimals);

        return Math.round(value * factor) / factor;
    }

    @Override
    public int randomInt(int min, int max)
    {
        if (max <= min)
        {
            return min;
        }

        return ThreadLocalRandom.current().nextInt(min, max);
    }
}
