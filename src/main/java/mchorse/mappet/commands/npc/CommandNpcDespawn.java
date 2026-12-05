package mchorse.mappet.commands.npc;

import mchorse.mappet.entities.EntityNpc;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.MinecraftServer;

public class CommandNpcDespawn extends CommandNpcBase
{
    @Override
    public String getName()
    {
        return "despawn";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.npc.despawn";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}npc despawn{r} {7}<target>{r}";
    }

    @Override
    public int getRequiredArgs()
    {
        return 1;
    }
    public boolean isUsernameIndex(String[] args, int index)
    {
        return index == 0;
    }

    @Override
    public void executeCommand(MinecraftServer server, ServerCommandSource sender, String[] args) throws CommandException
    {
        getEntity(server, sender, args[0], EntityNpc.class).discard();
    }
}