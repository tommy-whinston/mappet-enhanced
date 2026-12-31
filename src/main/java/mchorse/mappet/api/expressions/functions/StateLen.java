package mchorse.mappet.api.expressions.functions;

import mchorse.mappet.api.states.States;
import mchorse.mclib.math.IValue;

import java.util.List;
import java.util.Map;

/**
 * state_len(id[, target]) - returns length of string or size of array/object state.
 */
public class StateLen extends StateBaseFunction
{
    public StateLen(IValue[] values, String name) throws Exception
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

        if (value instanceof String)
        {
            return ((String) value).length();
        }
        else if (value instanceof List)
        {
            return ((List<?>) value).size();
        }
        else if (value instanceof Map)
        {
            return ((Map<?, ?>) value).size();
        }

        return 0;
    }
}
