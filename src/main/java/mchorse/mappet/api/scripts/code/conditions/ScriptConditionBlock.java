package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;

public class ScriptConditionBlock<T extends AbstractConditionBlock> implements IScriptConditionBlock
{
    protected T conditionBlock;

    public ScriptConditionBlock(T conditionBlock)
    {
        this.conditionBlock = conditionBlock;
    }

    @Override
    public T getConditionBlock()
    {
        return this.conditionBlock;
    }
}
