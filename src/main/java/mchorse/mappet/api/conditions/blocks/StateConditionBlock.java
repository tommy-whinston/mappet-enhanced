package mchorse.mappet.api.conditions.blocks;

import mchorse.mappet.api.states.States;
import mchorse.mappet.api.utils.DataContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class StateConditionBlock extends PropertyConditionBlock
{
    public StateConditionBlock()
    {}

    @Override
    public boolean evaluateBlock(DataContext context)
    {
        States states = this.target.getStates(context);

        if (states == null)
        {
            return false;
        }

        if (this.comparison.comparison.isString)
        {
            if (states.isString(this.id))
            {
                return this.compareString(states.getString(this.id));
            }

            return this.compareString(String.valueOf(states.getNumber(this.id)));
        }

        return this.compare(states.getNumber(this.id));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public String stringify()
    {
        return this.comparison.stringify(this.id);
    }
}