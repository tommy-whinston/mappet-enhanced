package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;
import mchorse.mappet.api.conditions.blocks.ConditionConditionBlock;

public interface IScriptConditionConditionBlock extends IScriptConditionBlock
{
    Condition getCondition();

    void setCondition(Condition condition);

    @Override
    ConditionConditionBlock getConditionBlock();
}
