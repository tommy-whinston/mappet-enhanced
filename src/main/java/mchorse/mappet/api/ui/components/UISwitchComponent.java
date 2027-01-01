package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.utils.TextUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;

import java.util.function.Consumer;

/**
 * Toggle switch UI component.
 *
 * <p>This component is a modern pill-shaped toggle switch with an optional
 * text label placed either to the left or to the right of the rounded track.
 * Clicking anywhere inside the component's frame toggles the boolean
 * {@link #value}, moves the knob between the left (off) and right (on)
 * positions and, when the component has a non-empty ID, writes the new boolean
 * value into the UI context data under that ID and notifies the handler script
 * according to {@link #updateDelay}.</p>
 *
 * <p>Every visual state (on/off, hovered, disabled) has its own optional color
 * field. The track is drawn with a rounded outline using {@link #radius} and
 * the knob is inset from the track edges by {@link #knobInset}. The track width
 * is controlled by {@link #trackWidth} and the label is trimmed with an
 * ellipsis when there is not enough room left inside the component's frame.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var toggle = ui.switchControl("Enable PvP", true).id("pvp")
 *         .onColor(0xff22c55e).offColor(0xff334155).radius(12);
 *
 *     toggle.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *
 *     if (context.getLast() === "pvp")
 *     {
 *         c.send("PvP: " + context.getData().getBoolean("pvp"));
 *     }
 * }
 * }</pre>
 */
public class UISwitchComponent extends UIComponent
{
    /** Optional label text drawn next to the switch track. */
    public String label = "";

    /** Current boolean state of the switch; {@code true} means on. */
    public boolean value = false;

    /** Track color while the switch is on in ARGB format, or {@code null} for the default green. */
    public Integer onColor = 0xff22c55e;

    /** Track color while the switch is off in ARGB format, or {@code null} for the default slate. */
    public Integer offColor = 0xff334155;

    /** Track color while the switch is on and hovered in ARGB format, or {@code null} to fall back to {@link #onColor}. */
    public Integer hoverOnColor;

    /** Track color while the switch is off and hovered in ARGB format, or {@code null} to fall back to {@link #offColor}. */
    public Integer hoverOffColor;

    /** Track color while the switch is on and disabled in ARGB format, or {@code null} to fall back to {@link #onColor}. */
    public Integer disabledOnColor;

    /** Track color while the switch is off and disabled in ARGB format, or {@code null} to fall back to {@link #offColor}. */
    public Integer disabledOffColor;

    /** Knob color in ARGB format, or {@code null} for the default white. */
    public Integer knobColor = 0xffffffff;

    /** Knob color while hovered in ARGB format, or {@code null} to fall back to {@link #knobColor}. */
    public Integer knobHoverColor;

    /** Knob color while disabled in ARGB format, or {@code null} to fall back to {@link #knobColor}. */
    public Integer knobDisabledColor;

    /** Optional border color drawn around the whole component in ARGB format. */
    public Integer borderColor;

    /** Optional border color while hovered in ARGB format, or {@code null} to fall back to {@link #borderColor}. */
    public Integer hoverBorderColor;

    /** Optional border color while disabled in ARGB format, or {@code null} to fall back to {@link #borderColor}. */
    public Integer disabledBorderColor;

    /** Border thickness in pixels, clamped to at least {@code 1}. */
    public int borderThickness = 1;

    /** Corner radius of the track in pixels, clamped to {@code 0..32}. */
    public int radius = 10;

    /** Inner padding in pixels between the knob and the track edges, clamped to {@code 0..16}. */
    public int knobInset = 2;

    /** Track width in pixels, clamped to {@code 16..120}. */
    public int trackWidth = 38;

    /** Label text color in ARGB format, or {@code null} for the default light color. */
    public Integer textColor = 0xffe2e8f0;

    /** Label text color while disabled in ARGB format, or {@code null} to fall back to {@link #textColor}. */
    public Integer disabledTextColor;

    /** Whether the label text is drawn with a drop shadow. */
    public boolean textShadow = false;

    /** Side on which the label is drawn: {@code "left"} or {@code "right"}. Invalid values fall back to {@code "right"}. */
    public String labelPosition = "right";

