package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.blocks.TargetConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptTargetConditionBlock;
import mchorse.mappet.api.utils.TargetMode;

public class ScriptTargetConditionBlock<T extends TargetConditionBlock> extends ScriptConditionBlock<T> implements IScriptTargetConditionBlock
{
    public ScriptTargetConditionBlock(T block)
    {
        super(block);
    }

    @Override
    public String getId()
    {
        return this.conditionBlock.id;
    }

    @Override
    public void setId(String id)
    {
        this.conditionBlock.id = id == null ? "" : id;
    }

    @Override
    public String getTarget()
    {
        return this.conditionBlock.target.mode.name();
    }

    @Override
    public void setTarget(String target)
    {
        this.conditionBlock.target.mode = TargetMode.valueOf(target.toUpperCase());
    }

    @Override
    public String getSelector()
    {
        return this.conditionBlock.target.selector;
    }

    @Override
    public void setSelector(String selector)
    {
        this.conditionBlock.target.selector = selector == null ? "" : selector;
    }
}
