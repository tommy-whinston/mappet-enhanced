package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiRangeElement;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

/**
 * Range slider UI component with two handles selecting a minimum and a maximum
 * value within a shared scale.
 *
 * <p>The range slider is created through the UI builder's {@code range(...)}
 * methods, for example {@code ui.range(0, 100)} for a continuous range between
 * 0 and 100, or {@code ui.range(0, 100, 20, 80)} to also specify the initial
 * minimum and maximum values. The scale bounds, the selected values, the snap
 * step, the label and both colors can be adjusted either at build time or later
 * from the handler script through the methods of this component.</p>
 *
 * <p>When an ID is assigned, both current values are written into the UI
 * context data under {@code <id>.min} and {@code <id>.max} as numbers, and
 * changes are sent to the handler script according to {@link #updateDelay}
 * (by default the same delay as the slider, {@link UIComponent#DELAY}
 * milliseconds, to avoid spamming the handler while dragging).</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var range = ui.range(0, 100, 20, 80);
 *
 *     range.id("temperature");
 *     range.label("Temperature");
 *     range.step(5);
 *     range.colors(0xff3fa34d, 0x88000000);
 *     range.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *
 *     if (context.getLast() === "temperature")
 *     {
 *         var data = context.getData();
 *
 *         c.send("Range: " + data.getDouble("temperature.min") + " - " + data.getDouble("temperature.max"));
 *     }
 * }
 * }</pre>
 */
public class UIRangeComponent extends UIComponent
{
    public double min = 0;
    public double max = 1;
    public double valueMin = 0;
    public double valueMax = 1;
    public double step = 0;
    public String label = "";
    public int fillColor = 0xff3fa34d;
    public int backgroundColor = 0x88000000;
    public Integer hoverFillColor;
    public Integer hoverBackgroundColor;
    public Integer disabledFillColor;
    public Integer disabledBackgroundColor;
    public Integer fillColor2;
    public Integer knobColor;
    public Integer knobHoverColor;
    public Integer knobDisabledColor;
    public int knobSize = 4;
    public Integer borderColor;
    public int borderThickness = 0;
    public Integer hoverBorderColor;
    public Integer disabledBorderColor;
    public Integer textColor;
    public Integer valueColor;
    public boolean showLabel = true;
    public boolean showValues = false;
    public boolean labelShadow = true;

    /**
     * Corner radius of the range slider track in pixels. The value is clamped
     * to {@code 0..32}. The track background, selected segment and border are
     * rounded using this radius; {@code 0} (the default) draws square corners.
     */
    public int radius = 0;

    /**
     * Set the lower bound of this range slider's scale. The currently selected
     * values are clamped to the new bounds when the GUI element is updated.
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).min(10);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param min lower bound of the scale
     * @return this component
     */
    public UIRangeComponent min(double min)
    {
        this.change("Min");

        this.min = min;

        return this;
    }

    /**
     * Set the upper bound of this range slider's scale. The currently selected
     * values are clamped to the new bounds when the GUI element is updated.
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).max(200);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param max upper bound of the scale
     * @return this component
     */
    public UIRangeComponent max(double max)
    {
        this.change("Max");

        this.max = max;

        return this;
    }

    /**
     * Set the currently selected minimum value (the left handle). The value is
     * clamped to the scale and snapped to the step when the GUI element is
     * created or updated. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).valueMin(30);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param valueMin selected minimum value
     * @return this component
     */
    public UIRangeComponent valueMin(double valueMin)
    {
        this.change("ValueMin");

        this.valueMin = valueMin;

        return this;
    }

    /**
     * Set the currently selected maximum value (the right handle). The value is
     * clamped to the scale and snapped to the step when the GUI element is
     * created or updated. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).valueMax(70);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param valueMax selected maximum value
     * @return this component
     */
    public UIRangeComponent valueMax(double valueMax)
    {
        this.change("ValueMax");

        this.valueMax = valueMax;

        return this;
    }

    /**
     * Set both currently selected values (minimum and maximum handles) at once.
     * The values are clamped to the scale and snapped to the step when the GUI
     * element is created or updated. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100).values(20, 80);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param min selected minimum value
     * @param max selected maximum value
     * @return this component
     */
    public UIRangeComponent values(double min, double max)
    {
        this.change("ValueMin", "ValueMax");

        this.valueMin = min;
        this.valueMax = max;

        return this;
    }

