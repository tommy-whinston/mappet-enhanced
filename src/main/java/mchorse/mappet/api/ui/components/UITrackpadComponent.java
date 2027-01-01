package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.Area;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.function.Consumer;

/**
 * Trackpad UI component.
 *
 * <p>This component allows users to input numerical values (integer and double),
 * with optionally a limit range between min and max. Users can also use
 * arrow buttons on the side to increment and decrement the value, and
 * type in value manually.</p>
 *
 * <p>The value that gets written to UI context's data (if ID is present) is
 * the number displayed in the field, if integer option is enabled, then an
 * integer will be written, or double if it's disabled.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#trackpad()} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI(c, "handler").background();
 *        var trackpad = ui.trackpad(5).id("number").limit(0, 25, true);
 *
 *        trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
 *        c.getSubject().openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *        var data = uiContext.getData();
 *
 *        if (uiContext.getLast() === "number")
 *        {
 *            // If integer wasn't enabled, you would use:
 *            // data.getDouble("number")
 *            if (data.getInt("number") === 19)
 *            {
 *                c.getSubject().send("21");
 *            }
 *        }
 *    }
 * }</pre>
 */
public class UITrackpadComponent extends UIComponent
{
    public Double value;
    public Double min;
    public Double max;
    public boolean integer;

    public Double normal;
    public Double weak;
    public Double strong;
    public Double increment;

    /** Optional custom background color of the trackpad. */
    public Integer background;

    /** Optional background color used while the mouse cursor hovers over the trackpad. */
    public Integer hoverBackground;

    /** Optional background color used while the trackpad is disabled. */
    public Integer disabledBackground;

    /** Optional border color drawn around the trackpad frame. */
    public Integer borderColor;

    /** Optional border color used while the mouse cursor hovers over the trackpad. */
    public Integer hoverBorderColor;

    /** Optional border color used while the trackpad is disabled. */
    public Integer disabledBorderColor;

    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /** Corner radius in pixels of the background and border, clamped to {@code 0..32}. Zero draws sharp rectangular corners. */
    public int radius = 0;

    /** Optional normal value text color (RGB hex). */
    public Integer color;

    /** Optional value text color used on hover (RGB hex). */
    public Integer hoverColor;

    /** Optional value text color used when disabled (RGB hex). */
    public Integer disabledColor;

    /**
     * Set the value that of trackpad component.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad().id("amount").value(42);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad().id("amount").value(42);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent value(double value)
    {
        this.change("Value");

        this.value = value;

        return this;
    }

    /**
     * Set the minimum that this trackpad component can let the user pick.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").min(0);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").min(0);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent min(double min)
    {
        this.change("Min");

        this.min = min;

        return this;
    }

    /**
     * Set the maximum that this trackpad component can let the user pick.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").max(100);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").max(100);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent max(double max)
    {
        this.change("Max");

        this.max = max;

        return this;
    }

    /**
     * Set this trackpad component to accept only whole numbers.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(1).id("count").integer();
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(1).id("count").integer();
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent integer()
    {
        return this.integer(true);
    }

    /**
     * Toggle integer option, when passed <code>true</code> then this trackpad
     * component will accept only whole numbers, and when passed <code>false</code>,
     * then both whole and floating point numbers can be accepted by this trackpad.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(1.5).id("scale").integer(false);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(1.5).id("scale").integer(false);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent integer(boolean integer)
    {
        this.change("Integer");

        this.integer = integer;

        return this;
    }

    /**
     * Convenience method that allows to set minimum and maximum, i.e. value range,
     * that this trackpad field can accept.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(10).id("volume").limit(0, 100);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(10).id("volume").limit(0, 100);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent limit(double min, double max)
    {
        return this.min(min).max(max);
    }

    /**
     * Convenience method that allows to set minimum, maximum, and integer options
     * that this trackpad field can accept.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(20).id("count").limit(1, 64, true);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(20).id("count").limit(1, 64, true);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent limit(double min, double max, boolean integer)
    {
        return this.min(min).max(max).integer(integer);
    }

    /**
     * Changes the amplitudes of this trackpad fields, i.e. how much value changes when
     * moving the cursor horizontally. Weak (<code>Alt</code> amplitude gets set 5 times
     * weaker than input value, and strong (<code>Shift</code>) amplitude gets set 5 times
     * stronger than input value.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(0).id("speed").amplitudes(0.1);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(0).id("speed").amplitudes(0.1);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public UITrackpadComponent amplitudes(double normal)
    {
        return this.amplitudes(normal, normal / 5, normal * 5);
    }

    /**
     * Changes the amplitudes of this trackpad fields, i.e. how much value changes when
     * moving the cursor horizontally.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(0).id("speed").amplitudes(0.1, 0.02, 0.5);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(0).id("speed").amplitudes(0.1, 0.02, 0.5);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param normal Value change per pixel when no modifiers is held.
     * @param weak Value change per pixel when alt is held.
     * @param strong Value change per pixel when shift is held.
     */
    public UITrackpadComponent amplitudes(double normal, double weak, double strong)
    {
        this.change("Normal", "Weak", "Strong");

        this.normal = normal;
        this.weak = weak;
        this.strong = strong;

        return this;
    }

