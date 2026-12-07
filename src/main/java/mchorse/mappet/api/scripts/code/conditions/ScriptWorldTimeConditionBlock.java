package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.blocks.WorldTimeConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptWorldTimeConditionBlock;

public class ScriptWorldTimeConditionBlock extends ScriptConditionBlock<WorldTimeConditionBlock> implements IScriptWorldTimeConditionBlock
{
    public ScriptWorldTimeConditionBlock(WorldTimeConditionBlock block)
    {
        super(block);
    }

    @Override
    public String getTime()
    {
        return this.conditionBlock.check.name();
    }

    @Override
    public void setTime(String time)
    {
        this.conditionBlock.check = WorldTimeConditionBlock.TimeCheck.valueOf(time.toUpperCase());
    }

    @Override
    public int getMin()
    {
        return this.conditionBlock.min;
    }

    @Override
    public void setMin(int min)
    {
        this.conditionBlock.min = min;
    }

    @Override
    public int getMax()
    {
        return this.conditionBlock.max;
    }

    @Override
    public void setMax(int max)
    {
        this.conditionBlock.max = max;
    }
}
