package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiSliderElement;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

/**
 * Horizontal slider UI component.
 *
 * <p>When an ID is assigned, the slider value is written to the UI context
 * data as a number and updates are sent according to {@link #updateDelay}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var slider = ui.slider(0, 100, 50);
 *
 *     slider.id("volume");
 *     slider.label("Volume");
 *     slider.step(5);
 *     slider.colors(0xff3fa34d, 0x88000000);
 *     slider.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *
 *     if (context.getLast() === "volume")
 *     {
 *         c.send("Volume: " + context.getData().getDouble("volume"));
 *     }
 * }
 * }</pre>
 */
public class UISliderComponent extends UIComponent
{
    public double min = 0;
    public double max = 1;
    public double value = 0;
    public double step = 0;
    public String label = "";
    public int fillColor = 0xff3fa34d;
    public int backgroundColor = 0x88000000;
    public Integer hoverFillColor;
    public Integer hoverBackgroundColor;
    public Integer disabledFillColor;
    public Integer disabledBackgroundColor;
    public Integer knobColor;
    public Integer textColor;

    /**
     * Set the minimum value of this slider. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var slider = ui.slider(0, 10, 5).min(0);
     *
     *     slider.id("slider").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    public UISliderComponent min(double min)
    {
        this.change("Min");

        this.min = min;

        return this;
    }

    /**
     * Set the maximum value of this slider. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var slider = ui.slider(0, 10, 5).max(100);
     *
     *     slider.id("slider").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    public UISliderComponent max(double max)
    {
        this.change("Max");

        this.max = max;

        return this;
    }

    /**
     * Set the current value of this slider. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var slider = ui.slider(0, 100, 50).value(75);
     *
     *     slider.id("volume").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    public UISliderComponent value(double value)
    {
        this.change("Value");

        this.value = value;

        return this;
    }

    /**
     * Set the step increment of this slider; negative values are clamped to {@code 0}, which allows continuous sliding. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var slider = ui.slider(0, 100, 50).step(5).label("Volume");
     *
     *     slider.id("volume").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    public UISliderComponent step(double step)
    {
        this.change("Step");

        this.step = Math.max(0, step);

        return this;
    }

    /**
     * Set the label displayed on this slider; {@code null} is converted to an empty string. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var slider = ui.slider(0, 100, 50).label("Volume");
     *
     *     slider.id("volume").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    public UISliderComponent label(String label)
    {
        this.change("Label");

        this.label = label == null ? "" : label;

        return this;
    }

    /**
     * Set the fill color and background color of this slider using ARGB integers. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var slider = ui.slider(0, 100, 50).colors(0xff3fa34d, 0x88000000);
     *
     *     slider.id("volume").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    public UISliderComponent colors(int fillColor, int backgroundColor)
    {
        this.change("FillColor", "Background");

        this.fillColor = fillColor;
        this.backgroundColor = backgroundColor;

        return this;
    }

    /**
     * Set the fill and background colors used while the cursor hovers over
     * this slider, in ARGB ({@code 0xAARRGGBB}) format. Returns this component
     * for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var slider = ui.slider(0, 100, 50).colors(0xff3fa34d, 0x88000000)
     *         .hoverColors(0xff66ff66, 0xaa333333);
     *
     *     slider.id("volume").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param fillColor ARGB color of the filled part while hovered
     * @param backgroundColor ARGB color of the track background while hovered
     * @return this component
     */
    public UISliderComponent hoverColors(int fillColor, int backgroundColor)
    {
        this.change("HoverFillColor", "HoverBackgroundColor");

        this.hoverFillColor = fillColor;
        this.hoverBackgroundColor = backgroundColor;

        return this;
    }

    /**
     * Set the fill and background colors used while this slider is disabled
     * through {@code enabled(false)}, in ARGB ({@code 0xAARRGGBB}) format.
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var slider = ui.slider(0, 100, 50).colors(0xff3fa34d, 0x88000000)
     *         .disabledColors(0xff555555, 0x88000000).enabled(false);
     *
     *     slider.id("volume").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param fillColor ARGB color of the filled part while disabled
     * @param backgroundColor ARGB color of the track background while disabled
     * @return this component
     */
    public UISliderComponent disabledColors(int fillColor, int backgroundColor)
    {
        this.change("DisabledFillColor", "DisabledBackgroundColor");

        this.disabledFillColor = fillColor;
        this.disabledBackgroundColor = backgroundColor;

        return this;
    }

    /**
     * Set the color of the draggable knob of this slider in ARGB
     * ({@code 0xAARRGGBB}) format. When not set, the knob is drawn white.
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var slider = ui.slider(0, 100, 50).knobColor(0xfff1c40f);
     *
     *     slider.id("volume").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the slider knob
     * @return this component
     */
    public UISliderComponent knobColor(int color)
    {
        this.change("KnobColor");

        this.knobColor = color;

        return this;
    }

    /**
     * Set the color of the label drawn inside this slider in ARGB
     * ({@code 0xAARRGGBB}) format. When not set, the label is drawn white.
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var slider = ui.slider(0, 100, 50).label("Volume").textColor(0xfff1f1f1);
     *
     *     slider.id("volume").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the label text
     * @return this component
     */
    public UISliderComponent textColor(int color)
    {
        this.change("TextColor");

        this.textColor = color;

        return this;
    }

