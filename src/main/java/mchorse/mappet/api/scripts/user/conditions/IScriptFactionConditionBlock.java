package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptPropertyConditionBlock;

/**
 * Script wrapper around a faction condition block.
 */
public interface IScriptFactionConditionBlock extends IScriptPropertyConditionBlock
{
    /**
     * Get faction check type: "score", "aggressive", "passive" or "friendly".
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createFactionConditionBlock();
     *
     *     block.setFactionCheck("score");
     *     c.send("Faction check: " + block.getFactionCheck());
     * }
     * }</pre>
     */
    String getFactionCheck();

    /**
     * Set faction check type (case-insensitive).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createFactionConditionBlock();
     *
     *     block.setTarget("subject");
     *     block.setFactionCheck("friendly");
     *     c.send("Faction check: " + block.getFactionCheck());
     * }
     * }</pre>
     */
    void setFactionCheck(String check);
}