    /** Gap in pixels between the track and the label, clamped to {@code 0..64}. */
    public int labelGap = 6;

    /**
     * Set the optional label text drawn next to the switch track. Passing
     * {@code null} clears the label.
     *
     * <pre>{@code ui.switchControl().label("Enable PvP");}</pre>
     *
     * @param label label text, or {@code null} to clear it
     * @return this component
     */
    public UISwitchComponent label(String label)
    {
        String text = label == null ? "" : label;

        if (!this.label.equals(text))
        {
            this.change("Label");
            this.label = text;
        }

        return this;
    }

    /**
     * Set the current boolean state of the switch. When {@code true} the track
     * uses the on colors and the knob sits on the right side; when
     * {@code false} it uses the off colors and the knob sits on the left.
     *
     * <pre>{@code ui.switchControl("Enable PvP", true).value(false);}</pre>
     *
     * @param value new switch state
     * @return this component
     */
    public UISwitchComponent value(boolean value)
    {
        if (this.value != value)
        {
            this.change("Value");
            this.value = value;
        }

        return this;
    }

    /**
     * Flip the current boolean state of the switch, equivalent to
     * {@code value(!value)}.
     *
     * <pre>{@code ui.switchControl("Enable PvP", false).toggle();}</pre>
     *
     * @return this component
     */
    public UISwitchComponent toggle()
    {
        return this.value(!this.value);
    }

    /**
     * Set the track color while the switch is on in ARGB
     * ({@code 0xAARRGGBB}) format.
     *
     * <pre>{@code ui.switchControl().onColor(0xff22c55e);}</pre>
     *
     * @param color on track ARGB color
     * @return this component
     */
    public UISwitchComponent onColor(int color)
    {
        if (this.onColor == null || this.onColor != color)
        {
            this.change("OnColor");
            this.onColor = color;
        }

        return this;
    }

    /**
     * Set the track color while the switch is off in ARGB
     * ({@code 0xAARRGGBB}) format.
     *
     * <pre>{@code ui.switchControl().offColor(0xff334155);}</pre>
     *
     * @param color off track ARGB color
     * @return this component
     */
    public UISwitchComponent offColor(int color)
    {
        if (this.offColor == null || this.offColor != color)
        {
            this.change("OffColor");
            this.offColor = color;
        }

        return this;
    }

    /**
     * Set the hovered track colors for the on and off states at once in ARGB
     * format.
     *
     * <pre>{@code ui.switchControl().hoverColors(0xff4ade80, 0xff475569);}</pre>
     *
     * @param on hovered on track ARGB color
     * @param off hovered off track ARGB color
     * @return this component
     */
    public UISwitchComponent hoverColors(int on, int off)
    {
        if (this.hoverOnColor == null || this.hoverOnColor != on)
        {
            this.change("HoverOnColor");
            this.hoverOnColor = on;
        }
        if (this.hoverOffColor == null || this.hoverOffColor != off)
        {
            this.change("HoverOffColor");
            this.hoverOffColor = off;
        }

        return this;
    }

    /**
     * Set the disabled track colors for the on and off states at once in ARGB
     * format.
     *
     * <pre>{@code ui.switchControl().disabledColors(0xff166534, 0xff1e293b).enabled(false);}</pre>
     *
     * @param on disabled on track ARGB color
     * @param off disabled off track ARGB color
     * @return this component
     */
    public UISwitchComponent disabledColors(int on, int off)
    {
        if (this.disabledOnColor == null || this.disabledOnColor != on)
        {
            this.change("DisabledOnColor");
            this.disabledOnColor = on;
        }
        if (this.disabledOffColor == null || this.disabledOffColor != off)
        {
            this.change("DisabledOffColor");
            this.disabledOffColor = off;
        }

        return this;
    }

    /**
     * Set the track color used while the switch is on and hovered in ARGB
     * format.
     *
     * <pre>{@code ui.switchControl().hoverOnColor(0xff4ade80);}</pre>
     *
     * @param color hovered on track ARGB color
     * @return this component
     */
    public UISwitchComponent hoverOnColor(int color)
    {
        if (this.hoverOnColor == null || this.hoverOnColor != color)
        {
            this.change("HoverOnColor");
            this.hoverOnColor = color;
        }

        return this;
    }