    /**
     * Set the step increment of this range slider; negative values are clamped
     * to {@code 0}, which allows continuous dragging. Returns this component
     * for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).step(5).label("Temperature");
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param step step increment, negative values are treated as zero
     * @return this component
     */
    public UIRangeComponent step(double step)
    {
        this.change("Step");

        this.step = Math.max(0, step);

        return this;
    }

    /**
     * Set the label displayed inside this range slider; {@code null} is
     * converted to an empty string. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).label("Temperature");
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param label label text, {@code null} becomes an empty string
     * @return this component
     */
    public UIRangeComponent label(String label)
    {
        this.change("Label");

        this.label = label == null ? "" : label;

        return this;
    }

    /**
     * Set the fill color and background color of this range slider using ARGB
     * integers. The fill color is used for the selected range between the two
     * handles and the background color for the whole track. Returns this
     * component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).colors(0xff3fa34d, 0x88000000);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param fillColor ARGB color of the selected range
     * @param backgroundColor ARGB color of the slider track
     * @return this component
     */
    public UIRangeComponent colors(int fillColor, int backgroundColor)
    {
        this.change("FillColor", "Background");

        this.fillColor = fillColor;
        this.backgroundColor = backgroundColor;

        return this;
    }

    /**
     * Set the fill and background colors used while the cursor hovers over
     * this range slider, in ARGB ({@code 0xAARRGGBB}) format. Returns this
     * component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).colors(0xff3fa34d, 0x88000000)
     *         .hoverColors(0xff66ff66, 0xaa333333);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param fillColor ARGB color of the selected range while hovered
     * @param backgroundColor ARGB color of the slider track while hovered
     * @return this component
     */
    public UIRangeComponent hoverColors(int fillColor, int backgroundColor)
    {
        this.change("HoverFillColor", "HoverBackgroundColor");

        this.hoverFillColor = fillColor;
        this.hoverBackgroundColor = backgroundColor;

        return this;
    }

    /**
     * Set the fill and background colors used while this range slider is
     * disabled through {@code enabled(false)}, in ARGB ({@code 0xAARRGGBB})
     * format. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).colors(0xff3fa34d, 0x88000000)
     *         .disabledColors(0xff555555, 0x88000000).enabled(false);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param fillColor ARGB color of the selected range while disabled
     * @param backgroundColor ARGB color of the slider track while disabled
     * @return this component
     */
    public UIRangeComponent disabledColors(int fillColor, int backgroundColor)
    {
        this.change("DisabledFillColor", "DisabledBackgroundColor");

        this.disabledFillColor = fillColor;
        this.disabledBackgroundColor = backgroundColor;

        return this;
    }

    /**
     * Set the color of both handles of this range slider in ARGB
     * ({@code 0xAARRGGBB}) format. When not set, the handles are drawn white.
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).knobColor(0xfff1c40f);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the range handles
     * @return this component
     */
    public UIRangeComponent knobColor(int color)
    {
        this.change("KnobColor");

        this.knobColor = color;

        return this;
    }

    /**
     * Set the color of the label drawn inside this range slider in ARGB
     * ({@code 0xAARRGGBB}) format. When not set, the label is drawn white.
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).label("Temperature").textColor(0xfff1f1f1);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the label text
     * @return this component
     */
    public UIRangeComponent textColor(int color)
    {
        this.change("TextColor");

        this.textColor = color;

        return this;
    }

    /**
     * Set the second fill color used for a horizontal gradient across the
     * selected segment between the two handles of this range slider, in ARGB
     * ({@code 0xAARRGGBB}) format. The gradient starts with the active fill
     * color on the left and ends with this color on the right. When not set,
     * the selected segment is filled solid. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).colors(0xff3fa34d, 0x88000000)
     *         .fillColor2(0xff1e88e5);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color at the right end of the selected segment
     * @return this component
     */
    public UIRangeComponent fillColor2(int color)
    {
        this.change("FillColor2");

        this.fillColor2 = color;

        return this;
    }

