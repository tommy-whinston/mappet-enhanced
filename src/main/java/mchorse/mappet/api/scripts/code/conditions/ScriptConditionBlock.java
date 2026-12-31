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

    @Override
    public boolean isNot()
    {
        return this.conditionBlock.not;
    }

    @Override
    public void setNot(boolean not)
    {
        this.conditionBlock.not = not;
    }

    @Override
    public boolean isOr()
    {
        return this.conditionBlock.or;
    }

    @Override
    public void setOr(boolean or)
    {
        this.conditionBlock.or = or;
    }
}
