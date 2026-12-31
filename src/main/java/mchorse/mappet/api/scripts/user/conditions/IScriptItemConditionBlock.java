package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptTargetConditionBlock;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;

public interface IScriptItemConditionBlock extends IScriptTargetConditionBlock
{
    /** Get item stack compared by this condition. */
    IScriptItemStack getItemStack();

    /** Set item stack compared by this condition. */
    void setItemStack(IScriptItemStack stack);

    String getCheckType();

    void setCheckType(String type);
}
