package mchorse.mappet.api.expressions.functions;

import mchorse.mappet.api.states.States;
import mchorse.mclib.math.IValue;

/**
 * state_num(id[, target]) - returns numeric state value, or 0 when state is not a number.
 */
public class StateNum extends StateBaseFunction
{
    public StateNum(IValue[] values, String name) throws Exception
    {
        super(values, name);
    }

    @Override
    public int getRequiredArguments()
    {
        return 1;
    }

    @Override
    public Object getValue()
    {
        States states = this.getStates(1);

        if (states == null)
        {
            return 0;
        }

        Object value = states.values.get(this.getId());

        if (value instanceof Number)
        {
            return ((Number) value).doubleValue();
        }

        return 0;
    }
}
