package mchorse.mappet.api.scripts.user.triggers.blocks;

import mchorse.metamorph.api.morphs.AbstractMorph;

/**
 * Script wrapper around a morph trigger block that morphs or demorphs a target
 * entity when the trigger fires. Obtain one through
 * {@code mappet.getTriggerFactory().createMorphTriggerBlock()}.
 *
 * <p>The block can target a subject, object, player, NPC, selector or the whole
 * server, and stores the morph applied when its parent trigger runs.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getTriggerFactory();
 *     var block = factory.createMorphTriggerBlock();
 *     var morph = mappet.createMorph('{Name:"blockbuster.alex"}');
 *
 *     block.setTarget("selector");
 *     block.setSelector("@p[distance=..8]");
 *     block.setMorph(morph);
 *
 *     var trigger = factory.createTrigger();
 *
 *     trigger.add(block);
 *     trigger.trigger(c.getPlayer());
 *
 *     c.send("Morph trigger: target=" + block.getTarget()
 *         + ", selector=" + block.getSelector()
 *         + ", morph set: " + (block.getMorph() !== null));
 * }
 * }</pre>
 */
public interface IScriptMorphTriggerBlock extends IScriptTriggerBlock
{
    /**
     * Get the morph applied by this trigger block, or {@code null} when no
     * morph is set or it cannot be reconstructed.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createMorphTriggerBlock();
     *
     *     block.setMorph(mappet.createMorph('{Name:"blockbuster.alex"}'));
     *
     *     var morph = block.getMorph();
     *
     *     c.send("Morph is set: " + (morph !== null));
     * }
     * }</pre>
     *
     * @return configured morph, or null
     */
    AbstractMorph getMorph();

    /**
     * Set the morph applied by this trigger block. Passing {@code null} clears
     * the stored morph.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createMorphTriggerBlock();
     *
     *     block.setTarget("subject");
     *     block.setMorph(mappet.createMorph('{Name:"blockbuster.alex"}'));
     *     c.send("Morph trigger configured");
     * }
     * }</pre>
     *
     * @param morph morph to apply, or null to clear it
     */
    void setMorph(AbstractMorph morph);

    /**
     * Get the target mode used by this trigger block, in upper case:
     * {@code "GLOBAL"}, {@code "SUBJECT"}, {@code "OBJECT"}, {@code "SELECTOR"},
     * {@code "PLAYER"} or {@code "NPC"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createMorphTriggerBlock();
     *
     *     block.setTarget("subject");
     *     c.send("Target mode: " + block.getTarget());
     * }
     * }</pre>
     *
     * @return uppercase target mode name
     */
    String getTarget();

    /**
     * Set the target mode used by this trigger block (case-insensitive), for
     * example {@code "subject"}, {@code "player"}, {@code "object"},
     * {@code "selector"}, {@code "npc"} or {@code "global"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createMorphTriggerBlock();
     *
     *     block.setTarget("selector");
     *     block.setSelector("@p[distance=..10]");
     *     c.send("Target: " + block.getTarget());
     * }
     * }</pre>
     *
     * @param target target mode name
     */
    void setTarget(String target);

    /**
     * Get the entity selector used in the {@code "selector"} target mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createMorphTriggerBlock();
     *
     *     block.setTarget("selector");
     *     block.setSelector("@p[distance=..10]");
     *     c.send("Selector: " + block.getSelector());
     * }
     * }</pre>
     *
     * @return entity selector string
     */
    String getSelector();

    /**
     * Set the entity selector used in the {@code "selector"} target mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createMorphTriggerBlock();
     *
     *     block.setTarget("selector");
     *     block.setSelector("@a[distance=..5]");
     *     c.send("Selector: " + block.getSelector());
     * }
     * }</pre>
     *
     * @param selector entity selector string
     */
    void setSelector(String selector);
}
