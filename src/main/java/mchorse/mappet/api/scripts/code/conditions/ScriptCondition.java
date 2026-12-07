package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptCondition;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;

import java.util.ArrayList;
import java.util.List;

public class ScriptCondition implements IScriptCondition
{
    private final Condition condition;

    public ScriptCondition()
    {
        this(new Condition(false));
    }

    public ScriptCondition(Condition condition)
    {
        this.condition = condition == null ? new Condition(false) : condition;
    }

    @Override
    public Condition getCondition()
    {
        return this.condition;
    }

    @Override
    public List<IScriptConditionBlock> getBlocks()
    {
        List<IScriptConditionBlock> blocks = new ArrayList<IScriptConditionBlock>();

        for (AbstractConditionBlock block : this.condition.blocks)
        {
            blocks.add(ScriptConditionFactory.wrapConditionBlock(block));
        }

        return blocks;
    }

    @Override
    public void setBlocks(List<IScriptConditionBlock> blocks)
    {
        this.condition.blocks.clear();

        for (IScriptConditionBlock block : blocks)
        {
            this.condition.blocks.add(block.getConditionBlock());
        }
    }

    @Override
    public void remove(int index)
    {
        this.condition.blocks.remove(index);
    }

    @Override
    public void add(IScriptConditionBlock block)
    {
        this.condition.blocks.add(block.getConditionBlock());
    }

    @Override
    public IScriptConditionBlock get(int index)
    {
        return ScriptConditionFactory.wrapConditionBlock(this.condition.blocks.get(index));
    }

    @Override
    public void set(int index, IScriptConditionBlock block)
    {
        this.condition.blocks.set(index, block.getConditionBlock());
    }

    @Override
    public boolean isEmpty()
    {
        return this.condition.blocks.isEmpty();
    }
}
