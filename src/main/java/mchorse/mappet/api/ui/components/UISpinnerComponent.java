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
 * Loading spinner UI component.
 *
 * <p>This display-only component renders an animated circular loading spinner
 * inside its frame. It draws a full trail ring using {@link #trailColor} and a
 * rotating active arc of {@link #arcLength} degrees using {@link #color}. The
 * spinner fills the smaller dimension of its frame minus {@link #padding} and
 * the ring stroke uses {@link #thickness} pixels. Rotation is driven by the
 * system clock at {@link #speed} degrees per second in the direction selected
 * by {@link #clockwise}.</p>
 *
 * <p>An optional rounded background, hover background and border can be drawn
 * behind the spinner, and an optional {@link #label} is drawn centered inside
 * the spinner ring with configurable color, scale and shadow. The component
 * never takes user input and does not write any data to the handler script.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var spinner = ui.spinner().size(24).thickness(3).color(0xff38bdf8)
 *         .trailColor(0x3338bdf8).label("Loading...");
 *
 *     spinner.rxy(0.5, 0.5).wh(60, 60).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UISpinnerComponent extends UIComponent
{
    /** Thickness of the spinner ring stroke in pixels, clamped to {@code 1..24}. */
    public int thickness = 3;

    /** Color of the rotating active arc in ARGB format, or {@code null} for the default sky blue. */
    public Integer color = 0xff38bdf8;

    /** Color of the full trail ring in ARGB format, or {@code null} for the default translucent sky blue. */
    public Integer trailColor = 0x3338bdf8;

    /** Optional active arc color while hovered in ARGB format, or {@code null} to fall back to {@link #color}. */
    public Integer hoverColor;

    /** Optional trail ring color while hovered in ARGB format, or {@code null} to fall back to {@link #trailColor}. */
    public Integer hoverTrailColor;

    /** Optional active arc color while disabled in ARGB format, or {@code null} to fall back to {@link #color}. */
    public Integer disabledColor;

    /** Optional trail ring color while disabled in ARGB format, or {@code null} to fall back to {@link #trailColor}. */
    public Integer disabledTrailColor;

    /** Rotation speed in degrees per second, clamped to {@code 10..3600}. */
    public double speed = 360.0;

    /** Angular length of the active arc in degrees, clamped to {@code 30..360}. */
    public double arcLength = 270.0;

    /** Minimum number of steps used to draw the rings, clamped to {@code 8..180}. */
    public int segments = 48;

    /** Whether the active arc rotates clockwise on screen. */
    public boolean clockwise = true;

    /** Optional rounded background color in ARGB format. */
    public Integer background;

    /** Optional rounded background color while hovered in ARGB format, or {@code null} to fall back to {@link #background}. */
    public Integer hoverBackground;

    /** Optional rounded border color in ARGB format. */
    public Integer borderColor;

    /** Border thickness in pixels, clamped to at least {@code 1}. */
    public int borderThickness = 1;

    /** Corner radius of the background and border in pixels, clamped to {@code 0..32}. */
    public int radius = 8;

    /** Inner padding in pixels between the frame edges and the spinner, clamped to {@code 0..32}. */
    public int padding = 4;

    /** Optional label text drawn centered inside the spinner ring. */
    public String label = "";

    /** Label text color in ARGB format, or {@code null} for the default light color. */
    public Integer labelColor = 0xffe2e8f0;

    /** Scale factor applied to the label text, clamped to {@code 0.5..3.0}. */
    public float labelScale = 1.0f;

    /** Whether the label text is drawn with a drop shadow. */
    public boolean labelShadow = false;

    /**
     * Set the thickness of the spinner ring stroke in pixels. Values are
     * clamped to {@code 1..24}.
     *
     * <pre>{@code ui.spinner().thickness(4);}</pre>
     *
     * @param thickness ring stroke thickness in pixels, clamped to {@code 1..24}
     * @return this component
     */
    public UISpinnerComponent thickness(int thickness)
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
     * Set the color of the rotating active arc in ARGB ({@code 0xAARRGGBB})
     * format.
     *
     * <pre>{@code ui.spinner().color(0xff38bdf8);}</pre>
     *
     * @param color active arc ARGB color
     * @return this component
     */
    public UISpinnerComponent color(int color)
    {
        if (this.color == null || this.color != color)
        {
            this.change("Color");
            this.color = color;
        }

        return this;
    }

    /**
     * Set the color of the full trail ring in ARGB format.
     *
     * <pre>{@code ui.spinner().trailColor(0x3338bdf8);}</pre>
     *
     * @param color trail ring ARGB color
     * @return this component
     */
    public UISpinnerComponent trailColor(int color)
    {
        if (this.trailColor == null || this.trailColor != color)
        {
            this.change("TrailColor");
            this.trailColor = color;
        }

        return this;
    }

    /**
     * Set the active arc color used while hovered in ARGB format.
     *
     * <pre>{@code ui.spinner().hoverColor(0xff7dd3fc);}</pre>
     *
     * @param color hovered active arc ARGB color
     * @return this component
     */
    public UISpinnerComponent hoverColor(int color)
    {
        if (this.hoverColor == null || this.hoverColor != color)
        {
            this.change("HoverColor");
            this.hoverColor = color;
        }

        return this;
    }

    /**
     * Set the trail ring color used while hovered in ARGB format.
     *
     * <pre>{@code ui.spinner().hoverTrailColor(0x557dd3fc);}</pre>
     *
     * @param color hovered trail ring ARGB color
     * @return this component
     */
    public UISpinnerComponent hoverTrailColor(int color)
    {
        if (this.hoverTrailColor == null || this.hoverTrailColor != color)
        {
            this.change("HoverTrailColor");
            this.hoverTrailColor = color;
        }

        return this;
    }

    /**
     * Set the active arc color used while disabled in ARGB format.
     *
     * <pre>{@code ui.spinner().disabledColor(0xff64748b).enabled(false);}</pre>
     *
     * @param color disabled active arc ARGB color
     * @return this component
     */
    public UISpinnerComponent disabledColor(int color)
    {
        if (this.disabledColor == null || this.disabledColor != color)
        {
            this.change("DisabledColor");
            this.disabledColor = color;
        }

        return this;
    }

    /**
     * Set the trail ring color used while disabled in ARGB format.
     *
     * <pre>{@code ui.spinner().disabledTrailColor(0x3364748b).enabled(false);}</pre>
     *
     * @param color disabled trail ring ARGB color
     * @return this component
     */
    public UISpinnerComponent disabledTrailColor(int color)
    {
        if (this.disabledTrailColor == null || this.disabledTrailColor != color)
        {
            this.change("DisabledTrailColor");
            this.disabledTrailColor = color;
        }

        return this;
    }

    /**
     * Set the active arc and trail ring colors at once in ARGB format.
     *
     * <pre>{@code ui.spinner().colors(0xff38bdf8, 0x3338bdf8);}</pre>
     *
     * @param normal active arc ARGB color
     * @param trail trail ring ARGB color
     * @return this component
     */
    public UISpinnerComponent colors(int normal, int trail)
    {
        if (this.color == null || this.color != normal)
        {
            this.change("Color");
            this.color = normal;
        }
        if (this.trailColor == null || this.trailColor != trail)
        {
            this.change("TrailColor");
            this.trailColor = trail;
        }

        return this;
    }

    /**
     * Set the active arc color used while hovered. The trail ring keeps using
     * {@link #trailColor}.
     *
     * <pre>{@code ui.spinner().hoverColors(0xff7dd3fc);}</pre>
     *
     * @param color hovered active arc ARGB color
     * @return this component
     */
    public UISpinnerComponent hoverColors(int color)
    {
        return this.hoverColor(color);
    }

    /**
     * Set the hovered active arc and trail ring colors at once in ARGB format.
     *
     * <pre>{@code ui.spinner().hoverColors(0xff7dd3fc, 0x557dd3fc);}</pre>
     *
     * @param color hovered active arc ARGB color
     * @param trail hovered trail ring ARGB color
     * @return this component
     */
    public UISpinnerComponent hoverColors(int color, int trail)
    {
        if (this.hoverColor == null || this.hoverColor != color)
        {
            this.change("HoverColor");
            this.hoverColor = color;
        }
        if (this.hoverTrailColor == null || this.hoverTrailColor != trail)
        {
            this.change("HoverTrailColor");
            this.hoverTrailColor = trail;
        }

        return this;
    }

    /**
     * Set the disabled active arc and trail ring colors at once in ARGB
     * format.
     *
     * <pre>{@code ui.spinner().disabledColors(0xff64748b, 0x3364748b).enabled(false);}</pre>
     *
     * @param color disabled active arc ARGB color
     * @param trail disabled trail ring ARGB color
     * @return this component
     */
    public UISpinnerComponent disabledColors(int color, int trail)
    {
        if (this.disabledColor == null || this.disabledColor != color)
        {
            this.change("DisabledColor");
            this.disabledColor = color;
        }
        if (this.disabledTrailColor == null || this.disabledTrailColor != trail)
        {
            this.change("DisabledTrailColor");
            this.disabledTrailColor = trail;
        }

        return this;
    }

    /**
     * Set the rotation speed in degrees per second. Values are clamped to
     * {@code 10..3600}; non-finite values fall back to {@code 360.0}.
     *
     * <pre>{@code ui.spinner().speed(720);}</pre>
     *
     * @param speed rotation speed in degrees per second, clamped to {@code 10..3600}
     * @return this component
     */
    public UISpinnerComponent speed(double speed)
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
     * Set the angular length of the active arc in degrees. Values are clamped
     * to {@code 30..360}; non-finite values fall back to {@code 270.0}.
     *
     * <pre>{@code ui.spinner().arcLength(180);}</pre>
     *
     * @param degrees active arc length in degrees, clamped to {@code 30..360}
     * @return this component
     */
    public UISpinnerComponent arcLength(double degrees)
    {
        double value = clampArcLength(degrees);

        if (this.arcLength != value)
        {
            this.change("ArcLength");
            this.arcLength = value;
        }

        return this;
    }

    /**
     * Set the minimum number of segments used to draw the rings. Values are
     * clamped to {@code 8..180}.
     *
     * <pre>{@code ui.spinner().segments(64);}</pre>
     *
     * @param segments segment count, clamped to {@code 8..180}
     * @return this component
     */
    public UISpinnerComponent segments(int segments)
    {
        int value = clamp(segments, 8, 180);

        if (this.segments != value)
        {
            this.change("Segments");
            this.segments = value;
        }

        return this;
    }

    /**
     * Set the rotation direction of the active arc on screen.
     *
     * <pre>{@code ui.spinner().clockwise(false);}</pre>
     *
     * @param clockwise {@code true} to rotate clockwise, {@code false} for counterclockwise
     * @return this component
     */
    public UISpinnerComponent clockwise(boolean clockwise)
    {
        if (this.clockwise != clockwise)
        {
            this.change("Clockwise");
            this.clockwise = clockwise;
        }

        return this;
    }

    /**
     * Set the rounded background color of the component in ARGB format.
     *
     * <pre>{@code ui.spinner().background(0xcc0f172a);}</pre>
     *
     * @param color background ARGB color
     * @return this component
     */
    public UISpinnerComponent background(int color)
    {
        if (this.background == null || this.background != color)
        {
            this.change("Background");
            this.background = color;
        }

        return this;
    }

    /**
     * Set the rounded background color used while hovered in ARGB format.
     *
     * <pre>{@code ui.spinner().background(0xcc0f172a).hoverBackground(0xcc1e293b);}</pre>
     *
     * @param color hover background ARGB color
     * @return this component
     */
    public UISpinnerComponent hoverBackground(int color)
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
     * <pre>{@code ui.spinner().borderColor(0xff1e293b);}</pre>
     *
     * @param color border ARGB color
     * @return this component
     */
    public UISpinnerComponent borderColor(int color)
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
     * <pre>{@code ui.spinner().borderColor(0xff1e293b).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels, at least {@code 1}
     * @return this component
     */
    public UISpinnerComponent borderThickness(int thickness)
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
     * <pre>{@code ui.spinner().background(0xcc0f172a).radius(12);}</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component
     */
    public UISpinnerComponent radius(int radius)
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
     * Set the inner padding in pixels between the frame edges and the spinner.
     * Values are clamped to {@code 0..32}.
     *
     * <pre>{@code ui.spinner().padding(6);}</pre>
     *
     * @param padding inner padding in pixels, clamped to {@code 0..32}
     * @return this component
     */
    public UISpinnerComponent padding(int padding)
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
     * Set the optional label text drawn centered inside the spinner ring.
     * Passing {@code null} clears the label.
     *
     * <pre>{@code ui.spinner().label("Loading...");}</pre>
     *
     * @param label label text, or {@code null} to clear it
     * @return this component
     */
    public UISpinnerComponent label(String label)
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
     * Set the label text color in ARGB ({@code 0xAARRGGBB}) format.
     *
     * <pre>{@code ui.spinner().label("Loading...").labelColor(0xffe2e8f0);}</pre>
     *
     * @param color label text ARGB color
     * @return this component
     */
    public UISpinnerComponent labelColor(int color)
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
     * <pre>{@code ui.spinner().label("Loading...").labelScale(1.25);}</pre>
     *
     * @param scale label scale factor, clamped to {@code 0.5..3.0}
     * @return this component
     */
    public UISpinnerComponent labelScale(float scale)
    {
        float value = clampScale(scale);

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
     * <pre>{@code ui.spinner().label("Loading...").labelShadow(true);}</pre>
     *
     * @param shadow {@code true} to draw a shadow, {@code false} for flat text
     * @return this component
     */
    public UISpinnerComponent labelShadow(boolean shadow)
    {
        if (this.labelShadow != shadow)
        {
            this.change("LabelShadow");
            this.labelShadow = shadow;
        }

        return this;
    }

    /**
     * Create the client-side spinner element for the given Minecraft client
     * and UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var spinner = ui.spinner().thickness(3).label("Loading...");
     *
     *     spinner.rxy(0.5, 0.5).wh(60, 60).anchor(0.5);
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
        SpinnerElement element = new SpinnerElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side spinner element
     * by re-applying all of this component's fields to it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var spinner = ui.spinner().id("loading");
     *
     *     spinner.rxy(0.5, 0.5).wh(60, 60).anchor(0.5);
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

        if (element instanceof SpinnerElement spinner)
        {
            this.applyTo(spinner);
        }
    }

    /**
     * Copy this component's spinner colors, animation and layout fields onto
     * the given client-side spinner element.
     *
     * @param element spinner element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(SpinnerElement element)
    {
        element.thickness = clamp(this.thickness, 1, 24);
        element.color = this.color;
        element.trailColor = this.trailColor;
        element.hoverColor = this.hoverColor;
        element.hoverTrailColor = this.hoverTrailColor;
        element.disabledColor = this.disabledColor;
        element.disabledTrailColor = this.disabledTrailColor;
        element.speed = clampSpeed(this.speed);
        element.arcLength = clampArcLength(this.arcLength);
        element.segments = clamp(this.segments, 8, 180);
        element.clockwise = this.clockwise;
        element.background = this.background;
        element.hoverBackground = this.hoverBackground;
        element.borderColor = this.borderColor;
        element.borderThickness = Math.max(1, this.borderThickness);
        element.radius = clamp(this.radius, 0, 32);
        element.padding = clamp(this.padding, 0, 32);
        element.label = TextUtils.processColoredText(this.label == null ? "" : this.label);
        element.labelColor = this.labelColor;
        element.labelScale = clampScale(this.labelScale);
        element.labelShadow = this.labelShadow;
    }

    /**
     * Serialize this spinner component, including its colors, animation
     * settings, layout options and label, into the given NBT compound.
     * Optional color keys are written only when their field is not
     * {@code null}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var spinner = mappet.createUI(c, "handler").spinner().label("Loading...");
     *     var tag = mappet.createCompound();
     *
     *     spinner.serializeNBT(tag.getNbtCompound());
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

        tag.putInt("Thickness", clamp(this.thickness, 1, 24));

        if (this.color != null)
        {
            tag.putInt("Color", this.color);
        }
        if (this.trailColor != null)
        {
            tag.putInt("TrailColor", this.trailColor);
        }
        if (this.hoverColor != null)
        {
            tag.putInt("HoverColor", this.hoverColor);
        }
        if (this.hoverTrailColor != null)
        {
            tag.putInt("HoverTrailColor", this.hoverTrailColor);
        }
        if (this.disabledColor != null)
        {
            tag.putInt("DisabledColor", this.disabledColor);
        }
        if (this.disabledTrailColor != null)
        {
            tag.putInt("DisabledTrailColor", this.disabledTrailColor);
        }

        tag.putDouble("Speed", clampSpeed(this.speed));
        tag.putDouble("ArcLength", clampArcLength(this.arcLength));
        tag.putInt("Segments", clamp(this.segments, 8, 180));
        tag.putBoolean("Clockwise", this.clockwise);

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
        tag.putString("Label", this.label == null ? "" : this.label);

        if (this.labelColor != null)
        {
            tag.putInt("LabelColor", this.labelColor);
        }

        tag.putFloat("LabelScale", clampScale(this.labelScale));
        tag.putBoolean("LabelShadow", this.labelShadow);
    }

    /**
     * Restore this spinner component's fields from the given NBT compound.
     * Only keys that are present in the compound are applied, which allows
     * partial updates from the server to leave other fields untouched.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var spinner = mappet.createUI(c, "handler").spinner();
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("Thickness", 5);
     *     tag.setDouble("Speed", 720);
     *     tag.setInt("Color", 0xffa78bfa);
     *     spinner.deserializeNBT(tag.getNbtCompound());
     *     c.send("Speed: " + spinner.speed);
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

        if (tag.contains("Thickness"))
        {
            this.thickness = clamp(tag.getInt("Thickness"), 1, 24);
        }
        if (tag.contains("Color"))
        {
            this.color = tag.getInt("Color");
        }
        if (tag.contains("TrailColor"))
        {
            this.trailColor = tag.getInt("TrailColor");
        }
        if (tag.contains("HoverColor"))
        {
            this.hoverColor = tag.getInt("HoverColor");
        }
        if (tag.contains("HoverTrailColor"))
        {
            this.hoverTrailColor = tag.getInt("HoverTrailColor");
        }
        if (tag.contains("DisabledColor"))
        {
            this.disabledColor = tag.getInt("DisabledColor");
        }
        if (tag.contains("DisabledTrailColor"))
        {
            this.disabledTrailColor = tag.getInt("DisabledTrailColor");
        }
        if (tag.contains("Speed"))
        {
            this.speed = clampSpeed(tag.getDouble("Speed"));
        }
        if (tag.contains("ArcLength"))
        {
            this.arcLength = clampArcLength(tag.getDouble("ArcLength"));
        }
        if (tag.contains("Segments"))
        {
            this.segments = clamp(tag.getInt("Segments"), 8, 180);
        }
        if (tag.contains("Clockwise"))
        {
            this.clockwise = tag.getBoolean("Clockwise");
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
        if (tag.contains("Label"))
        {
            this.label = tag.getString("Label");
        }
        if (tag.contains("LabelColor"))
        {
            this.labelColor = tag.getInt("LabelColor");
        }
        if (tag.contains("LabelScale"))
        {
            this.labelScale = clampScale(tag.getFloat("LabelScale"));
        }
        if (tag.contains("LabelShadow"))
        {
            this.labelShadow = tag.getBoolean("LabelShadow");
        }
    }

    @DiscardMethod
    private static double clampSpeed(double speed)
    {
        return Double.isNaN(speed) || Double.isInfinite(speed) ? 360.0 : Math.max(10.0, Math.min(3600.0, speed));
    }

    @DiscardMethod
    private static double clampArcLength(double arcLength)
    {
        return Double.isNaN(arcLength) || Double.isInfinite(arcLength) ? 270.0 : Math.max(30.0, Math.min(360.0, arcLength));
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
     * Client-side spinner element that draws the rounded background and
     * border, the trail ring and rotating active arc, and the centered label.
     */
    @Environment(EnvType.CLIENT)
    private static class SpinnerElement extends GuiElement
    {
        /** Ring stroke thickness in pixels. */
        public int thickness = 3;
        /** Active arc color. */
        public Integer color = 0xff38bdf8;
        /** Trail ring color. */
        public Integer trailColor = 0x3338bdf8;
        /** Hovered active arc color. */
        public Integer hoverColor;
        /** Hovered trail ring color. */
        public Integer hoverTrailColor;
        /** Disabled active arc color. */
        public Integer disabledColor;
        /** Disabled trail ring color. */
        public Integer disabledTrailColor;
        /** Rotation speed in degrees per second. */
        public double speed = 360.0;
        /** Active arc length in degrees. */
        public double arcLength = 270.0;
        /** Minimum number of ring drawing steps. */
        public int segments = 48;
        /** Whether the active arc rotates clockwise on screen. */
        public boolean clockwise = true;
        /** Optional background color. */
        public Integer background;
        /** Optional hover background color. */
        public Integer hoverBackground;
        /** Optional border color. */
        public Integer borderColor;
        /** Border thickness in pixels. */
        public int borderThickness = 1;
        /** Background and border corner radius in pixels. */
        public int radius = 8;
        /** Inner padding in pixels. */
        public int padding = 4;
        /** Optional centered label text. */
        public String label = "";
        /** Label text color. */
        public Integer labelColor = 0xffe2e8f0;
        /** Label text scale factor. */
        public float labelScale = 1.0f;
        /** Whether the label is drawn with a drop shadow. */
        public boolean labelShadow = false;

        /**
         * Create a new spinner element for the given Minecraft client.
         *
         * @param mc Minecraft client instance
         */
        public SpinnerElement(MinecraftClient mc)
        {
            super(mc);
        }

        private void drawArc(DrawContext draw, double cx, double cy, double radius, int thickness, int color,
            double startDegrees, double sweepDegrees, int steps)
        {
            int count = Math.max(1, steps);
            double step = sweepDegrees >= 360.0 ? 360.0 / count : (count > 1 ? sweepDegrees / (count - 1) : 0.0);

            for (int i = 0; i < count; i++)
            {
                double angle = Math.toRadians(startDegrees + i * step);
                int x = (int) Math.round(cx + Math.cos(angle) * radius - thickness / 2.0);
                int y = (int) Math.round(cy - Math.sin(angle) * radius - thickness / 2.0);

                draw.fill(x, y, x + thickness, y + thickness, color);
            }
        }

        /**
         * Draw the background, spinner trail and active arc, centered label
         * and border.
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

                double cx = this.area.x + this.area.w / 2.0;
                double cy = this.area.y + this.area.h / 2.0;
                double outer = Math.min(this.area.w, this.area.h) / 2.0 - pad;

                if (outer > 0)
                {
                    int stroke = clamp(this.thickness, 1, 24);
                    int maxStroke = (int) Math.ceil(outer * 2.0);

                    if (stroke > maxStroke)
                    {
                        stroke = Math.max(1, maxStroke);
                    }

                    double radius = outer - stroke / 2.0;

                    if (radius > 0)
                    {
                        Integer activeBase = this.color != null ? this.color : 0xff38bdf8;
                        Integer activeState = GuiUIUtils.stateColor(activeBase, this.hoverColor,
                            this.disabledColor, disabled, hovered);
                        int active = normalizeColor(activeState != null ? activeState : 0xff38bdf8);
                        Integer trailBase = this.trailColor != null ? this.trailColor : 0x3338bdf8;
                        Integer trailState;

                        if (disabled)
                        {
                            trailState = this.disabledTrailColor != null ? this.disabledTrailColor : trailBase;
                        }
                        else
                        {
                            trailState = hovered && this.hoverTrailColor != null ? this.hoverTrailColor : trailBase;
                        }

                        int trail = normalizeColor(trailState != null ? trailState : 0x3338bdf8);
                        double speed = clampSpeed(this.speed);
                        double sweep = clampArcLength(this.arcLength);
                        double seconds = System.currentTimeMillis() / 1000.0;
                        double rotation = (seconds * speed * (this.clockwise ? -1.0 : 1.0)) % 360.0;
                        int fullSteps = Math.max(clamp(this.segments, 8, 180),
                            (int) Math.ceil(2.0 * Math.PI * radius / Math.max(1.0, stroke * 0.5)));

                        fullSteps = Math.min(720, Math.max(8, fullSteps));

                        int arcSteps = Math.max(2, (int) Math.ceil(fullSteps * sweep / 360.0));

                        this.drawArc(draw, cx, cy, radius, stroke, trail, 0.0, 360.0, fullSteps);
                        this.drawArc(draw, cx, cy, radius, stroke, active, rotation, sweep, arcSteps);
                    }
                }

                String text = this.label == null ? "" : this.label;

                if (!text.isEmpty() && this.font != null)
                {
                    float scale = clampScale(this.labelScale);
                    int textWidth = GuiDraw.textWidth(this.font, text);
                    int fontHeight = GuiDraw.fontHeight(this.font);
                    int textArgb = normalizeColor(this.labelColor != null ? this.labelColor : 0xffe2e8f0);

                    if (scale == 1f)
                    {
                        GuiDraw.drawString(this.font, text, (int) Math.round(cx - textWidth / 2.0),
                            (int) Math.round(cy - fontHeight / 2.0), textArgb, this.labelShadow);
                    }
                    else
                    {
                        double textX = cx - textWidth * scale / 2.0;
                        double textY = cy - fontHeight * scale / 2.0;
                        MatrixStack matrices = draw.getMatrices();

                        matrices.push();
                        matrices.translate(textX, textY, 0);
                        matrices.scale(scale, scale, 1f);
                        draw.drawText(this.font, text, 0, 0, textArgb, this.labelShadow);
                        matrices.pop();
                    }
                }

                if (this.borderColor != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(this.borderColor), border, corner);
                }
            }

            super.draw(context);
        }
    }
}
