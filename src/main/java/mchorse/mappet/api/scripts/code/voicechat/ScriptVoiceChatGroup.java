package mchorse.mappet.api.scripts.code.voicechat;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.entities.ScriptPlayer;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.voicechat.IScriptVoiceChatGroup;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.compat.voicechat.VoicechatGroupData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ScriptVoiceChatGroup implements IScriptVoiceChatGroup
{
    private final VoicechatGroupData data;

    public ScriptVoiceChatGroup(VoicechatGroupData data)
    {
        this.data = data;
    }

    public VoicechatGroupData getData()
    {
        return this.data;
    }

    @Override
    public String getId()
    {
        return this.data.getIdString();
    }

    @Override
    public String getName()
    {
        return this.data.name() == null ? "" : this.data.name();
    }

    @Override
    public String getType()
    {
        return this.data.type() == null ? "normal" : this.data.type();
    }

    @Override
    public boolean hasPassword()
    {
        return this.data.hasPassword();
    }

    @Override
    public boolean isPersistent()
    {
        return this.data.persistent();
    }

    @Override
    public boolean isHidden()
    {
        return this.data.hidden();
    }

    @Override
    public List<IScriptPlayer> getPlayers()
    {
        List<IScriptPlayer> players = new ArrayList<IScriptPlayer>();
        MinecraftServer server = Mappet.server;

        if (server == null || this.data.id() == null)
        {
            return players;
        }

        for (UUID uuid : VoicechatCompat.getServerGroupMembers(this.data.id()))
        {
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);

            if (player != null)
            {
                players.add(new ScriptPlayer(player));
            }
        }

        return players;
    }

    @Override
    public boolean join(IScriptPlayer player)
    {
        if (player == null || player.getMinecraftPlayer() == null || this.data.id() == null)
        {
            return false;
        }

        return VoicechatCompat.joinServerGroup(player.getMinecraftPlayer().getUuid(), this.data.id());
    }

    @Override
    public boolean leave(IScriptPlayer player)
    {
        if (player == null || player.getMinecraftPlayer() == null || this.data.id() == null)
        {
            return false;
        }

        UUID uuid = player.getMinecraftPlayer().getUuid();
        VoicechatGroupData current = VoicechatCompat.getServerPlayerGroup(uuid);

        if (current == null || !this.data.id().equals(current.id()))
        {
            return false;
        }

        return VoicechatCompat.leaveServerGroup(uuid);
    }

    @Override
    public boolean remove()
    {
        return this.data.id() != null && VoicechatCompat.removeServerGroup(this.data.id());
    }
}
