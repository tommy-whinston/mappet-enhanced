package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptClient;
import mchorse.mappet.api.scripts.client.user.IScriptPlayer;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.api.scripts.code.mappet.MappetStates;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;

public class ClientScriptClient implements IScriptClient
{
    private final ClientScriptEvent event;

    public ClientScriptClient(ClientScriptEvent event)
    {
        this.event = event;
    }

    @Override
    public IScriptPlayer getPlayer()
    {
        return this.event.getPlayer();
    }

    @Override
    public IScriptWorld getWorld()
    {
        return this.event.getWorld();
    }

    @Override
    public MinecraftClient getMinecraft()
    {
        return this.event.getMinecraft();
    }

    @Override
    public int getPing()
    {
        MinecraftClient client = this.event.getMinecraft();

        if (client.player == null || client.getNetworkHandler() == null)
        {
            return 0;
        }

        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());

        if (entry != null)
        {
            return entry.getLatency();
        }

        ServerInfo info = client.getCurrentServerEntry();

        return info == null ? 0 : (int) info.ping;
    }

    @Override
    public IMappetStates getStates()
    {
        return new MappetStates(ClientScriptManager.get().getStates());
    }

    @Override
    public void sendToServer(Object data)
    {
        this.event.sendToServer(data);
    }

    @Override
    public void sendToServer(String channel, Object data)
    {
        this.event.sendToServer(channel, data);
    }
}
