package mchorse.mappet.api.ui.components;

import com.mojang.blaze3d.systems.RenderSystem;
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
import net.minecraft.util.Identifier;

import java.util.Locale;

/**
 * Avatar UI component.
 *
 * <p>This component is a display-only avatar badge. It draws a rounded (or
 * circular, depending on {@link #radius}) background plate, optionally a
 * texture fitted inside the frame, or centered initials derived from
 * {@link #name} (or taken verbatim from {@link #initials}). An optional status
 * dot can be shown at the bottom-right corner using one of the built-in status
 * names ({@code "online"}, {@code "away"}, {@code "busy"}, {@code "offline"}),
 * a hex color string, or an explicit color set through
 * {@link #statusColor(int)}.</p>
 *
 * <p>When the texture cannot be drawn (empty or invalid identifier) the
 * component falls back to initials: the first letters of the first two words
 * of {@link #name} when it contains multiple words, otherwise the first two
 * letters of the name, or {@code "?"} when no name is available. With
 * {@link #keepAspect} enabled the texture is drawn as a centered square that
 * covers the frame and is clipped to the frame rectangle; when disabled it is
 * stretched to fill the frame. The status dot can pulse by animating its
 * alpha with {@link #statusPulse}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var avatar = ui.avatar("Tommy_Whinston").status("online").statusPulse(true);
 *
 *     avatar.wh(36, 36).rxy(0.5, 0.5).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UIAvatarComponent extends UIComponent
{
    /**
     * Resource location of the texture drawn inside the avatar, for example
     * {@code "minecraft:textures/block/stone.png"}. Empty draws initials
     * instead.
     */
    public String texture = "";

    /**
     * Display name of the avatar owner. Used to derive initials when
     * {@link #initials} is empty.
     */
    public String name = "";

    /**
     * Explicit initials displayed when no texture is drawn. When empty, the
     * initials are derived from {@link #name}.
     */
    public String initials = "";

    /** Background plate color in ARGB format. */
    public int background = 0xff334155;

    /** Optional background plate color used while the cursor hovers over the component. */
    public Integer hoverBackground = null;

    /** Optional background plate color used while the component is disabled. */
    public Integer disabledBackground = null;

    /** Color of the initials text in ARGB format. */
    public int textColor = 0xffffffff;

    /** Optional border color drawn around the avatar in ARGB format. */
    public Integer borderColor = null;

    /** Optional border color used while the cursor hovers over the component. */
    public Integer hoverBorderColor = null;

    /** Optional border color used while the component is disabled. */
    public Integer disabledBorderColor = null;

    /**
     * Thickness of the border drawn around the avatar in pixels. Values below
     * {@code 1} are clamped to {@code 1}; the default is {@code 1}.
     */
    public int borderThickness = 1;

    /**
     * Corner radius of the avatar background and border in pixels. Clamped to
     * {@code 0..999}; values greater than or equal to half of the smaller
     * frame dimension produce a circle (or pill for non-square frames). The
     * default is {@code 999}.
     */
    public int radius = 999;

    /**
     * Text shown after the avatar is drawn to indicate status, for example
     * {@code "online"}, {@code "away"}, {@code "busy"}, {@code "offline"} or a
     * hex color. An empty string hides the status dot.
     */
    public String status = "";

    /**
     * Optional explicit status dot color in ARGB format. When set, it
     * overrides the color resolved from {@link #status}.
     */
    public Integer statusColor = null;

    /**
     * Diameter of the status dot in pixels. Clamped to {@code 4..24}; the
     * default is {@code 10}.
     */
    public int statusSize = 10;

    /** Color of the ring drawn around the status dot in ARGB format. */
    public int statusBorderColor = 0xff0f172a;

    /**
     * Thickness of the ring drawn around the status dot in pixels. Values
     * below {@code 1} are clamped to {@code 1}; the default is {@code 2}.
     */
    public int statusBorderThickness = 2;

    /** Whether the status dot alpha-pulses over time. Disabled by default. */
    public boolean statusPulse = false;

    /**
     * Scale factor applied to the initials text. Clamped to {@code 0.5..4.0};
     * the default is {@code 1.0}.
     */
    public double textScale = 1.0;

    /** Whether the initials text is drawn with a drop shadow. */
    public boolean textShadow = false;

    /**
     * Whether the texture is drawn as a centered square covering the frame
     * (and clipped to it) instead of being stretched to the frame dimensions.
     * Enabled by default.
     */
    public boolean keepAspect = true;

    /**
     * Create a new empty avatar component with default dark slate background
     * and circular shape.
     *
     * <pre>{@code
     * var avatar = ui.avatar().name("Steve").status("online");
     * }</pre>
     */
    public UIAvatarComponent()
    {
        super();
    }

    /**
     * Set the texture resource location drawn inside the avatar and mark the
     * {@code "Texture"} property as changed. Passing {@code null} clears the
     * texture so initials are drawn instead.
     *
     * <pre>{@code
     * ui.avatar("Steve").texture("minecraft:textures/block/stone.png");
     * }</pre>
     *
     * @param texture texture identifier, or {@code null} to clear it
     * @return this component for chaining
     */
    public UIAvatarComponent texture(String texture)
    {
        String value = texture == null ? "" : texture;

        if (!this.texture.equals(value))
        {
            this.change("Texture");
            this.texture = value;
        }

        return this;
    }

    /**
     * Set the display name of the avatar owner and mark the {@code "Name"}
     * property as changed. The name is used to derive initials when no explicit
     * {@link #initials} are set. Passing {@code null} clears the name.
     *
     * <pre>{@code
     * ui.avatar().name("Tommy_Whinston");
     * }</pre>
     *
     * @param name avatar owner name, or {@code null} to clear it
     * @return this component for chaining
     */
    public UIAvatarComponent name(String name)
    {
        String value = name == null ? "" : name;

        if (!this.name.equals(value))
        {
            this.change("Name");
            this.name = value;
        }

        return this;
    }

    /**
     * Set explicit initials drawn when no texture is present and mark the
     * {@code "Initials"} property as changed. Passing {@code null} or an empty
     * string falls back to initials derived from {@link #name}.
     *
     * <pre>{@code
     * ui.avatar("Steve").initials("ST");
     * }</pre>
     *
     * @param initials explicit initials, or {@code null} to clear them
     * @return this component for chaining
     */
    public UIAvatarComponent initials(String initials)
    {
        String value = initials == null ? "" : initials;

        if (!this.initials.equals(value))
        {
            this.change("Initials");
            this.initials = value;
        }

        return this;
    }

    /**
     * Set the background plate color in ARGB format and mark the
     * {@code "Background"} property as changed when it differs.
     *
     * <pre>{@code
     * ui.avatar("Steve").background(0xff334155);
     * }</pre>
     *
     * @param color ARGB background plate color
     * @return this component for chaining
     */
    public UIAvatarComponent background(int color)
    {
        if (this.background != color)
        {
            this.change("Background");
            this.background = color;
        }

        return this;
    }

    /**
     * Set the background plate color used while the cursor hovers over the
     * component and mark the {@code "HoverBackground"} property as changed.
     * When not set, the normal background is used.
     *
     * <pre>{@code
     * ui.avatar("Steve").background(0xff334155).hoverBackground(0xff475569);
     * }</pre>
     *
     * @param color ARGB hover background plate color
     * @return this component for chaining
     */
    public UIAvatarComponent hoverBackground(int color)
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
     * mark the {@code "DisabledBackground"} property as changed. When not set,
     * the normal background is used.
     *
     * <pre>{@code
     * ui.avatar("Steve").background(0xff334155).disabledBackground(0xff1e293b);
     * }</pre>
     *
     * @param color ARGB disabled background plate color
     * @return this component for chaining
     */
    public UIAvatarComponent disabledBackground(int color)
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
     * ui.avatar("Steve").backgrounds(0xff334155, 0xff475569, 0xff1e293b);
     * }</pre>
     *
     * @param normal normal background plate color in ARGB format
     * @param hover hover background plate color in ARGB format
     * @param disabled disabled background plate color in ARGB format
     * @return this component for chaining
     */
    public UIAvatarComponent backgrounds(int normal, int hover, int disabled)
    {
        boolean changed = false;

        if (this.background != normal)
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
     * Set the initials text color in ARGB format and mark the
     * {@code "TextColor"} property as changed when it differs.
     *
     * <pre>{@code
     * ui.avatar("Steve").textColor(0xffffffff);
     * }</pre>
     *
     * @param color ARGB initials text color
     * @return this component for chaining
     */
    public UIAvatarComponent textColor(int color)
    {
        if (this.textColor != color)
        {
            this.change("TextColor");
            this.textColor = color;
        }

        return this;
    }

    /**
     * Set the border color drawn around the avatar in ARGB format and mark the
     * {@code "BorderColor"} property as changed. When not set, no border is
     * drawn.
     *
     * <pre>{@code
     * ui.avatar("Steve").borderColor(0xff38bdf8).borderThickness(2);
     * }</pre>
     *
     * @param color ARGB border color
     * @return this component for chaining
     */
    public UIAvatarComponent borderColor(int color)
    {
        if (this.borderColor == null || this.borderColor != color)
        {
            this.change("BorderColor");
            this.borderColor = color;
        }

        return this;
    }

    /**
     * Set the border color used while the cursor hovers over the avatar and
     * mark the {@code "HoverBorderColor"} property as changed. When not set,
     * the normal border color is used.
     *
     * <pre>{@code
     * ui.avatar("Steve").borderColor(0xff334155).hoverBorderColor(0xff38bdf8);
     * }</pre>
     *
     * @param color ARGB hover border color
     * @return this component for chaining
     */
    public UIAvatarComponent hoverBorderColor(int color)
    {
        if (this.hoverBorderColor == null || this.hoverBorderColor != color)
        {
            this.change("HoverBorderColor");
            this.hoverBorderColor = color;
        }

        return this;
    }

    /**
     * Set the border color used while the avatar is disabled and mark the
     * {@code "DisabledBorderColor"} property as changed. When not set, the
     * normal border color is used.
     *
     * <pre>{@code
     * ui.avatar("Steve").borderColor(0xff334155).disabledBorderColor(0xff1e293b);
     * }</pre>
     *
     * @param color ARGB disabled border color
     * @return this component for chaining
     */
    public UIAvatarComponent disabledBorderColor(int color)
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
     * ui.avatar("Steve").borderColors(0xff334155, 0xff38bdf8, 0xff1e293b);
     * }</pre>
     *
     * @param normal normal border color in ARGB format
     * @param hover hover border color in ARGB format
     * @param disabled disabled border color in ARGB format
     * @return this component for chaining
     */
    public UIAvatarComponent borderColors(int normal, int hover, int disabled)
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
     * Set the border thickness of the avatar in pixels and mark the
     * {@code "BorderThickness"} property as changed. Values below {@code 1}
     * are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.avatar("Steve").borderColor(0xff38bdf8).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels, clamped to at least 1
     * @return this component for chaining
     */
    public UIAvatarComponent borderThickness(int thickness)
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
     * Set the corner radius of the avatar background and border in pixels and
     * mark the {@code "Radius"} property as changed. Values are clamped to
     * {@code 0..999}; values greater than or equal to half of the smaller
     * frame dimension produce a circle or pill shape.
     *
     * <pre>{@code
     * ui.avatar("Steve").radius(8);
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..999}
     * @return this component for chaining
     */
    public UIAvatarComponent radius(int radius)
    {
        int value = clamp(radius, 0, 999);

        if (this.radius != value)
        {
            this.change("Radius");
            this.radius = value;
        }

        return this;
    }

    /**
     * Set the status shown at the bottom-right corner of the avatar and mark
     * the {@code "Status"} property as changed. Recognized status names are
     * {@code "online"} (green), {@code "away"} (yellow), {@code "busy"} (red)
     * and {@code "offline"} (gray); any other non-empty value is parsed as a
     * hex color and falls back to gray when invalid. An empty string hides the
     * status dot.
     *
     * <pre>{@code
     * ui.avatar("Steve").status("online");
     * }</pre>
     *
     * @param status status name, hex color string, or empty to hide the dot
     * @return this component for chaining
     */
    public UIAvatarComponent status(String status)
    {
        String value = status == null ? "" : status;

        if (!this.status.equals(value))
        {
            this.change("Status");
            this.status = value;
        }

        return this;
    }

    /**
     * Set an explicit status dot color in ARGB format that overrides the color
     * resolved from {@link #status}, and mark the {@code "StatusColor"}
     * property as changed.
     *
     * <pre>{@code
     * ui.avatar("Steve").status("online").statusColor(0xffa855f7);
     * }</pre>
     *
     * @param color ARGB status dot color
     * @return this component for chaining
     */
    public UIAvatarComponent statusColor(int color)
    {
        if (this.statusColor == null || this.statusColor != color)
        {
            this.change("StatusColor");
            this.statusColor = color;
        }

        return this;
    }

    /**
     * Set the diameter of the status dot in pixels and mark the
     * {@code "StatusSize"} property as changed. Values are clamped to
     * {@code 4..24}; the default is {@code 10}.
     *
     * <pre>{@code
     * ui.avatar("Steve").status("online").statusSize(12);
     * }</pre>
     *
     * @param size status dot diameter in pixels, clamped to {@code 4..24}
     * @return this component for chaining
     */
    public UIAvatarComponent statusSize(int size)
    {
        int value = clamp(size, 4, 24);

        if (this.statusSize != value)
        {
            this.change("StatusSize");
            this.statusSize = value;
        }

        return this;
    }

    /**
     * Set the color of the ring drawn around the status dot in ARGB format and
     * mark the {@code "StatusBorderColor"} property as changed.
     *
     * <pre>{@code
     * ui.avatar("Steve").status("online").statusBorderColor(0xff0f172a);
     * }</pre>
     *
     * @param color ARGB status dot ring color
     * @return this component for chaining
     */
    public UIAvatarComponent statusBorderColor(int color)
    {
        if (this.statusBorderColor != color)
        {
            this.change("StatusBorderColor");
            this.statusBorderColor = color;
        }

        return this;
    }

    /**
     * Set the thickness of the ring drawn around the status dot in pixels and
     * mark the {@code "StatusBorderThickness"} property as changed. Values
     * below {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.avatar("Steve").status("online").statusBorderThickness(2);
     * }</pre>
     *
     * @param thickness status dot ring thickness in pixels, clamped to at least 1
     * @return this component for chaining
     */
    public UIAvatarComponent statusBorderThickness(int thickness)
    {
        int value = Math.max(1, thickness);

        if (this.statusBorderThickness != value)
        {
            this.change("StatusBorderThickness");
            this.statusBorderThickness = value;
        }

        return this;
    }

    /**
     * Enable or disable the alpha pulse animation of the status dot and mark
     * the {@code "StatusPulse"} property as changed. Disabled by default.
     *
     * <pre>{@code
     * ui.avatar("Steve").status("online").statusPulse(true);
     * }</pre>
     *
     * @param pulse true to pulse the status dot alpha over time
     * @return this component for chaining
     */
    public UIAvatarComponent statusPulse(boolean pulse)
    {
        if (this.statusPulse != pulse)
        {
            this.change("StatusPulse");
            this.statusPulse = pulse;
        }

        return this;
    }

    /**
     * Set the scale factor of the initials text and mark the
     * {@code "TextScale"} property as changed. Values are clamped to
     * {@code 0.5..4.0}; the default is {@code 1.0}. A NaN value falls back to
     * {@code 1.0}.
     *
     * <pre>{@code
     * ui.avatar("Steve").textScale(1.25);
     * }</pre>
     *
     * @param scale initials text scale, clamped to {@code 0.5..4.0}
     * @return this component for chaining
     */
    public UIAvatarComponent textScale(double scale)
    {
        double value = Double.isNaN(scale) ? 1.0 : clamp(scale, 0.5, 4.0);

        if (this.textScale != value)
        {
            this.change("TextScale");
            this.textScale = value;
        }

        return this;
    }

    /**
     * Enable or disable the drop shadow behind initials text and mark the
     * {@code "TextShadow"} property as changed. Disabled by default.
     *
     * <pre>{@code
     * ui.avatar("Steve").textShadow(true);
     * }</pre>
     *
     * @param shadow true to draw initials with a shadow, false for flat text
     * @return this component for chaining
     */
    public UIAvatarComponent textShadow(boolean shadow)
    {
        if (this.textShadow != shadow)
        {
            this.change("TextShadow");
            this.textShadow = shadow;
        }

        return this;
    }

    /**
     * Enable or disable keeping the texture square and centered when drawing
     * it inside the avatar frame, and mark the {@code "KeepAspect"} property
     * as changed. When enabled, the texture is drawn as a centered square that
     * covers the frame and is clipped to it; when disabled it is stretched to
     * fill the frame. Enabled by default.
     *
     * <pre>{@code
     * ui.avatar("Steve", "minecraft:textures/block/stone.png").keepAspect(false);
     * }</pre>
     *
     * @param keepAspect true to preserve the square aspect ratio, false to stretch
     * @return this component for chaining
     */
    public UIAvatarComponent keepAspect(boolean keepAspect)
    {
        if (this.keepAspect != keepAspect)
        {
            this.change("KeepAspect");
            this.keepAspect = keepAspect;
        }

        return this;
    }

    /**
     * Create the underlying client-side avatar GUI element for the given
     * Minecraft client and UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var avatar = ui.avatar("Tommy_Whinston").status("online");
     *
     *     avatar.wh(36, 36).rxy(0.5, 0.5).anchor(0.5);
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
        AvatarElement element = new AvatarElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side avatar element.
     * When the element is an avatar element all style, texture and status
     * fields are re-applied from this component; all other properties are
     * delegated to the base component implementation.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var avatar = ui.avatar("Steve").status("online").id("avatar");
     *
     *     avatar.wh(36, 36).rxy(0.5, 0.5).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "avatar")
     *     {
     *         context.get("avatar").status("busy");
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

        if (element instanceof AvatarElement avatar)
        {
            this.applyTo(avatar);
        }
    }

    /**
     * Copy this component's avatar settings onto the given client-side avatar
     * element, clamping numeric values to their valid ranges.
     *
     * @param element avatar element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(AvatarElement element)
    {
        element.texture = this.texture == null ? "" : this.texture;
        element.name = this.name == null ? "" : this.name;
        element.initials = this.initials == null ? "" : this.initials;
        element.background = this.background;
        element.hoverBackground = this.hoverBackground;
        element.disabledBackground = this.disabledBackground;
        element.textColor = this.textColor;
        element.borderColor = this.borderColor;
        element.hoverBorderColor = this.hoverBorderColor;
        element.disabledBorderColor = this.disabledBorderColor;
        element.borderThickness = Math.max(1, this.borderThickness);
        element.radius = clamp(this.radius, 0, 999);
        element.status = this.status == null ? "" : this.status;
        element.statusColor = this.statusColor;
        element.statusSize = clamp(this.statusSize, 4, 24);
        element.statusBorderColor = this.statusBorderColor;
        element.statusBorderThickness = Math.max(1, this.statusBorderThickness);
        element.statusPulse = this.statusPulse;
        element.textScale = Double.isNaN(this.textScale) ? 1.0 : clamp(this.textScale, 0.5, 4.0);
        element.textShadow = this.textShadow;
        element.keepAspect = this.keepAspect;
    }

    /**
     * Serialize this component and its avatar settings into the given NBT
     * compound. Always written keys are {@code Texture}, {@code Name},
     * {@code Initials}, {@code Background}, {@code TextColor},
     * {@code BorderThickness}, {@code Radius}, {@code Status},
     * {@code StatusSize}, {@code StatusBorderColor},
     * {@code StatusBorderThickness}, {@code StatusPulse}, {@code TextScale},
     * {@code TextShadow} and {@code KeepAspect}. Optional color keys are
     * written only when their fields are not {@code null}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var avatar = ui.avatar("Steve").status("online").initials("ST");
     *     var tag = mappet.createCompound();
     *
     *     avatar.serializeNBT(tag.getNbtCompound());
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

        tag.putString("Texture", this.texture == null ? "" : this.texture);
        tag.putString("Name", this.name == null ? "" : this.name);
        tag.putString("Initials", this.initials == null ? "" : this.initials);
        tag.putInt("Background", this.background);
        tag.putInt("TextColor", this.textColor);
        tag.putInt("BorderThickness", Math.max(1, this.borderThickness));
        tag.putInt("Radius", clamp(this.radius, 0, 999));
        tag.putString("Status", this.status == null ? "" : this.status);
        tag.putInt("StatusSize", clamp(this.statusSize, 4, 24));
        tag.putInt("StatusBorderColor", this.statusBorderColor);
        tag.putInt("StatusBorderThickness", Math.max(1, this.statusBorderThickness));
        tag.putBoolean("StatusPulse", this.statusPulse);
        tag.putDouble("TextScale", Double.isNaN(this.textScale) ? 1.0 : clamp(this.textScale, 0.5, 4.0));
        tag.putBoolean("TextShadow", this.textShadow);
        tag.putBoolean("KeepAspect", this.keepAspect);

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
        if (this.statusColor != null)
        {
            tag.putInt("StatusColor", this.statusColor);
        }
    }

    /**
     * Load this component's avatar settings from the given NBT compound. Only
     * keys present in the compound are applied, which allows partial updates
     * to leave other fields untouched. Numeric settings are clamped to their
     * valid ranges.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var avatar = mappet.createUI(c, "handler").avatar().id("avatar");
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Name", "Alex");
     *     tag.setString("Status", "online");
     *     avatar.deserializeNBT(tag.getNbtCompound());
     *     c.send("Name: " + avatar.name);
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

        if (tag.contains("Texture"))
        {
            this.texture = tag.getString("Texture");
        }
        if (tag.contains("Name"))
        {
            this.name = tag.getString("Name");
        }
        if (tag.contains("Initials"))
        {
            this.initials = tag.getString("Initials");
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
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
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
            this.radius = clamp(tag.getInt("Radius"), 0, 999);
        }
        if (tag.contains("Status"))
        {
            this.status = tag.getString("Status");
        }
        if (tag.contains("StatusColor"))
        {
            this.statusColor = tag.getInt("StatusColor");
        }
        if (tag.contains("StatusSize"))
        {
            this.statusSize = clamp(tag.getInt("StatusSize"), 4, 24);
        }
        if (tag.contains("StatusBorderColor"))
        {
            this.statusBorderColor = tag.getInt("StatusBorderColor");
        }
        if (tag.contains("StatusBorderThickness"))
        {
            this.statusBorderThickness = Math.max(1, tag.getInt("StatusBorderThickness"));
        }
        if (tag.contains("StatusPulse"))
        {
            this.statusPulse = tag.getBoolean("StatusPulse");
        }
        if (tag.contains("TextScale"))
        {
            double scale = tag.getDouble("TextScale");

            this.textScale = Double.isNaN(scale) ? 1.0 : clamp(scale, 0.5, 4.0);
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("KeepAspect"))
        {
            this.keepAspect = tag.getBoolean("KeepAspect");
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
     * Compute the initials displayed by an avatar. Explicit initials are used
     * verbatim; otherwise the first letters of the first two words of the name
     * are used, or the first two letters of a single-word name. When neither
     * is available, {@code "?"} is returned.
     *
     * @param explicit explicit initials, may be null or empty
     * @param name avatar owner name, may be null or empty
     * @return initials text to display
     */
    @DiscardMethod
    private static String deriveInitials(String explicit, String name)
    {
        if (explicit != null && !explicit.trim().isEmpty())
        {
            return explicit.trim();
        }

        String source = name == null ? "" : name.trim();

        if (source.isEmpty())
        {
            return "?";
        }

        String[] words = source.split("\\s+");

        if (words.length >= 2)
        {
            return (firstLetter(words[0]) + firstLetter(words[1])).toUpperCase(Locale.ROOT);
        }

        String word = words[0];
        int codePoints = Math.min(2, word.codePointCount(0, word.length()));
        int end = word.offsetByCodePoints(0, codePoints);

        return word.substring(0, end).toUpperCase(Locale.ROOT);
    }

    /**
     * Extract the first character of a word as a string, uppercased.
     *
     * @param word source word
     * @return uppercased first character, or an empty string
     */
    @DiscardMethod
    private static String firstLetter(String word)
    {
        if (word == null || word.isEmpty())
        {
            return "";
        }

        int codePoint = word.codePointAt(0);

        return new String(Character.toChars(Character.toUpperCase(codePoint)));
    }

    /**
     * Try to parse a hex color string such as {@code "#38bdf8"},
     * {@code "0xff38bdf8"} or {@code "ff38bdf8"}.
     *
     * @param value hex color string
     * @return normalized ARGB color, or {@code 0} when the string is not a valid hex color
     */
    @DiscardMethod
    private static int parseStatusHex(String value)
    {
        String hex = value == null ? "" : value.trim();

        if (hex.startsWith("#"))
        {
            hex = hex.substring(1);
        }
        else if (hex.startsWith("0x") || hex.startsWith("0X"))
        {
            hex = hex.substring(2);
        }

        if (hex.isEmpty() || hex.length() > 8)
        {
            return 0;
        }

        try
        {
            long parsed = Long.parseLong(hex, 16);

            return normalizeColor((int) parsed);
        }
        catch (NumberFormatException e)
        {
            return 0;
        }
    }

    /**
     * Client-side avatar GUI element that renders the rounded background
     * plate, optional texture or derived initials, border and status dot.
     */
    @Environment(EnvType.CLIENT)
    private static class AvatarElement extends GuiElement
    {
        /** Texture resource location drawn inside the avatar. */
        public String texture = "";
        /** Display name of the avatar owner. */
        public String name = "";
        /** Explicit initials displayed when no texture is drawn. */
        public String initials = "";
        /** Background plate color in ARGB format. */
        public int background = 0xff334155;
        /** Optional hover background plate color in ARGB format. */
        public Integer hoverBackground;
        /** Optional disabled background plate color in ARGB format. */
        public Integer disabledBackground;
        /** Color of the initials text in ARGB format. */
        public int textColor = 0xffffffff;
        /** Optional border color in ARGB format. */
        public Integer borderColor;
        /** Optional hover border color in ARGB format. */
        public Integer hoverBorderColor;
        /** Optional disabled border color in ARGB format. */
        public Integer disabledBorderColor;
        /** Border thickness in pixels. */
        public int borderThickness = 1;
        /** Corner radius of the avatar in pixels. */
        public int radius = 999;
        /** Status shown at the bottom-right corner. */
        public String status = "";
        /** Optional explicit status dot color in ARGB format. */
        public Integer statusColor;
        /** Diameter of the status dot in pixels. */
        public int statusSize = 10;
        /** Color of the ring around the status dot in ARGB format. */
        public int statusBorderColor = 0xff0f172a;
        /** Thickness of the ring around the status dot in pixels. */
        public int statusBorderThickness = 2;
        /** Whether the status dot alpha pulses over time. */
        public boolean statusPulse = false;
        /** Scale factor of the initials text. */
        public double textScale = 1.0;
        /** Whether initials text is drawn with a drop shadow. */
        public boolean textShadow = false;
        /** Whether the texture keeps its square aspect ratio while covering the frame. */
        public boolean keepAspect = true;

        /**
         * Create a new avatar element.
         *
         * <pre>{@code
         * AvatarElement avatar = new AvatarElement(mc);
         * }</pre>
         *
         * @param mc Minecraft client instance
         */
        public AvatarElement(MinecraftClient mc)
        {
            super(mc);
        }

        /**
         * Draw the optional background plate, texture or initials, border and
         * status dot.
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
                int avatarRadius = clamp(this.radius, 0, 999);
                int outlineThickness = Math.max(1, this.borderThickness);
                Integer bg = GuiUIUtils.stateColor(this.background, this.hoverBackground, this.disabledBackground,
                    disabled, hovered);

                if (bg != null)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(bg), avatarRadius);
                }

                if (!this.drawTexture(draw, context))
                {
                    this.drawInitials(draw);
                }

                Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor, this.disabledBorderColor,
                    disabled, hovered);

                if (border != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(border), outlineThickness, avatarRadius);
                }

                this.drawStatus(draw);
            }

            super.draw(context);
        }

        /**
         * Draw the configured texture inside the avatar frame, clipped to the
         * frame rectangle. When keeping aspect, the texture is drawn as a
         * centered square covering the frame; otherwise it is stretched to the
         * frame.
         *
         * @param draw draw context to paint with
         * @param context GUI context used for scissor calculations
         * @return true when a texture was drawn, false to fall back to initials
         */
        private boolean drawTexture(DrawContext draw, GuiContext context)
        {
            if (this.texture == null || this.texture.trim().isEmpty())
            {
                return false;
            }

            Identifier id = Identifier.tryParse(this.texture.trim());

            if (id == null)
            {
                return false;
            }

            int dstX = this.area.x;
            int dstY = this.area.y;
            int dstW = this.area.w;
            int dstH = this.area.h;

            if (this.keepAspect)
            {
                int side = Math.max(this.area.w, this.area.h);

                dstX = this.area.x + (this.area.w - side) / 2;
                dstY = this.area.y + (this.area.h - side) / 2;
                dstW = side;
                dstH = side;
            }

            if (dstW <= 0 || dstH <= 0)
            {
                return false;
            }

            GuiDraw.scissor(this.area.x, this.area.y, this.area.w, this.area.h, context);

            try
            {
                RenderSystem.enableBlend();
                RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

                try
                {
                    int textureSize = 64;

                    draw.drawTexture(id, dstX, dstY, dstW, dstH, 0f, 0f, textureSize, textureSize,
                        textureSize, textureSize);
                }
                finally
                {
                    RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
                }
            }
            finally
            {
                GuiDraw.unscissor(context);
            }

            return true;
        }

        /**
         * Draw the centered initials text when no texture is rendered.
         *
         * @param draw draw context to paint with
         */
        private void drawInitials(DrawContext draw)
        {
            TextRenderer font = this.font != null ? this.font : (this.mc != null ? this.mc.textRenderer : null);

            if (font == null)
            {
                return;
            }

            String text = deriveInitials(this.initials, this.name);

            if (text.isEmpty())
            {
                return;
            }

            float scale = Double.isNaN(this.textScale) ? 1f : (float) clamp(this.textScale, 0.5, 4.0);
            int color = normalizeColor(this.textColor);
            float textWidth = GuiDraw.textWidth(font, text) * scale;
            float textHeight = GuiDraw.fontHeight(font) * scale;
            float x = this.area.x + (this.area.w - textWidth) / 2f;
            float y = this.area.y + (this.area.h - textHeight) / 2f;

            if (Math.abs(scale - 1f) < 0.001f)
            {
                GuiDraw.drawString(font, text, Math.round(x), Math.round(y), color, this.textShadow);
            }
            else
            {
                MatrixStack matrices = draw.getMatrices();

                matrices.push();
                matrices.translate(x, y, 0f);
                matrices.scale(scale, scale, 1f);
                draw.drawText(font, text, 0, 0, color, this.textShadow);
                matrices.pop();
            }
        }

        /**
         * Draw the status dot and its ring at the bottom-right corner of the
         * avatar when {@link #status} is not empty.
         *
         * @param draw draw context to paint with
         */
        private void drawStatus(DrawContext draw)
        {
            if (this.status == null || this.status.trim().isEmpty())
            {
                return;
            }

            int size = clamp(this.statusSize, 4, 24);
            int borderThickness = Math.max(1, this.statusBorderThickness);
            int outer = size + borderThickness * 2;
            int centerX = this.area.ex() - outer / 2 - 1;
            int centerY = this.area.ey() - outer / 2 - 1;
            int color = this.resolveStatusColor();
            int ringX = centerX - outer / 2;
            int ringY = centerY - outer / 2;

            GuiUIUtils.fillRounded(draw, ringX, ringY, ringX + outer, ringY + outer,
                normalizeColor(this.statusBorderColor), outer / 2);

            if (this.statusPulse)
            {
                double phase = (System.currentTimeMillis() % 1200L) / 1200.0;
                double factor = 0.45 + 0.55 * (0.5 + 0.5 * Math.sin(phase * Math.PI * 2.0));
                int alpha = (color >>> 24) & 0xff;
                alpha = clamp((int) Math.round(alpha * factor), 0, 255);
                color = (alpha << 24) | (color & 0x00ffffff);
            }

            int dotX = centerX - size / 2;
            int dotY = centerY - size / 2;

            GuiUIUtils.fillRounded(draw, dotX, dotY, dotX + size, dotY + size, color, size / 2);
        }

        /**
         * Resolve the status dot color from {@link #statusColor} or from the
         * {@link #status} string (known status names, hex colors, or a gray
         * fallback).
         *
         * @return normalized ARGB status dot color
         */
        private int resolveStatusColor()
        {
            if (this.statusColor != null)
            {
                return normalizeColor(this.statusColor);
            }

            String value = this.status == null ? "" : this.status.trim();

            if (value.isEmpty())
            {
                return 0xff64748b;
            }

            String lower = value.toLowerCase(Locale.ROOT);

            if ("online".equals(lower))
            {
                return 0xff22c55e;
            }
            if ("away".equals(lower))
            {
                return 0xfff59e0b;
            }
            if ("busy".equals(lower))
            {
                return 0xffef4444;
            }
            if ("offline".equals(lower))
            {
                return 0xff64748b;
            }

            int parsed = parseStatusHex(value);

            return parsed != 0 ? parsed : 0xff64748b;
        }
    }
}