    /**
     * Set the track color used while the switch is off and hovered in ARGB
     * format.
     *
     * <pre>{@code ui.switchControl().hoverOffColor(0xff475569);}</pre>
     *
     * @param color hovered off track ARGB color
     * @return this component
     */
    public UISwitchComponent hoverOffColor(int color)
    {
        if (this.hoverOffColor == null || this.hoverOffColor != color)
        {
            this.change("HoverOffColor");
            this.hoverOffColor = color;
        }

        return this;
    }

    /**
     * Set the track color used while the switch is on and disabled in ARGB
     * format.
     *
     * <pre>{@code ui.switchControl().disabledOnColor(0xff166534).enabled(false);}</pre>
     *
     * @param color disabled on track ARGB color
     * @return this component
     */
    public UISwitchComponent disabledOnColor(int color)
    {
        if (this.disabledOnColor == null || this.disabledOnColor != color)
        {
            this.change("DisabledOnColor");
            this.disabledOnColor = color;
        }

        return this;
    }

    /**
     * Set the track color used while the switch is off and disabled in ARGB
     * format.
     *
     * <pre>{@code ui.switchControl().disabledOffColor(0xff1e293b).enabled(false);}</pre>
     *
     * @param color disabled off track ARGB color
     * @return this component
     */
    public UISwitchComponent disabledOffColor(int color)
    {
        if (this.disabledOffColor == null || this.disabledOffColor != color)
        {
            this.change("DisabledOffColor");
            this.disabledOffColor = color;
        }

        return this;
    }

    /**
     * Set the knob color in ARGB ({@code 0xAARRGGBB}) format.
     *
     * <pre>{@code ui.switchControl().knobColor(0xffffffff);}</pre>
     *
     * @param color knob ARGB color
     * @return this component
     */
    public UISwitchComponent knobColor(int color)
    {
        if (this.knobColor == null || this.knobColor != color)
        {
            this.change("KnobColor");
            this.knobColor = color;
        }

        return this;
    }

    /**
     * Set the knob color used while hovered in ARGB format.
     *
     * <pre>{@code ui.switchControl().knobHoverColor(0xfff8fafc);}</pre>
     *
     * @param color hovered knob ARGB color
     * @return this component
     */
    public UISwitchComponent knobHoverColor(int color)
    {
        if (this.knobHoverColor == null || this.knobHoverColor != color)
        {
            this.change("KnobHoverColor");
            this.knobHoverColor = color;
        }

        return this;
    }

    /**
     * Set the knob color used while disabled in ARGB format.
     *
     * <pre>{@code ui.switchControl().knobDisabledColor(0xff94a3b8).enabled(false);}</pre>
     *
     * @param color disabled knob ARGB color
     * @return this component
     */
    public UISwitchComponent knobDisabledColor(int color)
    {
        if (this.knobDisabledColor == null || this.knobDisabledColor != color)
        {
            this.change("KnobDisabledColor");
            this.knobDisabledColor = color;
        }

        return this;
    }

    /**
     * Set the normal, hovered and disabled knob colors at once in ARGB format.
     *
     * <pre>{@code ui.switchControl().knobColors(0xffffffff, 0xfff8fafc, 0xff94a3b8);}</pre>
     *
     * @param normal normal knob ARGB color
     * @param hover hovered knob ARGB color
     * @param disabled disabled knob ARGB color
     * @return this component
     */
    public UISwitchComponent knobColors(int normal, int hover, int disabled)
    {
        if (this.knobColor == null || this.knobColor != normal)
        {
            this.change("KnobColor");
            this.knobColor = normal;
        }
        if (this.knobHoverColor == null || this.knobHoverColor != hover)
        {
            this.change("KnobHoverColor");
            this.knobHoverColor = hover;
        }
        if (this.knobDisabledColor == null || this.knobDisabledColor != disabled)
        {
            this.change("KnobDisabledColor");
            this.knobDisabledColor = disabled;
        }

        return this;
    }

