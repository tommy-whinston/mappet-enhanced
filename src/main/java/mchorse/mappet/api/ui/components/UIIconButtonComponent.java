package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.IconRegistry;
import mchorse.mclib.client.gui.utils.Icons;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Clickable icon button component.
 *
 * <p>This component displays an icon, which allows users to trigger the handler
 * script. The value that gets written to UI context's data (if ID is present)
 * is how many times the icon button was pressed.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#icon(String)} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI(c, "handler").background();
 *        var button = ui.icon("more").id("icon");
 *
 *        button.rxy(0.5, 0.5).wh(20, 20).anchor(0.5);
 *        c.getSubject().openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *
 *        if (uiContext.getLast() === "icon")
 *        {
 *            // Get a set of all icons
 *            var icons = Java.type("mchorse.mclib.client.gui.utils.IconRegistry").icons.keySet();
 *
 *            // Set a random icon
 *            var index = Math.floor(Math.random() * icons.size());
 *            var i = 0;
 *
 *            for each (var icon in icons)
 *            {
 *                if (i == index)
 *                {
 *                    uiContext.get("icon").icon(icon);
 *
 *                    break;
 *                }
 *
 *                i += 1;
 *            }
 *        }
 *    }
 * }</pre>
 */
public class UIIconButtonComponent extends UIComponent
{
    public String icon = "";
    public Integer iconColor;
    public Integer hoverColor;
    public Integer disabledColor;
    public String hoverIcon = "";
    /** Normal background color. */
    public Integer background;
    /** Background color on hover. */
    public Integer hoverBackground;
    /** Background color when disabled. */
    public Integer disabledBackground;
    /** Normal border color. */
    public Integer borderColor;
    /** Border color on hover. */
    public Integer hoverBorderColor;
    /** Border color when disabled. */
    public Integer disabledBorderColor;
    /** Border thickness in pixels. */
    public int borderThickness = 1;
    /** Icon size in pixels. */
    public int iconSize = 16;
    /** Corner radius of the icon button background and border in pixels, {@code 0} draws sharp corners. */
    public int radius = 0;

    public UIIconButtonComponent()
    {}

    /**
     * Change icon component's icon.
     *
     * <p>All available icons can be listed from a script, for example:</p>
     *
     * <pre>{@code
     *    var icons = Java.type("mchorse.mclib.client.gui.utils.IconRegistry").icons.keySet();
     *    c.send(icons);
     * }</pre>
     *
     * <p>Using that piece of code, you can create a GUI that shows every icon
     * with a tooltip:</p>
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var icons = Java.type("mchorse.mclib.client.gui.utils.IconRegistry").icons.keySet();
     *
     *        var grid = ui.grid(5);
     *
     *        grid.getCurrent().width(20).rxy(0.5, 0.5).w(245).anchor(0.5);
     *
     *        for each (var icon in icons)
     *        {
     *            grid.icon(icon).wh(20, 20).tooltip("Icon's ID: " + icon);
     *        }
     *
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     *
     * <p>A basic example:</p>
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("icon").icon("gear");
     * }</pre>
     *
     * @param icon The icon's ID.
     */
    public UIIconButtonComponent icon(String icon)
    {
        this.change("Icon");

        this.icon = icon;

        return this;
    }

    /**
     * Change the icon button's icon color in its normal, non-hovered state.
     * The color is provided as an RGB or ARGB hex integer. Calling this method
     * from a handler script updates the button after the changes are synced to
     * the client.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.icon("gear").id("icon");
     *
     *     button.color(0xffaa00);
     *     button.rxy(0.5, 0.5).wh(20, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the color from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("icon").color(0x00ff00);
     * }</pre>
     *
     * @param color icon color as an RGB or ARGB hex integer
     * @return this component
     */
    public UIIconButtonComponent color(int color)
    {
        if (this.iconColor == null || this.iconColor != color)
        {
            this.change("Color");
            this.iconColor = color;
        }

        return this;
    }

