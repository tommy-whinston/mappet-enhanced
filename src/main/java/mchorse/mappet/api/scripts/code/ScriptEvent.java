package mchorse.mappet.api.scripts.code;

import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;
import mchorse.mappet.CommonProxy;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.IJSDataEvent;
import mchorse.mappet.api.scripts.ScriptExecutionFork;
import mchorse.mappet.api.scripts.code.blocks.ScriptBlockState;
import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.IScriptServer;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptNpc;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.utils.MappetText;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

import javax.script.ScriptEngine;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class ScriptEvent implements IScriptEvent, IJSDataEvent
{
    private DataContext context;
    private String script;
    private String function;
    private Map<String, Object> jsValues;

    private IScriptEntity subject;
    private IScriptEntity object;
    private IScriptEntity projectile;
    private IScriptWorld world;
    private IScriptServer server;

    public ScriptEvent(DataContext context, String script, String function)
    {
        this.context = context;
        this.script = script;
        this.function = function;
    }

    /** Get the underlying data context of this event. */
    public DataContext getDataContext()
    {
        return this.context;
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
    public IScriptEntity getSubject()
    {
        if (this.subject == null && this.context.subject != null)
        {
            this.subject = ScriptEntity.create(this.context.subject);
        }

        return this.subject;
    }

    @Override
    public IScriptEntity getObject()
    {
        if (this.object == null && this.context.object != null)
        {
            this.object = ScriptEntity.create(this.context.object);
        }

        return this.object;
    }

    @Override
    public IScriptPlayer getPlayer()
    {
        IScriptEntity subject = this.getSubject();
        IScriptEntity object = this.getObject();

        if (subject instanceof IScriptPlayer)
        {
            return (IScriptPlayer) subject;
        }
        else if (object instanceof IScriptPlayer)
        {
            return (IScriptPlayer) object;
        }

        return null;
    }

    @Override
    public IScriptNpc getNPC()
    {
        IScriptEntity subject = this.getSubject();
        IScriptEntity object = this.getObject();

        if (subject instanceof IScriptNpc)
        {
            return (IScriptNpc) subject;
        }
        else if (object instanceof IScriptNpc)
        {
            return (IScriptNpc) object;
        }

        return null;
    }

    @Override
    public ScriptVector getBlockPos()
    {
        if (this.context.pos != null)
        {
            return new ScriptVector(this.context.pos);
        }

        return this.vectorFromValues("x", "y", "z");
    }

    @Override
    public IScriptBlockState getBlockState()
    {
        if (this.context.eventState != null)
        {
            return ScriptBlockState.create(this.context.eventState);
        }

        ScriptVector pos = this.getBlockPos();

        if (pos == null || this.getWorld() == null)
        {
            return null;
        }

        return this.getWorld().getBlock((int) Math.floor(pos.x), (int) Math.floor(pos.y), (int) Math.floor(pos.z));
    }

    @Override
    public IScriptEntity getEntity()
    {
        IScriptEntity object = this.getObject();

        return object != null ? object : this.getSubject();
    }

    @Override
    public IScriptEntity getProjectile()
    {
        if (this.projectile == null && this.context.projectile != null)
        {
            this.projectile = ScriptEntity.create(this.context.projectile);
        }

        return this.projectile;
    }

    @Override
    public ScriptVector getNeighborBlockPos()
    {
        return this.vectorFromValues("neighbor_x", "neighbor_y", "neighbor_z");
    }

    @Override
    public String getNeighborBlock()
    {
        Object value = this.context.getRawValue("neighbor_block");

        return value == null ? null : String.valueOf(value);
    }

    private ScriptVector vectorFromValues(String xKey, String yKey, String zKey)
    {
        Object x = this.context.getRawValue(xKey);
        Object y = this.context.getRawValue(yKey);
        Object z = this.context.getRawValue(zKey);

        if (x instanceof Number && y instanceof Number && z instanceof Number)
        {
            return new ScriptVector(((Number) x).doubleValue(), ((Number) y).doubleValue(),
                ((Number) z).doubleValue());
        }

        return null;
    }

    @Override
    public IScriptWorld getWorld()
    {
        if (this.world == null && this.context.world != null)
        {
            this.world = new ScriptWorld(this.context.world);
        }

        return this.world;
    }

    @Override
    public IScriptServer getServer()
    {
        if (this.server == null && this.context.server != null)
        {
            this.server = new ScriptServer(this.context.server);
        }

        return this.server;
    }

    @Override
    public void prepareJSData(ScriptEngine engine)
    {
        Object data = this.context.getRawValue("nbt");

        if (!(data instanceof INBTCompound))
        {
            return;
        }

        try
        {
            NbtCompound tag = ((INBTCompound) data).getNbtCompound().copy();
            String channel = tag.getString("_channel");

            tag.remove("_channel");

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
            Mappet.LOGGER.error("Failed to convert client_data payload to a JS object: {}", e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getValues()
    {
        Map<String, Object> values = new java.util.LinkedHashMap<String, Object>(this.context.getValues());

        if (this.jsValues != null)
        {
            values.putAll(this.jsValues);
        }

        return values;
    }

    @Override
    public Object getValue(String key)
    {
        if (this.jsValues != null && this.jsValues.containsKey(key))
        {
            return this.jsValues.get(key);
        }

        return this.context.getValue(key);
    }

    @Override
    public boolean hasValue(String key)
    {
        if (this.jsValues != null && this.jsValues.containsKey(key))
        {
            return true;
        }

        return this.context.getValues().containsKey(key);
    }

    @Override
    public Object getValue(String key, Object defaultValue)
    {
        if (this.jsValues != null && this.jsValues.containsKey(key))
        {
            return this.jsValues.get(key);
        }

        Map<String, Object> values = this.context.getValues();

        return values.containsKey(key) ? values.get(key) : defaultValue;
    }

    @Override
    public void removeValue(String key)
    {
        this.context.getValues().remove(key);

        if (this.jsValues != null)
        {
            this.jsValues.remove(key);
        }
    }

    @Override
    public Map<String, Object> copyValues()
    {
        return new java.util.LinkedHashMap<String, Object>(this.getValues());
    }

    @Override
    public void setValue(String key, Object value)
    {
        this.context.getValues().put(key, value);

        if (this.jsValues != null)
        {
            this.jsValues.put(key, value);
        }
    }

    /* Useful methods */

    @Override
    public void cancel()
    {
        this.context.cancel();
    }

    @Override
    public void cancel(String reason)
    {
        this.context.cancel(reason);
    }

    @Override
    public boolean isCanceled()
    {
        return this.context.isCanceled();
    }

    @Override
    public String getCancelReason()
    {
        return this.context.getCancelReason();
    }

    @Override
    public void scheduleScript(String script, String function, int delay)
    {
        CommonProxy.eventHandler.addExecutable(new ScriptExecutionFork(this.context.copy(), script, function, delay));
    }

    @Override
    public void scheduleScript(int delay, ScriptObjectMirror function)
    {
        if (function != null && function.isFunction())
        {
            CommonProxy.eventHandler.addExecutable(new ScriptExecutionFork(this.context.copy(), function, delay));
        }
        else
        {
            throw new IllegalStateException("Given object is null in script " + this.script + " (" + this.function + " function)!");
        }
    }

    @Override
    public void scheduleScript(int delay, Consumer<IScriptEvent> consumer)
    {
        if (consumer != null)
        {
            CommonProxy.eventHandler.addExecutable(new ScriptExecutionFork(this.context.copy(), consumer, delay));
        }
        else
        {
            throw new IllegalStateException("Given object is null in script " + this.script + " (" + this.function + " function)!");
        }
    }

    @Override
    public int executeCommand(String command)
    {
        return this.context.execute(command);
    }

    @Override
    public void send(String message)
    {
        String text = MappetText.require(message, "c.send()");

        if (this.context.server == null)
        {
            return;
        }

        for (PlayerEntity player : this.context.server.getPlayerManager().getPlayerList())
        {
            player.sendMessage(MappetText.literal(text));
        }
    }
}