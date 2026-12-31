package mchorse.mappet.api.scripts.code.voicechat;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.entities.ScriptPlayer;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.voicechat.IScriptVoiceChatGroup;
import mchorse.mappet.api.scripts.user.voicechat.IScriptVoiceChatPlayer;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.compat.voicechat.VoicechatGroupData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.UUID;

public class ScriptVoiceChatPlayer implements IScriptVoiceChatPlayer
{
    private final UUID uuid;

    public ScriptVoiceChatPlayer(UUID uuid)
    {
        this.uuid = uuid;
    }

    @Override
    public IScriptPlayer getPlayer()
    {
        MinecraftServer server = Mappet.server;

        if (server == null || this.uuid == null)
        {
            return null;
        }

        ServerPlayerEntity player = server.getPlayerManager().getPlayer(this.uuid);

        return player == null ? null : new ScriptPlayer(player);
    }

    @Override
    public boolean isAvailable()
    {
        return VoicechatCompat.isServerAvailable();
    }

    @Override
    public boolean isConnected()
    {
        return VoicechatCompat.isServerConnected(this.uuid);
    }

    @Override
    public boolean isInstalled()
    {
        return VoicechatCompat.isServerInstalled(this.uuid);
    }

    @Override
    public boolean isDisabled()
    {
        return VoicechatCompat.isServerDisabled(this.uuid);
    }

    @Override
    public boolean isTalking()
    {
        return VoicechatCompat.isServerTalking(this.uuid);
    }

    @Override
    public boolean isWhispering()
    {
        return VoicechatCompat.isServerWhispering(this.uuid);
    }

    @Override
    public boolean isDisconnected()
    {
        return VoicechatCompat.isServerDisconnected(this.uuid);
    }

    @Override
    public boolean isMuted()
    {
        return VoicechatCompat.isServerMuted(this.uuid);
    }

    @Override
    public void setMute(boolean muted)
    {
        VoicechatCompat.setServerMuted(this.uuid, muted);
    }

    @Override
    public boolean isInGroup()
    {
        return VoicechatCompat.isServerInGroup(this.uuid);
    }

    @Override
    public IScriptVoiceChatGroup getGroup()
    {
        VoicechatGroupData data = VoicechatCompat.getServerPlayerGroup(this.uuid);

        return data == null ? null : new ScriptVoiceChatGroup(data);
    }

    @Override
    public boolean joinGroup(IScriptVoiceChatGroup group)
    {
        if (group == null)
        {
            return false;
        }

        return this.joinGroup(group.getId());
    }

    @Override
    public boolean joinGroup(String groupId)
    {
        UUID id = parseUuid(groupId);

        return id != null && VoicechatCompat.joinServerGroup(this.uuid, id);
    }

    @Override
    public void leaveGroup()
    {
        VoicechatCompat.leaveServerGroup(this.uuid);
    }

    @Override
    public double getVoiceDistance()
    {
        return VoicechatCompat.getServerVoiceDistance(this.uuid);
    }

    @Override
    public void setVoiceDistance(double distance)
    {
        VoicechatCompat.setServerVoiceDistance(this.uuid, distance);
    }

    @Override
    public void resetVoiceDistance()
    {
        VoicechatCompat.resetServerVoiceDistance(this.uuid);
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
