package mchorse.mappet.api.expressions.functions;

import mchorse.mclib.math.IValue;
import mchorse.mclib.math.functions.NNFunction;

import java.util.Random;

/**
 * random(min, max[, seed]) - returns random number in [min, max) range.
 */
public class RandomFunction extends NNFunction
{
    public RandomFunction(IValue[] values, String name) throws Exception
    {
        super(values, name);
    }

    @Override
    public int getRequiredArguments()
    {
        return 2;
    }

    @Override
    public double doubleValue()
    {
        double min = this.getArg(0).doubleValue();
        double max = this.getArg(1).doubleValue();
        double rnd;

        if (this.args.length > 2)
        {
            rnd = new Random((long) this.getArg(2).doubleValue()).nextDouble();
        }
        else
        {
            rnd = Math.random();
        }

        return min + rnd * (max - min);
    }
}
