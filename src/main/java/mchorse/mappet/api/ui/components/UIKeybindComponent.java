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
 *
 * <p>Create it through {@code ui.keybind(initialKey)} on a UI builder, position
 * it with layout methods, open the UI and read the captured key code from the
 * handler's UI context data.</p>
 *
 * <!-- SERVER -->
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var keybind = ui.keybind(30).allowModifiers(true).id("key");
 *
 *     keybind.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var data = c.getSubject().getUIContext().getData();
 *
 *     c.send("Bound key code: " + data.getInt("key"));
 * }
 * }</pre>
 * <!-- /SERVER -->
 * <!-- CLIENT -->
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var keybind = ui.keybind(30).allowModifiers(true).id("key");
 *
 *     keybind.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
 *     c.getClient().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var data = c.getClient().getUIContext().getData();
 *
 *     c.send("Bound key code: " + data.getInt("key"));
 * }
 * }</pre>
 * <!-- /CLIENT -->
 */
public class UIKeybindComponent extends UIComponent
{
    public int keyCode;
    public boolean allowModifiers = true;

    /**
     * Set the initial key code displayed by this keybind component (for example, {@code 30} for the A key). Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var keybind = ui.keybind().key(30).id("key");
     *
     *     keybind.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    public UIKeybindComponent key(int keyCode)
    {
        this.change("KeyCode");

        this.keyCode = keyCode;

        return this;
    }

    /**
     * Set whether this keybind component accepts modifier keys (Ctrl, Shift, Alt) as part of the captured key combination. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var keybind = ui.keybind(30).allowModifiers(false).id("key");
     *
     *     keybind.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    public UIKeybindComponent allowModifiers(boolean allow)
    {
        this.change("AllowModifiers");

        this.allowModifiers = allow;

        return this;
    }

    /**
     * Create the underlying client-side keybind GUI element for the given Minecraft client and UI context. This is an internal client method called when the UI screen is built, and it returns the element configured by this component's layout properties.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var keybind = ui.keybind(30).id("key");
     *
     *     keybind.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var data = c.getSubject().getUIContext().getData();
     *
     *     c.send("Key code: " + data.getInt("key"));
     * }
     * }</pre>
     */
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

    /**
     * Write the current key code of this component into the given NBT compound under the component's ID. Used to populate the initial UI context data when the screen is opened.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var keybind = ui.keybind(30);
     *     var tag = mappet.createCompound();
     *
     *     keybind.id("key");
     *     keybind.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     */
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

    /**
     * Serialize this component and its keybind settings (key code and modifier flag) into the given NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var keybind = ui.keybind(30);
     *     var tag = mappet.createCompound();
     *
     *     keybind.allowModifiers(false);
     *     keybind.id("key");
     *     keybind.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("KeyCode", this.keyCode);
        tag.putBoolean("AllowModifiers", this.allowModifiers);
    }

    /**
     * Load this component's key code and modifier setting from the given NBT compound when those fields are present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var keybind = ui.keybind();
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("KeyCode", 30);
     *     tag.setBoolean("AllowModifiers", false);
     *     keybind.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded key code: " + keybind.keyCode);
     * }
     * }</pre>
     */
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
