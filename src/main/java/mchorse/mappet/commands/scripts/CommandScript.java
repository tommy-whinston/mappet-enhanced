package mchorse.mappet.commands.scripts;

import mchorse.mappet.commands.MappetSubCommandBase;
import net.minecraft.server.command.ServerCommandSource;

public class CommandScript extends MappetSubCommandBase
{
    public CommandScript()
    {
        this("script");
    }

    protected CommandScript(String command)
    {
        this.add(new CommandScriptExec(command));
        this.add(new CommandScriptServer("server", "script server"));
        this.add(new CommandScriptClient("client", "script client"));
    }

    @Override
    public String getName()
    {
        return "script";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.script.help";
    }
}