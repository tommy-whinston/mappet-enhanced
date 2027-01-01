package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.ITextColoring;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Label UI component.
 *
 * <p>This component allows you to input one line of text. You can use MinecraftClient's
 * formatting using "[" symbol instead of section field.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#label(String)} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI().background();
 *        var label = ui.label("Welcome, [l" + c.getSubject().getName() + "[r!");
 *
 *        label.rxy(0.5, 0.5).wh(100, 20).anchor(0.5);
 *        label.color(0x00ee22).background(0x88000000).labelAnchor(0.5);
 *
 *        c.getSubject().openUI(ui);
 *    }
 * }</pre>
 *
 * <p>Labels also support optional hover and disabled text colors and explicit
 * text shadow control inherited from {@link UILabelBaseComponent}:</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI().background();
 *     var label = ui.label("Status: Online").id("status");
 *
 *     label.color(0xffffff).hoverColor(0xffff00).disabledColor(0x777777).shadow(false);
 *     label.background(0x88000000).labelAnchor(0.5);
 *     label.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UILabelComponent extends UILabelBaseComponent
{
    public Integer background;

    /**
     * Optional text background color used while the mouse cursor hovers over
     * this component. When {@code null}, the normal background is used.
     */
    public Integer hoverBackground;

    /**
     * Optional text background color used while this component is disabled.
     * When {@code null}, the normal background is used.
     */
    public Integer disabledBackground;

    public float anchorX;
    public float anchorY;

    /**
     * Horizontal inner padding in pixels applied before the label text (and
     * optional icon) is laid out and anchored inside the component frame.
     */
    public int paddingX;

    /**
     * Vertical inner padding in pixels applied before the label text (and
     * optional icon) is laid out and anchored inside the component frame.
     */
    public int paddingY;

    /** Optional border color drawn around the component frame. */
    public Integer borderColor;

    /** Optional border color used while the mouse cursor hovers over this component. */
    public Integer hoverBorderColor;

    /** Optional border color used while this component is disabled. */
    public Integer disabledBorderColor;

    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /** Corner radius of the label background and border in pixels, {@code 0} draws sharp corners. */
    public int radius = 0;

    /** Optional McLib icon ID drawn next to the label text. */
    public String icon = "";

    /** Icon position: either {@code "left"} or {@code "right"}. */
    public String iconPosition = "left";

    /** Optional normal icon color (RGB or ARGB hex). */
    public Integer iconColor;

    /** Optional icon color on hover (RGB or ARGB hex). */
    public Integer hoverIconColor;

    /** Optional icon color when disabled (RGB or ARGB hex). */
    public Integer disabledIconColor;

    /** Icon size in pixels. */
    public int iconSize = 16;

    /** Gap in pixels between the icon and the label text. */
    public int iconGap = 2;

    public UILabelComponent()
    {}

    /**
     * Change background color of this label component by providing hex ARGB.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Add a half transparent black background
     *    uiContext.get("label").background(0x88000000);
     * }</pre>
     */
    public UILabelComponent background(int background)
    {
        this.change("Background");

        this.background = background;

        return this;
    }

    /**
     * Set the text background color used while the mouse cursor hovers over
     * this label. When not set, the normal background color is used.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Hover me");
     *
     *     label.background(0x88000000).hoverBackground(0x883366cc);
     *     label.rxy(0.5, 0.5).wh(120, 20).anchor(0.5).labelAnchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param background ARGB background color
     * @return this component
     */
    public UILabelComponent hoverBackground(int background)
    {
        this.change("HoverBackground");

        this.hoverBackground = background;

        return this;
    }

    /**
     * Set the text background color used while this label is disabled through
     * {@link #enabled(boolean)} with {@code false}. When not set, the normal
     * background color is used.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var label = ui.label("Disabled").enabled(false);
     *
     *     label.background(0x88000000).disabledBackground(0x88333333);
     *     label.rxy(0.5, 0.5).wh(120, 20).anchor(0.5).labelAnchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param background ARGB background color
     * @return this component
     */
    public UILabelComponent disabledBackground(int background)
    {
        this.change("DisabledBackground");

        this.disabledBackground = background;

        return this;
    }

    /**
     * Set inner padding in pixels applied on all four sides before the label
     * text (and optional icon) is laid out and anchored.
     *
     * <pre>{@code
     * ui.label("Padded").padding(4).labelAnchor(0.5);}</pre>
     *
     * @param padding padding in pixels on all sides
     * @return this component
     */
    public UILabelComponent padding(int padding)
    {
        return this.padding(padding, padding);
    }

    /**
     * Set horizontal and vertical inner padding in pixels before the label
     * text (and optional icon) is laid out and anchored.
     *
     * <pre>{@code
     * ui.label("Padded").padding(8, 2).labelAnchor(0.5);}</pre>
     *
     * @param horizontal horizontal padding in pixels
     * @param vertical vertical padding in pixels
     * @return this component
     */
    public UILabelComponent padding(int horizontal, int vertical)
    {
        this.change("PaddingX", "PaddingY");

        this.paddingX = Math.max(0, horizontal);
        this.paddingY = Math.max(0, vertical);

        return this;
    }

    /**
     * Set the color of the border drawn around the component frame.
     *
     * <pre>{@code
     * ui.label("Framed").borderColor(0xffffffff).borderThickness(2);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UILabelComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the border color used while the mouse cursor hovers over this label.
     *
     * <pre>{@code
     * ui.label("Hover").borderColor(0xff555555).hoverBorderColor(0xffffffff);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UILabelComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");

        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color used while this label is disabled.
     *
     * <pre>{@code
     * ui.label("Disabled").enabled(false).borderColor(0xff555555).disabledBorderColor(0xff333333);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UILabelComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");

        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once.
     *
     * <pre>{@code
     * ui.label("Framed").borderColors(0xff555555, 0xffffffff, 0xff333333);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UILabelComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");

        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the thickness of the border drawn around this label in pixels.
     * Values below {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.label("Framed").borderColor(0xffffffff).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UILabelComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius of the label background and border in pixels.
     * Values are clamped to {@code 0..32}; {@code 0} draws sharp corners.
     *
     * <pre>{@code ui.label("Status").background(0x88000000).radius(6);}</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UILabelComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set an icon ID from McLib's icon registry to draw next to the label
     * text. Passing {@code null} or an empty string removes the icon.
     *
     * <pre>{@code
     * ui.label("Settings").icon("gear").iconColor(0xffffcc00);}</pre>
     *
     * @param icon icon ID from McLib's icon registry
     * @return this component
     */
    public UILabelComponent icon(String icon)
    {
        this.change("Icon");

        this.icon = icon == null ? "" : icon;

        return this;
    }

    /**
     * Set the icon position relative to the label text. Supported values are
     * {@code "left"} and {@code "right"}; other values fall back to
     * {@code "left"}.
     *
     * <pre>{@code
     * ui.label("Next").icon("move_right").iconPosition("right");}</pre>
     *
     * @param position icon position, {@code "left"} or {@code "right"}
     * @return this component
     */
    public UILabelComponent iconPosition(String position)
    {
        this.change("IconPosition");

        this.iconPosition = "right".equalsIgnoreCase(position) ? "right" : "left";

        return this;
    }

    /**
     * Set normal, hover and disabled icon colors as RGB or ARGB hex integers.
     *
     * <pre>{@code
     * ui.label("Settings").icon("gear").iconColors(0xffffff, 0xffcc00, 0x777777);}</pre>
     *
     * @param normal normal icon color
     * @param hover hover icon color
     * @param disabled disabled icon color
     * @return this component
     */
    public UILabelComponent iconColors(int normal, int hover, int disabled)
    {
        this.change("IconColor", "HoverIconColor", "DisabledIconColor");

        this.iconColor = normal;
        this.hoverIconColor = hover;
        this.disabledIconColor = disabled;

        return this;
    }

    /**
     * Set the icon color used in the normal state.
     *
     * <pre>{@code
     * ui.label("Settings").icon("gear").iconColor(0xffffcc00);}</pre>
     *
     * @param color RGB or ARGB icon color
     * @return this component
     */
    public UILabelComponent iconColor(int color)
    {
        this.change("IconColor");

        this.iconColor = color;

        return this;
    }

    /**
     * Set the icon color used while the mouse cursor hovers over this label.
     *
     * <pre>{@code
     * ui.label("Settings").icon("gear").hoverIconColor(0xffffffff);}</pre>
     *
     * @param color RGB or ARGB icon color
     * @return this component
     */
    public UILabelComponent hoverIconColor(int color)
    {
        this.change("HoverIconColor");

        this.hoverIconColor = color;

        return this;
    }

    /**
     * Set the icon color used while this label is disabled.
     *
     * <pre>{@code
     * ui.label("Settings").icon("gear").disabledIconColor(0xff777777);}</pre>
     *
     * @param color RGB or ARGB icon color
     * @return this component
     */
    public UILabelComponent disabledIconColor(int color)
    {
        this.change("DisabledIconColor");

        this.disabledIconColor = color;

        return this;
    }

    /**
     * Set the icon size in pixels. Values are clamped to {@code 4..64}.
     *
     * <pre>{@code
     * ui.label("Settings").icon("gear").iconSize(12);}</pre>
     *
     * @param size icon size in pixels
     * @return this component
     */
    public UILabelComponent iconSize(int size)
    {
        this.change("IconSize");

        this.iconSize = Math.max(4, Math.min(64, size));

        return this;
    }

    /**
     * Set the gap in pixels between the label icon and the label text.
     *
     * <pre>{@code
     * ui.label("Settings").icon("gear").iconGap(6);}</pre>
     *
     * @param gap gap in pixels, clamped to at least 0
     * @return this component
     */
    public UILabelComponent iconGap(int gap)
    {
        this.change("IconGap");

        this.iconGap = Math.max(0, gap);

        return this;
    }

    /**
     * Change text's anchor point which determines where text will be rendered
     * relative to component's frame both vertically and horizontally.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Position the label's text in the middle of its frame
     *    uiContext.get("label").labelAnchor(0.5);
     * }</pre>
     */
    public UILabelComponent labelAnchor(float anchor)
    {
        return this.labelAnchor(anchor, anchor);
    }

    /**
     * Change text's anchor point which determines where text will be rendered
     * relative to component's frame, with separate vertical and horizontal
     * anchors.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Position the label's text in the middle only vertically
     *    uiContext.get("label").labelAnchor(0, 0.5);
     * }</pre>
     */
    public UILabelComponent labelAnchor(float anchorX, float anchorY)
    {
        this.change("AnchorX", "AnchorY");

        this.anchorX = anchorX;
        this.anchorY = anchorY;

        return this;
    }

    /**
     * Creates the underlying McLib {@code GuiLabel} element for this component
     * on the client using the given Minecraft client and UI context. Applies
     * the label text, background color, text anchor, hover and disabled colors
     * and base component properties to the created element.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var label = ui.label("Hello, " + c.getSubject().getName() + "!");
     *
     *     label.rxy(0.5, 0.5).wh(120, 20).anchor(0.5).background(0x88000000).labelAnchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var label = ui.label("Hello, " + c.getPlayer().getName() + "!");
     *
     *     label.rxy(0.5, 0.5).wh(120, 20).anchor(0.5).background(0x88000000).labelAnchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        StyledLabel label = new StyledLabel(mc, IKey.str(this.getLabel()));

        this.applyTo(label);

        return this.apply(label, context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof StyledLabel label)
        {
            this.applyTo(label);
        }
    }

    /**
     * Internal helper that copies this component's label, background, border,
     * padding, icon, anchors and hover/disabled text colors onto the given
     * styled label element.
     *
     * @param label styled label element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(StyledLabel label)
    {
        label.label = IKey.str(this.getLabel());
        label.anchorX = this.anchorX;
        label.anchorY = this.anchorY;
        label.color = this.getTextColorValue();
        label.textShadow = this.getTextShadowValue();
        label.background = this.background;
        label.hoverBackground = this.hoverBackground;
        label.disabledBackground = this.disabledBackground;
        label.paddingX = Math.max(0, this.paddingX);
        label.paddingY = Math.max(0, this.paddingY);
        label.borderColor = this.borderColor;
        label.hoverBorderColor = this.hoverBorderColor;
        label.disabledBorderColor = this.disabledBorderColor;
        label.borderThickness = Math.max(1, this.borderThickness);
        label.radius = Math.max(0, Math.min(32, this.radius));
        label.icon = this.icon == null ? "" : this.icon;
        label.iconPosition = "right".equalsIgnoreCase(this.iconPosition) ? "right" : "left";
        label.iconColor = this.iconColor;
        label.hoverIconColor = this.hoverIconColor;
        label.disabledIconColor = this.disabledIconColor;
        label.iconSize = Math.max(4, Math.min(64, this.iconSize));
        label.iconGap = Math.max(0, this.iconGap);
        label.hoverColor = this.hoverColor;
        label.disabledColor = this.disabledColor;
    }

    /**
     * Serializes this label component's background color and text anchor
     * values into the given NBT compound, along with all base UI component
     * properties. Background is only written when it is set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var label = ui.label("Serialized label");
     *
     *     // Background and anchors are stored in the UI component's NBT data
     *     label.background(0x88000000).labelAnchor(0.5, 0.5);
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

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

        tag.putInt("PaddingX", this.paddingX);
        tag.putInt("PaddingY", this.paddingY);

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

        tag.putString("Icon", this.icon == null ? "" : this.icon);
        tag.putString("IconPosition", this.iconPosition);

        if (this.iconColor != null)
        {
            tag.putInt("IconColor", this.iconColor);
        }
        if (this.hoverIconColor != null)
        {
            tag.putInt("HoverIconColor", this.hoverIconColor);
        }
        if (this.disabledIconColor != null)
        {
            tag.putInt("DisabledIconColor", this.disabledIconColor);
        }

        tag.putInt("IconSize", this.iconSize);
        tag.putInt("IconGap", this.iconGap);

        tag.putFloat("AnchorX", this.anchorX);
        tag.putFloat("AnchorY", this.anchorY);
    }

    /**
     * Reads this label component's background color and text anchor values
     * from the given NBT compound, along with base UI component properties.
     * Missing keys leave the corresponding properties unchanged.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var label = ui.label("Updated label");
     *
     *     // Deserialized properties update the label when the UI is shown
     *     label.background(0x88000000).labelAnchor(0.25, 0.5);
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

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

        if (tag.contains("PaddingX"))
        {
            this.paddingX = Math.max(0, tag.getInt("PaddingX"));
        }
        if (tag.contains("PaddingY"))
        {
            this.paddingY = Math.max(0, tag.getInt("PaddingY"));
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
        if (tag.contains("Icon"))
        {
            this.icon = tag.getString("Icon");
        }
        if (tag.contains("IconPosition"))
        {
            this.iconPosition = tag.getString("IconPosition");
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
        if (tag.contains("IconSize"))
        {
            this.iconSize = Math.max(4, Math.min(64, tag.getInt("IconSize")));
        }
        if (tag.contains("IconGap"))
        {
            this.iconGap = Math.max(0, tag.getInt("IconGap"));
        }

        if (tag.contains("AnchorX"))
        {
            this.anchorX = tag.getFloat("AnchorX");
        }

        if (tag.contains("AnchorY"))
        {
            this.anchorY = tag.getFloat("AnchorY");
        }
    }

    /**
     * Internal label element that draws the label with custom padding, border,
     * state-aware background and optional icon while preserving the default
     * GuiLabel visual behavior.
     */
    private class StyledLabel extends GuiElement implements ITextColoring
    {
        public IKey label;
        public int color = 0xffffff;
        public boolean textShadow = true;
        public float anchorX;
        public float anchorY;
        public Integer background;
        public Integer hoverBackground;
        public Integer disabledBackground;
        public Integer hoverColor;
        public Integer disabledColor;
        public Integer borderColor;
        public Integer hoverBorderColor;
        public Integer disabledBorderColor;
        public int borderThickness = 1;
        /** Corner radius of the label background and border in pixels. */
        public int radius;
        public int paddingX;
        public int paddingY;
        public String icon = "";
        public String iconPosition = "left";
        public Integer iconColor;
        public Integer hoverIconColor;
        public Integer disabledIconColor;
        public int iconSize = 16;
        public int iconGap = 2;

        StyledLabel(MinecraftClient mc, IKey label)
        {
            super(mc);

            this.label = label;
        }

        /**
         * Sets the label text color and shadow flag used when drawing.
         *
         * <pre>{@code
         * label.setColor(0xffffff, true);
         * }</pre>
         *
         * @param color RGB text color
         * @param shadow whether to draw a text shadow
         */
        @Override
        public void setColor(int color, boolean shadow)
        {
            this.color = color;
            this.textShadow = shadow;
        }

        /**
         * Draws the styled label including optional background, border, icon
         * and text.
         *
         * <pre>{@code
         * label.draw(context);
         * }</pre>
         *
         * @param context GUI context
         */
        @Override
        public void draw(GuiContext context)
        {
            boolean disabled = !this.isEnabled();
            boolean hovered = this.area.isInside(context);
            DrawContext draw = context.drawContext;
            Integer stateBackground = GuiUIUtils.stateColor(this.background, this.hoverBackground,
                this.disabledBackground, disabled, hovered);
            String text = this.label == null ? "" : this.label.get();
            int fontHeight = GuiDraw.fontHeight(this.font);
            int textWidth = GuiDraw.textWidth(this.font, text);
            Icon activeIcon = this.icon == null || this.icon.isEmpty() ? null : GuiUIUtils.icon(this.icon);
            boolean hasIcon = activeIcon != null && activeIcon != Icons.NONE;
            int iconWidth = hasIcon ? Math.max(4, Math.min(64, this.iconSize)) : 0;
            int gap = hasIcon && textWidth > 0 ? Math.max(0, this.iconGap) : 0;
            int contentW = iconWidth + gap + textWidth;
            int innerX = this.area.x + this.paddingX;
            int innerY = this.area.y + this.paddingY;
            int innerW = Math.max(0, this.area.w - this.paddingX * 2);
            int innerH = Math.max(0, this.area.h - this.paddingY * 2);
            int contentX = innerX + (int) ((innerW - contentW) * this.anchorX);
            int contentY = innerY + (int) ((innerH - fontHeight) * this.anchorY);

            if (stateBackground != null && draw != null)
            {
                int alpha = (stateBackground >>> 24) & 0xff;

                if (alpha != 0)
                {
                    GuiUIUtils.fillRounded(draw, contentX, contentY - 3, contentX + contentW + 6, contentY + fontHeight,
                        stateBackground, this.radius);
                    contentX += 3;
                }
            }

            int textState = disabled && this.disabledColor != null ? this.disabledColor
                : (hovered && this.hoverColor != null ? this.hoverColor : this.color);
            int textX = contentX;

            if (hasIcon)
            {
                Integer iconState = GuiUIUtils.stateColor(this.iconColor, this.hoverIconColor,
                    this.disabledIconColor, disabled, hovered);
                int iconArgb = normalizeColor(iconState != null ? iconState : textState);
                int centerY = contentY + fontHeight / 2;

                if ("right".equals(this.iconPosition))
                {
                    int iconX = contentX + textWidth + gap + iconWidth / 2;

                    GuiUIUtils.drawIcon(context, activeIcon, iconX, centerY, iconWidth, iconArgb);
                }
                else
                {
                    GuiUIUtils.drawIcon(context, activeIcon, contentX + iconWidth / 2, centerY, iconWidth, iconArgb);
                    textX = contentX + iconWidth + gap;
                }
            }

            if (draw != null && !text.isEmpty())
            {
                GuiDraw.drawString(this.font, text, textX, contentY, textState, this.textShadow);
            }

            if (draw != null)
            {
                Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                    this.disabledBorderColor, disabled, hovered);

                if (border != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(border), Math.max(1, this.borderThickness), this.radius);
                }
            }

            super.draw(context);
        }
    }

    private static int normalizeColor(int color)
    {
        return (color >>> 24) == 0 ? (0xff000000 | color) : color;
    }
}
