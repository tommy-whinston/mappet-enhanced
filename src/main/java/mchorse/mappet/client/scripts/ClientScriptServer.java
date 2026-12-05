package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptServer;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketClientData;
import net.minecraft.client.MinecraftClient;

public class ClientScriptServer implements IScriptServer
{
    private final MinecraftClient client;

    public ClientScriptServer(MinecraftClient client)
    {
        this.client = client;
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
