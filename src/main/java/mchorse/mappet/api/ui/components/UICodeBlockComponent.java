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
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.nbt.NbtCompound;

import java.util.Collections;
import java.util.List;

/**
 * Code / console block UI component.
 *
 * <p>This component is a display-only, rounded text plate intended for
 * showing code snippets, console output or log lines. It can display an
 * optional title above the code, line numbers along the left side, automatic
 * word wrapping, custom line height and text scale. Content is clipped to the
 * padded inner area and drawing stops when the available vertical space is
 * exhausted (the block does not scroll).</p>
 *
 * <p>Code lines are drawn literally (no {@code "["} color code conversion),
 * while the optional title supports the same {@code "["} formatting as other
 * labels. Every color accepts RGB or ARGB hex integers; colors without an
 * alpha channel are treated as fully opaque. Hover and disabled background and
 * border colors are optional and fall back to the normal colors when unset.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var code = ui.codeBlock("function hello()\n{\n    print('Hi!');\n}")
 *         .title("example.js").lineNumbers(true).radius(8);
 *
 *     code.rxy(0.5, 0.5).wh(260, 120).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 * }</pre>
 */
public class UICodeBlockComponent extends UIComponent
{
    /** Code or console text drawn inside the block; may contain line breaks ({@code "\n"}). */
    public String text = "";

    /** Optional title drawn above the code text; supports {@code "["} color formatting. */
    public String title = "";

    /** Whether logical line numbers are drawn in a left gutter. */
    public boolean lineNumbers = false;

    /** Whether long logical lines are wrapped to the available width. */
    public boolean wrap = true;

    /** Inner padding in pixels between the frame and the content, clamped to {@code 0..32}. */
    public int padding = 8;

    /** Vertical distance in pixels between drawn visual lines, clamped to {@code 6..32}. */
    public int lineHeight = 10;

    /** Scale factor applied to code and line number text, clamped to {@code 0.5..3.0}. */
    public double textScale = 1.0;

    /** Normal code text color in ARGB format. */
    public int textColor = 0xffe2e8f0;

    /** Line number text color in ARGB format. */
    public int lineNumberColor = 0xff64748b;

    /** Title text color in ARGB format. */
    public int titleColor = 0xff94a3b8;

    /** Normal background color in ARGB format. */
    public int background = 0xff0b1220;

    /** Optional background color while the mouse cursor hovers over the block, or {@code null}. */
    public Integer hoverBackground = null;

    /** Optional background color while the block is disabled, or {@code null}. */
    public Integer disabledBackground = null;

    /** Normal border color in ARGB format, or {@code null} to hide the border. */
    public Integer borderColor = 0xff1e293b;

    /** Optional border color while hovered, or {@code null}. */
    public Integer hoverBorderColor = null;

    /** Optional border color while disabled, or {@code null}. */
    public Integer disabledBorderColor = null;

    /** Border thickness in pixels, at least {@code 1}. */
    public int borderThickness = 1;

    /** Corner radius of the background and border in pixels, clamped to {@code 0..32}. */
    public int radius = 6;

    /** Whether code, title and line numbers are drawn with a drop shadow. */
    public boolean textShadow = false;

    /** Whether the title row is shown when {@link #title} is not empty. */
    public boolean showTitle = true;

    /**
     * Set the code or console text displayed inside the block. Line breaks
     * ({@code "\n"}) split the text into logical lines; the text is rendered
     * literally.
     *
     * <pre>{@code ui.codeBlock().text("print('Hello')\nprint('World')");}</pre>
     *
     * @param text code or console text
     * @return this component
     */
    public UICodeBlockComponent text(String text)
    {
        String value = text == null ? "" : text;

        if (!this.text.equals(value))
        {
            this.change("Text");
            this.text = value;
        }

        return this;
    }

    /**
     * Set the optional title drawn above the code text. The title supports
     * {@code "["} color formatting like other labels; an empty string or
     * {@code null} hides the title row.
     *
     * <pre>{@code ui.codeBlock().title("console.log");}</pre>
     *
     * @param title block title
     * @return this component
     */
    public UICodeBlockComponent title(String title)
    {
        String value = title == null ? "" : title;

        if (!this.title.equals(value))
        {
            this.change("Title");
            this.title = value;
        }

        return this;
    }

