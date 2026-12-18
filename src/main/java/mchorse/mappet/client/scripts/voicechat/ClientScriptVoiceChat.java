package mchorse.mappet.client.scripts.voicechat;

import mchorse.mappet.api.scripts.client.user.IScriptEntity;
import mchorse.mappet.api.scripts.client.user.voicechat.IScriptClientVoiceChat;
import mchorse.mappet.api.scripts.client.user.voicechat.IScriptClientVoiceChatGroup;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.compat.voicechat.VoicechatGroupData;

import java.util.UUID;

public class ClientScriptVoiceChat implements IScriptClientVoiceChat
{
    @Override
    public boolean isAvailable()
    {
        return VoicechatCompat.isClientAvailable();
    }

    @Override
    public boolean isConnected()
    {
        return VoicechatCompat.isClientConnected();
    }

    @Override
    public boolean isDisabled()
    {
        return VoicechatCompat.isClientDisabled();
    }

    @Override
    public boolean isMuted()
    {
        return VoicechatCompat.isClientMuted();
    }

    @Override
    public boolean isTalking()
    {
        return VoicechatCompat.isClientTalking();
    }

    @Override
    public boolean isWhispering()
    {
        return VoicechatCompat.isClientWhispering();
    }

    @Override
    public boolean isPushToTalkKeyPressed()
    {
        return VoicechatCompat.isClientPushToTalkKeyPressed();
    }

    @Override
    public boolean isWhisperKeyPressed()
    {
        return VoicechatCompat.isClientWhisperKeyPressed();
    }

    @Override
    public boolean isInGroup()
    {
        return VoicechatCompat.getClientGroup() != null;
    }

    @Override
    public IScriptClientVoiceChatGroup getGroup()
    {
        VoicechatGroupData data = VoicechatCompat.getClientGroup();

        return data == null ? null : new ClientScriptVoiceChatGroup(data);
    }

    @Override
    public boolean isTalking(String uuid)
    {
        UUID id = parseUuid(uuid);

        return id != null && VoicechatCompat.isClientTalking(id);
    }

    @Override
    public boolean isTalking(IScriptEntity player)
    {
        return player != null && this.isTalking(player.getUniqueId());
    }

    @Override
    public boolean isWhispering(String uuid)
    {
        UUID id = parseUuid(uuid);

        return id != null && VoicechatCompat.isClientWhispering(id);
    }

    @Override
    public boolean isWhispering(IScriptEntity player)
    {
        return player != null && this.isWhispering(player.getUniqueId());
    }

    @Override
    public boolean isDisabled(String uuid)
    {
        UUID id = parseUuid(uuid);

        return id != null && VoicechatCompat.isClientDisabled(id);
    }

    @Override
    public boolean isDisabled(IScriptEntity player)
    {
        return player != null && this.isDisabled(player.getUniqueId());
    }

    @Override
    public boolean isDisconnected(String uuid)
    {
        UUID id = parseUuid(uuid);

        return id != null && VoicechatCompat.isClientDisconnected(id);
    }

    @Override
    public boolean isDisconnected(IScriptEntity player)
    {
        return player != null && this.isDisconnected(player.getUniqueId());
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
