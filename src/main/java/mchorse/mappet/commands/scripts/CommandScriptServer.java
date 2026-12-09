package mchorse.mappet.commands.scripts;

import mchorse.mappet.commands.MappetSubCommandBase;
import net.minecraft.server.command.ServerCommandSource;

public class CommandScriptServer extends MappetSubCommandBase
{
    private final String command;

    public CommandScriptServer()
    {
        this("script_server");
    }

    public CommandScriptServer(String command)
    {
        this(command, command);
    }

    public CommandScriptServer(String command, String syntaxCommand)
    {
        this.command = command;

        this.add(new CommandScriptExec(syntaxCommand));
    }

    @Override
    public String getName()
    {
        return this.command;
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.script_server.help";
    }
}