    /**
     * Set whether logical line numbers are drawn in a left gutter. Wrapped
     * continuation lines are indented and do not repeat the line number.
     *
     * <pre>{@code ui.codeBlock("a\nb\nc").lineNumbers(true);}</pre>
     *
     * @param lineNumbers {@code true} to show line numbers, {@code false} to hide them
     * @return this component
     */
    public UICodeBlockComponent lineNumbers(boolean lineNumbers)
    {
        if (this.lineNumbers != lineNumbers)
        {
            this.change("LineNumbers");
            this.lineNumbers = lineNumbers;
        }

        return this;
    }

    /**
     * Set whether long logical lines are wrapped to the available width
     * instead of being clipped horizontally.
     *
     * <pre>{@code ui.codeBlock("A very long single line of code...").wrap(true);}</pre>
     *
     * @param wrap {@code true} to wrap long lines, {@code false} to keep them on one line
     * @return this component
     */
    public UICodeBlockComponent wrap(boolean wrap)
    {
        if (this.wrap != wrap)
        {
            this.change("Wrap");
            this.wrap = wrap;
        }

        return this;
    }

    /**
     * Set the inner padding in pixels between the block frame and its content.
     * Values are clamped to {@code 0..32}.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").padding(10);}</pre>
     *
     * @param padding inner padding in pixels
     * @return this component
     */
    public UICodeBlockComponent padding(int padding)
    {
        int value = clampInt(padding, 0, 32);

        if (this.padding != value)
        {
            this.change("Padding");
            this.padding = value;
        }

        return this;
    }

    /**
     * Set the vertical distance in pixels between drawn visual lines. Values
     * are clamped to {@code 6..32}.
     *
     * <pre>{@code ui.codeBlock("line 1\nline 2").lineHeight(12);}</pre>
     *
     * @param lineHeight line height in pixels
     * @return this component
     */
    public UICodeBlockComponent lineHeight(int lineHeight)
    {
        int value = clampInt(lineHeight, 6, 32);

        if (this.lineHeight != value)
        {
            this.change("LineHeight");
            this.lineHeight = value;
        }

        return this;
    }

    /**
     * Set the scale factor applied to code and line number text. Values are
     * clamped to {@code 0.5..3.0}; {@code NaN} falls back to {@code 1.0}.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").textScale(1.25);}</pre>
     *
     * @param textScale text scale factor
     * @return this component
     */
    public UICodeBlockComponent textScale(double textScale)
    {
        double value = clampScale(textScale);

        if (this.textScale != value)
        {
            this.change("TextScale");
            this.textScale = value;
        }

        return this;
    }

    /**
     * Set the normal code text color in RGB or ARGB hex format. Colors without
     * an alpha channel are treated as fully opaque.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").textColor(0xffe2e8f0);}</pre>
     *
     * @param color code text color
     * @return this component
     */
    public UICodeBlockComponent textColor(int color)
    {
        if (this.textColor != color)
        {
            this.change("TextColor");
            this.textColor = color;
        }

        return this;
    }

    /**
     * Set the line number text color in RGB or ARGB hex format. Colors without
     * an alpha channel are treated as fully opaque.
     *
     * <pre>{@code ui.codeBlock("a\nb").lineNumbers(true).lineNumberColor(0xff64748b);}</pre>
     *
     * @param color line number color
     * @return this component
     */
    public UICodeBlockComponent lineNumberColor(int color)
    {
        if (this.lineNumberColor != color)
        {
            this.change("LineNumberColor");
            this.lineNumberColor = color;
        }

        return this;
    }

    /**
     * Set the title text color in RGB or ARGB hex format. Colors without an
     * alpha channel are treated as fully opaque.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").title("Output").titleColor(0xff94a3b8);}</pre>
     *
     * @param color title color
     * @return this component
     */
    public UICodeBlockComponent titleColor(int color)
    {
        if (this.titleColor != color)
        {
            this.change("TitleColor");
            this.titleColor = color;
        }

        return this;
    }