    /**
     * Set the optional border color drawn around the whole component in ARGB
     * format.
     *
     * <pre>{@code ui.switchControl().borderColor(0xff475569);}</pre>
     *
     * @param color border ARGB color
     * @return this component
     */
    public UISwitchComponent borderColor(int color)
    {
        if (this.borderColor == null || this.borderColor != color)
        {
            this.change("BorderColor");
            this.borderColor = color;
        }

        return this;
    }

    /**
     * Set the border color used while the component is hovered in ARGB format.
     *
     * <pre>{@code ui.switchControl().borderColor(0xff475569).hoverBorderColor(0xff64748b);}</pre>
     *
     * @param color hovered border ARGB color
     * @return this component
     */
    public UISwitchComponent hoverBorderColor(int color)
    {
        if (this.hoverBorderColor == null || this.hoverBorderColor != color)
        {
            this.change("HoverBorderColor");
            this.hoverBorderColor = color;
        }

        return this;
    }

    /**
     * Set the border color used while the component is disabled in ARGB
     * format.
     *
     * <pre>{@code ui.switchControl().borderColor(0xff475569).disabledBorderColor(0xff1e293b).enabled(false);}</pre>
     *
     * @param color disabled border ARGB color
     * @return this component
     */
    public UISwitchComponent disabledBorderColor(int color)
    {
        if (this.disabledBorderColor == null || this.disabledBorderColor != color)
        {
            this.change("DisabledBorderColor");
            this.disabledBorderColor = color;
        }

        return this;
    }

    /**
     * Set the normal, hovered and disabled border colors at once in ARGB
     * format.
     *
     * <pre>{@code ui.switchControl().borderColors(0xff475569, 0xff64748b, 0xff1e293b);}</pre>
     *
     * @param normal normal border ARGB color
     * @param hover hovered border ARGB color
     * @param disabled disabled border ARGB color
     * @return this component
     */
    public UISwitchComponent borderColors(int normal, int hover, int disabled)
    {
        if (this.borderColor == null || this.borderColor != normal)
        {
            this.change("BorderColor");
            this.borderColor = normal;
        }
        if (this.hoverBorderColor == null || this.hoverBorderColor != hover)
        {
            this.change("HoverBorderColor");
            this.hoverBorderColor = hover;
        }
        if (this.disabledBorderColor == null || this.disabledBorderColor != disabled)
        {
            this.change("DisabledBorderColor");
            this.disabledBorderColor = disabled;
        }

        return this;
    }

    /**
     * Set the border thickness in pixels. Values below {@code 1} are clamped
     * to {@code 1}.
     *
     * <pre>{@code ui.switchControl().borderColor(0xff475569).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels, at least {@code 1}
     * @return this component
     */
    public UISwitchComponent borderThickness(int thickness)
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
     * Set the corner radius of the switch track in pixels. Values are clamped
     * to {@code 0..32}; {@code 0} draws square corners.
     *
     * <pre>{@code ui.switchControl().radius(12);}</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component
     */
    public UISwitchComponent radius(int radius)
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
     * Set the inner padding between the knob and the track edges in pixels.
     * Values are clamped to {@code 0..16}.
     *
     * <pre>{@code ui.switchControl().knobInset(3);}</pre>
     *
     * @param inset knob inset in pixels, clamped to {@code 0..16}
     * @return this component
     */
    public UISwitchComponent knobInset(int inset)
    {
        int value = clamp(inset, 0, 16);

        if (this.knobInset != value)
        {
            this.change("KnobInset");
            this.knobInset = value;
        }

        return this;
    }

    /**
     * Set the width of the switch track in pixels. Values are clamped to
     * {@code 16..120}.
     *
     * <pre>{@code ui.switchControl().trackWidth(44);}</pre>
     *
     * @param width track width in pixels, clamped to {@code 16..120}
     * @return this component
     */
    public UISwitchComponent trackWidth(int width)
    {
        int value = clamp(width, 16, 120);

        if (this.trackWidth != value)
        {
            this.change("TrackWidth");
            this.trackWidth = value;
        }

        return this;
    }

    /**
     * Set the label text color in ARGB ({@code 0xAARRGGBB}) format.
     *
     * <pre>{@code ui.switchControl("Enable PvP").textColor(0xffe2e8f0);}</pre>
     *
     * @param color label text ARGB color
     * @return this component
     */
    public UISwitchComponent textColor(int color)
    {
        if (this.textColor == null || this.textColor != color)
        {
            this.change("TextColor");
            this.textColor = color;
        }

        return this;
    }

