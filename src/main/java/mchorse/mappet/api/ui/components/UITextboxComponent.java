package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.utils.TextUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Textbox UI component.
 *
 * <p>This component allows users to input a text line (for multi-line input
 * use {@link UITextareaComponent} component). This could be used to request
 * the player to input names.</p>
 *
 * <p>The value that gets written to UI context's data (if ID is present) is
 * the string that user typed into the component.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#textbox()} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI(c, "handler").background();
 *        var textbox = ui.textbox().id("textbox").tooltip("Enter your name:");
 *
 *        textbox.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
 *        c.getSubject().openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *        var data = uiContext.getData();
 *
 *        if (uiContext.getLast() === "textbox")
 *        {
 *            c.getSubject().send("Your name is: " + data.getString("textbox"));
 *        }
 *    }
 * }</pre>
 */
public class UITextboxComponent extends UILabelBaseComponent
{
    public int maxLength = 32;

    /** Optional custom background color of the textbox frame. */
    public Integer background;

    /** Optional background color used while the mouse cursor hovers over the textbox. */
    public Integer hoverBackground;

    /** Optional background color used while the textbox is disabled. */
    public Integer disabledBackground;

    /** Optional border color drawn around the textbox frame. */
    public Integer borderColor;

    /** Optional border color used while the mouse cursor hovers over the textbox. */
    public Integer hoverBorderColor;

    /** Optional border color used while the textbox is disabled. */
    public Integer disabledBorderColor;

    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /** Corner radius in pixels of the background and border, clamped to {@code 0..32}. Zero draws sharp rectangular corners. */
    public int radius = 0;

    /** Placeholder text displayed inside the field while it is empty. */
    public String placeholder = "";

    /** RGB color of the placeholder text. */
    public int placeholderColor = 0x808080;

    /** Horizontal inner padding in pixels. */
    public int paddingX;

    /** Vertical inner padding in pixels. */
    public int paddingY;

    /**
     * Change component's max length (how many character max can be inputted).
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("textbox").maxLength(68);
     * }</pre>
     */
    public UITextboxComponent maxLength(int maxLength)
    {
        this.change("MaxLength");

        this.maxLength = maxLength;

        return this;
    }

    /**
     * Disable textbox's background.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("textbox").noBackground();
     * }</pre>
     */
    public UITextboxComponent noBackground()
    {
        this.change("HasBackground");

        this.hasBackground = false;

        return this;
    }

    /**
     * Set a custom background color for this textbox. Unlike the default
     * vanilla field background, this color can be any ARGB value. Calling this
     * method also enables the background if it was previously disabled.
     *
     * <pre>{@code
     * ui.textbox().background(0xaa1e1e1e).borderColor(0xff777777);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UITextboxComponent background(int color)
    {
        this.change("Background", "HasBackground");

        this.background = color;
        this.hasBackground = true;

        return this;
    }

    /**
     * Set the background color used while the mouse cursor hovers over this
     * textbox. When not set, the normal background is used.
     *
     * <pre>{@code
     * ui.textbox().background(0xaa1e1e1e).hoverBackground(0xaa2e3e55);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UITextboxComponent hoverBackground(int color)
    {
        this.change("HoverBackground");

        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the background color used while this textbox is disabled. When not
     * set, the normal background is used.
     *
     * <pre>{@code
     * ui.textbox().enabled(false).background(0xaa1e1e1e).disabledBackground(0xaa111111);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UITextboxComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");

        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the color of the border drawn around the textbox frame.
     *
     * <pre>{@code
     * ui.textbox().borderColor(0xffffffff).borderThickness(2);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UITextboxComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the border color used while the mouse cursor hovers over this textbox.
     *
     * <pre>{@code
     * ui.textbox().borderColor(0xff555555).hoverBorderColor(0xffffffff);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UITextboxComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");

        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color used while this textbox is disabled.
     *
     * <pre>{@code
     * ui.textbox().enabled(false).borderColor(0xff555555).disabledBorderColor(0xff333333);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UITextboxComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");

        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once.
     *
     * <pre>{@code
     * ui.textbox().borderColors(0xff555555, 0xffffffff, 0xff333333);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UITextboxComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");

        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the thickness of the border drawn around this textbox in pixels.
     * Values below {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.textbox().borderColor(0xffffffff).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UITextboxComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius in pixels of the textbox background and border.
     * Values are clamped to the range from {@code 0} to {@code 32};
     * {@code 0} draws sharp rectangular corners.
     *
     * <pre>{@code
     * ui.textbox().id("name").background(0xaa1e1e1e).borderColor(0xff777777).radius(4);
     * }</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UITextboxComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set placeholder text shown inside the textbox while its value is empty.
     *
     * <pre>{@code
     * ui.textbox().id("name").placeholder("Enter your name...");}</pre>
     *
     * @param placeholder placeholder text, or null/empty to remove it
     * @return this component
     */
    public UITextboxComponent placeholder(String placeholder)
    {
        this.change("Placeholder");

        this.placeholder = placeholder == null ? "" : placeholder;

        return this;
    }

