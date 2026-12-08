package mchorse.mappet.api.scripts.code.mappet;

import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.components.UIComponent;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;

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

                return;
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
}