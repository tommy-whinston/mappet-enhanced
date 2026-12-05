package mchorse.mappet.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import mchorse.mappet.Mappet;
import mchorse.mclib.commands.McCommandBase;
import mchorse.mclib.commands.utils.L10n;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.entity.Entity;
import net.minecraft.command.EntitySelectorReader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

public abstract class MappetCommandBase extends McCommandBase
{
    public static ServerPlayerEntity getPlayer(MinecraftServer server, ServerCommandSource source, String selector) throws CommandException
    {
        if (selector.startsWith("@"))
        {
            try
            {
                return new EntitySelectorReader(new StringReader(selector), true).read().getPlayer(source);
            }
            catch (CommandSyntaxException e)
            {
                throw new CommandException("commands.generic.player.notFound", selector);
            }
        }

        ServerPlayerEntity player = server.getPlayerManager().getPlayer(selector);

        if (player == null)
        {
            try { player = server.getPlayerManager().getPlayer(UUID.fromString(selector)); }
            catch (IllegalArgumentException ignored) {}
        }

        if (player == null)
        {
            throw new CommandException("commands.generic.player.notFound", selector);
        }

        return player;
    }

    public static List<ServerPlayerEntity> getPlayers(MinecraftServer server, ServerCommandSource source, String selector) throws CommandException
    {
        if (selector.startsWith("@"))
        {
            try
            {
                return new EntitySelectorReader(new StringReader(selector), true).read().getPlayers(source);
            }
            catch (CommandSyntaxException e)
            {
                throw new CommandException("commands.generic.player.notFound", selector);
            }
        }

        ServerPlayerEntity player = server.getPlayerManager().getPlayer(selector);

        if (player == null)
        {
            try { player = server.getPlayerManager().getPlayer(UUID.fromString(selector)); }
            catch (IllegalArgumentException ignored) {}
        }

        if (player == null)
        {
            throw new CommandException("commands.generic.player.notFound", selector);
        }

        return Collections.singletonList(player);
    }

    public static Entity getEntity(MinecraftServer server, ServerCommandSource source, String selector) throws CommandException
    {
        if (selector.startsWith("@"))
        {
            try
            {
                return new EntitySelectorReader(new StringReader(selector), true).read().getEntity(source);
            }
            catch (CommandSyntaxException e)
            {
                throw new CommandException("commands.generic.entity.notFound", selector);
            }
        }

        ServerPlayerEntity player = server.getPlayerManager().getPlayer(selector);
        if (player != null) return player;

        for (net.minecraft.server.world.ServerWorld world : server.getWorlds())
        {
            for (Entity entity : world.iterateEntities())
            {
                if (selector.equals(entity.getUuidAsString()) || selector.equals(entity.getName().getString())) return entity;
            }
        }

        throw new CommandException("commands.generic.entity.notFound", selector);
    }

    public static <T extends Entity> T getEntity(MinecraftServer server, ServerCommandSource source, String selector, Class<T> type) throws CommandException
    {
        Entity entity = getEntity(server, source, selector);
        if (!type.isInstance(entity)) throw new CommandException("commands.generic.entity.invalidType", selector);
        return type.cast(entity);
    }

    @Override
    public L10n getL10n()
    {
        return Mappet.l10n;
    }
}
