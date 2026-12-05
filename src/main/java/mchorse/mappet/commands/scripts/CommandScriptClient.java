package mchorse.mappet.commands.scripts;

import mchorse.mappet.commands.MappetSubCommandBase;
import net.minecraft.server.command.ServerCommandSource;

public class CommandScriptClient extends MappetSubCommandBase
{
    public CommandScriptClient()
    {
        this.add(new CommandScriptClientEval());
        this.add(new CommandScriptClientExec());
    }

    @Override
    public String getName()
    {
        return "script_client";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.script_client.help";
    }
}
