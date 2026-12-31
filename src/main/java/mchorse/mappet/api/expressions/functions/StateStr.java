package mchorse.mappet.api.expressions.functions;

import mchorse.mappet.api.states.States;
import mchorse.mclib.math.IValue;

import java.util.List;
import java.util.Map;

/**
 * state_str(id[, target]) - returns state value converted to string.
 */
public class StateStr extends StateBaseFunction
{
    public StateStr(IValue[] values, String name) throws Exception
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
            return "";
        }

        Object value = states.values.get(this.getId());

        if (value == null)
        {
            return "";
        }
        else if (value instanceof String)
        {
            return value;
        }
        else if (value instanceof Number)
        {
            return formatNumber(((Number) value).doubleValue());
        }
        else if (value instanceof Boolean)
        {
            return String.valueOf(value);
        }
        else if (value instanceof List || value instanceof Map)
        {
            return GSON.toJson(value);
        }

        return String.valueOf(value);
    }
}
