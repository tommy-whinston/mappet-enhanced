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
        this.add(new CommandScriptEval(command));
        this.add(new CommandScriptExec(command));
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