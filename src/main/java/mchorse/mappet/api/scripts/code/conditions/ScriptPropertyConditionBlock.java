package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.blocks.PropertyConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptPropertyConditionBlock;
import mchorse.mappet.api.utils.Comparison;
import mchorse.mappet.api.utils.ComparisonMode;

import java.util.Locale;

public class ScriptPropertyConditionBlock<T extends PropertyConditionBlock> extends ScriptTargetConditionBlock<T> implements IScriptPropertyConditionBlock
{
    public ScriptPropertyConditionBlock(T block)
    {
        super(block);
    }

    @Override
    public String getComparison()
    {
        return this.conditionBlock.comparison.comparison.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public void setComparison(String mode)
    {
        if (mode == null)
        {
            return;
        }

        this.conditionBlock.comparison.comparison = ComparisonMode.valueOf(mode.trim().toUpperCase(Locale.ROOT));
    }

    @Override
    public double getValue()
    {
        return this.conditionBlock.comparison.value;
    }

    @Override
    public void setValue(double value)
    {
        this.conditionBlock.comparison.value = value;
    }

    @Override
    public String getComparisonExpression()
    {
        return this.conditionBlock.comparison.expression;
    }

    @Override
    public void setComparisonExpression(String expression)
    {
        Comparison old = this.conditionBlock.comparison;
        Comparison next = new Comparison();

        next.comparison = old.comparison;
        next.value = old.value;
        next.expression = expression == null ? "" : expression;

        /* Replacing the comparison also resets its compiled expression cache. */
        this.conditionBlock.comparison = next;
    }

    @Override
    public boolean compare(double value)
    {
        return this.conditionBlock.comparison.compare(value);
    }
}
