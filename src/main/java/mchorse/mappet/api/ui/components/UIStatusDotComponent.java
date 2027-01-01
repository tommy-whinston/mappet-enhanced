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
 * Status dot UI component.
 *
 * <p>This display-only component renders a colored status dot with an optional
 * text label, a static halo ring and an animated expanding and fading pulse
 * ring behind the dot. It is useful for online indicators, live statuses and
 * connection state badges such as {@code "Online"} or {@code "Reconnecting"}.
 * It does not take user input and never writes data to the handler script.</p>
 *
 * <p>The content (dot plus optional label) can be aligned horizontally inside
 * the component's frame using {@link #align} and is always centered vertically.
 * A rounded background, hover background and border can be enabled with
 * {@link #background}, {@link #hoverBackground} and {@link #borderColor}; the
 * layout is inset from the frame edges by {@link #padding}. The label supports
 * Minecraft formatting codes, a drop shadow toggle and a scale factor.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var status = ui.statusDot("Online").dotColor(0xff22c55e).pulse(true)
 *         .background(0xcc0f172a).borderColor(0xff1e293b).padding(6);
 *
 *     status.rxy(0.5, 0.5).wh(100, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UIStatusDotComponent extends UIComponent
{
    /** Optional label text drawn next to the status dot. */
    public String label = "";

    /** Color of the status dot in ARGB format, or {@code null} for the default green. */
    public Integer dotColor = 0xff22c55e;

    /** Optional static halo color drawn as a larger circle behind the dot in ARGB format. */
    public Integer ringColor;

    /** Optional pulse color in ARGB format, or {@code null} to use {@link #dotColor}. */
    public Integer pulseColor;

    /** Whether the animated expanding and fading pulse ring is drawn behind the dot. */
    public boolean pulse = false;

    /** Pulse speed multiplier in pulses per second, clamped to {@code 0.1..5.0}. */
    public double pulseSpeed = 1.0;

    /** Diameter of the status dot in pixels, clamped to {@code 2..32}. */
    public int dotSize = 8;

    /** Gap in pixels between the dot (and its pulse) and the label, clamped to {@code 0..64}. */
    public int gap = 6;

    /** Label text color in ARGB format, or {@code null} for the default light color. */
    public Integer labelColor = 0xffe2e8f0;

    /** Scale factor applied to the label text, clamped to {@code 0.5..3.0}. */
    public float labelScale = 1.0f;

    /** Whether the label text is drawn with a drop shadow. */
    public boolean textShadow = false;

    /** Optional rounded background color in ARGB format. */
    public Integer background;

    /** Optional rounded background color while hovered in ARGB format, or {@code null} to fall back to {@link #background}. */
    public Integer hoverBackground;

    /** Optional rounded border color in ARGB format. */
    public Integer borderColor;

    /** Border thickness in pixels, clamped to at least {@code 1}. */
    public int borderThickness = 1;

    /** Corner radius of the background and border in pixels, clamped to {@code 0..32}. */
    public int radius = 6;

    /** Inner padding in pixels between the frame edges and the content, clamped to {@code 0..32}. */
    public int padding = 4;

    /** Horizontal alignment of the content: {@code "left"}, {@code "center"} or {@code "right"}. Invalid values fall back to {@code "left"}. */
    public String align = "left";

    /**
     * Set the optional label text drawn next to the status dot. Passing
     * {@code null} clears the label.
     *
     * <pre>{@code ui.statusDot().label("Online");}</pre>
     *
     * @param label label text, or {@code null} to clear it
     * @return this component
     */
    public UIStatusDotComponent label(String label)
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
     * Set the color of the status dot in ARGB ({@code 0xAARRGGBB}) format.
     *
     * <pre>{@code ui.statusDot("Online").dotColor(0xff22c55e);}</pre>
     *
     * @param color dot ARGB color
     * @return this component
     */
    public UIStatusDotComponent dotColor(int color)
    {
        if (this.dotColor == null || this.dotColor != color)
        {
            this.change("DotColor");
            this.dotColor = color;
        }

        return this;
    }

    /**
     * Set the static halo color drawn as a larger circle behind the dot in
     * ARGB format.
     *
     * <pre>{@code ui.statusDot("Online").dotColor(0xff22c55e).ringColor(0x3322c55e);}</pre>
     *
     * @param color halo ARGB color
     * @return this component
     */
    public UIStatusDotComponent ringColor(int color)
    {
        if (this.ringColor == null || this.ringColor != color)
        {
            this.change("RingColor");
            this.ringColor = color;
        }

        return this;
    }

    /**
     * Set the pulse ring color in ARGB format. When not set, the pulse uses
     * the dot color.
     *
     * <pre>{@code ui.statusDot("Live").pulse(true).pulseColor(0xffef4444);}</pre>
     *
     * @param color pulse ARGB color
     * @return this component
     */
    public UIStatusDotComponent pulseColor(int color)
    {
        if (this.pulseColor == null || this.pulseColor != color)
        {
            this.change("PulseColor");
            this.pulseColor = color;
        }

        return this;
    }

    /**
     * Enable or disable the animated expanding and fading pulse ring behind the
     * dot.
     *
     * <pre>{@code ui.statusDot("Online").pulse(true);}</pre>
     *
     * @param pulse {@code true} to animate a pulse ring, {@code false} for a still dot
     * @return this component
     */
    public UIStatusDotComponent pulse(boolean pulse)
    {
        if (this.pulse != pulse)
        {
            this.change("Pulse");
            this.pulse = pulse;
        }

        return this;
    }

    /**
     * Set the pulse speed in pulses per second. Values are clamped to
     * {@code 0.1..5.0}; non-finite values fall back to {@code 1.0}.
     *
     * <pre>{@code ui.statusDot("Online").pulse(true).pulseSpeed(1.5);}</pre>
     *
     * @param speed pulse speed, clamped to {@code 0.1..5.0}
     * @return this component
     */
    public UIStatusDotComponent pulseSpeed(double speed)
    {
        double value = Double.isNaN(speed) || Double.isInfinite(speed)
            ? 1.0 : Math.max(0.1, Math.min(5.0, speed));

        if (this.pulseSpeed != value)
        {
            this.change("PulseSpeed");
            this.pulseSpeed = value;
        }

        return this;
    }

    /**
     * Set the diameter of the status dot in pixels. Values are clamped to
     * {@code 2..32}.
     *
     * <pre>{@code ui.statusDot("Online").dotSize(10);}</pre>
     *
     * @param size dot diameter in pixels, clamped to {@code 2..32}
     * @return this component
     */
    public UIStatusDotComponent dotSize(int size)
    {
        int value = clamp(size, 2, 32);

        if (this.dotSize != value)
        {
            this.change("DotSize");
            this.dotSize = value;
        }

        return this;
    }

    /**
     * Set the gap in pixels between the dot and the label. Values are clamped
     * to {@code 0..64}.
     *
     * <pre>{@code ui.statusDot("Online").gap(8);}</pre>
     *
     * @param gap gap in pixels, clamped to {@code 0..64}
     * @return this component
     */
    public UIStatusDotComponent gap(int gap)
    {
        int value = clamp(gap, 0, 64);

        if (this.gap != value)
        {
            this.change("Gap");
            this.gap = value;
        }

        return this;
    }

    /**
     * Set the label text color in ARGB ({@code 0xAARRGGBB}) format.
     *
     * <pre>{@code ui.statusDot("Online").labelColor(0xffe2e8f0);}</pre>
     *
     * @param color label text ARGB color
     * @return this component
     */
    public UIStatusDotComponent labelColor(int color)
    {
        if (this.labelColor == null || this.labelColor != color)
        {
            this.change("LabelColor");
            this.labelColor = color;
        }

        return this;
    }

    /**
     * Set the scale factor applied to the label text. Values are clamped to
     * {@code 0.5..3.0}; {@code NaN} falls back to {@code 1.0}.
     *
     * <pre>{@code ui.statusDot("Online").labelScale(1.25);}</pre>
     *
     * @param scale label scale factor, clamped to {@code 0.5..3.0}
     * @return this component
     */
    public UIStatusDotComponent labelScale(float scale)
    {
        float value = Float.isNaN(scale) ? 1f : Math.max(0.5f, Math.min(3f, scale));

        if (this.labelScale != value)
        {
            this.change("LabelScale");
            this.labelScale = value;
        }

        return this;
    }

    /**
     * Set whether the label text is drawn with a drop shadow.
     *
     * <pre>{@code ui.statusDot("Online").textShadow(true);}</pre>
     *
     * @param shadow {@code true} to draw a shadow, {@code false} for flat text
     * @return this component
     */
    public UIStatusDotComponent textShadow(boolean shadow)
    {
        if (this.textShadow != shadow)
        {
            this.change("TextShadow");
            this.textShadow = shadow;
        }

        return this;
    }

    /**
     * Set the rounded background color of the component in ARGB format.
     *
     * <pre>{@code ui.statusDot("Online").background(0xcc0f172a);}</pre>
     *
     * @param color background ARGB color
     * @return this component
     */
    public UIStatusDotComponent background(int color)
    {
        if (this.background == null || this.background != color)
        {
            this.change("Background");
            this.background = color;
        }

        return this;
    }

    /**
     * Set the rounded background color used while the cursor hovers over the
     * component in ARGB format.
     *
     * <pre>{@code ui.statusDot("Online").background(0xcc0f172a).hoverBackground(0xcc1e293b);}</pre>
     *
     * @param color hover background ARGB color
     * @return this component
     */
    public UIStatusDotComponent hoverBackground(int color)
    {
        if (this.hoverBackground == null || this.hoverBackground != color)
        {
            this.change("HoverBackground");
            this.hoverBackground = color;
        }

        return this;
    }

    /**
     * Set the rounded border color of the component in ARGB format.
     *
     * <pre>{@code ui.statusDot("Online").borderColor(0xff1e293b);}</pre>
     *
     * @param color border ARGB color
     * @return this component
     */
    public UIStatusDotComponent borderColor(int color)
    {
        if (this.borderColor == null || this.borderColor != color)
        {
            this.change("BorderColor");
            this.borderColor = color;
        }

        return this;
    }

    /**
     * Set the border thickness in pixels. Values below {@code 1} are clamped
     * to {@code 1}.
     *
     * <pre>{@code ui.statusDot("Online").borderColor(0xff1e293b).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels, at least {@code 1}
     * @return this component
     */
    public UIStatusDotComponent borderThickness(int thickness)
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
     * <pre>{@code ui.statusDot("Online").background(0xcc0f172a).radius(10);}</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component
     */
    public UIStatusDotComponent radius(int radius)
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
     * Set the inner padding in pixels between the component edges and its
     * content. Values are clamped to {@code 0..32}.
     *
     * <pre>{@code ui.statusDot("Online").background(0xcc0f172a).padding(6);}</pre>
     *
     * @param padding inner padding in pixels, clamped to {@code 0..32}
     * @return this component
     */
    public UIStatusDotComponent padding(int padding)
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
     * Set the horizontal alignment of the dot and label inside the component
     * frame. Supported values are {@code "left"}, {@code "center"} and
     * {@code "right"}; any other value falls back to {@code "left"}.
     *
     * <pre>{@code ui.statusDot("Online").align("center");}</pre>
     *
     * @param align horizontal alignment, {@code "left"}, {@code "center"} or {@code "right"}
     * @return this component
     */
    public UIStatusDotComponent align(String align)
    {
        String value = normalizeAlign(align);

        if (!this.align.equals(value))
        {
            this.change("Align");
            this.align = value;
        }

        return this;
    }

    /**
     * Create the client-side status dot element for the given Minecraft client
     * and UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var status = ui.statusDot("Online").pulse(true);
     *
     *     status.rxy(0.5, 0.5).wh(100, 20).anchor(0.5);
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
        StatusDotElement element = new StatusDotElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side status dot
     * element by re-applying all of this component's fields to it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var status = ui.statusDot("Online").id("status");
     *
     *     status.rxy(0.5, 0.5).wh(100, 20).anchor(0.5);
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

        if (element instanceof StatusDotElement status)
        {
            this.applyTo(status);
        }
    }

    /**
     * Copy this component's label, colors, pulse and layout fields onto the
     * given client-side status dot element.
     *
     * @param element status dot element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(StatusDotElement element)
    {
        element.label = TextUtils.processColoredText(this.label == null ? "" : this.label);
        element.dotColor = this.dotColor;
        element.ringColor = this.ringColor;
        element.pulseColor = this.pulseColor;
        element.pulse = this.pulse;
        element.pulseSpeed = clampPulseSpeed(this.pulseSpeed);
        element.dotSize = clamp(this.dotSize, 2, 32);
        element.gap = clamp(this.gap, 0, 64);
        element.labelColor = this.labelColor;
        element.labelScale = clampScale(this.labelScale);
        element.textShadow = this.textShadow;
        element.background = this.background;
        element.hoverBackground = this.hoverBackground;
        element.borderColor = this.borderColor;
        element.borderThickness = Math.max(1, this.borderThickness);
        element.radius = clamp(this.radius, 0, 32);
        element.padding = clamp(this.padding, 0, 32);
        element.align = normalizeAlign(this.align);
    }

    /**
     * Serialize this status dot component, including its label, colors, pulse
     * settings and layout options, into the given NBT compound. Optional color
     * keys are written only when their field is not {@code null}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var status = mappet.createUI(c, "handler").statusDot("Online").pulse(true);
     *     var tag = mappet.createCompound();
     *
     *     status.serializeNBT(tag.getNbtCompound());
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

        if (this.dotColor != null)
        {
            tag.putInt("DotColor", this.dotColor);
        }
        if (this.ringColor != null)
        {
            tag.putInt("RingColor", this.ringColor);
        }
        if (this.pulseColor != null)
        {
            tag.putInt("PulseColor", this.pulseColor);
        }

        tag.putBoolean("Pulse", this.pulse);
        tag.putDouble("PulseSpeed", clampPulseSpeed(this.pulseSpeed));
        tag.putInt("DotSize", clamp(this.dotSize, 2, 32));
        tag.putInt("Gap", clamp(this.gap, 0, 64));

        if (this.labelColor != null)
        {
            tag.putInt("LabelColor", this.labelColor);
        }

        tag.putFloat("LabelScale", clampScale(this.labelScale));
        tag.putBoolean("TextShadow", this.textShadow);

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }
        if (this.hoverBackground != null)
        {
            tag.putInt("HoverBackground", this.hoverBackground);
        }
        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }

        tag.putInt("BorderThickness", this.borderThickness);
        tag.putInt("Radius", clamp(this.radius, 0, 32));
        tag.putInt("Padding", clamp(this.padding, 0, 32));
        tag.putString("Align", normalizeAlign(this.align));
    }

    /**
     * Restore this status dot component's fields from the given NBT compound.
     * Only keys that are present in the compound are applied, which allows
     * partial updates from the server to leave other fields untouched.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var status = mappet.createUI(c, "handler").statusDot("Offline");
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Label", "Online");
     *     tag.setBoolean("Pulse", true);
     *     tag.setInt("DotColor", 0xff22c55e);
     *     status.deserializeNBT(tag.getNbtCompound());
     *     c.send("Label: " + status.label);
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
        if (tag.contains("DotColor"))
        {
            this.dotColor = tag.getInt("DotColor");
        }
        if (tag.contains("RingColor"))
        {
            this.ringColor = tag.getInt("RingColor");
        }
        if (tag.contains("PulseColor"))
        {
            this.pulseColor = tag.getInt("PulseColor");
        }
        if (tag.contains("Pulse"))
        {
            this.pulse = tag.getBoolean("Pulse");
        }
        if (tag.contains("PulseSpeed"))
        {
            this.pulseSpeed = clampPulseSpeed(tag.getDouble("PulseSpeed"));
        }
        if (tag.contains("DotSize"))
        {
            this.dotSize = clamp(tag.getInt("DotSize"), 2, 32);
        }
        if (tag.contains("Gap"))
        {
            this.gap = clamp(tag.getInt("Gap"), 0, 64);
        }
        if (tag.contains("LabelColor"))
        {
            this.labelColor = tag.getInt("LabelColor");
        }
        if (tag.contains("LabelScale"))
        {
            this.labelScale = clampScale(tag.getFloat("LabelScale"));
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }
        if (tag.contains("HoverBackground"))
        {
            this.hoverBackground = tag.getInt("HoverBackground");
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(1, tag.getInt("BorderThickness"));
        }
        if (tag.contains("Radius"))
        {
            this.radius = clamp(tag.getInt("Radius"), 0, 32);
        }
        if (tag.contains("Padding"))
        {
            this.padding = clamp(tag.getInt("Padding"), 0, 32);
        }
        if (tag.contains("Align"))
        {
            this.align = normalizeAlign(tag.getString("Align"));
        }
    }

    @DiscardMethod
    private static String normalizeAlign(String align)
    {
        if (align != null)
        {
            if ("center".equalsIgnoreCase(align))
            {
                return "center";
            }
            if ("right".equalsIgnoreCase(align))
            {
                return "right";
            }
        }

        return "left";
    }

    @DiscardMethod
    private static double clampPulseSpeed(double speed)
    {
        return Double.isNaN(speed) || Double.isInfinite(speed) ? 1.0 : Math.max(0.1, Math.min(5.0, speed));
    }

    @DiscardMethod
    private static float clampScale(float scale)
    {
        return Float.isNaN(scale) ? 1f : Math.max(0.5f, Math.min(3f, scale));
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
     * Client-side status dot element that draws the rounded background and
     * border, optional halo ring, animated pulse, dot and scaled label.
     */
    @Environment(EnvType.CLIENT)
    private static class StatusDotElement extends GuiElement
    {
        /** Label text drawn next to the dot. */
        public String label = "";
        /** Dot color, or {@code null} for the default. */
        public Integer dotColor = 0xff22c55e;
        /** Optional static halo color. */
        public Integer ringColor;
        /** Optional pulse color. */
        public Integer pulseColor;
        /** Whether the pulse ring is animated. */
        public boolean pulse = false;
        /** Pulse speed in pulses per second. */
        public double pulseSpeed = 1.0;
        /** Dot diameter in pixels. */
        public int dotSize = 8;
        /** Gap between dot and label in pixels. */
        public int gap = 6;
        /** Label text color. */
        public Integer labelColor = 0xffe2e8f0;
        /** Label text scale factor. */
        public float labelScale = 1.0f;
        /** Whether the label is drawn with a drop shadow. */
        public boolean textShadow = false;
        /** Optional background color. */
        public Integer background;
        /** Optional hover background color. */
        public Integer hoverBackground;
        /** Optional border color. */
        public Integer borderColor;
        /** Border thickness in pixels. */
        public int borderThickness = 1;
        /** Background and border corner radius in pixels. */
        public int radius = 6;
        /** Inner padding in pixels. */
        public int padding = 4;
        /** Horizontal content alignment. */
        public String align = "left";

        /**
         * Create a new status dot element for the given Minecraft client.
         *
         * @param mc Minecraft client instance
         */
        public StatusDotElement(MinecraftClient mc)
        {
            super(mc);
        }

        /**
         * Draw the background, border, halo ring, animated pulse ring, dot and
         * scaled label.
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
                int pad = clamp(this.padding, 0, 32);
                Integer bg = hovered && this.hoverBackground != null ? this.hoverBackground : this.background;

                if (bg != null)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(bg), corner);
                }

                if (this.borderColor != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(this.borderColor), border, corner);
                }

                int size = clamp(this.dotSize, 2, 32);
                String text = this.label == null ? "" : this.label;
                float scale = clampScale(this.labelScale);
                boolean hasLabel = !text.isEmpty() && this.font != null;
                int textWidth = hasLabel ? GuiDraw.textWidth(this.font, text) : 0;
                int scaledWidth = (int) Math.round(textWidth * scale);
                int spacing = hasLabel ? clamp(this.gap, 0, 64) : 0;
                int contentWidth = size + (hasLabel ? spacing + scaledWidth : 0);
                int innerLeft = this.area.x + pad;
                int innerRight = this.area.ex() - pad;
                int innerWidth = innerRight - innerLeft;
                int contentX;

                if ("center".equals(this.align))
                {
                    contentX = innerLeft + (innerWidth - contentWidth) / 2;
                }
                else if ("right".equals(this.align))
                {
                    contentX = innerRight - contentWidth;
                }
                else
                {
                    contentX = innerLeft;
                }

                int centerY = this.area.my();
                int dotX = contentX;
                int dotY = centerY - size / 2;
                double dotCX = dotX + size / 2.0;

                if (this.ringColor != null)
                {
                    int halo = size + 6;
                    int haloX = (int) Math.round(dotCX - halo / 2.0);
                    int haloY = centerY - halo / 2;

                    GuiUIUtils.fillRounded(draw, haloX, haloY, haloX + halo, haloY + halo,
                        normalizeColor(this.ringColor), Math.max(1, halo / 2));
                }

                if (this.pulse)
                {
                    double speed = clampPulseSpeed(this.pulseSpeed);
                    double seconds = System.currentTimeMillis() / 1000.0;
                    double phase = (seconds * speed) % 1.0;
                    Integer pulseBase = this.pulseColor != null ? this.pulseColor : this.dotColor;
                    int base = normalizeColor(pulseBase != null ? pulseBase : 0xff22c55e);
                    double radius = size / 2.0 + phase * Math.max(4.0, size * 0.9);
                    int alpha = (int) Math.round(((base >>> 24) & 0xff) * (1.0 - phase));
                    int color = (alpha << 24) | (base & 0xffffff);
                    int pulseSize = (int) Math.round(radius * 2.0);

                    if (pulseSize > 0)
                    {
                        int pulseX = (int) Math.round(dotCX - radius);
                        int pulseY = (int) Math.round(centerY - radius);

                        GuiUIUtils.fillRounded(draw, pulseX, pulseY, pulseX + pulseSize, pulseY + pulseSize,
                            color, Math.max(1, pulseSize / 2));
                    }
                }

                int dot = normalizeColor(this.dotColor != null ? this.dotColor : 0xff22c55e);

                GuiUIUtils.fillRounded(draw, dotX, dotY, dotX + size, dotY + size, dot, Math.max(1, size / 2));

                if (hasLabel)
                {
                    int textX = dotX + size + spacing;
                    int textArgb = normalizeColor(this.labelColor != null ? this.labelColor : 0xffe2e8f0);
                    int fontHeight = GuiDraw.fontHeight(this.font);

                    if (scale == 1f)
                    {
                        GuiDraw.drawString(this.font, text, textX, centerY - fontHeight / 2, textArgb, this.textShadow);
                    }
                    else
                    {
                        double textY = centerY - fontHeight * scale / 2.0;
                        MatrixStack matrices = draw.getMatrices();

                        matrices.push();
                        matrices.translate(textX, textY, 0);
                        matrices.scale(scale, scale, 1f);
                        draw.drawText(this.font, text, 0, 0, textArgb, this.textShadow);
                        matrices.pop();
                    }
                }
            }

            super.draw(context);
        }
    }
}
