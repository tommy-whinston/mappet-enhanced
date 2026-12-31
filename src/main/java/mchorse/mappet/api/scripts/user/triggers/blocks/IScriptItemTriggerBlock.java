package mchorse.mappet.api.scripts.user.triggers.blocks;

import mchorse.mappet.api.scripts.user.items.IScriptItemStack;

/**
 * Script wrapper around an item trigger block.
 *
 * <p>Item trigger blocks give an item stack to a player or take it from a player
 * depending on the target mode and item mode. They can be created using
 * {@code mappet.getTriggerFactory().createItemTriggerBlock()}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getTriggerFactory();
 *     var block = factory.createItemTriggerBlock();
 *
 *     block.setTarget("selector");
 *     block.setSelector("@a[distance=..10]");
 *     block.setMode("take");
 *     block.setItemStack(mappet.createItem("minecraft:diamond", 1));
 *     block.setIgnoreNBT(true);
 *
 *     var trigger = factory.createTrigger();
 *
 *     trigger.add(block);
 *     trigger.trigger(c.getPlayer());
 *
 *     c.send("Item trigger: " + block.getMode() + " "
 *         + block.getItemStack().getDisplayName() + " x" + block.getItemStack().getCount());
 * }
 * }</pre>
 */
public interface IScriptItemTriggerBlock extends IScriptTriggerBlock
{
    /**
     * Get the target mode of this item trigger block, for example {@code "SUBJECT"}, {@code "SELECTOR"} or {@code "GLOBAL"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createItemTriggerBlock();
     *
     *     block.setTarget("selector");
     *     c.send("Target mode: " + block.getTarget());
     * }
     * }</pre>
     */
    String getTarget();

    /**
     * Set the target mode of this item trigger block (case-insensitive), for example {@code "subject"} or {@code "selector"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createItemTriggerBlock();
     *
     *     block.setTarget("selector");
     *     block.setSelector("@p[distance=..5]");
     *     c.send("Target mode: " + block.getTarget());
     * }
     * }</pre>
     */
    void setTarget(String target);

    /**
     * Get the item mode of this trigger block: {@code "GIVE"} when it gives the item stack or {@code "TAKE"} when it takes it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createItemTriggerBlock();
     *
     *     block.setMode("give");
     *     c.send("Item mode: " + block.getMode());
     * }
     * }</pre>
     */
    String getMode();

    /**
     * Set the item mode of this trigger block (case-insensitive): {@code "give"} or {@code "take"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createItemTriggerBlock();
     *
     *     block.setMode("give");
     *     block.setItemStack(mappet.createItem("minecraft:diamond", 1));
     *     c.send("Item mode: " + block.getMode());
     * }
     * }</pre>
     */
    void setMode(String mode);

    /**
     * Get item stack given or taken by this block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createItemTriggerBlock();
     *
     *     block.setItemStack(mappet.createItem("minecraft:diamond", 3));
     *
     *     var stack = block.getItemStack();
     *     c.send("Stack: " + stack.getItem().getId() + " x" + stack.getCount());
     * }
     * }</pre>
     */
    IScriptItemStack getItemStack();

    /**
     * Set item stack given or taken by this block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createItemTriggerBlock();
     *
     *     block.setItemStack(mappet.createItem("minecraft:gold_ingot", 5));
     *     c.send("Stack: " + block.getItemStack().getDisplayName());
     * }
     * }</pre>
     */
    void setItemStack(IScriptItemStack stack);

    /**
     * Whether item comparison ignores NBT data when taking items.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createItemTriggerBlock();
     *
     *     block.setIgnoreNBT(false);
     *     c.send("Ignore NBT: " + block.isIgnoreNBT());
     * }
     * }</pre>
     */
    boolean isIgnoreNBT();

    /**
     * Set whether item comparison ignores NBT data when taking items.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createItemTriggerBlock();
     *
     *     block.setIgnoreNBT(true);
     *     c.send("Ignore NBT: " + block.isIgnoreNBT());
     * }
     * }</pre>
     */
    void setIgnoreNBT(boolean ignore);

    /**
     * Get entity selector used in "selector" target mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createItemTriggerBlock();
     *
     *     block.setTarget("selector");
     *     block.setSelector("@a[distance=..10]");
     *     c.send("Selector: " + block.getSelector());
     * }
     * }</pre>
     */
    String getSelector();

    /**
     * Set entity selector used in "selector" target mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createItemTriggerBlock();
     *
     *     block.setTarget("selector");
     *     block.setSelector("@p[tag=quest_giver]");
     *     c.send("Selector: " + block.getSelector());
     * }
     * }</pre>
     */
    void setSelector(String selector);
}