    /**
     * Set the normal background color in RGB or ARGB hex format. Colors
     * without an alpha channel are treated as fully opaque.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").background(0xff0b1220);}</pre>
     *
     * @param color background color
     * @return this component
     */
    public UICodeBlockComponent background(int color)
    {
        if (this.background != color)
        {
            this.change("Background");
            this.background = color;
        }

        return this;
    }

    /**
     * Set the background color used while the mouse cursor hovers over the
     * block. When not set, the normal background is used.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").background(0xff0b1220).hoverBackground(0xff111c30);}</pre>
     *
     * @param color hover background color
     * @return this component
     */
    public UICodeBlockComponent hoverBackground(int color)
    {
        if (this.hoverBackground == null || this.hoverBackground != color)
        {
            this.change("HoverBackground");
            this.hoverBackground = color;
        }

        return this;
    }

    /**
     * Set the background color used while the block is disabled. When not set,
     * the normal background is used.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").enabled(false).disabledBackground(0xff1e293b);}</pre>
     *
     * @param color disabled background color
     * @return this component
     */
    public UICodeBlockComponent disabledBackground(int color)
    {
        if (this.disabledBackground == null || this.disabledBackground != color)
        {
            this.change("DisabledBackground");
            this.disabledBackground = color;
        }

        return this;
    }

    /**
     * Set normal, hover and disabled background colors at once.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").backgrounds(0xff0b1220, 0xff111c30, 0xff1e293b);}</pre>
     *
     * @param normal normal background color
     * @param hover hover background color
     * @param disabled disabled background color
     * @return this component
     */
    public UICodeBlockComponent backgrounds(int normal, int hover, int disabled)
    {
        this.change("Background", "HoverBackground", "DisabledBackground");
        this.background = normal;
        this.hoverBackground = hover;
        this.disabledBackground = disabled;

        return this;
    }

    /**
     * Set the normal border color in RGB or ARGB hex format. Colors without an
     * alpha channel are treated as fully opaque.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").borderColor(0xff1e293b);}</pre>
     *
     * @param color border color
     * @return this component
     */
    public UICodeBlockComponent borderColor(int color)
    {
        if (this.borderColor == null || this.borderColor != color)
        {
            this.change("BorderColor");
            this.borderColor = color;
        }

        return this;
    }

    /**
     * Set the border color used while the mouse cursor hovers over the block.
     * When not set, the normal border color is used.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").borderColor(0xff1e293b).hoverBorderColor(0xff38bdf8);}</pre>
     *
     * @param color hover border color
     * @return this component
     */
    public UICodeBlockComponent hoverBorderColor(int color)
    {
        if (this.hoverBorderColor == null || this.hoverBorderColor != color)
        {
            this.change("HoverBorderColor");
            this.hoverBorderColor = color;
        }

        return this;
    }

    /**
     * Set the border color used while the block is disabled. When not set, the
     * normal border color is used.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").enabled(false).borderColor(0xff1e293b).disabledBorderColor(0xff334155);}</pre>
     *
     * @param color disabled border color
     * @return this component
     */
    public UICodeBlockComponent disabledBorderColor(int color)
    {
        if (this.disabledBorderColor == null || this.disabledBorderColor != color)
        {
            this.change("DisabledBorderColor");
            this.disabledBorderColor = color;
        }

        return this;
    }

