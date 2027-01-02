package mchorse.mappet.api.ui;

import mchorse.mappet.api.utils.AbstractData;
import net.minecraft.nbt.NbtCompound;

/**
 * Saved UI layout created in the visual UI builder panel.
 *
 * <p>The project stores a complete {@link UI} tree (all components and their
 * properties) together with default handler script/function used when the
 * layout is opened from a script with {@code player.openUI("id")}.</p>
 */
import java.util.LinkedHashMap;
import java.util.Map;

public class UIProject extends AbstractData
{
    public UI ui = new UI();
    public String handlerScript = "";
    public String handlerFunction = "handler";
    public boolean showGrid;
    public Map<String, String> callbacks = new LinkedHashMap<String, String>();

    public String getCallback(String id)
    {
        String value = id == null ? null : this.callbacks.get(id);

        return value == null ? "" : value;
    }

    public void setCallback(String id, String code)
    {
        if (id == null || id.isEmpty())
        {
            return;
        }

        if (code == null || code.trim().isEmpty())
        {
            this.callbacks.remove(id);
        }
        else
        {
            this.callbacks.put(id, code);
        }
    }

    public void renameCallback(String oldId, String newId)
    {
        if (oldId == null || newId == null || oldId.equals(newId))
        {
            return;
        }

        String code = this.callbacks.remove(oldId);

        if (code != null && !newId.isEmpty())
        {
            this.callbacks.put(newId, code);
        }
    }

    public NbtCompound createRuntimeUITag()
    {
        NbtCompound tag = this.ui.serializeNBT();

        tag.remove("ID");

        return tag;
    }

    public UI createRuntimeUI()
    {
        UI runtime = new UI();

        runtime.deserializeNBT(this.createRuntimeUITag());

        return runtime;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.put("UI", this.createRuntimeUITag());
        tag.putString("HandlerScript", this.handlerScript == null ? "" : this.handlerScript);
        tag.putString("HandlerFunction", this.handlerFunction == null || this.handlerFunction.isEmpty() ? "handler" : this.handlerFunction);
        tag.putBoolean("ShowGrid", this.showGrid);

        NbtCompound callbacks = new NbtCompound();

        for (Map.Entry<String, String> entry : this.callbacks.entrySet())
        {
            if (entry.getKey() != null && !entry.getKey().isEmpty() && entry.getValue() != null && !entry.getValue().isEmpty())
            {
                callbacks.putString(entry.getKey(), entry.getValue());
            }
        }

        if (!callbacks.getKeys().isEmpty())
        {
            tag.put("Callbacks", callbacks);
        }

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.ui = new UI();
        this.handlerScript = "";
        this.handlerFunction = "handler";
        this.showGrid = false;

        if (tag.contains("UI"))
        {
            NbtCompound uiTag = tag.getCompound("UI").copy();

            uiTag.remove("ID");
            this.ui.deserializeNBT(uiTag);
        }

        if (tag.contains("HandlerScript"))
        {
            this.handlerScript = tag.getString("HandlerScript");
        }

        if (tag.contains("HandlerFunction"))
        {
            String function = tag.getString("HandlerFunction");

            this.handlerFunction = function.isEmpty() ? "handler" : function;
        }

        if (tag.contains("ShowGrid"))
        {
            this.showGrid = tag.getBoolean("ShowGrid");
        }

        this.callbacks.clear();

        if (tag.contains("Callbacks"))
        {
            NbtCompound callbacks = tag.getCompound("Callbacks");

            for (String key : callbacks.getKeys())
            {
                this.callbacks.put(key, callbacks.getString(key));
            }
        }
    }
}