    /**
     * Set the label text color used while the component is disabled in ARGB
     * format.
     *
     * <pre>{@code ui.switchControl("Enable PvP").disabledTextColor(0xff64748b).enabled(false);}</pre>
     *
     * @param color disabled label text ARGB color
     * @return this component
     */
    public UISwitchComponent disabledTextColor(int color)
    {
        if (this.disabledTextColor == null || this.disabledTextColor != color)
        {
            this.change("DisabledTextColor");
            this.disabledTextColor = color;
        }

        return this;
    }

    /**
     * Set whether the label text is drawn with a drop shadow.
     *
     * <pre>{@code ui.switchControl("Enable PvP").textShadow(true);}</pre>
     *
     * @param shadow {@code true} to draw a shadow, {@code false} for flat text
     * @return this component
     */
    public UISwitchComponent textShadow(boolean shadow)
    {
        if (this.textShadow != shadow)
        {
            this.change("TextShadow");
            this.textShadow = shadow;
        }

        return this;
    }

    /**
     * Set the side on which the label is drawn. Supported values are
     * {@code "left"} and {@code "right"}; any other value falls back to
     * {@code "right"}.
     *
     * <pre>{@code ui.switchControl("Enable PvP").labelPosition("left");}</pre>
     *
     * @param position label side, {@code "left"} or {@code "right"}
     * @return this component
     */
    public UISwitchComponent labelPosition(String position)
    {
        String value = normalizeLabelPosition(position);

        if (!this.labelPosition.equals(value))
        {
            this.change("LabelPosition");
            this.labelPosition = value;
        }

        return this;
    }

    /**
     * Set the gap in pixels between the track and the label. Values are
     * clamped to {@code 0..64}.
     *
     * <pre>{@code ui.switchControl("Enable PvP").labelGap(8);}</pre>
     *
     * @param gap gap in pixels, clamped to {@code 0..64}
     * @return this component
     */
    public UISwitchComponent labelGap(int gap)
    {
        int value = clamp(gap, 0, 64);

        if (this.labelGap != value)
        {
            this.change("LabelGap");
            this.labelGap = value;
        }

        return this;
    }

