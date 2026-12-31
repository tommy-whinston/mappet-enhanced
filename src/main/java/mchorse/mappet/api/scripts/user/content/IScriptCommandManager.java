package mchorse.mappet.api.scripts.user.content;

import java.util.List;

/**
 * Script manager for user-defined server commands.
 *
 * <p>Obtained with {@code mappet.getCommands()} or
 * {@code c.getServer().getCommands()}. It lists, creates and removes custom
 * commands, and requires calling {@link #apply()} after changes to persist them
 * and rebuild the command tree.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var manager = mappet.getCommands();
 *     var command = manager.create("spawnvote");
 *
 *     if (command !== null)
 *     {
 *         command.setAliases("sv");
 *         command.setPermissionLevel(0);
 *         command.setCooldown(600);
 *         manager.apply();
 *     }
 *
 *     var found = manager.get("spawnvote");
 *
 *     if (found !== null)
 *     {
 *         c.send("Command /" + found.getName() + " usage: " + found.getUsage());
 *     }
 *
 *     c.send("Argument types: " + manager.getArgumentTypes().size());
 * }
 * }</pre>
 */
public interface IScriptCommandManager
{
    /**
     * Get script wrappers for all user-defined commands configured on the
     * server.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var commands = mappet.getCommands().getAll();
     *
     *     for each (var command in commands)
     *     {
     *         c.send("Command: /" + command.getName());
     *     }
     * }
     * }</pre>
     *
     * @return list of all custom commands
     */
    List<IScriptCustomCommand> getAll();

    /**
     * Finds a command by its main label or alias.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCommands().get("heal");
     *
     *     if (command !== null)
     *     {
     *         c.send("Usage: " + command.getUsage());
     *     }
     * }
     * }</pre>
     *
     * @param label command main name or alias
     * @return matching command wrapper, or {@code null} when not found
     */
    IScriptCustomCommand get(String label);

    /**
     * Creates a new command with the given main name, or returns null when it
     * already exists. Call {@link #apply()} afterwards to save settings and
     * rebuild the command tree.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCommands().create("spawnvote");
     *
     *     if (command !== null)
     *     {
     *         command.setPermissionLevel(0);
     *         command.setCooldown(600);
     *         mappet.getCommands().apply();
     *     }
     * }
     * }</pre>
     *
     * @param name main command name
     * @return created command wrapper, or {@code null} if the name is invalid
     *         or already in use
     */
    IScriptCustomCommand create(String name);

    /**
     * Removes a command by its main name or alias. Call {@link #apply()}
     * afterwards to save settings and rebuild the command tree.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (mappet.getCommands().remove("spawnvote"))
     *     {
     *         mappet.getCommands().apply();
     *         c.send("Command removed");
     *     }
     * }
     * }</pre>
     *
     * @param name main command name or alias
     * @return whether the command existed and was removed
     */
    boolean remove(String name);

    /**
     * Persists settings, rebuilds the Brigadier tree and syncs operators.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCommands().get("spawnvote");
     *
     *     if (command !== null)
     *     {
     *         command.setCooldown(1200);
     *         mappet.getCommands().apply();
     *     }
     * }
     * }</pre>
     */
    void apply();

    /**
     * Built-in and registered command argument type names.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var types = mappet.getCommands().getArgumentTypes();
     *
     *     for each (var type in types)
     *     {
     *         c.send("Argument type: " + type);
     *     }
     * }
     * }</pre>
     *
     * @return list of available argument type names
     */
    List<String> getArgumentTypes();
}
