package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.conditions.blocks.ConditionConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptCondition;
import mchorse.mappet.api.scripts.user.conditions.IScriptConditionConditionBlock;

public class ScriptConditionConditionBlock extends ScriptConditionBlock<ConditionConditionBlock> implements IScriptConditionConditionBlock
{
    public ScriptConditionConditionBlock(ConditionConditionBlock block)
    {
        super(block);
    }

    @Override
    public IScriptCondition getScriptCondition()
    {
        return new ScriptCondition(this.conditionBlock.condition);
    }

    @Override
    public void setScriptCondition(IScriptCondition condition)
    {
        if (condition == null)
        {
            this.conditionBlock.condition = new Condition(false);
        }
        else if (condition instanceof ScriptCondition)
        {
            this.conditionBlock.condition = ((ScriptCondition) condition).getCondition();
        }
        else
        {
            this.conditionBlock.condition = condition.getCondition();
        }
    }

    @Override
    @Deprecated
    public Condition getCondition()
    {
        return this.conditionBlock.condition;
    }

    @Override
    @Deprecated
    public void setCondition(Condition condition)
    {
        this.conditionBlock.condition = condition == null ? new Condition(false) : condition;
    }
}