    /**
     * Change the icon button's icon color while the mouse cursor hovers over
     * it. The color is provided as an RGB or ARGB hex integer.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.icon("gear").id("icon");
     *
     *     button.color(0xffffff).hoverColor(0xffaa00);
     *     button.rxy(0.5, 0.5).wh(20, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the hover color from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("icon").hoverColor(0xffff00);
     * }</pre>
     *
     * @param color icon color on hover as an RGB or ARGB hex integer
     * @return this component
     */
    public UIIconButtonComponent hoverColor(int color)
    {
        if (this.hoverColor == null || this.hoverColor != color)
        {
            this.change("HoverColor");
            this.hoverColor = color;
        }

        return this;
    }

    /**
     * Change the icon button's icon color when the button is disabled through
     * {@link #enabled(boolean)} with {@code false}. The color is provided as an
     * RGB or ARGB hex integer.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.icon("gear").id("icon");
     *
     *     button.color(0xffffff).disabledColor(0x555555);
     *     button.enabled(false);
     *     button.rxy(0.5, 0.5).wh(20, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the disabled color from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("icon").disabledColor(0x880000);
     * }</pre>
     *
     * @param color icon color when disabled as an RGB or ARGB hex integer
     * @return this component
     */
    public UIIconButtonComponent disabledColor(int color)
    {
        if (this.disabledColor == null || this.disabledColor != color)
        {
            this.change("DisabledColor");
            this.disabledColor = color;
        }

        return this;
    }

    /**
     * Change the icon displayed while the mouse cursor hovers over the button.
     * Passing {@code null} or an empty string resets the hover icon so the
     * button uses its normal icon again.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.icon("gear").id("icon");
     *
     *     button.hoverIcon("close");
     *     button.rxy(0.5, 0.5).wh(20, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * <p>Updating the hover icon from a handler:</p>
     *
     * <pre>{@code
     * // Assuming that uiContext is a IMappetUIContext
     * uiContext.get("icon").hoverIcon("close");
     * }</pre>
     *
     * @param icon icon ID to display on hover, or {@code null}/empty string to reset
     * @return this component
     */
    public UIIconButtonComponent hoverIcon(String icon)
    {
        this.change("HoverIcon");

        this.hoverIcon = icon == null ? "" : icon;

        return this;
    }

    /**
     * Set the normal background color of the icon button as an RGB hex
     * integer.
     *
     * <pre>{@code ui.icon("gear").background(0x2a2f3a);}</pre>
     *
     * @param color background color
     * @return this component
     */
    public UIIconButtonComponent background(int color)
    {
        this.change("Background");
        this.background = color;

        return this;
    }