    /**
     * Set the normal, hovered and disabled colors of the two range handles at
     * once, in ARGB ({@code 0xAARRGGBB}) format. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80)
     *         .knobColors(0xffffffff, 0xfff1c40f, 0xff888888);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param normal ARGB color of the handles normally
     * @param hover ARGB color of the handles while hovered
     * @param disabled ARGB color of the handles while disabled
     * @return this component
     */
    public UIRangeComponent knobColors(int normal, int hover, int disabled)
    {
        this.change("KnobColor", "KnobHoverColor", "KnobDisabledColor");

        this.knobColor = normal;
        this.knobHoverColor = hover;
        this.knobDisabledColor = disabled;

        return this;
    }

    /**
     * Set the color of both handles while the cursor hovers over this range
     * slider, in ARGB ({@code 0xAARRGGBB}) format. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).knobHoverColor(0xfff1c40f);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the hovered handles
     * @return this component
     */
    public UIRangeComponent knobHoverColor(int color)
    {
        this.change("KnobHoverColor");

        this.knobHoverColor = color;

        return this;
    }

    /**
     * Set the color of both handles while this range slider is disabled
     * through {@code enabled(false)}, in ARGB ({@code 0xAARRGGBB}) format.
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).knobDisabledColor(0xff777777).enabled(false);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the disabled handles
     * @return this component
     */
    public UIRangeComponent knobDisabledColor(int color)
    {
        this.change("KnobDisabledColor");

        this.knobDisabledColor = color;

        return this;
    }

    /**
     * Set the width of both handles of this range slider in pixels. Values
     * below {@code 1} are clamped to {@code 1}; the default width is
     * {@code 4} pixels. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).knobSize(8).knobColor(0xfff1c40f);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param size handle width in pixels, clamped to at least 1
     * @return this component
     */
    public UIRangeComponent knobSize(int size)
    {
        this.change("KnobSize");

        this.knobSize = Math.max(1, size);

        return this;
    }

