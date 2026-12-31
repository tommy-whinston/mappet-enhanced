package mchorse.mappet.api.scripts.user.conditions.utils;

import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;

public interface IScriptConditionBlock
{
    AbstractConditionBlock getConditionBlock();

    /** Whether this block's result is inverted. */
    boolean isNot();

    /** Invert this block's result. */
    void setNot(boolean not);

    /** Whether this block is joined to the previous block using OR instead of AND. */
    boolean isOr();

    /** Join this block to the previous block using OR (true) or AND (false). */
    void setOr(boolean or);
}
