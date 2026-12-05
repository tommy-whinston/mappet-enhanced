package mchorse.mappet.commands.scripts;

import net.minecraft.server.command.ServerCommandSource;

public class CommandScriptServer extends CommandScript
{
    public CommandScriptServer()
    {
        super("script_server");
    }

    @Override
    public String getName()
    {
        return "script_server";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.script_server.help";
    }
}
