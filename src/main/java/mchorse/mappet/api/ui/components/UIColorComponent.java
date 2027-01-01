package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiColorElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;

/**
 * Color picker UI component.
 *
 * <p>This component displays a color swatch based on McLib's
 * {@link GuiColorElement} and its color picker. Clicking the swatch opens a
 * popup with RGB sliders, an optional alpha slider, a hex input field, recent
 * colors and favorite colors.</p>
 *
 * <p>When an ID is assigned, the selected color is written to the UI context
 * data as an ARGB integer ({@code 0xAARRGGBB}) and updates are sent according
 * to {@link #updateDelay}. The {@link #alpha} flag controls whether the alpha
 * channel can be edited in the picker (when disabled, colors are treated as
 * opaque), while {@link #showValue} controls whether the hex color string is
 * drawn on top of the swatch.</p>
 *
 * <p>Create this component with {@code ui.color(initialColor)} on a UI builder
 * obtained from {@code mappet.createUI(...)}, position it with layout methods,
 * open the UI and read the selected color from the handler's UI context
 * data.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var color = ui.color(0xffff0000).id("accent");
 *
 *     color.alpha(true).showValue(true);
 *     color.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var uiContext = c.getSubject().getUIContext();
 *
 *     if (uiContext.getLast() === "accent")
 *     {
 *         c.send("Selected color: " + uiContext.getData().getInt("accent"));
 *     }
 * }
 * }</pre>
 */
public class UIColorComponent extends UIComponent
{
    /**
     * The current color value as an ARGB integer ({@code 0xAARRGGBB}).
     */
    public int color = 0xffffffff;

    /**
     * Whether the alpha channel can be edited in the color picker.
     */
    public boolean alpha = true;

    /**
     * Whether the hex color value is displayed on top of the color swatch.
     */
    public boolean showValue = true;

    /** Optional swatch background color in ARGB format. */
    public Integer background;
    /** Optional swatch background color on hover in ARGB format. */
    public Integer hoverBackground;
    /** Optional swatch background color when disabled in ARGB format. */
    public Integer disabledBackground;

    /** Optional normal border color in ARGB format. */
    public Integer borderColor;
    /** Optional border color on hover in ARGB format. */
    public Integer hoverBorderColor;
    /** Optional border color when disabled in ARGB format. */
    public Integer disabledBorderColor;
    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /** Optional McLib icon ID drawn on the left side of the swatch. */
    public String icon = "";
    /** Optional normal icon color in ARGB format. */
    public Integer iconColor;
    /** Optional icon color on hover. */
    public Integer hoverIconColor;
    /** Optional icon color when disabled. */
    public Integer disabledIconColor;
    /** Icon size in pixels. */
    public int iconSize = 12;

    /**
     * Set the color value of this component as an ARGB integer
     * ({@code 0xAARRGGBB}). The default color is white ({@code 0xffffffff}).
     * Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffffffff).id("accent");
     *
     *     color.color(0xffff0000);
     *     color.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color ARGB color value
     * @return this component for chaining
     */
    public UIColorComponent color(int color)
    {
        this.change("Color");

        this.color = color;

        return this;
    }

    /**
     * Set whether the alpha channel can be edited in the color picker. When
     * disabled, the picker only edits the RGB channels and produces opaque
     * colors. The default is {@code true}. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0x80ff0000).alpha(false).id("accent");
     *
     *     color.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param alpha {@code true} to allow editing the alpha channel, {@code false} for RGB only
     * @return this component for chaining
     */
    public UIColorComponent alpha(boolean alpha)
    {
        this.change("Alpha");

        this.alpha = alpha;

        return this;
    }

    /**
     * Set whether the hex color value should be displayed on top of the color
     * swatch. The default is {@code true}. Returns this component for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffff0000).showValue(false).id("accent");
     *
     *     color.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param showValue {@code true} to draw the hex value, {@code false} to hide it
     * @return this component for chaining
     */
    public UIColorComponent showValue(boolean showValue)
    {
        this.change("ShowValue");

        this.showValue = showValue;

        return this;
    }

