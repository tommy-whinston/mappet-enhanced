package mchorse.mappet.commands.npc;

import mchorse.mappet.commands.MappetSubCommandBase;
import net.minecraft.server.command.ServerCommandSource;

public class CommandNpc extends MappetSubCommandBase
{
    public CommandNpc()
    {
        this.add(new CommandNpcDespawn());
        this.add(new CommandNpcEdit());
        this.add(new CommandNpcState());
        this.add(new CommandNpcSummon());
    }

    @Override
    public String getName()
    {
        return "npc";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.npc.help";
    }
}