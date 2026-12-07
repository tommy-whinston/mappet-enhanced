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
        if (number <= 1)
        {
            return 1;
        }

        return number * this.factorial(number - 1);
    }

    @Override
    public double gcd(double a, double b)
    {
        if (b == 0)
        {
            return a;
        }

        return this.gcd(b, a % b);
    }

    @Override
    public double lcm(double a, double b)
    {
        return a * b / this.gcd(a, b);
    }
}
