package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mappet.client.gui.utils.text.GuiMultiTextElement;
import mchorse.mappet.client.gui.utils.text.TextLine;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.utils.TextUtils;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import org.lwjgl.input.Keyboard;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Text area UI component.
 *
 * <p>This component allows users to input multiple lines of text (for single-line
 * input use {@link UITextboxComponent} component). This could be used to let players
 * input a multi-line description about themselves.</p>
 *
 * <p>The value that gets written to UI context's data (if ID is present) is
 * the multi-line string that user typed into the component.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#textarea(String)} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var s = c.getSubject();
 *        var story = s.getStates().getString("story");
 *        var ui = mappet.createUI(c, "handler").background();
 *        var textarea = ui.textarea(story).id("textarea").tooltip("Tell us your story...");
 *
 *        // Don't send updates too often, only half a second after the player
 *        // stopped typing into a text area
 *        textarea.updateDelay(500);
 *        textarea.rxy(0.5, 0.5).wh(300, 200).anchor(0.5);
 *        s.openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *        var data = uiContext.getData();
 *
 *        if (uiContext.getLast() === "textarea")
 *        {
 *            // Write down the input
 *            c.getSubject().getStates().putString("story", data.getString("textarea"));
 *        }
 *    }
 * }</pre>
 */
public class UITextareaComponent extends UILabelBaseComponent
{
    /** Optional custom background color of the textarea frame. */
    public Integer background;

    /** Optional background color used while the mouse cursor hovers over the textarea. */
    public Integer hoverBackground;

    /** Optional background color used while the textarea is disabled. */
    public Integer disabledBackground;

    /** Optional border color drawn around the textarea frame. */
    public Integer borderColor;

    /** Optional border color used while the mouse cursor hovers over the textarea. */
    public Integer hoverBorderColor;

    /** Optional border color used while the textarea is disabled. */
    public Integer disabledBorderColor;

    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /** Corner radius in pixels of the background and border, clamped to {@code 0..32}. Zero draws sharp rectangular corners. */
    public int radius = 0;

    /** Placeholder text displayed inside the textarea while it is empty. */
    public String placeholder = "";

    /** RGB color of the placeholder text. */
    public int placeholderColor = 0x808080;

    /** Inner padding in pixels on all sides of the text content. */
    public int padding = 10;

    /**
     * Maximum number of characters allowed in the textarea. A negative value
     * (default {@code -1}) means unlimited.
     */
    public int maxLength = -1;

    /** Horizontal scroll offset in pixels. */
    public int scrollX;

    /** Vertical scroll offset in pixels. */
    public int scrollY;

    /**
     * Disable textarea's background.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    uiContext.get("textarea").noBackground();
     * }</pre>
     */
    public UITextareaComponent noBackground()
    {
        this.change("HasBackground");

        this.hasBackground = false;

        return this;
    }

