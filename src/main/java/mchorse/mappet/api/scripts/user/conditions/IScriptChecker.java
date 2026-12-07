package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.conditions.Condition;

public interface IScriptChecker
{
    String getMode();

    void setMode(String mode);

    String getExpression();

    void setExpression(String expression);

    Condition getCondition();

    void setCondition(Condition condition);
}
