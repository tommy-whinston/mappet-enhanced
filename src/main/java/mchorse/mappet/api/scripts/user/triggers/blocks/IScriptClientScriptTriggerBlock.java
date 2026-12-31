package mchorse.mappet.api.scripts.user.triggers.blocks;

/**
 * Script wrapper around a client-only script trigger block.
 *
 * <p>Behaves like {@link IScriptScriptTriggerBlock}, but its JavaScript runs on
 * the client. Obtain one through
 * {@code mappet.getTriggerFactory().createClientScriptTriggerBlock()} and add
 * it to a trigger with {@code trigger.add(block)}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getTriggerFactory();
 *     var trigger = factory.createTrigger();
 *     var block = factory.createClientScriptTriggerBlock();
 *
 *     block.setString("example.js");
 *     block.setFunction("onClientTrigger");
 *     block.setInline(false);
 *     trigger.add(block);
 *
 *     c.send("Client script trigger: " + block.getString() + " -> " + block.getFunction()
 *         + " (inline: " + block.isInline() + ")");
 * }
 * }</pre>
 */
public interface IScriptClientScriptTriggerBlock extends IScriptScriptTriggerBlock
{
}
