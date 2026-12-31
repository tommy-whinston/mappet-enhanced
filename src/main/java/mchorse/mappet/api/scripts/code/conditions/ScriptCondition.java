package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.conditions.IScriptCondition;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;

import java.util.ArrayList;
import java.util.List;

public class ScriptCondition implements IScriptCondition
{
    private final Condition condition;

    public ScriptCondition()
    {
        this(new Condition(false));
    }

    public ScriptCondition(boolean defaultValue)
    {
        this(new Condition(defaultValue));
    }

    public ScriptCondition(Condition condition)
    {
        this.condition = condition == null ? new Condition(false) : condition;
    }

    @Override
    @Deprecated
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

    @Override
    public boolean getDefaultValue()
    {
        return this.condition.getDefaultValue();
    }

    @Override
    public void setDefaultValue(boolean value)
    {
        this.condition.setDefaultValue(value);
    }

    @Override
    public int size()
    {
        return this.condition.blocks.size();
    }

    @Override
    public void clear()
    {
        this.condition.blocks.clear();
    }

    @Override
    public IScriptCondition addAnd(IScriptConditionBlock block)
    {
        if (block != null)
        {
            block.setOr(false);
            this.condition.blocks.add(block.getConditionBlock());
        }

        return this;
    }

    @Override
    public IScriptCondition addOr(IScriptConditionBlock block)
    {
        if (block != null)
        {
            block.setOr(true);
            this.condition.blocks.add(block.getConditionBlock());
        }

        return this;
    }

    @Override
    public IScriptCondition copy()
    {
        return new ScriptCondition(this.condition.copy());
    }

    @Override
    public boolean test(IScriptEvent event)
    {
        return this.condition.execute(ScriptConditionContext.fromEvent(event));
    }

    @Override
    public boolean test()
    {
        return this.condition.execute(ScriptConditionContext.defaultContext());
    }

    @Override
    public INBTCompound toNBT()
    {
        return new ScriptNBTCompound(this.condition.serializeNBT());
    }

    @Override
    public void fromNBT(INBTCompound tag)
    {
        if (tag == null)
        {
            return;
        }

        this.condition.deserializeNBT(tag.getNbtCompound());
    }
}
