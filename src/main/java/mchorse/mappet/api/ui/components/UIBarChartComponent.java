package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiBarChartElement;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtList;

import java.util.ArrayList;
import java.util.List;

/**
 * Bar chart UI component.
 *
 * <p>Displays a series of numeric values as a bar chart. Each value is
 * normalized against the configured {@link #min} and {@link #max} range and
 * clamped to {@code 0..1}, then drawn as a bar whose length represents the
 * normalized value. Bars are drawn vertically (growing upward from the bottom
 * edge) by default, or horizontally (growing to the right from the left edge)
 * when {@link #horizontal} is enabled. The gap between bars, the fill and
 * background colors and an optional label drawn centered at the top of the
 * chart can also be customized.</p>
 *
 * <p>The component is display-only and does not take user input. When an ID is
 * assigned, the current values are written into the UI context data as an NBT
 * list of doubles under that ID.</p>
 *
 * <p>Create it through {@code ui.barChart(...)} on a UI builder obtained with
 * {@code mappet.createUI(...)}, configure its range, colors, spacing,
 * orientation and label, position it with layout methods and open the UI on
 * the player.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var chart = ui.barChart([10, 25, 40, 15]).id("stats")
 *         .min(0).max(50).colors(0xff3fa34d, 0x88000000)
 *         .spacing(4).label("Resources").showLabel(true);
 *
 *     chart.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UIBarChartComponent extends UIComponent
{
    public List<Double> values = new ArrayList<Double>();
    public double min = 0;
    public double max = 1;
    public int fillColor = 0xff3fa34d;
    public int backgroundColor = 0x88000000;
    public int spacing = 2;
    public boolean horizontal = false;
    public String label = "";
    public boolean showLabel = true;

    /**
     * Replace the bars displayed by this chart with the given values. Each
     * value becomes one bar, normalized against {@link #min} and {@link #max};
     * values outside of that range are clamped to a zero-length or full-length
     * bar. Passing no values clears the chart. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.barChart().id("stats").values(10, 25, 40, 15)
     *         .min(0).max(50).label("Resources");
     *
     *     chart.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values numeric values to display, one per bar
     * @return this component
     */
    public UIBarChartComponent values(double... values)
    {
        this.change("Values");

        this.values.clear();

        if (values != null)
        {
            for (double value : values)
            {
                this.values.add(value);
            }
        }

        return this;
    }

    /**
     * Replace the bars displayed by this chart with the values from the given
     * list. Each list element becomes one bar, normalized against {@link #min}
     * and {@link #max}. Passing {@code null} or an empty list clears the
     * chart. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var data = [10, 25, 40, 15];
     *     var chart = ui.barChart().id("stats").values(data)
     *         .min(0).max(50).horizontal(true).label("Resources");
     *
     *     chart.rxy(0.5, 0.5).wh(180, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values list of numeric values to display, one per bar
     * @return this component
     */
    public UIBarChartComponent values(List<Double> values)
    {
        this.change("Values");

        this.values.clear();

        if (values != null)
        {
            for (Object value : values)
            {
                if (value instanceof Number)
                {
                    this.values.add(((Number) value).doubleValue());
                }
                else if (value instanceof CharSequence)
                {
                    try
                    {
                        this.values.add(Double.parseDouble(value.toString().trim()));
                    }
                    catch (NumberFormatException ignored)
                    {}
                }
            }
        }

        return this;
    }

    /**
     * Get the mutable list of values currently displayed by this chart. Each
     * element corresponds to one bar. The returned list is the live backing
     * list, so modifying it directly does not notify the UI; prefer
     * {@link #values(List)} when updating the chart through the UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.barChart([10, 25, 40, 15]).id("stats");
     *     var values = chart.getValues();
     *
     *     c.send("Bars: " + values.size() + ", first: " + values.get(0));
     *     chart.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return list of values displayed by this chart
     */
    public List<Double> getValues()
    {
        return this.values;
    }

    /**
     * Set the lower bound of the chart's value range. Values at or below this
     * bound produce zero-length bars, and the value is used to normalize every
     * bar together with {@link #max}. The default minimum is 0. Returns this
     * component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.barChart([10, 25, 40, 15]).id("stats")
     *         .min(0).max(50).label("Resources");
     *
     *     chart.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param min lower bound of the value range
     * @return this component
     */
    public UIBarChartComponent min(double min)
    {
        this.change("Min");

        this.min = min;

        return this;
    }

    /**
     * Set the upper bound of the chart's value range. Values at or above this
     * bound produce full-length bars, and the value is used to normalize every
     * bar together with {@link #min}. The default maximum is 1. Returns this
     * component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.barChart([10, 25, 40, 15]).id("stats")
     *         .min(0).max(50).label("Resources");
     *
     *     chart.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param max upper bound of the value range
     * @return this component
     */
    public UIBarChartComponent max(double max)
    {
        this.change("Max");

        this.max = max;

        return this;
    }

    /**
     * Set the fill and background colors of the bar chart in ARGB
     * ({@code 0xAARRGGBB}) format. The fill color is used for every bar and the
     * background color is painted behind the entire chart. The defaults are
     * {@code 0xff3fa34d} for the bars and {@code 0x88000000} for the
     * background. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.barChart([10, 25, 40, 15]).id("stats")
     *         .colors(0xff3fa34d, 0x88000000).label("Resources");
     *
     *     chart.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param fillColor ARGB color of the bars
     * @param backgroundColor ARGB color painted behind the chart
     * @return this component
     */
    public UIBarChartComponent colors(int fillColor, int backgroundColor)
    {
        this.change("FillColor", "Background");

        this.fillColor = fillColor;
        this.backgroundColor = backgroundColor;

        return this;
    }

    /**
     * Set the gap in pixels left between adjacent bars. Negative values are
     * clamped to 0. The default spacing is 2 pixels. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.barChart([10, 25, 40, 15]).id("stats")
     *         .spacing(6).label("Resources");
     *
     *     chart.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param spacing gap between bars in pixels, clamped to at least 0
     * @return this component
     */
    public UIBarChartComponent spacing(int spacing)
    {
        this.change("Spacing");

        this.spacing = Math.max(0, spacing);

        return this;
    }

    /**
     * Set whether the bars are drawn horizontally instead of vertically. By
     * default the chart is vertical and bars grow upward from the bottom edge;
     * when set to {@code true} the bars grow to the right from the left edge
     * and are stacked from top to bottom. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.barChart([10, 25, 40, 15]).id("stats")
     *         .horizontal(true).label("Resources");
     *
     *     chart.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param horizontal true to draw horizontal bars, false for vertical bars
     * @return this component
     */
    public UIBarChartComponent horizontal(boolean horizontal)
    {
        this.change("Horizontal");

        this.horizontal = horizontal;

        return this;
    }

    /**
     * Set the label text drawn centered at the top of the chart. When the label
     * is visible, the bars are laid out in the space below it. Passing
     * {@code null} clears the label. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.barChart([10, 25, 40, 15]).id("stats")
     *         .label("Resources");
     *
     *     chart.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param label label text, or {@code null} to clear it
     * @return this component
     */
    public UIBarChartComponent label(String label)
    {
        this.change("Label");

        this.label = label == null ? "" : label;

        return this;
    }

    /**
     * Set whether the label is drawn at the top of the chart. Enabled by
     * default; when disabled, the label is hidden and the bars use the whole
     * element area. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.barChart([10, 25, 40, 15]).id("stats")
     *         .label("Resources").showLabel(false);
     *
     *     chart.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param show true to draw the label, false to hide it
     * @return this component
     */
    public UIBarChartComponent showLabel(boolean show)
    {
        this.change("ShowLabel");

        this.showLabel = show;

        return this;
    }

    /**
     * Create the underlying client-side bar chart GUI element for the given
     * Minecraft client and UI context. This internal client method is called
     * when the UI screen is built and returns the bar chart configured with
     * this component's values, range, colors, spacing, orientation, label and
     * layout properties.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.barChart([10, 25, 40, 15]).id("stats")
     *         .min(0).max(50).label("Resources");
     *
     *     chart.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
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
        GuiBarChartElement element = new GuiBarChartElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Environment(EnvType.CLIENT)
    private void applyTo(GuiBarChartElement element)
    {
        element.values.clear();
        element.values.addAll(this.values);
        element.min = this.min;
        element.max = this.max;
        element.fillColor = this.fillColor;
        element.backgroundColor = this.backgroundColor;
        element.spacing = Math.max(0, this.spacing);
        element.horizontal = this.horizontal;
        element.label = this.label == null ? "" : this.label;
        element.showLabel = this.showLabel;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiBarChartElement chart)
        {
            if (key.equals("Values"))
            {
                chart.values.clear();
                chart.values.addAll(this.values);
            }
            else if (key.equals("Min"))
            {
                chart.min = this.min;
            }
            else if (key.equals("Max"))
            {
                chart.max = this.max;
            }
            else if (key.equals("FillColor"))
            {
                chart.fillColor = this.fillColor;
            }
            else if (key.equals("Background"))
            {
                chart.backgroundColor = this.backgroundColor;
            }
            else if (key.equals("Spacing"))
            {
                chart.spacing = Math.max(0, this.spacing);
            }
            else if (key.equals("Horizontal"))
            {
                chart.horizontal = this.horizontal;
            }
            else if (key.equals("Label"))
            {
                chart.label = this.label == null ? "" : this.label;
            }
            else if (key.equals("ShowLabel"))
            {
                chart.showLabel = this.showLabel;
            }

            if (key.equals("Values") || key.equals("Spacing") || key.equals("Horizontal")
                || key.equals("X") || key.equals("Y") || key.equals("W") || key.equals("H"))
            {
                chart.resize();
            }
        }
    }

    /**
     * Write the chart's current values into the given NBT compound under the
     * component's ID as an NBT list of doubles when the ID is not empty, so the
     * UI handler can read them from the UI context data. Also populates the
     * base component data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var chart = ui.barChart([10, 25, 40, 15]).id("stats");
     *     var tag = mappet.createCompound();
     *
     *     chart.populateData(tag.getNbtCompound());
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
            NbtList list = new NbtList();

            for (Double value : this.values)
            {
                list.add(NbtDouble.of(value == null ? 0 : value));
            }

            tag.put(this.id, list);
        }
    }

    /**
     * Serialize this component and its bar chart settings ({@code Values},
     * {@code Min}, {@code Max}, {@code FillColor}, {@code Background},
     * {@code Spacing}, {@code Horizontal}, {@code Label} and
     * {@code ShowLabel}) into the given NBT compound. The values are stored as
     * an NBT list of doubles under the {@code Values} key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var chart = ui.barChart([10, 25, 40, 15]).id("stats");
     *     var tag = mappet.createCompound();
     *
     *     chart.min(0).max(50).colors(0xff3fa34d, 0x88000000).spacing(4)
     *         .horizontal(false).label("Resources").showLabel(true);
     *     chart.serializeNBT(tag.getNbtCompound());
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

        NbtList list = new NbtList();

        for (Double value : this.values)
        {
            list.add(NbtDouble.of(value == null ? 0 : value));
        }

        if (!list.isEmpty() || this.changedProperties.contains("Values"))
        {
            tag.put("Values", list);
        }

        tag.putDouble("Min", this.min);
        tag.putDouble("Max", this.max);
        tag.putInt("FillColor", this.fillColor);
        tag.putInt("Background", this.backgroundColor);
        tag.putInt("Spacing", this.spacing);
        tag.putBoolean("Horizontal", this.horizontal);
        tag.putString("Label", this.label);
        tag.putBoolean("ShowLabel", this.showLabel);
    }

    /**
     * Load this component's bar chart settings from the given NBT compound when
     * the corresponding keys ({@code Values}, {@code Min}, {@code Max},
     * {@code FillColor}, {@code Background}, {@code Spacing},
     * {@code Horizontal}, {@code Label} and {@code ShowLabel}) are present.
     * Missing keys leave the current values unchanged, and {@code Values} is
     * read as an NBT list of doubles, replacing the current bars.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var chart = mappet.createUI(c, "handler").barChart().id("stats");
     *     var tag = mappet.createCompound();
     *     var values = tag.getOrCreateList("Values");
     *
     *     values.addDouble(10);
     *     values.addDouble(25);
     *     values.addDouble(40);
     *     values.addDouble(15);
     *     tag.setDouble("Min", 0);
     *     tag.setDouble("Max", 50);
     *     tag.setInt("FillColor", 0xff3fa34d);
     *     tag.setInt("Background", 0x88000000);
     *     tag.setInt("Spacing", 4);
     *     tag.setBoolean("Horizontal", false);
     *     tag.setString("Label", "Resources");
     *     tag.setBoolean("ShowLabel", true);
     *     chart.deserializeNBT(tag.getNbtCompound());
     *     c.send("Bars: " + chart.getValues().size());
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

        if (tag.contains("Values"))
        {
            this.values.clear();

            NbtList list = tag.getList("Values", Constants.NBT.TAG_DOUBLE);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                this.values.add(list.getDouble(i));
            }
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
        if (tag.contains("Spacing"))
        {
            this.spacing = Math.max(0, tag.getInt("Spacing"));
        }
        if (tag.contains("Horizontal"))
        {
            this.horizontal = tag.getBoolean("Horizontal");
        }
        if (tag.contains("Label"))
        {
            this.label = tag.getString("Label");
        }
        if (tag.contains("ShowLabel"))
        {
            this.showLabel = tag.getBoolean("ShowLabel");
        }
    }
}
