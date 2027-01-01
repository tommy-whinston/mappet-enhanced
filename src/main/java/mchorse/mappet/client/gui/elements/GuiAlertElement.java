package mchorse.mappet.client.gui.elements;

import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Alert / callout GUI element used by {@code UIAlertComponent}.
 *
 * <p>This element renders a colored notification block with a tinted
 * background, an optional border, a colored accent stripe on the left, an
 * optional McLib icon, a title and a word-wrapped body text. The visual style
 * is controlled by {@link #variant}, which picks one of five color presets
 * ({@code "info"}, {@code "success"}, {@code "warning"}, {@code "danger"} or
 * {@code "neutral"}). Individual colors override the preset when set. Corners
 * can be rounded with {@link #radius} (0 to 16 pixels), an optional simple
 * drop shadow can be drawn with {@link #shadow}, and all text is clipped to
 * the padded inner area so it never overflows the block.</p>
 *
 * <pre>{@code
 * var alert = new GuiAlertElement(mc);
 * alert.variant = "warning";
 * alert.title = "Careful!";
 * alert.text = "Your inventory will be cleared when you leave the zone.";
 * alert.radius = 4;
 * alert.shadow = true;
 * alert.area.set(20, 20, 220, 56);
 * }</pre>
 */
@Environment(EnvType.CLIENT)
public class GuiAlertElement extends GuiElement
{
    /** Title text displayed at the top of the alert; may be empty to show only the body text. */
    public String title = "";

    /** Body text displayed below the title; supports line breaks and is word-wrapped automatically. */
    public String text = "";

    /** McLib icon ID drawn on the left side of the alert; an empty string hides the icon. */
    public String icon = "info";

    /** Color preset of the alert: {@code "info"}, {@code "success"}, {@code "warning"}, {@code "danger"} or {@code "neutral"}. Invalid values fall back to {@code "info"}. */
    public String variant = "info";

    /** Background color in ARGB format, or {@code null} to use the variant preset. */
    public Integer background;

    /** Border color in ARGB format, or {@code null} to use the variant preset. */
    public Integer borderColor;

    /** Accent stripe and default icon color in ARGB format, or {@code null} to use the variant preset. */
    public Integer accentColor;

    /** Title text color in ARGB format, or {@code null} to use the variant preset. */
    public Integer titleColor;

    /** Body text color in ARGB format, or {@code null} to use the variant preset. */
    public Integer textColor;

    /** Icon color in ARGB format, or {@code null} to use the resolved accent color. */
    public Integer iconColor;

    /** Border thickness in pixels, clamped to {@code 0..16}. Zero hides the border. */
    public int borderThickness = 1;

    /** Width of the left accent stripe in pixels, clamped to {@code 0..16}. Zero hides the stripe. */
    public int accentWidth = 3;

    /** Inner padding between the alert frame and its content in pixels, clamped to {@code 0..64}. */
    public int padding = 10;

    /** Corner radius in pixels, clamped to {@code 0..16}. Zero draws sharp rectangular corners. */
    public int radius = 0;

    /** Whether a simple dark drop shadow offset two pixels down and to the right is drawn behind the alert. */
    public boolean shadow = false;

    /** Whether the title and body text are drawn with a drop shadow. */
    public boolean textShadow = false;

    private static final int[] BACKGROUNDS = {0xcc0f2238, 0xcc0f2a1e, 0xcc2b210c, 0xcc2b1114, 0xcc141a24};
    private static final int[] ACCENTS = {0xff38bdf8, 0xff34d399, 0xfffbbf24, 0xfff87171, 0xff94a3b8};
    private static final int[] TITLES = {0xffe0f2fe, 0xffd1fae5, 0xfffef3c7, 0xfffee2e2, 0xfff1f5f9};
    private static final int[] TEXTS = {0xffbfdbfe, 0xffa7f3d0, 0xfffde68a, 0xfffecaca, 0xffcbd5e1};

    /**
     * Create a new empty alert element with the default {@code "info"}
     * variant, the {@code "info"} icon, title and text cleared and default
     * spacing and border values.
     *
     * <pre>{@code
     * var alert = new GuiAlertElement(mc);
     * alert.title = "Heads up";
     * alert.text = "Check your inventory.";
     * }</pre>
     *
     * @param mc Minecraft client instance
     */
    public GuiAlertElement(MinecraftClient mc)
    {
        super(mc);
    }

    private static String normalizeVariant(String variant)
    {
        if (variant == null)
        {
            return "info";
        }

        String value = variant.trim().toLowerCase(Locale.ROOT);

        if (value.equals("success") || value.equals("warning") || value.equals("danger") || value.equals("neutral"))
        {
            return value;
        }

        return "info";
    }

    private static int presetIndex(String variant)
    {
        if ("success".equals(variant))
        {
            return 1;
        }
        if ("warning".equals(variant))
        {
            return 2;
        }
        if ("danger".equals(variant))
        {
            return 3;
        }
        if ("neutral".equals(variant))
        {
            return 4;
        }

        return 0;
    }

    private static int normalizeColor(int color)
    {
        return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
    }

    private static int resolveColor(Integer color, int fallback)
    {
        return normalizeColor(color != null ? color : fallback);
    }

    /**
     * Draw a filled rectangle with pixel-rounded corners.
     *
     * @param draw target draw context
     * @param x1 left coordinate
     * @param y1 top coordinate
     * @param x2 right coordinate (exclusive)
     * @param y2 bottom coordinate (exclusive)
     * @param color ARGB color
     * @param radius corner radius in pixels
     */
    private static void fillRounded(DrawContext draw, int x1, int y1, int x2, int y2, int color, int radius)
    {
        int width = x2 - x1;
        int height = y2 - y1;

        if (draw == null || width <= 0 || height <= 0)
        {
            return;
        }

        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));

        if (r <= 0)
        {
            draw.fill(x1, y1, x2, y2, color);
            return;
        }

        for (int i = 0; i < r; i++)
        {
            int inset = r - i - 1;

            draw.fill(x1 + inset, y1 + i, x2 - inset, y1 + i + 1, color);
            draw.fill(x1 + inset, y2 - i - 1, x2 - inset, y2 - i, color);
        }

        draw.fill(x1, y1 + r, x2, y2 - r, color);
    }

    private static int roundedInset(int y, int y1, int y2, int r)
    {
        if (r <= 0)
        {
            return 0;
        }

        if (y < y1 + r)
        {
            return r - (y - y1) - 1;
        }

        if (y >= y2 - r)
        {
            return y - (y2 - r);
        }

        return 0;
    }

    private static void drawLeftStripe(DrawContext draw, int x1, int y1, int x2, int y2, int color, int width, int radius)
    {
        int w = x2 - x1;
        int h = y2 - y1;

        if (draw == null || w <= 0 || h <= 0 || width <= 0)
        {
            return;
        }

        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));

        for (int y = y1; y < y2; y++)
        {
            int inset = roundedInset(y, y1, y2, r);
            int sx1 = x1 + inset;
            int sx2 = Math.min(sx1 + width, x2 - inset);

            if (sx2 > sx1)
            {
                draw.fill(sx1, y, sx2, y + 1, color);
            }
        }
    }

    private static void drawRoundedOutline(DrawContext draw, int x1, int y1, int x2, int y2, int color, int thickness, int radius)
    {
        int w = x2 - x1;
        int h = y2 - y1;

        if (draw == null || w <= 0 || h <= 0 || thickness <= 0)
        {
            return;
        }

        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));

        if (r <= 0)
        {
            GuiUIUtils.drawOutline(draw, x1, y1, x2, y2, color, thickness);
            return;
        }

        int t = Math.min(thickness, Math.min(w, h));

        for (int y = y1; y < y2; y++)
        {
            int inset = roundedInset(y, y1, y2, r);
            int sx1 = x1 + inset;
            int sx2 = x2 - inset;

            if (sx2 <= sx1)
            {
                continue;
            }

            if (y < y1 + t || y >= y2 - t)
            {
                draw.fill(sx1, y, sx2, y + 1, color);
            }
            else
            {
                int leftEnd = Math.min(sx1 + t, sx2);
                int rightStart = Math.max(sx2 - t, sx1);

                draw.fill(sx1, y, leftEnd, y + 1, color);
                draw.fill(rightStart, y, sx2, y + 1, color);
            }
        }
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

    private List<String> wrapLines(String text, int maxWidth)
    {
        List<String> lines = new ArrayList<String>();

        if (text == null || text.isEmpty() || maxWidth <= 0 || this.font == null)
        {
            return lines;
        }

        String[] paragraphs = text.split("\n", -1);

        for (String paragraph : paragraphs)
        {
            if (paragraph.isEmpty())
            {
                lines.add("");
                continue;
            }

            if (GuiDraw.textWidth(this.font, paragraph) <= maxWidth)
            {
                lines.add(paragraph);
                continue;
            }

            StringBuilder current = new StringBuilder();
            int index = 0;

            while (index < paragraph.length())
            {
                StringBuilder word = new StringBuilder();

                while (index < paragraph.length())
                {
                    char ch = paragraph.charAt(index);

                    if (ch == ' ')
                    {
                        break;
                    }

                    if (ch == '\u00a7' && index + 1 < paragraph.length())
                    {
                        word.append(ch).append(paragraph.charAt(index + 1));
                        index += 2;
                        continue;
                    }

                    word.append(ch);
                    index++;
                }

                while (index < paragraph.length() && paragraph.charAt(index) == ' ')
                {
                    index++;
                }

                if (word.length() == 0)
                {
                    continue;
                }

                String candidate = current.length() == 0 ? word.toString() : current + " " + word;

                if (GuiDraw.textWidth(this.font, candidate) <= maxWidth)
                {
                    current.setLength(0);
                    current.append(candidate);
                    continue;
                }

                if (current.length() > 0)
                {
                    lines.add(current.toString());
                    current.setLength(0);
                }

                String remaining = word.toString();

                if (GuiDraw.textWidth(this.font, remaining) <= maxWidth)
                {
                    current.append(remaining);
                    continue;
                }

                while (remaining.length() > 0)
                {
                    if (GuiDraw.textWidth(this.font, remaining) <= maxWidth)
                    {
                        current.append(remaining);
                        break;
                    }

                    StringBuilder prefix = new StringBuilder();
                    int cut = 0;

                    for (int i = 0; i < remaining.length(); i++)
                    {
                        char ch = remaining.charAt(i);

                        if (ch == '\u00a7' && i + 1 < remaining.length())
                        {
                            prefix.append(ch).append(remaining.charAt(i + 1));
                            i++;
                            cut = i + 1;
                            continue;
                        }

                        prefix.append(ch);

                        if (GuiDraw.textWidth(this.font, prefix.toString()) > maxWidth)
                        {
                            prefix.setLength(prefix.length() - 1);
                            cut = i;
                            break;
                        }

                        cut = i + 1;
                    }

                    if (cut <= 0)
                    {
                        break;
                    }

                    lines.add(prefix.toString());
                    remaining = remaining.substring(cut);
                }
            }

            if (current.length() > 0)
            {
                lines.add(current.toString());
            }
        }

        return lines;
    }

    /**
     * Render the alert: optional drop shadow, rounded background, left accent
     * stripe, border, optional icon on the left and the vertically centered
     * title and wrapped body text, clipped to the inner padded area.
     *
     * <pre>{@code
     * // Called automatically by the UI screen every frame
     * alert.draw(context);
     * }</pre>
     *
     * @param context GUI context for the current frame
     */
    @Override
    public void draw(GuiContext context)
    {
        DrawContext draw = context.drawContext;

        if (draw == null || this.area.w <= 0 || this.area.h <= 0)
        {
            super.draw(context);
            return;
        }

        GuiDraw.bindDrawContext(draw);

        int x1 = this.area.x;
        int y1 = this.area.y;
        int x2 = this.area.ex();
        int y2 = this.area.ey();
        int w = x2 - x1;
        int h = y2 - y1;

        String variant = normalizeVariant(this.variant);
        int preset = presetIndex(variant);

        int background = resolveColor(this.background, BACKGROUNDS[preset]);
        int border = resolveColor(this.borderColor, ACCENTS[preset]);
        int accent = resolveColor(this.accentColor, ACCENTS[preset]);
        int titleColor = resolveColor(this.titleColor, TITLES[preset]);
        int textColor = resolveColor(this.textColor, TEXTS[preset]);
        int iconArgb = resolveColor(this.iconColor, accent);

        int bt = Math.max(0, Math.min(16, this.borderThickness));
        int accentW = Math.max(0, Math.min(16, this.accentWidth));
        int pad = Math.max(0, Math.min(64, this.padding));
        int radius = Math.max(0, Math.min(16, this.radius));
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));

        if (this.shadow)
        {
            fillRounded(draw, x1 + 2, y1 + 2, x2 + 2, y2 + 2, 0x44000000, r);
        }

        fillRounded(draw, x1, y1, x2, y2, background, r);

        if (accentW > 0)
        {
            drawLeftStripe(draw, x1, y1, x2, y2, accent, accentW, r);
        }

        if (bt > 0)
        {
            drawRoundedOutline(draw, x1, y1, x2, y2, border, bt, r);
        }

        int innerX = x1 + bt + accentW + pad;
        int innerY = y1 + bt + pad;
        int innerW = w - bt * 2 - accentW - pad * 2;
        int innerH = h - bt * 2 - pad * 2;

        if (innerW > 0 && innerH > 0)
        {
            int iconSize = 14;
            boolean hasIcon = this.icon != null && !this.icon.isEmpty();
            int contentX = hasIcon ? innerX + iconSize + 6 : innerX;
            int contentW = hasIcon ? innerW - iconSize - 6 : innerW;

            draw.draw();
            GuiDraw.scissor(innerX, innerY, innerW, innerH, context);

            try
            {
                if (hasIcon)
                {
                    GuiUIUtils.drawIcon(context, this.icon, innerX + iconSize / 2, innerY + innerH / 2, iconSize,
                        GuiUIUtils.solidRgb(iconArgb));
                }

                if (this.font != null && contentW > 0)
                {
                    int fontHeight = GuiDraw.fontHeight(this.font);
                    int lineH = fontHeight + 1;
                    String title = this.title == null ? "" : this.title;
                    String text = this.text == null ? "" : this.text;
                    String singleTitle = title.replace("\r", "").replace('\n', ' ');
                    String fittedTitle = fitText(this.font, singleTitle, contentW);
                    List<String> lines = this.wrapLines(text, contentW);

                    int titleH = fittedTitle.isEmpty() ? 0 : fontHeight;
                    int titleToTextGap = titleH > 0 && !lines.isEmpty() ? 2 : 0;
                    int textBlockH = lines.isEmpty() ? 0 : lines.size() * lineH - 1;
                    int blockH = titleH + titleToTextGap + textBlockH;
                    int clipBottom = innerY + innerH;
                    int blockTop;

                    if (blockH <= innerH)
                    {
                        blockTop = innerY + (innerH - blockH) / 2;
                    }
                    else
                    {
                        blockTop = innerY;
                    }

                    int y = blockTop;

                    if (titleH > 0 && y + fontHeight <= clipBottom)
                    {
                        GuiDraw.drawString(this.font, fittedTitle, contentX, y, titleColor, this.textShadow);
                        y += titleH + titleToTextGap;
                    }

                    for (String line : lines)
                    {
                        if (y + fontHeight > clipBottom)
                        {
                            break;
                        }

                        if (!line.isEmpty())
                        {
                            GuiDraw.drawString(this.font, line, contentX, y, textColor, this.textShadow);
                        }

                        y += lineH;
                    }
                }
            }
            finally
            {
                draw.draw();
                GuiDraw.unscissor(context);
            }
        }

        super.draw(context);
    }
}