    /**
     * Changes the incremental value of this trackpad fields, i.e. how much being added
     * or subtracted when user presses &lt; and &gt; buttons on the sides of the
     * trackpad value.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(0).id("amount").increment(0.5);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(0).id("amount").increment(0.5);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param increment Value change per click on increment buttons.
     */
    public UITrackpadComponent increment(double increment)
    {
        this.change("Increment");

        this.increment = increment;

        return this;
    }

    /**
     * Set a custom background color for this trackpad field.
     *
     * <pre>{@code
     * ui.trackpad(5).background(0xaa1e1e1e).borderColor(0xff777777);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UITrackpadComponent background(int color)
    {
        this.change("Background");

        this.background = color;

        return this;
    }

    /**
     * Set the background color used while the mouse cursor hovers over this
     * trackpad. When not set, the normal background is used.
     *
     * <pre>{@code
     * ui.trackpad(5).background(0xaa1e1e1e).hoverBackground(0xaa2e3e55);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UITrackpadComponent hoverBackground(int color)
    {
        this.change("HoverBackground");

        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the background color used while this trackpad is disabled. When not
     * set, the normal background is used.
     *
     * <pre>{@code
     * ui.trackpad(5).enabled(false).background(0xaa1e1e1e).disabledBackground(0xaa111111);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UITrackpadComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");

        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the color of the border drawn around the trackpad frame.
     *
     * <pre>{@code
     * ui.trackpad(5).borderColor(0xffffffff).borderThickness(2);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UITrackpadComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the border color used while the mouse cursor hovers over this
     * trackpad.
     *
     * <pre>{@code
     * ui.trackpad(5).borderColor(0xff555555).hoverBorderColor(0xffffffff);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UITrackpadComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");

        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color used while this trackpad is disabled.
     *
     * <pre>{@code
     * ui.trackpad(5).enabled(false).borderColor(0xff555555).disabledBorderColor(0xff333333);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UITrackpadComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");

        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once.
     *
     * <pre>{@code
     * ui.trackpad(5).borderColors(0xff555555, 0xffffffff, 0xff333333);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UITrackpadComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");

        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the thickness of the border drawn around this trackpad in pixels.
     * Values below {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.trackpad(5).borderColor(0xffffffff).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UITrackpadComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius in pixels of the trackpad background and border.
     * Values are clamped to the range from {@code 0} to {@code 32};
     * {@code 0} draws sharp rectangular corners.
     *
     * <pre>{@code
     * ui.trackpad(5).background(0xaa1e1e1e).borderColor(0xff777777).radius(4);
     * }</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UITrackpadComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set the normal value text color of the trackpad (RGB hex).
     *
     * <pre>{@code
     * ui.trackpad(5).textColor(0xffffcc00);}</pre>
     *
     * @param color RGB text color
     * @return this component
     */
    public UITrackpadComponent textColor(int color)
    {
        this.change("Color");

        this.color = color;

        return this;
    }

    /**
     * Alias for {@link #textColor(int)} that sets the normal value text color.
     *
     * <pre>{@code
     * ui.trackpad(5).color(0xffffcc00);}</pre>
     *
     * @param color RGB text color
     * @return this component
     */
    public UITrackpadComponent color(int color)
    {
        return this.textColor(color);
    }

