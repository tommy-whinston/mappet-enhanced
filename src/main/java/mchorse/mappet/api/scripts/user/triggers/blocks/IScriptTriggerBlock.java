package mchorse.mappet.api.scripts.user.triggers.blocks;

import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;

/**
 * Base interface for script wrappers around Mappet trigger blocks.
 *
 * <p>Trigger blocks are the entries of a trigger (for example command, script,
 * item or state blocks) that are executed when the trigger fires. Concrete
 * wrappers can be created through {@code mappet.getTriggerFactory()} methods
 * or obtained from {@link mchorse.mappet.api.scripts.user.triggers.IScriptTrigger}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var block = mappet.getTriggerFactory().createCommandTriggerBlock();
 *
 *     block.setString("/say Hello from trigger!");
 *     block.setFrequency(2);
 *     c.send("Block type: " + block.getType() + ", frequency: " + block.getFrequency());
 * }
 * }</pre>
 */
public interface IScriptTriggerBlock
{
    /**
     * Get the underlying Mappet {@link AbstractTriggerBlock} instance wrapped
     * by this script object. Prefer working through the script interface
     * instead of modifying the raw Java object directly.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createCommandTriggerBlock();
     *
     *     block.setString("/say Hello!");
     *     c.send("Underlying block: " + block.getTriggerBlock());
     * }
     * }</pre>
     *
     * @return wrapped trigger block instance
     */
    AbstractTriggerBlock getTriggerBlock();

    /**
     * Whether this trigger block is empty and would do nothing when executed.
     * The exact emptiness check depends on the trigger block type.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createCommandTriggerBlock();
     *
     *     c.send("Empty before setup: " + block.isEmpty());
     *     block.setString("/say Hello!");
     *     c.send("Empty after setup: " + block.isEmpty());
     * }
     * }</pre>
     *
     * @return true when this trigger block has nothing to execute
     */
    boolean isEmpty();

    /**
     * Get trigger block execution frequency.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createCommandTriggerBlock();
     *
     *     block.setString("/say Hello!");
     *     c.send("Execution frequency: " + block.getFrequency());
     * }
     * }</pre>
     *
     * @return execution frequency in triggers
     */
    int getFrequency();

    /**
     * Set trigger block execution frequency. Values below {@code 1} are
     * clamped to {@code 1}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createCommandTriggerBlock();
     *
     *     block.setString("/say Hello!");
     *     block.setFrequency(5);
     *     c.send("Execution frequency: " + block.getFrequency());
     * }
     * }</pre>
     *
     * @param frequency execution frequency, minimum {@code 1}
     */
    void setFrequency(int frequency);

    /**
     * Get registered trigger block type ID (e.g. "script", "client_script", "command", "state").
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createCommandTriggerBlock();
     *
     *     block.setString("/say Hello!");
     *     c.send("Trigger block type: " + block.getType());
     * }
     * }</pre>
     *
     * @return registered trigger block type ID, or an empty string when unknown
     */
    String getType();

    /**
     * Create a deep copy of this trigger block wrapped into a new script object.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createCommandTriggerBlock();
     *
     *     block.setString("/say Hello!");
     *
     *     var copy = block.copy();
     *
     *     if (copy !== null)
     *     {
     *         copy.setFrequency(3);
     *         c.send("Copied block type: " + copy.getType());
     *     }
     * }
     * }</pre>
     *
     * @return deep copy of this trigger block, or {@code null} if it could not be copied
     */
    IScriptTriggerBlock copy();
}