    /**
     * Create the client-side switch element for the given Minecraft client and
     * UI context. Clicking the element toggles {@link #value} and, when the
     * component has a non-empty ID, writes the new boolean into the UI context
     * data and marks it dirty using {@link #updateDelay}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var toggle = ui.switchControl("Enable PvP", true).id("pvp");
     *
     *     toggle.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element and receive the toggled value
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        SwitchElement element = new SwitchElement(mc);

        element.callback = value ->
        {
            this.value = value;

            if (!this.id.isEmpty())
            {
                context.data.putBoolean(this.id, value);
                context.dirty(this.id, this.updateDelay);
            }
        };

        this.applyTo(element);

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side switch element by
     * re-applying all of this component's fields to it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var toggle = ui.switchControl("Enable PvP", false).id("pvp");
     *
     *     toggle.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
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

        if (element instanceof SwitchElement toggle)
        {
            this.applyTo(toggle);
        }
    }

    /**
     * Copy this component's label, value, colors and layout fields onto the
     * given client-side switch element.
     *
     * @param element switch element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(SwitchElement element)
    {
        element.label = TextUtils.processColoredText(this.label == null ? "" : this.label);
        element.value = this.value;
        element.onColor = this.onColor;
        element.offColor = this.offColor;
        element.hoverOnColor = this.hoverOnColor;
        element.hoverOffColor = this.hoverOffColor;
        element.disabledOnColor = this.disabledOnColor;
        element.disabledOffColor = this.disabledOffColor;
        element.knobColor = this.knobColor;
        element.knobHoverColor = this.knobHoverColor;
        element.knobDisabledColor = this.knobDisabledColor;
        element.borderColor = this.borderColor;
        element.hoverBorderColor = this.hoverBorderColor;
        element.disabledBorderColor = this.disabledBorderColor;
        element.borderThickness = Math.max(1, this.borderThickness);
        element.radius = clamp(this.radius, 0, 32);
        element.knobInset = clamp(this.knobInset, 0, 16);
        element.trackWidth = clamp(this.trackWidth, 16, 120);
        element.textColor = this.textColor;
        element.disabledTextColor = this.disabledTextColor;
        element.textShadow = this.textShadow;
        element.labelPosition = normalizeLabelPosition(this.labelPosition);
        element.labelGap = clamp(this.labelGap, 0, 64);
    }

    /**
     * Populate the given NBT compound with this switch's initial boolean value
     * under the component's ID when the ID is not empty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var toggle = mappet.createUI(c, "handler").toggleSwitch("Enable PvP", true).id("pvp");
     *     var tag = mappet.createCompound();
     *
     *     toggle.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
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
            tag.putBoolean(this.id, this.value);
        }
    }

    /**
     * Serialize this switch component, including its label, value, colors and
     * layout options, into the given NBT compound. Optional color keys are
     * written only when their field is not {@code null}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var toggle = mappet.createUI(c, "handler").toggleSwitch("Enable PvP", true).id("pvp");
     *     var tag = mappet.createCompound();
     *
     *     toggle.serializeNBT(tag.getNbtCompound());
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

        tag.putString("Label", this.label == null ? "" : this.label);
        tag.putBoolean("Value", this.value);

        if (this.onColor != null)
        {
            tag.putInt("OnColor", this.onColor);
        }
        if (this.offColor != null)
        {
            tag.putInt("OffColor", this.offColor);
        }
        if (this.hoverOnColor != null)
        {
            tag.putInt("HoverOnColor", this.hoverOnColor);
        }
        if (this.hoverOffColor != null)
        {
            tag.putInt("HoverOffColor", this.hoverOffColor);
        }
        if (this.disabledOnColor != null)
        {
            tag.putInt("DisabledOnColor", this.disabledOnColor);
        }
        if (this.disabledOffColor != null)
        {
            tag.putInt("DisabledOffColor", this.disabledOffColor);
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

        tag.putInt("BorderThickness", this.borderThickness);
        tag.putInt("Radius", clamp(this.radius, 0, 32));
        tag.putInt("KnobInset", clamp(this.knobInset, 0, 16));
        tag.putInt("TrackWidth", clamp(this.trackWidth, 16, 120));

        if (this.textColor != null)
        {
            tag.putInt("TextColor", this.textColor);
        }
        if (this.disabledTextColor != null)
        {
            tag.putInt("DisabledTextColor", this.disabledTextColor);
        }

        tag.putBoolean("TextShadow", this.textShadow);
        tag.putString("LabelPosition", normalizeLabelPosition(this.labelPosition));
        tag.putInt("LabelGap", clamp(this.labelGap, 0, 64));
    }

    /**
     * Restore this switch component's fields from the given NBT compound. Only
     * keys that are present in the compound are applied, which allows partial
     * updates from the server to leave other fields untouched.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var toggle = mappet.createUI(c, "handler").toggleSwitch("Enable PvP", false).id("pvp");
     *     var tag = mappet.createCompound();
     *
     *     tag.setBoolean("Value", true);
     *     tag.setInt("OnColor", 0xff16a34a);
     *     toggle.deserializeNBT(tag.getNbtCompound());
     *     c.send("Value: " + toggle.value);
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

        if (tag.contains("Label"))
        {
            this.label = tag.getString("Label");
        }
        if (tag.contains("Value"))
        {
            this.value = tag.getBoolean("Value");
        }
        if (tag.contains("OnColor"))
        {
            this.onColor = tag.getInt("OnColor");
        }
        if (tag.contains("OffColor"))
        {
            this.offColor = tag.getInt("OffColor");
        }
        if (tag.contains("HoverOnColor"))
        {
            this.hoverOnColor = tag.getInt("HoverOnColor");
        }
        if (tag.contains("HoverOffColor"))
        {
            this.hoverOffColor = tag.getInt("HoverOffColor");
        }
        if (tag.contains("DisabledOnColor"))
        {
            this.disabledOnColor = tag.getInt("DisabledOnColor");
        }
        if (tag.contains("DisabledOffColor"))
        {
            this.disabledOffColor = tag.getInt("DisabledOffColor");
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
            this.borderThickness = Math.max(1, tag.getInt("BorderThickness"));
        }
        if (tag.contains("Radius"))
        {
            this.radius = clamp(tag.getInt("Radius"), 0, 32);
        }
        if (tag.contains("KnobInset"))
        {
            this.knobInset = clamp(tag.getInt("KnobInset"), 0, 16);
        }
        if (tag.contains("TrackWidth"))
        {
            this.trackWidth = clamp(tag.getInt("TrackWidth"), 16, 120);
        }
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }
        if (tag.contains("DisabledTextColor"))
        {
            this.disabledTextColor = tag.getInt("DisabledTextColor");
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("LabelPosition"))
        {
            this.labelPosition = normalizeLabelPosition(tag.getString("LabelPosition"));
        }
        if (tag.contains("LabelGap"))
        {
            this.labelGap = clamp(tag.getInt("LabelGap"), 0, 64);
        }
    }

    @DiscardMethod
    private static String normalizeLabelPosition(String position)
    {
        return position != null && "left".equalsIgnoreCase(position) ? "left" : "right";
    }

    @DiscardMethod
    private static int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    @DiscardMethod
    private static int normalizeColor(int color)
    {
        return (color >>> 24) == 0 ? (0xff000000 | color) : color;
    }

    /**
     * Client-side toggle switch element that draws the rounded track, inset
     * knob, optional label and border, and toggles its boolean value when
     * clicked with the left mouse button.
     */
    @Environment(EnvType.CLIENT)
    private static class SwitchElement extends GuiElement
    {
        /** Label text drawn next to the track. */
        public String label = "";
        /** Current boolean state of the switch. */
        public boolean value = false;
        /** On track color, or {@code null} for the default. */
        public Integer onColor = 0xff22c55e;
        /** Off track color, or {@code null} for the default. */
        public Integer offColor = 0xff334155;
        /** Hovered on track color. */
        public Integer hoverOnColor;
        /** Hovered off track color. */
        public Integer hoverOffColor;
        /** Disabled on track color. */
        public Integer disabledOnColor;
        /** Disabled off track color. */
        public Integer disabledOffColor;
        /** Knob color. */
        public Integer knobColor = 0xffffffff;
        /** Hovered knob color. */
        public Integer knobHoverColor;
        /** Disabled knob color. */
        public Integer knobDisabledColor;
        /** Optional border color. */
        public Integer borderColor;
        /** Optional hovered border color. */
        public Integer hoverBorderColor;
        /** Optional disabled border color. */
        public Integer disabledBorderColor;
        /** Border thickness in pixels. */
        public int borderThickness = 1;
        /** Track corner radius in pixels. */
        public int radius = 10;
        /** Knob inset in pixels. */
        public int knobInset = 2;
        /** Track width in pixels. */
        public int trackWidth = 38;
        /** Label text color. */
        public Integer textColor = 0xffe2e8f0;
        /** Disabled label text color. */
        public Integer disabledTextColor;
        /** Whether the label is drawn with a drop shadow. */
        public boolean textShadow = false;
        /** Side on which the label is drawn. */
        public String labelPosition = "right";
        /** Gap between the track and label in pixels. */
        public int labelGap = 6;
        /** Callback invoked with the new boolean value when the switch is clicked. */
        public Consumer<Boolean> callback;

