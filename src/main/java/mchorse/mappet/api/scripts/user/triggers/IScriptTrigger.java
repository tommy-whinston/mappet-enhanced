package mchorse.mappet.api.scripts.user.triggers;

import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptTriggerBlock;
import mchorse.mappet.api.triggers.Trigger;

import java.util.List;

/**
 * Script wrapper around a Mappet trigger.
 *
 * <p>A trigger is an ordered list of trigger blocks that can be edited,
 * copied, serialized to NBT and executed against a script event or entities.
 * Obtain a new one with {@code mappet.getTriggerFactory().createTrigger()} or
 * access existing global triggers through {@code c.getServer().getGlobalTrigger(...)}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getTriggerFactory();
 *     var trigger = factory.createTrigger();
 *     var first = factory.createCommandTriggerBlock();
 *     var second = factory.createCommandTriggerBlock();
 *
 *     first.setString("/say Trigger fired!");
 *     second.setString("/say Copy only!");
 *     trigger.add(first);
 *     trigger.add(second);
 *
 *     var copy = trigger.copy();
 *
 *     copy.remove(1);
 *     copy.trigger(c.getPlayer());
 *
 *     c.send("Original blocks: " + trigger.size() + ", copy blocks: " + copy.size());
 *     c.send("Serialized trigger: " + trigger.toNBT().stringify());
 * }
 * }</pre>
 */
public interface IScriptTrigger
{
    /**
     * Get the underlying Java {@link Trigger} represented by this wrapper.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = mappet.getTriggerFactory().createTrigger();
     *     var raw = trigger.getTrigger();
     *
     *     c.send("Trigger is empty: " + raw.isEmpty());
     * }
     * }</pre>
     *
     * @return wrapped trigger instance
     */
    Trigger getTrigger();

    /**
     * Get a list of script wrappers for all trigger blocks in this trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getServer().getGlobalTrigger("region_enter");
     *     var blocks = trigger.getBlocks();
     *
     *     c.send("Trigger has " + blocks.size() + " block(s)");
     * }
     * }</pre>
     *
     * @return list of trigger blocks
     */
    List<IScriptTriggerBlock> getBlocks();

    /**
     * Replace all trigger blocks with the given list of blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var source = c.getServer().getGlobalTrigger("region_enter");
     *     var target = mappet.getTriggerFactory().createTrigger();
     *
     *     target.setBlocks(source.getBlocks());
     * }
     * }</pre>
     *
     * @param blocks trigger blocks to set
     */
    void setBlocks(List<IScriptTriggerBlock> blocks);

    /**
     * Remove a trigger block at the given index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getServer().getGlobalTrigger("region_enter");
     *
     *     if (!trigger.isEmpty())
     *     {
     *         trigger.remove(0);
     *     }
     * }
     * }</pre>
     *
     * @param index zero-based index of the block to remove
     */
    void remove(int index);

    /**
     * Add a trigger block to the end of this trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var block = factory.createCommandTriggerBlock();
     *
     *     block.setString("/say Hello, world!");
     *     trigger.add(block);
     * }
     * }</pre>
     *
     * @param block trigger block to add
     */
    void add(IScriptTriggerBlock block);

    /**
     * Get the trigger block at the given index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getServer().getGlobalTrigger("region_enter");
     *
     *     if (!trigger.isEmpty())
     *     {
     *         var block = trigger.get(0);
     *
     *         c.send("First block type: " + block.getType());
     *     }
     * }
     * }</pre>
     *
     * @param index zero-based index of the block
     * @return trigger block at the given index
     */
    IScriptTriggerBlock get(int index);

    /**
     * Replace the trigger block at the given index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getServer().getGlobalTrigger("region_enter");
     *
     *     if (!trigger.isEmpty())
     *     {
     *         var block = mappet.getTriggerFactory().createCommandTriggerBlock();
     *
     *         block.setString("/say Replaced!");
     *         trigger.set(0, block);
     *     }
     * }
     * }</pre>
     *
     * @param index zero-based index of the block to replace
     * @param block replacement trigger block
     */
    void set(int index, IScriptTriggerBlock block);

    /**
     * Whether this trigger has no non-empty trigger blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getServer().getGlobalTrigger("region_enter");
     *
     *     if (trigger.isEmpty())
     *     {
     *         c.send("The region_enter trigger is empty");
     *     }
     * }
     * }</pre>
     *
     * @return whether the trigger is empty
     */
    boolean isEmpty();

    /**
     * Number of trigger blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getServer().getGlobalTrigger("region_enter");
     *
     *     c.send("Trigger blocks: " + trigger.size());
     * }
     * }</pre>
     *
     * @return number of trigger blocks
     */
    int size();

    /**
     * Remove all trigger blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getServer().getGlobalTrigger("region_enter");
     *
     *     trigger.clear();
     * }
     * }</pre>
     */
    void clear();

    /**
     * Create a deep copy of this trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var original = c.getServer().getGlobalTrigger("region_enter");
     *     var copy = original.copy();
     *     var block = mappet.getTriggerFactory().createCommandTriggerBlock();
     *
     *     block.setString("/say Only in the copy");
     *     copy.add(block);
     * }
     * }</pre>
     *
     * @return deep copy of this trigger
     */
    IScriptTrigger copy();

    /**
     * Serialize this trigger into an NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getServer().getGlobalTrigger("region_enter");
     *     var tag = trigger.toNBT();
     *
     *     c.send("Serialized trigger: " + tag.stringify());
     * }
     * }</pre>
     *
     * @return NBT representation of this trigger
     */
    INBTCompound toNBT();

    /**
     * Load trigger blocks from an NBT compound, replacing existing ones.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var source = c.getServer().getGlobalTrigger("region_enter");
     *     var copy = mappet.getTriggerFactory().createTrigger();
     *
     *     copy.fromNBT(source.toNBT());
     * }
     * }</pre>
     *
     * @param tag NBT compound produced by {@link #toNBT()}
     */
    void fromNBT(INBTCompound tag);

    /**
     * Execute this trigger using the context of given script event.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var block = factory.createCommandTriggerBlock();
     *
     *     block.setString("/say Triggered!");
     *     trigger.add(block);
     *     trigger.trigger(c);
     * }
     * }</pre>
     *
     * @param event script event to use as context
     */
    void trigger(IScriptEvent event);

    /**
     * Execute this trigger with given entity as subject.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getServer().getGlobalTrigger("region_enter");
     *
     *     trigger.trigger(c.getPlayer());
     * }
     * }</pre>
     *
     * @param target subject entity
     */
    void trigger(IScriptEntity target);

    /**
     * Execute this trigger with given entities as subject and object.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getServer().getGlobalTrigger("region_enter");
     *
     *     trigger.trigger(c.getSubject(), c.getObject());
     * }
     * }</pre>
     *
     * @param target subject entity
     * @param object object entity
     */
    void trigger(IScriptEntity target, IScriptEntity object);
}
