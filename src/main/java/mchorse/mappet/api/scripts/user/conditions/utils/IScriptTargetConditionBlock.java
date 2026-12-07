package mchorse.mappet.api.scripts.user.conditions.utils;

import mchorse.mappet.api.conditions.blocks.TargetConditionBlock;

public interface IScriptTargetConditionBlock extends IScriptConditionBlock
{
    String getId();

    void setId(String id);

    String getTarget();

    void setTarget(String target);

    @Override
    TargetConditionBlock getConditionBlock();
}
