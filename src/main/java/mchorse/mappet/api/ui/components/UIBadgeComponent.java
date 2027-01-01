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
import net.minecraft.nbt.NbtCompound;

/**
 * Badge/tag UI component.
 *
 * <p>This component is a compact display-only label with an optional colored
 * background, border, icon and padding. It is useful for status tags such as
 * {@code "ADMIN"}, {@code "NEW"} or {@code "PvP"} and does not send any data to
 * the handler script.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var badge = ui.badge("ADMIN").background(0xccaa3333).padding(4);
 *
 *     badge.icon("gear").iconColor(0xffffff).iconSize(10).borderColor(0xffffdd88);
 *     badge.rxy(0.5, 0.5).wh(90, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UIBadgeComponent extends UIComponent
{
    /** Text displayed inside the badge. */
    public String label = "";
    /** Normal label color as an RGB hex integer. */
    public int labelColor = 0xffffff;
    /** Optional background color in ARGB format. */
    public Integer background;
    /** Optional background color on hover in ARGB format. */
    public Integer hoverBackground;
    /** Optional border color in ARGB format. */
    public Integer borderColor;
    /** Border thickness in pixels. */
    public int borderThickness = 1;
    /** Horizontal padding between badge content and its border in pixels. */
    public int padding = 4;
    /** Optional icon ID drawn before the label. */
    public String icon = "";
    /** Icon color as an RGB hex integer. */
    public Integer iconColor;
    /** Icon size in pixels. */
    public int iconSize = 12;
    /** Whether the label is drawn with a text shadow. */
    public boolean textShadow = true;
    /** Corner radius of the badge background and border in pixels, {@code 0} draws sharp corners. */
    public int radius = 0;

    /**
     * Set the text displayed inside the badge.
     *
     * <pre>{@code ui.badge("NEW").label("UPDATED");}</pre>
     *
     * @param label badge text
     * @return this component
     */
    public UIBadgeComponent label(String label)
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
     * Set the label text color as an RGB hex integer.
     *
     * <pre>{@code ui.badge("NEW").color(0xffffdd88);}</pre>
     *
     * @param color label RGB color
     * @return this component
     */
    public UIBadgeComponent color(int color)
    {
        if (this.labelColor != color)
        {
            this.change("LabelColor");
            this.labelColor = color;
        }

        return this;
    }

    /**
     * Set the badge background color in ARGB ({@code 0xAARRGGBB}) format.
     *
     * <pre>{@code ui.badge("NEW").background(0xccaa3333);}</pre>
     *
     * @param color background ARGB color
     * @return this component
     */
    public UIBadgeComponent background(int color)
    {
        if (this.background == null || this.background != color)
        {
            this.change("Background");
            this.background = color;
        }

        return this;
    }

    /**
     * Set the badge background color while the cursor hovers over it in ARGB
     * format.
     *
     * <pre>{@code ui.badge("NEW").background(0xccaa3333).hoverBackground(0xccdd4444);}</pre>
     *
     * @param color hover background ARGB color
     * @return this component
     */
    public UIBadgeComponent hoverBackground(int color)
    {
        if (this.hoverBackground == null || this.hoverBackground != color)
        {
            this.change("HoverBackground");
            this.hoverBackground = color;
        }

        return this;
    }

    /**
     * Set the badge border color in ARGB ({@code 0xAARRGGBB}) format.
     *
     * <pre>{@code ui.badge("NEW").background(0xccaa3333).borderColor(0xffffdd88);}</pre>
     *
     * @param color border ARGB color
     * @return this component
     */
    public UIBadgeComponent borderColor(int color)
    {
        if (this.borderColor == null || this.borderColor != color)
        {
            this.change("BorderColor");
            this.borderColor = color;
        }

        return this;
    }

    /**
     * Set the badge border thickness in pixels. Values below {@code 1} are
     * clamped to {@code 1}.
     *
     * <pre>{@code ui.badge("NEW").borderColor(0xffffdd88).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIBadgeComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the horizontal padding in pixels between the badge content and its
     * border. Negative values are clamped to {@code 0}.
     *
     * <pre>{@code ui.badge("NEW").background(0xccaa3333).padding(6);}</pre>
     *
     * @param padding padding in pixels
     * @return this component
     */
    public UIBadgeComponent padding(int padding)
    {
        this.change("Padding");
        this.padding = Math.max(0, padding);

        return this;
    }

    /**
     * Set an icon ID drawn before the label from McLib's icon registry.
     *
     * <pre>{@code ui.badge("ADMIN").icon("gear");}</pre>
     *
     * @param icon icon ID from McLib's icon registry
     * @return this component
     */
    public UIBadgeComponent icon(String icon)
    {
        String value = icon == null ? "" : icon;

        if (!this.icon.equals(value))
        {
            this.change("Icon");
            this.icon = value;
        }

        return this;
    }

    /**
     * Set the icon color as an RGB hex integer.
     *
     * <pre>{@code ui.badge("ADMIN").icon("gear").iconColor(0xffdd88);}</pre>
     *
     * @param color icon RGB color
     * @return this component
     */
    public UIBadgeComponent iconColor(int color)
    {
        this.change("IconColor");
        this.iconColor = color;

        return this;
    }

    /**
     * Set the icon size in pixels. Values are clamped to {@code 4..32}.
     *
     * <pre>{@code ui.badge("ADMIN").icon("gear").iconSize(10);}</pre>
     *
     * @param size icon size in pixels
     * @return this component
     */
    public UIBadgeComponent iconSize(int size)
    {
        this.change("IconSize");
        this.iconSize = Math.max(4, Math.min(32, size));

        return this;
    }

    /**
     * Set whether the badge label is drawn with a text shadow.
     *
     * <pre>{@code ui.badge("NEW").shadow(false);}</pre>
     *
     * @param shadow {@code true} to draw a shadow, {@code false} for flat text
     * @return this component
     */
    public UIBadgeComponent shadow(boolean shadow)
    {
        this.change("TextShadow");
        this.textShadow = shadow;

        return this;
    }

    /**
     * Set the corner radius of the badge background and border in pixels.
     * Values are clamped to {@code 0..32}; {@code 0} draws sharp corners.
     *
     * <pre>{@code ui.badge("NEW").background(0xccaa3333).borderColor(0xffffdd88).radius(6);}</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UIBadgeComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Create the client-side badge element for the given Minecraft client and
     * UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var badge = ui.badge("NEW").background(0xccaa3333).padding(4);
     *
     *     badge.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        BadgeElement badge = new BadgeElement(mc);

        this.applyTo(badge);

        return this.apply(badge, context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof BadgeElement badge)
        {
            this.applyTo(badge);
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(BadgeElement badge)
    {
        badge.label = TextUtils.processColoredText(this.label == null ? "" : this.label);
        badge.labelColor = this.labelColor;
        badge.background = this.background;
        badge.hoverBackground = this.hoverBackground;
        badge.borderColor = this.borderColor;
        badge.borderThickness = Math.max(1, this.borderThickness);
        badge.padding = Math.max(0, this.padding);
        badge.icon = this.icon == null ? "" : this.icon;
        badge.iconColor = this.iconColor;
        badge.iconSize = Math.max(4, Math.min(32, this.iconSize));
        badge.textShadow = this.textShadow;
        badge.radius = Math.max(0, Math.min(32, this.radius));
    }

    /**
     * Serialize this badge component's text and style into the given NBT
     * compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var badge = mappet.createUI(c, "handler").badge("NEW").background(0xccaa3333);
     *     var tag = mappet.createCompound();
     *
     *     badge.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putString("Label", this.label == null ? "" : this.label);
        tag.putInt("LabelColor", this.labelColor);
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
        tag.putInt("Padding", this.padding);
        if (this.icon != null && !this.icon.isEmpty())
        {
            tag.putString("Icon", this.icon);
        }
        if (this.iconColor != null)
        {
            tag.putInt("IconColor", this.iconColor);
        }
        tag.putInt("IconSize", this.iconSize);
        tag.putBoolean("TextShadow", this.textShadow);
        tag.putInt("Radius", this.radius);
    }

    /**
     * Restore this badge component's text and style from the given NBT
     * compound when those keys are present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var badge = mappet.createUI(c, "handler").badge("NEW");
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Label", "UPDATED");
     *     tag.setInt("Background", 0xccaa3333);
     *     badge.deserializeNBT(tag.getNbtCompound());
     * }
     * }</pre>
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
        if (tag.contains("LabelColor"))
        {
            this.labelColor = tag.getInt("LabelColor");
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
        if (tag.contains("Padding"))
        {
            this.padding = Math.max(0, tag.getInt("Padding"));
        }
        if (tag.contains("Icon"))
        {
            this.icon = tag.getString("Icon");
        }
        if (tag.contains("IconColor"))
        {
            this.iconColor = tag.getInt("IconColor");
        }
        if (tag.contains("IconSize"))
        {
            this.iconSize = Math.max(4, Math.min(32, tag.getInt("IconSize")));
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
        }
    }

    @Environment(EnvType.CLIENT)
    private static class BadgeElement extends GuiElement
    {
        public String label = "";
        public int labelColor = 0xffffff;
        public Integer background;
        public Integer hoverBackground;
        public Integer borderColor;
        public int borderThickness = 1;
        public int padding = 4;
        public String icon = "";
        public Integer iconColor;
        public int iconSize = 12;
        public boolean textShadow = true;
        /** Corner radius of the badge background and border in pixels. */
        public int radius;

        public BadgeElement(MinecraftClient mc)
        {
            super(mc);
        }

        @Override
        public void draw(GuiContext context)
        {
            if (context.drawContext != null && this.area.w > 0 && this.area.h > 0)
            {
                boolean hovered = this.isEnabled() && this.area.isInside(context);
                Integer bg = hovered && this.hoverBackground != null ? this.hoverBackground : this.background;

                if (bg != null)
                {
                    GuiUIUtils.fillRounded(context.drawContext, this.area.x, this.area.y, this.area.ex(),
                        this.area.ey(), bg, this.radius);
                }

                if (this.borderColor != null)
                {
                    GuiUIUtils.drawRoundedOutline(context.drawContext, this.area.x, this.area.y,
                        this.area.ex(), this.area.ey(), this.borderColor, Math.max(1, this.borderThickness), this.radius);
                }

                String text = this.label == null ? "" : this.label;
                int textWidth = GuiDraw.textWidth(this.font, text);
                boolean hasIcon = this.icon != null && !this.icon.isEmpty();
                int size = hasIcon ? Math.max(4, this.iconSize) : 0;
                int gap = hasIcon && !text.isEmpty() ? 4 : 0;
                int contentWidth = size + gap + textWidth;
                int startX = this.area.x + Math.max(this.padding, (this.area.w - contentWidth) / 2);
                int centerY = this.area.my();

                if (hasIcon)
                {
                    int color = this.iconColor != null ? this.iconColor : this.labelColor;

                    GuiUIUtils.drawIcon(context, this.icon, startX + size / 2, centerY, size, color);
                    startX += size + gap;
                }

                if (!text.isEmpty())
                {
                    int y = centerY - GuiDraw.fontHeight(this.font) / 2;

                    GuiDraw.drawString(this.font, text, startX, y, this.labelColor, this.textShadow);
                }
            }

            super.draw(context);
        }
    }
}