    /**
     * Set normal, hover and disabled border colors at once.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").borderColors(0xff1e293b, 0xff38bdf8, 0xff334155);}</pre>
     *
     * @param normal normal border color
     * @param hover hover border color
     * @param disabled disabled border color
     * @return this component
     */
    public UICodeBlockComponent borderColors(int normal, int hover, int disabled)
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
     * <pre>{@code ui.codeBlock("print('Hi')").borderColor(0xff1e293b).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UICodeBlockComponent borderThickness(int thickness)
    {
        int value = Math.max(1, thickness);

        if (this.borderThickness != value)
        {
            this.change("BorderThickness");
            this.borderThickness = value;
        }

        return this;
    }

    /**
     * Set the corner radius of the block background and border in pixels.
     * Values are clamped to {@code 0..32}; {@code 0} draws sharp corners.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").background(0xff0b1220).radius(8);}</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UICodeBlockComponent radius(int radius)
    {
        int value = clampInt(radius, 0, 32);

        if (this.radius != value)
        {
            this.change("Radius");
            this.radius = value;
        }

        return this;
    }

    /**
     * Set whether code, title and line numbers are drawn with a drop shadow.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").textShadow(true);}</pre>
     *
     * @param shadow {@code true} to draw text shadows, {@code false} for flat text
     * @return this component
     */
    public UICodeBlockComponent textShadow(boolean shadow)
    {
        if (this.textShadow != shadow)
        {
            this.change("TextShadow");
            this.textShadow = shadow;
        }

        return this;
    }

    /**
     * Set whether the title row is drawn above the code when a title is set.
     * When disabled, the code uses the full inner area.
     *
     * <pre>{@code ui.codeBlock("print('Hi')").title("Output").showTitle(false);}</pre>
     *
     * @param showTitle {@code true} to show the title row, {@code false} to hide it
     * @return this component
     */
    public UICodeBlockComponent showTitle(boolean showTitle)
    {
        if (this.showTitle != showTitle)
        {
            this.change("ShowTitle");
            this.showTitle = showTitle;
        }

        return this;
    }

    @DiscardMethod
    private static int clampInt(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    @DiscardMethod
    private static double clampScale(double scale)
    {
        return Double.isNaN(scale) ? 1.0 : Math.max(0.5, Math.min(3.0, scale));
    }

    private static int normalizeColor(int color)
    {
        return (color >>> 24) == 0 ? (0xff000000 | color) : color;
    }

    /**
     * Create the client-side code block element for the given Minecraft client
     * and UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var code = ui.codeBlock("print('Hello')").title("Output").lineNumbers(true);
     *
     *     code.rxy(0.5, 0.5).wh(240, 100).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to apply base properties to the element
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        CodeBlockElement element = new CodeBlockElement(mc);

        this.applyTo(element);

        return this.apply(element, context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof CodeBlockElement code)
        {
            this.applyTo(code);
        }
    }

    /**
     * Internal helper that copies this component's text, title and styling
     * properties onto the given code block element.
     *
     * @param element code block element to configure
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(CodeBlockElement element)
    {
        element.text = this.text == null ? "" : this.text;
        element.title = TextUtils.processColoredText(this.title == null ? "" : this.title);
        element.lineNumbers = this.lineNumbers;
        element.wrap = this.wrap;
        element.padding = clampInt(this.padding, 0, 32);
        element.lineHeight = clampInt(this.lineHeight, 6, 32);
        element.textScale = clampScale(this.textScale);
        element.textColor = this.textColor;
        element.lineNumberColor = this.lineNumberColor;
        element.titleColor = this.titleColor;
        element.background = this.background;
        element.hoverBackground = this.hoverBackground;
        element.disabledBackground = this.disabledBackground;
        element.borderColor = this.borderColor;
        element.hoverBorderColor = this.hoverBorderColor;
        element.disabledBorderColor = this.disabledBorderColor;
        element.borderThickness = Math.max(1, this.borderThickness);
        element.radius = clampInt(this.radius, 0, 32);
        element.textShadow = this.textShadow;
        element.showTitle = this.showTitle;
    }

    /**
     * Serialize this code block component's text and styling properties into
     * the given NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var code = mappet.createUI(c, "handler").codeBlock("print('Hi')").title("Output");
     *     var tag = mappet.createCompound();
     *
     *     code.serializeNBT(tag.getNbtCompound());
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

        tag.putString("Text", this.text == null ? "" : this.text);
        tag.putString("Title", this.title == null ? "" : this.title);
        tag.putBoolean("LineNumbers", this.lineNumbers);
        tag.putBoolean("Wrap", this.wrap);
        tag.putInt("Padding", this.padding);
        tag.putInt("LineHeight", this.lineHeight);
        tag.putDouble("TextScale", this.textScale);
        tag.putInt("TextColor", this.textColor);
        tag.putInt("LineNumberColor", this.lineNumberColor);
        tag.putInt("TitleColor", this.titleColor);
        tag.putInt("Background", this.background);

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
        tag.putBoolean("TextShadow", this.textShadow);
        tag.putBoolean("ShowTitle", this.showTitle);
    }

    /**
     * Restore this code block component's text and styling properties from the
     * given NBT compound, only overwriting fields present in the compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var code = mappet.createUI(c, "handler").codeBlock("");
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Text", "print('Restored')");
     *     tag.setBoolean("LineNumbers", true);
     *     code.deserializeNBT(tag.getNbtCompound());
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

        if (tag.contains("Text"))
        {
            this.text = tag.getString("Text");
        }
        if (tag.contains("Title"))
        {
            this.title = tag.getString("Title");
        }
        if (tag.contains("LineNumbers"))
        {
            this.lineNumbers = tag.getBoolean("LineNumbers");
        }
        if (tag.contains("Wrap"))
        {
            this.wrap = tag.getBoolean("Wrap");
        }
        if (tag.contains("Padding"))
        {
            this.padding = clampInt(tag.getInt("Padding"), 0, 32);
        }
        if (tag.contains("LineHeight"))
        {
            this.lineHeight = clampInt(tag.getInt("LineHeight"), 6, 32);
        }
        if (tag.contains("TextScale"))
        {
            this.textScale = clampScale(tag.getDouble("TextScale"));
        }
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }
        if (tag.contains("LineNumberColor"))
        {
            this.lineNumberColor = tag.getInt("LineNumberColor");
        }
        if (tag.contains("TitleColor"))
        {
            this.titleColor = tag.getInt("TitleColor");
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
            this.radius = clampInt(tag.getInt("Radius"), 0, 32);
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("ShowTitle"))
        {
            this.showTitle = tag.getBoolean("ShowTitle");
        }
    }

    /**
     * Client-side code block GUI element that draws the rounded frame, title
     * row, optional line number gutter and wrapped or clipped code lines.
     */
    @Environment(EnvType.CLIENT)
    private static class CodeBlockElement extends GuiElement
    {
        public String text = "";
        public String title = "";
        public boolean lineNumbers;
        public boolean wrap = true;
        public int padding = 8;
        public int lineHeight = 10;
        public double textScale = 1.0;
        public int textColor = 0xffe2e8f0;
        public int lineNumberColor = 0xff64748b;
        public int titleColor = 0xff94a3b8;
        public Integer background = 0xff0b1220;
        public Integer hoverBackground;
        public Integer disabledBackground;
        public Integer borderColor = 0xff1e293b;
        public Integer hoverBorderColor;
        public Integer disabledBorderColor;
        public int borderThickness = 1;
        public int radius = 6;
        public boolean textShadow;
        public boolean showTitle = true;

        public CodeBlockElement(MinecraftClient mc)
        {
            super(mc);
        }

        private static String fitText(TextRenderer font, String text, int width)
        {
            if (text == null || text.isEmpty() || width <= 0)
            {
                return "";
            }

            if (GuiDraw.textWidth(font, text) <= width)
            {
                return text;
            }

            String ellipsis = "...";
            int ellipsisWidth = GuiDraw.textWidth(font, ellipsis);

            if (ellipsisWidth >= width)
            {
                return "";
            }

            int limit = width - ellipsisWidth;
            StringBuilder builder = new StringBuilder();

            for (int i = 0; i < text.length(); i++)
            {
                char ch = text.charAt(i);

                if (ch == '\u00a7' && i + 1 < text.length())
                {
                    builder.append(ch).append(text.charAt(i + 1));
                    i++;
                    continue;
                }

                builder.append(ch);

                if (GuiDraw.textWidth(font, builder.toString()) > limit)
                {
                    builder.setLength(builder.length() - 1);
                    break;
                }
            }

            return builder.toString() + ellipsis;
        }

        private void drawScaledText(DrawContext draw, String text, float x, float y, double scale, int color,
            boolean shadow)
        {
            if (text == null || text.isEmpty() || this.font == null)
            {
                return;
            }

            if (Math.abs(scale - 1.0) < 0.0001)
            {
                GuiDraw.drawString(this.font, text, Math.round(x), Math.round(y), color, shadow);
            }
            else
            {
                MatrixStack matrices = draw.getMatrices();

                matrices.push();
                matrices.translate(x, y, 0f);
                matrices.scale((float) scale, (float) scale, 1f);
                draw.drawText(this.font, text, 0, 0, color, shadow);
                matrices.pop();
            }
        }

        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                boolean disabled = !this.isEnabled();
                boolean hovered = this.area.isInside(context);
                int radius = clampInt(this.radius, 0, 32);
                Integer bg = GuiUIUtils.stateColor(this.background, this.hoverBackground, this.disabledBackground,
                    disabled, hovered);

                if (bg != null)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(bg), radius);
                }

                int bt = Math.max(1, this.borderThickness);
                Integer border = GuiUIUtils.stateColor(this.borderColor, this.hoverBorderColor,
                    this.disabledBorderColor, disabled, hovered);

                if (border != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(border), bt, radius);
                }