    /**
     * Set the RGB color of the placeholder text.
     *
     * <pre>{@code
     * ui.textbox().placeholder("Enter your name...").placeholderColor(0xaaaaaa);}</pre>
     *
     * @param color RGB color of the placeholder text
     * @return this component
     */
    public UITextboxComponent placeholderColor(int color)
    {
        this.change("PlaceholderColor");

        this.placeholderColor = color;

        return this;
    }

    /**
     * Set inner padding in pixels applied on all four sides of the textbox
     * field content.
     *
     * <pre>{@code
     * ui.textbox().padding(4);}</pre>
     *
     * @param padding padding in pixels on all sides
     * @return this component
     */
    public UITextboxComponent padding(int padding)
    {
        return this.padding(padding, padding);
    }

    /**
     * Set horizontal and vertical inner padding in pixels applied to the
     * textbox field content.
     *
     * <pre>{@code
     * ui.textbox().padding(6, 2);}</pre>
     *
     * @param horizontal horizontal padding in pixels
     * @param vertical vertical padding in pixels
     * @return this component
     */
    public UITextboxComponent padding(int horizontal, int vertical)
    {
        this.change("PaddingX", "PaddingY");

        this.paddingX = Math.max(0, horizontal);
        this.paddingY = Math.max(0, vertical);

        return this;
    }

    @Override
    @DiscardMethod
    protected int getDefaultUpdateDelay()
    {
        return UIComponent.DELAY;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        StyledTextElement text = (StyledTextElement) element;

        if (key.equals("Label"))
        {
            text.setText(this.label);
        }
        else if (key.equals("MaxLength"))
        {
            text.field.setMaxStringLength(this.maxLength);
        }

        this.applyTo(text);
    }

