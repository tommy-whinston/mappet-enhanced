package mchorse.mappet.api.scripts.code.mappet;

import mchorse.mappet.api.scripts.code.ScriptFactory;
import mchorse.mappet.api.scripts.code.ScriptNbtJS;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.ui.PacketCloseUI;
import mchorse.mappet.utils.ScriptUtils;
import net.minecraft.nbt.AbstractNbtNumber;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.network.ServerPlayerEntity;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;

import javax.script.ScriptEngine;
import java.util.ArrayList;
import java.util.List;

public class MappetUIContext implements IMappetUIContext
{
    private UIContext context;
    private INBTCompound data;

    public MappetUIContext(UIContext context)
    {
        this.context = context;
    }

    @Override
    public INBTCompound getData()
    {
        if (this.data == null)
        {
            this.data = new ScriptNBTCompound(this.context.data);
        }

        return this.data;
    }

    @Override
    public Object getDataJS()
    {
        ScriptEngine engine = ScriptUtils.currentEngine();

        return ScriptNbtJS.toJSOrPlain(engine, this.context.data);
    }

    @Override
    public Object getValue(String id, Object fallback)
    {
        if (id == null || !this.context.data.contains(id))
        {
            return fallback;
        }

        ScriptEngine engine = ScriptUtils.currentEngine();
        NbtElement element = this.context.data.get(id);
        Object value = ScriptNbtJS.toJSOrPlain(engine, element);

        return value == null ? fallback : value;
    }

    @Override
    public int getInt(String id, int fallback)
    {
        NbtElement element = this.getElement(id);

        if (element instanceof AbstractNbtNumber)
        {
            return ((AbstractNbtNumber) element).intValue();
        }

        if (element instanceof NbtString)
        {
            String value = ((NbtString) element).asString().trim();

            try
            {
                return Integer.parseInt(value);
            }
            catch (NumberFormatException e)
            {
                try
                {
                    double parsed = Double.parseDouble(value);

                    if (!Double.isNaN(parsed) && !Double.isInfinite(parsed))
                    {
                        return (int) parsed;
                    }
                }
                catch (NumberFormatException ignored)
                {}
            }
        }

        return fallback;
    }

    @Override
    public double getDouble(String id, double fallback)
    {
        NbtElement element = this.getElement(id);

        if (element instanceof AbstractNbtNumber)
        {
            return ((AbstractNbtNumber) element).doubleValue();
        }

        if (element instanceof NbtString)
        {
            try
            {
                double parsed = Double.parseDouble(((NbtString) element).asString().trim());

                if (!Double.isNaN(parsed) && !Double.isInfinite(parsed))
                {
                    return parsed;
                }
            }
            catch (NumberFormatException ignored)
            {}
        }

        return fallback;
    }

    @Override
    public boolean getBoolean(String id, boolean fallback)
    {
        NbtElement element = this.getElement(id);

        if (element instanceof NbtByte)
        {
            return ((NbtByte) element).byteValue() != 0;
        }

        if (element instanceof AbstractNbtNumber)
        {
            return ((AbstractNbtNumber) element).doubleValue() != 0;
        }

        if (element instanceof NbtString)
        {
            String value = ((NbtString) element).asString().trim();

            if ("true".equalsIgnoreCase(value))
            {
                return true;
            }

            if ("false".equalsIgnoreCase(value))
            {
                return false;
            }

            try
            {
                double parsed = Double.parseDouble(value);

                if (!Double.isNaN(parsed) && !Double.isInfinite(parsed))
                {
                    return parsed != 0;
                }
            }
            catch (NumberFormatException ignored)
            {}
        }

        return fallback;
    }

    @Override
    public String getString(String id, String fallback)
    {
        NbtElement element = this.getElement(id);

        if (element instanceof NbtString)
        {
            return ((NbtString) element).asString();
        }

        if (element instanceof AbstractNbtNumber)
        {
            return ((AbstractNbtNumber) element).numberValue().toString();
        }

        return fallback;
    }