    /**
     * Set the color of the border drawn around this range slider in ARGB
     * ({@code 0xAARRGGBB}) format. The border is only visible when a border
     * thickness greater than zero is set with {@link #borderThickness(int)}.
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).borderColor(0xff000000).borderThickness(1);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the border
     * @return this component
     */
    public UIRangeComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the thickness of the border drawn around this range slider in
     * pixels. Negative values are clamped to {@code 0}, which disables the
     * border. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).borderColor(0xff000000).borderThickness(2);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param thickness border thickness in pixels, clamped to at least 0
     * @return this component
     */
    public UIRangeComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = Math.max(0, thickness);

        return this;
    }

    /**
     * Set the border color used while the cursor hovers over this range
     * slider, in ARGB ({@code 0xAARRGGBB}) format. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).borderColor(0xff000000)
     *         .hoverBorderColor(0xffffffff).borderThickness(1);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the hovered border
     * @return this component
     */
    public UIRangeComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");

        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color used while this range slider is disabled through
     * {@code enabled(false)}, in ARGB ({@code 0xAARRGGBB}) format. Returns
     * this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).borderColor(0xff000000)
     *         .disabledBorderColor(0xff555555).borderThickness(1).enabled(false);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the disabled border
     * @return this component
     */
    public UIRangeComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");

        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set whether the label is drawn inside this range slider. Enabled by
     * default; when disabled, the label is hidden. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).label("Temperature").showLabel(false);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param show true to draw the label, false to hide it
     * @return this component
     */
    public UIRangeComponent showLabel(boolean show)
    {
        this.change("ShowLabel");

        this.showLabel = show;

        return this;
    }

    /**
     * Set whether the label and value readouts of this range slider are drawn
     * with a drop shadow. Enabled by default; set to {@code false} for flat,
     * shadowless text. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).label("Temperature").labelShadow(false);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param shadow true to draw text with a shadow, false without
     * @return this component
     */
    public UIRangeComponent labelShadow(boolean shadow)
    {
        this.change("LabelShadow");

        this.labelShadow = shadow;

        return this;
    }

    /**
     * Set whether the current minimum and maximum values are drawn as text
     * readouts at the left and right edges inside this range slider. Disabled
     * by default. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).step(5).showValues(true);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param show true to draw the current minimum and maximum values
     * @return this component
     */
    public UIRangeComponent showValues(boolean show)
    {
        this.change("ShowValues");

        this.showValues = show;

        return this;
    }

    /**
     * Set the color of the current value readouts drawn when
     * {@link #showValues(boolean)} is enabled, in ARGB
     * ({@code 0xAARRGGBB}) format. When not set, the readouts use the same
     * color as the label ({@link #textColor(int)} or white by default).
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).showValues(true).valueColor(0xfff1c40f);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color of the value readouts
     * @return this component
     */
    public UIRangeComponent valueColor(int color)
    {
        this.change("ValueColor");

        this.valueColor = color;

        return this;
    }

    /**
     * Set the corner radius of the range slider track in pixels. The value is
     * clamped to the {@code 0..32} range; {@code 0} draws square corners. The
     * track background, selected segment and border are rounded using this
     * radius. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).label("Temperature").radius(6);
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component
     */
    public UIRangeComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    @Override
    @DiscardMethod
    protected int getDefaultUpdateDelay()
    {
        return UIComponent.DELAY;
    }

    /**
     * Create the underlying client-side range slider GUI element for the given
     * Minecraft client and UI context. This is an internal client method called
     * when the UI screen is built. When the player drags a handle (or scrolls
     * the mouse wheel over the element), the new values are stored in this
     * component and, if an ID is assigned, written into the UI context data as
     * {@code <id>.min} and {@code <id>.max} doubles followed by a dirty
     * notification using this component's update delay.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).step(5).label("Temperature");
     *
     *     range.id("temperature").rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *     var data = context.getData();
     *
     *     if (context.getLast() === "temperature")
     *     {
     *         c.send("Range: " + data.getDouble("temperature.min") + " - " + data.getDouble("temperature.max"));
     *     }
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to create and register the element
     * @return created and configured GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiRangeElement element = new GuiRangeElement(mc);

        element.callback = (a, b) ->
        {
            this.valueMin = a;
            this.valueMax = b;

            if (!this.id.isEmpty())
            {
                context.data.putDouble(this.id + ".min", a);
                context.data.putDouble(this.id + ".max", b);
                context.dirty(this.id, this.updateDelay);
            }
        };

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Environment(EnvType.CLIENT)
    private void applyTo(GuiRangeElement element)
    {
        element.min = this.min;
        element.max = this.max;
        element.step = this.step;
        element.label = this.label;
        element.fillColor = this.fillColor;
        element.backgroundColor = this.backgroundColor;
        element.fillColor2 = this.fillColor2;
        element.hoverFillColor = this.hoverFillColor;
        element.hoverBackgroundColor = this.hoverBackgroundColor;
        element.disabledFillColor = this.disabledFillColor;
        element.disabledBackgroundColor = this.disabledBackgroundColor;
        element.knobColor = this.knobColor;
        element.knobHoverColor = this.knobHoverColor;
        element.knobDisabledColor = this.knobDisabledColor;
        element.knobSize = Math.max(1, this.knobSize);
        element.borderColor = this.borderColor;
        element.borderThickness = Math.max(0, this.borderThickness);
        element.hoverBorderColor = this.hoverBorderColor;
        element.disabledBorderColor = this.disabledBorderColor;
        element.textColor = this.textColor;
        element.valueColor = this.valueColor;
        element.showLabel = this.showLabel;
        element.showValues = this.showValues;
        element.labelShadow = this.labelShadow;
        element.radius = Math.max(0, Math.min(32, this.radius));
        element.setValuesInternal(this.valueMin, this.valueMax);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiRangeElement range)
        {
            this.applyTo(range);

            if (key.equals("X") || key.equals("Y") || key.equals("W") || key.equals("H"))
            {
                range.resize();
            }
        }
    }

    /**
     * Write the currently selected minimum and maximum values of this component
     * into the given NBT compound as doubles under {@code <id>.min} and
     * {@code <id>.max} when a non-empty ID is assigned.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80).id("temperature");
     *     var tag = mappet.createCompound();
     *
     *     range.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with the range values
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putDouble(this.id + ".min", this.valueMin);
            tag.putDouble(this.id + ".max", this.valueMax);
        }
    }

    /**
     * Serialize this component and its range slider settings (scale bounds,
     * selected values, step, label and colors) into the given NBT compound
     * using the keys {@code Min}, {@code Max}, {@code ValueMin},
     * {@code ValueMax}, {@code Step}, {@code Label}, {@code FillColor},
     * {@code Background} and {@code Radius}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 100, 20, 80);
     *     var tag = mappet.createCompound();
     *
     *     range.min(0).max(100).values(20, 80).step(5).label("Temperature").colors(0xff3fa34d, 0x88000000);
     *     range.id("temperature");
     *     range.serializeNBT(tag.getNbtCompound());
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

        tag.putDouble("Min", this.min);
        tag.putDouble("Max", this.max);
        tag.putDouble("ValueMin", this.valueMin);
        tag.putDouble("ValueMax", this.valueMax);
        tag.putDouble("Step", this.step);
        tag.putString("Label", this.label);
        tag.putInt("FillColor", this.fillColor);
        tag.putInt("Background", this.backgroundColor);
        tag.putInt("KnobSize", this.knobSize);
        tag.putInt("BorderThickness", this.borderThickness);
        tag.putBoolean("ShowLabel", this.showLabel);
        tag.putBoolean("ShowValues", this.showValues);
        tag.putBoolean("LabelShadow", this.labelShadow);
        tag.putInt("Radius", this.radius);

        if (this.fillColor2 != null)
        {
            tag.putInt("FillColor2", this.fillColor2);
        }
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
        if (this.knobHoverColor != null)
        {
            tag.putInt("KnobHoverColor", this.knobHoverColor);
        }
        if (this.knobDisabledColor != null)
        {
            tag.putInt("KnobDisabledColor", this.knobDisabledColor);
        }
        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }
        if (this.hoverBorderColor != null)
        {
            tag.putInt("HoverBorderColor", this.hoverBorderColor);
        }
        if (this.disabledBorderColor != null)
        {
            tag.putInt("DisabledBorderColor", this.disabledBorderColor);
        }
        if (this.textColor != null)
        {
            tag.putInt("TextColor", this.textColor);
        }
        if (this.valueColor != null)
        {
            tag.putInt("ValueColor", this.valueColor);
        }
    }

    /**
     * Load this component's range slider settings (scale bounds, selected
     * values, step, label, colors and corner radius) from the given NBT
     * compound. Only the
     * fields whose keys are present in the compound are overwritten, so partial
     * updates received from the server leave the remaining settings intact.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var range = ui.range(0, 1, 0, 1);
     *     var tag = mappet.createCompound();
     *
     *     tag.setDouble("Min", 0);
     *     tag.setDouble("Max", 100);
     *     tag.setDouble("ValueMin", 20);
     *     tag.setDouble("ValueMax", 80);
     *     tag.setDouble("Step", 5);
     *     tag.setString("Label", "Temperature");
     *     tag.setInt("FillColor", 0xff3fa34d);
     *     tag.setInt("Background", 0x88000000);
     *     range.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded range: " + range.valueMin + " - " + range.valueMax);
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

        if (tag.contains("Min"))
        {
            this.min = tag.getDouble("Min");
        }
        if (tag.contains("Max"))
        {
            this.max = tag.getDouble("Max");
        }
        if (tag.contains("ValueMin"))
        {
            this.valueMin = tag.getDouble("ValueMin");
        }
        if (tag.contains("ValueMax"))
        {
            this.valueMax = tag.getDouble("ValueMax");
        }
        if (tag.contains("Step"))
        {
            this.step = Math.max(0, tag.getDouble("Step"));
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
        if (tag.contains("FillColor2"))
        {
            this.fillColor2 = tag.getInt("FillColor2");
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
        if (tag.contains("KnobHoverColor"))
        {
            this.knobHoverColor = tag.getInt("KnobHoverColor");
        }
        if (tag.contains("KnobDisabledColor"))
        {
            this.knobDisabledColor = tag.getInt("KnobDisabledColor");
        }
        if (tag.contains("KnobSize"))
        {
            this.knobSize = Math.max(1, tag.getInt("KnobSize"));
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(0, tag.getInt("BorderThickness"));
        }
        if (tag.contains("HoverBorderColor"))
        {
            this.hoverBorderColor = tag.getInt("HoverBorderColor");
        }
        if (tag.contains("DisabledBorderColor"))
        {
            this.disabledBorderColor = tag.getInt("DisabledBorderColor");
        }
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }
        if (tag.contains("ValueColor"))
        {
            this.valueColor = tag.getInt("ValueColor");
        }
        if (tag.contains("ShowLabel"))
        {
            this.showLabel = tag.getBoolean("ShowLabel");
        }
        if (tag.contains("ShowValues"))
        {
            this.showValues = tag.getBoolean("ShowValues");
        }
        if (tag.contains("LabelShadow"))
        {
            this.labelShadow = tag.getBoolean("LabelShadow");
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
        }
    }
}
