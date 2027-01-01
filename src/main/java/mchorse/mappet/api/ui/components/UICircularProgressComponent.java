package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.nbt.NbtCompound;

import java.util.Locale;

/**
 * Circular progress ring UI component.
 *
 * <p>This component is a display-only radial progress indicator. It draws a
 * circular track (from {@link #startAngle} spanning {@link #sweepAngle}) and
 * fills it proportionally to {@link #value} within the
 * {@link #min}..{@link #max} range. The ring thickness, colors for normal,
 * hovered and disabled states, optional rounded background plate, optional
 * border, center label (with scale) and formatted value text can all be
 * customized.</p>
 *
 * <p>The ring is automatically fitted inside the component frame minus
 * {@link #padding}. A center label is drawn when {@link #showLabel} is enabled
 * and {@link #label} is not empty, while the numeric value is drawn when
 * {@link #showValue} is enabled and rounded to {@link #valuePrecision}
 * decimals. When both are visible the label is placed above the value. This
 * component does not accept clicks and does not send any data to the handler
 * script.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var ring = ui.circularProgress(65, 100).label("HP").showValue(true)
 *         .thickness(8).colors(0xff38bdf8, 0xff1e293b).valuePrecision(0);
 *
 *     ring.wh(64, 64).rxy(0.5, 0.5).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UICircularProgressComponent extends UIComponent
{
    /** Current progress value, normalized between {@link #min} and {@link #max}. */
    public double value = 0;

    /** Lower bound of the progress range. */
    public double min = 0;

    /** Upper bound of the progress range. */
    public double max = 100;

    /**
     * Thickness of the progress ring stroke in pixels. Clamped to
     * {@code 2..32}; the default is {@code 8}.
     */
    public int thickness = 8;

    /** Fill color of the progress arc in ARGB format. */
    public int fillColor = 0xff38bdf8;

    /** Color of the unfilled track ring in ARGB format. */
    public int backgroundColor = 0xff1e293b;

    /** Optional fill color used while the cursor hovers over the component. */
    public Integer hoverFillColor = null;

    /** Optional fill color used while the component is disabled. */
    public Integer disabledFillColor = null;

    /** Optional color of the border drawn around the optional background plate. */
    public Integer borderColor = null;

    /** Optional border color used while the cursor hovers over the component. */
    public Integer hoverBorderColor = null;

    /** Optional border color used while the component is disabled. */
    public Integer disabledBorderColor = null;

    /**
     * Thickness of the border drawn around the optional background plate in
     * pixels. Values below {@code 1} are clamped to {@code 1}; the default is
     * {@code 1}.
     */
    public int borderThickness = 1;

    /**
     * Corner radius of the optional background plate and its border in pixels.
     * Clamped to {@code 0..32}; {@code 0} draws square corners.
     */
    public int radius = 0;

    /** Optional background plate color in ARGB format; {@code null} draws no plate. */
    public Integer background = null;

    /** Optional background plate color used while the cursor hovers over the component. */
    public Integer hoverBackground = null;

    /** Optional background plate color used while the component is disabled. */
    public Integer disabledBackground = null;

    /** Text drawn in the center of the ring when {@link #showLabel} is enabled. */
    public String label = "";

    /** Whether the center label is drawn. Enabled by default. */
    public boolean showLabel = true;

    /**
     * Scale factor applied to the center label. Clamped to {@code 0.5..4.0};
     * the default is {@code 1.4}.
     */
    public double labelScale = 1.4;

    /** Color of the center label in ARGB format. */
    public int labelColor = 0xffe2e8f0;

    /** Whether the center label and value text are drawn with a drop shadow. */
    public boolean textShadow = false;

    /** Whether the current numeric value is drawn in the center of the ring. */
    public boolean showValue = false;

    /**
     * Number of decimal places used for the displayed value. Clamped to
     * {@code 0..4}; the default is {@code 0}.
     */
    public int valuePrecision = 0;

    /** Color of the numeric value text in ARGB format. */
    public int valueColor = 0xff94a3b8;

    /**
     * Start angle of the ring in degrees. {@code -90} (the default) starts at
     * the top of the circle and angles increase clockwise.
     */
    public double startAngle = -90.0;

    /**
     * Angular length of the ring in degrees. Clamped to {@code 1..360}; the
     * default is {@code 360} (a full ring).
     */
    public double sweepAngle = 360.0;

    /**
     * Minimum number of dots/segments used to draw the ring. Clamped to
     * {@code 8..256}; the default is {@code 72}. Extra dots are added
     * automatically on large rings so thick arcs stay smooth.
     */
    public int segments = 72;

    /**
     * Inner padding in pixels between the component frame and the ring.
     * Clamped to {@code 0..32}; the default is {@code 2}.
     */
    public int padding = 2;

    /**
     * Create a new circular progress ring component with the default range of
     * {@code 0..100} and value {@code 0}.
     *
     * <pre>{@code
     * var ring = ui.circularProgress().value(50).max(100);
     * }</pre>
     */
    public UICircularProgressComponent()
    {
        super();
    }

    /**
     * Set the current progress value. The value is clamped to the configured
     * range only while drawing the arc; the stored value itself is kept as
     * given. Mark the {@code "Value"} property as changed when it differs.
     *
     * <pre>{@code
     * ui.circularProgress().value(75).max(100);
     * }</pre>
     *
     * @param value current progress value
     * @return this component for chaining
     */
    public UICircularProgressComponent value(double value)
    {
        if (this.value != value)
        {
            this.change("Value");
            this.value = value;
        }

        return this;
    }

    /**
     * Set the lower bound of the progress range and mark the {@code "Min"}
     * property as changed when it differs. The default minimum is {@code 0}.
     *
     * <pre>{@code
     * ui.circularProgress().min(10).max(50).value(30);
     * }</pre>
     *
     * @param min lower bound of the value range
     * @return this component for chaining
     */
    public UICircularProgressComponent min(double min)
    {
        if (this.min != min)
        {
            this.change("Min");
            this.min = min;
        }

        return this;
    }

    /**
     * Set the upper bound of the progress range and mark the {@code "Max"}
     * property as changed when it differs. The default maximum is {@code 100}.
     *
     * <pre>{@code
     * ui.circularProgress().max(200).value(150);
     * }</pre>
     *
     * @param max upper bound of the value range
     * @return this component for chaining
     */
    public UICircularProgressComponent max(double max)
    {
        if (this.max != max)
        {
            this.change("Max");
            this.max = max;
        }

        return this;
    }

    /**
     * Set both the lower and upper bounds of the progress range at once and
     * mark the changed {@code "Min"} and {@code "Max"} properties.
     *
     * <pre>{@code
     * ui.circularProgress().range(0, 50).value(25);
     * }</pre>
     *
     * @param min lower bound of the value range
     * @param max upper bound of the value range
     * @return this component for chaining
     */
    public UICircularProgressComponent range(double min, double max)
    {
        boolean changed = false;

        if (this.min != min)
        {
            this.min = min;
            changed = true;
        }

        if (this.max != max)
        {
            this.max = max;
            changed = true;
        }

        if (changed)
        {
            this.change("Min", "Max");
        }

        return this;
    }

    /**
     * Set the thickness of the ring stroke in pixels and mark the
     * {@code "Thickness"} property as changed. Values are clamped to
     * {@code 2..32}; the default is {@code 8}.
     *
     * <pre>{@code
     * ui.circularProgress(60).thickness(10);
     * }</pre>
     *
     * @param thickness ring stroke thickness in pixels, clamped to {@code 2..32}
     * @return this component for chaining
     */
    public UICircularProgressComponent thickness(int thickness)
    {
        int value = clamp(thickness, 2, 32);

        if (this.thickness != value)
        {
            this.change("Thickness");
            this.thickness = value;
        }

        return this;
    }

    /**
     * Set the color of the filled progress arc in ARGB format and mark the
     * {@code "FillColor"} property as changed when it differs.
     *
     * <pre>{@code
     * ui.circularProgress(60).fillColor(0xff22c55e);
     * }</pre>
     *
     * @param color ARGB fill color of the progress arc
     * @return this component for chaining
     */
    public UICircularProgressComponent fillColor(int color)
    {
        if (this.fillColor != color)
        {
            this.change("FillColor");
            this.fillColor = color;
        }

        return this;
    }

    /**
     * Set the color of the unfilled track ring in ARGB format and mark the
     * {@code "BackgroundColor"} property as changed when it differs.
     *
     * <pre>{@code
     * ui.circularProgress(60).backgroundColor(0xff1e293b);
     * }</pre>
     *
     * @param color ARGB color of the track ring
     * @return this component for chaining
     */
    public UICircularProgressComponent backgroundColor(int color)
    {
        if (this.backgroundColor != color)
        {
            this.change("BackgroundColor");
            this.backgroundColor = color;
        }

        return this;
    }

    /**
     * Set the fill color used while the cursor hovers over the component and
     * mark the {@code "HoverFillColor"} property as changed. When not set, the
     * normal fill color is used.
     *
     * <pre>{@code
     * ui.circularProgress(60).fillColor(0xff38bdf8).hoverFillColor(0xff7dd3fc);
     * }</pre>
     *
     * @param color ARGB hover fill color
     * @return this component for chaining
     */
    public UICircularProgressComponent hoverFillColor(int color)
    {
        if (this.hoverFillColor == null || this.hoverFillColor != color)
        {
            this.change("HoverFillColor");
            this.hoverFillColor = color;
        }

        return this;
    }

    /**
     * Set the fill color used while the component is disabled and mark the
     * {@code "DisabledFillColor"} property as changed. When not set, the
     * normal fill color is used.
     *
     * <pre>{@code
     * ui.circularProgress(60).fillColor(0xff38bdf8).disabledFillColor(0xff64748b);
     * }</pre>
     *
     * @param color ARGB disabled fill color
     * @return this component for chaining
     */
    public UICircularProgressComponent disabledFillColor(int color)
    {
        if (this.disabledFillColor == null || this.disabledFillColor != color)
        {
            this.change("DisabledFillColor");
            this.disabledFillColor = color;
        }

        return this;
    }

    /**
     * Set the fill color and the track color of the ring at once in ARGB
     * format and mark the {@code "FillColor"} and {@code "BackgroundColor"}
     * properties as changed.
     *
     * <pre>{@code
     * ui.circularProgress(60).colors(0xff22c55e, 0xff1e293b);
     * }</pre>
     *
     * @param fillColor ARGB color of the filled progress arc
     * @param backgroundColor ARGB color of the unfilled track ring
     * @return this component for chaining
     */
    public UICircularProgressComponent colors(int fillColor, int backgroundColor)
    {
        boolean changed = false;

        if (this.fillColor != fillColor)
        {
            this.fillColor = fillColor;
            changed = true;
        }

        if (this.backgroundColor != backgroundColor)
        {
            this.backgroundColor = backgroundColor;
            changed = true;
        }

        if (changed)
        {
            this.change("FillColor", "BackgroundColor");
        }

        return this;
    }

    /**
     * Set the border color drawn around the optional background plate in ARGB
     * format and mark the {@code "BorderColor"} property as changed. The border
     * is only visible when a background plate is drawn or when the border sits
     * inside the component frame.
     *
     * <pre>{@code
     * ui.circularProgress(60).borderColor(0xff334155).borderThickness(1);
     * }</pre>
     *
     * @param color ARGB border color
     * @return this component for chaining
     */
    public UICircularProgressComponent borderColor(int color)
    {
        if (this.borderColor == null || this.borderColor != color)
        {
            this.change("BorderColor");
            this.borderColor = color;
        }

        return this;
    }

    /**
     * Set the border color used while the cursor hovers over the component and
     * mark the {@code "HoverBorderColor"} property as changed. When not set,
     * the normal border color is used.
     *
     * <pre>{@code
     * ui.circularProgress(60).borderColor(0xff334155).hoverBorderColor(0xff7dd3fc);
     * }</pre>
     *
     * @param color ARGB hover border color
     * @return this component for chaining
     */
    public UICircularProgressComponent hoverBorderColor(int color)
    {
        if (this.hoverBorderColor == null || this.hoverBorderColor != color)
        {
            this.change("HoverBorderColor");
            this.hoverBorderColor = color;
        }

        return this;
    }

    /**
     * Set the border color used while the component is disabled and mark the
     * {@code "DisabledBorderColor"} property as changed. When not set, the
     * normal border color is used.
     *
     * <pre>{@code
     * ui.circularProgress(60).borderColor(0xff334155).disabledBorderColor(0xff1e293b);
     * }</pre>
     *
     * @param color ARGB disabled border color
     * @return this component for chaining
     */
    public UICircularProgressComponent disabledBorderColor(int color)
    {
        if (this.disabledBorderColor == null || this.disabledBorderColor != color)
        {
            this.change("DisabledBorderColor");
            this.disabledBorderColor = color;
        }

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once and mark the
     * corresponding properties as changed.
     *
     * <pre>{@code
     * ui.circularProgress(60).borderColors(0xff334155, 0xff7dd3fc, 0xff1e293b);
     * }</pre>
     *
     * @param normal normal border color in ARGB format
     * @param hover hover border color in ARGB format
     * @param disabled disabled border color in ARGB format
     * @return this component for chaining
     */
    public UICircularProgressComponent borderColors(int normal, int hover, int disabled)
    {
        boolean changed = false;

        if (this.borderColor == null || this.borderColor != normal)
        {
            this.borderColor = normal;
            changed = true;
        }

        if (this.hoverBorderColor == null || this.hoverBorderColor != hover)
        {
            this.hoverBorderColor = hover;
            changed = true;
        }

        if (this.disabledBorderColor == null || this.disabledBorderColor != disabled)
        {
            this.disabledBorderColor = disabled;
            changed = true;
        }

        if (changed)
        {
            this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");
        }

        return this;
    }

    /**
     * Set the border thickness of the optional background plate in pixels and
     * mark the {@code "BorderThickness"} property as changed. Values below
     * {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.circularProgress(60).borderColor(0xff334155).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels, clamped to at least 1
     * @return this component for chaining
     */
    public UICircularProgressComponent borderThickness(int thickness)
    {
        int value = Math.max(1, thickness);

        if (this.borderThickness != value)
        {
            this.change("BorderThickness");
            this.borderThickness = value;
        }

        return this;
    }

    /**
     * Set the corner radius of the optional background plate and its border in
     * pixels and mark the {@code "Radius"} property as changed. Values are
     * clamped to {@code 0..32}; {@code 0} draws square corners.
     *
     * <pre>{@code
     * ui.circularProgress(60).background(0xff0f172a).radius(12);
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UICircularProgressComponent radius(int radius)
    {
        int value = clamp(radius, 0, 32);

        if (this.radius != value)
        {
            this.change("Radius");
            this.radius = value;
        }

        return this;
    }

    /**
     * Set the optional background plate color in ARGB format and mark the
     * {@code "Background"} property as changed. The plate is drawn behind the
     * ring using the configured corner {@link #radius(int)}.
     *
     * <pre>{@code
     * ui.circularProgress(60).background(0xcc0f172a);
     * }</pre>
     *
     * @param color ARGB background plate color
     * @return this component for chaining
     */
    public UICircularProgressComponent background(int color)
    {
        if (this.background == null || this.background != color)
        {
            this.change("Background");
            this.background = color;
        }

        return this;
    }

    /**
     * Set the background plate color used while the cursor hovers over the
     * component and mark the {@code "HoverBackground"} property as changed.
     *
     * <pre>{@code
     * ui.circularProgress(60).background(0xcc0f172a).hoverBackground(0xcc1e293b);
     * }</pre>
     *
     * @param color ARGB hover background plate color
     * @return this component for chaining
     */
    public UICircularProgressComponent hoverBackground(int color)
    {
        if (this.hoverBackground == null || this.hoverBackground != color)
        {
            this.change("HoverBackground");
            this.hoverBackground = color;
        }

        return this;
    }

    /**
     * Set the background plate color used while the component is disabled and
     * mark the {@code "DisabledBackground"} property as changed.
     *
     * <pre>{@code
     * ui.circularProgress(60).background(0xcc0f172a).disabledBackground(0xcc020617);
     * }</pre>
     *
     * @param color ARGB disabled background plate color
     * @return this component for chaining
     */
    public UICircularProgressComponent disabledBackground(int color)
    {
        if (this.disabledBackground == null || this.disabledBackground != color)
        {
            this.change("DisabledBackground");
            this.disabledBackground = color;
        }

        return this;
    }

    /**
     * Set normal, hover and disabled background plate colors at once and mark
     * the corresponding properties as changed.
     *
     * <pre>{@code
     * ui.circularProgress(60).backgrounds(0xcc0f172a, 0xcc1e293b, 0xcc020617);
     * }</pre>
     *
     * @param normal normal background plate color in ARGB format
     * @param hover hover background plate color in ARGB format
     * @param disabled disabled background plate color in ARGB format
     * @return this component for chaining
     */
    public UICircularProgressComponent backgrounds(int normal, int hover, int disabled)
    {
        boolean changed = false;

        if (this.background == null || this.background != normal)
        {
            this.background = normal;
            changed = true;
        }

        if (this.hoverBackground == null || this.hoverBackground != hover)
        {
            this.hoverBackground = hover;
            changed = true;
        }

        if (this.disabledBackground == null || this.disabledBackground != disabled)
        {
            this.disabledBackground = disabled;
            changed = true;
        }

        if (changed)
        {
            this.change("Background", "HoverBackground", "DisabledBackground");
        }

        return this;
    }

    /**
     * Set the text drawn in the center of the ring and mark the
     * {@code "Label"} property as changed. Passing {@code null} clears the
     * label.
     *
     * <pre>{@code
     * ui.circularProgress(65).label("HP").showValue(true);
     * }</pre>
     *
     * @param label center label text, or {@code null} to clear it
     * @return this component for chaining
     */
    public UICircularProgressComponent label(String label)
    {
        String value = label == null ? "" : label;

        if (!this.label.equals(value))
        {
            this.change("Label");
            this.label = value;
        }

        return this;
    }

    /**
     * Set whether the center label is drawn and mark the {@code "ShowLabel"}
     * property as changed. Enabled by default.
     *
     * <pre>{@code
     * ui.circularProgress(65).label("HP").showLabel(false);
     * }</pre>
     *
     * @param show true to draw the label, false to hide it
     * @return this component for chaining
     */
    public UICircularProgressComponent showLabel(boolean show)
    {
        if (this.showLabel != show)
        {
            this.change("ShowLabel");
            this.showLabel = show;
        }

        return this;
    }

    /**
     * Set the scale factor of the center label and mark the
     * {@code "LabelScale"} property as changed. Values are clamped to
     * {@code 0.5..4.0}; the default is {@code 1.4}.
     *
     * <pre>{@code
     * ui.circularProgress(65).label("HP").labelScale(1.2);
     * }</pre>
     *
     * @param scale label scale factor, clamped to {@code 0.5..4.0}
     * @return this component for chaining
     */
    public UICircularProgressComponent labelScale(double scale)
    {
        double value = Double.isNaN(scale) ? 1.4 : clamp(scale, 0.5, 4.0);

        if (this.labelScale != value)
        {
            this.change("LabelScale");
            this.labelScale = value;
        }

        return this;
    }

    /**
     * Set the color of the center label in ARGB format and mark the
     * {@code "LabelColor"} property as changed.
     *
     * <pre>{@code
     * ui.circularProgress(65).label("HP").labelColor(0xffe2e8f0);
     * }</pre>
     *
     * @param color ARGB label color
     * @return this component for chaining
     */
    public UICircularProgressComponent labelColor(int color)
    {
        if (this.labelColor != color)
        {
            this.change("LabelColor");
            this.labelColor = color;
        }

        return this;
    }

    /**
     * Enable or disable the drop shadow behind the center label and value text
     * and mark the {@code "TextShadow"} property as changed. Disabled by
     * default.
     *
     * <pre>{@code
     * ui.circularProgress(65).label("HP").textShadow(true);
     * }</pre>
     *
     * @param shadow true to draw text with a shadow, false for flat text
     * @return this component for chaining
     */
    public UICircularProgressComponent textShadow(boolean shadow)
    {
        if (this.textShadow != shadow)
        {
            this.change("TextShadow");
            this.textShadow = shadow;
        }

        return this;
    }

    /**
     * Set whether the current numeric value is drawn in the center of the ring
     * and mark the {@code "ShowValue"} property as changed. When the label is
     * also visible, the label is drawn above the value; otherwise the value is
     * centered in the ring.
     *
     * <pre>{@code
     * ui.circularProgress(65, 100).showValue(true).valuePrecision(0);
     * }</pre>
     *
     * @param show true to draw the formatted value, false to hide it
     * @return this component for chaining
     */
    public UICircularProgressComponent showValue(boolean show)
    {
        if (this.showValue != show)
        {
            this.change("ShowValue");
            this.showValue = show;
        }

        return this;
    }

    /**
     * Set the number of decimal places used when drawing the numeric value and
     * mark the {@code "ValuePrecision"} property as changed. Values are clamped
     * to {@code 0..4}; the default is {@code 0}.
     *
     * <pre>{@code
     * ui.circularProgress(0.75, 1).showValue(true).valuePrecision(2);
     * }</pre>
     *
     * @param precision number of decimals, clamped to {@code 0..4}
     * @return this component for chaining
     */
    public UICircularProgressComponent valuePrecision(int precision)
    {
        int value = clamp(precision, 0, 4);

        if (this.valuePrecision != value)
        {
            this.change("ValuePrecision");
            this.valuePrecision = value;
        }

        return this;
    }

    /**
     * Set the color of the numeric value text in ARGB format and mark the
     * {@code "ValueColor"} property as changed.
     *
     * <pre>{@code
     * ui.circularProgress(65, 100).showValue(true).valueColor(0xff94a3b8);
     * }</pre>
     *
     * @param color ARGB value text color
     * @return this component for chaining
     */
    public UICircularProgressComponent valueColor(int color)
    {
        if (this.valueColor != color)
        {
            this.change("ValueColor");
            this.valueColor = color;
        }

        return this;
    }

    /**
     * Set the start angle of the ring in degrees and mark the
     * {@code "StartAngle"} property as changed. Angles increase clockwise and
     * {@code -90} (the default) starts at the top of the circle. A NaN value
     * falls back to {@code -90}.
     *
     * <pre>{@code
     * ui.circularProgress(60).startAngle(-90).sweepAngle(270);
     * }</pre>
     *
     * @param angle start angle in degrees
     * @return this component for chaining
     */
    public UICircularProgressComponent startAngle(double angle)
    {
        double value = Double.isNaN(angle) ? -90.0 : angle;

        if (this.startAngle != value)
        {
            this.change("StartAngle");
            this.startAngle = value;
        }

        return this;
    }

    /**
     * Set the angular length of the ring in degrees and mark the
     * {@code "SweepAngle"} property as changed. Values are clamped to
     * {@code 1..360}; the default is {@code 360} (a full ring). A NaN value
     * falls back to {@code 360}.
     *
     * <pre>{@code
     * ui.circularProgress(60).startAngle(135).sweepAngle(270);
     * }</pre>
     *
     * @param angle sweep angle in degrees, clamped to {@code 1..360}
     * @return this component for chaining
     */
    public UICircularProgressComponent sweepAngle(double angle)
    {
        double value = Double.isNaN(angle) ? 360.0 : clamp(angle, 1.0, 360.0);

        if (this.sweepAngle != value)
        {
            this.change("SweepAngle");
            this.sweepAngle = value;
        }

        return this;
    }

    /**
     * Set the minimum number of dots/segments used to draw the ring and mark
     * the {@code "Segments"} property as changed. Values are clamped to
     * {@code 8..256}; the default is {@code 72}. More dots are added
     * automatically on large rings so thick arcs stay smooth.
     *
     * <pre>{@code
     * ui.circularProgress(60).segments(96);
     * }</pre>
     *
     * @param segments minimum number of ring segments, clamped to {@code 8..256}
     * @return this component for chaining
     */
    public UICircularProgressComponent segments(int segments)
    {
        int value = clamp(segments, 8, 256);

        if (this.segments != value)
        {
            this.change("Segments");
            this.segments = value;
        }

        return this;
    }

    /**
     * Set the inner padding between the component frame and the ring in pixels
     * and mark the {@code "Padding"} property as changed. Values are clamped
     * to {@code 0..32}; the default is {@code 2}.
     *
     * <pre>{@code
     * ui.circularProgress(60).padding(4);
     * }</pre>
     *
     * @param padding inner padding in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UICircularProgressComponent padding(int padding)
    {
        int value = clamp(padding, 0, 32);

        if (this.padding != value)
        {
            this.change("Padding");
            this.padding = value;
        }

        return this;
    }

    /**
     * Create the underlying client-side circular progress GUI element for the
     * given Minecraft client and UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var ring = ui.circularProgress(65, 100).label("HP").showValue(true);
     *
     *     ring.wh(64, 64).rxy(0.5, 0.5).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        CircularProgressElement element = new CircularProgressElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side circular progress
     * element. When the element is a circular progress element all value,
     * range and style fields are re-applied from this component; all other
     * properties are delegated to the base component implementation.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var ring = ui.circularProgress(65, 100).id("hp");
     *
     *     ring.wh(64, 64).rxy(0.5, 0.5).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "hp")
     *     {
     *         context.get("hp").value(80);
     *         context.sendToPlayer();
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

        if (element instanceof CircularProgressElement ring)
        {
            this.applyTo(ring);
        }
    }

    /**
     * Copy this component's value, range and style fields onto the given
     * client-side circular progress element, clamping numeric values to their
     * valid ranges.
     *
     * @param element circular progress element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(CircularProgressElement element)
    {
        element.value = this.value;
        element.min = this.min;
        element.max = this.max;
        element.thickness = clamp(this.thickness, 2, 32);
        element.fillColor = this.fillColor;
        element.backgroundColor = this.backgroundColor;
        element.hoverFillColor = this.hoverFillColor;
        element.disabledFillColor = this.disabledFillColor;
        element.borderColor = this.borderColor;
        element.hoverBorderColor = this.hoverBorderColor;
        element.disabledBorderColor = this.disabledBorderColor;
        element.borderThickness = Math.max(1, this.borderThickness);
        element.radius = clamp(this.radius, 0, 32);
        element.background = this.background;
        element.hoverBackground = this.hoverBackground;
        element.disabledBackground = this.disabledBackground;
        element.label = this.label == null ? "" : this.label;
        element.showLabel = this.showLabel;
        element.labelScale = Double.isNaN(this.labelScale) ? 1.4 : clamp(this.labelScale, 0.5, 4.0);
        element.labelColor = this.labelColor;
        element.textShadow = this.textShadow;
        element.showValue = this.showValue;
        element.valuePrecision = clamp(this.valuePrecision, 0, 4);
        element.valueColor = this.valueColor;
        element.startAngle = Double.isNaN(this.startAngle) ? -90.0 : this.startAngle;
        element.sweepAngle = Double.isNaN(this.sweepAngle) ? 360.0 : clamp(this.sweepAngle, 1.0, 360.0);
        element.segments = clamp(this.segments, 8, 256);
        element.padding = clamp(this.padding, 0, 32);
    }

    /**
     * Serialize this component and its circular progress settings into the
     * given NBT compound. Always written keys are {@code Value}, {@code Min},
     * {@code Max}, {@code Thickness}, {@code FillColor},
     * {@code BackgroundColor}, {@code BorderThickness}, {@code Radius},
     * {@code Label}, {@code ShowLabel}, {@code LabelScale}, {@code LabelColor},
     * {@code TextShadow}, {@code ShowValue}, {@code ValuePrecision},
     * {@code ValueColor}, {@code StartAngle}, {@code SweepAngle},
     * {@code Segments} and {@code Padding}. Optional color keys are written
     * only when their fields are not {@code null}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var ring = ui.circularProgress(65, 100).label("HP").showValue(true);
     *     var tag = mappet.createCompound();
     *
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
        tag.putInt("Thickness", clamp(this.thickness, 2, 32));
        tag.putInt("FillColor", this.fillColor);
        tag.putInt("BackgroundColor", this.backgroundColor);
        tag.putInt("BorderThickness", Math.max(1, this.borderThickness));
        tag.putInt("Radius", clamp(this.radius, 0, 32));
        tag.putString("Label", this.label == null ? "" : this.label);
        tag.putBoolean("ShowLabel", this.showLabel);
        tag.putDouble("LabelScale", Double.isNaN(this.labelScale) ? 1.4 : clamp(this.labelScale, 0.5, 4.0));
        tag.putInt("LabelColor", this.labelColor);
        tag.putBoolean("TextShadow", this.textShadow);
        tag.putBoolean("ShowValue", this.showValue);
        tag.putInt("ValuePrecision", clamp(this.valuePrecision, 0, 4));
        tag.putInt("ValueColor", this.valueColor);
        tag.putDouble("StartAngle", Double.isNaN(this.startAngle) ? -90.0 : this.startAngle);
        tag.putDouble("SweepAngle", Double.isNaN(this.sweepAngle) ? 360.0 : clamp(this.sweepAngle, 1.0, 360.0));
        tag.putInt("Segments", clamp(this.segments, 8, 256));
        tag.putInt("Padding", clamp(this.padding, 0, 32));

        if (this.hoverFillColor != null)
        {
            tag.putInt("HoverFillColor", this.hoverFillColor);
        }
        if (this.disabledFillColor != null)
        {
            tag.putInt("DisabledFillColor", this.disabledFillColor);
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
        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }
        if (this.hoverBackground != null)
        {
            tag.putInt("HoverBackground", this.hoverBackground);
        }
        if (this.disabledBackground != null)
        {
            tag.putInt("DisabledBackground", this.disabledBackground);
        }
    }

    /**
     * Load this component's circular progress settings from the given NBT
     * compound. Only keys present in the compound are applied, which allows
     * partial updates to leave other fields untouched. Numeric settings are
     * clamped to their valid ranges.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ring = mappet.createUI(c, "handler").circularProgress().id("hp");
     *     var tag = mappet.createCompound();
     *
     *     tag.setDouble("Value", 75);
     *     tag.setDouble("Max", 100);
     *     tag.setString("Label", "HP");
     *     tag.setBoolean("ShowValue", true);
     *     ring.deserializeNBT(tag.getNbtCompound());
     *     c.send("Value: " + ring.value);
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
        if (tag.contains("Thickness"))
        {
            this.thickness = clamp(tag.getInt("Thickness"), 2, 32);
        }
        if (tag.contains("FillColor"))
        {
            this.fillColor = tag.getInt("FillColor");
        }
        if (tag.contains("BackgroundColor"))
        {
            this.backgroundColor = tag.getInt("BackgroundColor");
        }
        if (tag.contains("HoverFillColor"))
        {
            this.hoverFillColor = tag.getInt("HoverFillColor");
        }
        if (tag.contains("DisabledFillColor"))
        {
            this.disabledFillColor = tag.getInt("DisabledFillColor");
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("HoverBorderColor"))
        {
            this.hoverBorderColor = tag.getInt("HoverBorderColor");
        }
        if (tag.contains("DisabledBorderColor"))
        {
            this.disabledBorderColor = tag.getInt("DisabledBorderColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(1, tag.getInt("BorderThickness"));
        }
        if (tag.contains("Radius"))
        {
            this.radius = clamp(tag.getInt("Radius"), 0, 32);
        }
        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }
        if (tag.contains("HoverBackground"))
        {
            this.hoverBackground = tag.getInt("HoverBackground");
        }
        if (tag.contains("DisabledBackground"))
        {
            this.disabledBackground = tag.getInt("DisabledBackground");
        }
        if (tag.contains("Label"))
        {
            this.label = tag.getString("Label");
        }
        if (tag.contains("ShowLabel"))
        {
            this.showLabel = tag.getBoolean("ShowLabel");
        }
        if (tag.contains("LabelScale"))
        {
            double scale = tag.getDouble("LabelScale");

            this.labelScale = Double.isNaN(scale) ? 1.4 : clamp(scale, 0.5, 4.0);
        }
        if (tag.contains("LabelColor"))
        {
            this.labelColor = tag.getInt("LabelColor");
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("ShowValue"))
        {
            this.showValue = tag.getBoolean("ShowValue");
        }
        if (tag.contains("ValuePrecision"))
        {
            this.valuePrecision = clamp(tag.getInt("ValuePrecision"), 0, 4);
        }
        if (tag.contains("ValueColor"))
        {
            this.valueColor = tag.getInt("ValueColor");
        }
        if (tag.contains("StartAngle"))
        {
            double angle = tag.getDouble("StartAngle");

            this.startAngle = Double.isNaN(angle) ? -90.0 : angle;
        }
        if (tag.contains("SweepAngle"))
        {
            double angle = tag.getDouble("SweepAngle");

            this.sweepAngle = Double.isNaN(angle) ? 360.0 : clamp(angle, 1.0, 360.0);
        }
        if (tag.contains("Segments"))
        {
            this.segments = clamp(tag.getInt("Segments"), 8, 256);
        }
        if (tag.contains("Padding"))
        {
            this.padding = clamp(tag.getInt("Padding"), 0, 32);
        }
    }

    /**
     * Clamp an integer value into the given inclusive range.
     *
     * @param value value to clamp
     * @param min minimum allowed value
     * @param max maximum allowed value
     * @return clamped value
     */
    @DiscardMethod
    private static int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Clamp a double value into the given inclusive range.
     *
     * @param value value to clamp
     * @param min minimum allowed value
     * @param max maximum allowed value
     * @return clamped value
     */
    @DiscardMethod
    private static double clamp(double value, double min, double max)
    {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Add an opaque alpha channel to RGB colors whose alpha byte is zero.
     *
     * @param color ARGB or RGB color
     * @return normalized ARGB color
     */
    @DiscardMethod
    private static int normalizeColor(int color)
    {
        return (color >>> 24) == 0 ? (0xff000000 | color) : color;
    }

    /**
     * Client-side circular progress GUI element that renders the optional
     * background plate, border, ring track, progress arc and center label and
     * value text.
     */
    @Environment(EnvType.CLIENT)
    private static class CircularProgressElement extends GuiElement
    {
        /** Current progress value. */
        public double value = 0;
        /** Lower bound of the progress range. */
        public double min = 0;
        /** Upper bound of the progress range. */
        public double max = 100;
        /** Ring stroke thickness in pixels. */
        public int thickness = 8;
        /** Fill color of the progress arc in ARGB format. */
        public int fillColor = 0xff38bdf8;
        /** Color of the unfilled track ring in ARGB format. */
        public int backgroundColor = 0xff1e293b;
        /** Optional hover fill color in ARGB format. */
        public Integer hoverFillColor;
        /** Optional disabled fill color in ARGB format. */
        public Integer disabledFillColor;
        /** Optional border color in ARGB format. */
        public Integer borderColor;
        /** Optional hover border color in ARGB format. */
        public Integer hoverBorderColor;
        /** Optional disabled border color in ARGB format. */
        public Integer disabledBorderColor;
        /** Border thickness in pixels. */
        public int borderThickness = 1;
        /** Corner radius of the optional background plate in pixels. */
        public int radius = 0;
        /** Optional background plate color in ARGB format. */
        public Integer background;
        /** Optional hover background plate color in ARGB format. */
        public Integer hoverBackground;
        /** Optional disabled background plate color in ARGB format. */
        public Integer disabledBackground;
        /** Center label text. */
        public String label = "";
        /** Whether the center label is drawn. */
        public boolean showLabel = true;
        /** Scale factor of the center label. */
        public double labelScale = 1.4;
        /** Color of the center label in ARGB format. */
        public int labelColor = 0xffe2e8f0;
        /** Whether center text is drawn with a drop shadow. */
        public boolean textShadow = false;
        /** Whether the formatted value is drawn in the center. */
        public boolean showValue = false;
        /** Number of decimal places used for the displayed value. */
        public int valuePrecision = 0;
        /** Color of the value text in ARGB format. */
        public int valueColor = 0xff94a3b8;
        /** Start angle of the ring in degrees. */
        public double startAngle = -90.0;
        /** Angular length of the ring in degrees. */
        public double sweepAngle = 360.0;
        /** Minimum number of ring segments. */
        public int segments = 72;
        /** Inner padding between the element frame and the ring in pixels. */
        public int padding = 2;

        /**
         * Create a new circular progress element.
         *
         * <pre>{@code
         * CircularProgressElement ring = new CircularProgressElement(mc);
         * }</pre>
         *
         * @param mc Minecraft client instance
         */
        public CircularProgressElement(MinecraftClient mc)
        {
            super(mc);
        }

        /**
         * Compute the normalized progress fraction in the {@code 0..1} range.
         *
         * @return progress fraction between 0 and 1
         */
        private double progress()
        {
            double range = this.max - this.min;

            if (range <= 0.0 || Double.isNaN(range))
            {
                return 0.0;
            }

            double fraction = (this.value - this.min) / range;

            if (Double.isNaN(fraction))
            {
                return 0.0;
            }

            return clamp(fraction, 0.0, 1.0);
        }

        /**
         * Format the current value using the configured number of decimal
         * places.
         *
         * @return formatted value text
         */
        private String formatValue()
        {
            int precision = clamp(this.valuePrecision, 0, 4);

            if (Double.isNaN(this.value) || Double.isInfinite(this.value))
            {
                return String.valueOf(this.value);
            }

            return String.format(Locale.ROOT, "%." + precision + "f", this.value);
        }

        /**
         * Draw the optional background plate, ring track, progress arc, border
         * and center text.
         *
         * <pre>{@code
         * // Called automatically by the UI screen every frame
         * element.draw(context);
         * }</pre>
         *
         * @param context GUI context for the current frame
         */
        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                GuiDraw.bindDrawContext(draw);

                boolean disabled = !this.isEnabled();
                boolean hovered = !disabled && this.area.isInside(context);
                int plateRadius = clamp(this.radius, 0, 32);
                int outlineThickness = Math.max(1, this.borderThickness);
                Integer plate = GuiUIUtils.stateColor(this.background, this.hoverBackground, this.disabledBackground,
                    disabled, hovered);

                if (plate != null)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(plate), plateRadius);
                }

                this.drawRing(draw, disabled, hovered);

                Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor, this.disabledBorderColor,
                    disabled, hovered);

                if (border != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(border), outlineThickness, plateRadius);
                }

                this.drawCenterText(draw);
            }

            super.draw(context);
        }

        /**
         * Draw the unfilled track ring and the filled progress arc.
         *
         * @param draw draw context to paint with
         * @param disabled whether the element is disabled
         * @param hovered whether the pointer hovers over the element
         */
        private void drawRing(DrawContext draw, boolean disabled, boolean hovered)
        {
            int pad = clamp(this.padding, 0, 32);
            float outerRadius = Math.min(this.area.w, this.area.h) / 2f - pad;

            if (outerRadius < 1f)
            {
                return;
            }

            int requestedThickness = clamp(this.thickness, 2, 32);
            int ringThickness = Math.min(requestedThickness, Math.max(2, (int) Math.floor(outerRadius)));
            float ringRadius = outerRadius - ringThickness / 2f;

            if (ringRadius <= 0f)
            {
                return;
            }

            double sweep = Double.isNaN(this.sweepAngle) ? 360.0 : clamp(this.sweepAngle, 1.0, 360.0);
            double start = Double.isNaN(this.startAngle) ? -90.0 : this.startAngle;
            int centerX = this.area.x + this.area.w / 2;
            int centerY = this.area.y + this.area.h / 2;
            int requestedSegments = clamp(this.segments, 8, 256);
            double circumference = Math.toRadians(sweep) * ringRadius;
            int needed = (int) Math.ceil(circumference / Math.max(1.0, ringThickness * 0.5));
            int trackSteps = Math.max(requestedSegments, Math.min(2048, needed));

            int trackColor = normalizeColor(this.backgroundColor);

            this.drawArc(draw, centerX, centerY, ringRadius, start, sweep, ringThickness, trackSteps, trackColor);

            double fraction = this.progress();

            if (fraction > 0.0)
            {
                int fillSteps = Math.max(1, (int) Math.ceil(trackSteps * fraction));
                int fill = normalizeColor(disabled && this.disabledFillColor != null ? this.disabledFillColor
                    : (hovered && this.hoverFillColor != null ? this.hoverFillColor : this.fillColor));

                this.drawArc(draw, centerX, centerY, ringRadius, start, sweep * fraction, ringThickness, fillSteps, fill);
            }
        }

        /**
         * Draw a thick circular arc by stamping small filled circles along the
         * circle at the requested radius.
         *
         * @param draw draw context to paint with
         * @param centerX center X of the ring
         * @param centerY center Y of the ring
         * @param radius radius of the stroke center line
         * @param startAngle start angle in degrees
         * @param sweepAngle angular length in degrees
         * @param diameter stroke diameter in pixels
         * @param steps number of steps along the arc
         * @param color ARGB stroke color
         */
        private void drawArc(DrawContext draw, int centerX, int centerY, float radius, double startAngle,
            double sweepAngle, int diameter, int steps, int color)
        {
            if (steps <= 0 || sweepAngle <= 0.0 || diameter <= 0)
            {
                return;
            }

            int radiusInPixels = diameter / 2;

            for (int i = 0; i <= steps; i++)
            {
                double angle = Math.toRadians(startAngle + sweepAngle * (i / (double) steps));
                int x = (int) Math.round(centerX + Math.cos(angle) * radius);
                int y = (int) Math.round(centerY + Math.sin(angle) * radius);
                int x1 = x - radiusInPixels;
                int y1 = y - radiusInPixels;

                GuiUIUtils.fillRounded(draw, x1, y1, x1 + diameter, y1 + diameter, color, radiusInPixels);
            }
        }

        /**
         * Draw the center label and formatted value text, centered in the
         * element frame. When both are visible the label is placed above the
         * value.
         *
         * @param draw draw context to paint with
         */
        private void drawCenterText(DrawContext draw)
        {
            TextRenderer font = this.font != null ? this.font : (this.mc != null ? this.mc.textRenderer : null);

            if (font == null)
            {
                return;
            }

            String labelText = this.label == null ? "" : this.label;
            boolean drawLabel = this.showLabel && !labelText.isEmpty();
            boolean drawValue = this.showValue;

            if (!drawLabel && !drawValue)
            {
                return;
            }

            float scale = Double.isNaN(this.labelScale) ? 1f : (float) clamp(this.labelScale, 0.5, 4.0);
            int fontHeight = GuiDraw.fontHeight(font);
            float centerX = this.area.x + this.area.w / 2f;
            float centerY = this.area.y + this.area.h / 2f;
            float labelHeight = drawLabel ? fontHeight * scale : 0f;
            float valueHeight = drawValue ? fontHeight : 0f;
            float spacing = drawLabel && drawValue ? 2f : 0f;
            float top = centerY - (labelHeight + spacing + valueHeight) / 2f;

            if (drawLabel)
            {
                this.drawCenteredText(draw, font, labelText, centerX, top, scale,
                    normalizeColor(this.labelColor), this.textShadow);
                top += labelHeight + spacing;
            }

            if (drawValue)
            {
                this.drawCenteredText(draw, font, this.formatValue(), centerX, top, 1f,
                    normalizeColor(this.valueColor), this.textShadow);
            }
        }

        /**
         * Draw a single line of text centered horizontally around the given X
         * coordinate with optional scaling and shadow.
         *
         * @param draw draw context to paint with
         * @param font font used to measure and draw the text
         * @param text text to draw
         * @param centerX horizontal center position
         * @param top Y coordinate of the top of the text
         * @param scale text scale factor
         * @param color ARGB text color
         * @param shadow whether to draw a drop shadow
         */
        private void drawCenteredText(DrawContext draw, TextRenderer font, String text, float centerX, float top,
            float scale, int color, boolean shadow)
        {
            if (text == null || text.isEmpty())
            {
                return;
            }

            float width = GuiDraw.textWidth(font, text) * scale;
            float x = centerX - width / 2f;

            if (Math.abs(scale - 1f) < 0.001f)
            {
                GuiDraw.drawString(font, text, Math.round(x), Math.round(top), color, shadow);
            }
            else
            {
                MatrixStack matrices = draw.getMatrices();

                matrices.push();
                matrices.translate(x, top, 0f);
                matrices.scale(scale, scale, 1f);
                draw.drawText(font, text, 0, 0, color, shadow);
                matrices.pop();
            }
        }
    }
}