                int pad = clampInt(this.padding, 0, 32);
                int innerX = this.area.x + pad;
                int innerY = this.area.y + pad;
                int innerW = this.area.w - pad * 2;
                int innerH = this.area.h - pad * 2;

                if (innerW > 0 && innerH > 0 && this.font != null)
                {
                    GuiDraw.scissor(innerX, innerY, innerW, innerH, context);

                    try
                    {
                        int y = innerY;
                        int bottom = innerY + innerH;
                        String title = this.title == null ? "" : this.title;

                        if (this.showTitle && !title.isEmpty())
                        {
                            int titleFontHeight = Math.max(1, GuiDraw.fontHeight(this.font));
                            String fitted = fitText(this.font, title, innerW);

                            if (!fitted.isEmpty())
                            {
                                GuiDraw.drawString(this.font, fitted, innerX, y, normalizeColor(this.titleColor),
                                    this.textShadow);
                            }

                            y += titleFontHeight + 4;
                        }

                        if (y < bottom)
                        {
                            String text = this.text == null ? "" : this.text;
                            String[] logicalLines = text.split("\n", -1);
                            int lineH = clampInt(this.lineHeight, 6, 32);
                            double scale = clampScale(this.textScale);
                            int codeColor = normalizeColor(this.textColor);
                            int numberColor = normalizeColor(this.lineNumberColor);
                            int numberWidth = 0;
                            int gutter = 0;

                            if (this.lineNumbers)
                            {
                                numberWidth = GuiDraw.textWidth(this.font, String.valueOf(logicalLines.length));
                                gutter = (int) Math.ceil(numberWidth * scale) + 6;
                            }

                            int contentX = innerX + gutter;
                            int maxTextW = innerW - gutter;
                            int wrapWidth = maxTextW > 0 ? (int) Math.floor(maxTextW / scale) : 0;

                            for (int i = 0; i < logicalLines.length; i++)
                            {
                                String raw = logicalLines[i] == null ? "" : logicalLines[i];
                                List<String> visualLines = this.wrap && wrapWidth > 0
                                    ? GuiDraw.listFormattedStringToWidth(raw, wrapWidth, this.font::getWidth)
                                    : Collections.singletonList(raw);

                                if (visualLines == null || visualLines.isEmpty())
                                {
                                    visualLines = Collections.singletonList("");
                                }

                                for (int j = 0; j < visualLines.size(); j++)
                                {
                                    if (y + lineH > bottom)
                                    {
                                        y = bottom;
                                        break;
                                    }

                                    if (this.lineNumbers && j == 0)
                                    {
                                        String number = String.valueOf(i + 1);
                                        int currentWidth = GuiDraw.textWidth(this.font, number);
                                        float numberX = innerX + (float) ((numberWidth - currentWidth) * scale);

                                        this.drawScaledText(draw, number, numberX, y, scale, numberColor,
                                            this.textShadow);
                                    }

                                    String line = visualLines.get(j);

                                    if (line != null && !line.isEmpty() && maxTextW > 0)
                                    {
                                        this.drawScaledText(draw, line, contentX, y, scale, codeColor,
                                            this.textShadow);
                                    }

                                    y += lineH;
                                }

                                if (y >= bottom)
                                {
                                    break;
                                }
                            }
                        }
                    }
                    finally
                    {
                        GuiDraw.unscissor(context);
                    }
                }
            }

            super.draw(context);
        }
    }
}
