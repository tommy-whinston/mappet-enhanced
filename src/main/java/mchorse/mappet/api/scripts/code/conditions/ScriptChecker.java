package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.mappet.api.scripts.user.conditions.IScriptCondition;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;

public class ScriptChecker implements IScriptChecker
{
    private final Checker checker;

    public ScriptChecker()
    {
        this(new Checker());
    }

    public ScriptChecker(boolean defaultValue)
    {
        this(new Checker(defaultValue));
    }

    public ScriptChecker(Checker checker)
    {
        this.checker = checker == null ? new Checker() : checker;
    }

    public Checker getChecker()
    {
        return this.checker;
    }

    @Override
    public String getMode()
    {
        return this.checker.mode.name();
    }

    @Override
    public void setMode(String mode)
    {
        this.checker.mode = Checker.Mode.valueOf(mode.toUpperCase());
        this.checker.resetExpressionCache();
    }

    @Override
    public String getExpression()
    {
        return this.checker.expression;
    }

    @Override
    public void setExpression(String expression)
    {
        this.checker.expression = expression == null ? "" : expression;
        this.checker.resetExpressionCache();
    }

    @Override
    public boolean getDefaultValue()
    {
        return this.checker.getDefaultValue();
    }

    @Override
    public void setDefaultValue(boolean value)
    {
        this.checker.setDefaultValue(value);
    }

    @Override
    public IScriptCondition getScriptCondition()
    {
        return new ScriptCondition(this.checker.condition);
    }

    @Override
    public void setScriptCondition(IScriptCondition condition)
    {
        if (condition == null)
        {
            this.checker.condition = new Condition(false);
        }
        else if (condition instanceof ScriptCondition)
        {
            this.checker.condition = ((ScriptCondition) condition).getCondition();
        }
        else
        {
            this.checker.condition = condition.getCondition();
        }
    }

    @Override
    public boolean check(IScriptEvent event)
    {
        return this.checker.check(ScriptConditionContext.fromEvent(event));
    }

    @Override
    public boolean check()
    {
        return this.checker.check(ScriptConditionContext.defaultContext());
    }

    @Override
    public INBTCompound toNBT()
    {
        return new ScriptNBTCompound(this.checker.toNBT());
    }

    @Override
    public void fromNBT(INBTCompound tag)
    {
        if (tag == null)
        {
            return;
        }

        this.checker.deserializeNBT(tag.getNbtCompound());
    }

    @Override
    @Deprecated
    public Condition getCondition()
    {
        return this.checker.condition;
    }

    @Override
    @Deprecated
    public void setCondition(Condition condition)
    {
        this.checker.condition = condition == null ? new Condition(false) : condition;
    }
}