        /**
         * Create a new switch element for the given Minecraft client.
         *
         * @param mc Minecraft client instance
         */
        public SwitchElement(MinecraftClient mc)
        {
            super(mc);
        }

        /**
         * Toggle the switch when clicked with the left mouse button anywhere
         * inside its frame while enabled.
         *
         * <pre>{@code
         * element.mouseClicked(context);
         * }</pre>
         *
         * @param context GUI context
         * @return {@code true} when the click was handled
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

            this.value = !this.value;

            GuiUtils.playClick();

            if (this.callback != null)
            {
                this.callback.accept(this.value);
            }

            return true;
        }

        private String fitText(String text, int maxWidth)
        {
            if (this.font == null || maxWidth <= 0)
            {
                return "";
            }

            if (GuiDraw.textWidth(this.font, text) <= maxWidth)
            {
                return text;
            }

            String ellipsis = "...";
            int ellipsisWidth = GuiDraw.textWidth(this.font, ellipsis);

            if (ellipsisWidth >= maxWidth)
            {
                return "";
            }

            StringBuilder builder = new StringBuilder();
            int limit = maxWidth - ellipsisWidth;

            for (int i = 0; i < text.length(); i++)
            {
                char ch = text.charAt(i);

                if (ch == '\u00a7' && i + 1 < text.length())
                {
                    builder.append(ch).append(text.charAt(i + 1));
                    i++;
                    continue;
                }

                int before = builder.length();

                builder.append(ch);

                if (GuiDraw.textWidth(this.font, builder.toString()) > limit)
                {
                    builder.setLength(before);
                    break;
                }
            }

            return builder.toString() + ellipsis;
        }

        /**
         * Draw the switch track, knob, optional label and border.
         *
         * <pre>{@code
         * element.draw(context);
         * }</pre>
         *
         * @param context GUI context
         */
        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                boolean disabled = !this.isEnabled();
                boolean hovered = !disabled && this.area.isInside(context);
                int corner = clamp(this.radius, 0, 32);
                int border = Math.max(1, this.borderThickness);
                int trackW = Math.min(clamp(this.trackWidth, 16, 120), this.area.w);
                int trackH = this.area.h;
                boolean labelLeft = "left".equals(this.labelPosition);
                int trackX = labelLeft ? this.area.ex() - trackW : this.area.x;

