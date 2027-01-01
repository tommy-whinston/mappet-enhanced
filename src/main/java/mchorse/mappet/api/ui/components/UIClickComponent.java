package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.api.ui.utils.GuiClick;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Click area component.
 *
 * <p>This component doesn't display anything but rather acts as a special
 * user input field. When an ID is assigned and users clicks on the component's
 * bounds, this component will be sending a NBT list containing 5 floats:</p>
 *
 * <ul>
 *     <li>Index <code>0</code> = X coordinate relative to click area's frame.</li>
 *     <li>Index <code>1</code> = Y coordinate relative to click area's frame.</li>
 *     <li>Index <code>2</code> = X factor (0..1) how far into the click area's width (<code>0</code> being left edge, <code>1</code> being the right edge).</li>
 *     <li>Index <code>3</code> = Y factor (0..1) how far into the click area's height (<code>0</code> being top edge, <code>1</code> being the bottom edge).</li>
 *     <li>Index <code>4</code> = Mouse button (<code>0</code> is left button, <code>1</code> is right button, <code>2</code> is middle button, etc.).</li>
 * </ul>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#click()} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI(c, "handler").background();
 *        var click = ui.click().id("click");
 *        var backdrop = ui.graphics().id("backdrop");
 *
 *        backdrop.rxy(0.5, 0.5).wh(300, 150).anchor(0.5);
 *        backdrop.rect(0, 0, 300, 150, 0x88000000);
 *        click.rxy(0.5, 0.5).wh(300, 150).anchor(0.5);
 *        c.getSubject().openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *        var data = uiContext.getData();
 *
 *        if (uiContext.getLast() === "click")
 *        {
 *            // Math.floor just in case there are precision issues
 *            var list = data.getList("click");
 *            var x = Math.floor(list.getFloat(0));
 *            var y = Math.floor(list.getFloat(1));
 *            var fx = list.getFloat(2);
 *            var fy = list.getFloat(3);
 *            var button = Math.floor(list.getFloat(4));
 *
 *            // Draw random rectangle on the back drop
 *            if (button === 0)
 *            {
 *                var backdrop = uiContext.get("backdrop");
 *
 *                backdrop.rect(x - 10, y - 10, 20, 20, 0xff000000 + Math.floor(Math.random() * 0xffffff));
 *            }
 *        }
 *    }
 * }</pre>
 */
public class UIClickComponent extends UIComponent
{
    /** Optional click area background color in ARGB format. */
    public Integer background;

    /** Optional click area background color on hover in ARGB format. */
    public Integer hoverBackground;

    /** Optional click area background color when disabled in ARGB format. */
    public Integer disabledBackground;

    /** Optional click area background color while the mouse button is held down. */
    public Integer pressedBackground;

    /** Optional normal border color in ARGB format. */
    public Integer borderColor;

    /** Optional border color on hover in ARGB format. */
    public Integer hoverBorderColor;

    /** Optional border color when disabled in ARGB format. */
    public Integer disabledBorderColor;

    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /** Corner radius of the click area background and border in pixels, {@code 0} draws sharp corners. */
    public int radius = 0;

