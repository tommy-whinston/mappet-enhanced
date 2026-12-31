package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;

import java.util.List;

/**
 * Script wrapper around a user-defined server command configured in the
 * server settings.
 *
 * <p>Obtain an existing command with {@code mappet.getCustomCommand(name)} or
 * create one with {@code mappet.createCustomCommand(name)}. Configure its name,
 * aliases, arguments, cooldown, permission level and trigger, then call
 * {@link #save()} to persist and synchronize the changes.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var command = mappet.getCustomCommand("heal");
 *
 *     if (command === null)
 *     {
 *         command = mappet.createCustomCommand("heal");
 *     }
 *
 *     command.setName("mend");
 *     command.setAliases("heal,hp");
 *     command.setPermissionLevel(0);
 *     command.setCooldown(600);
 *
 *     var amount = command.addArgument("amount", "integer");
 *
 *     amount.setOptional(true);
 *     amount.setDefaultValue("1");
 *
 *     if (command.save())
 *     {
 *         c.send("Saved /" + command.getName() + " - usage: " + command.getUsage());
 *     }
 * }
 * }</pre>
 */
public interface IScriptCustomCommand
{
    /**
     * Get the main command name (without the leading slash).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         c.send("Command name: " + command.getName());
     *     }
     * }
     * }</pre>
     *
     * @return main command name
     */
    String getName();

    /**
     * Set the main command name. The label is normalized (leading slashes and
     * whitespace are stripped, unsupported characters are removed).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.createCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         command.setName("mend");
     *         command.setAliases("heal");
     *         command.save();
     *     }
     * }
     * }</pre>
     *
     * @param name new main command name
     */
    void setName(String name);

    /**
     * Get the raw aliases string configured for this command.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         c.send("Aliases: " + command.getAliases());
     *     }
     * }
     * }</pre>
     *
     * @return aliases string, or an empty string when no aliases are set
     */
    String getAliases();

    /**
     * Set the aliases string for this command. Aliases can be separated by
     * commas or spaces.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         command.setAliases("h,hp");
     *         command.save();
     *     }
     * }
     * }</pre>
     *
     * @param aliases aliases string, comma- or space-separated
     */
    void setAliases(String aliases);

    /**
     * Get all labels of this command, including its main name and aliases,
     * without duplicates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         for each (var label in command.getLabels())
     *         {
     *             c.send("Label: " + label);
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return list of all command labels
     */
    List<String> getLabels();

    /**
     * Get the human-readable usage preview for this command, for example
     * {@code /kit <item> [amount]}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("kit");
     *
     *     if (command !== null)
     *     {
     *         c.send("Usage: " + command.getUsage());
     *     }
     * }
     * }</pre>
     *
     * @return command usage preview
     */
    String getUsage();

    /**
     * Get the checker that decides whether this command is currently enabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         var checker = command.getEnabled();
     *
     *         c.send("Enabled mode: " + checker.getMode());
     *         c.send("Currently enabled: " + checker.check(c));
     *     }
     * }
     * }</pre>
     *
     * @return enabled checker of this command
     */
    IScriptChecker getEnabled();

    /**
     * Set the checker that decides whether this command is enabled. Passing
     * {@code null} resets it to an always-true checker.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         var factory = mappet.getConditionFactory();
     *         var checker = factory.createChecker(false);
     *         var condition = factory.createCondition();
     *         var block = factory.createStateConditionBlock();
     *
     *         block.setTarget("subject");
     *         block.setId("class");
     *         block.setComparison("equals_to_string");
     *         block.setComparisonExpression("healer");
     *         condition.add(block);
     *         checker.setMode("CONDITION");
     *         checker.setScriptCondition(condition);
     *         command.setEnabled(checker);
     *         command.save();
     *     }
     * }
     * }</pre>
     *
     * @param checker enabled checker, or {@code null} for always enabled
     */
    void setEnabled(IScriptChecker checker);

    /**
     * Get the trigger that is executed when this command is run.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         c.send("Trigger blocks: " + command.getTrigger().size());
     *     }
     * }
     * }</pre>
     *
     * @return trigger executed by this command
     */
    IScriptTrigger getTrigger();

    /**
     * Set the trigger that is executed when this command is run. Passing
     * {@code null} resets it to an empty trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         var factory = mappet.getTriggerFactory();
     *         var trigger = factory.createTrigger();
     *         var block = factory.createCommandTriggerBlock();
     *
     *         block.setString("/effect give @s minecraft:instant_health 1 0");
     *         trigger.add(block);
     *         command.setTrigger(trigger);
     *         command.save();
     *     }
     * }
     * }</pre>
     *
     * @param trigger trigger to execute, or {@code null} for an empty trigger
     */
    void setTrigger(IScriptTrigger trigger);

    /**
     * Get a list of wrappers for all arguments declared by this command.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("kit");
     *
     *     if (command !== null)
     *     {
     *         for each (var argument in command.getArguments())
     *         {
     *             c.send(argument.getName() + " (" + argument.getType() + ")");
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return list of command argument wrappers
     */
    List<IScriptCommandArgument> getArguments();

    /**
     * Add an argument of the given type to the end of this command's argument
     * list and return its wrapper. Supported built-in types include
     * {@code "word"}, {@code "string"}, {@code "greedy"}, {@code "integer"},
     * {@code "number"}, {@code "boolean"}, {@code "player"}, {@code "choices"},
     * {@code "entity"}, {@code "item"}, {@code "block"} and {@code "position"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.createCustomCommand("kit");
     *
     *     if (command !== null)
     *     {
     *         var argument = command.addArgument("item", "item");
     *         var amount = command.addArgument("amount", "integer");
     *
     *         argument.setOptional(false);
     *         amount.setOptional(true);
     *         amount.setDefaultValue("1");
     *         command.save();
     *     }
     * }
     * }</pre>
     *
     * @param name argument name
     * @param type argument type name
     * @return wrapper for the added argument
     */
    IScriptCommandArgument addArgument(String name, String type);

    /**
     * Remove all arguments declared by this command.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("kit");
     *
     *     if (command !== null)
     *     {
     *         command.clearArguments();
     *         command.save();
     *     }
     * }
     * }</pre>
     */
    void clearArguments();

    /**
     * Get the required vanilla permission level for this command.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         c.send("Required permission level: " + command.getPermissionLevel());
     *     }
     * }
     * }</pre>
     *
     * @return permission level in the {@code 0..4} range
     */
    int getPermissionLevel();

    /**
     * Set the required vanilla permission level for this command. The value is
     * clamped to the {@code 0..4} range.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         command.setPermissionLevel(2);
     *         command.save();
     *     }
     * }
     * }</pre>
     *
     * @param level permission level, clamped to {@code 0..4}
     */
    void setPermissionLevel(int level);

    /**
     * Get the per-player cooldown of this command in ticks, or 0 when cooldown
     * is disabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         c.send("Cooldown: " + command.getCooldown() + " ticks");
     *     }
     * }
     * }</pre>
     *
     * @return cooldown in ticks
     */
    int getCooldown();

    /**
     * Set the per-player cooldown of this command in ticks. Negative values
     * are clamped to 0, which disables the cooldown.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         // 30 seconds cooldown
     *         command.setCooldown(600);
     *         command.save();
     *     }
     * }
     * }</pre>
     *
     * @param ticks cooldown in ticks, 0 disables it
     */
    void setCooldown(int ticks);

    /**
     * Persists server settings and synchronizes the custom command tree.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         command.setCooldown(200);
     *         c.send("Saved: " + command.save());
     *     }
     * }
     * }</pre>
     *
     * @return whether the changes were saved
     */
    boolean save();
}