    @Override
    public List<String> getStrings(String id, List<String> fallback)
    {
        NbtElement element = this.getElement(id);

        if (!(element instanceof NbtList))
        {
            return fallback;
        }

        NbtList list = (NbtList) element;
        List<String> result = new ArrayList<String>(list.size());

        for (int i = 0; i < list.size(); i++)
        {
            NbtElement entry = list.get(i);

            if (entry instanceof NbtString)
            {
                result.add(((NbtString) entry).asString());
            }
            else if (entry instanceof AbstractNbtNumber)
            {
                result.add(((AbstractNbtNumber) entry).numberValue().toString());
            }
        }

        return result;
    }

    @Override
    public boolean hasValue(String id)
    {
        return this.has(id);
    }

    private NbtElement getElement(String id)
    {
        if (id == null || !this.context.data.contains(id))
        {
            return null;
        }

        return this.context.data.get(id);
    }

    @Override
    public void setValue(String id, Object value)
    {
        if (id == null || id.isEmpty())
        {
            return;
        }

        if (value == null)
        {
            this.context.data.remove(id);
        }
        else
        {
            NbtElement element = ScriptFactory.toNbtElement(value);

            if (element != null)
            {
                this.context.data.put(id, element);
            }
        }

        this.data = null;
    }

    @Override
    public boolean has(String id)
    {
        return id != null && this.context.data.contains(id);
    }

    @Override
    public List<String> getIds()
    {
        return new ArrayList<String>(this.context.data.getKeys());
    }

    @Override
    public void resetData()
    {
        this.context.data = new NbtCompound();
        this.data = null;
    }

    @Override
    public boolean isOpen()
    {
        return !this.context.isClosed();
    }

    @Override
    public void close()
    {
        this.context.close();

        if (this.context.player instanceof ServerPlayerEntity player)
        {
            Dispatcher.sendTo(new PacketCloseUI(), player);
        }
    }

    @Override
    public boolean isClosed()
    {
        return this.context.isClosed();
    }

    @Override
    public String getLast()
    {
        return this.context.getLast();
    }

    @Override
    public String getHotkey()
    {
        return this.context.getHotkey();
    }

    @Override
    public String getContext()
    {
        return this.context.getContext();
    }

    @Override
    public UIComponent get(String id)
    {
        return this.context.getById(id);
    }

    @Override
    public void handleCallbacks(IScriptEvent event)
    {
        if (event == null)
        {
            return;
        }

        String last = this.context.getLast();
        String action = this.context.getContext();

        if (!last.isEmpty())
        {
            UIComponent component = this.context.getById(last);

            if (component != null && component.hasCallback())
            {
                ScriptObjectMirror callback = component.getCallback();

                callback.call(null, event, component, this, last);
            }
        }

        if (!action.isEmpty())
        {
            UIComponent component = this.findContextCallback(this.context.ui.root, action);

            if (component != null)
            {
                ScriptObjectMirror callback = component.getContextCallbacks().get(action);

                callback.call(null, event, component, this, action);
            }
        }
    }

    private UIComponent findContextCallback(UIComponent component, String action)
    {
        for (UIComponent child : component.getChildComponents())
        {
            if (child.getContextCallbacks().containsKey(action))
            {
                return child;
            }

            UIComponent found = this.findContextCallback(child, action);

            if (found != null)
            {
                return found;
            }
        }

        return null;
    }

    @Override
    public void sendToPlayer()
    {
        this.context.sendToPlayer();
    }

    /** Client-script overload accepting a client event wrapper. */
    public void handleCallbacks(mchorse.mappet.api.scripts.client.user.IScriptEvent event)
    {
        if (event == null)
        {
            return;
        }

        String last = this.context.getLast();
        String action = this.context.getContext();

        if (!last.isEmpty())
        {
            UIComponent component = this.context.getById(last);

            if (component != null && component.hasCallback())
            {
                ScriptObjectMirror callback = component.getCallback();

                callback.call(null, event, component, this, last);
            }
        }

        if (!action.isEmpty())
        {
            UIComponent component = this.findContextCallback(this.context.ui.root, action);

            if (component != null)
            {
                ScriptObjectMirror callback = component.getContextCallbacks().get(action);

                callback.call(null, event, component, this, action);
            }
        }
    }
}