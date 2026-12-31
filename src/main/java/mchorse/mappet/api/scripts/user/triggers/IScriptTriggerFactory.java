package mchorse.mappet.api.scripts.user.triggers;

import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptClientScriptTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptCommandTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptItemTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptMorphTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptScriptTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptSoundTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptStateTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptTriggerBlock;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;

/**
 * Factory for creating script wrappers around Mappet triggers and trigger
 * blocks. Obtain it through {@code mappet.getTriggerFactory()}.
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getTriggerFactory();
 *     var trigger = factory.createTrigger();
 *     var block = factory.createCommandTriggerBlock();
 *
 *     block.setString("/say Hello from trigger!");
 *     trigger.add(block);
 * }
 * }</pre>
 */
public interface IScriptTriggerFactory
{
    /**
     * Create a new empty trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = mappet.getTriggerFactory().createTrigger();
     *
     *     c.send("Trigger is empty: " + trigger.isEmpty());
     * }
     * }</pre>
     *
     * @return new empty trigger
     */
    IScriptTrigger createTrigger();

    /**
     * Wrap an existing underlying {@link Trigger} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var source = c.getServer().getGlobalTrigger("region_enter");
     *     var wrapped = mappet.getTriggerFactory().createTrigger(source.getTrigger());
     *
     *     c.send("Blocks in wrapped trigger: " + wrapped.size());
     * }
     * }</pre>
     *
     * @param trigger underlying trigger to wrap
     * @return script wrapper around the given trigger
     */
    IScriptTrigger createTrigger(Trigger trigger);

    /**
     * Create a trigger from an NBT compound produced by {@link IScriptTrigger#toNBT()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var original = c.getServer().getGlobalTrigger("region_enter");
     *     var tag = original.toNBT();
     *     var copy = mappet.getTriggerFactory().createTrigger(tag);
     *
     *     c.send("Restored trigger blocks: " + copy.size());
     * }
     * }</pre>
     *
     * @param tag NBT compound produced by {@link IScriptTrigger#toNBT()}
     * @return trigger restored from the NBT compound
     */
    IScriptTrigger createTrigger(INBTCompound tag);

    /**
     * Create a new command trigger block that runs a command when the trigger
     * fires.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createCommandTriggerBlock();
     *
     *     block.setString("/say Hello from trigger!");
     *     c.send("Command block type: " + block.getType());
     * }
     * }</pre>
     *
     * @return new command trigger block
     */
    IScriptCommandTriggerBlock createCommandTriggerBlock();

    /**
     * Wrap an existing underlying
     * {@link mchorse.mappet.api.triggers.blocks.CommandTriggerBlock} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.triggers.blocks.CommandTriggerBlock");
     *     var raw = new Raw();
     *     var block = mappet.getTriggerFactory().createCommandTriggerBlock(raw);
     *
     *     block.setString("/say Hello!");
     *     c.send("Command: " + block.getString());
     * }
     * }</pre>
     *
     * @param block underlying command trigger block to wrap
     * @return script wrapper around the given command trigger block
     */
    IScriptCommandTriggerBlock createCommandTriggerBlock(mchorse.mappet.api.triggers.blocks.CommandTriggerBlock block);

    /**
     * Create a new item trigger block that gives an item stack to or takes it
     * from a player when the trigger fires.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createItemTriggerBlock();
     *
     *     block.setTarget("subject");
     *     block.setMode("give");
     *     block.setItemStack(mappet.createItem("minecraft:diamond", 1));
     *     c.send("Item block type: " + block.getType());
     * }
     * }</pre>
     *
     * @return new item trigger block
     */
    IScriptItemTriggerBlock createItemTriggerBlock();

    /**
     * Wrap an existing underlying
     * {@link mchorse.mappet.api.triggers.blocks.ItemTriggerBlock} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.triggers.blocks.ItemTriggerBlock");
     *     var raw = new Raw();
     *     var block = mappet.getTriggerFactory().createItemTriggerBlock(raw);
     *
     *     block.setTarget("subject");
     *     c.send("Wrapped target: " + block.getTarget());
     * }
     * }</pre>
     *
     * @param block underlying item trigger block to wrap
     * @return script wrapper around the given item trigger block
     */
    IScriptItemTriggerBlock createItemTriggerBlock(mchorse.mappet.api.triggers.blocks.ItemTriggerBlock block);

    /**
     * Create a new morph trigger block that morphs or demorphs the target when
     * the trigger fires.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createMorphTriggerBlock();
     *
     *     block.setTarget("subject");
     *     block.setMorph(mappet.createMorph('{Name:"blockbuster.alex"}'));
     *     c.send("Morph block type: " + block.getType());
     * }
     * }</pre>
     *
     * @return new morph trigger block
     */
    IScriptMorphTriggerBlock createMorphTriggerBlock();

    /**
     * Wrap an existing underlying
     * {@link mchorse.mappet.api.triggers.blocks.MorphTriggerBlock} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.triggers.blocks.MorphTriggerBlock");
     *     var raw = new Raw();
     *     var block = mappet.getTriggerFactory().createMorphTriggerBlock(raw);
     *
     *     block.setTarget("subject");
     *     c.send("Wrapped target: " + block.getTarget());
     * }
     * }</pre>
     *
     * @param block underlying morph trigger block to wrap
     * @return script wrapper around the given morph trigger block
     */
    IScriptMorphTriggerBlock createMorphTriggerBlock(mchorse.mappet.api.triggers.blocks.MorphTriggerBlock block);

