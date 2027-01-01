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
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;

import java.util.Locale;
import java.util.function.Consumer;

/**
 * Rotary knob UI component.
 *
 * <p>This component displays a circular dial with an arc-shaped track and a
 * circular knob in the center. The track spans {@link #sweepAngle} degrees
 * starting at {@link #startAngle} (angles are measured in screen coordinates
 * in degrees, so {@code 0} points right, {@code 90} down, {@code 180} left and
 * {@code 270} up). The default start angle of {@code 135} degrees and sweep
 * angle of {@code 270} degrees place the min value at the bottom-left and the
 * max value at the bottom-right, leaving a gap at the bottom of the dial.</p>
 *
 * <p>The portion of the arc between {@link #min} and {@link #value} is drawn
 * in {@link #fillColor} (optionally blending into {@link #fillColor2} along
 * the filled arc), while the remaining arc is drawn in {@link #trackColor}.
 * The track thickness is controlled by {@link #thickness}, and the knob
 * circle radius is {@link #knobRatio} of the outer dial radius. A small
 * indicator dot marks the current value angle on the knob. The optional
 * {@link #label} is drawn centered near the bottom of the component area and
 * the optional formatted value is drawn centered near the top when
 * {@link #showValue} is enabled.</p>
 *
 * <p>Interaction works by pressing the left mouse button anywhere inside the
 * component area and dragging vertically: dragging up increases the value and
 * dragging down decreases it, spanning the whole {@link #min}..{@link #max}
 * range over roughly 80% of the component height. The value is snapped to
 * {@link #step} when it is greater than zero. When this component has a
 * non-empty ID, every value change is written as a double under {@code id}
 * into the UI context data and the component is marked dirty using its update
 * delay. {@link #populateData(NbtCompound)} writes the initial value so the
 * handler script receives it immediately.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var knob = ui.knob(0, 100, 40).id("volume").label("Volume").showValue(true);
 *
 *     knob.step(5).thickness(5).fillColor(0xff38bdf8);
 *     knob.rxy(0.5, 0.5).wh(72, 72).anchor(0.5);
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
public class UIKnobComponent extends UIComponent
{
    /**
     * Current value of the knob. Clamped to {@code min..max} when set through
     * {@link #value(double)}, {@link #min(double)}, {@link #max(double)},
     * {@link #range(double, double)}, populated, serialized and rendered. The
     * default is {@code 0}.
     */
    public double value = 0;

    /**
     * Lower bound of the knob's value range. The default is {@code 0}.
     */
    public double min = 0;

    /**
     * Upper bound of the knob's value range. The default is {@code 1}.
     */
    public double max = 1;

    /**
     * Step increment used while dragging. {@code 0} (the default) allows
     * continuous values; negative values are clamped to {@code 0}.
     */
    public double step = 0;

    /**
     * Optional text label drawn centered near the bottom of the component
     * area when {@link #showLabel} is enabled. Empty by default.
     */
    public String label = "";

    /**
     * Whether {@link #label} is drawn. Enabled by default; when disabled or
     * when the label is empty, no label is drawn.
     */
    public boolean showLabel = true;

    /**
     * Whether the current value is drawn as formatted text centered near the
     * top of the component area. Disabled by default.
     */
    public boolean showValue = false;

    /**
     * Amount of decimal places used when formatting the value text for
     * {@link #showValue}. Clamped to {@code 0..4}; the default is {@code 0}.
     */
    public int valuePrecision = 0;

    /**
     * Color of the unfilled part of the dial track in ARGB format. Defaults to
     * {@code 0xff1e293b}.
     */
    public int trackColor = 0xff1e293b;

    /**
     * Color of the filled part of the dial track in ARGB format. Defaults to
     * {@code 0xff38bdf8}.
     */
    public int fillColor = 0xff38bdf8;

    /**
     * Optional second color of the filled part of the dial track in ARGB
     * format, used as a gradient end color along the filled arc, or
     * {@code null} (the default) for a solid fill.
     */
    public Integer fillColor2 = null;

    /**
     * Optional fill color used while the pointer hovers over the component,
     * in ARGB format, or {@code null} to fall back to {@link #fillColor}.
     */
    public Integer hoverFillColor = null;

    /**
     * Optional fill color used while the component is disabled, in ARGB
     * format, or {@code null} to fall back to {@link #fillColor}.
     */
    public Integer disabledFillColor = null;

    /**
     * Color of the circular knob in the center of the dial in ARGB format.
     * Defaults to {@code 0xffe2e8f0}.
     */
    public int knobColor = 0xffe2e8f0;

    /**
     * Optional knob color used while the pointer hovers over the component,
     * in ARGB format, or {@code null} to fall back to {@link #knobColor}.
     */
    public Integer knobHoverColor = null;

    /**
     * Optional knob color used while the component is disabled, in ARGB
     * format, or {@code null} to fall back to {@link #knobColor}.
     */
    public Integer knobDisabledColor = null;

    /**
     * Optional frame border color of the component in ARGB format, or
     * {@code null} (the default) to draw no border.
     */
    public Integer borderColor = null;

    /**
     * Optional frame border color used while the pointer hovers over the
     * component, in ARGB format, or {@code null} to fall back to
     * {@link #borderColor}.
     */
    public Integer hoverBorderColor = null;

    /**
     * Optional frame border color used while the component is disabled, in
     * ARGB format, or {@code null} to fall back to {@link #borderColor}.
     */
    public Integer disabledBorderColor = null;

    /**
     * Frame border thickness in pixels. Values below {@code 1} are clamped
     * to {@code 1}. The default is {@code 1}.
     */
    public int borderThickness = 1;

    /**
     * Thickness of the dial track ring in pixels. Clamped to {@code 1..24};
     * the default is {@code 4}.
     */
    public int thickness = 4;

    /**
     * Radius of the center knob circle as a fraction of the outer dial
     * radius. Clamped to {@code 0.2..0.9}; the default is {@code 0.55}.
     */
    public double knobRatio = 0.55;

    /**
     * Angle in degrees at which the minimum value is placed. Angles use
     * screen coordinates ({@code 0} points right, {@code 90} down,
     * {@code 180} left, {@code 270} up). The default is {@code 135}.
     */
    public double startAngle = 135.0;

    /**
     * Angular span of the dial track in degrees, starting at
     * {@link #startAngle}. Positive values sweep in the direction of
     * increasing screen angles. Clamped to {@code -360..360}; the default is
     * {@code 270}.
     */
    public double sweepAngle = 270.0;

    /**
     * Color of the label text in ARGB format. Defaults to
     * {@code 0xffe2e8f0}.
     */
    public int labelColor = 0xffe2e8f0;

    /**
     * Color of the formatted value text drawn when {@link #showValue} is
     * enabled, in ARGB format. Defaults to {@code 0xff94a3b8}.
     */
    public int valueColor = 0xff94a3b8;

    /**
     * Whether the label and value texts are drawn with a drop shadow.
     * Disabled by default.
     */
    public boolean textShadow = false;

    /**
     * Optional background color drawn behind the whole component in ARGB
     * format, or {@code null} (the default) to draw no background.
     */
    public Integer background = null;

    /**
     * Set the current value of the knob and mark the {@code "Value"}
     * property as changed. Values are clamped to the current
     * {@link #min}..{@link #max} range.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).value(75);
     * }</pre>
     *
     * @param value new knob value, clamped to {@code min..max}
     * @return this component for chaining
     */
    public UIKnobComponent value(double value)
    {
        double clamped = this.clampValue(value);

        if (this.value != clamped)
        {
            this.change("Value");
            this.value = clamped;
        }

        return this;
    }

    /**
     * Set the lower bound of the knob's value range and mark the
     * {@code "Min"} property as changed. If the current value falls outside
     * the updated range it is clamped and the {@code "Value"} property is
     * marked as changed as well.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).min(-50);
     * }</pre>
     *
     * @param min lower bound of the value range
     * @return this component for chaining
     */
    public UIKnobComponent min(double min)
    {
        if (this.min != min)
        {
            this.change("Min");
            this.min = min;
            this.value(this.clampValue(this.value));
        }

        return this;
    }

    /**
     * Set the upper bound of the knob's value range and mark the
     * {@code "Max"} property as changed. If the current value falls outside
     * the updated range it is clamped and the {@code "Value"} property is
     * marked as changed as well.
     *
     * <pre>{@code
     * ui.knob(0, 1, 0.5).max(10);
     * }</pre>
     *
     * @param max upper bound of the value range
     * @return this component for chaining
     */
    public UIKnobComponent max(double max)
    {
        if (this.max != max)
        {
            this.change("Max");
            this.max = max;
            this.value(this.clampValue(this.value));
        }

        return this;
    }

    /**
     * Set both bounds of the knob's value range at once and clamp the
     * current value into the new range. Marks {@code "Min"} and/or
     * {@code "Max"} as changed when they differ, and {@code "Value"} when
     * clamping changes the current value.
     *
     * <pre>{@code
     * ui.knob().range(0, 360).value(180);
     * }</pre>
     *
     * @param min lower bound of the value range
     * @param max upper bound of the value range
     * @return this component for chaining
     */
    public UIKnobComponent range(double min, double max)
    {
        if (this.min != min || this.max != max)
        {
            if (this.min != min)
            {
                this.change("Min");
                this.min = min;
            }
            if (this.max != max)
            {
                this.change("Max");
                this.max = max;
            }

            this.value(this.clampValue(this.value));
        }

        return this;
    }

    /**
     * Set the step increment used while dragging and mark the {@code "Step"}
     * property as changed. Negative values are clamped to {@code 0}, which
     * allows continuous values.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).step(5);
     * }</pre>
     *
     * @param step step increment, clamped to at least {@code 0}
     * @return this component for chaining
     */
    public UIKnobComponent step(double step)
    {
        double value = Math.max(0, step);

        if (this.step != value)
        {
            this.change("Step");
            this.step = value;
        }

        return this;
    }

    /**
     * Set the label text drawn below the dial and mark the {@code "Label"}
     * property as changed. {@code null} is converted to an empty string.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).label("Volume");
     * }</pre>
     *
     * @param label label text, or {@code null} for no label
     * @return this component for chaining
     */
    public UIKnobComponent label(String label)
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
     * Set whether the label is drawn and mark the {@code "ShowLabel"}
     * property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).label("Volume").showLabel(false);
     * }</pre>
     *
     * @param show {@code true} to draw the label, {@code false} to hide it
     * @return this component for chaining
     */
    public UIKnobComponent showLabel(boolean show)
    {
        if (this.showLabel != show)
        {
            this.change("ShowLabel");
            this.showLabel = show;
        }

        return this;
    }

    /**
     * Set whether the formatted value text is drawn and mark the
     * {@code "ShowValue"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).showValue(true).valuePrecision(1);
     * }</pre>
     *
     * @param show {@code true} to draw the value text, {@code false} to hide it
     * @return this component for chaining
     */
    public UIKnobComponent showValue(boolean show)
    {
        if (this.showValue != show)
        {
            this.change("ShowValue");
            this.showValue = show;
        }

        return this;
    }

    /**
     * Set the amount of decimal places used for the optional value text and
     * mark the {@code "ValuePrecision"} property as changed. Values are
     * clamped to {@code 0..4}; the default is {@code 0}.
     *
     * <pre>{@code
     * ui.knob(0, 1, 0.5).showValue(true).valuePrecision(2);
     * }</pre>
     *
     * @param precision decimal places, clamped to {@code 0..4}
     * @return this component for chaining
     */
    public UIKnobComponent valuePrecision(int precision)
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
     * Set the color of the unfilled dial track in ARGB format and mark the
     * {@code "TrackColor"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).trackColor(0xff1e293b);
     * }</pre>
     *
     * @param color unfilled track ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent trackColor(int color)
    {
        if (this.trackColor != color)
        {
            this.change("TrackColor");
            this.trackColor = color;
        }

        return this;
    }

    /**
     * Set the color of the filled dial track in ARGB format and mark the
     * {@code "FillColor"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).fillColor(0xff38bdf8);
     * }</pre>
     *
     * @param color filled track ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent fillColor(int color)
    {
        if (this.fillColor != color)
        {
            this.change("FillColor");
            this.fillColor = color;
        }

        return this;
    }

    /**
     * Set the optional gradient end color of the filled dial track in ARGB
     * format and mark the {@code "FillColor2"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).fillColor(0xff38bdf8).fillColor2(0xffa855f7);
     * }</pre>
     *
     * @param color gradient end ARGB color of the filled track
     * @return this component for chaining
     */
    public UIKnobComponent fillColor2(int color)
    {
        if (this.fillColor2 == null || this.fillColor2 != color)
        {
            this.change("FillColor2");
            this.fillColor2 = color;
        }

        return this;
    }

    /**
     * Set the filled track color used while the pointer hovers over the
     * component and mark the {@code "HoverFillColor"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).hoverFillColor(0xff7dd3fc);
     * }</pre>
     *
     * @param color hovered filled track ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent hoverFillColor(int color)
    {
        if (this.hoverFillColor == null || this.hoverFillColor != color)
        {
            this.change("HoverFillColor");
            this.hoverFillColor = color;
        }

        return this;
    }

    /**
     * Set the filled track color used while the component is disabled and
     * mark the {@code "DisabledFillColor"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).disabledFillColor(0xff475569).enabled(false);
     * }</pre>
     *
     * @param color disabled filled track ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent disabledFillColor(int color)
    {
        if (this.disabledFillColor == null || this.disabledFillColor != color)
        {
            this.change("DisabledFillColor");
            this.disabledFillColor = color;
        }

        return this;
    }

    /**
     * Set the color of the center knob circle in ARGB format and mark the
     * {@code "KnobColor"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).knobColor(0xffe2e8f0);
     * }</pre>
     *
     * @param color knob ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent knobColor(int color)
    {
        if (this.knobColor != color)
        {
            this.change("KnobColor");
            this.knobColor = color;
        }

        return this;
    }

    /**
     * Set the knob color used while the pointer hovers over the component
     * and mark the {@code "KnobHoverColor"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).knobHoverColor(0xffffffff);
     * }</pre>
     *
     * @param color hovered knob ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent knobHoverColor(int color)
    {
        if (this.knobHoverColor == null || this.knobHoverColor != color)
        {
            this.change("KnobHoverColor");
            this.knobHoverColor = color;
        }

        return this;
    }

    /**
     * Set the knob color used while the component is disabled and mark the
     * {@code "KnobDisabledColor"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).knobDisabledColor(0xff94a3b8).enabled(false);
     * }</pre>
     *
     * @param color disabled knob ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent knobDisabledColor(int color)
    {
        if (this.knobDisabledColor == null || this.knobDisabledColor != color)
        {
            this.change("KnobDisabledColor");
            this.knobDisabledColor = color;
        }

        return this;
    }

    /**
     * Set the normal, hovered and disabled knob colors at once in ARGB
     * format and mark the corresponding properties as changed when they
     * differ.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).knobColors(0xffe2e8f0, 0xffffffff, 0xff94a3b8);
     * }</pre>
     *
     * @param normal normal knob ARGB color
     * @param hover hovered knob ARGB color
     * @param disabled disabled knob ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent knobColors(int normal, int hover, int disabled)
    {
        boolean changed = this.knobColor != normal
            || this.knobHoverColor == null || this.knobHoverColor != hover
            || this.knobDisabledColor == null || this.knobDisabledColor != disabled;

        if (changed)
        {
            this.change("KnobColor", "KnobHoverColor", "KnobDisabledColor");
            this.knobColor = normal;
            this.knobHoverColor = hover;
            this.knobDisabledColor = disabled;
        }

        return this;
    }

    /**
     * Set the frame border color of the component in ARGB format and mark
     * the {@code "BorderColor"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).borderColor(0xff334155).borderThickness(1);
     * }</pre>
     *
     * @param color normal border ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent borderColor(int color)
    {
        if (this.borderColor == null || this.borderColor != color)
        {
            this.change("BorderColor");
            this.borderColor = color;
        }

        return this;
    }

    /**
     * Set the frame border color used while the pointer hovers over the
     * component and mark the {@code "HoverBorderColor"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).borderColor(0xff334155).hoverBorderColor(0xff94a3b8);
     * }</pre>
     *
     * @param color hovered border ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent hoverBorderColor(int color)
    {
        if (this.hoverBorderColor == null || this.hoverBorderColor != color)
        {
            this.change("HoverBorderColor");
            this.hoverBorderColor = color;
        }

        return this;
    }

    /**
     * Set the frame border color used while the component is disabled and
     * mark the {@code "DisabledBorderColor"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).borderColor(0xff334155).disabledBorderColor(0xff1e293b).enabled(false);
     * }</pre>
     *
     * @param color disabled border ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent disabledBorderColor(int color)
    {
        if (this.disabledBorderColor == null || this.disabledBorderColor != color)
        {
            this.change("DisabledBorderColor");
            this.disabledBorderColor = color;
        }

        return this;
    }

    /**
     * Set the normal, hovered and disabled frame border colors at once in
     * ARGB format and mark the corresponding properties as changed when they
     * differ.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).borderColors(0xff334155, 0xff94a3b8, 0xff1e293b);
     * }</pre>
     *
     * @param normal normal border ARGB color
     * @param hover hovered border ARGB color
     * @param disabled disabled border ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent borderColors(int normal, int hover, int disabled)
    {
        boolean changed = this.borderColor == null || this.borderColor != normal
            || this.hoverBorderColor == null || this.hoverBorderColor != hover
            || this.disabledBorderColor == null || this.disabledBorderColor != disabled;

        if (changed)
        {
            this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");
            this.borderColor = normal;
            this.hoverBorderColor = hover;
            this.disabledBorderColor = disabled;
        }

        return this;
    }

    /**
     * Set the frame border thickness in pixels and mark the
     * {@code "BorderThickness"} property as changed. Values below {@code 1}
     * are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).borderColor(0xff334155).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels, clamped to at least 1
     * @return this component for chaining
     */
    public UIKnobComponent borderThickness(int thickness)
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
     * Set the thickness of the dial track ring in pixels and mark the
     * {@code "Thickness"} property as changed. Values are clamped to
     * {@code 1..24}; the default is {@code 4}.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).thickness(6);
     * }</pre>
     *
     * @param thickness track ring thickness in pixels, clamped to {@code 1..24}
     * @return this component for chaining
     */
    public UIKnobComponent thickness(int thickness)
    {
        int value = clamp(thickness, 1, 24);

        if (this.thickness != value)
        {
            this.change("Thickness");
            this.thickness = value;
        }

        return this;
    }

    /**
     * Set the knob circle radius as a fraction of the outer dial radius and
     * mark the {@code "KnobRatio"} property as changed. Values are clamped to
     * {@code 0.2..0.9}; the default is {@code 0.55}.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).knobRatio(0.6);
     * }</pre>
     *
     * @param ratio knob radius fraction, clamped to {@code 0.2..0.9}
     * @return this component for chaining
     */
    public UIKnobComponent knobRatio(double ratio)
    {
        double value = clampDouble(ratio, 0.2, 0.9);

        if (this.knobRatio != value)
        {
            this.change("KnobRatio");
            this.knobRatio = value;
        }

        return this;
    }

    /**
     * Set the angle in degrees at which the minimum value is placed and mark
     * the {@code "StartAngle"} property as changed. Angles use screen
     * coordinates ({@code 0} points right, {@code 90} down, {@code 180} left,
     * {@code 270} up).
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).startAngle(135).sweepAngle(270);
     * }</pre>
     *
     * @param angle start angle in degrees
     * @return this component for chaining
     */
    public UIKnobComponent startAngle(double angle)
    {
        if (this.startAngle != angle)
        {
            this.change("StartAngle");
            this.startAngle = angle;
        }

        return this;
    }

    /**
     * Set the angular span of the dial track in degrees and mark the
     * {@code "SweepAngle"} property as changed. Positive values sweep from
     * {@link #startAngle} toward increasing screen angles. Values are clamped
     * to {@code -360..360}; the default is {@code 270}.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).startAngle(135).sweepAngle(270);
     * }</pre>
     *
     * @param angle sweep angle in degrees, clamped to {@code -360..360}
     * @return this component for chaining
     */
    public UIKnobComponent sweepAngle(double angle)
    {
        double value = clampDouble(angle, -360, 360);

        if (this.sweepAngle != value)
        {
            this.change("SweepAngle");
            this.sweepAngle = value;
        }

        return this;
    }

    /**
     * Set the label text color in ARGB format and mark the
     * {@code "LabelColor"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).label("Volume").labelColor(0xffe2e8f0);
     * }</pre>
     *
     * @param color label ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent labelColor(int color)
    {
        if (this.labelColor != color)
        {
            this.change("LabelColor");
            this.labelColor = color;
        }

        return this;
    }

    /**
     * Set the formatted value text color in ARGB format and mark the
     * {@code "ValueColor"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).showValue(true).valueColor(0xff94a3b8);
     * }</pre>
     *
     * @param color value text ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent valueColor(int color)
    {
        if (this.valueColor != color)
        {
            this.change("ValueColor");
            this.valueColor = color;
        }

        return this;
    }

    /**
     * Set whether the label and value texts are drawn with a drop shadow and
     * mark the {@code "TextShadow"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).label("Volume").textShadow(true);
     * }</pre>
     *
     * @param shadow {@code true} to draw text shadows, {@code false} for flat text
     * @return this component for chaining
     */
    public UIKnobComponent textShadow(boolean shadow)
    {
        if (this.textShadow != shadow)
        {
            this.change("TextShadow");
            this.textShadow = shadow;
        }

        return this;
    }

    /**
     * Set the background color drawn behind the whole component in ARGB
     * format and mark the {@code "Background"} property as changed.
     *
     * <pre>{@code
     * ui.knob(0, 100, 40).background(0xff0f172a);
     * }</pre>
     *
     * @param color background ARGB color
     * @return this component for chaining
     */
    public UIKnobComponent background(int color)
    {
        if (this.background == null || this.background != color)
        {
            this.change("Background");
            this.background = color;
        }

        return this;
    }

    /**
     * Create the underlying client-side knob GUI element for the given
     * Minecraft client and UI context.
     *
     * <p>The element is configured from this component's range, value, label
     * and style fields. Its drag callback updates {@link #value} and, when
     * the component has a non-empty ID, writes the new double value under
     * {@code id} into {@code context.data} before marking the component as
     * dirty with its update delay.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var knob = ui.knob(0, 100, 40).id("volume").label("Volume");
     *
     *     knob.rxy(0.5, 0.5).wh(72, 72).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element and receive the value
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        KnobElement element = new KnobElement(mc);

        this.applyTo(element);

        element.callback = value ->
        {
            this.value = value;

            if (!this.id.isEmpty())
            {
                context.data.putDouble(this.id, value);
                context.dirty(this.id, this.updateDelay);
            }
        };

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side knob element by
     * copying all of this component's fields onto it. All other properties
     * are delegated to the base component implementation.
     *
     * <pre>{@code
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "volume")
     *     {
     *         context.get("volume").value(80);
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

        if (element instanceof KnobElement knob)
        {
            this.applyTo(knob);
        }
    }

    /**
     * Populate the given NBT compound with this component's initial value.
     * After populating the base component data, when the component has a
     * non-empty ID the clamped knob value is written as a double under
     * {@code id}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var knob = mappet.createUI(c, "handler").knob(0, 100, 40).id("volume");
     *     var tag = mappet.createCompound();
     *
     *     knob.populateData(tag.getNbtCompound());
     *     c.send("Initial volume: " + tag.getDouble("volume"));
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with the knob value
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putDouble(this.id, this.clampValue(this.value));
        }
    }

    /**
     * Serialize this knob component and all of its settings into the given
     * NBT compound. Besides the base component properties, the following
     * keys are written: {@code "Value"}, {@code "Min"}, {@code "Max"},
     * {@code "Step"}, {@code "Label"}, {@code "ShowLabel"},
     * {@code "ShowValue"}, {@code "ValuePrecision"}, {@code "TrackColor"},
     * {@code "FillColor"}, {@code "KnobColor"}, {@code "BorderThickness"},
     * {@code "Thickness"}, {@code "KnobRatio"}, {@code "StartAngle"},
     * {@code "SweepAngle"}, {@code "LabelColor"}, {@code "ValueColor"} and
     * {@code "TextShadow"}. Optional {@code "FillColor2"},
     * {@code "HoverFillColor"}, {@code "DisabledFillColor"},
     * {@code "KnobHoverColor"}, {@code "KnobDisabledColor"},
     * {@code "BorderColor"}, {@code "HoverBorderColor"},
     * {@code "DisabledBorderColor"} and {@code "Background"} keys are written
     * only when their field is not {@code null}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var knob = mappet.createUI(c, "handler").knob(0, 100, 40).id("volume");
     *     var tag = mappet.createCompound();
     *
     *     knob.label("Volume").showValue(true).thickness(6).step(5);
     *     knob.serializeNBT(tag.getNbtCompound());
     *     c.send("Serialized: " + tag.stringify());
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

        tag.putDouble("Value", this.clampValue(this.value));
        tag.putDouble("Min", this.min);
        tag.putDouble("Max", this.max);
        tag.putDouble("Step", Math.max(0, this.step));
        tag.putString("Label", this.label == null ? "" : this.label);
        tag.putBoolean("ShowLabel", this.showLabel);
        tag.putBoolean("ShowValue", this.showValue);
        tag.putInt("ValuePrecision", clamp(this.valuePrecision, 0, 4));
        tag.putInt("TrackColor", this.trackColor);
        tag.putInt("FillColor", this.fillColor);
        tag.putInt("KnobColor", this.knobColor);
        tag.putInt("BorderThickness", Math.max(1, this.borderThickness));
        tag.putInt("Thickness", clamp(this.thickness, 1, 24));
        tag.putDouble("KnobRatio", clampDouble(this.knobRatio, 0.2, 0.9));
        tag.putDouble("StartAngle", this.startAngle);
        tag.putDouble("SweepAngle", clampDouble(this.sweepAngle, -360, 360));
        tag.putInt("LabelColor", this.labelColor);
        tag.putInt("ValueColor", this.valueColor);
        tag.putBoolean("TextShadow", this.textShadow);

        if (this.fillColor2 != null)
        {
            tag.putInt("FillColor2", this.fillColor2);
        }
        if (this.hoverFillColor != null)
        {
            tag.putInt("HoverFillColor", this.hoverFillColor);
        }
        if (this.disabledFillColor != null)
        {
            tag.putInt("DisabledFillColor", this.disabledFillColor);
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
        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }
    }

    /**
     * Deserialize this knob component's settings from the given NBT
     * compound. Only keys present in the compound are applied, which allows
     * partial updates from the server to leave other fields untouched.
     * Numeric fields are clamped to their valid ranges and the value is
     * clamped into {@code min..max} after reading.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var knob = mappet.createUI(c, "handler").knob().id("volume");
     *     var tag = mappet.createCompound();
     *
     *     tag.setDouble("Min", 0);
     *     tag.setDouble("Max", 100);
     *     tag.setDouble("Value", 40);
     *     tag.setString("Label", "Volume");
     *     knob.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded volume: " + knob.value);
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
        if (tag.contains("Step"))
        {
            this.step = tag.getDouble("Step");
        }
        if (tag.contains("Label"))
        {
            String label = tag.getString("Label");

            this.label = label == null ? "" : label;
        }
        if (tag.contains("ShowLabel"))
        {
            this.showLabel = tag.getBoolean("ShowLabel");
        }
        if (tag.contains("ShowValue"))
        {
            this.showValue = tag.getBoolean("ShowValue");
        }
        if (tag.contains("ValuePrecision"))
        {
            this.valuePrecision = tag.getInt("ValuePrecision");
        }
        if (tag.contains("TrackColor"))
        {
            this.trackColor = tag.getInt("TrackColor");
        }
        if (tag.contains("FillColor"))
        {
            this.fillColor = tag.getInt("FillColor");
        }
        if (tag.contains("FillColor2"))
        {
            this.fillColor2 = tag.getInt("FillColor2");
        }
        if (tag.contains("HoverFillColor"))
        {
            this.hoverFillColor = tag.getInt("HoverFillColor");
        }
        if (tag.contains("DisabledFillColor"))
        {
            this.disabledFillColor = tag.getInt("DisabledFillColor");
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
            this.borderThickness = tag.getInt("BorderThickness");
        }
        if (tag.contains("Thickness"))
        {
            this.thickness = tag.getInt("Thickness");
        }
        if (tag.contains("KnobRatio"))
        {
            this.knobRatio = tag.getDouble("KnobRatio");
        }
        if (tag.contains("StartAngle"))
        {
            this.startAngle = tag.getDouble("StartAngle");
        }
        if (tag.contains("SweepAngle"))
        {
            this.sweepAngle = tag.getDouble("SweepAngle");
        }
        if (tag.contains("LabelColor"))
        {
            this.labelColor = tag.getInt("LabelColor");
        }
        if (tag.contains("ValueColor"))
        {
            this.valueColor = tag.getInt("ValueColor");
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }

        this.step = Math.max(0, this.step);
        this.valuePrecision = clamp(this.valuePrecision, 0, 4);
        this.borderThickness = Math.max(1, this.borderThickness);
        this.thickness = clamp(this.thickness, 1, 24);
        this.knobRatio = clampDouble(this.knobRatio, 0.2, 0.9);
        this.sweepAngle = clampDouble(this.sweepAngle, -360, 360);
        this.value = this.clampValue(this.value);
    }

    @DiscardMethod
    private double clampValue(double value)
    {
        return Math.max(this.min, Math.min(this.max, value));
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(KnobElement knob)
    {
        knob.value = this.clampValue(this.value);
        knob.min = this.min;
        knob.max = this.max;
        knob.step = Math.max(0, this.step);
        knob.label = this.label == null ? "" : this.label;
        knob.showLabel = this.showLabel;
        knob.showValue = this.showValue;
        knob.valuePrecision = clamp(this.valuePrecision, 0, 4);
        knob.trackColor = this.trackColor;
        knob.fillColor = this.fillColor;
        knob.fillColor2 = this.fillColor2;
        knob.hoverFillColor = this.hoverFillColor;
        knob.disabledFillColor = this.disabledFillColor;
        knob.knobColor = this.knobColor;
        knob.knobHoverColor = this.knobHoverColor;
        knob.knobDisabledColor = this.knobDisabledColor;
        knob.borderColor = this.borderColor;
        knob.hoverBorderColor = this.hoverBorderColor;
        knob.disabledBorderColor = this.disabledBorderColor;
        knob.borderThickness = Math.max(1, this.borderThickness);
        knob.thickness = clamp(this.thickness, 1, 24);
        knob.knobRatio = clampDouble(this.knobRatio, 0.2, 0.9);
        knob.startAngle = this.startAngle;
        knob.sweepAngle = clampDouble(this.sweepAngle, -360, 360);
        knob.labelColor = this.labelColor;
        knob.valueColor = this.valueColor;
        knob.textShadow = this.textShadow;
        knob.background = this.background;
    }

    @DiscardMethod
    private static int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    @DiscardMethod
    private static double clampDouble(double value, double min, double max)
    {
        return Math.max(min, Math.min(max, value));
    }

    @DiscardMethod
    private static int normalizeColor(int color)
    {
        return (color >>> 24) == 0 ? (0xff000000 | color) : color;
    }

    @DiscardMethod
    private static int lerpColor(int color1, int color2, double t)
    {
        t = Math.max(0, Math.min(1, t));

        int a1 = (color1 >>> 24) & 0xff;
        int r1 = (color1 >> 16) & 0xff;
        int g1 = (color1 >> 8) & 0xff;
        int b1 = color1 & 0xff;
        int a2 = (color2 >>> 24) & 0xff;
        int r2 = (color2 >> 16) & 0xff;
        int g2 = (color2 >> 8) & 0xff;
        int b2 = color2 & 0xff;

        int a = (int) Math.round(a1 + (a2 - a1) * t);
        int r = (int) Math.round(r1 + (r2 - r1) * t);
        int g = (int) Math.round(g1 + (g2 - g1) * t);
        int b = (int) Math.round(b1 + (b2 - b1) * t);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * Client-side rotary knob element that draws the dial arc, knob circle
     * and optional texts and handles vertical dragging.
     */
    @Environment(EnvType.CLIENT)
    private static class KnobElement extends GuiElement
    {
        /** Current value of the knob. */
        public double value = 0;
        /** Lower bound of the value range. */
        public double min = 0;
        /** Upper bound of the value range. */
        public double max = 1;
        /** Step increment while dragging; {@code 0} allows continuous values. */
        public double step = 0;
        /** Label drawn near the bottom of the element. */
        public String label = "";
        /** Whether the label is drawn. */
        public boolean showLabel = true;
        /** Whether the formatted value is drawn near the top of the element. */
        public boolean showValue = false;
        /** Amount of decimal places in the formatted value text. */
        public int valuePrecision = 0;
        /** Color of the unfilled dial track in ARGB format. */
        public int trackColor = 0xff1e293b;
        /** Color of the filled dial track in ARGB format. */
        public int fillColor = 0xff38bdf8;
        /** Optional gradient end color of the filled dial track. */
        public Integer fillColor2;
        /** Optional hovered filled track color. */
        public Integer hoverFillColor;
        /** Optional disabled filled track color. */
        public Integer disabledFillColor;
        /** Color of the center knob circle in ARGB format. */
        public int knobColor = 0xffe2e8f0;
        /** Optional hovered knob color. */
        public Integer knobHoverColor;
        /** Optional disabled knob color. */
        public Integer knobDisabledColor;
        /** Optional frame border color. */
        public Integer borderColor;
        /** Optional hovered frame border color. */
        public Integer hoverBorderColor;
        /** Optional disabled frame border color. */
        public Integer disabledBorderColor;
        /** Frame border thickness in pixels. */
        public int borderThickness = 1;
        /** Dial track ring thickness in pixels. */
        public int thickness = 4;
        /** Knob circle radius as a fraction of the outer dial radius. */
        public double knobRatio = 0.55;
        /** Angle in degrees where the minimum value is placed. */
        public double startAngle = 135.0;
        /** Angular span of the dial track in degrees. */
        public double sweepAngle = 270.0;
        /** Color of the label text in ARGB format. */
        public int labelColor = 0xffe2e8f0;
        /** Color of the value text in ARGB format. */
        public int valueColor = 0xff94a3b8;
        /** Whether texts are drawn with a drop shadow. */
        public boolean textShadow = false;
        /** Optional background color behind the whole element. */
        public Integer background;
        /** Callback invoked with the new value when dragging changes it. */
        public Consumer<Double> callback;

        private boolean dragging;
        private int dragStartY;
        private double dragStartValue;

        /**
         * Create a new knob element.
         *
         * @param mc Minecraft client instance
         */
        public KnobElement(MinecraftClient mc)
        {
            super(mc);
        }

        /**
         * Clamp the given raw value into the current range, optionally
         * snapping it to {@link #step}, and notify the callback when the
         * value changed and {@code notify} is {@code true}.
         *
         * @param value raw value to apply
         * @param notify whether to invoke the callback on change
         */
        public void setValueInternal(double value, boolean notify)
        {
            double clamped = Math.max(this.min, Math.min(this.max, value));

            if (this.step > 0)
            {
                clamped = this.min + Math.round((clamped - this.min) / this.step) * this.step;
                clamped = Math.max(this.min, Math.min(this.max, clamped));
            }

            boolean changed = clamped != this.value;

            this.value = clamped;

            if (notify && changed && this.callback != null)
            {
                this.callback.accept(this.value);
            }
        }

        private double normalizedValue()
        {
            double range = this.max - this.min;
            double normalized = range == 0 ? 0 : (this.value - this.min) / range;

            return Math.max(0, Math.min(1, normalized));
        }

        private void drawArc(DrawContext draw, double centerX, double centerY, double radius, double fromAngle,
            double toAngle, int arcThickness, int color, Integer color2)
        {
            double sweep = toAngle - fromAngle;

            if (arcThickness <= 0 || Math.abs(sweep) < 0.01)
            {
                return;
            }

            int d = Math.max(1, arcThickness);
            double spacing = Math.max(0.75, d * 0.35);
            double step = Math.toDegrees(spacing / Math.max(1.0, radius));

            step = Math.max(0.25, Math.min(Math.abs(sweep), step));

            int count = Math.max(1, (int) Math.ceil(Math.abs(sweep) / step));

            for (int i = 0; i <= count; i++)
            {
                double t = i / (double) count;
                double angle = Math.toRadians(fromAngle + sweep * t);
                int x = (int) Math.round(centerX + Math.cos(angle) * radius);
                int y = (int) Math.round(centerY + Math.sin(angle) * radius);
                int c = color2 != null ? lerpColor(color, color2, t) : color;
                int x1 = x - d / 2;
                int y1 = y - d / 2;

                GuiUIUtils.fillRounded(draw, x1, y1, x1 + d, y1 + d, c, d / 2);
            }
        }

        /**
         * Render the optional background and border, the dial track and
         * filled arc, the center knob with its indicator dot and the optional
         * label and value texts. Vertical dragging updates the value before
         * drawing when {@link #mouseClicked(GuiContext)} started a drag.
         *
         * @param context GUI context for the current frame
         */
        @Override
        public void draw(GuiContext context)
        {
            if (this.dragging)
            {
                if (!this.isEnabled())
                {
                    this.dragging = false;
                }
                else if (this.area.h > 0)
                {
                    double range = this.max - this.min;
                    double delta = -(context.mouseY - this.dragStartY) / Math.max(1.0, this.area.h * 0.8);
                    double target = this.dragStartValue + delta * range;

                    this.setValueInternal(target, true);
                }
            }

            DrawContext draw = context.drawContext;

            if (draw == null || this.area.w <= 0 || this.area.h <= 0)
            {
                super.draw(context);
                return;
            }

            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && (this.area.isInside(context) || this.dragging);
            int frameRadius = 6;

            if (this.background != null)
            {
                GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    normalizeColor(this.background), frameRadius);
            }

            Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor, this.disabledBorderColor, disabled, hovered);

            if (border != null)
            {
                GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    normalizeColor(border), Math.max(1, this.borderThickness), frameRadius);
            }

            int fontHeight = this.font != null ? GuiDraw.fontHeight(this.font) : 9;
            boolean hasLabel = this.showLabel && this.label != null && !this.label.isEmpty();
            int topReserve = this.showValue ? fontHeight + 2 : 0;
            int bottomReserve = hasLabel ? fontHeight + 2 : 0;
            int regionTop = this.area.y + topReserve;
            int regionHeight = this.area.h - topReserve - bottomReserve;

            if (regionHeight < 6)
            {
                regionTop = this.area.y;
                regionHeight = this.area.h;
            }

            int centerX = this.area.x + this.area.w / 2;
            int centerY = regionTop + regionHeight / 2;
            double half = Math.min(this.area.w, regionHeight) / 2.0;
            double outerRadius = Math.max(1.0, half - 2.0);
            double ratio = clampDouble(this.knobRatio, 0.2, 0.9);
            int arcThickness = clamp(this.thickness, 1, 24);

            arcThickness = Math.max(1, Math.min(arcThickness, (int) Math.floor(outerRadius)));

            double ringRadius = outerRadius - arcThickness / 2.0;
            double normalized = this.normalizedValue();
            double start = this.startAngle;
            double sweep = clampDouble(this.sweepAngle, -360, 360);
            int track = normalizeColor(this.trackColor);

            this.drawArc(draw, centerX, centerY, ringRadius, start, start + sweep, arcThickness, track, null);

            Integer resolvedFill = GuiUIUtils.stateColor((Integer) this.fillColor, this.hoverFillColor, this.disabledFillColor, disabled, hovered);
            int fill = normalizeColor(resolvedFill != null ? resolvedFill : this.fillColor);
            Integer fill2 = this.fillColor2 != null ? Integer.valueOf(normalizeColor(this.fillColor2)) : null;

            if (normalized > 0)
            {
                this.drawArc(draw, centerX, centerY, ringRadius, start, start + sweep * normalized,
                    arcThickness, fill, fill2);
            }

            int knobRadius = Math.max(1, (int) Math.round(outerRadius * ratio));
            Integer resolvedKnob = GuiUIUtils.stateColor((Integer) this.knobColor, this.knobHoverColor, this.knobDisabledColor, disabled, hovered);
            int knob = normalizeColor(resolvedKnob != null ? resolvedKnob : this.knobColor);

            GuiUIUtils.fillRounded(draw, centerX - knobRadius, centerY - knobRadius,
                centerX + knobRadius, centerY + knobRadius, knob, knobRadius);

            double angle = Math.toRadians(start + sweep * normalized);
            int dotRadius = Math.max(1, (int) Math.round(knobRadius * 0.2));
            double distance = knobRadius * 0.55;
            int dotX = (int) Math.round(centerX + Math.cos(angle) * distance);
            int dotY = (int) Math.round(centerY + Math.sin(angle) * distance);

            GuiUIUtils.fillRounded(draw, dotX - dotRadius, dotY - dotRadius,
                dotX + dotRadius, dotY + dotRadius, fill, dotRadius);

            if (hasLabel && this.font != null)
            {
                int width = GuiDraw.textWidth(this.font, this.label);
                int x = this.area.x + (this.area.w - width) / 2;
                int y = this.area.ey() - fontHeight - 1;

                GuiDraw.drawString(this.font, this.label, x, y, normalizeColor(this.labelColor), this.textShadow);
            }

            if (this.showValue && this.font != null)
            {
                String text = String.format(Locale.ROOT, "%." + clamp(this.valuePrecision, 0, 4) + "f", this.value);
                int width = GuiDraw.textWidth(this.font, text);
                int x = this.area.x + (this.area.w - width) / 2;
                int y = this.area.y + 1;

                GuiDraw.drawString(this.font, text, x, y, normalizeColor(this.valueColor), this.textShadow);
            }

            super.draw(context);
        }

        /**
         * Handle left mouse presses inside the element area by starting a
         * vertical drag from the current value. The value itself is not
         * changed on press; it changes while the mouse moves vertically and
         * the element redraws. Clicks are ignored while disabled, outside the
         * element area or when another mouse button is used.
         *
         * @param context GUI context containing mouse coordinates and button
         * @return true when the press was consumed by this element
         */
        @Override
        public boolean mouseClicked(GuiContext context)
        {
            if (super.mouseClicked(context))
            {
                return true;
            }

            if (!this.isEnabled() || context.mouseButton != 0 || !this.area.isInside(context))
            {
                return false;
            }

            this.dragging = true;
            this.dragStartY = context.mouseY;
            this.dragStartValue = this.value;

            return true;
        }

        /**
         * Stop dragging when the mouse button is released.
         *
         * @param context GUI context at the moment of release
         */
        @Override
        public void mouseReleased(GuiContext context)
        {
            this.dragging = false;
            super.mouseReleased(context);
        }
    }
}
