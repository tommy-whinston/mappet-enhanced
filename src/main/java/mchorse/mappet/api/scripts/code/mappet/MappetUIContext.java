package mchorse.mappet.api.scripts.code.mappet;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.utils.JSFunction;

import javax.script.ScriptException;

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
            JSFunction callback = component == null ? null : component.getCallbackRef();

            if (callback != null && callback.isValid())
            {
                this.call(callback, event, component, this, last);

                return;
            }
        }

        if (!action.isEmpty())
        {
            UIComponent component = this.findContextCallback(this.context.ui.root, action);

            if (component != null)
            {
                JSFunction callback = component.getContextCallback(action);

                if (callback != null && callback.isValid())
                {
                    this.call(callback, event, component, this, action);
                }
            }
        }
    }

    private void call(JSFunction callback, Object... args)
    {
        try
        {
            callback.call(args);
        }
        catch (ScriptException e)
        {
            Mappet.LOGGER.error("Mappet UI callback failed: {}", e.getMessage());
        }
    }

    private UIComponent findContextCallback(UIComponent component, String action)
    {
        for (UIComponent child : component.getChildComponents())
        {
            if (child.hasContextCallback(action))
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