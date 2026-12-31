package mchorse.mappet.api.scripts.user.triggers.blocks;

/**
 * Script wrapper around a command trigger block that executes a command.
 * The command text is accessed through the inherited
 * {@link IScriptStringTriggerBlock#getString()} and
 * {@link IScriptStringTriggerBlock#setString(String)} methods.
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var block = mappet.getTriggerFactory().createCommandTriggerBlock();
 *
 *     block.setString("/say Hello from trigger!");
 *     c.send("Command: " + block.getString());
 * }
 * }</pre>
 */
public interface IScriptCommandTriggerBlock extends IScriptStringTriggerBlock
{
}