    /**
     * Set the background color drawn behind the color swatch in ARGB format.
     *
     * <pre>{@code
     * ui.color(0xffff0000).background(0xff202020).borderColor(0xffffffff);
     * }</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UIColorComponent background(int color)
    {
        this.change("Background");
        this.background = color;

        return this;
    }

    /**
     * Set the background color drawn behind the color swatch while hovered.
     *
     * <pre>{@code
     * ui.color(0xffff0000).background(0xff202020).hoverBackground(0xff334455);
     * }</pre>
     *
     * @param color ARGB hover background color
     * @return this component
     */
    public UIColorComponent hoverBackground(int color)
    {
        this.change("HoverBackground");
        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the background color drawn behind the color swatch while disabled.
     *
     * <pre>{@code
     * ui.color(0xffff0000).background(0xff202020).disabledBackground(0xff111111).enabled(false);
     * }</pre>
     *
     * @param color ARGB disabled background color
     * @return this component
     */
    public UIColorComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");
        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the normal border color around the color swatch in ARGB format.
     *
     * <pre>{@code
     * ui.color(0xffff0000).borderColor(0xffffffff).borderThickness(2);
     * }</pre>
     *
     * @param color normal border ARGB color
     * @return this component
     */
    public UIColorComponent borderColor(int color)
    {
        this.change("BorderColor");
        this.borderColor = color;

        return this;
    }

    /**
     * Set the border color around the color swatch while hovered.
     *
     * <pre>{@code
     * ui.color(0xffff0000).borderColor(0xff555555).hoverBorderColor(0xffffffff);
     * }</pre>
     *
     * @param color hover border ARGB color
     * @return this component
     */
    public UIColorComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");
        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color around the color swatch while disabled.
     *
     * <pre>{@code
     * ui.color(0xffff0000).borderColor(0xff555555).disabledBorderColor(0xff333333).enabled(false);
     * }</pre>
     *
     * @param color disabled border ARGB color
     * @return this component
     */
    public UIColorComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");
        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors around the swatch at once.
     *
     * <pre>{@code
     * ui.color(0xffff0000).borderColors(0xff555555, 0xffffffff, 0xff333333);
     * }</pre>
     *
     * @param normal normal border ARGB color
     * @param hover hover border ARGB color
     * @param disabled disabled border ARGB color
     * @return this component
     */
    public UIColorComponent borderColors(int normal, int hover, int disabled)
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
     * <pre>{@code
     * ui.color(0xffff0000).borderColor(0xffffffff).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIColorComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set a McLib icon ID drawn on the left side of the color swatch. Passing
     * {@code null} or an empty string removes the icon.
     *
     * <pre>{@code
     * ui.color(0xffff0000).icon("palette").iconColor(0xffffff);
     * }</pre>
     *
     * @param icon McLib icon ID
     * @return this component
     */
    public UIColorComponent icon(String icon)
    {
        this.change("Icon");
        this.icon = icon == null ? "" : icon;

        return this;
    }

    /**
     * Set the normal icon color in ARGB format.
     *
     * <pre>{@code
     * ui.color(0xffff0000).icon("palette").iconColor(0xffffff);
     * }</pre>
     *
     * @param color icon ARGB color
     * @return this component
     */
    public UIColorComponent iconColor(int color)
    {
        this.change("IconColor");
        this.iconColor = color;

        return this;
    }

    /**
     * Set the icon color while hovered.
     *
     * <pre>{@code
     * ui.color(0xffff0000).icon("palette").iconColors(0xffffff, 0xffdd88, 0x888888);
     * }</pre>
     *
     * @param color hover icon ARGB color
     * @return this component
     */
    public UIColorComponent hoverIconColor(int color)
    {
        this.change("HoverIconColor");
        this.hoverIconColor = color;

        return this;
    }

    /**
     * Set the icon color while disabled.
     *
     * <pre>{@code
     * ui.color(0xffff0000).icon("palette").disabledIconColor(0x888888).enabled(false);
     * }</pre>
     *
     * @param color disabled icon ARGB color
     * @return this component
     */
    public UIColorComponent disabledIconColor(int color)
    {
        this.change("DisabledIconColor");
        this.disabledIconColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled icon colors at once.
     *
     * <pre>{@code
     * ui.color(0xffff0000).icon("palette").iconColors(0xffffff, 0xffdd88, 0x888888);
     * }</pre>
     *
     * @param normal normal icon color
     * @param hover hover icon color
     * @param disabled disabled icon color
     * @return this component
     */
    public UIColorComponent iconColors(int normal, int hover, int disabled)
    {
        this.change("IconColor", "HoverIconColor", "DisabledIconColor");
        this.iconColor = normal;
        this.hoverIconColor = hover;
        this.disabledIconColor = disabled;

        return this;
    }

    /**
     * Set the icon size in pixels. Values are clamped to {@code 4..32}.
     *
     * <pre>{@code
     * ui.color(0xffff0000).icon("palette").iconSize(14);
     * }</pre>
     *
     * @param size icon size in pixels
     * @return this component
     */
    public UIColorComponent iconSize(int size)
    {
        this.change("IconSize");
        this.iconSize = Math.max(4, Math.min(32, size));

        return this;
    }

    /**
     * Create the underlying client-side {@link GuiColorElement} for the given
     * Minecraft client and UI context. This internal client method is called
     * when the UI screen is built. It applies the alpha channel flag and value
     * label visibility, sets the initial color, and writes colors picked by the
     * player into the UI context data under this component's ID when it is not
     * empty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffff0000).alpha(true).showValue(true).id("accent");
     *
     *     color.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.getLast() === "accent")
     *     {
     *         c.send("Selected color: " + uiContext.getData().getInt("accent"));
     *     }
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element and receive the picked color
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        StyledColorElement element = new StyledColorElement(mc, value ->
        {
            if (!this.id.isEmpty())
            {
                context.data.putInt(this.id, value);
                context.dirty(this.id, this.updateDelay);
            }
        });

        element.picker.editAlpha = this.alpha;
        element.label = this.showValue;
        element.picker.setColor(this.color);

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side
     * {@link GuiColorElement}. This internal client method is used when the UI
     * handler modifies this component from a script. The {@code "Color"}
     * property updates the picker color, the {@code "Alpha"} property toggles
     * alpha channel editing and refreshes the displayed hex value, and the
     * {@code "ShowValue"} property toggles the hex value label. All other
     * properties are delegated to the base component implementation.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffff0000).id("accent");
     *
     *     color.rxy(0.5, 0.5).wh(120, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.getLast() === "accent")
     *     {
     *         // The client applies these changed properties to its color element
     *         uiContext.get("accent").color(0xff00ff00).alpha(true).showValue(false);
     *         uiContext.sendToPlayer();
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

        if (element instanceof GuiColorElement colorElement)
        {
            if (key.equals("Color"))
            {
                colorElement.picker.setColor(this.color);
            }
            else if (key.equals("Alpha"))
            {
                colorElement.picker.editAlpha = this.alpha;
                colorElement.picker.updateField();
            }
            else if (key.equals("ShowValue"))
            {
                colorElement.label = this.showValue;
            }
            /* Background, border and icon style properties are read directly
               from this component by StyledColorElement#draw on every frame. */
        }
    }

    /**
     * Populate the given NBT compound with this component's current color
     * under its component ID when the ID is not empty, after populating the
     * base component data. This supplies the initial UI context data when the
     * screen is opened with default data population.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffff0000).id("accent");
     *     var tag = mappet.createCompound();
     *
     *     color.populateData(tag.getNbtCompound());
     *     c.send("Initial color: " + tag.getInt("accent"));
     *     c.getSubject().openUI(ui);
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
            tag.putInt(this.id, this.color);
        }
    }

    /**
     * Serialize this component and its color settings ({@code "Color"},
     * {@code "Alpha"} and {@code "ShowValue"}) into the given NBT compound,
     * in addition to the base component properties.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffff0000).id("accent");
     *     var tag = mappet.createCompound();
     *
     *     color.alpha(true).showValue(false);
     *     color.serializeNBT(tag.getNbtCompound());
     *     c.send("Serialized: " + tag.stringify());
     *     c.getSubject().openUI(ui);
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

        tag.putInt("Color", this.color);
        tag.putBoolean("Alpha", this.alpha);
        tag.putBoolean("ShowValue", this.showValue);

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
        tag.putString("Icon", this.icon == null ? "" : this.icon);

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
    }

    /**
     * Load this component's color settings ({@code "Color"}, {@code "Alpha"}
     * and {@code "ShowValue"}) from the given NBT compound when those fields
     * are present. Missing fields leave the corresponding values unchanged,
     * which allows partial UI updates from the server.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var color = ui.color(0xffffffff).id("accent");
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("Color", 0x80ff0000);
     *     tag.setBoolean("Alpha", true);
     *     tag.setBoolean("ShowValue", false);
     *     color.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded color: " + color.color);
     *     c.getSubject().openUI(ui);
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

        if (tag.contains("Color"))
        {
            this.color = tag.getInt("Color");
        }
        if (tag.contains("Alpha"))
        {
            this.alpha = tag.getBoolean("Alpha");
        }
        if (tag.contains("ShowValue"))
        {
            this.showValue = tag.getBoolean("ShowValue");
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
        if (tag.contains("Icon"))
        {
            this.icon = tag.getString("Icon");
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
            this.iconSize = Math.max(4, Math.min(32, tag.getInt("IconSize")));
        }
    }

    private static int normalizeColor(int color)
    {
        return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
    }

    @Environment(EnvType.CLIENT)
    private class StyledColorElement extends GuiColorElement
    {
        StyledColorElement(MinecraftClient mc, java.util.function.Consumer<Integer> callback)
        {
            super(mc, callback);
        }

        @Override
        public void draw(GuiContext context)
        {
            boolean styled = UIColorComponent.this.background != null
                || UIColorComponent.this.hoverBackground != null
                || UIColorComponent.this.disabledBackground != null
                || UIColorComponent.this.borderColor != null
                || UIColorComponent.this.hoverBorderColor != null
                || UIColorComponent.this.disabledBorderColor != null
                || (UIColorComponent.this.icon != null && !UIColorComponent.this.icon.isEmpty());

            if (!styled)
            {
                super.draw(context);
                return;
            }

            /* Let the base element handle tooltip/keybind registration and
               default drawing, then repaint the visual with custom styling. */
            super.draw(context);

            DrawContext draw = context.drawContext;

            if (draw == null || this.area.w <= 0 || this.area.h <= 0)
            {
                return;
            }

            boolean disabled = !this.isEnabled();
            boolean hovered = this.area.isInside(context);
            Integer bg = GuiUIUtils.stateColor(UIColorComponent.this.background,
                UIColorComponent.this.hoverBackground, UIColorComponent.this.disabledBackground,
                disabled, hovered);
            Integer border = GuiUIUtils.stateColor(UIColorComponent.this.borderColor,
                UIColorComponent.this.hoverBorderColor, UIColorComponent.this.disabledBorderColor,
                disabled, hovered);
            int thickness = border != null ? Math.max(1, UIColorComponent.this.borderThickness) : 1;

            draw.fill(this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                bg != null ? normalizeColor(bg) : 0xff000000);
            this.picker.drawRect(this.area.x + thickness, this.area.y + thickness,
                this.area.ex() - thickness, this.area.ey() - thickness);

            if (border != null)
            {
                GuiUIUtils.drawOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    normalizeColor(border), Math.max(1, UIColorComponent.this.borderThickness));
            }

