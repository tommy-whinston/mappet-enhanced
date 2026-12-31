package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;

public class ScriptChecker implements IScriptChecker
{
    private final Checker checker;

    public ScriptChecker()
    {
        this(new Checker());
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
    public Condition getCondition()
    {
        return this.checker.condition;
    }

    @Override
    public void setCondition(Condition condition)
    {
        this.checker.condition = condition == null ? new Condition(false) : condition;
    }
}