    /**
     * Internal helper that copies this component's max length, background,
     * border, corner radius, padding, placeholder and hover/disabled text
     * colors onto the styled text element.
     *
     * @param text styled textbox element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(StyledTextElement text)
    {
        text.hasBackground = this.hasBackground;
        text.normalBackground = this.background;
        text.hoverBackground = this.hoverBackground;
        text.disabledBackground = this.disabledBackground;
        text.borderColor = this.borderColor;
        text.hoverBorderColor = this.hoverBorderColor;
        text.disabledBorderColor = this.disabledBorderColor;
        text.borderThickness = Math.max(1, this.borderThickness);
        text.radius = Math.max(0, Math.min(32, this.radius));
        text.placeholder = this.placeholder == null ? "" : TextUtils.processColoredText(this.placeholder);
        text.placeholderColor = this.placeholderColor;
        text.paddingX = Math.max(0, this.paddingX);
        text.paddingY = Math.max(0, this.paddingY);
        text.hoverTextColor = this.hoverColor;
        text.disabledTextColor = this.disabledColor;
        text.field.setMaxStringLength(this.maxLength);
        text.applyStyle();
    }

    /**
     * Create the client-side GUI widget for this textbox component.
     *
     * <p>Called on the client by the UI framework with the current
     * {@code MinecraftClient} and UI context. The created text field uses this
     * component's max length, label and background, and writes the typed text
     * into the UI context's data under this component's ID. You normally create
     * textbox components through {@link IMappetUIBuilder#textbox(String, int)}
     * instead of calling this method.</p>
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var textbox = ui.textbox("", 32).id("name").tooltip("Enter your name");
     *
     *     textbox.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var textbox = ui.textbox("", 32).id("name").tooltip("Enter your name");
     *
     *     textbox.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param client Minecraft client instance
     * @param context UI context that receives the typed text
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        StyledTextElement element = new StyledTextElement(mc, this.maxLength, (t) ->
        {
            if (!this.id.isEmpty())
            {
                context.data.putString(this.id, t);
                context.dirty(this.id, this.updateDelay);
            }
        });

        element.setText(this.label);
        this.applyTo(element);

        return this.apply(element, context);
    }

    /**
     * Populate this component's default value into the UI data compound. If
     * this textbox has an ID, its current text is written under that ID so the
     * handler script receives the default value when the UI is opened with
     * default data population enabled.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var name = ui.textbox("Steve", 32).id("name");
     *
     *     name.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui, true);
     * }
     *
     * function handler(c)
     * {
     *     var data = c.getSubject().getUIContext().getData();
     *
     *     c.send("Name: " + data.getString("name"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var name = ui.textbox("Steve", 32).id("name");
     *
     *     name.rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui, true);
     * }
     *
     * function handler(c)
     * {
     *     var data = c.getClient().getUIContext().getData();
     *
     *     c.send("Name: " + data.getString("name"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound representing the UI data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putString(this.id, this.label);
        }
    }

    /**
     * Serialize this textbox component's properties into the given NBT
     * compound, writing its maximum length under the {@code "MaxLength"} key
     * and its corner radius under the {@code "Radius"} key. Used internally
     * when the UI is sent between the server and client or stored in NBT.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var name = ui.textbox("", 32).id("name");
     *
     *     // MaxLength is serialized with the component's other properties
     *     name.maxLength(68).rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var name = ui.textbox("", 32).id("name");
     *
     *     // MaxLength is serialized with the component's other properties
     *     name.maxLength(68).rxy(0.5, 0.5).wh(160, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound to write this component's data into
     */
    @Override
    @DiscardMethod
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("MaxLength", this.maxLength);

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

