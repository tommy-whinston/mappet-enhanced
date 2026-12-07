package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.conditions.blocks.ConditionConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptConditionConditionBlock;

public class ScriptConditionConditionBlock extends ScriptConditionBlock<ConditionConditionBlock> implements IScriptConditionConditionBlock
{
    public ScriptConditionConditionBlock(ConditionConditionBlock block)
    {
        super(block);
    }

    @Override
    public Condition getCondition()
    {
        return this.conditionBlock.condition;
    }

    @Override
    public void setCondition(Condition condition)
    {
        this.conditionBlock.condition = condition == null ? new Condition(false) : condition;
    }
}
