package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptClient;
import mchorse.mappet.api.scripts.client.user.IScriptEvent;
import mchorse.mappet.api.scripts.client.user.IScriptPlayer;
import mchorse.mappet.api.scripts.client.user.IScriptServer;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.api.scripts.code.ScriptFactory;
import mchorse.mappet.api.scripts.code.mappet.MappetStates;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.Mappet;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketClientData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

public class ClientScriptEvent implements IScriptEvent
{
    private final MinecraftClient client;
    private final String script;
    private final String function;
    private final UIContext uiContext;
    private final NbtCompound data;

    public ClientScriptEvent(MinecraftClient client, String script, String function)
    {
        this(client, script, function, null, null);
    }

    public ClientScriptEvent(MinecraftClient client, String script, String function, UIContext uiContext)
    {
        this(client, script, function, uiContext, null);
    }

    public ClientScriptEvent(MinecraftClient client, String script, String function, UIContext uiContext, NbtCompound data)
    {
        this.client = client;
        this.script = script;
        this.function = function;
        this.uiContext = uiContext;
        this.data = data;
    }

    @Override
    public String getScript()
    {
        return this.script == null ? "" : this.script;
    }

    @Override
    public String getFunction()
    {
        return this.function == null ? "" : this.function;
    }

    @Override
    public IScriptClient getClient()
    {
        return new ClientScriptClient(this);
    }

    @Override
    public IScriptServer getServer()
    {
        return new ClientScriptServer(this.client);
    }

    @Override
    public IScriptPlayer getPlayer()
    {
        return this.client.player == null ? null : new ClientScriptPlayer(this.client.player, this.getScript(), this.getFunction(), this.uiContext);
    }

    @Override
    public IScriptWorld getWorld()
    {
        return this.client.world == null ? null : new ClientScriptWorld(this.client.world);
    }

    @Override
    public MinecraftClient getMinecraft()
    {
        return this.client;
    }

    @Override
    public void send(String message)
    {
        if (this.client.player != null)
        {
            this.client.player.sendMessage(Text.literal(message), false);
        }
    }

    @Override
    public void executeCommand(String command)
    {
        if (this.client.player != null)
        {
            this.client.player.networkHandler.sendCommand(command);
        }
    }

    @Override
    public void log(String message)
    {
        Mappet.LOGGER.info("[ClientScript/{}] {}", this.getScript(), message);
    }

    @Override
    public IMappetStates getStates()
    {
        return new MappetStates(ClientScriptManager.get().getStates());
    }

    @Override
    public INBTCompound getData()
    {
        return this.data == null ? null : new ScriptNBTCompound(this.data);
    }

    @Override
    public void sendToServer(Object data)
    {
        Dispatcher.sendToServer(new PacketClientData(ScriptFactory.toNbtCompound(data)));
    }
}