    /**
     * Set a custom background color for this textarea. Calling this method
     * also enables the background if it was previously disabled.
     *
     * <pre>{@code
     * ui.textarea("Notes").background(0xaa1e1e1e).borderColor(0xff777777);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UITextareaComponent background(int color)
    {
        this.change("Background", "HasBackground");

        this.background = color;
        this.hasBackground = true;

        return this;
    }

    /**
     * Set the background color used while the mouse cursor hovers over this
     * textarea. When not set, the normal background is used.
     *
     * <pre>{@code
     * ui.textarea("Notes").background(0xaa1e1e1e).hoverBackground(0xaa2e3e55);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UITextareaComponent hoverBackground(int color)
    {
        this.change("HoverBackground");

        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the background color used while this textarea is disabled. When not
     * set, the normal background is used.
     *
     * <pre>{@code
     * ui.textarea("Notes").enabled(false).background(0xaa1e1e1e).disabledBackground(0xaa111111);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UITextareaComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");

        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the color of the border drawn around the textarea frame.
     *
     * <pre>{@code
     * ui.textarea("Notes").borderColor(0xffffffff).borderThickness(2);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UITextareaComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the border color used while the mouse cursor hovers over this textarea.
     *
     * <pre>{@code
     * ui.textarea("Notes").borderColor(0xff555555).hoverBorderColor(0xffffffff);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UITextareaComponent hoverBorderColor(int color)
    {
        this.change("HoverBorderColor");

        this.hoverBorderColor = color;

        return this;
    }

    /**
     * Set the border color used while this textarea is disabled.
     *
     * <pre>{@code
     * ui.textarea("Notes").enabled(false).borderColor(0xff555555).disabledBorderColor(0xff333333);}</pre>
     *
     * @param color RGB or ARGB border color
     * @return this component
     */
    public UITextareaComponent disabledBorderColor(int color)
    {
        this.change("DisabledBorderColor");

        this.disabledBorderColor = color;

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once.
     *
     * <pre>{@code
     * ui.textarea("Notes").borderColors(0xff555555, 0xffffffff, 0xff333333);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UITextareaComponent borderColors(int normal, int hover, int disabled)
    {
        this.change("BorderColor", "HoverBorderColor", "DisabledBorderColor");

        this.borderColor = normal;
        this.hoverBorderColor = hover;
        this.disabledBorderColor = disabled;

        return this;
    }

    /**
     * Set the thickness of the border drawn around this textarea in pixels.
     * Values below {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.textarea("Notes").borderColor(0xffffffff).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UITextareaComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius in pixels of the textarea background and border.
     * Values are clamped to the range from {@code 0} to {@code 32};
     * {@code 0} draws sharp rectangular corners.
     *
     * <pre>{@code
     * ui.textarea("Notes").background(0xaa1e1e1e).borderColor(0xff777777).radius(4);
     * }</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UITextareaComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set placeholder text shown inside the textarea while it is empty.
     *
     * <pre>{@code
     * ui.textarea("").id("notes").placeholder("Write your notes here...");}</pre>
     *
     * @param placeholder placeholder text, or null/empty to remove it
     * @return this component
     */
    public UITextareaComponent placeholder(String placeholder)
    {
        this.change("Placeholder");

        this.placeholder = placeholder == null ? "" : placeholder;

        return this;
    }

    /**
     * Set the RGB color of the placeholder text.
     *
     * <pre>{@code
     * ui.textarea("").placeholder("Write your notes here...").placeholderColor(0xaaaaaa);}</pre>
     *
     * @param color RGB color of the placeholder text
     * @return this component
     */
    public UITextareaComponent placeholderColor(int color)
    {
        this.change("PlaceholderColor");

        this.placeholderColor = color;

        return this;
    }

    /**
     * Set inner padding in pixels on all sides of the text content.
     *
     * <pre>{@code
     * ui.textarea("Notes").padding(4);}</pre>
     *
     * @param padding padding in pixels, clamped to at least 0
     * @return this component
     */
    public UITextareaComponent padding(int padding)
    {
        this.change("Padding");

        this.padding = Math.max(0, padding);

        return this;
    }

    /**
     * Set the maximum number of characters the user can enter. A negative
     * value disables the limit.
     *
     * <pre>{@code
     * ui.textarea("").maxLength(256);}</pre>
     *
     * @param maxLength maximum character count, or a negative value for unlimited
     * @return this component
     */
    public UITextareaComponent maxLength(int maxLength)
    {
        this.change("MaxLength");

        this.maxLength = maxLength;

        return this;
    }

    /**
     * Set the initial horizontal and vertical scroll offsets in pixels.
     *
     * <pre>{@code
     * ui.textarea("Line 1\nLine 2\nLine 3").scroll(0, 12);}</pre>
     *
     * @param x horizontal scroll offset in pixels
     * @param y vertical scroll offset in pixels
     * @return this component
     */
    public UITextareaComponent scroll(int x, int y)
    {
        this.change("ScrollX", "ScrollY");

        this.scrollX = Math.max(0, x);
        this.scrollY = Math.max(0, y);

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

        if (key.equals("Label"))
        {
            ((GuiMultiTextElement) element).setText(this.label);
        }

        if (element instanceof StyledTextAreaElement textarea)
        {
            this.applyTo(textarea);
        }
    }

    /**
     * Internal helper that copies this component's background, border,
     * corner radius, padding, placeholder, max length, scroll and
     * hover/disabled colors onto the given styled textarea element.
     *
     * @param element styled textarea element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(StyledTextAreaElement element)
    {
        element.background(this.hasBackground);
        element.normalBackground = this.background;
        element.hoverBackground = this.hoverBackground;
        element.disabledBackground = this.disabledBackground;
        element.borderColor = this.borderColor;
        element.hoverBorderColor = this.hoverBorderColor;
        element.disabledBorderColor = this.disabledBorderColor;
        element.borderThickness = Math.max(1, this.borderThickness);
        element.radius = Math.max(0, Math.min(32, this.radius));
        element.placeholder = this.placeholder == null ? "" : TextUtils.processColoredText(this.placeholder);
        element.placeholderColor = this.placeholderColor;
        element.maxLength = this.maxLength;
        element.scrollX = Math.max(0, this.scrollX);
        element.scrollY = Math.max(0, this.scrollY);
        element.hoverTextColor = this.hoverColor;
        element.disabledTextColor = this.disabledColor;
        element.padding(Math.max(0, this.padding));
        element.applyStyle();
    }

    /**
     * Create the client-side GUI widget for this text area component.
     *
     * <p>Called on the client by the UI framework with the current
     * {@code MinecraftClient} and UI context. The created multi-line text editor
     * writes its contents into the UI context's data under this component's ID
     * when the player edits it. You normally create text areas through
     * {@link IMappetUIBuilder#textarea(String)} instead of calling this method.</p>
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var notes = ui.textarea("Type your notes here...").id("notes");
     *
     *     notes.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var notes = ui.textarea("Type your notes here...").id("notes");
     *
     *     notes.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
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
        StyledTextAreaElement element = new StyledTextAreaElement(mc, (t) ->
        {
            if (!this.id.isEmpty())
            {
                context.data.putString(this.id, t);
                context.dirty(this.id, this.updateDelay);
            }
        });

        element.wrap().setText(this.label);
        this.applyTo(element);

        return this.apply(element, context);
    }

    /**
     * Populate this component's default value into the UI data compound. If this
     * text area has an ID, its initial text is written under that ID so the handler
     * script receives the default value when the UI is opened with default data
     * population enabled.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var notes = ui.textarea("Default notes").id("notes");
     *
     *     notes.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
     *     c.getSubject().openUI(ui, true);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     c.send("Notes: " + uiContext.getData().getString("notes"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var notes = ui.textarea("Default notes").id("notes");
     *
     *     notes.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
     *     c.getClient().openUI(ui, true);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     c.send("Notes: " + uiContext.getData().getString("notes"));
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
     * Serialize this textarea component's text, styling (including the
     * {@code "Radius"} corner radius) and scrolling options into the given NBT
     * compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var area = mappet.createUI(c, "handler").textarea("Hello").id("notes");
     *     var tag = mappet.createCompound();
     *
     *     area.serializeNBT(tag.getNbtCompound());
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
        tag.putInt("Padding", this.padding);
        tag.putInt("MaxLength", this.maxLength);
        tag.putInt("ScrollX", this.scrollX);
        tag.putInt("ScrollY", this.scrollY);
    }

    /**
     * Restore this textarea component's text, styling (including the
     * {@code "Radius"} corner radius) and scrolling options from the given NBT
     * compound when the corresponding keys are present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var area = mappet.createUI(c, "handler").textarea("");
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Label", "Restored text");
     *     tag.setInt("Background", 0xcc15181d);
     *     area.deserializeNBT(tag.getNbtCompound());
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
        if (tag.contains("Padding"))
        {
            this.padding = Math.max(0, tag.getInt("Padding"));
        }
        if (tag.contains("MaxLength"))
        {
            this.maxLength = tag.getInt("MaxLength");
        }
        if (tag.contains("ScrollX"))
        {
            this.scrollX = Math.max(0, tag.getInt("ScrollX"));
        }
        if (tag.contains("ScrollY"))
        {
            this.scrollY = Math.max(0, tag.getInt("ScrollY"));
        }
    }

    /**
     * Styled multi-line text area element adding custom background, border,
     * placeholder, max length, hover/disabled text colors and scroll support.
     */
    @Environment(EnvType.CLIENT)
    private class StyledTextAreaElement extends GuiMultiTextElement<TextLine>
    {
        public Integer normalBackground;
        public Integer hoverBackground;
        public Integer disabledBackground;
        public Integer borderColor;
        public Integer hoverBorderColor;
        public Integer disabledBorderColor;
        public int borderThickness = 1;
        public int radius = 0;
        public Integer hoverTextColor;
        public Integer disabledTextColor;
        public String placeholder = "";
        public int placeholderColor = 0x808080;
        public int maxLength = -1;
        public int scrollX;
        public int scrollY;
        private boolean styleDisabled;
        private boolean styleHovered;
        private DrawContext currentDraw;

        StyledTextAreaElement(MinecraftClient mc, java.util.function.Consumer<String> callback)
        {
            super(mc, callback);
        }

        /**
         * Recalculates wrapping/sizes and applies stored scroll offsets after
         * style properties changed.
         */
        private void applyStyle()
        {
            if (this.area.w > 0)
            {
                this.recalculate();
            }

            this.horizontal.scroll = Math.max(0, this.scrollX);
            this.vertical.scroll = Math.max(0, this.scrollY);
            this.horizontal.clamp();
            this.vertical.clamp();
        }

        /**
         * Draws the textarea background using custom state colors or the
         * default McLib gray field background.
         *
         * <pre>{@code
         * textarea.drawBackground();
         * }</pre>
         */
        @Override
        protected void drawBackground()
        {
            Integer bg = GuiUIUtils.stateColor(this.normalBackground, this.hoverBackground,
                this.disabledBackground, this.styleDisabled, this.styleHovered);
            DrawContext draw = this.currentDraw;

            if (draw == null)
            {
                if (bg != null)
                {
                    this.area.draw(normalizeColor(bg));
                }
                else
                {
                    this.area.draw(0xffa0a0a0);

                    if (this.borderColor == null && this.hoverBorderColor == null && this.disabledBorderColor == null)
                    {
                        this.area.draw(0xff000000, 1);
                    }
                }

                return;
            }

            int x1 = this.area.x;
            int y1 = this.area.y;
            int x2 = this.area.ex();
            int y2 = this.area.ey();

            if (bg != null)
            {
                GuiUIUtils.fillRounded(draw, x1, y1, x2, y2, normalizeColor(bg), this.radius);
            }
            else
            {
                GuiUIUtils.fillRounded(draw, x1, y1, x2, y2, 0xffa0a0a0, this.radius);

                if (this.borderColor == null && this.hoverBorderColor == null && this.disabledBorderColor == null)
                {
                    GuiUIUtils.fillRounded(draw, x1 + 1, y1 + 1, x2 - 1, y2 - 1, 0xff000000,
                        Math.max(0, this.radius - 1));
                }
            }
        }

        /**
         * Draws the textarea including placeholder, state-aware text color and
         * custom border.
         *
         * <pre>{@code
         * textarea.draw(context);
         * }</pre>
         *
         * @param context GUI context
         */
        @Override
        public void draw(GuiContext context)
        {
            this.styleDisabled = !this.isEnabled();
            this.styleHovered = this.area.isInside(context);

            int originalColor = this.textColor;
            boolean swapped = false;

            if (this.styleDisabled && this.disabledTextColor != null)
            {
                this.textColor = this.disabledTextColor;
                swapped = true;
            }
            else if (!this.styleDisabled && this.styleHovered && this.hoverTextColor != null)
            {
                this.textColor = this.hoverTextColor;
                swapped = true;
            }

            this.currentDraw = context.drawContext;

            try
            {
                super.draw(context);
            }
            finally
            {
                this.currentDraw = null;

                if (swapped)
                {
                    this.textColor = originalColor;
                }
            }

            this.drawPlaceholder(context);
            this.drawBorder(context);
        }

        private void drawPlaceholder(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw == null || this.area.w <= 0 || this.area.h <= 0)
            {
                return;
            }

            if (this.placeholder == null || this.placeholder.isEmpty() || !this.getText().isEmpty()
                || this.isFocused())
            {
                return;
            }

            int x = this.area.x + this.padding;
            int y = this.area.y + this.padding;

            GuiDraw.scissor(this.area.x, this.area.y, this.area.w, this.area.h, context);

            try
            {
                for (String line : this.placeholder.split("\n", -1))
                {
                    if (y >= this.area.ey())
                    {
                        break;
                    }

                    GuiDraw.drawString(this.font, line, x, y, this.placeholderColor, false);
                    y += this.lineHeight;
                }
            }
            finally
            {
                GuiDraw.unscissor(context);
            }
        }

        private void drawBorder(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw == null || this.area.w <= 0 || this.area.h <= 0)
            {
                return;
            }

            Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                this.disabledBorderColor, this.styleDisabled, this.styleHovered);

            if (border != null)
            {
                GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    normalizeColor(border), Math.max(1, this.borderThickness), this.radius);
            }
        }

        /**
         * Handles key input and blocks insertions when max length is reached.
         *
         * <pre>{@code
         * textarea.keyTyped(context);
         * }</pre>
         *
         * @param context GUI context
         * @return whether the key event was handled
         */
        @Override
        public boolean keyTyped(GuiContext context)
        {
            if (this.maxLength >= 0 && this.isFocused())
            {
                int currentLength = this.getText().length() - this.getSelectedText().length();

                if (currentLength >= this.maxLength && this.wouldInsert(context))
                {
                    return true;
                }
            }

            return super.keyTyped(context);
        }

        private boolean wouldInsert(GuiContext context)
        {
            boolean ctrl = GuiUtils.isCtrlKeyDown();

            if (ctrl && (context.keyCode == Keyboard.KEY_V || context.keyCode == Keyboard.KEY_D))
            {
                return true;
            }

            if (context.keyCode == Keyboard.KEY_RETURN || context.keyCode == Keyboard.KEY_TAB)
            {
                return true;
            }

            return !ctrl && SharedConstants.isValidChar(context.typedChar);
        }

        /**
         * Writes a character while enforcing the configured max length.
         *
         * <pre>{@code
         * textarea.writeCharacter("a");
         * }</pre>
         *
         * @param character character to write
         */
        @Override
        public void writeCharacter(String character)
        {
            if (this.maxLength >= 0 && character != null)
            {
                int remaining = this.maxLength - this.getText().length();

                if (remaining <= 0)
                {
                    return;
                }

                if (character.length() > remaining)
                {
                    character = character.substring(0, remaining);
                }
            }

            super.writeCharacter(character);
        }

        /**
         * Writes a string (for example pasted text) while enforcing the
         * configured max length.
         *
         * <pre>{@code
         * textarea.writeString("Hello");
         * }</pre>
         *
         * @param string string to write
         */
        @Override
        public void writeString(String string)
        {
            if (this.maxLength >= 0 && string != null)
            {
                int remaining = this.maxLength - this.getText().length();

                if (remaining <= 0)
                {
                    return;
                }

                if (string.length() > remaining)
                {
                    string = string.substring(0, remaining);
                }
            }

            super.writeString(string);
        }
    }

    private static int normalizeColor(int color)
    {
        return (color >>> 24) == 0 ? (0xff000000 | color) : color;
    }
}
