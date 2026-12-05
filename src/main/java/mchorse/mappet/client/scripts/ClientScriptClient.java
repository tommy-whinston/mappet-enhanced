package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptClient;
import mchorse.mappet.api.scripts.client.user.IScriptPlayer;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.client.MinecraftClient;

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
    public void sendToServer(INBTCompound data)
    {
        this.event.sendToServer(data);
    }
}
