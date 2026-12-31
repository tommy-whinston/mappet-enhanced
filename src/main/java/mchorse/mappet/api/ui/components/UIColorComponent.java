package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiColorElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

/**
 * Color picker UI component.
 *
 * <p>This component displays a color swatch based on McLib's
 * {@link GuiColorElement} and its color picker. Clicking the swatch opens a
 * popup with RGB sliders, an optional alpha slider, a hex input field, recent
 * colors and favorite colors.</p>
 *
 * <p>When an ID is assigned, the selected color is written to the UI context
 * data as an ARGB integer ({@code 0xAARRGGBB}) and updates are sent according
 * to {@link #updateDelay}. The {@link #alpha} flag controls whether the alpha
 * channel can be edited in the picker (when disabled, colors are treated as
 * opaque), while {@link #showValue} controls whether the hex color string is
 * drawn on top of the swatch.</p>
 *
 * <p>Create this component with {@code ui.color(initialColor)} on a UI builder
 * obtained from {@code mappet.createUI(...)}, position it with layout methods,
 * open the UI and read the selected color from the handler's UI context
 * data.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var color = ui.color(0xffff0000).id("accent");
 *
 *     color.alpha(true).showValue(true);
 *     color.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var uiContext = c.getSubject().getUIContext();
 *
 *     if (uiContext.getLast() === "accent")
 *     {
 *         c.send("Selected color: " + uiContext.getData().getInt("accent"));
 *     }
 * }
 * }</pre>
 */
public class UIColorComponent extends UIComponent
{
    /**
     * The current color value as an ARGB integer ({@code 0xAARRGGBB}).
     */
    public int color = 0xffffffff;

    /**
     * Whether the alpha channel can be edited in the color picker.
     */
    public boolean alpha = true;

    /**
     * Whether the hex color value is displayed on top of the color swatch.
     */
    public boolean showValue = true;

    /**
     * Set the color value of this component as an ARGB integer
     * ({@code 0xAARRGGBB}). The default color is white ({@code 0xffffffff}).
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffffffff).id("accent");
     *
     *     color.color(0xffff0000);
     *     color.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color value
     * @return this component for chaining
     */
    public UIColorComponent color(int color)
    {
        this.change("Color");

        this.color = color;

        return this;
    }

    /**
     * Set whether the alpha channel can be edited in the color picker. When
     * disabled, the picker only edits the RGB channels and produces opaque
     * colors. The default is {@code true}. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0x80ff0000).alpha(false).id("accent");
     *
     *     color.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param alpha {@code true} to allow editing the alpha channel, {@code false} for RGB only
     * @return this component for chaining
     */
    public UIColorComponent alpha(boolean alpha)
    {
        this.change("Alpha");

        this.alpha = alpha;

        return this;
    }

    /**
     * Set whether the hex color value should be displayed on top of the color
     * swatch. The default is {@code true}. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffff0000).showValue(false).id("accent");
     *
     *     color.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param showValue {@code true} to draw the hex value, {@code false} to hide it
     * @return this component for chaining
     */
    public UIColorComponent showValue(boolean showValue)
    {
        this.change("ShowValue");

        this.showValue = showValue;

        return this;
    }

    /**
     * Create the underlying client-side {@link GuiColorElement} for the given
     * Minecraft client and UI context. This internal client method is called
     * when the UI screen is built. It applies the alpha channel flag and value
     * label visibility, sets the initial color, and writes colors picked by the
     * player into the UI context data under this component's ID when it is not
     * empty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffff0000).alpha(true).showValue(true).id("accent");
     *
     *     color.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.getLast() === "accent")
     *     {
     *         c.send("Selected color: " + uiContext.getData().getInt("accent"));
     *     }
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element and receive the picked color
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiColorElement element = new GuiColorElement(mc, value ->
        {
            if (!this.id.isEmpty())
            {
                context.data.putInt(this.id, value);
                context.dirty(this.id, this.updateDelay);
            }
        });

        element.picker.editAlpha = this.alpha;
        element.label = this.showValue;
        element.picker.setColor(this.color);

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side
     * {@link GuiColorElement}. This internal client method is used when the UI
     * handler modifies this component from a script. The {@code "Color"}
     * property updates the picker color, the {@code "Alpha"} property toggles
     * alpha channel editing and refreshes the displayed hex value, and the
     * {@code "ShowValue"} property toggles the hex value label. All other
     * properties are delegated to the base component implementation.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffff0000).id("accent");
     *
     *     color.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.getLast() === "accent")
     *     {
     *         // The client applies these changed properties to its color element
     *         uiContext.get("accent").color(0xff00ff00).alpha(true).showValue(false);
     *         uiContext.sendToPlayer();
     *     }
     * }
     * }</pre>
     *
     * @param context UI context used to apply the property
     * @param key name of the changed property
     * @param element GUI element to update
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiColorElement colorElement)
        {
            if (key.equals("Color"))
            {
                colorElement.picker.setColor(this.color);
            }
            else if (key.equals("Alpha"))
            {
                colorElement.picker.editAlpha = this.alpha;
                colorElement.picker.updateField();
            }
            else if (key.equals("ShowValue"))
            {
                colorElement.label = this.showValue;
            }
        }
    }

    /**
     * Populate the given NBT compound with this component's current color
     * under its component ID when the ID is not empty, after populating the
     * base component data. This supplies the initial UI context data when the
     * screen is opened with default data population.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffff0000).id("accent");
     *     var tag = mappet.createCompound();
     *
     *     color.populateData(tag.getNbtCompound());
     *     c.send("Initial color: " + tag.getInt("accent"));
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with component data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putInt(this.id, this.color);
        }
    }

    /**
     * Serialize this component and its color settings ({@code "Color"},
     * {@code "Alpha"} and {@code "ShowValue"}) into the given NBT compound,
     * in addition to the base component properties.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffff0000).id("accent");
     *     var tag = mappet.createCompound();
     *
     *     color.alpha(true).showValue(false);
     *     color.serializeNBT(tag.getNbtCompound());
     *     c.send("Serialized: " + tag.stringify());
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param tag NBT compound to write this component's data into
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("Color", this.color);
        tag.putBoolean("Alpha", this.alpha);
        tag.putBoolean("ShowValue", this.showValue);
    }

    /**
     * Load this component's color settings ({@code "Color"}, {@code "Alpha"}
     * and {@code "ShowValue"}) from the given NBT compound when those fields
     * are present. Missing fields leave the corresponding values unchanged,
     * which allows partial UI updates from the server.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffffffff).id("accent");
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("Color", 0x80ff0000);
     *     tag.setBoolean("Alpha", true);
     *     tag.setBoolean("ShowValue", false);
     *     color.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded color: " + color.color);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param tag NBT compound to read this component's data from
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Color"))
        {
            this.color = tag.getInt("Color");
        }
        if (tag.contains("Alpha"))
        {
            this.alpha = tag.getBoolean("Alpha");
        }
        if (tag.contains("ShowValue"))
        {
            this.showValue = tag.getBoolean("ShowValue");
        }
    }
}
