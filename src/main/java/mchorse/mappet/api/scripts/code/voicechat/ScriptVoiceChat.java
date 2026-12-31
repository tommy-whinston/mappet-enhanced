package mchorse.mappet.api.scripts.code.voicechat;

import mchorse.mappet.api.scripts.code.ScriptFactory;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.voicechat.IScriptVoiceChat;
import mchorse.mappet.api.scripts.user.voicechat.IScriptVoiceChatGroup;
import mchorse.mappet.api.scripts.user.voicechat.IScriptVoiceChatPlayer;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.compat.voicechat.VoicechatGroupData;
import mchorse.mappet.Mappet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ScriptVoiceChat implements IScriptVoiceChat
{
    @Override
    public boolean isAvailable()
    {
        return VoicechatCompat.isServerAvailable();
    }

    @Override
    public IScriptVoiceChatPlayer getPlayer(IScriptPlayer player)
    {
        return player == null ? null : player.getVoiceChat();
    }

    @Override
    public List<IScriptVoiceChatPlayer> getPlayers()
    {
        List<IScriptVoiceChatPlayer> players = new ArrayList<IScriptVoiceChatPlayer>();
        MinecraftServer server = Mappet.server;

        if (!this.isAvailable() || server == null)
        {
            return players;
        }

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList())
        {
            players.add(new ScriptVoiceChatPlayer(player.getUuid()));
        }

        return players;
    }

    @Override
    public List<IScriptVoiceChatPlayer> getTalkingPlayers()
    {
        List<IScriptVoiceChatPlayer> players = new ArrayList<IScriptVoiceChatPlayer>();
        MinecraftServer server = Mappet.server;

        if (!this.isAvailable() || server == null)
        {
            return players;
        }

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList())
        {
            if (VoicechatCompat.isServerTalking(player.getUuid()))
            {
                players.add(new ScriptVoiceChatPlayer(player.getUuid()));
            }
        }

        return players;
    }

    @Override
    public List<IScriptVoiceChatGroup> getGroups()
    {
        List<IScriptVoiceChatGroup> groups = new ArrayList<IScriptVoiceChatGroup>();

        for (VoicechatGroupData data : VoicechatCompat.getServerGroups())
        {
            groups.add(new ScriptVoiceChatGroup(data));
        }

        return groups;
    }

    @Override
    public IScriptVoiceChatGroup getGroup(String id)
    {
        UUID groupId = parseUuid(id);

        if (groupId == null)
        {
            return null;
        }

        VoicechatGroupData data = VoicechatCompat.getServerGroup(groupId);

        return data == null ? null : new ScriptVoiceChatGroup(data);
    }

    @Override
    public IScriptVoiceChatGroup getGroupByName(String name)
    {
        if (name == null || name.isEmpty() || !this.isAvailable())
        {
            return null;
        }

        for (VoicechatGroupData data : VoicechatCompat.getServerGroups())
        {
            if (data.name() != null && data.name().equalsIgnoreCase(name))
            {
                return new ScriptVoiceChatGroup(data);
            }
        }

        return null;
    }

    @Override
    public IScriptVoiceChatGroup createGroup(String name)
    {
        return this.createGroup(name, null);
    }

    @Override
    public IScriptVoiceChatGroup createGroup(String name, Object options)
    {
        if (name == null || name.trim().isEmpty())
        {
            return null;
        }

        String password = null;
        boolean persistent = false;
        boolean hidden = false;
        String type = "normal";
        UUID id = null;
        NbtCompound tag = options == null ? null : ScriptFactory.toNbtCompound(options);

        if (tag != null)
        {
            if (tag.contains("password", NbtElement.STRING_TYPE))
            {
                String value = tag.getString("password");

                if (!value.isEmpty())
                {
                    password = value;
                }
            }

            persistent = tag.getBoolean("persistent");
            hidden = tag.getBoolean("hidden");

            if (tag.contains("type", NbtElement.STRING_TYPE))
            {
                String value = tag.getString("type");

                if (!value.isEmpty())
                {
                    type = value;
                }
            }

            if (tag.contains("id", NbtElement.STRING_TYPE))
            {
                String value = tag.getString("id");

                if (!value.isEmpty())
                {
                    id = parseUuid(value);

                    if (id == null)
                    {
                        return null;
                    }
                }
            }
        }

        VoicechatGroupData data = VoicechatCompat.createServerGroup(name, password, persistent, hidden, type, id);

        return data == null ? null : new ScriptVoiceChatGroup(data);
    }

    @Override
    public boolean removeGroup(String id)
    {
        UUID groupId = parseUuid(id);

        return groupId != null && VoicechatCompat.removeServerGroup(groupId);
    }

    private static UUID parseUuid(String value)
    {
        if (value == null || value.isEmpty())
        {
            return null;
        }

        try
        {
            return UUID.fromString(value);
        }
        catch (IllegalArgumentException e)
        {
            return null;
        }
    }
}
