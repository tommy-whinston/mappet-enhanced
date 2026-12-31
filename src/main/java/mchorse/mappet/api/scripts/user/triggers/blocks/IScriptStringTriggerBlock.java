package mchorse.mappet.api.scripts.user.triggers.blocks;

/**
 * Base interface for trigger blocks that store a single string value, such as
 * command, state, sound and data trigger blocks.
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var block = mappet.getTriggerFactory().createCommandTriggerBlock();
 *
 *     block.setString("/say Hello from trigger!");
 *     c.send("Trigger string: " + block.getString());
 * }
 * }</pre>
 */
public interface IScriptStringTriggerBlock extends IScriptTriggerBlock
{
    /**
     * Get the string value stored by this trigger block (command text, state
     * key, sound event ID, etc.).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createCommandTriggerBlock();
     *
     *     block.setString("/say Hello from trigger!");
     *     c.send("Trigger string: " + block.getString());
     * }
     * }</pre>
     *
     * @return string value of this trigger block
     */
    String getString();

    /**
     * Set the string value stored by this trigger block (command text, state
     * key, sound event ID, etc.).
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
     * }
     * }</pre>
     *
     * @param string string value for this trigger block
     */
    void setString(String string);
}
