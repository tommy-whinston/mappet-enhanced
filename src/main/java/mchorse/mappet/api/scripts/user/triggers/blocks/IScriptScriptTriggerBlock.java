package mchorse.mappet.api.scripts.user.triggers.blocks;

/**
 * Script wrapper around a script trigger block that runs a function from a
 * script file or inline JavaScript code when the trigger fires.
 *
 * <p>Create one with
 * {@code mappet.getTriggerFactory().createScriptTriggerBlock()}, configure
 * either a script file and function or inline code, add the block to an
 * {@code IScriptTrigger} and execute that trigger.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getTriggerFactory();
 *     var trigger = factory.createTrigger();
 *     var block = factory.createScriptTriggerBlock();
 *
 *     block.setInline(true);
 *     block.setInlineCode("c.send('Script trigger fired!');");
 *     trigger.add(block);
 *
 *     c.send("Inline mode: " + block.isInline() + ", blocks: " + trigger.size());
 *     trigger.trigger(c);
 * }
 * }</pre>
 */
public interface IScriptScriptTriggerBlock extends IScriptDataTriggerBlock
{
    /**
     * Get the name of the script function executed by this trigger block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createScriptTriggerBlock();
     *
     *     block.setString("example.js");
     *     block.setFunction("onTrigger");
     *     c.send("Function: " + block.getFunction());
     * }
     * }</pre>
     *
     * @return script function name
     */
    String getFunction();

    /**
     * Set the name of the script function executed by this trigger block. The
     * function belongs to the script set with {@link #setString(String)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var block = factory.createScriptTriggerBlock();
     *
     *     block.setString("example.js");
     *     block.setFunction("onTrigger");
     *     trigger.add(block);
     * }
     * }</pre>
     *
     * @param function script function name
     */
    void setFunction(String function);

    /**
     * Get the inline JavaScript code executed by this trigger block in inline
     * mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createScriptTriggerBlock();
     *
     *     block.setInline(true);
     *     block.setInlineCode("c.send('Hello from inline code!');");
     *     c.send("Inline code: " + block.getInlineCode());
     * }
     * }</pre>
     *
     * @return inline JavaScript code
     */
    String getInlineCode();

    /**
     * Set the inline JavaScript code executed by this trigger block when
     * inline mode is enabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var block = factory.createScriptTriggerBlock();
     *
     *     block.setInline(true);
     *     block.setInlineCode("c.send('Hello from inline code!');");
     *     trigger.add(block);
     * }
     * }</pre>
     *
     * @param code inline JavaScript code
     */
    void setInlineCode(String code);

    /**
     * Whether this trigger block executes inline code instead of a script
     * function.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createScriptTriggerBlock();
     *
     *     block.setInline(true);
     *     c.send("Inline mode: " + block.isInline());
     * }
     * }</pre>
     *
     * @return true when inline mode is enabled
     */
    boolean isInline();

    /**
     * Enable or disable inline mode. When enabled, the block evaluates the
     * code set with {@link #setInlineCode(String)} instead of calling the
     * function from {@link #getFunction()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createScriptTriggerBlock();
     *
     *     block.setInline(true);
     *     block.setInlineCode("c.send('Triggered!');");
     * }
     * }</pre>
     *
     * @param inline true to execute inline code, false to call a script function
     */
    void setInline(boolean inline);
}
