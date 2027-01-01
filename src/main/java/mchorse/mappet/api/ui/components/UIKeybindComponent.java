package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.IGuiElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiKeybindElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.utils.Keys;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;

import java.util.LinkedHashSet;

/**
 * Key capture UI component.
 *
 * <p>Click the component and press a key to assign it. When an ID is assigned,
 * the resulting key code is written to UI context data as an integer.</p>
 *
 * <p>Create it through {@code ui.keybind(initialKey)} on a UI builder, position
 * it with layout methods, open the UI and read the captured key code from the
 * handler's UI context data.</p>
 *
 * <!-- SERVER -->
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var keybind = ui.keybind(30).allowModifiers(true).id("key");
 *
 *     keybind.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var data = c.getSubject().getUIContext().getData();
 *
 *     c.send("Bound key code: " + data.getInt("key"));
 * }
 * }</pre>
 * <!-- /SERVER -->
 * <!-- CLIENT -->
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var keybind = ui.keybind(30).allowModifiers(true).id("key");
 *
 *     keybind.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
 *     c.getClient().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var data = c.getClient().getUIContext().getData();
 *
 *     c.send("Bound key code: " + data.getInt("key"));
 * }
 * }</pre>
 * <!-- /CLIENT -->
 */
public class UIKeybindComponent extends UIComponent
{
    public int keyCode;
    public boolean allowModifiers = true;

    /** Optional custom background color of the keybind button. */
    public Integer background;

    /** Optional background color used while the mouse cursor hovers over the keybind. */
    public Integer hoverBackground;

    /** Optional background color used while the keybind is disabled. */
    public Integer disabledBackground;

    /** Optional border color drawn around the keybind frame. */
    public Integer borderColor;

    /** Optional border color used while the mouse cursor hovers over the keybind. */
    public Integer hoverBorderColor;

    /** Optional border color used while the keybind is disabled. */
    public Integer disabledBorderColor;

    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /** Corner radius in pixels of the background and border, clamped to {@code 0..32}. Zero draws sharp rectangular corners. */
    public int radius = 0;

    /** Optional normal key name text color (RGB hex). */
    public Integer color;

    /** Optional key name text color used on hover (RGB hex). */
    public Integer hoverColor;

    /** Optional key name text color used when disabled (RGB hex). */
    public Integer disabledColor;

    /**
     * Set the initial key code displayed by this keybind component (for example, {@code 30} for the A key). Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var keybind = ui.keybind().key(30).id("key");
     *
     *     keybind.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    public UIKeybindComponent key(int keyCode)
    {
        this.change("KeyCode");

        this.keyCode = keyCode;

        return this;
    }

    /**
     * Set whether this keybind component accepts modifier keys (Ctrl, Shift, Alt) as part of the captured key combination. Returns this component for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var keybind = ui.keybind(30).allowModifiers(false).id("key");
     *
     *     keybind.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     */
    public UIKeybindComponent allowModifiers(boolean allow)
    {
        this.change("AllowModifiers");

        this.allowModifiers = allow;

        return this;
    }

    /**
     * Set a custom background color for this keybind button.
     *
     * <pre>{@code
     * ui.keybind(30).background(0xaa1e1e1e).borderColor(0xff777777);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UIKeybindComponent background(int color)
    {
        this.change("Background");

        this.background = color;

        return this;
    }

    /**
     * Set the background color used while the mouse cursor hovers over this
     * keybind button. When not set, the normal background is used.
     *
     * <pre>{@code
     * ui.keybind(30).background(0xaa1e1e1e).hoverBackground(0xaa2e3e55);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UIKeybindComponent hoverBackground(int color)
    {
        this.change("HoverBackground");

        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the background color used while this keybind button is disabled.
     * When not set, the normal background is used.
     *
     * <pre>{@code
     * ui.keybind(30).enabled(false).background(0xaa1e1e1e).disabledBackground(0xaa111111);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UIKeybindComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");

        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the color of the border drawn around the keybind frame.
     *
     * <pre>{@code
     * ui.keybind(30).borderColor(0xffffffff).borderThickness(2);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UIKeybindComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the border color used while the mouse cursor hovers over this
     * keybind button.
     *
     * <pre>{@code
     * ui.keybind(30).borderColor(0xff555555).hoverBorderColor(0xffffffff);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UIKeybindComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");

        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color used while this keybind button is disabled.
     *
     * <pre>{@code
     * ui.keybind(30).enabled(false).borderColor(0xff555555).disabledBorderColor(0xff333333);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UIKeybindComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");

        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once.
     *
     * <pre>{@code
     * ui.keybind(30).borderColors(0xff555555, 0xffffffff, 0xff333333);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UIKeybindComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");

        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the thickness of the border drawn around this keybind in pixels.
     * Values below {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.keybind(30).borderColor(0xffffffff).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIKeybindComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius in pixels of the keybind background and border.
     * Values are clamped to the range from {@code 0} to {@code 32};
     * {@code 0} draws sharp rectangular corners.
     *
     * <pre>{@code
     * ui.keybind(30).background(0xaa1e1e1e).borderColor(0xff777777).radius(4);
     * }</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UIKeybindComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set the normal key name text color (RGB hex).
     *
     * <pre>{@code
     * ui.keybind(30).textColor(0xffffcc00);}</pre>
     *
     * @param color RGB text color
     * @return this component
     */
    public UIKeybindComponent textColor(int color)
    {
        this.change("Color");

        this.color = color;

        return this;
    }