    /**
     * Set the hover background color of the icon button as an RGB hex integer.
     *
     * <pre>{@code ui.icon("gear").background(0x2a2f3a).hoverBackground(0x3a4150);}</pre>
     *
     * @param color hover background color
     * @return this component
     */
    public UIIconButtonComponent hoverBackground(int color)
    {
        this.change("HoverBackground");
        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the disabled background color of the icon button as an RGB hex
     * integer.
     *
     * <pre>{@code ui.icon("gear").background(0x2a2f3a).disabledBackground(0x1a1d24);}</pre>
     *
     * @param color disabled background color
     * @return this component
     */
    public UIIconButtonComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");
        this.disabledBackground = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors of the icon button as RGB
     * hex integers.
     *
     * <pre>{@code ui.icon("gear").borderColors(0x555555, 0xffffff, 0x333333);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UIIconButtonComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");
        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the border thickness of the icon button in pixels. Values below
     * {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code ui.icon("gear").borderColors(0x555555, 0xffffff, 0x333333).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIIconButtonComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the size of the icon in pixels. Values are clamped to {@code 4..64}.
     *
     * <pre>{@code ui.icon("gear").iconSize(24);}</pre>
     *
     * @param size icon size in pixels
     * @return this component
     */
    public UIIconButtonComponent iconSize(int size)
    {
        this.change("IconSize");
        this.iconSize = Math.max(4, Math.min(64, size));

        return this;
    }

    /**
     * Set the corner radius of the icon button background and border in pixels.
     * Values are clamped to {@code 0..32}; {@code 0} draws sharp corners.
     *
     * <pre>{@code ui.icon("gear").background(0x2a2f3a).radius(4);}</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UIIconButtonComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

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

        GuiIconElement button = (GuiIconElement) element;

        if (key.equals("Icon"))
        {
            button.both(this.getIcon());

            if (this.hoverIcon != null && !this.hoverIcon.isEmpty())
            {
                button.hoverIcon = this.getHoverIcon();
            }
        }
        else if (key.equals("Color"))
        {
            if (this.iconColor != null)
            {
                button.iconColor = this.iconColor;
            }
        }
        else if (key.equals("HoverColor"))
        {
            if (this.hoverColor != null)
            {
                button.hoverColor = this.hoverColor;
            }
        }
        else if (key.equals("DisabledColor"))
        {
            if (this.disabledColor != null)
            {
                button.disabledColor = this.disabledColor;
            }
        }
        else if (key.equals("HoverIcon"))
        {
            if (this.hoverIcon != null && !this.hoverIcon.isEmpty())
            {
                button.hoverIcon = this.getHoverIcon();
            }
            else
            {
                button.hoverIcon = button.icon;
            }
        }
        else if (button instanceof StyledIconElement styled)
        {
            if (key.equals("Background"))
            {
                styled.background = this.background;
            }
            else if (key.equals("HoverBackground"))
            {
                styled.hoverBackground = this.hoverBackground;
            }
            else if (key.equals("DisabledBackground"))
            {
                styled.disabledBackground = this.disabledBackground;
            }
            else if (key.equals("BorderColor"))
            {
                styled.borderColor = this.borderColor;
            }
            else if (key.equals("HoverBorderColor"))
            {
                styled.hoverBorderColor = this.hoverBorderColor;
            }
            else if (key.equals("DisabledBorderColor"))
            {
                styled.disabledBorderColor = this.disabledBorderColor;
            }
            else if (key.equals("BorderThickness"))
            {
                styled.borderThickness = Math.max(1, this.borderThickness);
            }
            else if (key.equals("IconSize"))
            {
                styled.iconSize = Math.max(4, Math.min(64, this.iconSize));
            }
            else if (key.equals("Radius"))
            {
                styled.radius = Math.max(0, Math.min(32, this.radius));
            }
        }
    }

    /**
     * Create the underlying client-side icon button widget for the given
     * Minecraft client and UI context. This is an internal client method called
     * by the UI framework when the screen is built; it returns the GUI element
     * configured with this component's icon and layout properties.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.icon("more").id("icon");
     *
     *     button.rxy(0.5, 0.5).wh(20, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.icon("more").id("icon");
     *
     *     button.rxy(0.5, 0.5).wh(20, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param client Minecraft client instance
     * @param context UI context used to apply this component's properties
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        StyledIconElement button = new StyledIconElement(mc, this.getIcon(), (b) ->
        {
            if (!this.id.isEmpty())
            {
                this.populateData(context.data);
                context.dirty(this.id, this.updateDelay);
            }
        });

        if (this.iconColor != null)
        {
            button.iconColor = this.iconColor;
        }

        if (this.hoverColor != null)
        {
            button.hoverColor = this.hoverColor;
        }

        if (this.disabledColor != null)
        {
            button.disabledColor = this.disabledColor;
        }

        if (this.hoverIcon != null && !this.hoverIcon.isEmpty())
        {
            button.hoverIcon = this.getHoverIcon();
        }

        button.background = this.background;
        button.hoverBackground = this.hoverBackground;
        button.disabledBackground = this.disabledBackground;
        button.borderColor = this.borderColor;
        button.hoverBorderColor = this.hoverBorderColor;
        button.disabledBorderColor = this.disabledBorderColor;
        button.borderThickness = Math.max(1, this.borderThickness);
        button.iconSize = Math.max(4, Math.min(64, this.iconSize));
        button.radius = Math.max(0, Math.min(32, this.radius));

        return this.apply(button, context);
    }

    /**
     * Client-side icon button element with optional background, border and
     * icon size customization.
     */
    private static class StyledIconElement extends GuiIconElement
    {
        public Integer background;
        public Integer hoverBackground;
        public Integer disabledBackground;
        public Integer borderColor;
        public Integer hoverBorderColor;
        public Integer disabledBorderColor;
        public int borderThickness = 1;
        public int iconSize = 16;
        /** Corner radius of the icon button background and border in pixels. */
        public int radius;

        public StyledIconElement(MinecraftClient mc, Icon icon, java.util.function.Consumer<GuiIconElement> callback)
        {
            super(mc, icon, callback);
        }

        @Override
        protected void drawSkin(GuiContext context)
        {
            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.area.isInside(context);
            Integer bg = GuiUIUtils.stateColor(this.background, this.hoverBackground,
                this.disabledBackground, disabled, hovered);
            Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                this.disabledBorderColor, disabled, hovered);

            if (bg != null)
            {
                GuiUIUtils.fillRounded(context.drawContext, this.area.x, this.area.y, this.area.ex(),
                    this.area.ey(), GuiUIUtils.solidRgb(bg), this.radius);
            }

            if (border != null)
            {
                GuiUIUtils.drawRoundedOutline(context.drawContext, this.area.x, this.area.y, this.area.ex(),
                    this.area.ey(), GuiUIUtils.solidRgb(border), Math.max(1, this.borderThickness), this.radius);
            }

            Icon active = hovered && this.hoverIcon != null ? this.hoverIcon : this.icon;
            int color = disabled ? this.disabledColor : (hovered ? this.hoverColor : this.iconColor);

            GuiUIUtils.drawIcon(context, active, this.area.mx(), this.area.my(),
                Math.max(4, Math.min(64, this.iconSize)), color);
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private Icon getIcon()
    {
        Icon icon = IconRegistry.icons.get(this.icon);

        if (icon == null)
        {
            icon = Icons.NONE;
        }

        return icon;
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private Icon getHoverIcon()
    {
        Icon icon = this.hoverIcon == null ? null : IconRegistry.icons.get(this.hoverIcon);

        if (icon == null)
        {
            icon = Icons.NONE;
        }

        return icon;
    }

    /**
     * Write this icon button's click count into the given NBT compound under
     * the component's ID. Each call increments the counter stored under that ID
     * by one, and nothing is written when the component has no ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var button = mappet.createUI(c, "handler").icon("more");
     *     var tag = mappet.createCompound();
     *
     *     button.id("icon");
     *     button.populateData(tag.getNbtCompound());
     *     c.send("Presses: " + tag.getInt("icon"));
     * }
     * }</pre>
     *
     * @param tag NBT compound to write this component's data into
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
     * Serialize this icon button's properties into the given NBT compound,
     * writing its icon ID under the {@code "Icon"} key. Used internally when
     * the UI is sent between the server and client or stored in NBT.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var button = mappet.createUI(c, "handler").icon("more");
     *     var tag = mappet.createCompound();
     *
     *     button.serializeNBT(tag.getNbtCompound());
     *     c.send("Serialized: " + tag.stringify());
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

        tag.putString("Icon", this.icon);

        if (this.iconColor != null)
        {
            tag.putInt("Color", this.iconColor);
        }

        if (this.hoverColor != null)
        {
            tag.putInt("HoverColor", this.hoverColor);
        }

        if (this.disabledColor != null)
        {
            tag.putInt("DisabledColor", this.disabledColor);
        }

        if (this.hoverIcon != null && !this.hoverIcon.isEmpty())
        {
            tag.putString("HoverIcon", this.hoverIcon);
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
        tag.putInt("IconSize", this.iconSize);
        tag.putInt("Radius", this.radius);
    }

    /**
     * Load this icon button's icon from the given NBT compound when the
     * {@code "Icon"} key is present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var button = mappet.createUI(c, "handler").icon("more");
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Icon", "gear");
     *     button.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded icon: " + button.icon);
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

        if (tag.contains("Icon"))
        {
            this.icon = tag.getString("Icon");
        }

        if (tag.contains("Color"))
        {
            this.iconColor = tag.getInt("Color");
        }

        if (tag.contains("HoverColor"))
        {
            this.hoverColor = tag.getInt("HoverColor");
        }

        if (tag.contains("DisabledColor"))
        {
            this.disabledColor = tag.getInt("DisabledColor");
        }

        if (tag.contains("HoverIcon"))
        {
            this.hoverIcon = tag.getString("HoverIcon");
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
        if (tag.contains("IconSize"))
        {
            this.iconSize = Math.max(4, Math.min(64, tag.getInt("IconSize")));
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
        }
    }
}
