package mchorse.mappet.commands;

import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.commands.data.CommandData;
import mchorse.mappet.commands.factions.CommandFaction;
import mchorse.mappet.commands.huds.CommandHud;
import mchorse.mappet.commands.morphs.CommandMorph;
import mchorse.mappet.commands.npc.CommandNpc;
import mchorse.mappet.commands.scripts.CommandScript;
import mchorse.mappet.commands.scripts.CommandScriptClient;
import mchorse.mappet.commands.scripts.CommandScriptServer;
import mchorse.mappet.commands.sounds.CommandCustomPlaySound;
import mchorse.mappet.commands.states.CommandState;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;

import java.util.List;
import java.util.stream.Collectors;

public class CommandMappet extends MappetSubCommandBase
{
    public static DataContext createContext(MinecraftServer server, ServerCommandSource sender, String argument) throws CommandException
    {
        if (argument.equals("~"))
        {
            return new DataContext(server);
        }

        /*
         * Vanilla's @s selector is resolved relative to the command source. The
         * legacy command helper only resolves player names and multi-entity
         * selectors, which made `/mp script exec @s ...` report entityNotFound
         * even when a player executed it. Handle the self selector explicitly.
         */
        if (argument.equals("@s"))
        {
            net.minecraft.entity.Entity entity = sender.getEntity();

            if (entity == null)
            {
                throw new CommandException("commands.generic.entity.notFound");
            }

            return new DataContext(entity);
        }

        return new DataContext(getEntity(server, sender, argument));
    }

    public static List<String> listOfPlayersAndServer(MinecraftServer server)
    {
        List<String> list = listOfPlayers(server);

        list.add("~");

        return list;
    }

    public static List<String> listOfPlayers(MinecraftServer server)
    {
        return server.getPlayerManager().getPlayerList().stream().map(player -> player.getName().getString()).collect(Collectors.toList());
    }

    public CommandMappet()
    {
        this.add(new CommandData());
        this.add(new CommandFaction());
        this.add(new CommandHud());
        this.add(new CommandMorph());
        this.add(new CommandNpc());
        this.add(new CommandScript());
        this.add(new CommandScriptServer());
        this.add(new CommandScriptClient());
        this.add(new CommandState());
        this.add(new CommandCustomPlaySound());
    }

    @Override
    public String getName()
    {
        return "mp";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.help";
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 2;
    }
}
