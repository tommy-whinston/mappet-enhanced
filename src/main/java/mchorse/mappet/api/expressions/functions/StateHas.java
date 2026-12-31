package mchorse.mappet.api.expressions.functions;

import mchorse.mappet.api.states.States;
import mchorse.mclib.math.IValue;

/**
 * state_has(id[, target]) - returns 1 when state exists, 0 otherwise.
 */
public class StateHas extends StateBaseFunction
{
    public StateHas(IValue[] values, String name) throws Exception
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

        return states != null && states.values.containsKey(this.getId()) ? 1 : 0;
    }
}
