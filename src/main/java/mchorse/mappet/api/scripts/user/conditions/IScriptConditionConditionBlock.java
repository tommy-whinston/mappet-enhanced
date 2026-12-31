package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;
import mchorse.mappet.api.conditions.blocks.ConditionConditionBlock;

public interface IScriptConditionConditionBlock extends IScriptConditionBlock
{
    /** Get wrapped nested condition. */
    IScriptCondition getScriptCondition();

    /** Set wrapped nested condition. */
    void setScriptCondition(IScriptCondition condition);

    @Deprecated
    Condition getCondition();

    @Deprecated
    void setCondition(Condition condition);

    @Override
    ConditionConditionBlock getConditionBlock();
}
