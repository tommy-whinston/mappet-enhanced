package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.utils.TextUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;

import java.util.Locale;
import java.util.function.Consumer;

/**
 * Numeric stepper UI component.
 *
 * <p>Displays a numeric value inside a dark field with {@code -} and {@code +}
 * buttons on the left and right sides. Clicking a button (or scrolling the
 * mouse wheel over the component) increases or decreases the value by
 * {@link #step}, clamped to the {@link #min}..{@link #max} range. Clicking the
 * value itself does nothing. When {@link #integer} is enabled the value is
 * rounded to whole numbers and stored as an integer, otherwise it is stored as
 * a double.</p>
 *
 * <p>When the component has an ID, its value is written into the UI context
 * data under that ID (as an integer when {@link #integer} is enabled, or as a
 * double otherwise) and updates are sent to the handler script according to
 * {@link #updateDelay}. When no ID is set, the stepper still changes its
 * displayed value locally but sends nothing.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var amount = ui.stepper(5).id("amount").min(0).max(64).step(1).integer()
 *         .label("Amount").iconMinus("remove").iconPlus("add");
 *
 *     amount.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var data = c.getSubject().getUIContext().getData();
 *
 *     c.send("Amount: " + data.getInt("amount"));
 * }
 * }</pre>
 */
public class UIStepperComponent extends UIComponent
{
    /** Current value displayed by the stepper. */
    public double value = 0;
    /** Lower bound of the value range. */
    public double min = 0;
    /** Upper bound of the value range. */
    public double max = 100;
    /** Increment applied by one button click or wheel notch. */
    public double step = 1;
    /** Whether the value is rounded to whole numbers and stored as an integer. */
    public boolean integer = false;
    /** Optional text label drawn on the left side of the field. */
    public String label = "";
    /** Whether the minus and plus buttons are visible. */
    public boolean showButtons = true;

    /** Normal field background color in ARGB format. */
    public int background = 0xff1b2029;
    /** Field background color while hovered in ARGB format. */
    public int hoverBackground = 0xff202632;
    /** Field background color while disabled in ARGB format. */
    public int disabledBackground = 0xff14181f;

    /** Normal border color in ARGB format. */
    public int borderColor = 0xff343d4d;
    /** Hover border color in ARGB format. */
    public int hoverBorderColor = 0xff4a566b;
    /** Disabled border color in ARGB format. */
    public int disabledBorderColor = 0xff232a35;
    /** Border thickness in pixels. Zero disables the border. */
    public int borderThickness = 1;

    /** Corner radius in pixels of the field, buttons and border, clamped to {@code 0..32}. Zero draws sharp rectangular corners. */
    public int radius = 0;

    /** Value text color in ARGB format. */
    public int textColor = 0xfff0f3f8;
    /** Whether the value and label are drawn with a drop shadow. */
    public boolean textShadow = true;
    /** Label text color in ARGB format. */
    public int labelColor = 0xffa4adbd;

    /** Normal button background color in ARGB format. */
    public int buttonColor = 0xff252c38;
    /** Hover button background color in ARGB format. */
    public int hoverButtonColor = 0xff323b4c;
    /** Disabled button background color in ARGB format. */
    public int disabledButtonColor = 0xff1a1f27;

    /** Normal button icon color in ARGB format. */
    public int iconColor = 0xffe8ecf4;
    /** Hover button icon color in ARGB format. */
    public int hoverIconColor = 0xffffffff;
    /** Disabled button icon color in ARGB format. */
    public int disabledIconColor = 0xff6b7385;

    /** Button width and height in pixels, clamped to {@code 8..64}. */
    public int buttonSize = 18;
    /** Icon ID drawn on the minus button, empty falls back to a {@code -} glyph. */
    public String iconMinus = "remove";
    /** Icon ID drawn on the plus button, empty falls back to a {@code +} glyph. */
    public String iconPlus = "add";

    /**
     * Set the current value of this stepper. The value is clamped to the
     * configured range and rounded when integer mode is enabled when it gets
     * displayed or written to UI context data. Returns this component for
     * chaining.
     *
     * <pre>{@code ui.stepper(5).id("amount").value(10);}</pre>
     *
     * @param value new value
     * @return this component
     */
    public UIStepperComponent value(double value)
    {
        this.change("Value");

        this.value = value;

        return this;
    }

