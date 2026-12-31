package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiKeybindElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

import java.util.LinkedHashSet;

/**
 * Key capture UI component.
 *
 * <p>Click the component and press a key to assign it. When an ID is assigned,
 * the resulting key code is written to UI context data as an integer.</p>
 */
public class UIKeybindComponent extends UIComponent
{
    public int keyCode;
    public boolean allowModifiers = true;

    public UIKeybindComponent key(int keyCode)
    {
        this.change("KeyCode");

        this.keyCode = keyCode;

        return this;
    }

    public UIKeybindComponent allowModifiers(boolean allow)
    {
        this.change("AllowModifiers");

        this.allowModifiers = allow;

        return this;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiKeybindElement element = new GuiKeybindElement(mc, (key) ->
        {
            this.keyCode = key;

            if (!this.id.isEmpty())
            {
                context.data.putInt(this.id, key);
                context.dirty(this.id, this.updateDelay);
            }
        });

        element.keybind = this.keyCode;
        element.comboKey = this.allowModifiers;

        if (this.allowModifiers)
        {
            element.holding = new LinkedHashSet<Integer>();
        }

        return this.apply(element, context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiKeybindElement keybind)
        {
            if (key.equals("KeyCode"))
            {
                keybind.setKeybind(this.keyCode);
            }
            else if (key.equals("AllowModifiers"))
            {
                keybind.comboKey = this.allowModifiers;

                if (this.allowModifiers && keybind.holding == null)
                {
                    keybind.holding = new LinkedHashSet<Integer>();
                }
            }
        }
    }

    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putInt(this.id, this.keyCode);
        }
    }

    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("KeyCode", this.keyCode);
        tag.putBoolean("AllowModifiers", this.allowModifiers);
    }

    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("KeyCode"))
        {
            this.keyCode = tag.getInt("KeyCode");
        }
        if (tag.contains("AllowModifiers"))
        {
            this.allowModifiers = tag.getBoolean("AllowModifiers");
        }
    }
}
