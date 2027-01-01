package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mappet.client.gui.utils.text.GuiText;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Text UI component.
 *
 * <p>This component allows you to input lots of text. This text can have multiple lines
 * and MinecraftClient's formatting using "[" symbol instead of section field. Beside that
 * this text component is resizable inside of column and row elements so it should
 * work perfectly with layouts.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#text(String)} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI().background();
 *        var scroll = ui.column(5, 10);
 *
 *        scroll.getCurrent().scroll().rxy(0.5, 0.5).w(200).rh(0.8).anchor(0.5);
 *
 *        var text = scroll.text("Lorem ipsum dolor sit amet,\n\n" +
 *            "consectetur adipiscing elit. Nullam sit amet luctus tellus. Sed posuere, orci quis vehicula mattis, orci nulla malesuada nunc, in mattis mi urna a quam. Mauris malesuada tempus molestie. Pellentesque in est quam. Sed iaculis dictum bibendum. Cras eleifend varius ligula, id luctus arcu ultricies a. Nam tincidunt mauris eu ligula sodales faucibus sed ut eros. Phasellus consectetur nec magna quis fermentum. Donec quis mauris tristique neque suscipit placerat. Etiam id laoreet ante. Maecenas finibus nec augue vitae convallis.\n\n" +
 *            "Donec at tortor nibh. Nunc quis nulla justo. Vestibulum lacinia quis sapien at euismod. Curabitur sed maximus sapien. Fusce sed dui at lectus venenatis volutpat ac ac sapien. Cras at tortor pellentesque, finibus nulla vitae, tristique ligula. Etiam porta elementum justo. Cras facilisis rutrum mauris ac consectetur. Aliquam ipsum dolor, accumsan et lacus malesuada, volutpat pretium odio. Donec sed purus vulputate, auctor nulla in, sagittis ipsum. Nam dolor tortor, consequat sit amet eleifend at, imperdiet at ligula. Aenean blandit sem sit amet ex vehicula consequat. Etiam feugiat condimentum sem, eget imperdiet augue mattis quis.");
 *
 *        c.getSubject().openUI(ui);
 *    }
 * }</pre>
 *
 * <p>Text components also support optional hover and disabled text colors and
 * explicit text shadow control inherited from {@link UILabelBaseComponent}:</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI().background();
 *     var text = ui.text("Hover me").id("message");
 *
 *     text.color(0xffffff).hoverColor(0xffff00).disabledColor(0x777777).shadow(false);
 *     text.textAnchor(0.5);
 *     text.rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UITextComponent extends UILabelBaseComponent
{
    public float textAnchor;

    /** Optional background color drawn behind the whole component frame. */
    public Integer background;

    /** Optional background color used while the mouse cursor hovers over this component. */
    public Integer hoverBackground;

    /** Optional background color used while this component is disabled. */
    public Integer disabledBackground;

    /** Horizontal inner padding in pixels applied to the wrapped text. */
    public int paddingX;

    /** Vertical inner padding in pixels applied to the wrapped text. */
    public int paddingY;

    /** Optional border color drawn around the component frame. */
    public Integer borderColor;

    /** Optional border color used while the mouse cursor hovers over this component. */
    public Integer hoverBorderColor;

    /** Optional border color used while this component is disabled. */
    public Integer disabledBorderColor;

    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /** Corner radius of the text component background and border in pixels, {@code 0} draws sharp corners. */
    public int radius = 0;

    /**
     * Change text's anchor point which determines where text will
     * be rendered relative to component's frame horizontally.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Position the text's content in the center of its frame
     *    uiContext.get("text").textAnchor(0.5);
     * }</pre>
     */
    public UITextComponent textAnchor(float anchor)
    {
        this.change("TextAnchor");

        this.textAnchor = anchor;

        return this;
    }

    /**
     * Set the background color drawn behind the whole text component frame.
     *
     * <pre>{@code
     * ui.text("Notice").background(0x88000000).padding(4);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UITextComponent background(int color)
    {
        this.change("Background");

        this.background = color;

        return this;
    }

    /**
     * Set the background color used while the mouse cursor hovers over this
     * text component. When not set, the normal background is used.
     *
     * <pre>{@code
     * ui.text("Notice").background(0x88000000).hoverBackground(0x883366cc);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UITextComponent hoverBackground(int color)
    {
        this.change("HoverBackground");

        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the background color used while this text component is disabled.
     * When not set, the normal background is used.
     *
     * <pre>{@code
     * ui.text("Notice").enabled(false).background(0x88000000).disabledBackground(0x88333333);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UITextComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");

        this.disabledBackground = color;

        return this;
    }

    /**
     * Set inner padding in pixels applied on all four sides of the text area.
     *
     * <pre>{@code
     * ui.text("Padded text").padding(6).textAnchor(0.5);}</pre>
     *
     * @param padding padding in pixels on all sides
     * @return this component
     */
    public UITextComponent padding(int padding)
    {
        return this.padding(padding, padding);
    }

    /**
     * Set horizontal and vertical inner padding in pixels applied to the text.
     *
     * <pre>{@code
     * ui.text("Padded text").padding(8, 4).textAnchor(0.5);}</pre>
     *
     * @param horizontal horizontal padding in pixels
     * @param vertical vertical padding in pixels
     * @return this component
     */
    public UITextComponent padding(int horizontal, int vertical)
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
     * ui.text("Framed").borderColor(0xffffffff).borderThickness(2);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UITextComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the border color used while the mouse cursor hovers over this
     * component.
     *
     * <pre>{@code
     * ui.text("Framed").borderColor(0xff555555).hoverBorderColor(0xffffffff);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UITextComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");

        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color used while this component is disabled.
     *
     * <pre>{@code
     * ui.text("Framed").enabled(false).borderColor(0xff555555).disabledBorderColor(0xff333333);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UITextComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");

        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once.
     *
     * <pre>{@code
     * ui.text("Framed").borderColors(0xff555555, 0xffffffff, 0xff333333);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UITextComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");

        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the thickness of the border drawn around this component in pixels.
     * Values below {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.text("Framed").borderColor(0xffffffff).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UITextComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius of the text component background and border in
     * pixels. Values are clamped to {@code 0..32}; {@code 0} draws sharp
     * corners.
     *
     * <pre>{@code ui.text("Notice").background(0x88000000).radius(6);}</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UITextComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Create the client-side GUI widget for this text component.
     *
     * <p>Called on the client by the UI framework with the current
     * {@code MinecraftClient} and UI context. The created text widget uses this
     * component's label and horizontal anchor and then receives the remaining
     * component properties. You normally create text components through
     * {@link IMappetUIBuilder#text(String)} instead of calling this method.</p>
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var text = ui.text("Hello, world!").id("message");
     *
     *     text.textAnchor(0.5).rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var text = ui.text("Hello, world!").id("message");
     *
     *     text.textAnchor(0.5).rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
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
        StyledText text = new StyledText(mc);
        GuiElement element = this.apply(text, context);

        this.applyTo(text);

        return element;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof StyledText text)
        {
            this.applyTo(text);
        }
    }

    /**
     * Internal helper that copies this component's label, horizontal anchor,
     * normal and hover text colors, shadow flag, padding, background, border
     * and disabled color onto the given styled text element.
     *
     * @param text styled text element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(StyledText text)
    {
        text.text(this.getLabel());
        text.anchorX(this.textAnchor);
        text.padding(Math.max(0, this.paddingX), Math.max(0, this.paddingY));
        text.color(this.getTextColorValue(), this.getTextShadowValue());

        if (this.hoverColor != null)
        {
            text.hoverColor(this.hoverColor);
        }

        text.disabledColor = this.disabledColor;
        text.normalBackground = this.background;
        text.hoverBackground = this.hoverBackground;
        text.disabledBackground = this.disabledBackground;
        text.borderColor = this.borderColor;
        text.hoverBorderColor = this.hoverBorderColor;
        text.disabledBorderColor = this.disabledBorderColor;
        text.borderThickness = Math.max(1, this.borderThickness);
        text.radius = Math.max(0, Math.min(32, this.radius));
    }

    /**
     * Serialize this text component's properties into the given NBT compound,
     * writing its horizontal text anchor under the {@code "TextAnchor"} key. Used
     * internally when the UI is sent between the server and client or stored in NBT.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var text = ui.text("Centered text").id("message");
     *
     *     // TextAnchor is serialized with the component's other properties
     *     text.textAnchor(0.5).rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var text = ui.text("Centered text").id("message");
     *
     *     // TextAnchor is serialized with the component's other properties
     *     text.textAnchor(0.5).rxy(0.5, 0.5).wh(200, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound to write this component's data into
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
        tag.putFloat("TextAnchor", this.textAnchor);
    }

    /**
     * Deserialize this text component's properties from the given NBT compound,
     * restoring its horizontal text anchor from the {@code "TextAnchor"} key when
     * present.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext != null && uiContext.getLast() === "center")
     *     {
     *         uiContext.get("message").textAnchor(0.5);
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     if (uiContext != null && uiContext.getLast() === "center")
     *     {
     *         uiContext.get("message").textAnchor(0.5);
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound to read this component's data from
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

        if (tag.contains("TextAnchor"))
        {
            this.textAnchor = tag.getFloat("TextAnchor");
        }
    }

    /**
     * Internal text element that keeps track of its configured colors and
     * temporarily switches to the disabled color while drawing when the element
     * is disabled, in addition to drawing optional background and border.
     */
    private class StyledText extends GuiText
    {
        private int baseColor = 0xffffff;
        private int baseHoverColor = 0xffffff;
        private boolean baseShadow = true;
        private Integer disabledColor;
        private Integer normalBackground;
        private Integer hoverBackground;
        private Integer disabledBackground;
        private Integer borderColor;
        private Integer hoverBorderColor;
        private Integer disabledBorderColor;
        private int borderThickness = 1;
        /** Corner radius of the text component background and border in pixels. */
        public int radius;

        public StyledText(MinecraftClient mc)
        {
            super(mc);
        }

        @Override
        public StyledText color(int color, boolean shadow)
        {
            this.baseColor = color;
            this.baseHoverColor = color;
            this.baseShadow = shadow;
            super.color(color, shadow);

            return this;
        }

        @Override
        public StyledText hoverColor(int color)
        {
            this.baseHoverColor = color;
            super.hoverColor(color);

            return this;
        }

        @Override
        public void draw(GuiContext context)
        {
            boolean disabled = !this.isEnabled();
            boolean hovered = this.area.isInside(context);
            DrawContext draw = context.drawContext;

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                Integer background = GuiUIUtils.stateColor(this.normalBackground, this.hoverBackground,
                    this.disabledBackground, disabled, hovered);

                if (background != null)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(background), this.radius);
                }
            }

            if (disabled && this.disabledColor != null)
            {
                super.color(this.disabledColor, this.baseShadow);
                super.hoverColor(this.disabledColor);

                try
                {
                    super.draw(context);
                }
                finally
                {
                    super.color(this.baseColor, this.baseShadow);
                    super.hoverColor(this.baseHoverColor);
                }
            }
            else
            {
                super.draw(context);
            }

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                    this.disabledBorderColor, disabled, hovered);

                if (border != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(border), Math.max(1, this.borderThickness), this.radius);
                }
            }
        }
    }

    private static int normalizeColor(int color)
    {
        return (color >>> 24) == 0 ? (0xff000000 | color) : color;
    }
}