        tag.putString("Placeholder", this.placeholder == null ? "" : this.placeholder);
        tag.putInt("PlaceholderColor", this.placeholderColor);
        tag.putInt("PaddingX", this.paddingX);
        tag.putInt("PaddingY", this.paddingY);
    }

    /**
     * Deserialize this textbox component's properties from the given NBT
     * compound, restoring its maximum length from the {@code "MaxLength"} key
     * and its corner radius from the {@code "Radius"} key when present.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext !== null && uiContext.getLast() === "name")
     *     {
     *         uiContext.get("name").maxLength(68);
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
     *     if (uiContext !== null && uiContext.getLast() === "name")
     *     {
     *         uiContext.get("name").maxLength(68);
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound to read this component's data from
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("MaxLength"))
        {
            this.maxLength = tag.getInt("MaxLength");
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
        if (tag.contains("Placeholder"))
        {
            this.placeholder = tag.getString("Placeholder");
        }
        if (tag.contains("PlaceholderColor"))
        {
            this.placeholderColor = tag.getInt("PlaceholderColor");
        }
        if (tag.contains("PaddingX"))
        {
            this.paddingX = Math.max(0, tag.getInt("PaddingX"));
        }
        if (tag.contains("PaddingY"))
        {
            this.paddingY = Math.max(0, tag.getInt("PaddingY"));
        }
    }

    /**
     * Styled single-line textbox element adding custom background, border,
     * padding, placeholder and state-aware text colors.
     */
    @Environment(EnvType.CLIENT)
    private class StyledTextElement extends GuiTextElement
    {
        public boolean hasBackground = true;
        public Integer normalBackground;
        public Integer hoverBackground;
        public Integer disabledBackground;
        public Integer borderColor;
        public Integer hoverBorderColor;
        public Integer disabledBorderColor;
        public int borderThickness = 1;
        public int radius = 0;
        public String placeholder = "";
        public int placeholderColor = 0x808080;
        public int paddingX;
        public int paddingY;
        public Integer hoverTextColor;
        public Integer disabledTextColor;
        private int baseTextColor = 0xe0e0e0;

        StyledTextElement(MinecraftClient mc, int maxLength, java.util.function.Consumer<String> callback)
        {
            super(mc, maxLength, callback);
        }

        /**
         * Sets the textbox text color and remembers it for hover restoration.
         *
         * <pre>{@code
         * textbox.setColor(0xffffff, true);
         * }</pre>
         *
         * @param color RGB text color
         * @param shadow text shadow flag (delegated to McLib)
         */
        @Override
        public void setColor(int color, boolean shadow)
        {
            this.baseTextColor = color;
            super.setColor(color, shadow);
        }

        /**
         * Recalculates the underlying text field position and applies padding.
         *
         * <pre>{@code
         * textbox.resize();
         * }</pre>
         */
        @Override
        public void resize()
        {
            super.resize();

            boolean roundedDefault = this.hasBackground && !this.hasCustomBackground() && this.radius > 0;
            int x;
            int y;
            int w;
            int h;

            if (this.field.getEnableBackgroundDrawing() || roundedDefault)
            {
                x = this.area.x + 1;
                y = this.area.y + 1;
                w = Math.max(1, this.area.w - 2);
                h = Math.max(1, this.area.h - 2);

                /* The rounded replacement background disables the vanilla
                   field background, so preserve its 4px horizontal margins. */
                if (!this.field.getEnableBackgroundDrawing())
                {
                    x += 4;
                    w = Math.max(1, w - 8);
                }
            }
            else
            {
                x = this.area.x;
                y = this.area.y;
                w = Math.max(1, this.area.w);
                h = Math.max(1, this.area.h);
            }

            /* Horizontal padding keeps text away from the border, while the
               whole inner height stays clickable and vertically centered by
               the text field itself. */
            x += this.paddingX;
            w = Math.max(1, w - this.paddingX * 2);

            this.field.x = x;
            this.field.y = y;
            this.field.width = w;
            this.field.height = h;
        }

        private boolean hasCustomBackground()
        {
            return this.normalBackground != null || this.hoverBackground != null
                || this.disabledBackground != null;
        }

        /**
         * Synchronizes background rendering mode and field layout after style
         * properties changed.
         */
        private void applyStyle()
        {
            boolean defaultBackground = this.hasBackground && !this.hasCustomBackground();

            /* When rounded corners are requested the vanilla square field
               background is replaced by a rounded fill drawn in draw(). */
            this.field.setEnableBackgroundDrawing(defaultBackground && this.radius <= 0);

            if (this.disabledTextColor != null)
            {
                this.field.setDisabledTextColour(this.disabledTextColor);
            }

            this.resize();
        }

        /**
         * Draws the textbox with optional custom background, placeholder,
         * border and hovered text color.
         *
         * <pre>{@code
         * textbox.draw(context);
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

            if (this.hasBackground && draw != null && this.area.w > 0 && this.area.h > 0)
            {
                Integer bg = GuiUIUtils.stateColor(this.normalBackground, this.hoverBackground,
                    this.disabledBackground, disabled, hovered);

                if (bg != null)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(bg), this.radius);
                }
                else if (this.hasCustomBackground() || this.radius > 0)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        0xffa0a0a0, this.radius);

                    if (this.area.w > 2 && this.area.h > 2)
                    {
                        GuiUIUtils.fillRounded(draw, this.area.x + 1, this.area.y + 1, this.area.ex() - 1,
                            this.area.ey() - 1, 0xff000000, Math.max(0, this.radius - 1));
                    }
                }
            }

            boolean swapped = false;

            if (!disabled && hovered && this.hoverTextColor != null)
            {
                this.field.setTextColor(this.hoverTextColor);
                swapped = true;
            }

            try
            {
                super.draw(context);
            }
            finally
            {
                if (swapped)
                {
                    this.field.setTextColor(this.baseTextColor);
                }
            }

            if (draw != null && this.placeholder != null && !this.placeholder.isEmpty()
                && this.field.getText().isEmpty() && !this.field.isFocused()
                && this.area.w > 0 && this.area.h > 0)
            {
                int textX = this.field.x + (this.field.getEnableBackgroundDrawing() ? 4 : 0);
                int textY = this.field.y + (this.field.height - 8) / 2;

                GuiDraw.drawString(this.font, this.placeholder, textX, textY, this.placeholderColor, false);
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
