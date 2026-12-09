package mchorse.mappet.commands.scripts;

import mchorse.mappet.commands.MappetSubCommandBase;
import net.minecraft.server.command.ServerCommandSource;

public class CommandScriptClient extends MappetSubCommandBase
{
    private final String command;

    public CommandScriptClient()
    {
        this("script_client");
    }

    public CommandScriptClient(String command)
    {
        this(command, command);
    }

    public CommandScriptClient(String command, String syntaxCommand)
    {
        this.command = command;

        this.add(new CommandScriptClientEval(syntaxCommand));
        this.add(new CommandScriptClientExec(syntaxCommand));
    }

    @Override
    public String getName()
    {
        return this.command;
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.script_client.help";
    }
}
