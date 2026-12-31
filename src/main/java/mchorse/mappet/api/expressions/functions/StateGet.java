package mchorse.mappet.api.expressions.functions;

import mchorse.mappet.api.states.States;
import mchorse.mclib.math.IValue;

import java.util.List;
import java.util.Map;

/**
 * state_get(id, keyOrIndex[, target]) - returns element of array or object state.
 */
public class StateGet extends StateBaseFunction
{
    public StateGet(IValue[] values, String name) throws Exception
    {
        super(values, name);
    }

    @Override
    public int getRequiredArguments()
    {
        return 2;
    }

    @Override
    public Object getValue()
    {
        States states = this.getStates(2);

        if (states == null)
        {
            return null;
        }

        Object value = states.values.get(this.getId());
        IValue key = this.getArg(1);

        if (value instanceof List)
        {
            List<?> list = (List<?>) value;
            int index = -1;

            if (key.isNumber())
            {
                index = (int) key.doubleValue();
            }
            else
            {
                try
                {
                    index = Integer.parseInt(key.stringValue());
                }
                catch (NumberFormatException ignored)
                {}
            }

            return index >= 0 && index < list.size() ? list.get(index) : null;
        }
        else if (value instanceof Map)
        {
            Map<?, ?> map = (Map<?, ?>) value;
            String mapKey = key.isNumber() ? formatNumber(key.doubleValue()) : key.stringValue();

            return map.get(mapKey);
        }

        return null;
    }
}