                Integer on = GuiUIUtils.stateColor(this.onColor != null ? this.onColor : 0xff22c55e,
                    this.hoverOnColor, this.disabledOnColor, disabled, hovered);
                Integer off = GuiUIUtils.stateColor(this.offColor != null ? this.offColor : 0xff334155,
                    this.hoverOffColor, this.disabledOffColor, disabled, hovered);
                int trackColor = normalizeColor(this.value
                    ? (on != null ? on : 0xff22c55e)
                    : (off != null ? off : 0xff334155));

                if (trackW > 0 && trackH > 0)
                {
                    GuiUIUtils.fillRounded(draw, trackX, this.area.y, trackX + trackW, this.area.ey(),
                        trackColor, corner);

                    int inset = Math.min(clamp(this.knobInset, 0, 16), Math.max(0, (trackH - 1) / 2));
                    int knobSize = Math.max(1, Math.min(trackH - inset * 2, trackW - inset * 2));
                    int knobY = this.area.y + (trackH - knobSize) / 2;
                    int knobX = this.value ? trackX + trackW - inset - knobSize : trackX + inset;

                    knobX = Math.max(trackX, Math.min(trackX + trackW - knobSize, knobX));

                    Integer knob = GuiUIUtils.stateColor(this.knobColor != null ? this.knobColor : 0xffffffff,
                        this.knobHoverColor, this.knobDisabledColor, disabled, hovered);
                    int knobArgb = normalizeColor(knob != null ? knob : 0xffffffff);

                    GuiUIUtils.fillRounded(draw, knobX, knobY, knobX + knobSize, knobY + knobSize,
                        knobArgb, knobSize / 2);
                }

                String text = this.label == null ? "" : this.label;

                if (!text.isEmpty() && this.font != null)
                {
                    int gap = clamp(this.labelGap, 0, 64);
                    int labelX = labelLeft ? this.area.x : trackX + trackW + gap;
                    int available = labelLeft ? trackX - gap - labelX : this.area.ex() - labelX;

                    if (available > 0)
                    {
                        String fitted = this.fitText(text, available);
                        Integer state = GuiUIUtils.stateColor(this.textColor, null,
                            this.disabledTextColor, disabled, hovered);
                        int textArgb = normalizeColor(state != null ? state : 0xffe2e8f0);

                        if (!fitted.isEmpty())
                        {
                            int fontHeight = GuiDraw.fontHeight(this.font);

                            GuiDraw.drawString(this.font, fitted, labelX, this.area.my() - fontHeight / 2,
                                textArgb, this.textShadow);
                        }
                    }
                }

                Integer borderState = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                    this.disabledBorderColor, disabled, hovered);

                if (borderState != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(borderState), border, corner);
                }
            }

            super.draw(context);
        }
    }
}