    /**
     * Set the click area background color in ARGB ({@code 0xAARRGGBB}) format.
     * By default the click area is transparent and only captures clicks.
     *
     * <pre>{@code
     * ui.click().id("click").background(0x44000000).borderColor(0xffffffff);
     * }</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UIClickComponent background(int color)
    {
        this.change("Background");
        this.background = color;

        return this;
    }

    /**
     * Set the click area background color while the mouse cursor hovers over
     * it, in ARGB ({@code 0xAARRGGBB}) format.
     *
     * <pre>{@code
     * ui.click().background(0x44000000).hoverBackground(0x66ffffff);
     * }</pre>
     *
     * @param color hover background ARGB color
     * @return this component
     */
    public UIClickComponent hoverBackground(int color)
    {
        this.change("HoverBackground");
        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the click area background color while the component is disabled.
     *
     * <pre>{@code
     * ui.click().background(0x44000000).disabledBackground(0x22000000).enabled(false);
     * }</pre>
     *
     * @param color disabled background ARGB color
     * @return this component
     */
    public UIClickComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");
        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the click area background color while the mouse button is pressed
     * down over it. When not set, the hover or normal background is used.
     *
     * <pre>{@code
     * ui.click().background(0x44000000).pressedBackground(0xaa3355aa);
     * }</pre>
     *
     * @param color pressed background ARGB color
     * @return this component
     */
    public UIClickComponent pressedBackground(int color)
    {
        this.change("PressedBackground");
        this.pressedBackground = color;

        return this;
    }

    /**
     * Set the normal border color in ARGB ({@code 0xAARRGGBB}) format.
     *
     * <pre>{@code
     * ui.click().borderColor(0xffffffff).borderThickness(2);
     * }</pre>
     *
     * @param color normal border ARGB color
     * @return this component
     */
    public UIClickComponent borderColor(int color)
    {
        this.change("BorderColor");
        this.borderColor = color;

        return this;
    }

    /**
     * Set the border color while the mouse cursor hovers over the click area.
     *
     * <pre>{@code
     * ui.click().borderColors(0xff555555, 0xffffffff, 0xff333333);
     * }</pre>
     *
     * @param color hover border ARGB color
     * @return this component
     */
    public UIClickComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");
        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color while the component is disabled.
     *
     * <pre>{@code
     * ui.click().borderColor(0xff555555).disabledBorderColor(0xff333333);
     * }</pre>
     *
     * @param color disabled border ARGB color
     * @return this component
     */
    public UIClickComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");
        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once.
     *
     * <pre>{@code
     * ui.click().borderColors(0xff555555, 0xffffffff, 0xff333333);
     * }</pre>
     *
     * @param normal normal border ARGB color
     * @param hover hover border ARGB color
     * @param disabled disabled border ARGB color
     * @return this component
     */
    public UIClickComponent borderColors(int normal, int hover, int disabled)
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
     * ui.click().borderColor(0xffffffff).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UIClickComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius of the click area background and border in pixels.
     * Values are clamped to {@code 0..32}; {@code 0} draws sharp corners.
     *
     * <pre>{@code ui.click().background(0x44000000).borderColor(0xffffffff).radius(6);}</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UIClickComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Create the underlying client-side click area GUI element for the given
     * Minecraft client and UI context. This internal client method is called
     * when the UI screen is built and returns the click area configured with
     * this component's layout and bounds.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var click = ui.click().id("click");
     *
     *     click.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var data = uiContext.getData();
     *
     *     if (uiContext.getLast() === "click")
     *     {
     *         var list = data.getList("click");
     *
     *         c.send("Clicked at " + Math.floor(list.getFloat(0)) + ", " + Math.floor(list.getFloat(1)));
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var click = ui.click().id("click");
     *
     *     click.rxy(0.5, 0.5).wh(200, 100).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *     var data = uiContext.getData();
     *
     *     if (uiContext.getLast() === "click")
     *     {
     *         var list = data.getList("click");
     *
     *         c.send("Clicked at " + Math.floor(list.getFloat(0)) + ", " + Math.floor(list.getFloat(1)));
     *     }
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
        return this.apply(new StyledClickElement(mc, this, context), context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof StyledClickElement click)
        {
            click.radius = Math.max(0, Math.min(32, this.radius));
        }
        /* The rest of the style properties are read directly from the component
           by StyledClickElement#draw, so only the radius copy is refreshed here. */
    }

    /**
     * Write this click component's default placeholder data into the given NBT
     * compound under the component's ID. When the component has an ID, a list
     * of five zero floats is stored so the UI handler receives click
     * coordinates and the mouse button fields.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var click = ui.click().id("click");
     *     var tag = mappet.createCompound();
     *
     *     click.populateData(tag.getNbtCompound());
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
            NbtList list = new NbtList();

            list.add(NbtFloat.of(0));
            list.add(NbtFloat.of(0));
            list.add(NbtFloat.of(0));
            list.add(NbtFloat.of(0));
            list.add(NbtFloat.of(0));

            tag.put(this.id, list);
        }
    }

    /**
     * Serialize the click area's styling and click data into NBT.
     * This method is internal and used by the UI component data pipeline.
     *
     * @param tag NBT compound to write into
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
        if (this.pressedBackground != null)
        {
            tag.putInt("PressedBackground", this.pressedBackground);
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
    }

    /**
     * Deserialize the click area's styling and click data from NBT.
     * This method is internal and used by the UI component data pipeline.
     *
     * @param tag NBT compound to read from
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
        if (tag.contains("PressedBackground"))
        {
            this.pressedBackground = tag.getInt("PressedBackground");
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
    }

    @Environment(EnvType.CLIENT)
    private class StyledClickElement extends GuiClick
    {
        private boolean pressed;
        /** Corner radius of the click area background and border in pixels. */
        public int radius;

        public StyledClickElement(MinecraftClient mc, UIClickComponent component, UIContext context)
        {
            super(mc, component, context);

            this.radius = Math.max(0, Math.min(32, component.radius));
        }

        @Override
        public boolean mouseClicked(GuiContext context)
        {
            boolean clicked = super.mouseClicked(context);

            if (clicked)
            {
                this.pressed = true;
            }

            return clicked;
        }

        @Override
        public void mouseReleased(GuiContext context)
        {
            this.pressed = false;
            super.mouseReleased(context);
        }

        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;
            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.area.isInside(context);

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                Integer bg;

                if (disabled)
                {
                    bg = UIClickComponent.this.disabledBackground != null
                        ? UIClickComponent.this.disabledBackground : UIClickComponent.this.background;
                }
                else if (this.pressed)
                {
                    bg = UIClickComponent.this.pressedBackground != null
                        ? UIClickComponent.this.pressedBackground
                        : (UIClickComponent.this.hoverBackground != null
                            ? UIClickComponent.this.hoverBackground : UIClickComponent.this.background);
                }
                else
                {
                    bg = GuiUIUtils.stateColor(UIClickComponent.this.background,
                        UIClickComponent.this.hoverBackground, UIClickComponent.this.disabledBackground,
                        disabled, hovered);
                }

                if (bg != null)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalize(bg), this.radius);
                }

                Integer border = GuiUIUtils.stateColor(UIClickComponent.this.borderColor,
                    UIClickComponent.this.hoverBorderColor, UIClickComponent.this.disabledBorderColor,
                    disabled, hovered);

                if (border != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalize(border), Math.max(1, UIClickComponent.this.borderThickness), this.radius);
                }
            }

            super.draw(context);
        }

        private int normalize(int color)
        {
            return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
        }
    }
}