            int iconOffset = 0;
            String iconId = UIColorComponent.this.icon;

            if (iconId != null && !iconId.isEmpty())
            {
                int size = Math.max(4, Math.min(32, UIColorComponent.this.iconSize));
                size = Math.min(size, Math.max(4, Math.min(this.area.w, this.area.h) - 4));

                Integer iconColor = GuiUIUtils.stateColor(UIColorComponent.this.iconColor,
                    UIColorComponent.this.hoverIconColor, UIColorComponent.this.disabledIconColor,
                    disabled, hovered);

                GuiUIUtils.drawIcon(context, iconId, this.area.x + 2 + size / 2, this.area.my(), size,
                    iconColor != null ? normalizeColor(iconColor) : 0xffffffff);
                iconOffset = size + 4;
            }

            if (this.label)
            {
                String text = this.picker.color.stringify(this.picker.editAlpha);
                int textWidth = GuiDraw.textWidth(this.font, text);
                int textX = this.area.x + iconOffset + Math.max(0, (this.area.w - iconOffset - textWidth) / 2);
                int textY = this.area.my(GuiDraw.fontHeight(this.font) - 1);

                GuiDraw.drawTextBackground(this.font, text, textX, textY, 0xffffff, 0x55000000, 1);
            }

            GuiDraw.drawLockedArea(this);
        }
    }
}
