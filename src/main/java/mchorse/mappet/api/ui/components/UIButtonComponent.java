package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.ColorUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.function.Consumer;

/**
 * Clickable button component.
 *
 * <p>This component displays a flat colored box with a label on top, which
 * allows users to trigger the handler script. The value that gets written
 * to UI context's data (if ID is present) is how many times the button
 * was pressed.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#button(String)} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI(c, "handler").background();
 *        var button = ui.button("Start...").id("button");
 *
 *        button.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
 *        c.getSubject().openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *
 *        if (uiContext.getLast() === "button")
 *        {
 *            var data = uiContext.getData();
 *            var pressed = data.getInt("button");
 *
 *            if (pressed >= 100)
 *            {
 *                c.send("We have a winner!");
 *            }
 *
 *            uiContext.get("button").label("You pressed: " + pressed);
 *        }
 *    }
 * }</pre>
 *
 * <p>Buttons can be styled further with hover and disabled background colors
 * using {@link #hoverBackground(int)} and {@link #disabledBackground(int)}, as
 * well as hover and disabled text colors and shadow control inherited from
 * {@link UILabelBaseComponent}:</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var button = ui.button("Buy").id("buy");
 *
 *     button.background(0x3355aa).hoverBackground(0x4466cc).disabledBackground(0x333333);
 *     button.color(0xffffff).hoverColor(0xffff88).disabledColor(0x999999).shadow(false);
 *     button.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UIButtonComponent extends UILabelBaseComponent
{
    public Integer background;

    /**
     * Optional background color (RGB hex) used while the mouse cursor hovers
     * over the button. When {@code null}, the normal background is used.
     */
    public Integer hoverBackground;

    /**
     * Optional background color (RGB hex) used while the button is disabled.
     * When {@code null}, the normal background is used.
     */
    public Integer disabledBackground;

    /** Optional icon ID drawn inside the button. */
    public String icon = "";

    /** Icon position: either {@code "left"} or {@code "right"}. */
    public String iconPosition = "left";

    /** Normal icon color. */
    public Integer iconColor;
    /** Icon color on hover. */
    public Integer hoverIconColor;
    /** Icon color when disabled. */
    public Integer disabledIconColor;
    /** Normal border color. */
    public Integer borderColor;
    /** Border color on hover. */
    public Integer hoverBorderColor;
    /** Border color when disabled. */
    public Integer disabledBorderColor;
    /** Border thickness in pixels. */
    public int borderThickness = 1;
    /** Icon size in pixels. */
    public int iconSize = 12;
    /** Corner radius of the button background and border in pixels, {@code 0} draws sharp corners. */
    public int radius = 0;

    /** Text alignment inside the button: {@code "left"}, {@code "center"} or {@code "right"}. */
    public String textAlign = "center";

    public UIButtonComponent()
    {}

    /**
     * Change button's background color by providing hex RGB.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("button").background(0x00ff00);
     * }</pre>
     */
    public UIButtonComponent background(int background)
    {
        this.change("Background");

        this.background = background;

        return this;
    }

    /**
     * Change the button's background color (hex RGB) used while the mouse
     * cursor hovers over it. When no hover background is set, hovering uses the
     * normal background color.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Start").id("button");
     *
     *     button.background(0x3366cc).hoverBackground(0x4488ee);
     *     button.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the hover background from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("button").hoverBackground(0x00aa00);
     * }</pre>
     *
     * @param background hover background color as an RGB hex integer
     * @return this component
     */
    public UIButtonComponent hoverBackground(int background)
    {
        this.change("HoverBackground");

        this.hoverBackground = background;

        return this;
    }

    /**
     * Change the button's background color (hex RGB) used while the button is
     * disabled through {@link #enabled(boolean)} with {@code false}. When no
     * disabled background is set, the button keeps its normal background when
     * disabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Start").id("button");
     *
     *     button.background(0x3366cc).disabledBackground(0x333333);
     *     button.enabled(false);
     *     button.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the disabled background from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("button").disabledBackground(0x444444);
     * }</pre>
     *
     * @param background disabled background color as an RGB hex integer
     * @return this component
     */
    public UIButtonComponent disabledBackground(int background)
    {
        this.change("DisabledBackground");

        this.disabledBackground = background;

        return this;
    }

    /**
     * Set an icon ID drawn inside the button from McLib's icon registry.
     * Passing an empty string or {@code null} removes the icon.
     *
     * <pre>{@code ui.button("Play").icon("play");}</pre>
     *
     * @param icon icon ID from McLib's icon registry
     * @return this component
     */
    public UIButtonComponent icon(String icon)
    {
        this.change("Icon");
        this.icon = icon == null ? "" : icon;

        return this;
    }

    /**
     * Set the icon position inside the button. Supported values are
     * {@code "left"} and {@code "right"}; any other value falls back to
     * {@code "left"}.
     *
     * <pre>{@code ui.button("Next").icon("move_right").iconPosition("right");}</pre>
     *
     * @param position icon position, {@code "left"} or {@code "right"}
     * @return this component
     */
    public UIButtonComponent iconPosition(String position)
    {
        this.change("IconPosition");
        this.iconPosition = "right".equalsIgnoreCase(position) ? "right" : "left";

        return this;
    }

    /**
     * Set normal, hover and disabled colors of the button icon as RGB hex
     * integers.
     *
     * <pre>{@code ui.button("Play").icon("play").iconColors(0xffffff, 0xffdd44, 0x777777);}</pre>
     *
     * @param normal normal icon color
     * @param hover hover icon color
     * @param disabled disabled icon color
     * @return this component
     */
    public UIButtonComponent iconColors(int normal, int hover, int disabled)
    {
        this.change("IconColor", "HoverIconColor", "DisabledIconColor");
        this.iconColor = normal;
        this.hoverIconColor = hover;
        this.disabledIconColor = disabled;

        return this;
    }

    /**
     * Set the size in pixels of the button icon. Values are clamped to
     * {@code 4..48}.
     *
     * <pre>{@code ui.button("Play").icon("play").iconSize(16);}</pre>
     *
     * @param size icon size in pixels
     * @return this component
     */
    public UIButtonComponent iconSize(int size)
    {
        this.change("IconSize");
        this.iconSize = Math.max(4, Math.min(48, size));

        return this;
    }

    /**
     * Set normal, hover and disabled border colors of the button as RGB hex
     * integers.
     *
     * <pre>{@code ui.button("Play").borderColors(0x555555, 0xffffff, 0x333333);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UIButtonComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");
        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the thickness of the button border in pixels. Values below
     * {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code ui.button("Play").borderColors(0x555555, 0xffffff, 0x333333).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIButtonComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius of the button background and border in pixels.
     * Values are clamped to {@code 0..32}; {@code 0} draws sharp corners.
     *
     * <pre>{@code ui.button("Play").background(0x3366cc).radius(6);}</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UIButtonComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set text alignment inside the button. Supported values are
     * {@code "left"}, {@code "center"} and {@code "right"}; other values fall
     * back to {@code "center"}.
     *
     * <pre>{@code ui.button("Menu").textAlign("left");}</pre>
     *
     * @param align text alignment inside the button
     * @return this component
     */
    public UIButtonComponent textAlign(String align)
    {
        this.change("TextAlign");

        if ("left".equalsIgnoreCase(align) || "right".equalsIgnoreCase(align))
        {
            this.textAlign = align.toLowerCase();
        }
        else
        {
            this.textAlign = "center";
        }

        return this;
    }

    /**
     * Disable button's background.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("button").noBackground();
     * }</pre>
     */
    public UIButtonComponent noBackground()
    {
        this.change("HasBackground");

        this.hasBackground = false;

        return this;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected boolean isDataReserved()
    {
        return true;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        StyledButtonElement button = (StyledButtonElement) element;

        this.applyTo(button);
    }

    /**
     * Internal helper that copies this component's label, background, hover and
     * disabled styling fields onto the given styled button element.
     *
     * @param button styled button element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(StyledButtonElement button)
    {
        button.label = IKey.str(this.getLabel());
        button.background(this.hasBackground);
        button.textShadow = this.getTextShadowValue();
        button.normalBackground = this.background;
        button.hoverBackground = this.hoverBackground;
        button.disabledBackground = this.disabledBackground;
        button.hoverTextColor = this.hoverColor;
        button.disabledTextColor = this.disabledColor;
        button.icon = this.icon == null ? "" : this.icon;
        button.iconPosition = "right".equalsIgnoreCase(this.iconPosition) ? "right" : "left";
        button.iconColor = this.iconColor;
        button.hoverIconColor = this.hoverIconColor;
        button.disabledIconColor = this.disabledIconColor;
        button.iconSize = Math.max(4, Math.min(48, this.iconSize));
        button.borderColor = this.borderColor;
        button.hoverBorderColor = this.hoverBorderColor;
        button.disabledBorderColor = this.disabledBorderColor;
        button.borderThickness = Math.max(1, this.borderThickness);
        button.radius = Math.max(0, Math.min(32, this.radius));
        button.textAlign = this.textAlign == null ? "center" : this.textAlign;

        if (this.background != null && this.background >= 0)
        {
            button.color(this.background);
        }
        else
        {
            button.custom = false;
        }
    }

    /**
     * Create the underlying client-side button GUI element for the given
     * Minecraft client and UI context. This internal client method is called
     * when the UI screen is built, and it returns the button configured with
     * this component's label, background and layout properties.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Start...").id("button");
     *
     *     button.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var data = c.getSubject().getUIContext().getData();
     *
     *     c.send("Button pressed " + data.getInt("button") + " times");
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        StyledButtonElement button = new StyledButtonElement(mc, IKey.str(this.getLabel()), (b) ->
        {
            if (!this.id.isEmpty())
            {
                this.populateData(context.data);
                context.dirty(this.id, this.updateDelay);
            }
        });

        this.applyTo(button);

        return this.apply(button, context);
    }

    /**
     * Write this button's current press count into the given NBT compound under
     * the component's ID. Each call increments the stored counter, matching the
     * value that is sent to the UI handler when the button is clicked.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var button = ui.button("Press me").id("button");
     *     var tag = mappet.createCompound();
     *
     *     button.populateData(tag.getNbtCompound());
     *     button.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putInt(this.id, tag.getInt(this.id) + 1);
        }
    }

    /**
     * Serialize this component and its background colors into the given NBT
     * compound. Normal, hover and disabled backgrounds are written under the
     * {@code "Background"}, {@code "HoverBackground"} and
     * {@code "DisabledBackground"} keys when set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var button = ui.button("Start...").background(0x00ff00).id("button");
     *     var tag = mappet.createCompound();
     *
     *     button.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     */
    @Override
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
        if (this.icon != null && !this.icon.isEmpty())
        {
            tag.putString("Icon", this.icon);
        }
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
        tag.putString("TextAlign", this.textAlign);
    }

    /**
     * Load this component's background colors from the given NBT compound when
     * the {@code "Background"}, {@code "HoverBackground"} or
     * {@code "DisabledBackground"} fields are present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Restored button").id("button");
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("Background", 0x00ff00);
     *     tag.setInt("HoverBackground", 0x00aa00);
     *     tag.setInt("DisabledBackground", 0x333333);
     *     button.deserializeNBT(tag.getNbtCompound());
     *     button.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    @Override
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
            this.iconSize = Math.max(4, Math.min(48, tag.getInt("IconSize")));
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
        if (tag.contains("TextAlign"))
        {
            this.textAlign = tag.getString("TextAlign");
        }
    }

    /**
     * Internal button element that substitutes text and background colors
     * while drawing, based on the button's enabled and hover state, and also
     * draws the optional icon and custom border.
     */
    private class StyledButtonElement extends GuiButtonElement
    {
        public Integer normalBackground;
        public Integer hoverBackground;
        public Integer disabledBackground;
        public Integer hoverTextColor;
        public Integer disabledTextColor;
        public String icon = "";
        public String iconPosition = "left";
        public Integer iconColor;
        public Integer hoverIconColor;
        public Integer disabledIconColor;
        public int iconSize = 12;
        public Integer borderColor;
        public Integer hoverBorderColor;
        public Integer disabledBorderColor;
        public int borderThickness = 1;
        /** Corner radius of the button background and border in pixels. */
        public int radius;
        public String textAlign = "center";

        public StyledButtonElement(MinecraftClient mc, IKey label, Consumer<GuiButtonElement> callback)
        {
            super(mc, label, callback);
        }

        @Override
        protected void drawSkin(GuiContext context)
        {
            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.area.isInside(context);
            Integer background = GuiUIUtils.stateColor(this.normalBackground, this.hoverBackground,
                this.disabledBackground, disabled, hovered);
            Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                this.disabledBorderColor, disabled, hovered);

            if (this.background)
            {
                if (border != null)
                {
                    int fill = background != null ? GuiUIUtils.solidRgb(background) : 0xff000000;

                    GuiUIUtils.fillRounded(context.drawContext, this.area.x, this.area.y, this.area.ex(),
                        this.area.ey(), fill, this.radius);
                    GuiUIUtils.drawRoundedOutline(context.drawContext, this.area.x, this.area.y, this.area.ex(),
                        this.area.ey(), GuiUIUtils.solidRgb(border), Math.max(1, this.borderThickness), this.radius);
                }
                else
                {
                    int color = background != null ? background : (this.custom ? this.customColor : McLib.primaryColor.get());

                    if (hovered && this.hoverBackground == null)
                    {
                        color = ColorUtils.multiplyColor(GuiUIUtils.solidRgb(color), 0.85F);
                    }
                    else
                    {
                        color = GuiUIUtils.solidRgb(color);
                    }

                    GuiUIUtils.fillRounded(context.drawContext, this.area.x, this.area.y, this.area.ex(),
                        this.area.ey(), color, this.radius);
                }
            }

            int text = disabled && this.disabledTextColor != null ? this.disabledTextColor
                : (hovered && this.hoverTextColor != null ? this.hoverTextColor : this.textColor);
            Integer iconState = GuiUIUtils.stateColor(this.iconColor, this.hoverIconColor,
                this.disabledIconColor, disabled, hovered);
            int iconColor = iconState != null ? iconState : text;
            String textLabel = this.label == null ? "" : this.label.get();
            int width = GuiDraw.textWidth(this.font, textLabel);
            int left = this.area.x + 4;
            int right = this.area.ex() - 4;
            int centerY = this.area.my();

            if ("right".equals(this.iconPosition))
            {
                if (this.icon != null && !this.icon.isEmpty())
                {
                    GuiUIUtils.drawIcon(context, this.icon, right - this.iconSize / 2, centerY, this.iconSize, iconColor);
                    right -= this.iconSize + 4;
                }
            }
            else if (this.icon != null && !this.icon.isEmpty())
            {
                GuiUIUtils.drawIcon(context, this.icon, left + this.iconSize / 2, centerY, this.iconSize, iconColor);
                left += this.iconSize + 4;
            }

            int x;

            if ("left".equals(this.textAlign))
            {
                x = left;
            }
            else if ("right".equals(this.textAlign))
            {
                x = right - width;
            }
            else
            {
                x = left + Math.max(0, (right - left - width) / 2);
            }

            int y = centerY - GuiDraw.fontHeight(this.font) / 2;
            GuiDraw.drawString(this.font, textLabel, x, y, text, this.textShadow);
            GuiDraw.drawLockedArea(this);
        }
    }
}
