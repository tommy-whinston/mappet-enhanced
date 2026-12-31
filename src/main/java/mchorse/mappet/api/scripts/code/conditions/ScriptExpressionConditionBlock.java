package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.blocks.ExpressionConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptExpressionConditionBlock;

public class ScriptExpressionConditionBlock extends ScriptConditionBlock<ExpressionConditionBlock> implements IScriptExpressionConditionBlock
{
    public ScriptExpressionConditionBlock(ExpressionConditionBlock block)
    {
        super(block);
    }

    @Override
    public String getExpression()
    {
        return this.conditionBlock.expression;
    }

    @Override
    public void setExpression(String expression)
    {
        this.conditionBlock.expression = expression == null ? "" : expression;
        this.conditionBlock.resetCompiled();
    }
}