    /**
     * Set the lower bound of this stepper's value range. The default minimum is
     * 0. Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).id("amount").min(1).max(64);}</pre>
     *
     * @param min lower bound
     * @return this component
     */
    public UIStepperComponent min(double min)
    {
        this.change("Min");

        this.min = min;

        return this;
    }

    /**
     * Set the upper bound of this stepper's value range. The default maximum is
     * 100. Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).id("amount").min(1).max(64);}</pre>
     *
     * @param max upper bound
     * @return this component
     */
    public UIStepperComponent max(double max)
    {
        this.change("Max");

        this.max = max;

        return this;
    }

    /**
     * Set the increment applied by one button click or mouse wheel notch.
     * Values that are not positive finite numbers fall back to 1. Returns this
     * component for chaining.
     *
     * <pre>{@code ui.stepper(0).id("volume").step(5);}</pre>
     *
     * @param step increment, must be positive
     * @return this component
     */
    public UIStepperComponent step(double step)
    {
        this.change("Step");

        this.step = step > 0 && !Double.isNaN(step) && !Double.isInfinite(step) ? step : 1;

        return this;
    }

    /**
     * Enable integer mode on this stepper. Equivalent to
     * {@link #integer(boolean)} with {@code true}. Returns this component for
     * chaining.
     *
     * <pre>{@code ui.stepper(1).id("count").min(0).max(99).integer();}</pre>
     *
     * @return this component
     */
    public UIStepperComponent integer()
    {
        return this.integer(true);
    }

    /**
     * Toggle integer mode. When enabled, the displayed value is rounded to a
     * whole number (clamped to whole numbers inside the range), steps smaller
     * than one behave as one, and the value written into UI context data is an
     * integer instead of a double. Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(1).id("count").min(0).max(99).integer(true);}</pre>
     *
     * @param integer true for whole numbers, false for floating point values
     * @return this component
     */
    public UIStepperComponent integer(boolean integer)
    {
        this.change("Integer");

        this.integer = integer;

        return this;
    }

    /**
     * Set the optional label text drawn on the left side of the stepper field.
     * Passing {@code null} clears the label. Returns this component for
     * chaining.
     *
     * <pre>{@code ui.stepper(5).id("amount").label("Amount");}</pre>
     *
     * @param label label text, or null to clear it
     * @return this component
     */
    public UIStepperComponent label(String label)
    {
        this.change("Label");

        this.label = label == null ? "" : label;

        return this;
    }

    /**
     * Set the normal field background color in ARGB ({@code 0xAARRGGBB})
     * format. Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).background(0xff1b2029);}</pre>
     *
     * @param color normal background ARGB color
     * @return this component
     */
    public UIStepperComponent background(int color)
    {
        this.change("Background");

        this.background = color;

        return this;
    }

