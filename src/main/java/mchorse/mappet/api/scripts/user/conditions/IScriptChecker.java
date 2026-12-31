package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;

public interface IScriptChecker
{
    String getMode();

    void setMode(String mode);

    String getExpression();

    void setExpression(String expression);

    /** Get result used when checker is empty. */
    boolean getDefaultValue();

    /** Set result used when checker is empty. */
    void setDefaultValue(boolean value);

    /** Get wrapped condition used in "condition" mode. */
    IScriptCondition getScriptCondition();

    /** Set wrapped condition used in "condition" mode. */
    void setScriptCondition(IScriptCondition condition);

    /** Execute this checker using given script event as expression context. */
    boolean check(IScriptEvent event);

    /** Execute this checker without an event context. */
    boolean check();

    /** Serialize this checker into an NBT compound. */
    INBTCompound toNBT();

    /** Load checker state from an NBT compound. */
    void fromNBT(INBTCompound tag);

    @Deprecated
    Condition getCondition();

    @Deprecated
    void setCondition(Condition condition);
}
