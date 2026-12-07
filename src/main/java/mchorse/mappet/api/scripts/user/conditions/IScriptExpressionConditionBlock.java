package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;
import mchorse.mappet.api.conditions.blocks.ExpressionConditionBlock;

public interface IScriptExpressionConditionBlock extends IScriptConditionBlock
{
    String getExpression();

    void setExpression(String expression);

    @Override
    ExpressionConditionBlock getConditionBlock();
}
