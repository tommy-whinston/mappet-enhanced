package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptPropertyConditionBlock;

/**
 * Script wrapper around a faction condition block.
 */
public interface IScriptFactionConditionBlock extends IScriptPropertyConditionBlock
{
    /** Get faction check type: "score", "aggressive", "passive" or "friendly". */
    String getFactionCheck();

    /** Set faction check type (case-insensitive). */
    void setFactionCheck(String check);
}
