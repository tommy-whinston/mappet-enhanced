package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.utils.TextUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.nbt.NbtCompound;

/**
 * Marquee / scrolling ticker UI component.
 *
 * <p>This component is a display-only text ticker. When the text is wider than
 * the padded inner area it scrolls horizontally at the configured speed in
 * pixels per second, repeating the text with a configurable gap between
 * copies. When the text fits inside the inner area and {@link #centerWhenFits}
 * is enabled, it is drawn as a centered static label instead. Scrolling can be
 * paused while hovered, reversed, and scaled with {@link #textScale}.</p>
 *
 * <p>The optional rounded background and border support normal, hover and
 * disabled colors, and the text supports normal, hover and disabled colors as
 * well. All colors accept RGB or ARGB hex integers; colors without an alpha
 * channel are treated as fully opaque. The text supports {@code "["} color
 * formatting like other labels.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var ticker = ui.marquee("Welcome to the server! Enjoy your stay!")
 *         .speed(40).gap(32).pauseOnHover(true).background(0xff0b1220).radius(6);
 *
 *     ticker.rxy(0.5, 0.5).wh(240, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UIMarqueeComponent extends UIComponent
{
    /** Text displayed by the ticker; supports {@code "["} color formatting. */
    public String text = "";

    /** Scroll speed in pixels per second, clamped to {@code 0..1000}. */
    public double speed = 40.0;

    /** Distance in pixels between repeated copies of the scrolling text, clamped to {@code 0..256}. */
    public int gap = 32;

    /** Inner padding in pixels between the frame and the clipped text area, clamped to {@code 0..32}. */
    public int padding = 4;

    /** Normal text color in ARGB format. */
    public int textColor = 0xffe2e8f0;

    /** Optional text color while the mouse cursor hovers over the marquee, or {@code null}. */
    public Integer hoverTextColor = null;

    /** Optional text color while the marquee is disabled, or {@code null}. */
    public Integer disabledTextColor = null;

    /** Whether the ticker text is drawn with a drop shadow. */
    public boolean textShadow = false;

    /** Scale factor applied to the ticker text, clamped to {@code 0.5..3.0}. */
    public double textScale = 1.0;

    /** Optional normal background color in ARGB format, or {@code null} for a transparent frame. */
    public Integer background = null;

    /** Optional background color while hovered, or {@code null}. */
    public Integer hoverBackground = null;

    /** Optional background color while disabled, or {@code null}. */
    public Integer disabledBackground = null;

    /** Optional normal border color in ARGB format, or {@code null} for no border. */
    public Integer borderColor = null;

    /** Optional border color while hovered, or {@code null}. */
    public Integer hoverBorderColor = null;

    /** Optional border color while disabled, or {@code null}. */
    public Integer disabledBorderColor = null;

    /** Border thickness in pixels, at least {@code 1}. */
    public int borderThickness = 1;

    /** Corner radius of the background and border in pixels, clamped to {@code 0..32}. */
    public int radius = 6;

    /** Whether scrolling freezes in place while the mouse cursor hovers over an enabled marquee. */
    public boolean pauseOnHover = true;

    /** Whether scrolling moves in the opposite direction (text moves right instead of left). */
    public boolean reverse = false;

    /** Whether text that fits inside the inner area is drawn centered and static instead of scrolling. */
    public boolean centerWhenFits = true;

    /**
     * Set the text displayed by the ticker. The text supports {@code "["}
     * color formatting like other labels.
     *
     * <pre>{@code ui.marquee().text("Welcome to the server!");}</pre>
     *
     * @param text ticker text
     * @return this component
     */
    public UIMarqueeComponent text(String text)
    {
        String value = text == null ? "" : text;

        if (!this.text.equals(value))
        {
            this.change("Text");
            this.text = value;
        }

        return this;
    }

    /**
     * Set the scroll speed in pixels per second. Values are clamped to
     * {@code 0..1000}; {@code NaN} falls back to {@code 0}. A speed of zero
     * keeps the ticker static.
     *
     * <pre>{@code ui.marquee("Breaking news!").speed(60);}</pre>
     *
     * @param speed scroll speed in pixels per second
     * @return this component
     */
    public UIMarqueeComponent speed(double speed)
    {
        double value = clampSpeed(speed);

        if (this.speed != value)
        {
            this.change("Speed");
            this.speed = value;
        }

        return this;
    }

    /**
     * Set the distance in pixels between repeated copies of the scrolling
     * text. Values are clamped to {@code 0..256}.
     *
     * <pre>{@code ui.marquee("Breaking news!").gap(24);}</pre>
     *
     * @param gap gap between repeated text copies in pixels
     * @return this component
     */
    public UIMarqueeComponent gap(int gap)
    {
        int value = clampInt(gap, 0, 256);

        if (this.gap != value)
        {
            this.change("Gap");
            this.gap = value;
        }

        return this;
    }

    /**
     * Set the inner padding in pixels between the frame and the clipped text
     * area. Values are clamped to {@code 0..32}.
     *
     * <pre>{@code ui.marquee("Breaking news!").padding(6);}</pre>
     *
     * @param padding inner padding in pixels
     * @return this component
     */
    public UIMarqueeComponent padding(int padding)
    {
        int value = clampInt(padding, 0, 32);

        if (this.padding != value)
        {
            this.change("Padding");
            this.padding = value;
        }

        return this;
    }

    /**
     * Set the normal ticker text color in RGB or ARGB hex format. Colors
     * without an alpha channel are treated as fully opaque.
     *
     * <pre>{@code ui.marquee("Breaking news!").textColor(0xffe2e8f0);}</pre>
     *
     * @param color normal text color
     * @return this component
     */
    public UIMarqueeComponent textColor(int color)
    {
        if (this.textColor != color)
        {
            this.change("TextColor");
            this.textColor = color;
        }

        return this;
    }

    /**
     * Set the text color used while the mouse cursor hovers over the marquee.
     * When not set, the normal text color is used.
     *
     * <pre>{@code ui.marquee("Breaking news!").textColor(0xffe2e8f0).hoverTextColor(0xffffffff);}</pre>
     *
     * @param color hover text color
     * @return this component
     */
    public UIMarqueeComponent hoverTextColor(int color)
    {
        if (this.hoverTextColor == null || this.hoverTextColor != color)
        {
            this.change("HoverTextColor");
            this.hoverTextColor = color;
        }

        return this;
    }

    /**
     * Set the text color used while the marquee is disabled. When not set, the
     * normal text color is used.
     *
     * <pre>{@code ui.marquee("Breaking news!").enabled(false).disabledTextColor(0xff64748b);}</pre>
     *
     * @param color disabled text color
     * @return this component
     */
    public UIMarqueeComponent disabledTextColor(int color)
    {
        if (this.disabledTextColor == null || this.disabledTextColor != color)
        {
            this.change("DisabledTextColor");
            this.disabledTextColor = color;
        }

        return this;
    }

    /**
     * Set normal, hover and disabled text colors at once.
     *
     * <pre>{@code ui.marquee("Breaking news!").textColors(0xffe2e8f0, 0xffffffff, 0xff64748b);}</pre>
     *
     * @param normal normal text color
     * @param hover hover text color
     * @param disabled disabled text color
     * @return this component
     */
    public UIMarqueeComponent textColors(int normal, int hover, int disabled)
    {
        this.change("TextColor", "HoverTextColor", "DisabledTextColor");
        this.textColor = normal;
        this.hoverTextColor = hover;
        this.disabledTextColor = disabled;

        return this;
    }

    /**
     * Set whether the ticker text is drawn with a drop shadow.
     *
     * <pre>{@code ui.marquee("Breaking news!").textShadow(true);}</pre>
     *
     * @param shadow {@code true} to draw a text shadow, {@code false} for flat text
     * @return this component
     */
    public UIMarqueeComponent textShadow(boolean shadow)
    {
        if (this.textShadow != shadow)
        {
            this.change("TextShadow");
            this.textShadow = shadow;
        }

        return this;
    }

    /**
     * Set the scale factor applied to the ticker text. Values are clamped to
     * {@code 0.5..3.0}; {@code NaN} falls back to {@code 1.0}.
     *
     * <pre>{@code ui.marquee("Breaking news!").textScale(1.25);}</pre>
     *
     * @param textScale text scale factor
     * @return this component
     */
    public UIMarqueeComponent textScale(double textScale)
    {
        double value = clampScale(textScale);

        if (this.textScale != value)
        {
            this.change("TextScale");
            this.textScale = value;
        }

        return this;
    }

    /**
     * Set the normal background color in RGB or ARGB hex format. Colors
     * without an alpha channel are treated as fully opaque.
     *
     * <pre>{@code ui.marquee("Breaking news!").background(0xff0b1220);}</pre>
     *
     * @param color background color
     * @return this component
     */
    public UIMarqueeComponent background(int color)
    {
        if (this.background == null || this.background != color)
        {
            this.change("Background");
            this.background = color;
        }

        return this;
    }

    /**
     * Set the background color used while the mouse cursor hovers over the
     * marquee. When not set, the normal background is used.
     *
     * <pre>{@code ui.marquee("Breaking news!").background(0xff0b1220).hoverBackground(0xff111c30);}</pre>
     *
     * @param color hover background color
     * @return this component
     */
    public UIMarqueeComponent hoverBackground(int color)
    {
        if (this.hoverBackground == null || this.hoverBackground != color)
        {
            this.change("HoverBackground");
            this.hoverBackground = color;
        }

        return this;
    }

    /**
     * Set the background color used while the marquee is disabled. When not
     * set, the normal background is used.
     *
     * <pre>{@code ui.marquee("Breaking news!").enabled(false).disabledBackground(0xff1e293b);}</pre>
     *
     * @param color disabled background color
     * @return this component
     */
    public UIMarqueeComponent disabledBackground(int color)
    {
        if (this.disabledBackground == null || this.disabledBackground != color)
        {
            this.change("DisabledBackground");
            this.disabledBackground = color;
        }

        return this;
    }

    /**
     * Set normal, hover and disabled background colors at once.
     *
     * <pre>{@code ui.marquee("Breaking news!").backgrounds(0xff0b1220, 0xff111c30, 0xff1e293b);}</pre>
     *
     * @param normal normal background color
     * @param hover hover background color
     * @param disabled disabled background color
     * @return this component
     */
    public UIMarqueeComponent backgrounds(int normal, int hover, int disabled)
    {
        this.change("Background", "HoverBackground", "DisabledBackground");
        this.background = normal;
        this.hoverBackground = hover;
        this.disabledBackground = disabled;

        return this;
    }

    /**
     * Set the normal border color in RGB or ARGB hex format. Colors without an
     * alpha channel are treated as fully opaque.
     *
     * <pre>{@code ui.marquee("Breaking news!").borderColor(0xff1e293b);}</pre>
     *
     * @param color border color
     * @return this component
     */
    public UIMarqueeComponent borderColor(int color)
    {
        if (this.borderColor == null || this.borderColor != color)
        {
            this.change("BorderColor");
            this.borderColor = color;
        }

        return this;
    }

    /**
     * Set the border color used while the mouse cursor hovers over the
     * marquee. When not set, the normal border color is used.
     *
     * <pre>{@code ui.marquee("Breaking news!").borderColor(0xff1e293b).hoverBorderColor(0xff38bdf8);}</pre>
     *
     * @param color hover border color
     * @return this component
     */
    public UIMarqueeComponent hoverBorderColor(int color)
    {
        if (this.hoverBorderColor == null || this.hoverBorderColor != color)
        {
            this.change("HoverBorderColor");
            this.hoverBorderColor = color;
        }

        return this;
    }

    /**
     * Set the border color used while the marquee is disabled. When not set,
     * the normal border color is used.
     *
     * <pre>{@code ui.marquee("Breaking news!").enabled(false).borderColor(0xff1e293b).disabledBorderColor(0xff334155);}</pre>
     *
     * @param color disabled border color
     * @return this component
     */
    public UIMarqueeComponent disabledBorderColor(int color)
    {
        if (this.disabledBorderColor == null || this.disabledBorderColor != color)
        {
            this.change("DisabledBorderColor");
            this.disabledBorderColor = color;
        }

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once.
     *
     * <pre>{@code ui.marquee("Breaking news!").borderColors(0xff1e293b, 0xff38bdf8, 0xff334155);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UIMarqueeComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");
        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the border thickness in pixels. Values below {@code 1} are clamped
     * to {@code 1}.
     *
     * <pre>{@code ui.marquee("Breaking news!").borderColor(0xff1e293b).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIMarqueeComponent borderThickness(int thickness)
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
     * Set the corner radius of the background and border in pixels. Values are
     * clamped to {@code 0..32}; {@code 0} draws sharp corners.
     *
     * <pre>{@code ui.marquee("Breaking news!").background(0xff0b1220).radius(8);}</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UIMarqueeComponent radius(int radius)
    {
        int value = clampInt(radius, 0, 32);

        if (this.radius != value)
        {
            this.change("Radius");
            this.radius = value;
        }

        return this;
    }

    /**
     * Set whether scrolling freezes in place while the mouse cursor hovers over
     * an enabled marquee.
     *
     * <pre>{@code ui.marquee("Breaking news!").pauseOnHover(true);}</pre>
     *
     * @param pauseOnHover {@code true} to pause while hovered, {@code false} to keep scrolling
     * @return this component
     */
    public UIMarqueeComponent pauseOnHover(boolean pauseOnHover)
    {
        if (this.pauseOnHover != pauseOnHover)
        {
            this.change("PauseOnHover");
            this.pauseOnHover = pauseOnHover;
        }

        return this;
    }

    /**
     * Set whether scrolling moves in the opposite direction (text travels to
     * the right instead of to the left).
     *
     * <pre>{@code ui.marquee("Breaking news!").reverse(true);}</pre>
     *
     * @param reverse {@code true} to reverse scrolling direction
     * @return this component
     */
    public UIMarqueeComponent reverse(boolean reverse)
    {
        if (this.reverse != reverse)
        {
            this.change("Reverse");
            this.reverse = reverse;
        }

        return this;
    }

    /**
     * Set whether text that fits inside the inner area is drawn centered as a
     * static label instead of scrolling. When disabled, even short text
     * scrolls (or repeats) according to the speed and gap.
     *
     * <pre>{@code ui.marquee("Short text").centerWhenFits(false);}</pre>
     *
     * @param centerWhenFits {@code true} to center text that fits, {@code false} to always scroll
     * @return this component
     */
    public UIMarqueeComponent centerWhenFits(boolean centerWhenFits)
    {
        if (this.centerWhenFits != centerWhenFits)
        {
            this.change("CenterWhenFits");
            this.centerWhenFits = centerWhenFits;
        }

        return this;
    }

    @DiscardMethod
    private static int clampInt(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    @DiscardMethod
    private static double clampScale(double scale)
    {
        return Double.isNaN(scale) ? 1.0 : Math.max(0.5, Math.min(3.0, scale));
    }

    @DiscardMethod
    private static double clampSpeed(double speed)
    {
        return Double.isNaN(speed) ? 0.0 : Math.max(0.0, Math.min(1000.0, speed));
    }

    private static int normalizeColor(int color)
    {
        return (color >>> 24) == 0 ? (0xff000000 | color) : color;
    }

    /**
     * Create the client-side marquee element for the given Minecraft client
     * and UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var ticker = ui.marquee("Welcome to the server!").speed(40).gap(32);
     *
     *     ticker.rxy(0.5, 0.5).wh(240, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to apply base properties to the element
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        MarqueeElement element = new MarqueeElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof MarqueeElement marquee)
        {
            this.applyTo(marquee);
        }
    }

    /**
     * Internal helper that copies this component's text and styling properties
     * onto the given marquee element and resets its scroll animation when the
     * text, scale or gap changed.
     *
     * @param element marquee element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(MarqueeElement element)
    {
        String text = TextUtils.processColoredText(this.text == null ? "" : this.text);
        double scale = clampScale(this.textScale);
        int gap = clampInt(this.gap, 0, 256);

        if (!element.text.equals(text) || element.textScale != scale || element.gap != gap)
        {
            element.resetScroll();
        }

        element.text = text;
        element.speed = clampSpeed(this.speed);
        element.gap = gap;
        element.padding = clampInt(this.padding, 0, 32);
        element.textColor = this.textColor;
        element.hoverTextColor = this.hoverTextColor;
        element.disabledTextColor = this.disabledTextColor;
        element.textShadow = this.textShadow;
        element.textScale = scale;
        element.background = this.background;
        element.hoverBackground = this.hoverBackground;
        element.disabledBackground = this.disabledBackground;
        element.borderColor = this.borderColor;
        element.hoverBorderColor = this.hoverBorderColor;
        element.disabledBorderColor = this.disabledBorderColor;
        element.borderThickness = Math.max(1, this.borderThickness);
        element.radius = clampInt(this.radius, 0, 32);
        element.pauseOnHover = this.pauseOnHover;
        element.reverse = this.reverse;
        element.centerWhenFits = this.centerWhenFits;
    }

    /**
     * Serialize this marquee component's text, speed and styling properties
     * into the given NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ticker = mappet.createUI(c, "handler").marquee("Breaking news!").speed(60);
     *     var tag = mappet.createCompound();
     *
     *     ticker.serializeNBT(tag.getNbtCompound());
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

        tag.putString("Text", this.text == null ? "" : this.text);
        tag.putDouble("Speed", this.speed);
        tag.putInt("Gap", this.gap);
        tag.putInt("Padding", this.padding);
        tag.putInt("TextColor", this.textColor);

        if (this.hoverTextColor != null)
        {
            tag.putInt("HoverTextColor", this.hoverTextColor);
        }
        if (this.disabledTextColor != null)
        {
            tag.putInt("DisabledTextColor", this.disabledTextColor);
        }

        tag.putBoolean("TextShadow", this.textShadow);
        tag.putDouble("TextScale", this.textScale);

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
        tag.putBoolean("PauseOnHover", this.pauseOnHover);
        tag.putBoolean("Reverse", this.reverse);
        tag.putBoolean("CenterWhenFits", this.centerWhenFits);
    }

    /**
     * Restore this marquee component's text, speed and styling properties from
     * the given NBT compound, only overwriting fields present in the compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ticker = mappet.createUI(c, "handler").marquee("");
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Text", "Restored ticker text");
     *     tag.setDouble("Speed", 80);
     *     ticker.deserializeNBT(tag.getNbtCompound());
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

        if (tag.contains("Text"))
        {
            this.text = tag.getString("Text");
        }
        if (tag.contains("Speed"))
        {
            this.speed = clampSpeed(tag.getDouble("Speed"));
        }
        if (tag.contains("Gap"))
        {
            this.gap = clampInt(tag.getInt("Gap"), 0, 256);
        }
        if (tag.contains("Padding"))
        {
            this.padding = clampInt(tag.getInt("Padding"), 0, 32);
        }
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }
        if (tag.contains("HoverTextColor"))
        {
            this.hoverTextColor = tag.getInt("HoverTextColor");
        }
        if (tag.contains("DisabledTextColor"))
        {
            this.disabledTextColor = tag.getInt("DisabledTextColor");
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("TextScale"))
        {
            this.textScale = clampScale(tag.getDouble("TextScale"));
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
            this.radius = clampInt(tag.getInt("Radius"), 0, 32);
        }
        if (tag.contains("PauseOnHover"))
        {
            this.pauseOnHover = tag.getBoolean("PauseOnHover");
        }
        if (tag.contains("Reverse"))
        {
            this.reverse = tag.getBoolean("Reverse");
        }
        if (tag.contains("CenterWhenFits"))
        {
            this.centerWhenFits = tag.getBoolean("CenterWhenFits");
        }
    }

    /**
     * Client-side marquee GUI element that draws the rounded frame and either
     * a centered static label or repeating scrolled copies of the text.
     */
    @Environment(EnvType.CLIENT)
    private static class MarqueeElement extends GuiElement
    {
        public String text = "";
        public double speed = 40.0;
        public int gap = 32;
        public int padding = 4;
        public Integer textColor = 0xffe2e8f0;
        public Integer hoverTextColor;
        public Integer disabledTextColor;
        public boolean textShadow;
        public double textScale = 1.0;
        public Integer background;
        public Integer hoverBackground;
        public Integer disabledBackground;
        public Integer borderColor;
        public Integer hoverBorderColor;
        public Integer disabledBorderColor;
        public int borderThickness = 1;
        public int radius = 6;
        public boolean pauseOnHover = true;
        public boolean reverse;
        public boolean centerWhenFits = true;

        private long lastTimeMs = -1L;
        private double offset;

        public MarqueeElement(MinecraftClient mc)
        {
            super(mc);
        }

        private void resetScroll()
        {
            this.offset = 0.0;
            this.lastTimeMs = -1L;
        }

        private void drawScaledText(DrawContext draw, String text, float x, float y, double scale, int color,
            boolean shadow)
        {
            if (text == null || text.isEmpty() || this.font == null)
            {
                return;
            }

            if (Math.abs(scale - 1.0) < 0.0001)
            {
                GuiDraw.drawString(this.font, text, Math.round(x), Math.round(y), color, shadow);
            }
            else
            {
                MatrixStack matrices = draw.getMatrices();

                matrices.push();
                matrices.translate(x, y, 0f);
                matrices.scale((float) scale, (float) scale, 1f);
                draw.drawText(this.font, text, 0, 0, color, shadow);
                matrices.pop();
            }
        }

        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                boolean disabled = !this.isEnabled();
                boolean hovered = this.area.isInside(context);
                int radius = clampInt(this.radius, 0, 32);
                Integer bg = GuiUIUtils.stateColor(this.background, this.hoverBackground, this.disabledBackground,
                    disabled, hovered);

                if (bg != null)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(bg), radius);
                }

                int bt = Math.max(1, this.borderThickness);
                Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                    this.disabledBorderColor, disabled, hovered);

                if (border != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(border), bt, radius);
                }

                int pad = clampInt(this.padding, 0, 32);
                int innerX = this.area.x + pad;
                int innerY = this.area.y + pad;
                int innerW = this.area.w - pad * 2;
                int innerH = this.area.h - pad * 2;
                String text = this.text == null ? "" : this.text;

                if (innerW > 0 && innerH > 0 && this.font != null && !text.isEmpty())
                {
                    double scale = clampScale(this.textScale);
                    double baseWidth = GuiDraw.textWidth(this.font, text);
                    double scaledWidth = baseWidth * scale;
                    int color = normalizeColor(GuiUIUtils.stateColor(this.textColor, this.hoverTextColor,
                        this.disabledTextColor, disabled, hovered));
                    double fontHeight = GuiDraw.fontHeight(this.font) * scale;
                    float textY = (float) (innerY + (innerH - fontHeight) / 2.0);

                    GuiDraw.scissor(innerX, innerY, innerW, innerH, context);

                    try
                    {
                        if (scaledWidth <= innerW && this.centerWhenFits)
                        {
                            this.lastTimeMs = -1L;

                            float textX = (float) (innerX + (innerW - scaledWidth) / 2.0);

                            this.drawScaledText(draw, text, textX, textY, scale, color, this.textShadow);
                        }
                        else
                        {
                            long now = System.currentTimeMillis();

                            if (this.lastTimeMs < 0L)
                            {
                                this.lastTimeMs = now;
                            }

                            long dt = Math.max(0L, Math.min(100L, now - this.lastTimeMs));

                            this.lastTimeMs = now;

                            boolean paused = this.pauseOnHover && hovered && this.isEnabled();
                            double speed = clampSpeed(this.speed);

                            if (!paused && speed > 0.0)
                            {
                                double delta = speed * dt / 1000.0;

                                this.offset += this.reverse ? -delta : delta;
                            }

                            int gap = clampInt(this.gap, 0, 256);
                            double period = scaledWidth + gap * scale;

                            if (period < 1.0)
                            {
                                period = Math.max(1.0, scaledWidth);
                            }

                            double phase = this.offset % period;

                            if (phase < 0.0)
                            {
                                phase += period;
                            }

                            double startX = innerX - phase;
                            int clipRight = innerX + innerW;

                            for (double x = startX; x < clipRight; x += period)
                            {
                                if (x + scaledWidth <= innerX)
                                {
                                    continue;
                                }

                                this.drawScaledText(draw, text, (float) x, textY, scale, color, this.textShadow);
                            }
                        }
                    }
                    finally
                    {
                        GuiDraw.unscissor(context);
                    }
                }
                else
                {
                    this.lastTimeMs = -1L;
                }
            }

            super.draw(context);
        }
    }
}
