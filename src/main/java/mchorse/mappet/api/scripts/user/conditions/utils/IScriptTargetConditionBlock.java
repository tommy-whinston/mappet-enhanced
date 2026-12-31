package mchorse.mappet.api.scripts.user.conditions.utils;

import mchorse.mappet.api.conditions.blocks.TargetConditionBlock;

public interface IScriptTargetConditionBlock extends IScriptConditionBlock
{
    String getId();

    void setId(String id);

    String getTarget();

    void setTarget(String target);

    /** Get entity selector used in "selector" target mode. */
    String getSelector();

    /** Set entity selector used in "selector" target mode. */
    void setSelector(String selector);

    @Override
    TargetConditionBlock getConditionBlock();
}
