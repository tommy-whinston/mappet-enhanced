package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;

import java.util.List;

public interface IScriptCondition
{
    @Deprecated
    Condition getCondition();

    List<IScriptConditionBlock> getBlocks();

    void setBlocks(List<IScriptConditionBlock> blocks);

    void remove(int index);

    void add(IScriptConditionBlock block);

    IScriptConditionBlock get(int index);

    void set(int index, IScriptConditionBlock block);

    boolean isEmpty();

    /** Get result returned when this condition has no blocks. */
    boolean getDefaultValue();

    /** Set result returned when this condition has no blocks. */
    void setDefaultValue(boolean value);

    /** Number of blocks in this condition. */
    int size();

    /** Remove all blocks from this condition. */
    void clear();

    /** Append a block joined with AND. */
    IScriptCondition addAnd(IScriptConditionBlock block);

    /** Append a block joined with OR. */
    IScriptCondition addOr(IScriptConditionBlock block);

    /** Create a deep copy of this condition. */
    IScriptCondition copy();

    /** Execute this condition using given event context. */
    boolean test(IScriptEvent event);

    /** Execute this condition without an event context. */
    boolean test();

    /** Serialize this condition into an NBT compound. */
    INBTCompound toNBT();

    /** Load condition state from an NBT compound. */
    void fromNBT(INBTCompound tag);
}