    /**
     * Set the field background color used while hovered, in ARGB
     * ({@code 0xAARRGGBB}) format. Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).hoverBackground(0xff202632);}</pre>
     *
     * @param color hover background ARGB color
     * @return this component
     */
    public UIStepperComponent hoverBackground(int color)
    {
        this.change("HoverBackground");

        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the field background color used while disabled, in ARGB
     * ({@code 0xAARRGGBB}) format. Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).disabledBackground(0xff14181f).enabled(false);}</pre>
     *
     * @param color disabled background ARGB color
     * @return this component
     */
    public UIStepperComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");

        this.disabledBackground = color;

        return this;
    }

    /**
     * Set normal, hover and disabled background colors of the stepper field at
     * once, in ARGB ({@code 0xAARRGGBB}) format. Returns this component for
     * chaining.
     *
     * <pre>{@code ui.stepper(5).colors(0xff1b2029, 0xff202632, 0xff14181f);}</pre>
     *
     * @param normal normal background color
     * @param hover hover background color
     * @param disabled disabled background color
     * @return this component
     */
    public UIStepperComponent colors(int normal, int hover, int disabled)
    {
        this.change("Background", "HoverBackground", "DisabledBackground");

        this.background = normal;
        this.hoverBackground = hover;
        this.disabledBackground = disabled;

        return this;
    }

    /**
     * Set the normal border color in ARGB ({@code 0xAARRGGBB}) format. Returns
     * this component for chaining.
     *
     * <pre>{@code ui.stepper(5).borderColor(0xff343d4d);}</pre>
     *
     * @param color normal border ARGB color
     * @return this component
     */
    public UIStepperComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the hover border color in ARGB ({@code 0xAARRGGBB}) format. Returns
     * this component for chaining.
     *
     * <pre>{@code ui.stepper(5).hoverBorderColor(0xff4a566b);}</pre>
     *
     * @param color hover border ARGB color
     * @return this component
     */
    public UIStepperComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");

        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the disabled border color in ARGB ({@code 0xAARRGGBB}) format.
     * Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).disabledBorderColor(0xff232a35).enabled(false);}</pre>
     *
     * @param color disabled border ARGB color
     * @return this component
     */
    public UIStepperComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");

        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once in ARGB
     * ({@code 0xAARRGGBB}) format. Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).borderColors(0xff343d4d, 0xff4a566b, 0xff232a35);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UIStepperComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");

        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the border thickness in pixels. Negative values are clamped to 0,
     * which disables the border. Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIStepperComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = Math.max(0, thickness);

        return this;
    }

    /**
     * Set the corner radius in pixels of the stepper field, its minus/plus
     * buttons and its border. Values are clamped to the range from {@code 0}
     * to {@code 32}; {@code 0} draws sharp rectangular corners. Returns this
     * component for chaining.
     *
     * <pre>{@code ui.stepper(5).background(0xff1b2029).borderColor(0xff343d4d).radius(4);}</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UIStepperComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set the value text color in ARGB ({@code 0xAARRGGBB}) format. Returns
     * this component for chaining.
     *
     * <pre>{@code ui.stepper(5).textColor(0xffffffff);}</pre>
     *
     * @param color value text ARGB color
     * @return this component
     */
    public UIStepperComponent textColor(int color)
    {
        this.change("TextColor");

        this.textColor = color;

        return this;
    }

    /**
     * Toggle the drop shadow behind the value and label text. Returns this
     * component for chaining.
     *
     * <pre>{@code ui.stepper(5).textShadow(false);}</pre>
     *
     * @param shadow true to draw text with a shadow, false for flat text
     * @return this component
     */
    public UIStepperComponent textShadow(boolean shadow)
    {
        this.change("TextShadow");

        this.textShadow = shadow;

        return this;
    }

    /**
     * Set the label text color in ARGB ({@code 0xAARRGGBB}) format. Returns
     * this component for chaining.
     *
     * <pre>{@code ui.stepper(5).label("Amount").labelColor(0xffa4adbd);}</pre>
     *
     * @param color label ARGB color
     * @return this component
     */
    public UIStepperComponent labelColor(int color)
    {
        this.change("LabelColor");

        this.labelColor = color;

        return this;
    }

    /**
     * Set the normal button background color in ARGB ({@code 0xAARRGGBB})
     * format. Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).buttonColor(0xff252c38);}</pre>
     *
     * @param color normal button background color
     * @return this component
     */
    public UIStepperComponent buttonColor(int color)
    {
        this.change("ButtonColor");

        this.buttonColor = color;

        return this;
    }

    /**
     * Set the hover button background color in ARGB ({@code 0xAARRGGBB})
     * format. Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).hoverButtonColor(0xff323b4c);}</pre>
     *
     * @param color hover button background color
     * @return this component
     */
    public UIStepperComponent hoverButtonColor(int color)
    {
        this.change("HoverButtonColor");

        this.hoverButtonColor = color;

        return this;
    }

    /**
     * Set the disabled button background color in ARGB ({@code 0xAARRGGBB})
     * format. Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).disabledButtonColor(0xff1a1f27).enabled(false);}</pre>
     *
     * @param color disabled button background color
     * @return this component
     */
    public UIStepperComponent disabledButtonColor(int color)
    {
        this.change("DisabledButtonColor");

        this.disabledButtonColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled button background colors at once in ARGB
     * ({@code 0xAARRGGBB}) format. Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).buttonColors(0xff252c38, 0xff323b4c, 0xff1a1f27);}</pre>
     *
     * @param normal normal button background color
     * @param hover hover button background color
     * @param disabled disabled button background color
     * @return this component
     */
    public UIStepperComponent buttonColors(int normal, int hover, int disabled)
    {
        this.change("ButtonColor", "HoverButtonColor", "DisabledButtonColor");

        this.buttonColor = normal;
        this.hoverButtonColor = hover;
        this.disabledButtonColor = disabled;

        return this;
    }

    /**
     * Set the normal button icon color in ARGB ({@code 0xAARRGGBB}) format.
     * Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).iconColor(0xffe8ecf4);}</pre>
     *
     * @param color normal icon color
     * @return this component
     */
    public UIStepperComponent iconColor(int color)
    {
        this.change("IconColor");

        this.iconColor = color;

        return this;
    }

    /**
     * Set the hover button icon color in ARGB ({@code 0xAARRGGBB}) format.
     * Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).hoverIconColor(0xffffffff);}</pre>
     *
     * @param color hover icon color
     * @return this component
     */
    public UIStepperComponent hoverIconColor(int color)
    {
        this.change("HoverIconColor");

        this.hoverIconColor = color;

        return this;
    }

    /**
     * Set the disabled button icon color in ARGB ({@code 0xAARRGGBB}) format.
     * Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).disabledIconColor(0xff6b7385).enabled(false);}</pre>
     *
     * @param color disabled icon color
     * @return this component
     */
    public UIStepperComponent disabledIconColor(int color)
    {
        this.change("DisabledIconColor");

        this.disabledIconColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled button icon colors at once in ARGB
     * ({@code 0xAARRGGBB}) format. Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).iconColors(0xffe8ecf4, 0xffffffff, 0xff6b7385);}</pre>
     *
     * @param normal normal icon color
     * @param hover hover icon color
     * @param disabled disabled icon color
     * @return this component
     */
    public UIStepperComponent iconColors(int normal, int hover, int disabled)
    {
        this.change("IconColor", "HoverIconColor", "DisabledIconColor");

        this.iconColor = normal;
        this.hoverIconColor = hover;
        this.disabledIconColor = disabled;

        return this;
    }

    /**
     * Set the button width and height in pixels. Values are clamped to
     * {@code 8..64}; the buttons use the full height of the stepper frame.
     * Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).buttonSize(22);}</pre>
     *
     * @param size button size in pixels
     * @return this component
     */
    public UIStepperComponent buttonSize(int size)
    {
        this.change("ButtonSize");

        this.buttonSize = Math.max(8, Math.min(64, size));

        return this;
    }

    /**
     * Set the icon ID drawn on the minus button from McLib's icon registry.
     * Passing {@code null} or an empty string falls back to a {@code -} glyph.
     * Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).iconMinus("remove");}</pre>
     *
     * @param icon icon ID, or empty for the default glyph
     * @return this component
     */
    public UIStepperComponent iconMinus(String icon)
    {
        this.change("IconMinus");

        this.iconMinus = icon == null ? "" : icon;

        return this;
    }

    /**
     * Set the icon ID drawn on the plus button from McLib's icon registry.
     * Passing {@code null} or an empty string falls back to a {@code +} glyph.
     * Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).iconPlus("add");}</pre>
     *
     * @param icon icon ID, or empty for the default glyph
     * @return this component
     */
    public UIStepperComponent iconPlus(String icon)
    {
        this.change("IconPlus");

        this.iconPlus = icon == null ? "" : icon;

        return this;
    }

    /**
     * Toggle visibility of the minus and plus buttons. When disabled, the
     * stepper renders as a plain numeric field and can still be changed with
     * the mouse wheel. Returns this component for chaining.
     *
     * <pre>{@code ui.stepper(5).showButtons(false);}</pre>
     *
     * @param show true to show the buttons, false to hide them
     * @return this component
     */
    public UIStepperComponent showButtons(boolean show)
    {
        this.change("ShowButtons");

        this.showButtons = show;

        return this;
    }

    @Override
    @DiscardMethod
    protected int getDefaultUpdateDelay()
    {
        return UIComponent.DELAY;
    }

    /* Value helpers */

    private static double normalize(double value, double min, double max, boolean integer)
    {
        double lo = Math.min(min, max);
        double hi = Math.max(min, max);

        if (Double.isNaN(lo) || Double.isNaN(hi))
        {
            lo = 0;
            hi = 0;
        }

        if (Double.isNaN(value))
        {
            value = lo;
        }

        double result = Math.max(lo, Math.min(hi, value));

        if (integer)
        {
            double whole = Math.rint(result);
            double lowest = Math.ceil(lo);
            double highest = Math.floor(hi);

            if (lowest <= highest)
            {
                whole = Math.max(lowest, Math.min(highest, whole));
            }

            result = whole;
        }

        return result;
    }

    private static double effectiveStep(double step, boolean integer)
    {
        double result = step > 0 && !Double.isNaN(step) && !Double.isInfinite(step) ? step : 1;

        if (integer && result < 1)
        {
            result = 1;
        }

        return result;
    }

    private static double roundNoise(double value)
    {
        if (Double.isNaN(value) || Double.isInfinite(value) || Math.abs(value) >= 1e9)
        {
            return value;
        }

        return Math.rint(value * 1e10) / 1e10;
    }

    private static String formatValue(double value, boolean integer)
    {
        if (Double.isNaN(value) || Double.isInfinite(value))
        {
            return "0";
        }

        if (integer)
        {
            return Long.toString(Math.round(value));
        }

        if (value == Math.rint(value) && Math.abs(value) < 1e15)
        {
            return Long.toString((long) value);
        }

        String text = String.format(Locale.ROOT, "%.4f", value);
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
     * Create the client-side stepper element for the given Minecraft client
     * and UI context. Changes made by the player are written into the UI
     * context data under this component's ID as an integer or double.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var amount = ui.stepper(5).id("amount").min(0).max(64).step(1).integer();
     *
     *     amount.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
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
        StepperElement element = new StepperElement(mc);

        element.callback = (v) ->
        {
            UIStepperComponent.this.value = v;

            if (!this.id.isEmpty())
            {
                if (this.integer)
                {
                    context.data.putInt(this.id, (int) Math.round(v));
                }
                else
                {
                    context.data.putDouble(this.id, v);
                }

                context.dirty(this.id, this.updateDelay);
            }
        };

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Environment(EnvType.CLIENT)
    private void applyTo(StepperElement element)
    {
        element.min = this.min;
        element.max = this.max;
        element.step = this.step;
        element.integer = this.integer;
        element.label = TextUtils.processColoredText(this.label == null ? "" : this.label);
        element.showButtons = this.showButtons;
        element.background = this.background;
        element.hoverBackground = this.hoverBackground;
        element.disabledBackground = this.disabledBackground;
        element.borderColor = this.borderColor;
        element.hoverBorderColor = this.hoverBorderColor;
        element.disabledBorderColor = this.disabledBorderColor;
        element.borderThickness = Math.max(0, this.borderThickness);
        element.radius = Math.max(0, Math.min(32, this.radius));
        element.textColor = this.textColor;
        element.textShadow = this.textShadow;
        element.labelColor = this.labelColor;
        element.buttonColor = this.buttonColor;
        element.hoverButtonColor = this.hoverButtonColor;
        element.disabledButtonColor = this.disabledButtonColor;
        element.iconColor = this.iconColor;
        element.hoverIconColor = this.hoverIconColor;
        element.disabledIconColor = this.disabledIconColor;
        element.buttonSize = Math.max(8, Math.min(64, this.buttonSize));
        element.iconMinus = this.iconMinus == null ? "" : this.iconMinus;
        element.iconPlus = this.iconPlus == null ? "" : this.iconPlus;
        element.value = normalize(this.value, this.min, this.max, this.integer);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof StepperElement stepper)
        {
            this.applyTo(stepper);
        }
    }

    /**
     * Write this stepper's initial value into the given NBT compound under the
     * component's ID (as an integer when integer mode is enabled, otherwise as
     * a double) when the ID is not empty. The value is clamped to the
     * configured range and rounded in integer mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stepper = mappet.createUI(c, "handler").stepper(5).id("amount").min(0).max(64).integer();
     *     var tag = mappet.createCompound();
     *
     *     stepper.populateData(tag.getNbtCompound());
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
            double normalized = normalize(this.value, this.min, this.max, this.integer);

            if (this.integer)
            {
                tag.putInt(this.id, (int) Math.round(normalized));
            }
            else
            {
                tag.putDouble(this.id, normalized);
            }
        }
    }

    /**
     * Serialize this stepper component and all of its settings, including the
     * {@code "Radius"} corner radius, into the given NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stepper = mappet.createUI(c, "handler").stepper(5).id("amount").min(0).max(64).step(1).integer();
     *     var tag = mappet.createCompound();
     *
     *     stepper.serializeNBT(tag.getNbtCompound());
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
        tag.putDouble("Step", this.step);
        tag.putBoolean("Integer", this.integer);
        tag.putString("Label", this.label == null ? "" : this.label);
        tag.putBoolean("ShowButtons", this.showButtons);
        tag.putInt("Background", this.background);
        tag.putInt("HoverBackground", this.hoverBackground);
        tag.putInt("DisabledBackground", this.disabledBackground);
        tag.putInt("BorderColor", this.borderColor);
        tag.putInt("HoverBorderColor", this.hoverBorderColor);
        tag.putInt("DisabledBorderColor", this.disabledBorderColor);
        tag.putInt("BorderThickness", this.borderThickness);
        tag.putInt("Radius", this.radius);
        tag.putInt("TextColor", this.textColor);
        tag.putBoolean("TextShadow", this.textShadow);
        tag.putInt("LabelColor", this.labelColor);
        tag.putInt("ButtonColor", this.buttonColor);
        tag.putInt("HoverButtonColor", this.hoverButtonColor);
        tag.putInt("DisabledButtonColor", this.disabledButtonColor);
        tag.putInt("IconColor", this.iconColor);
        tag.putInt("HoverIconColor", this.hoverIconColor);
        tag.putInt("DisabledIconColor", this.disabledIconColor);
        tag.putInt("ButtonSize", this.buttonSize);
        tag.putString("IconMinus", this.iconMinus == null ? "" : this.iconMinus);
        tag.putString("IconPlus", this.iconPlus == null ? "" : this.iconPlus);
    }

    /**
     * Load this stepper component's settings, including the {@code "Radius"}
     * corner radius, from the given NBT compound when the corresponding keys
     * are present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stepper = mappet.createUI(c, "handler").stepper(0).id("amount");
     *     var tag = mappet.createCompound();
     *
     *     tag.setDouble("Min", 0);
     *     tag.setDouble("Max", 64);
     *     tag.setDouble("Value", 10);
     *     tag.setDouble("Step", 1);
     *     tag.setBoolean("Integer", true);
     *     stepper.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded value: " + stepper.value);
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
            double step = tag.getDouble("Step");
            this.step = step > 0 && !Double.isNaN(step) && !Double.isInfinite(step) ? step : 1;
        }
        if (tag.contains("Integer"))
        {
            this.integer = tag.getBoolean("Integer");
        }
        if (tag.contains("Label"))
        {
            this.label = tag.getString("Label");
        }
        if (tag.contains("ShowButtons"))
        {
            this.showButtons = tag.getBoolean("ShowButtons");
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
            this.borderThickness = Math.max(0, tag.getInt("BorderThickness"));
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
        }
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("LabelColor"))
        {
            this.labelColor = tag.getInt("LabelColor");
        }
        if (tag.contains("ButtonColor"))
        {
            this.buttonColor = tag.getInt("ButtonColor");
        }
        if (tag.contains("HoverButtonColor"))
        {
            this.hoverButtonColor = tag.getInt("HoverButtonColor");
        }
        if (tag.contains("DisabledButtonColor"))
        {
            this.disabledButtonColor = tag.getInt("DisabledButtonColor");
        }
        if (tag.contains("IconColor"))
        {
            this.iconColor = tag.getInt("IconColor");
        }
        if (tag.contains("HoverIconColor"))
        {
            this.hoverIconColor = tag.getInt("HoverIconColor");
        }
        if (tag.contains("DisabledIconColor"))
        {
            this.disabledIconColor = tag.getInt("DisabledIconColor");
        }
        if (tag.contains("ButtonSize"))
        {
            this.buttonSize = Math.max(8, Math.min(64, tag.getInt("ButtonSize")));
        }
        if (tag.contains("IconMinus"))
        {
            this.iconMinus = tag.getString("IconMinus");
        }
        if (tag.contains("IconPlus"))
        {
            this.iconPlus = tag.getString("IconPlus");
        }
    }

    /**
     * Client-side numeric stepper element that renders the dark field, value,
     * optional label and minus/plus buttons and handles clicks and scrolling.
     */
    @Environment(EnvType.CLIENT)
    private static class StepperElement extends GuiElement
    {
        public double value = 0;
        public double min = 0;
        public double max = 100;
        public double step = 1;
        public boolean integer = false;
        public String label = "";
        public boolean showButtons = true;

        public int background = 0xff1b2029;
        public int hoverBackground = 0xff202632;
        public int disabledBackground = 0xff14181f;
        public int borderColor = 0xff343d4d;
        public int hoverBorderColor = 0xff4a566b;
        public int disabledBorderColor = 0xff232a35;
        public int borderThickness = 1;
        public int radius = 0;
        public int textColor = 0xfff0f3f8;
        public boolean textShadow = true;
        public int labelColor = 0xffa4adbd;
        public int buttonColor = 0xff252c38;
        public int hoverButtonColor = 0xff323b4c;
        public int disabledButtonColor = 0xff1a1f27;
        public int iconColor = 0xffe8ecf4;
        public int hoverIconColor = 0xffffffff;
        public int disabledIconColor = 0xff6b7385;
        public int buttonSize = 18;
        public String iconMinus = "remove";
        public String iconPlus = "add";

        public Consumer<Double> callback;

        public StepperElement(MinecraftClient mc)
        {
            super(mc);
        }

        public void setValueInternal(double value, boolean notify)
        {
            double normalized = normalize(value, this.min, this.max, this.integer);
            boolean changed = normalized != this.value;

            this.value = normalized;

            if (notify && changed && this.callback != null)
            {
                this.callback.accept(this.value);
            }
        }

        private void stepBy(int direction)
        {
            double delta = effectiveStep(this.step, this.integer) * direction;
            double target = roundNoise(this.value + delta);

            if (this.integer)
            {
                target = Math.rint(target);
            }

            this.setValueInternal(target, true);
        }

        private int buttonWidth()
        {
            int size = Math.max(8, Math.min(64, this.buttonSize));

            return Math.min(size, Math.max(0, this.area.w / 2));
        }

        private static boolean inside(GuiContext context, int x1, int y1, int x2, int y2)
        {
            return context.mouseX >= x1 && context.mouseX < x2 && context.mouseY >= y1 && context.mouseY < y2;
        }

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

            if (!this.showButtons)
            {
                return false;
            }

            int bw = this.buttonWidth();

            if (bw <= 0)
            {
                return false;
            }

            int leftX = this.area.x;
            int rightX = this.area.ex() - bw;

            if (inside(context, leftX, this.area.y, leftX + bw, this.area.ey()))
            {
                this.stepBy(-1);
                GuiUtils.playClick();

                return true;
            }

            if (inside(context, rightX, this.area.y, this.area.ex(), this.area.ey()))
            {
                this.stepBy(1);
                GuiUtils.playClick();

                return true;
            }

            return false;
        }

        @Override
        public boolean mouseScrolled(GuiContext context)
        {
            if (super.mouseScrolled(context))
            {
                return true;
            }

            if (this.isEnabled() && this.area.isInside(context) && context.mouseWheel != 0)
            {
                this.stepBy(context.mouseWheel > 0 ? 1 : -1);

                return true;
            }

            return false;
        }

        private int resolveBorder(boolean disabled, boolean hovered)
        {
            if (disabled)
            {
                return this.disabledBorderColor;
            }

            return hovered ? this.hoverBorderColor : this.borderColor;
        }

        private String fitText(String text, int maxWidth)
        {
            if (this.mc == null || this.mc.textRenderer == null || maxWidth <= 0)
            {
                return "";
            }

            if (this.mc.textRenderer.getWidth(text) <= maxWidth)
            {
                return text;
            }

            String ellipsis = "...";
            int ellipsisWidth = this.mc.textRenderer.getWidth(ellipsis);

            if (ellipsisWidth >= maxWidth)
            {
                return "";
            }

            String result = text;

            while (!result.isEmpty() && this.mc.textRenderer.getWidth(result) + ellipsisWidth > maxWidth)
            {
                result = result.substring(0, result.length() - 1);
            }

            return result + ellipsis;
        }

        private void drawButton(GuiContext context, DrawContext draw, int x1, int y1, int x2, int y2,
            boolean hovered, boolean disabled, String icon, String fallback)
        {
            int bg = disabled ? this.disabledButtonColor : (hovered ? this.hoverButtonColor : this.buttonColor);

            GuiUIUtils.fillRounded(draw, x1, y1, x2, y2, bg, this.radius);

            int color = disabled ? this.disabledIconColor : (hovered ? this.hoverIconColor : this.iconColor);
            int cx = (x1 + x2) / 2;
            int cy = (y1 + y2) / 2;
            int size = Math.max(6, Math.min(x2 - x1, y2 - y1) - 6);
            Icon ico = GuiUIUtils.icon(icon);

            if (ico != null && ico.location != null)
            {
                GuiUIUtils.drawIcon(context, ico, cx, cy, size, color);
            }
            else if (this.mc != null && this.mc.textRenderer != null)
            {
                int width = this.mc.textRenderer.getWidth(fallback);
                int height = GuiDraw.fontHeight(this.font);

                GuiDraw.drawString(this.font, fallback, cx - width / 2, cy - height / 2, color, false);
            }
        }

        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                boolean disabled = !this.isEnabled();
                boolean hovered = !disabled && this.area.isInside(context);
                int bg = disabled ? this.disabledBackground : (hovered ? this.hoverBackground : this.background);

                GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(), bg, this.radius);

                int bw = this.showButtons ? this.buttonWidth() : 0;

                if (bw > 0)
                {
                    int leftX1 = this.area.x;
                    int leftX2 = leftX1 + bw;
                    int rightX2 = this.area.ex();
                    int rightX1 = rightX2 - bw;
                    boolean hoverLeft = !disabled && inside(context, leftX1, this.area.y, leftX2, this.area.ey());
                    boolean hoverRight = !disabled && inside(context, rightX1, this.area.y, rightX2, this.area.ey());

                    this.drawButton(context, draw, leftX1, this.area.y, leftX2, this.area.ey(),
                        hoverLeft, disabled, this.iconMinus, "-");
                    this.drawButton(context, draw, rightX1, this.area.y, rightX2, this.area.ey(),
                        hoverRight, disabled, this.iconPlus, "+");

                    if (this.borderThickness > 0)
                    {
                        int separator = this.resolveBorder(disabled, false);
                        int sepInset = Math.min(Math.max(0, this.radius), this.area.h / 2);

                        draw.fill(leftX2 - 1, this.area.y + sepInset, leftX2, this.area.ey() - sepInset, separator);
                        draw.fill(rightX1, this.area.y + sepInset, rightX1 + 1, this.area.ey() - sepInset, separator);
                    }
                }

                boolean hasRenderer = this.mc != null && this.mc.textRenderer != null;
                int centerX = this.area.x + this.area.w / 2;
                int centerY = this.area.my();
                int fontHeight = GuiDraw.fontHeight(this.font);

                if (hasRenderer)
                {
                    String valueText = formatValue(this.value, this.integer);
                    int textWidth = this.mc.textRenderer.getWidth(valueText);
                    int textX = centerX - textWidth / 2;
                    int textY = centerY - fontHeight / 2;

                    if (this.label != null && !this.label.isEmpty())
                    {
                        int labelX = bw > 0 ? this.area.x + bw + 6 : this.area.x + 6;
                        int available = centerX - textWidth / 2 - 6 - labelX;

                        if (available > 8)
                        {
                            String fitted = this.fitText(this.label, available);

                            if (!fitted.isEmpty())
                            {
                                GuiDraw.drawString(this.font, fitted, labelX, centerY - fontHeight / 2,
                                    this.labelColor, this.textShadow);
                            }
                        }
                    }

                    GuiDraw.drawString(this.font, valueText, textX, textY, this.textColor, this.textShadow);
                }

                if (this.borderThickness > 0)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        this.resolveBorder(disabled, hovered), this.borderThickness, this.radius);
                }
            }

            super.draw(context);
        }
    }
}