    /**
     * Set the value text color used while the mouse cursor hovers over this
     * trackpad (RGB hex). When not set, the normal text color is used.
     *
     * <pre>{@code
     * ui.trackpad(5).hoverColor(0xffffffff);}</pre>
     *
     * @param color RGB text color
     * @return this component
     */
    public UITrackpadComponent hoverColor(int color)
    {
        this.change("HoverColor");

        this.hoverColor = color;

        return this;
    }

    /**
     * Set the value text color used while this trackpad is disabled (RGB hex).
     * When not set, the normal text color is used.
     *
     * <pre>{@code
     * ui.trackpad(5).enabled(false).disabledColor(0xff888888);}</pre>
     *
     * @param color RGB text color
     * @return this component
     */
    public UITrackpadComponent disabledColor(int color)
    {
        this.change("DisabledColor");

        this.disabledColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled value text colors at once.
     *
     * <pre>{@code
     * ui.trackpad(5).textColors(0xffffff, 0xffffcc, 0x888888);}</pre>
     *
     * @param normal normal text color
     * @param hover hover text color
     * @param disabled disabled text color
     * @return this component
     */
    public UITrackpadComponent textColors(int normal, int hover, int disabled)
    {
        this.change("Color", "HoverColor", "DisabledColor");

        this.color = normal;
        this.hoverColor = hover;
        this.disabledColor = disabled;

        return this;
    }

    @Override
    @DiscardMethod
    protected int getDefaultUpdateDelay()
    {
        return UIComponent.DELAY;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        StyledTrackpadElement trackpad = (StyledTrackpadElement) element;

        if (key.equals("Value") && this.value != null)
        {
            trackpad.setValue(this.value);
        }
        else if (key.equals("Min") && this.min != null)
        {
            trackpad.min = this.min;
        }
        else if (key.equals("Max") && this.max != null)
        {
            trackpad.max = this.max;
        }
        else if (key.equals("Integer"))
        {
            trackpad.integer = this.integer;
        }
        else if (key.equals("Normal") && this.normal != null)
        {
            trackpad.normal = this.normal;
        }
        else if (key.equals("Weak") && this.weak != null)
        {
            trackpad.weak = this.weak;
        }
        else if (key.equals("Strong") && this.strong != null)
        {
            trackpad.strong = this.strong;
        }
        else if (key.equals("Increment") && this.increment != null)
        {
            trackpad.increment = this.increment;
        }

        this.applyTo(trackpad);
    }

    /**
     * Internal helper that copies this component's background, border, corner
     * radius and text colors onto the given styled trackpad element.
     *
     * @param trackpad styled trackpad element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(StyledTrackpadElement trackpad)
    {
        trackpad.normalBackground = this.background;
        trackpad.hoverBackground = this.hoverBackground;
        trackpad.disabledBackground = this.disabledBackground;
        trackpad.borderColor = this.borderColor;
        trackpad.hoverBorderColor = this.hoverBorderColor;
        trackpad.disabledBorderColor = this.disabledBorderColor;
        trackpad.borderThickness = Math.max(1, this.borderThickness);
        trackpad.radius = Math.max(0, Math.min(32, this.radius));
        trackpad.normalTextColor = this.color;
        trackpad.hoverTextColor = this.hoverColor;
        trackpad.disabledTextColor = this.disabledColor;
        trackpad.applyStyle();
    }

    /**
     * Create the client-side GUI widget for this trackpad component.
     *
     * <p>Called on the client by the UI framework with the current
     * {@code MinecraftClient} and UI context. The created numeric field uses
     * this component's value, range, integer mode, amplitudes and increment,
     * and writes the resulting number into the UI context's data under this
     * component's ID as an integer when integer mode is enabled, or as a double
     * otherwise. You normally create trackpad components through
     * {@link IMappetUIBuilder#trackpad(double)} instead of calling this
     * method.</p>
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").limit(0, 25, true);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").limit(0, 25, true);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param client Minecraft client instance
     * @param context UI context that receives the entered number
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        StyledTrackpadElement element = new StyledTrackpadElement(mc);

        element.callback = (v) ->
        {
            if (!this.id.isEmpty())
            {
                if (element.integer)
                {
                    context.data.putInt(this.id, v.intValue());
                }
                else
                {
                    context.data.putDouble(this.id, v);
                }

                context.dirty(this.id, this.updateDelay);
            }
        };

        if (this.value != null)
        {
            element.setValue(this.value);
        }
        if (this.min != null)
        {
            element.min = this.min;
        }
        if (this.max != null)
        {
            element.max = this.max;
        }

        element.integer = this.integer;

        if (this.normal != null)
        {
            element.normal = this.normal;
        }
        if (this.weak != null)
        {
            element.weak = this.weak;
        }
        if (this.strong != null)
        {
            element.strong = this.strong;
        }
        if (this.increment != null)
        {
            element.increment = this.increment;
        }

        this.applyTo(element);

        return this.apply(element, context);
    }

    /**
     * Populate this component's default value into the UI data compound. If
     * this trackpad has an ID, its current value is written under that ID as
     * an integer when integer mode is enabled, or as a double otherwise (0 when
     * no value is set), so the handler script receives the default value when
     * the UI is opened with default data population enabled.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").limit(0, 25, true);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui, true);
     * }
     *
     * function handler(c)
     * {
     *     var data = c.getSubject().getUIContext().getData();
     *
     *     c.send("Number: " + data.getInt("number"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").limit(0, 25, true);
     *
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui, true);
     * }
     *
     * function handler(c)
     * {
     *     var data = c.getClient().getUIContext().getData();
     *
     *     c.send("Number: " + data.getInt("number"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound representing the UI data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            if (this.integer)
            {
                tag.putInt(this.id, this.value == null ? 0 : this.value.intValue());
            }
            else
            {
                tag.putDouble(this.id, this.value == null ? 0 : this.value);
            }
        }
    }

    /**
     * Serialize this trackpad component's properties into the given NBT
     * compound, writing its value, range, integer flag, amplitudes and
     * increment under the {@code "Value"}, {@code "Min"}, {@code "Max"},
     * {@code "Integer"}, {@code "Normal"}, {@code "Weak"}, {@code "Strong"}
     * and {@code "Increment"} keys when set. Style properties including the
     * corner radius under the {@code "Radius"} key are also written. Used
     * internally when the UI is sent between the server and client or stored
     * in NBT.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").limit(0, 25, true).increment(1);
     *
     *     // Value, Min, Max, Integer and Increment are serialized with the component
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var trackpad = ui.trackpad(5).id("number").limit(0, 25, true).increment(1);
     *
     *     // Value, Min, Max, Integer and Increment are serialized with the component
     *     trackpad.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound to write this component's data into
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        if (this.value != null)
        {
            tag.putDouble("Value", this.value);
        }
        if (this.min != null)
        {
            tag.putDouble("Min", this.min);
        }
        if (this.max != null)
        {
            tag.putDouble("Max", this.max);
        }

        tag.putBoolean("Integer", this.integer);

        if (this.normal != null)
        {
            tag.putDouble("Normal", this.normal);
        }
        if (this.weak != null)
        {
            tag.putDouble("Weak", this.weak);
        }
        if (this.strong != null)
        {
            tag.putDouble("Strong", this.strong);
        }
        if (this.increment != null)
        {
            tag.putDouble("Increment", this.increment);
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

        tag.putInt("Radius", this.radius);

        if (this.color != null)
        {
            tag.putInt("Color", this.color);
        }
        if (this.hoverColor != null)
        {
            tag.putInt("HoverColor", this.hoverColor);
        }
        if (this.disabledColor != null)
        {
            tag.putInt("DisabledColor", this.disabledColor);
        }
    }

    /**
     * Deserialize this trackpad component's properties from the given NBT
     * compound, restoring its value, range, integer flag, amplitudes and
     * increment from the {@code "Value"}, {@code "Min"}, {@code "Max"},
     * {@code "Integer"}, {@code "Normal"}, {@code "Weak"}, {@code "Strong"}
     * and {@code "Increment"} keys when present, along with style properties
     * including the corner radius from the {@code "Radius"} key.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext !== null && uiContext.getLast() === "number")
     *     {
     *         uiContext.get("number").limit(0, 25, true);
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     if (uiContext !== null && uiContext.getLast() === "number")
     *     {
     *         uiContext.get("number").limit(0, 25, true);
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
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
        if (tag.contains("Integer"))
        {
            this.integer = tag.getBoolean("Integer");
        }
        if (tag.contains("Normal"))
        {
            this.normal = tag.getDouble("Normal");
        }
        if (tag.contains("Weak"))
        {
            this.weak = tag.getDouble("Weak");
        }
        if (tag.contains("Strong"))
        {
            this.strong = tag.getDouble("Strong");
        }
        if (tag.contains("Increment"))
        {
            this.increment = tag.getDouble("Increment");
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
            this.borderThickness = Math.max(1, tag.getInt("BorderThickness"));
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
        }
        if (tag.contains("Color"))
        {
            this.color = tag.getInt("Color");
        }
        if (tag.contains("HoverColor"))
        {
            this.hoverColor = tag.getInt("HoverColor");
        }
        if (tag.contains("DisabledColor"))
        {
            this.disabledColor = tag.getInt("DisabledColor");
        }
    }

    /**
     * Styled trackpad element adding custom background, border and value text
     * colors while preserving McLib's drag, increment and typing behavior.
     */
    @Environment(EnvType.CLIENT)
    private class StyledTrackpadElement extends GuiTrackpadElement
    {
        public Integer normalBackground;
        public Integer hoverBackground;
        public Integer disabledBackground;
        public Integer borderColor;
        public Integer hoverBorderColor;
        public Integer disabledBorderColor;
        public int borderThickness = 1;
        public int radius = 0;
        public Integer normalTextColor;
        public Integer hoverTextColor;
        public Integer disabledTextColor;
        private int baseFieldTextColor = 0xe0e0e0;
        private boolean styleDisabled;
        private boolean styleHovered;
        private DrawContext frameDraw;

        StyledTrackpadElement(MinecraftClient mc)
        {
            super(mc, (Consumer<Double>) null);
            this.area = new StyledArea();
        }

        /**
         * Applies stored text and background colors to the underlying text
         * field and area after style properties changed.
         */
        private void applyStyle()
        {
            if (this.normalTextColor != null)
            {
                this.baseFieldTextColor = this.normalTextColor;
                this.field.setTextColor(this.normalTextColor);
            }
            else
            {
                this.field.setTextColor(this.baseFieldTextColor);
            }

            if (this.disabledTextColor != null)
            {
                this.field.setDisabledTextColour(this.disabledTextColor);
            }
        }

        /**
         * Draws the trackpad and an optional custom border around it.
         *
         * <pre>{@code
         * trackpad.draw(context);
         * }</pre>
         *
         * @param context GUI context
         */
        @Override
        public void draw(GuiContext context)
        {
            this.styleDisabled = !this.isEnabled();
            this.styleHovered = this.area.isInside(context);
            boolean swapped = false;

            if (!this.styleDisabled && this.styleHovered && this.hoverTextColor != null)
            {
                this.field.setTextColor(this.hoverTextColor);
                swapped = true;
            }

            this.frameDraw = context.drawContext;

            try
            {
                super.draw(context);
            }
            finally
            {
                this.frameDraw = null;

                if (swapped)
                {
                    this.field.setTextColor(this.baseFieldTextColor);
                }
            }

            DrawContext draw = context.drawContext;

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                    this.disabledBorderColor, this.styleDisabled, this.styleHovered);

                if (border != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(border), Math.max(1, this.borderThickness), this.radius);
                }
            }
        }

        /**
         * Area subclass that intercepts the trackpad's solid black background
         * fill and replaces it with a customizable state-aware color.
         */
        private class StyledArea extends Area
        {
            /**
             * Draws an area rectangle, replacing the trackpad's default black
             * background fill with the configured custom background color.
             *
             * <pre>{@code
             * area.draw(0xff000000);
             * }</pre>
             *
             * @param color ARGB color to draw
             */
            @Override
            public void draw(int color)
            {
                int target = color;

                if (color == 0xff000000)
                {
                    Integer bg = GuiUIUtils.stateColor(StyledTrackpadElement.this.normalBackground,
                        StyledTrackpadElement.this.hoverBackground,
                        StyledTrackpadElement.this.disabledBackground,
                        StyledTrackpadElement.this.styleDisabled,
                        StyledTrackpadElement.this.styleHovered);

                    if (bg != null)
                    {
                        target = normalizeColor(bg);
                    }
                }

                if (StyledTrackpadElement.this.radius > 0 && StyledTrackpadElement.this.frameDraw != null)
                {
                    GuiUIUtils.fillRounded(StyledTrackpadElement.this.frameDraw, this.x, this.y, this.ex(), this.ey(),
                        target, StyledTrackpadElement.this.radius);

                    return;
                }

                super.draw(target);
            }
        }
    }

    private static int normalizeColor(int color)
    {
        return (color >>> 24) == 0 ? (0xff000000 | color) : color;
    }
}
