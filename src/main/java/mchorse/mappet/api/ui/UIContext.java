package mchorse.mappet.api.ui;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.ScriptEvent;
import mchorse.mappet.api.scripts.code.mappet.MappetUIContext;
import mchorse.mappet.api.ui.components.UIComponent;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.ui.PacketUIData;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class UIContext
{
    public NbtCompound data = new NbtCompound();
    public PlayerEntity player;
    public UI ui;

    protected String script = "";
    protected String function = "";

    @Environment(EnvType.CLIENT)
    private Map<String, GuiElement> elements;

    @Environment(EnvType.CLIENT)
    private Set<String> reservedData;

    protected String last = "";
    protected boolean closed;
    protected String hotkey = "";
    protected String context = "";
    protected Long dirty;

    public UIContext(UI ui)
    {
        this.ui = ui;
    }

    public UIContext(UI ui, PlayerEntity player, String script, String function)
    {
        this.ui = ui;
        this.player = player;
        this.script = script == null ? "" : script;
        this.function = function == null ? "" : function;
    }

    /* Data sync code */

    private Map<String, UIComponent> idIndex;

    public UIComponent getById(String id)
    {
        if (id == null || id.isEmpty())
        {
            return null;
        }

        if (this.idIndex == null)
        {
            this.idIndex = new HashMap<String, UIComponent>();
            this.indexComponents(this.ui.root, this.idIndex);
        }

        UIComponent component = this.idIndex.get(id);

        if (component != null)
        {
            return component;
        }

        /* Rebuild once on a miss so components added or renamed at runtime
           are still found, while repeated lookups stay O(1). */
        Map<String, UIComponent> rebuilt = new HashMap<String, UIComponent>();

        this.indexComponents(this.ui.root, rebuilt);
        this.idIndex = rebuilt;

        return rebuilt.get(id);
    }

    private void indexComponents(UIComponent component, Map<String, UIComponent> index)
    {
        for (UIComponent child : component.getChildComponents())
        {
            if (!child.id.isEmpty() && !index.containsKey(child.id))
            {
                index.put(child.id, child);
            }

            this.indexComponents(child, index);
        }
    }

    public void clearChanges()
    {
        this.clearChangesRecursive(this.ui.root);
    }

    private void clearChangesRecursive(UIComponent component)
    {
        for (UIComponent child : component.getChildComponents())
        {
            child.clearChanges();

            this.clearChangesRecursive(child);
        }
    }

    public NbtCompound compileChanges()
    {
        NbtCompound tag = new NbtCompound();

        this.compileChangesRecursive(tag, this.ui.root);

        return tag;
    }

    private void compileChangesRecursive(NbtCompound tag, UIComponent component)
    {
        for (UIComponent child : component.getChildComponents())
        {
            if (!child.id.isEmpty() && child.hasChanges())
            {
                this.compileComponent(tag, child);
            }

            this.compileChangesRecursive(tag, child);
        }
    }

    private void compileComponent(NbtCompound tag, UIComponent component)
    {
        Set<String> changes = component.getChanges();

        if (changes.isEmpty())
        {
            return;
        }

        NbtCompound full = changes.contains("Components") ? component.serializeNBT() : component.serializeOwnNBT();
        NbtCompound partial = new NbtCompound();

        for (String key : changes)
        {
            if (full.contains(key))
            {
                partial.put(key, full.get(key));
            }
        }

        tag.put(component.id, partial);
    }

    public void populateDefaultData()
    {
        this.populateDefaultDataRecursive(this.ui.root);
    }

    private void populateDefaultDataRecursive(UIComponent component)
    {
        for (UIComponent child : component.getChildComponents())
        {
            child.populateData(this.data);

            this.populateDefaultDataRecursive(child);
        }
    }

    /* Getters */

    public String getLast()
    {
        return this.last;
    }

    public String getHotkey()
    {
        return this.hotkey;
    }

    public String getContext()
    {
        return this.context;
    }

    public boolean isClosed()
    {
        return this.closed;
    }

    public boolean isDirty()
    {
        if (this.dirty == null)
        {
            return false;
        }

        return System.currentTimeMillis() >= this.dirty;
    }

    public boolean isDirtyInProgress()
    {
        return this.dirty != null;
    }

    /* Client side code */

    @Environment(EnvType.CLIENT)
    public void registerElement(String id, GuiElement element, boolean reserved)
    {
        if (this.elements == null)
        {
            this.elements = new HashMap<String, GuiElement>();
        }

        this.elements.put(id, element);

        if (reserved)
        {
            if (this.reservedData == null)
            {
                this.reservedData = new HashSet<String>();
            }

            this.reservedData.add(id);
        }
    }

    @Environment(EnvType.CLIENT)
    public GuiElement getElement(String target)
    {
        return this.elements == null ? null : this.elements.get(target);
    }

    @Environment(EnvType.CLIENT)
    public void sendKey(String action)
    {
        if (this.dirty != null)
        {
            this.sendToServer();
        }
        else
        {
            NbtCompound tag = new NbtCompound();

            tag.putString("Hotkey", action);

            Dispatcher.sendToServer(new PacketUIData(tag));
        }
    }

    @Environment(EnvType.CLIENT)
    public void sendContext(String action)
    {
        if (this.dirty != null)
        {
            this.sendToServer();
        }
        else
        {
            NbtCompound tag = new NbtCompound();

            tag.putString("Context", action);

            Dispatcher.sendToServer(new PacketUIData(tag));
        }
    }

    @Environment(EnvType.CLIENT)
    public void dirty(String id, long delay)
    {
        this.last = id;

        if (delay <= 0)
        {
            this.dirty = null;
            this.sendToServer();
        }
        else
        {
            this.dirty = System.currentTimeMillis() + delay;
        }
    }

    @Environment(EnvType.CLIENT)
    public void sendToServer()
    {
        this.dirty = null;

        NbtCompound tag = new NbtCompound();

        tag.put("Data", this.data);
        tag.putString("Last", this.last);
        tag.putString("Hotkey", this.hotkey);
        tag.putString("Context", this.context);

        NbtCompound oldData = this.data;

        this.data = new NbtCompound();

        if (this.reservedData != null)
        {
            for (String key : this.reservedData)
            {
                if (!oldData.contains(key))
                {
                    continue;
                }

                this.data.put(key, oldData.get(key));
            }
        }

        this.hotkey = "";

        Dispatcher.sendToServer(new PacketUIData(tag));
    }

    /* Server side code */

    public void handleNewData(NbtCompound data)
    {
        if (this.player == null)
        {
            return;
        }

        this.data.copyFrom(data.getCompound("Data"));
        this.last = data.getString("Last");
        this.hotkey = data.getString("Hotkey");
        this.context = data.getString("Context");

        if (this.script.isEmpty() || this.function.isEmpty())
        {
            new MappetUIContext(this).handleCallbacks(new ScriptEvent(new DataContext(this.player), null, null));
            this.sendToPlayer();
        }
        else if (this.handleScript(this.player))
        {
            this.sendToPlayer();
        }
        else
        {
            this.clearChanges();
        }
    }

    public void sendToPlayer()
    {
        NbtCompound changes = this.compileChanges();

        if (!changes.getKeys().isEmpty())
        {
            Dispatcher.sendTo(new PacketUIData(changes), (ServerPlayerEntity) this.player);
        }

        this.clearChanges();
    }

    public void close()
    {
        if (this.player == null)
        {
            return;
        }

        this.closed = true;
        this.last = "";

        this.handleScript(this.player);
    }

    protected boolean handleScript(PlayerEntity player)
    {
        if (this.script.isEmpty() || this.function.isEmpty())
        {
            return false;
        }

        try
        {
            Mappet.scripts.execute(this.script, this.function, new DataContext(player));

            return true;
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        return false;
    }
}