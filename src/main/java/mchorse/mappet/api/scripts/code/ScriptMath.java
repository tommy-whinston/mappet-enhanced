package mchorse.mappet.api.scripts.code;

import mchorse.mappet.api.scripts.user.util.IScriptMath;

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
}
