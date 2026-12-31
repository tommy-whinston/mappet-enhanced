package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiProgressRingElement;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

/**
 * Circular progress ring UI component.
 *
 * <p>Displays a value between {@link #min} and {@link #max} (both default to
 * {@code 0..1}) as a ring with a colored arc that fills clockwise starting from
 * the top of the element. The ring thickness, fill and background colors and an
 * optional centered label can be customized. When an ID is assigned, the
 * current value is written to the UI context data as a number.</p>
 *
 * <p>Create it through {@code ui.progressRing(...)} on a UI builder obtained
 * with {@code mappet.createUI(...)}, configure its range, colors, thickness and
 * label, position it with layout methods and open the UI on the player.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var ring = ui.progressRing(0.75).id("progress").colors(0xff3fa34d, 0x88000000)
 *         .thickness(6).label("75%");
 *
 *     ring.rxy(0.5, 0.5).wh(80, 80).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UIProgressRingComponent extends UIComponent
{
    public double value;
    public double min = 0;
    public double max = 1;
    public int fillColor = 0xff3fa34d;
    public int backgroundColor = 0x88000000;
    public Integer hoverFillColor;
    public Integer hoverBackgroundColor;
    public Integer disabledFillColor;
    public Integer disabledBackgroundColor;
    public Integer textColor;
    public int thickness = 4;
    public String label = "";
    public boolean showLabel = true;

    /**
     * Set the current value displayed by the progress ring. The value is
     * normally between the configured minimum and maximum; when the component
     * has an ID, this value is written to the UI context data. Returns this
     * component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var ring = ui.progressRing().id("progress").value(0.75).label("75%");
     *
     *     ring.rxy(0.5, 0.5).wh(80, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param value current value
     * @return this component
     */
    public UIProgressRingComponent value(double value)
    {
        this.change("Value");

        this.value = value;

        return this;
    }

    /**
     * Set the lower bound of the progress ring's value range. The default
     * minimum is 0. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var ring = ui.progressRing().id("progress").min(10).max(50).value(30).label("30");
     *
     *     ring.rxy(0.5, 0.5).wh(80, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param min lower bound of the value range
     * @return this component
     */
    public UIProgressRingComponent min(double min)
    {
        this.change("Min");

        this.min = min;

        return this;
    }

    /**
     * Set the upper bound of the progress ring's value range. The default
     * maximum is 1. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var ring = ui.progressRing(75).id("progress").max(100).label("Mana");
     *
     *     ring.rxy(0.5, 0.5).wh(80, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param max upper bound of the value range
     * @return this component
     */
    public UIProgressRingComponent max(double max)
    {
        this.change("Max");

        this.max = max;

        return this;
    }

    /**
     * Set the fill and background colors of the progress ring in ARGB
     * ({@code 0xAARRGGBB}) format. The defaults are {@code 0xff3fa34d} for the
     * filled arc and {@code 0x88000000} for the remaining part of the ring.
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var ring = ui.progressRing(0.5).id("progress").colors(0xffe74c3c, 0x88000000);
     *
     *     ring.rxy(0.5, 0.5).wh(80, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param fillColor ARGB color of the filled arc
     * @param backgroundColor ARGB color of the unfilled part of the ring
     * @return this component
     */
    public UIProgressRingComponent colors(int fillColor, int backgroundColor)
    {
        this.change("FillColor", "Background");

        this.fillColor = fillColor;
        this.backgroundColor = backgroundColor;

        return this;
    }

    /**
     * Set the fill and background colors used while the cursor hovers over
     * the progress ring, in ARGB ({@code 0xAARRGGBB}) format. Returns this
     * component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var ring = ui.progressRing(0.75).colors(0xff3fa34d, 0x88000000)
     *         .hoverColors(0xff66ff66, 0xaa333333);
     *
     *     ring.id("progress").rxy(0.5, 0.5).wh(80, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param fillColor ARGB color of the filled arc while hovered
     * @param backgroundColor ARGB color of the unfilled part of the ring while hovered
     * @return this component
     */
    public UIProgressRingComponent hoverColors(int fillColor, int backgroundColor)
    {
        this.change("HoverFillColor", "HoverBackgroundColor");

        this.hoverFillColor = fillColor;
        this.hoverBackgroundColor = backgroundColor;

        return this;
    }

    /**
     * Set the fill and background colors used while the progress ring is
     * disabled through {@code enabled(false)}, in ARGB ({@code 0xAARRGGBB})
     * format. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var ring = ui.progressRing(0.75).colors(0xff3fa34d, 0x88000000)
     *         .disabledColors(0xff555555, 0x88000000).enabled(false);
     *
     *     ring.id("progress").rxy(0.5, 0.5).wh(80, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param fillColor ARGB color of the filled arc while disabled
     * @param backgroundColor ARGB color of the unfilled part of the ring while disabled
     * @return this component
     */
    public UIProgressRingComponent disabledColors(int fillColor, int backgroundColor)
    {
        this.change("DisabledFillColor", "DisabledBackgroundColor");

        this.disabledFillColor = fillColor;
        this.disabledBackgroundColor = backgroundColor;

        return this;
    }

    /**
     * Set the color of the label drawn in the center of this progress ring in
     * ARGB ({@code 0xAARRGGBB}) format. When not set, the label is drawn
     * white. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var ring = ui.progressRing(0.75).label("75%").textColor(0xfff1f1f1);
     *
     *     ring.id("progress").rxy(0.5, 0.5).wh(80, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the label text
     * @return this component
     */
    public UIProgressRingComponent textColor(int color)
    {
        this.change("TextColor");

        this.textColor = color;

        return this;
    }

    /**
     * Set the thickness of the progress ring in pixels. Values below
     * {@code 1} are clamped to {@code 1} so the ring is always visible. The
     * default thickness is 4. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var ring = ui.progressRing(0.75).id("progress").thickness(6).label("75%");
     *
     *     ring.rxy(0.5, 0.5).wh(80, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param thickness ring thickness in pixels, clamped to at least 1
     * @return this component
     */
    public UIProgressRingComponent thickness(int thickness)
    {
        this.change("Thickness");

        this.thickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the text label displayed in the center of the progress ring.
     * Passing {@code null} clears the label. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var ring = ui.progressRing(0.5).id("progress").label("Loading...");
     *
     *     ring.rxy(0.5, 0.5).wh(80, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param label label text, or {@code null} to clear it
     * @return this component
     */
    public UIProgressRingComponent label(String label)
    {
        this.change("Label");

        this.label = label == null ? "" : label;

        return this;
    }

    /**
     * Set whether the label is drawn in the center of the progress ring.
     * Enabled by default. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var ring = ui.progressRing(0.5).id("progress").label("Loading...").showLabel(false);
     *
     *     ring.rxy(0.5, 0.5).wh(80, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param show true to draw the label, false to hide it
     * @return this component
     */
    public UIProgressRingComponent showLabel(boolean show)
    {
        this.change("ShowLabel");

        this.showLabel = show;

        return this;
    }

    /**
     * Create the underlying client-side progress ring GUI element for the
     * given Minecraft client and UI context. This internal client method is
     * called when the UI screen is built and returns the progress ring
     * configured with this component's value, range, colors, thickness, label
     * and layout properties.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var ring = ui.progressRing(0.75).id("progress").label("75%");
     *
     *     ring.rxy(0.5, 0.5).wh(80, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to create and register the component
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiProgressRingElement element = new GuiProgressRingElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Environment(EnvType.CLIENT)
    private void applyTo(GuiProgressRingElement element)
    {
        element.value = this.value;
        element.min = this.min;
        element.max = this.max;
        element.fillColor = this.fillColor;
        element.backgroundColor = this.backgroundColor;
        element.hoverFillColor = this.hoverFillColor;
        element.hoverBackgroundColor = this.hoverBackgroundColor;
        element.disabledFillColor = this.disabledFillColor;
        element.disabledBackgroundColor = this.disabledBackgroundColor;
        element.textColor = this.textColor;
        element.thickness = Math.max(1, this.thickness);
        element.label = this.label == null ? "" : this.label;
        element.showLabel = this.showLabel;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiProgressRingElement ring)
        {
            if (key.equals("Value"))
            {
                ring.value = this.value;
            }
            else if (key.equals("Min"))
            {
                ring.min = this.min;
            }
            else if (key.equals("Max"))
            {
                ring.max = this.max;
            }
            else if (key.equals("FillColor"))
            {
                ring.fillColor = this.fillColor;
            }
            else if (key.equals("Background"))
            {
                ring.backgroundColor = this.backgroundColor;
            }
            else if (key.equals("Thickness"))
            {
                ring.thickness = Math.max(1, this.thickness);
            }
            else if (key.equals("Label"))
            {
                ring.label = this.label == null ? "" : this.label;
            }
            else if (key.equals("ShowLabel"))
            {
                ring.showLabel = this.showLabel;
            }
            else if (key.equals("HoverFillColor"))
            {
                ring.hoverFillColor = this.hoverFillColor;
            }
            else if (key.equals("HoverBackgroundColor"))
            {
                ring.hoverBackgroundColor = this.hoverBackgroundColor;
            }
            else if (key.equals("DisabledFillColor"))
            {
                ring.disabledFillColor = this.disabledFillColor;
            }
            else if (key.equals("DisabledBackgroundColor"))
            {
                ring.disabledBackgroundColor = this.disabledBackgroundColor;
            }
            else if (key.equals("TextColor"))
            {
                ring.textColor = this.textColor;
            }
        }
    }

    /**
     * Write the current progress ring value into the given NBT compound under
     * the component's ID as a double, so the UI handler can read it from the UI
     * context data. Also populates the base component data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var ring = ui.progressRing(0.75).id("progress");
     *     var tag = mappet.createCompound();
     *
     *     ring.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with the component data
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
     * Serialize this component and its progress ring settings ({@code Value},
     * {@code Min}, {@code Max}, {@code FillColor}, {@code Background},
     * {@code Thickness}, {@code Label} and {@code ShowLabel}) into the given
     * NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var ring = ui.progressRing(0.5).id("progress");
     *     var tag = mappet.createCompound();
     *
     *     ring.min(0).max(100).value(75).colors(0xff3fa34d, 0x88000000).thickness(6).label("Health").showLabel(true);
     *     ring.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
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

        tag.putDouble("Value", this.value);
        tag.putDouble("Min", this.min);
        tag.putDouble("Max", this.max);
        tag.putInt("FillColor", this.fillColor);
        tag.putInt("Background", this.backgroundColor);
        tag.putInt("Thickness", this.thickness);
        tag.putString("Label", this.label);
        tag.putBoolean("ShowLabel", this.showLabel);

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
        if (this.textColor != null)
        {
            tag.putInt("TextColor", this.textColor);
        }
    }

    /**
     * Load this component's progress ring settings from the given NBT
     * compound when the {@code Value}, {@code Min}, {@code Max},
     * {@code FillColor}, {@code Background}, {@code Thickness}, {@code Label}
     * and {@code ShowLabel} fields are present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ring = mappet.createUI(c, "handler").progressRing().id("progress");
     *     var tag = mappet.createCompound();
     *
     *     tag.setDouble("Value", 75);
     *     tag.setDouble("Min", 0);
     *     tag.setDouble("Max", 100);
     *     tag.setInt("FillColor", 0xff3fa34d);
     *     tag.setInt("Background", 0x88000000);
     *     tag.setInt("Thickness", 6);
     *     tag.setString("Label", "Health");
     *     tag.setBoolean("ShowLabel", true);
     *     ring.deserializeNBT(tag.getNbtCompound());
     *     c.send("Value: " + ring.value + ", max: " + ring.max + ", thickness: " + ring.thickness);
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

        if (tag.contains("Value"))
        {
            this.value = tag.getDouble("Value");
        }
        if (tag.contains("Min"))
        {
            this.min = tag.getDouble("Min");
        }
        if (tag.contains("Max"))
        {
            this.max = tag.getDouble("Max");
        }
        if (tag.contains("FillColor"))
        {
            this.fillColor = tag.getInt("FillColor");
        }
        if (tag.contains("Background"))
        {
            this.backgroundColor = tag.getInt("Background");
        }
        if (tag.contains("Thickness"))
        {
            this.thickness = tag.getInt("Thickness");
        }
        if (tag.contains("Label"))
        {
            this.label = tag.getString("Label");
        }
        if (tag.contains("ShowLabel"))
        {
            this.showLabel = tag.getBoolean("ShowLabel");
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
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }
    }
}