    @Override
    @DiscardMethod
    protected int getDefaultUpdateDelay()
    {
        return UIComponent.DELAY;
    }

    /**
     * Create the underlying client-side slider GUI element for the given Minecraft client and UI context. This is an internal client method called when the UI screen is built, and slider changes are written to the UI context data under the component's ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var slider = ui.slider(0, 100, 50).step(5).label("Volume");
     *
     *     slider.id("volume").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var data = c.getSubject().getUIContext().getData();
     *
     *     c.send("Volume: " + data.getDouble("volume"));
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiSliderElement element = new GuiSliderElement(mc);

        element.callback = (v) ->
        {
            this.value = v;

            if (!this.id.isEmpty())
            {
                context.data.putDouble(this.id, v);
                context.dirty(this.id, this.updateDelay);
            }
        };

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Environment(EnvType.CLIENT)
    private void applyTo(GuiSliderElement element)
    {
        element.min = this.min;
        element.max = this.max;
        element.step = this.step;
        element.label = this.label;
        element.fillColor = this.fillColor;
        element.backgroundColor = this.backgroundColor;
        element.hoverFillColor = this.hoverFillColor;
        element.hoverBackgroundColor = this.hoverBackgroundColor;
        element.disabledFillColor = this.disabledFillColor;
        element.disabledBackgroundColor = this.disabledBackgroundColor;
        element.knobColor = this.knobColor;
        element.textColor = this.textColor;
        element.setValueInternal(this.value);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiSliderElement slider)
        {
            this.applyTo(slider);
        }
    }

    /**
     * Write the current slider value of this component as a double into the given NBT compound under the component's ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var slider = mappet.createUI(c, "handler").slider(0, 100, 50);
     *     var tag = mappet.createCompound();
     *
     *     slider.id("volume");
     *     slider.populateData(tag.getNbtCompound());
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
            tag.putDouble(this.id, this.value);
        }
    }

    /**
     * Serialize this component and its slider settings (min, max, value, step, label and colors) into the given NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var slider = mappet.createUI(c, "handler").slider(0, 100, 50);
     *     var tag = mappet.createCompound();
     *
     *     slider.min(0).max(100).value(75).step(5).label("Volume").colors(0xff3fa34d, 0x88000000);
     *     slider.id("volume");
     *     slider.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putDouble("Min", this.min);
        tag.putDouble("Max", this.max);
        tag.putDouble("Value", this.value);
        tag.putDouble("Step", this.step);
        tag.putString("Label", this.label);
        tag.putInt("FillColor", this.fillColor);
        tag.putInt("Background", this.backgroundColor);

        if (this.hoverFillColor != null)
        {
            tag.putInt("HoverFillColor", this.hoverFillColor);
        }
        if (this.hoverBackgroundColor != null)
        {
            tag.putInt("HoverBackgroundColor", this.hoverBackgroundColor);
        }
        if (this.disabledFillColor != null)
        {
            tag.putInt("DisabledFillColor", this.disabledFillColor);
        }
        if (this.disabledBackgroundColor != null)
        {
            tag.putInt("DisabledBackgroundColor", this.disabledBackgroundColor);
        }
        if (this.knobColor != null)
        {
            tag.putInt("KnobColor", this.knobColor);
        }
        if (this.textColor != null)
        {
            tag.putInt("TextColor", this.textColor);
        }
    }

    /**
     * Load this component's slider settings (min, max, value, step, label and colors) from the given NBT compound when those fields are present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var slider = mappet.createUI(c, "handler").slider(0, 1, 0);
     *     var tag = mappet.createCompound();
     *
     *     tag.setDouble("Min", 0);
     *     tag.setDouble("Max", 100);
     *     tag.setDouble("Value", 75);
     *     tag.setDouble("Step", 5);
     *     tag.setString("Label", "Volume");
     *     slider.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded value: " + slider.value);
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Min"))
        {
            this.min = tag.getDouble("Min");
        }
        if (tag.contains("Max"))
        {
            this.max = tag.getDouble("Max");
        }
        if (tag.contains("Value"))
        {
            this.value = tag.getDouble("Value");
        }
        if (tag.contains("Step"))
        {
            this.step = tag.getDouble("Step");
        }
        if (tag.contains("Label"))
        {
            this.label = tag.getString("Label");
        }
        if (tag.contains("FillColor"))
        {
            this.fillColor = tag.getInt("FillColor");
        }
        if (tag.contains("Background"))
        {
            this.backgroundColor = tag.getInt("Background");
        }
        if (tag.contains("HoverFillColor"))
        {
            this.hoverFillColor = tag.getInt("HoverFillColor");
        }
        if (tag.contains("HoverBackgroundColor"))
        {
            this.hoverBackgroundColor = tag.getInt("HoverBackgroundColor");
        }
        if (tag.contains("DisabledFillColor"))
        {
            this.disabledFillColor = tag.getInt("DisabledFillColor");
        }
        if (tag.contains("DisabledBackgroundColor"))
        {
            this.disabledBackgroundColor = tag.getInt("DisabledBackgroundColor");
        }
        if (tag.contains("KnobColor"))
        {
            this.knobColor = tag.getInt("KnobColor");
        }
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }
    }
}
