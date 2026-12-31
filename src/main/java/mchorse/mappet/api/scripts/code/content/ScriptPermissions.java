package mchorse.mappet.api.scripts.code.content;

import com.mojang.authlib.GameProfile;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.user.content.IScriptPermissions;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.OperatorEntry;
import net.minecraft.server.OperatorList;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Operator/permission helpers shared by script factories and player hooks.
 */
public class ScriptPermissions implements IScriptPermissions
{
    private static int level(ServerPlayerEntity player)
    {
        if (player == null)
        {
            return 0;
        }

        ServerCommandSource source = player.getCommandSource();

        for (int level = 4; level >= 0; level--)
        {
            if (source.hasPermissionLevel(level))
            {
                return level;
            }
        }

        return 0;
    }

    @Override
    public boolean isOp(IScriptEntity entity)
    {
        return this.getPermissionLevel(entity) > 0;
    }

    @Override
    public int getPermissionLevel(IScriptEntity entity)
    {
        if (entity != null && entity.getMinecraftEntity() instanceof ServerPlayerEntity player)
        {
            return level(player);
        }

        return 0;
    }

    @Override
    public boolean hasPermissionLevel(IScriptEntity entity, int level)
    {
        return this.getPermissionLevel(entity) >= Math.max(0, Math.min(4, level));
    }

    @Override
    public boolean isPlayerOp(String username)
    {
        if (Mappet.server == null || username == null || username.isEmpty())
        {
            return false;
        }

        ServerPlayerEntity online = Mappet.server.getPlayerManager().getPlayer(username);

        if (online != null)
        {
            return level(online) > 0;
        }

        for (String name : Mappet.server.getPlayerManager().getOpList().getNames())
        {
            if (username.equalsIgnoreCase(name))
            {
                return true;
            }
        }

        return false;
    }

    @Override
    public int getPlayerPermissionLevel(String username)
    {
        if (Mappet.server == null || username == null)
        {
            return 0;
        }

        ServerPlayerEntity online = Mappet.server.getPlayerManager().getPlayer(username);

        if (online != null)
        {
            return level(online);
        }

        return this.isPlayerOp(username) ? 4 : 0;
    }

    @Override
    public boolean setOp(String username, boolean op)
    {
        return this.setPermissionLevel(username, op ? 4 : 0);
    }

    @Override
    public boolean setPermissionLevel(String username, int level)
    {
        MinecraftServer server = Mappet.server;

        if (server == null || username == null || username.trim().isEmpty())
        {
            return false;
        }

        String name = username.trim();
        int permissionLevel = Math.max(0, Math.min(4, level));
        ServerPlayerEntity online = server.getPlayerManager().getPlayer(name);
        GameProfile profile;

        if (online != null)
        {
            profile = online.getGameProfile();
        }
        else
        {
            profile = server.getUserCache() == null ? null
                : server.getUserCache().findByName(name).orElse(null);

            if (profile == null)
            {
                profile = new GameProfile(UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)), name);
            }
        }

        OperatorList operators = server.getPlayerManager().getOpList();

        operators.remove(profile);

        if (permissionLevel > 0)
        {
            operators.add(new OperatorEntry(profile, permissionLevel, false));
        }

        try
        {
            operators.save();
        }
        catch (IOException e)
        {
            Mappet.LOGGER.warn("Failed to save operator list: {}", e.toString());

            return false;
        }

        if (online != null)
        {
            server.getCommandManager().sendCommandTree(online);
        }

        return true;
    }

    @Override
    public int executeCommand(String command)
    {
        if (Mappet.server == null || command == null)
        {
            return 0;
        }

        String value = command.startsWith("/") ? command.substring(1) : command;

        return Mappet.server.getCommandManager().executeWithPrefix(Mappet.server.getCommandSource(), value);
    }
}
