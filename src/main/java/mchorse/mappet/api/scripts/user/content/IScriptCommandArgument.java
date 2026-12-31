package mchorse.mappet.api.scripts.user.content;

import java.util.List;

/**
 * Script wrapper around one argument of a custom chat command.
 *
 * <p>Obtained from a custom command created with
 * {@code mappet.createCustomCommand(name)} or loaded with
 * {@code mappet.getCustomCommand(name)}, by calling
 * {@code command.addArgument(name, type)} or reading
 * {@code command.getArguments()}. Remember to call
 * {@code mappet.applyCustomCommands()} after editing arguments.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var command = mappet.createCustomCommand("heal");
 *     var target = command.addArgument("target", "player");
 *     var amount = command.addArgument("amount", "word");
 *
 *     target.setOptional(true);
 *     target.setDefaultValue("self");
 *
 *     amount.setType("integer");
 *     amount.setOptional(true);
 *     amount.setDefaultValue("4");
 *
 *     mappet.applyCustomCommands();
 *
 *     c.send("Command argument: " + target.getName() + " (" + target.getType() + "), default: " + target.getDefaultValue());
 *     c.send("Amount argument: " + amount.getName() + " (" + amount.getType() + "), default: " + amount.getDefaultValue());
 * }
 * }</pre>
 */
public interface IScriptCommandArgument
{
    /**
     * Get the argument name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.createCustomCommand("heal");
     *     var arg = command.addArgument("target", "player");
     *
     *     c.send("Argument name: " + arg.getName());
     * }
     * }</pre>
     *
     * @return argument name
     */
    String getName();

    /**
     * Set the argument name. Passing {@code null} stores an empty string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null && !command.getArguments().isEmpty())
     *     {
     *         var arg = command.getArguments().get(0);
     *
     *         arg.setName("who");
     *         mappet.applyCustomCommands();
     *     }
     * }
     * }</pre>
     *
     * @param name new argument name
     */
    void setName(String name);

    /**
     * Get the normalized argument type, for example {@code "word"},
     * {@code "string"}, {@code "integer"}, {@code "number"}, {@code "boolean"},
     * {@code "player"}, {@code "choices"}, {@code "entity"}, {@code "item"},
     * {@code "block"}, {@code "position"} or {@code "greedy"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.createCustomCommand("heal");
     *     var arg = command.addArgument("target", "player");
     *
     *     c.send("Argument type: " + arg.getType());
     * }
     * }</pre>
     *
     * @return normalized argument type
     */
    String getType();

    /**
     * Set the argument type (case-insensitive, normalized to a registered type
     * name; unknown types fall back to {@code "word"}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.createCustomCommand("heal");
     *     var arg = command.addArgument("amount", "word");
     *
     *     arg.setType("integer");
     *     c.send("Argument type: " + arg.getType());
     * }
     * }</pre>
     *
     * @param type argument type name
     */
    void setType(String type);

    /**
     * Whether this argument is optional.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.createCustomCommand("heal");
     *     var arg = command.addArgument("target", "player");
     *
     *     c.send("Optional: " + arg.isOptional());
     * }
     * }</pre>
     *
     * @return whether the argument is optional
     */
    boolean isOptional();

    /**
     * Set whether this argument is optional.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.createCustomCommand("heal");
     *     var arg = command.addArgument("target", "player");
     *
     *     arg.setOptional(true);
     *     arg.setDefaultValue("self");
     * }
     * }</pre>
     *
     * @param optional whether the argument is optional
     */
    void setOptional(boolean optional);

    /**
     * Get the list of choices for this argument, used with the
     * {@code "choices"} type. Returns an empty list when no choices are set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.createCustomCommand("time");
     *     var arg = command.addArgument("preset", "choices");
     *
     *     arg.setChoices(["day", "noon", "night"]);
     *
     *     for each (var choice in arg.getChoices())
     *     {
     *         c.send("Choice: " + choice);
     *     }
     * }
     * }</pre>
     *
     * @return list of choices
     */
    List<String> getChoices();

    /**
     * Set the list of choices for this argument, used with the
     * {@code "choices"} type. The choices are stored as a comma-separated
     * string; {@code null} or an empty list clears all choices.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.createCustomCommand("time");
     *     var arg = command.addArgument("preset", "choices");
     *
     *     arg.setChoices(["day", "noon", "night"]);
     *     c.send("Choices: " + arg.getChoices());
     * }
     * }</pre>
     *
     * @param choices list of choices, or {@code null} to clear them
     */
    void setChoices(List<String> choices);

    /**
     * Get the default value used when this optional argument is omitted.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.createCustomCommand("heal");
     *     var arg = command.addArgument("target", "player");
     *
     *     arg.setOptional(true);
     *     arg.setDefaultValue("self");
     *     c.send("Default target: " + arg.getDefaultValue());
     * }
     * }</pre>
     *
     * @return default value, or an empty string when not set
     */
    String getDefaultValue();

    /**
     * Set the default value used when this optional argument is omitted.
     * Passing {@code null} stores an empty string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.createCustomCommand("heal");
     *     var arg = command.addArgument("target", "player");
     *
     *     arg.setOptional(true);
     *     arg.setDefaultValue("self");
     *     c.send("Default target: " + arg.getDefaultValue());
     * }
     * }</pre>
     *
     * @param defaultValue default value for the argument
     */
    void setDefaultValue(String defaultValue);
}