    /**
     * Create a new script trigger block that runs a server script function when
     * the trigger fires.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createScriptTriggerBlock();
     *
     *     block.setFunction("onTrigger");
     *     c.send("Script block type: " + block.getType());
     * }
     * }</pre>
     *
     * @return new script trigger block
     */
    IScriptScriptTriggerBlock createScriptTriggerBlock();

    /**
     * Wrap an existing underlying
     * {@link mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock");
     *     var raw = new Raw();
     *     var block = mappet.getTriggerFactory().createScriptTriggerBlock(raw);
     *
     *     block.setFunction("onTrigger");
     *     c.send("Script function: " + block.getFunction());
     * }
     * }</pre>
     *
     * @param block underlying script trigger block to wrap
     * @return script wrapper around the given script trigger block
     */
    IScriptScriptTriggerBlock createScriptTriggerBlock(mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock block);

    /**
     * Create a client-only script trigger block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createClientScriptTriggerBlock();
     *
     *     block.setFunction("onClientTrigger");
     *     c.send("Client script block type: " + block.getType());
     * }
     * }</pre>
     *
     * @return new client script trigger block
     */
    IScriptClientScriptTriggerBlock createClientScriptTriggerBlock();

    /**
     * Wrap an existing client-only script trigger block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.triggers.blocks.ClientScriptTriggerBlock");
     *     var raw = new Raw();
     *     var block = mappet.getTriggerFactory().createClientScriptTriggerBlock(raw);
     *
     *     block.setFunction("onClientTrigger");
     *     c.send("Client script function: " + block.getFunction());
     * }
     * }</pre>
     *
     * @param block underlying client script trigger block to wrap
     * @return script wrapper around the given client script trigger block
     */
    IScriptClientScriptTriggerBlock createClientScriptTriggerBlock(mchorse.mappet.api.triggers.blocks.ClientScriptTriggerBlock block);

    /**
     * Create a new sound trigger block that plays a sound when the trigger
     * fires.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createSoundTriggerBlock();
     *
     *     block.setString("minecraft:entity.player.levelup");
     *     block.setTarget("subject");
     *     c.send("Sound block type: " + block.getType());
     * }
     * }</pre>
     *
     * @return new sound trigger block
     */
    IScriptSoundTriggerBlock createSoundTriggerBlock();

    /**
     * Wrap an existing underlying
     * {@link mchorse.mappet.api.triggers.blocks.SoundTriggerBlock} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.triggers.blocks.SoundTriggerBlock");
     *     var raw = new Raw();
     *     var block = mappet.getTriggerFactory().createSoundTriggerBlock(raw);
     *
     *     block.setString("minecraft:entity.player.levelup");
     *     c.send("Sound ID: " + block.getString());
     * }
     * }</pre>
     *
     * @param block underlying sound trigger block to wrap
     * @return script wrapper around the given sound trigger block
     */
    IScriptSoundTriggerBlock createSoundTriggerBlock(mchorse.mappet.api.triggers.blocks.SoundTriggerBlock block);

    /**
     * Create a new state trigger block that modifies a state when the trigger
     * fires.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createStateTriggerBlock();
     *
     *     block.setString("coins");
     *     block.setMode("add");
     *     block.setValue(10);
     *     c.send("State block type: " + block.getType());
     * }
     * }</pre>
     *
     * @return new state trigger block
     */
    IScriptStateTriggerBlock createStateTriggerBlock();

    /**
     * Wrap an existing underlying
     * {@link mchorse.mappet.api.triggers.blocks.StateTriggerBlock} instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.triggers.blocks.StateTriggerBlock");
     *     var raw = new Raw();
     *     var block = mappet.getTriggerFactory().createStateTriggerBlock(raw);
     *
     *     block.setString("coins");
     *     block.setMode("set");
     *     block.setValue(100);
     *     c.send("State key: " + block.getString());
     * }
     * }</pre>
     *
     * @param block underlying state trigger block to wrap
     * @return script wrapper around the given state trigger block
     */
    IScriptStateTriggerBlock createStateTriggerBlock(mchorse.mappet.api.triggers.blocks.StateTriggerBlock block);

    /**
     * Create a trigger block by registered type ID (e.g. "script", "client_script", "command").
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createTriggerBlock("command");
     *
     *     if (block !== null)
     *     {
     *         block.setFrequency(1);
     *         c.send("Created trigger block: " + block.getType());
     *     }
     * }
     * }</pre>
     *
     * @param type registered trigger block type ID
     * @return new trigger block wrapper, or null when the type is unknown
     */
    IScriptTriggerBlock createTriggerBlock(String type);

    /**
     * Wrap an existing underlying {@link AbstractTriggerBlock} instance into its
     * matching script wrapper.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var Raw = Java.type("mchorse.mappet.api.triggers.blocks.CommandTriggerBlock");
     *     var raw = new Raw();
     *     var block = mappet.getTriggerFactory().createTriggerBlock(raw);
     *
     *     c.send("Wrapped block type: " + block.getType());
     * }
     * }</pre>
     *
     * @param block underlying trigger block to wrap
     * @return script wrapper around the given trigger block
     */
    IScriptTriggerBlock createTriggerBlock(AbstractTriggerBlock block);
}
