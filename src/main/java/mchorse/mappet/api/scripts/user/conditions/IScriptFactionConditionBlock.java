package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptPropertyConditionBlock;

/**
 * Script wrapper around a faction condition block.
 *
 * <p>Checks the faction score or attitude of a target entity. Create one with
 * {@code mappet.getConditionFactory().createFactionConditionBlock()} and add it
 * to an {@code IScriptCondition} to evaluate it.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getConditionFactory();
 *     var block = factory.createFactionConditionBlock();
 *     var condition = factory.createCondition();
 *
 *     block.setTarget("subject");
 *     block.setId("guards");
 *     block.setFactionCheck("friendly");
 *     condition.add(block);
 *
 *     c.send("Faction check: " + block.getFactionCheck());
 *     c.send("Friendly with guards: " + condition.test(c));
 * }
 * }</pre>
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