    /**
     * Alias for {@link #textColor(int)} that sets the normal key name text
     * color.
     *
     * <pre>{@code
     * ui.keybind(30).color(0xffffcc00);}</pre>
     *
     * @param color RGB text color
     * @return this component
     */
    public UIKeybindComponent color(int color)
    {
        return this.textColor(color);
    }

    /**
     * Set the key name text color used while the mouse cursor hovers over
     * this keybind button (RGB hex). When not set, the normal text color is
     * used.
     *
     * <pre>{@code
     * ui.keybind(30).hoverColor(0xffffffff);}</pre>
     *
     * @param color RGB text color
     * @return this component
     */
    public UIKeybindComponent hoverColor(int color)
    {
        this.change("HoverColor");

        this.hoverColor = color;

        return this;
    }

    /**
     * Set the key name text color used while this keybind button is disabled
     * (RGB hex). When not set, the normal text color is used.
     *
     * <pre>{@code
     * ui.keybind(30).enabled(false).disabledColor(0xff888888);}</pre>
     *
     * @param color RGB text color
     * @return this component
     */
    public UIKeybindComponent disabledColor(int color)
    {
        this.change("DisabledColor");

        this.disabledColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled key name text colors at once.
     *
     * <pre>{@code
     * ui.keybind(30).textColors(0xffffff, 0xffffcc, 0x888888);}</pre>
     *
     * @param normal normal text color
     * @param hover hover text color
     * @param disabled disabled text color
     * @return this component
     */
    public UIKeybindComponent textColors(int normal, int hover, int disabled)
    {
        this.change("Color", "HoverColor", "DisabledColor");

        this.color = normal;
        this.hoverColor = hover;
        this.disabledColor = disabled;

        return this;
    }

    /**
     * Create the underlying client-side keybind GUI element for the given Minecraft client and UI context. This is an internal client method called when the UI screen is built, and it returns the element configured by this component's layout properties.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var keybind = ui.keybind(30).id("key");
     *
     *     keybind.rxy(0.5, 0.5).wh(140, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var data = c.getSubject().getUIContext().getData();
     *
     *     c.send("Key code: " + data.getInt("key"));
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        StyledKeybindElement element = new StyledKeybindElement(mc, (key) ->
        {
            this.keyCode = key;

            if (!this.id.isEmpty())
            {
                context.data.putInt(this.id, key);
                context.dirty(this.id, this.updateDelay);
            }
        });

        element.keybind = this.keyCode;
        element.comboKey = this.allowModifiers;

        if (this.allowModifiers)
        {
            element.holding = new LinkedHashSet<Integer>();
        }

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof StyledKeybindElement keybind)
        {
            if (key.equals("KeyCode"))
            {
                keybind.setKeybind(this.keyCode);
            }
            else if (key.equals("AllowModifiers"))
            {
                keybind.comboKey = this.allowModifiers;

                if (this.allowModifiers && keybind.holding == null)
                {
                    keybind.holding = new LinkedHashSet<Integer>();
                }
            }

            this.applyTo(keybind);
        }
    }

    /**
     * Internal helper that copies this component's background, border, corner
     * radius and text colors onto the given styled keybind element.
     *
     * @param keybind styled keybind element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(StyledKeybindElement keybind)
    {
        keybind.normalBackground = this.background;
        keybind.hoverBackground = this.hoverBackground;
        keybind.disabledBackground = this.disabledBackground;
        keybind.borderColor = this.borderColor;
        keybind.hoverBorderColor = this.hoverBorderColor;
        keybind.disabledBorderColor = this.disabledBorderColor;
        keybind.borderThickness = Math.max(1, this.borderThickness);
        keybind.radius = Math.max(0, Math.min(32, this.radius));
        keybind.normalTextColor = this.color;
        keybind.hoverTextColor = this.hoverColor;
        keybind.disabledTextColor = this.disabledColor;
    }

    /**
     * Write the current key code of this component into the given NBT compound under the component's ID. Used to populate the initial UI context data when the screen is opened.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var keybind = ui.keybind(30);
     *     var tag = mappet.createCompound();
     *
     *     keybind.id("key");
     *     keybind.populateData(tag.getNbtCompound());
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
            tag.putInt(this.id, this.keyCode);
        }
    }

    /**
     * Serialize this component and its keybind settings (key code, modifier
     * flag and styling including the {@code "Radius"} corner radius) into the
     * given NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var keybind = ui.keybind(30);
     *     var tag = mappet.createCompound();
     *
     *     keybind.allowModifiers(false);
     *     keybind.id("key");
     *     keybind.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("KeyCode", this.keyCode);
        tag.putBoolean("AllowModifiers", this.allowModifiers);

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
     * Load this component's key code, modifier setting, styling and corner
     * radius from the given NBT compound when those fields are present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var keybind = ui.keybind();
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("KeyCode", 30);
     *     tag.setBoolean("AllowModifiers", false);
     *     keybind.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded key code: " + keybind.keyCode);
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("KeyCode"))
        {
            this.keyCode = tag.getInt("KeyCode");
        }
        if (tag.contains("AllowModifiers"))
        {
            this.allowModifiers = tag.getBoolean("AllowModifiers");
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
     * Styled keybind element adding customizable background, border and key
     * name colors while preserving McLib's key capture and modifier handling.
     */
    @Environment(EnvType.CLIENT)
    private class StyledKeybindElement extends GuiKeybindElement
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

        StyledKeybindElement(MinecraftClient mc, java.util.function.Consumer<Integer> callback)
        {
            super(mc, callback);
        }

        /**
         * Draws the keybind button with custom background, border, key name
         * colors and the key capture editing overlay.
         *
         * <pre>{@code
         * keybind.draw(context);
         * }</pre>
         *
         * @param context GUI context
         */
        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;
            boolean componentDisabled = !this.isEnabled();
            boolean editing = this.enabled;
            boolean hovered = !componentDisabled && this.area.isInside(context);
            Integer bg = GuiUIUtils.stateColor(this.normalBackground, this.hoverBackground,
                this.disabledBackground, componentDisabled, hovered);

            if (editing)
            {
                if (draw != null && this.area.w > 0 && this.area.h > 0)
                {
                    if (bg != null)
                    {
                        GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                            normalizeColor(bg), this.radius);
                    }

                    int editColor = 0xff000000 | (McLib.primaryColor.get() & 0xffffff);

                    if (McLib.enableBorders.get())
                    {
                        GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                            0xff000000, this.radius);
                        GuiUIUtils.fillRounded(draw, this.area.x + 1, this.area.y + 1, this.area.ex() - 1,
                            this.area.ey() - 1, editColor, Math.max(0, this.radius - 1));
                    }
                    else
                    {
                        GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                            editColor, this.radius);
                    }
                }

                int mx = this.area.mx();
                int my = this.area.my();
                int alpha = (int) (Math.sin((context.tick + context.partialTicks) / 2D) * 127.5 + 127.5) << 24;

                GuiDraw.drawRect(mx - 1, my - 6, mx + 1, my + 6, alpha + 0xffffff);

                if (this.comboKey)
                {
                    this.checkHolding();
                }
            }
            else
            {
                int fill = bg != null ? normalizeColor(bg) : 0xff000000;

                if (draw != null && this.area.w > 0 && this.area.h > 0)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        fill, this.radius);

                    Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                        this.disabledBorderColor, componentDisabled, hovered);

                    if (border != null)
                    {
                        GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                            normalizeColor(border), Math.max(1, this.borderThickness), this.radius);
                    }
                }

                int text = componentDisabled && this.disabledTextColor != null ? this.disabledTextColor
                    : (hovered && this.hoverTextColor != null ? this.hoverTextColor
                    : (this.normalTextColor != null ? this.normalTextColor : 0xffffff));

                GuiDraw.drawCenteredString(this.font, Keys.getComboKeyName(this.keybind),
                    this.area.mx(), this.area.my() - GuiDraw.fontHeight(this.font) / 2, text);
            }

            this.drawGuiElement(context);
        }

        /**
         * Replicates the base {@link GuiElement#draw(GuiContext)} behavior
         * (keybinds, tooltip registration and children drawing) without
         * invoking the default keybind skin drawing.
         */
        private void drawGuiElement(GuiContext context)
        {
            if (this.keybinds != null && this.isEnabled())
            {
                this.keybinds.add(context, this.area.isInside(context));
            }

            if (this.tooltip != null)
            {
                if (this.area.isInside(context))
                {
                    context.tooltip.set(context, this);
                }
            }
            else if (this.hideTooltip || this.container)
            {
                if (this.area.isInside(context))
                {
                    context.resetTooltip();
                }
            }

            for (IGuiElement child : this.getChildren())
            {
                if (child.isVisible() && child.canBeDrawn(context.getViewport()))
                {
                    child.draw(context);
                }
            }
        }
    }

    private static int normalizeColor(int color)
    {
        return (color >>> 24) == 0 ? (0xff000000 | color) : color;
    }
}
