package mchorse.mappet.api.scripts.user.conditions.utils;

import mchorse.mappet.api.conditions.blocks.TargetConditionBlock;

/**
 * Base interface for condition blocks that evaluate a target selected by a
 * target mode ({@code "global"}, {@code "subject"}, {@code "object"},
 * {@code "selector"}, {@code "player"} or {@code "npc"}) and an identifier.
 *
 * <p>Concrete blocks are created through {@code mappet.getConditionFactory()}
 * and can be added to a condition via {@code condition.add(block)}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getConditionFactory();
 *     var condition = factory.createCondition();
 *     var block = factory.createStateConditionBlock();
 *
 *     block.setTarget("selector");
 *     block.setSelector("@a[distance=..5]");
 *     block.setId("coins");
 *     condition.add(block);
 *
 *     c.send("Target: " + block.getTarget() + ", selector: " + block.getSelector() + ", id: " + block.getId());
 *     c.send("Condition result: " + condition.test(c));
 * }
 * }</pre>
 */
public interface IScriptTargetConditionBlock extends IScriptConditionBlock
{
    /**
     * Get the identifier of the checked property, state or faction (for example
     * a state key like {@code "coins"} or a faction id).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createStateConditionBlock();
     *
     *     block.setId("coins");
     *     c.send("Checked state: " + block.getId());
     * }
     * }</pre>
     *
     * @return identifier of the checked property, state or faction
     */
    String getId();

    /**
     * Set the identifier of the checked property, state or faction. Passing
     * {@code null} stores an empty string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createStateConditionBlock();
     *
     *     block.setId("coins");
     *     c.send("Checked state: " + block.getId());
     * }
     * }</pre>
     *
     * @param id identifier of the checked property, state or faction
     */
    void setId(String id);

    /**
     * Get the target mode used by this condition block, in upper case:
     * {@code "GLOBAL"}, {@code "SUBJECT"}, {@code "OBJECT"}, {@code "SELECTOR"},
     * {@code "PLAYER"} or {@code "NPC"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createMorphConditionBlock();
     *
     *     block.setTarget("player");
     *     c.send("Target mode: " + block.getTarget());
     * }
     * }</pre>
     *
     * @return target mode name
     */
    String getTarget();

    /**
     * Set the target mode used by this condition block (case-insensitive), for
     * example {@code "subject"}, {@code "player"}, {@code "npc"},
     * {@code "object"}, {@code "selector"} or {@code "global"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createMorphConditionBlock();
     *
     *     block.setTarget("selector");
     *     block.setSelector("@p[distance=..10]");
     *     c.send("Target mode: " + block.getTarget());
     * }
     * }</pre>
     *
     * @param target target mode name
     */
    void setTarget(String target);

    /**
     * Get entity selector used in "selector" target mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createMorphConditionBlock();
     *
     *     block.setTarget("selector");
     *     block.setSelector("@p[distance=..10]");
     *     c.send("Selector: " + block.getSelector());
     * }
     * }</pre>
     *
     * @return entity selector used in selector target mode
     */
    String getSelector();

    /**
     * Set entity selector used in "selector" target mode. Passing {@code null}
     * stores an empty string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createMorphConditionBlock();
     *
     *     block.setTarget("selector");
     *     block.setSelector("@p[distance=..10]");
     *     c.send("Selector: " + block.getSelector());
     * }
     * }</pre>
     *
     * @param selector entity selector used in selector target mode
     */
    void setSelector(String selector);

    /**
     * Get the underlying Java {@link TargetConditionBlock} wrapped by this
     * script block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createMorphConditionBlock();
     *     var raw = block.getConditionBlock();
     *
     *     c.send("Wrapped block: " + raw.getClass().getSimpleName());
     * }
     * }</pre>
     *
     * @return wrapped target condition block
     */
    @Override
    TargetConditionBlock getConditionBlock();
}
