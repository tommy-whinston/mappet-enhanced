package mchorse.mappet.compat;

import mchorse.mclib.commands.McCommandBase;
import mchorse.mclib.commands.utils.CommandException;
import mchorse.mclib.commands.utils.EntitySelectorUtils;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;

/** Compatibility facade for the parsing and selector helpers removed after 1.12. */
public final class CommandBase
{
    private CommandBase() {}

    public static boolean parseBoolean(String value) throws CommandException
    {
        return McCommandBase.parseBoolean(value);
    }

    public static int parseInt(String value) throws CommandException
    {
        return McCommandBase.parseInt(value);
    }

    public static int parseInt(String value, int min, int max) throws CommandException
    {
        return McCommandBase.parseInt(value, min, max);
    }

    public static double parseDouble(String value) throws CommandException
    {
        return McCommandBase.parseDouble(value);
    }

    public static double parseDouble(double base, String value, boolean center) throws CommandException
    {
        return McCommandBase.parseDouble(base, value, center);
    }

    public static Entity getEntity(MinecraftServer server, Object sender, String target)
    {
        return EntitySelectorUtils.getEntity(source(server, sender), target);
    }

    public static ServerPlayerEntity getPlayer(MinecraftServer server, Object sender, String target)
    {
        return EntitySelectorUtils.getPlayer(source(server, sender), target);
    }

    public static List<ServerPlayerEntity> getPlayers(MinecraftServer server, Object sender, String target)
    {
        List<ServerPlayerEntity> players = new ArrayList<>();

        for (Entity entity : EntitySelectorUtils.getEntities(source(server, sender), target))
        {
            if (entity instanceof ServerPlayerEntity player)
            {
                players.add(player);
            }
        }

        return players;
    }

    private static ServerCommandSource source(MinecraftServer server, Object sender)
    {
        return sender instanceof ServerCommandSource source ? source : server.getCommandSource();
    }
}
