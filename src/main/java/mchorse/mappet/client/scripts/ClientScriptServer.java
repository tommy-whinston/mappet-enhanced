package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptServer;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketClientData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

public class ClientScriptServer implements IScriptServer
{
    private final MinecraftClient client;

    public ClientScriptServer(MinecraftClient client)
    {
        this.client = client;
    }

    @Override
    public String getAddress()
    {
        ServerInfo info = this.client.getCurrentServerEntry();

        if (info != null && !info.address.isEmpty())
        {
            return info.address;
        }

        if (this.client.getNetworkHandler() != null)
        {
            return this.client.getNetworkHandler().getConnection().getAddress().toString();
        }

        return "";
    }

    @Override
    public String getName()
    {
        ServerInfo info = this.client.getCurrentServerEntry();

        return info == null ? "Singleplayer" : info.name;
    }

    @Override
    public String getVersion()
    {
        ServerInfo info = this.client.getCurrentServerEntry();

        if (info != null && info.version != null)
        {
            return info.version.getString();
        }

        return this.client.getGameVersion();
    }

    @Override
    public int getPlayerCount()
    {
        if (this.client.getNetworkHandler() == null)
        {
            return this.client.isInSingleplayer() ? 1 : 0;
        }

        return this.client.getNetworkHandler().getPlayerList().size();
    }

    @Override
    public int getMaxPlayers()
    {
        ServerInfo info = this.client.getCurrentServerEntry();

        return info != null && info.players != null ? info.players.max() : 0;
    }

    @Override
    public void sendToServer(INBTCompound data)
    {
        Dispatcher.sendToServer(new PacketClientData(data == null ? null : data.getNbtCompound()));
    }

    @Override
    public boolean isSingleplayer()
    {
        return this.client.isInSingleplayer();
    }
}
