package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Line chart UI component.
 *
 * <p>Displays a series of numeric values as a line chart with optional area
 * fill, points, horizontal and vertical grid lines, axes, a title, X axis
 * labels and per-point value labels. Values are normalized against the
 * configured {@link #min} and {@link #max} range and clamped to {@code 0..1}.
 * Values are spaced evenly along the X axis between the left and right edges of
 * the plot area.</p>
 *
 * <p>The component is display-only and does not take user input. When an ID is
 * assigned, the current values are written into the UI context data as an NBT
 * list of doubles under that ID.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var chart = ui.lineChart([10, 25, 40, 15, 30]).id("stats")
 *         .min(0).max(50).label("Resources")
 *         .labels("Mon", "Tue", "Wed", "Thu", "Fri")
 *         .showValues(true).smooth(true);
 *
 *     chart.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UILineChartComponent extends UIComponent
{
    /** Values displayed by the line chart, one per point. */
    public List<Double> values = new ArrayList<Double>();
    /** Optional X axis labels aligned with values by index. */
    public List<String> labels = new ArrayList<String>();
    /** Lower bound of the value range. */
    public double min = 0;
    /** Upper bound of the value range. */
    public double max = 1;
    /** Optional ARGB color of the area fill under the line. */
    public Integer fillColor = 0x554c8dff;
    /** Optional second ARGB fill color used for a vertical gradient toward the bottom. */
    public Integer fillColor2;
    /** ARGB color of the chart line. */
    public int lineColor = 0xff4c8dff;
    /** Thickness of the chart line in pixels. */
    public int lineThickness = 2;
    /** Optional ARGB color of the data points. */
    public Integer pointColor = 0xff9ec5ff;
    /** Radius of the data points in pixels; zero hides them. */
    public int pointRadius = 2;
    /** Optional ARGB color of the grid lines. */
    public Integer gridColor = 0x334a5a78;
    /** Number of horizontal grid divisions; zero disables the grid. */
    public int gridLines = 3;
    /** Optional ARGB color of the X and Y axis lines. */
    public Integer axisColor = 0xaa5a667a;
    /** ARGB background color painted behind the entire chart. */
    public int backgroundColor = 0xcc12161e;
    /** Optional ARGB color of the chart border. */
    public Integer borderColor = 0xff2e3747;
    /** Border thickness in pixels; zero disables the border. */
    public int borderThickness = 1;
    /** Title text drawn centered at the top of the chart. */
    public String label = "";
    /** Whether the title is drawn. */
    public boolean showLabel = true;
    /** Optional ARGB color of the title and X axis labels. */
    public Integer labelColor;
    /** Whether the title, X labels and value labels are drawn with a shadow. */
    public boolean labelShadow = true;
    /** Whether numeric values are drawn next to each data point. */
    public boolean showValues = false;
    /** Optional ARGB color of the numeric value labels. */
    public Integer valueColor;
    /** Whether the line and fill use smooth Catmull-Rom interpolation. */
    public boolean smooth = false;

    /**
     * Replace the points displayed by this chart with the given values. Each
     * value becomes one point; passing no values clears the chart. Returns
     * this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.lineChart().id("stats").values(10, 25, 40, 15).min(0).max(50);
     *
     *     chart.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values numeric values to display, one per point
     * @return this component
     */
    public UILineChartComponent values(double... values)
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
     * Replace the points displayed by this chart with the values from the given
     * list. List elements may be numbers or numeric strings; non-numeric
     * entries are skipped. Passing {@code null} or an empty list clears the
     * chart. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var data = [10, 25, 40, 15];
     *     var chart = ui.lineChart().id("stats").values(data).min(0).max(50);
     *
     *     chart.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param values list of numeric values to display
     * @return this component
     */
    public UILineChartComponent values(List<Double> values)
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
     * Get the live mutable list of values displayed by this chart. Modifying
     * the returned list does not notify the UI by itself; prefer
     * {@link #values(List)} when updating the chart through the UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var chart = mappet.createUI(c, "handler").lineChart([10, 25, 40]).id("stats");
     *
     *     c.send("Points: " + chart.getValues().size());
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
     * Replace the X axis labels displayed under the chart. Labels are aligned
     * with values by index; extra labels are ignored and missing labels are
     * skipped. Passing no labels clears them. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.lineChart([10, 25, 40]).labels("A", "B", "C");
     *
     *     chart.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param labels X axis labels aligned with values
     * @return this component
     */
    public UILineChartComponent labels(String... labels)
    {
        this.change("Labels");

        this.labels.clear();

        if (labels != null)
        {
            for (String label : labels)
            {
                this.labels.add(label == null ? "" : label);
            }
        }

        return this;
    }

    /**
     * Replace the X axis labels from the given list. Each element is converted
     * to a string; {@code null} elements become empty strings. Passing
     * {@code null} or an empty list clears the labels. Returns this component
     * for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var days = ["Mon", "Tue", "Wed"];
     *     var chart = ui.lineChart([10, 25, 40]).labels(days);
     *
     *     chart.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param labels list of X axis labels
     * @return this component
     */
    public UILineChartComponent labels(List<String> labels)
    {
        this.change("Labels");

        this.labels.clear();

        if (labels != null)
        {
            for (Object label : labels)
            {
                this.labels.add(label == null ? "" : label.toString());
            }
        }

        return this;
    }

    /**
     * Get the live mutable list of X axis labels assigned to this chart.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var chart = mappet.createUI(c, "handler").lineChart([10, 25]).labels("A", "B");
     *
     *     c.send("Labels: " + chart.getLabels().size());
     * }
     * }</pre>
     *
     * @return list of X axis labels
     */
    public List<String> getLabels()
    {
        return this.labels;
    }

    /**
     * Set the lower bound of the chart's value range. Values at or below this
     * bound are drawn at the bottom of the plot. The default minimum is 0.
     * Returns this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).min(0).max(50);}</pre>
     *
     * @param min lower bound of the value range
     * @return this component
     */
    public UILineChartComponent min(double min)
    {
        this.change("Min");

        this.min = min;

        return this;
    }

    /**
     * Set the upper bound of the chart's value range. Values at or above this
     * bound are drawn at the top of the plot. The default maximum is 1.
     * Returns this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).min(0).max(50);}</pre>
     *
     * @param max upper bound of the value range
     * @return this component
     */
    public UILineChartComponent max(double max)
    {
        this.change("Max");

        this.max = max;

        return this;
    }

    /**
     * Set a solid area fill color drawn under the line, in ARGB
     * ({@code 0xAARRGGBB}) format. Passing a color clears any gradient
     * previously configured with {@link #fillGradient(int, int)}. Returns this
     * component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).fillColor(0x554c8dff);}</pre>
     *
     * @param color ARGB fill color
     * @return this component
     */
    public UILineChartComponent fillColor(int color)
    {
        this.change("FillColor", "FillColor2");

        this.fillColor = color;
        this.fillColor2 = null;

        return this;
    }

    /**
     * Set a vertical gradient for the area fill under the line. The first
     * color is drawn directly under the line and fades into the second color
     * toward the bottom axis, both in ARGB ({@code 0xAARRGGBB}) format. Returns
     * this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).fillGradient(0x884c8dff, 0x004c8dff);}</pre>
     *
     * @param top ARGB fill color near the line
     * @param bottom ARGB fill color near the bottom axis
     * @return this component
     */
    public UILineChartComponent fillGradient(int top, int bottom)
    {
        this.change("FillColor", "FillColor2");

        this.fillColor = top;
        this.fillColor2 = bottom;

        return this;
    }

    /**
     * Disable the area fill under the line. Returns this component for
     * chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).noFill();}</pre>
     *
     * @return this component
     */
    public UILineChartComponent noFill()
    {
        this.change("FillColor", "FillColor2");

        this.fillColor = null;
        this.fillColor2 = null;

        return this;
    }

    /**
     * Set the line color in ARGB ({@code 0xAARRGGBB}) format. Returns this
     * component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).lineColor(0xff4c8dff);}</pre>
     *
     * @param color ARGB line color
     * @return this component
     */
    public UILineChartComponent lineColor(int color)
    {
        this.change("LineColor");

        this.lineColor = color;

        return this;
    }

    /**
     * Set the line thickness in pixels. Values below 1 are clamped to 1.
     * Returns this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).lineThickness(3);}</pre>
     *
     * @param thickness line thickness in pixels
     * @return this component
     */
    public UILineChartComponent lineThickness(int thickness)
    {
        this.change("LineThickness");

        this.lineThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the data point color in ARGB ({@code 0xAARRGGBB}) format. Returns
     * this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).pointColor(0xff9ec5ff);}</pre>
     *
     * @param color ARGB point color
     * @return this component
     */
    public UILineChartComponent pointColor(int color)
    {
        this.change("PointColor");

        this.pointColor = color;

        return this;
    }

    /**
     * Set the data point radius in pixels. Values are clamped to {@code 0..8};
     * zero hides the points. Returns this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).pointRadius(3);}</pre>
     *
     * @param radius point radius in pixels
     * @return this component
     */
    public UILineChartComponent pointRadius(int radius)
    {
        this.change("PointRadius");

        this.pointRadius = Math.max(0, Math.min(8, radius));

        return this;
    }

    /**
     * Set the grid line color in ARGB ({@code 0xAARRGGBB}) format. Grid lines
     * are only drawn when {@link #gridLines(int)} is greater than zero. Returns
     * this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).gridColor(0x334a5a78).gridLines(4);}</pre>
     *
     * @param color ARGB grid line color
     * @return this component
     */
    public UILineChartComponent gridColor(int color)
    {
        this.change("GridColor");

        this.gridColor = color;

        return this;
    }

    /**
     * Set the number of horizontal grid divisions and enable vertical grid
     * lines aligned with the data points when greater than zero. Negative
     * values are clamped to 0, disabling the grid. Returns this component for
     * chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).gridLines(4);}</pre>
     *
     * @param lines number of grid divisions
     * @return this component
     */
    public UILineChartComponent gridLines(int lines)
    {
        this.change("GridLines");

        this.gridLines = Math.max(0, lines);

        return this;
    }

    /**
     * Set the axis line color in ARGB ({@code 0xAARRGGBB}) format. The axis
     * consists of a vertical line at the left edge and a horizontal line at
     * the bottom edge of the plot area. Returns this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).axisColor(0xaa5a667a);}</pre>
     *
     * @param color ARGB axis color
     * @return this component
     */
    public UILineChartComponent axisColor(int color)
    {
        this.change("AxisColor");

        this.axisColor = color;

        return this;
    }

    /**
     * Set the chart background color in ARGB ({@code 0xAARRGGBB}) format.
     * Returns this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).backgroundColor(0xcc12161e);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UILineChartComponent backgroundColor(int color)
    {
        this.change("Background");

        this.backgroundColor = color;

        return this;
    }

    /**
     * Set the chart border color in ARGB ({@code 0xAARRGGBB}) format. The
     * border is only visible when {@link #borderThickness(int)} is greater than
     * zero. Returns this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).borderColor(0xff2e3747).borderThickness(1);}</pre>
     *
     * @param color ARGB border color
     * @return this component
     */
    public UILineChartComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the border thickness in pixels. Negative values are clamped to 0,
     * which disables the border. Returns this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UILineChartComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = Math.max(0, thickness);

        return this;
    }

    /**
     * Set the title text drawn centered at the top of the chart. Passing
     * {@code null} clears the title. Returns this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).label("Resources");}</pre>
     *
     * @param label title text, or null to clear it
     * @return this component
     */
    public UILineChartComponent label(String label)
    {
        this.change("Label");

        this.label = label == null ? "" : label;

        return this;
    }

    /**
     * Toggle visibility of the chart title. When enabled, the title is drawn
     * centered at the top of the component and the plot area is shifted below
     * it. Returns this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).label("Resources").showLabel(true);}</pre>
     *
     * @param show true to draw the title, false to hide it
     * @return this component
     */
    public UILineChartComponent showLabel(boolean show)
    {
        this.change("ShowLabel");

        this.showLabel = show;

        return this;
    }

    /**
     * Set the title and X axis label color in ARGB ({@code 0xAARRGGBB})
     * format. When not set, white is used. Returns this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).label("Resources").labelColor(0xffcfd6e4);}</pre>
     *
     * @param color ARGB text color
     * @return this component
     */
    public UILineChartComponent labelColor(int color)
    {
        this.change("LabelColor");

        this.labelColor = color;

        return this;
    }

    /**
     * Toggle the drop shadow behind the title, X labels and value labels.
     * Returns this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).label("Resources").labelShadow(false);}</pre>
     *
     * @param shadow true to draw text with a shadow, false for flat text
     * @return this component
     */
    public UILineChartComponent labelShadow(boolean shadow)
    {
        this.change("LabelShadow");

        this.labelShadow = shadow;

        return this;
    }

    /**
     * Toggle drawing the numeric value above each data point.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).showValues(true);}</pre>
     *
     * @param show true to draw value labels, false to hide them
     * @return this component
     */
    public UILineChartComponent showValues(boolean show)
    {
        this.change("ShowValues");

        this.showValues = show;

        return this;
    }

    /**
     * Set the numeric value label color in ARGB ({@code 0xAARRGGBB}) format.
     * When not set, white is used. Returns this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40]).showValues(true).valueColor(0xffcfd6e4);}</pre>
     *
     * @param color ARGB value text color
     * @return this component
     */
    public UILineChartComponent valueColor(int color)
    {
        this.change("ValueColor");

        this.valueColor = color;

        return this;
    }

    /**
     * Toggle smooth interpolation between data points. When enabled, the line
     * and area fill follow a Catmull-Rom spline instead of straight segments.
     * Returns this component for chaining.
     *
     * <pre>{@code ui.lineChart([10, 25, 40, 15]).smooth(true);}</pre>
     *
     * @param smooth true for smooth curves, false for straight segments
     * @return this component
     */
    public UILineChartComponent smooth(boolean smooth)
    {
        this.change("Smooth");

        this.smooth = smooth;

        return this;
    }

    /**
     * Create the client-side line chart element for the given Minecraft client
     * and UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var chart = ui.lineChart([10, 25, 40, 15]).id("stats").min(0).max(50).label("Resources");
     *
     *     chart.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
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
        LineChartElement element = new LineChartElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Environment(EnvType.CLIENT)
    private void applyTo(LineChartElement element)
    {
        element.values.clear();
        element.values.addAll(this.values);
        element.labels.clear();
        element.labels.addAll(this.labels);
        element.min = this.min;
        element.max = this.max;
        element.fillColor = this.fillColor;
        element.fillColor2 = this.fillColor2;
        element.lineColor = this.lineColor;
        element.lineThickness = Math.max(1, this.lineThickness);
        element.pointColor = this.pointColor;
        element.pointRadius = Math.max(0, Math.min(8, this.pointRadius));
        element.gridColor = this.gridColor;
        element.gridLines = Math.max(0, this.gridLines);
        element.axisColor = this.axisColor;
        element.backgroundColor = this.backgroundColor;
        element.borderColor = this.borderColor;
        element.borderThickness = Math.max(0, this.borderThickness);
        element.label = this.label == null ? "" : this.label;
        element.showLabel = this.showLabel;
        element.labelColor = this.labelColor;
        element.labelShadow = this.labelShadow;
        element.showValues = this.showValues;
        element.valueColor = this.valueColor;
        element.smooth = this.smooth;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof LineChartElement chart)
        {
            this.applyTo(chart);
        }
    }

    /**
     * Write the chart's current values into the given NBT compound under the
     * component's ID as an NBT list of doubles when the ID is not empty, so
     * the UI handler can read them from the UI context data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var chart = mappet.createUI(c, "handler").lineChart([10, 25, 40]).id("stats");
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
     * Serialize this line chart component and all of its values, labels and
     * styling into the given NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var chart = mappet.createUI(c, "handler").lineChart([10, 25, 40]).id("stats").min(0).max(50);
     *     var tag = mappet.createCompound();
     *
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

        NbtList values = new NbtList();

        for (Double value : this.values)
        {
            values.add(NbtDouble.of(value == null ? 0 : value));
        }

        if (!values.isEmpty() || this.changedProperties.contains("Values"))
        {
            tag.put("Values", values);
        }

        NbtList labels = new NbtList();

        for (String label : this.labels)
        {
            labels.add(NbtString.of(label == null ? "" : label));
        }

        if (!labels.isEmpty() || this.changedProperties.contains("Labels"))
        {
            tag.put("Labels", labels);
        }

        tag.putDouble("Min", this.min);
        tag.putDouble("Max", this.max);
        tag.putInt("LineColor", this.lineColor);
        tag.putInt("LineThickness", this.lineThickness);
        tag.putInt("PointRadius", this.pointRadius);
        tag.putInt("GridLines", this.gridLines);
        tag.putInt("Background", this.backgroundColor);
        tag.putInt("BorderThickness", this.borderThickness);
        tag.putString("Label", this.label);
        tag.putBoolean("ShowLabel", this.showLabel);
        tag.putBoolean("LabelShadow", this.labelShadow);
        tag.putBoolean("ShowValues", this.showValues);
        tag.putBoolean("Smooth", this.smooth);

        if (this.fillColor != null)
        {
            tag.putInt("FillColor", this.fillColor);
        }
        if (this.fillColor2 != null)
        {
            tag.putInt("FillColor2", this.fillColor2);
        }
        if (this.pointColor != null)
        {
            tag.putInt("PointColor", this.pointColor);
        }
        if (this.gridColor != null)
        {
            tag.putInt("GridColor", this.gridColor);
        }
        if (this.axisColor != null)
        {
            tag.putInt("AxisColor", this.axisColor);
        }
        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }
        if (this.labelColor != null)
        {
            tag.putInt("LabelColor", this.labelColor);
        }
        if (this.valueColor != null)
        {
            tag.putInt("ValueColor", this.valueColor);
        }
    }

    /**
     * Load this line chart component's values, labels and styling from the
     * given NBT compound when the corresponding keys are present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var chart = mappet.createUI(c, "handler").lineChart().id("stats");
     *     var tag = mappet.createCompound();
     *     var values = tag.getOrCreateList("Values");
     *
     *     values.addDouble(10);
     *     values.addDouble(25);
     *     values.addDouble(40);
     *     tag.setDouble("Min", 0);
     *     tag.setDouble("Max", 50);
     *     chart.deserializeNBT(tag.getNbtCompound());
     *     c.send("Points: " + chart.getValues().size());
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
        if (tag.contains("Labels"))
        {
            this.labels.clear();

            NbtList list = tag.getList("Labels", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                this.labels.add(list.getString(i));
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
        if (tag.contains("FillColor2"))
        {
            this.fillColor2 = tag.getInt("FillColor2");
        }
        if (tag.contains("LineColor"))
        {
            this.lineColor = tag.getInt("LineColor");
        }
        if (tag.contains("LineThickness"))
        {
            this.lineThickness = Math.max(1, tag.getInt("LineThickness"));
        }
        if (tag.contains("PointColor"))
        {
            this.pointColor = tag.getInt("PointColor");
        }
        if (tag.contains("PointRadius"))
        {
            this.pointRadius = Math.max(0, Math.min(8, tag.getInt("PointRadius")));
        }
        if (tag.contains("GridColor"))
        {
            this.gridColor = tag.getInt("GridColor");
        }
        if (tag.contains("GridLines"))
        {
            this.gridLines = Math.max(0, tag.getInt("GridLines"));
        }
        if (tag.contains("AxisColor"))
        {
            this.axisColor = tag.getInt("AxisColor");
        }
        if (tag.contains("Background"))
        {
            this.backgroundColor = tag.getInt("Background");
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(0, tag.getInt("BorderThickness"));
        }
        if (tag.contains("Label"))
        {
            this.label = tag.getString("Label");
        }
        if (tag.contains("ShowLabel"))
        {
            this.showLabel = tag.getBoolean("ShowLabel");
        }
        if (tag.contains("LabelColor"))
        {
            this.labelColor = tag.getInt("LabelColor");
        }
        if (tag.contains("LabelShadow"))
        {
            this.labelShadow = tag.getBoolean("LabelShadow");
        }
        if (tag.contains("ShowValues"))
        {
            this.showValues = tag.getBoolean("ShowValues");
        }
        if (tag.contains("ValueColor"))
        {
            this.valueColor = tag.getInt("ValueColor");
        }
        if (tag.contains("Smooth"))
        {
            this.smooth = tag.getBoolean("Smooth");
        }
    }

    private static String formatValue(double value)
    {
        if (Double.isNaN(value) || Double.isInfinite(value))
        {
            return Double.toString(value);
        }

        if (value == Math.rint(value) && Math.abs(value) < 1e15)
        {
            return Long.toString((long) value);
        }

        String text = String.format(Locale.ROOT, "%.2f", value);
        int end = text.length();

        while (end > 0 && text.charAt(end - 1) == '0')
        {
            end--;
        }

        if (end > 0 && text.charAt(end - 1) == '.')
        {
            end--;
        }

        text = text.substring(0, end);

        return "-0".equals(text) ? "0" : text;
    }

    /**
     * Client-side line chart element that renders the background, area fill,
     * grid, axes, curve, points, labels and border.
     */
    @Environment(EnvType.CLIENT)
    private static class LineChartElement extends GuiElement
    {
        public List<Double> values = new ArrayList<Double>();
        public List<String> labels = new ArrayList<String>();
        public double min = 0;
        public double max = 1;
        public Integer fillColor = 0x554c8dff;
        public Integer fillColor2;
        public int lineColor = 0xff4c8dff;
        public int lineThickness = 2;
        public Integer pointColor = 0xff9ec5ff;
        public int pointRadius = 2;
        public Integer gridColor = 0x334a5a78;
        public int gridLines = 3;
        public Integer axisColor = 0xaa5a667a;
        public int backgroundColor = 0xcc12161e;
        public Integer borderColor = 0xff2e3747;
        public int borderThickness = 1;
        public String label = "";
        public boolean showLabel = true;
        public Integer labelColor;
        public boolean labelShadow = true;
        public boolean showValues = false;
        public Integer valueColor;
        public boolean smooth = false;

        public LineChartElement(MinecraftClient mc)
        {
            super(mc);
        }

        private static int clampInt(int value, int low, int high)
        {
            return Math.max(low, Math.min(high, value));
        }

        private double interpolateY(double[] ys, boolean[] valid, int index, double t)
        {
            double p1 = ys[index];
            double p2 = ys[index + 1];

            if (!this.smooth)
            {
                return p1 + (p2 - p1) * t;
            }

            double p0 = index - 1 >= 0 && valid[index - 1] ? ys[index - 1] : p1;
            double p3 = index + 2 < ys.length && valid[index + 2] ? ys[index + 2] : p2;
            double t2 = t * t;
            double t3 = t2 * t;

            return 0.5 * ((2 * p1) + (-p0 + p2) * t
                + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t2
                + (-p0 + 3 * p1 - 3 * p2 + p3) * t3);
        }

        private void drawBrush(DrawContext draw, int plotX, int plotY, int plotW, int plotH,
            int px, int py, int color, int thickness)
        {
            int half = thickness / 2;
            int left = Math.max(plotX, px - half);
            int top = Math.max(plotY, py - half);
            int right = Math.min(plotX + plotW, px - half + thickness);
            int bottom = Math.min(plotY + plotH, py - half + thickness);

            if (right > left && bottom > top)
            {
                draw.fill(left, top, right, bottom, color);
            }
        }

        private void drawLine(DrawContext draw, int plotX, int plotY, int plotW, int plotH,
            double x1, double y1, double x2, double y2, int color, int thickness)
        {
            double dx = x2 - x1;
            double dy = y2 - y1;
            int steps = (int) Math.ceil(Math.max(Math.abs(dx), Math.abs(dy)));
            int lastX = Integer.MIN_VALUE;
            int lastY = Integer.MIN_VALUE;

            if (steps <= 0)
            {
                this.drawBrush(draw, plotX, plotY, plotW, plotH,
                    (int) Math.round(x1), (int) Math.round(y1), color, thickness);
                return;
            }

            for (int s = 0; s <= steps; s++)
            {
                double t = s / (double) steps;
                int px = (int) Math.round(x1 + dx * t);
                int py = (int) Math.round(y1 + dy * t);

                if (px == lastX && py == lastY)
                {
                    continue;
                }

                lastX = px;
                lastY = py;
                this.drawBrush(draw, plotX, plotY, plotW, plotH, px, py, color, thickness);
            }
        }

        private void drawDisc(DrawContext draw, int plotX, int plotY, int plotW, int plotH,
            int cx, int cy, int radius, int color)
        {
            for (int dy = -radius; dy <= radius; dy++)
            {
                int span = (int) Math.floor(Math.sqrt(radius * radius - dy * dy));
                int y = cy + dy;

                if (y < plotY || y >= plotY + plotH)
                {
                    continue;
                }

                int left = Math.max(plotX, cx - span);
                int right = Math.min(plotX + plotW, cx + span + 1);

                if (right > left)
                {
                    draw.fill(left, y, right, y + 1, color);
                }
            }
        }

        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                draw.fill(this.area.x, this.area.y, this.area.ex(), this.area.ey(), this.backgroundColor);

                boolean hasRenderer = this.mc != null && this.mc.textRenderer != null;
                int fontHeight = hasRenderer ? this.mc.textRenderer.fontHeight : 9;
                int titleColor = this.labelColor == null ? 0xffffffff : this.labelColor;
                int valueTextColor = this.valueColor == null ? 0xffffffff : this.valueColor;
                int y = this.area.y;
                int h = this.area.h;

                if (this.showLabel && this.label != null && !this.label.isEmpty() && hasRenderer)
                {
                    int titleWidth = this.mc.textRenderer.getWidth(this.label);
                    int titleX = this.area.x + (this.area.w - titleWidth) / 2;

                    draw.drawText(this.mc.textRenderer, this.label, titleX, y + 3, titleColor, this.labelShadow);
                    y += fontHeight + 5;
                    h -= fontHeight + 5;
                }

                int count = this.values.size();
                boolean hasXLabels = !this.labels.isEmpty();
                int padLeft = 10;
                int padRight = 10;
                int padTop = 6;
                int padBottom = hasXLabels && hasRenderer ? fontHeight + 5 : 8;
                int plotX = this.area.x + padLeft;
                int plotY = y + padTop;
                int plotW = Math.max(0, this.area.w - padLeft - padRight);
                int plotH = Math.max(0, h - padTop - padBottom);
                int plotBottom = plotY + plotH;

                if (plotW > 0 && plotH > 0)
                {
                    double[] xs = new double[count];
                    double[] ys = new double[count];
                    boolean[] valid = new boolean[count];
                    double range = this.max - this.min;
                    boolean usableRange = range > 0 && !Double.isNaN(range) && !Double.isInfinite(range);

                    for (int i = 0; i < count; i++)
                    {
                        Double value = this.values.get(i);
                        double raw = value == null ? Double.NaN : value;

                        xs[i] = count <= 1
                            ? plotX + (plotW - 1) / 2.0
                            : plotX + (plotW - 1) * (i / (double) (count - 1));

                        if (!usableRange || Double.isNaN(raw) || Double.isInfinite(raw))
                        {
                            valid[i] = false;
                            continue;
                        }

                        double ratio = (raw - this.min) / range;
                        ratio = Math.max(0, Math.min(1, ratio));
                        ys[i] = plotBottom - 1 - ratio * Math.max(0, plotH - 1);
                        valid[i] = true;
                    }

                    /* Area fill under the curve */
                    if (this.fillColor != null && count > 1)
                    {
                        for (int i = 0; i < count - 1; i++)
                        {
                            if (!valid[i] || !valid[i + 1])
                            {
                                continue;
                            }

                            double x1 = xs[i];
                            double x2 = xs[i + 1];

                            if (x2 < x1)
                            {
                                double tmp = x1;
                                x1 = x2;
                                x2 = tmp;
                            }

                            int from = clampInt((int) Math.ceil(x1), plotX, plotX + plotW - 1);
                            int to = clampInt((int) Math.floor(x2), plotX, plotX + plotW - 1);

                            for (int col = from; col <= to; col++)
                            {
                                double cx = col + 0.5;
                                double t = x2 == x1 ? 0 : (cx - x1) / (x2 - x1);

                                t = Math.max(0, Math.min(1, t));

                                int top = (int) Math.round(this.interpolateY(ys, valid, i, t));

                                top = clampInt(top, plotY, plotBottom);

                                if (top >= plotBottom)
                                {
                                    continue;
                                }

                                if (this.fillColor2 != null)
                                {
                                    draw.fillGradient(col, top, col + 1, plotBottom, this.fillColor, this.fillColor2);
                                }
                                else
                                {
                                    draw.fill(col, top, col + 1, plotBottom, this.fillColor);
                                }
                            }
                        }
                    }

                    /* Grid lines */
                    if (this.gridColor != null && this.gridLines > 0)
                    {
                        for (int i = 1; i <= this.gridLines; i++)
                        {
                            int gy = plotBottom - (int) Math.round(plotH * (i / (double) this.gridLines));

                            gy = clampInt(gy, plotY, plotBottom - 1);
                            draw.fill(plotX, gy, plotX + plotW, gy + 1, this.gridColor);
                        }

                        if (count > 1)
                        {
                            for (int i = 0; i < count; i++)
                            {
                                int gx = clampInt((int) Math.round(xs[i]), plotX, plotX + plotW - 1);

                                draw.fill(gx, plotY, gx + 1, plotBottom, this.gridColor);
                            }
                        }
                    }

                    /* Axes */
                    if (this.axisColor != null)
                    {
                        draw.fill(plotX, plotY, plotX + 1, plotBottom, this.axisColor);
                        draw.fill(plotX, plotBottom - 1, plotX + plotW, plotBottom, this.axisColor);
                    }

                    /* Line */
                    int thickness = clampInt(this.lineThickness, 1, 8);

                    for (int i = 0; i < count - 1; i++)
                    {
                        if (!valid[i] || !valid[i + 1])
                        {
                            continue;
                        }

                        double x1 = xs[i];
                        double y1 = ys[i];
                        double x2 = xs[i + 1];
                        double y2 = ys[i + 1];

                        if (!this.smooth)
                        {
                            this.drawLine(draw, plotX, plotY, plotW, plotH, x1, y1, x2, y2,
                                this.lineColor, thickness);
                        }
                        else
                        {
                            int steps = Math.max(2, (int) Math.ceil(Math.abs(x2 - x1)));
                            double px = x1;
                            double py = y1;

                            for (int s = 1; s <= steps; s++)
                            {
                                double t = s / (double) steps;
                                double cx = x1 + (x2 - x1) * t;
                                double cy = this.interpolateY(ys, valid, i, t);

                                this.drawLine(draw, plotX, plotY, plotW, plotH, px, py, cx, cy,
                                    this.lineColor, thickness);
                                px = cx;
                                py = cy;
                            }
                        }
                    }

                    /* Data points */
                    if (this.pointColor != null && this.pointRadius > 0)
                    {
                        int radius = clampInt(this.pointRadius, 0, 8);

                        for (int i = 0; i < count; i++)
                        {
                            if (!valid[i])
                            {
                                continue;
                            }

                            int px = clampInt((int) Math.round(xs[i]), plotX, plotX + plotW - 1);
                            int py = clampInt((int) Math.round(ys[i]), plotY, plotBottom - 1);

                            this.drawDisc(draw, plotX, plotY, plotW, plotH, px, py, radius, this.pointColor);
                        }
                    }

                    /* X axis labels */
                    if (hasRenderer && !this.labels.isEmpty())
                    {
                        int labelY = plotBottom + 3;

                        if (labelY + fontHeight <= this.area.ey())
                        {
                            for (int i = 0; i < count && i < this.labels.size(); i++)
                            {
                                String text = this.labels.get(i);

                                if (text == null || text.isEmpty())
                                {
                                    continue;
                                }

                                int textWidth = this.mc.textRenderer.getWidth(text);
                                int px = (int) Math.round(xs[i]);
                                int tx = clampInt(px - textWidth / 2, this.area.x + 1, this.area.ex() - textWidth - 1);

                                draw.drawText(this.mc.textRenderer, text, tx, labelY, titleColor, this.labelShadow);
                            }
                        }
                    }

                    /* Value labels */
                    if (this.showValues && hasRenderer)
                    {
                        for (int i = 0; i < count; i++)
                        {
                            if (!valid[i] || this.values.get(i) == null)
                            {
                                continue;
                            }

                            String text = formatValue(this.values.get(i));
                            int textWidth = this.mc.textRenderer.getWidth(text);
                            int px = (int) Math.round(xs[i]);
                            int py = (int) Math.round(ys[i]);
                            int tx = clampInt(px - textWidth / 2, this.area.x + 1, this.area.ex() - textWidth - 1);
                            int ty = py - fontHeight - 4;

                            if (ty < this.area.y + 1)
                            {
                                ty = py + 4;
                            }

                            ty = clampInt(ty, this.area.y + 1, this.area.ey() - fontHeight - 1);

                            draw.drawText(this.mc.textRenderer, text, tx, ty, valueTextColor, this.labelShadow);
                        }
                    }
                }

                if (this.borderColor != null && this.borderThickness > 0)
                {
                    GuiUIUtils.drawOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        this.borderColor, this.borderThickness);
                }
            }

            super.draw(context);
        }
    }
}
