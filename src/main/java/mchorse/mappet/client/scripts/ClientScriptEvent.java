package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.IJSDataEvent;
import mchorse.mappet.api.scripts.client.user.IScriptClient;
import mchorse.mappet.api.scripts.client.user.IScriptEvent;
import mchorse.mappet.api.scripts.client.user.IScriptPlayer;
import mchorse.mappet.api.scripts.client.user.IScriptServer;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.api.scripts.code.ScriptFactory;
import mchorse.mappet.api.scripts.code.ScriptNbtJS;
import mchorse.mappet.api.scripts.code.mappet.MappetStates;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.Mappet;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketClientData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.AbstractNbtNumber;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtString;
import net.minecraft.text.Text;

import javax.script.ScriptEngine;
import java.util.HashMap;
import java.util.Map;

public class ClientScriptEvent implements IScriptEvent, IJSDataEvent
{
    private final MinecraftClient client;
    private final String script;
    private final String function;
    private final UIContext uiContext;
    private final NbtCompound data;
    private final Map<String, Object> values = new HashMap<String, Object>();
    private Map<String, Object> jsValues;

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

        if (data != null)
        {
            this.values.put("nbt", new ScriptNBTCompound(data));
        }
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
        Mappet.logClientInfo("[ClientScript/" + this.getScript() + "] " + message);
    }

    @Override
    public IMappetStates getStates()
    {
        return new MappetStates(ClientScriptManager.get().getStates());
    }

    @Override
    public void prepareJSData(ScriptEngine engine)
    {
        if (this.data == null)
        {
            return;
        }

        try
        {
            NbtCompound tag = this.data.copy();
            String channel = tag.getString("_channel");

            tag.remove("_channel");

            for (String key : tag.getKeys())
            {
                NbtElement element = tag.get(key);

                if (element instanceof NbtString)
                {
                    this.values.put(key, ((NbtString) element).asString());
                }
                else if (element instanceof AbstractNbtNumber)
                {
                    this.values.put(key, ((AbstractNbtNumber) element).doubleValue());
                }
            }

            Object converted = ScriptNbtJS.toJS(engine, tag);

            if (converted != null)
            {
                Map<String, Object> values = new HashMap<String, Object>();

                values.put("obj", converted);
                values.put("channel", channel);

                /* Expose top-level payload fields directly, so a payload like
                 * {id: 1} can be read with c.getValue("id"). */
                for (String key : tag.getKeys())
                {
                    if (!key.equals("obj") && !key.equals("channel") && !key.equals("nbt"))
                    {
                        values.put(key, ScriptNbtJS.toJS(engine, tag.get(key)));
                    }
                }

                this.jsValues = values;
            }
        }
        catch (RuntimeException e)
        {
            Mappet.LOGGER.error("Failed to convert server_data payload to a JS object: {}", e.getMessage());
            Mappet.logClientError("Failed to convert server_data payload to a JS object: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getValues()
    {
        return this.values;
    }

    @Override
    public Object getValue(String key)
    {
        if (this.jsValues != null && this.jsValues.containsKey(key))
        {
            return this.jsValues.get(key);
        }

        return this.values.get(key);
    }

    @Override
    public void setValue(String key, Object value)
    {
        this.values.put(key, value);

        if (this.jsValues != null)
        {
            this.jsValues.put(key, value);
        }
    }

    @Override
    public void sendToServer(Object data)
    {
        Dispatcher.sendToServer(new PacketClientData(ScriptFactory.toNbtCompound(data)));
    }

    @Override
    public void sendToServer(String channel, Object data)
    {
        Dispatcher.sendToServer(new PacketClientData(ScriptFactory.toNbtCompound(data, channel)));
    }
}
