package mchorse.mappet.api.scripts.user.content;

import java.util.List;

/**
 * Script manager for user-defined server commands.
 */
public interface IScriptCommandManager
{
    List<IScriptCustomCommand> getAll();

    /** Finds a command by its main label or alias. */
    IScriptCustomCommand get(String label);

    /** Creates a new command with the given main name, or returns null when it already exists. */
    IScriptCustomCommand create(String name);

    /** Removes a command by its main name or alias. */
    boolean remove(String name);

    /** Persists settings, rebuilds the Brigadier tree and syncs operators. */
    void apply();

    /** Built-in and registered command argument type names. */
    List<String> getArgumentTypes();
}
