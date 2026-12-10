package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptClient;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.api.scripts.code.mappet.MappetStates;
import mchorse.mappet.api.scripts.code.mappet.MappetUIContext;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.ui.UIContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.nbt.NbtCompound;

public class ClientScriptClient implements IScriptClient
{
    private final ClientScriptEvent event;

    public ClientScriptClient(ClientScriptEvent event)
    {
        this.event = event;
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
    public String getServerAddress()
    {
        MinecraftClient client = this.event.getMinecraft();
        ServerInfo info = client.getCurrentServerEntry();

        return info == null ? "" : info.address;
    }

    @Override
    public boolean isSingleplayer()
    {
        return this.event.getMinecraft().isInSingleplayer();
    }

    @Override
    public int getPlayerCount()
    {
        MinecraftClient client = this.event.getMinecraft();

        return client.getNetworkHandler() == null ? 0 : client.getNetworkHandler().getPlayerList().size();
    }

    @Override
    public IMappetStates getStates()
    {
        return new MappetStates(ClientScriptManager.get().getStates());
    }

    public IMappetUIContext getUIContext()
    {
        UIContext context = this.event.getUIContextInternal();

        return context == null ? null : new MappetUIContext(context);
    }

    public void openUI(IMappetUIBuilder builder)
    {
        ClientUI.open(this.event.getMinecraft().player, builder, this.event.getScript(), this.event.getFunction());
    }

    public void closeUI()
    {
        ClientUI.close();
    }

    @Override
    public void executeScript(String scriptName)
    {
        this.executeScript(scriptName, "main");
    }

    @Override
    public void executeScript(String scriptName, String function)
    {
        this.executeScript(scriptName, function, null);
    }

    @Override
    public void executeScript(String scriptName, String function, INBTCompound data)
    {
        if (scriptName == null || scriptName.isEmpty())
        {
            return;
        }

        String targetFunction = function == null || function.isEmpty() ? "main" : function;
        NbtCompound eventData = data == null ? new NbtCompound() : data.getNbtCompound().copy();
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player != null && !eventData.contains("_subject"))
        {
            eventData.putString("_subject", client.player.getUuidAsString());
        }

        client.execute(() -> ClientScriptManager.get().execute(scriptName, targetFunction, eventData));
    }
}
