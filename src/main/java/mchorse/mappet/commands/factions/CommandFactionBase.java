package mchorse.mappet.commands.factions;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.factions.Faction;
import mchorse.mappet.commands.MappetCommandBase;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.List;
import java.util.stream.Collectors;

public abstract class CommandFactionBase extends MappetCommandBase
{
    protected Faction getFaction(String id) throws CommandException
    {
        Faction event = Mappet.factions.load(id);

        if (event == null)
        {
            throw new CommandException("faction.missing", id);
        }

        return event;
    }

    @Override
    public int getRequiredArgs()
    {
        return 3;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ServerCommandSource sender, String[] args)
    {
        if (args.length == 1)
        {
            List<String> list = server.getPlayerManager().getPlayerList().stream().map(player -> player.getName().getString()).collect(Collectors.toList());

            return getListOfStringsMatchingLastWord(args, list);
        }

        if (args.length == 2)
        {
            try
            {
                return getListOfStringsMatchingLastWord(args, Mappet.factions.getKeys());
            }
            catch (Exception e)
            {
            }
        }

        return super.getTabCompletions(server, sender, args);
    }
}