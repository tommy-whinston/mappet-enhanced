package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.IJSDataEvent;
import mchorse.mappet.api.scripts.client.user.IScriptClient;
import mchorse.mappet.api.scripts.client.user.IScriptEvent;
import mchorse.mappet.api.scripts.client.user.IScriptPlayer;
import mchorse.mappet.api.scripts.client.user.IScriptServer;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;
import mchorse.mappet.api.scripts.code.ScriptNbtJS;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.client.user.IScriptEntity;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.Mappet;
import mchorse.mappet.utils.MappetText;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.AbstractNbtNumber;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtString;

import javax.script.ScriptEngine;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ClientScriptEvent implements IScriptEvent, IJSDataEvent
{
    private final MinecraftClient client;
    private final String script;
    private final String function;
    private final UIContext uiContext;
    private final NbtCompound data;
    private final Map<String, Object> values = new HashMap<String, Object>();
    private Map<String, Object> jsValues;
    private boolean canceled;
    private String cancelReason;
    private final Entity subject;
    private final Entity object;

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
        this.subject = this.resolveEntity(data, "_subject");
        this.object = this.resolveEntity(data, "_object");
        this.data = data == null ? null : data.copy();

        if (this.data != null)
        {
            this.data.remove("_subject");
            this.data.remove("_object");
        }

        if (data != null)
        {
            this.values.put("nbt", new ScriptNBTCompound(this.data));
        }
    }

    private Entity resolveEntity(NbtCompound data, String key)
    {
        if (data == null || this.client.world == null || !data.contains(key))
        {
            return null;
        }

        try
        {
            UUID uuid = UUID.fromString(data.getString(key));

            if (this.client.player != null && this.client.player.getUuid().equals(uuid))
            {
                return this.client.player;
            }

            for (Entity entity : this.client.world.getEntities())
            {
                if (entity.getUuid().equals(uuid))
                {
                    return entity;
                }
            }
        }
        catch (Exception e)
        {}

        return null;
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
        return this.client.player == null ? null : new ClientScriptPlayer(this.client.player);
    }

    @Override
    public IScriptWorld getWorld()
    {
        return this.client.world == null ? null : new ClientScriptWorld(this.client.world);
    }

    @Override
    public IScriptEntity getSubject()
    {
        return this.wrap(this.subject);
    }

    @Override
    public IScriptEntity getObject()
    {
        return this.wrap(this.object);
    }

    private IScriptEntity wrap(Entity entity)
    {
        if (entity == null)
        {
            return null;
        }

        if (entity instanceof ClientPlayerEntity player)
        {
            return new ClientScriptPlayer(player);
        }

        return new ClientScriptEntity(entity);
    }

    MinecraftClient getMinecraft()
    {
        return this.client;
    }

    UIContext getUIContextInternal()
    {
        return this.uiContext;
    }

    @Override
    public void send(String message)
    {
        if (this.client.player != null)
        {
            ClientTriggerManager manager = ClientTriggerManager.get();

            manager.pushChatSuppression();

            try
            {
                this.client.player.sendMessage(MappetText.literal(MappetText.require(message, "c.send()")), false);
            }
            finally
            {
                manager.popChatSuppression();
            }
        }
    }

    @Override
    public void cancel()
    {
        this.canceled = true;
        this.cancelReason = null;
    }

    @Override
    public void cancel(String reason)
    {
        this.canceled = true;
        this.cancelReason = reason == null ? "" : reason;
    }

    @Override
    public boolean isCanceled()
    {
        return this.canceled;
    }

    @Override
    public String getCancelReason()
    {
        return this.cancelReason;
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
            tag.remove("_subject");
            tag.remove("_object");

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
    public void scheduleScript(String script, String function, int delayTicks)
    {
        ClientTaskScheduler.scheduleScript(delayTicks, script == null || script.isEmpty() ? this.script : script,
            function == null || function.isEmpty() ? "main" : function);
    }

    @Override
    public void scheduleScript(int delayTicks, ScriptObjectMirror callback)
    {
        ClientTaskScheduler.scheduleCallback(delayTicks, this, callback);
    }

    /** Creates a copy carrying the same script/function and event values. */
    public ClientScriptEvent scheduledCopy()
    {
        ClientScriptEvent copy = new ClientScriptEvent(this.client, this.script, this.function, this.uiContext, null);

        copy.values.putAll(this.values);

        if (this.jsValues != null)
        {
            copy.jsValues = new HashMap<String, Object>(this.jsValues);
        }

        return copy;
    }
}
