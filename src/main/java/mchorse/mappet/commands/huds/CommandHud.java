package mchorse.mappet.commands.huds;

import mchorse.mappet.commands.MappetSubCommandBase;
import net.minecraft.server.command.ServerCommandSource;

public class CommandHud extends MappetSubCommandBase
{
    public CommandHud()
    {
        this.add(new CommandHudClose());
        this.add(new CommandHudMorph());
        this.add(new CommandHudSetup());
    }

    @Override
    public String getName()
    {
        return "hud";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.hud.help";
    }
}