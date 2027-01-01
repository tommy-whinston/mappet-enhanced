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
import java.util.TreeSet;
import java.util.function.Consumer;

/**
 * Pagination bar GUI element used by {@code UIPaginationComponent}.
 *
 * <p>This element renders an HTML/CSS-style pagination control: a previous
 * button, page number buttons, optional non-clickable ellipsis separators and
 * a next button, arranged horizontally inside the element area with inner
 * {@link #padding} and {@link #gap} between buttons. Buttons are centered as a
 * group when they fit the available width. When the available width is too
 * small, the gap is reduced first and then uniform button widths are shrunk
 * down to a minimum of ten pixels; labels are centered and elided with an
 * ellipsis when they do not fit. In extremely narrow areas buttons that cannot
 * fit are omitted so nothing is ever painted outside the element area.</p>
 *
 * <p>When {@link #pages} is seven or fewer, every page number is shown. With
 * more pages and {@link #showEdges} enabled, the element shows the first and
 * last page, the current page and its immediate neighbors, and ellipsis
 * separators for skipped ranges (for example {@code 1 … 4 5 6 … 12}) without
 * duplicates near the edges. When {@link #showEdges} is disabled, a plain
 * window of five pages around the current page is shown.</p>
 *
 * <p>The current page uses the active background, active hover background,
 * active border and active text colors. Hovered clickable buttons use their
 * hover colors, unavailable previous/next buttons at the edges and all
 * buttons while the element is disabled use the disabled colors. Ellipsis
 * separators are drawn as text only without background or border. Every
 * nullable color field falls back to a readable dark theme default when
 * {@code null}. Clicking the previous button, the next button or another page
 * button updates {@link #current} and invokes {@link #callback} with the new
 * zero-based page index; {@code UIPaginationComponent} uses that callback to
 * write the page data into the UI context.</p>
 *
 * <pre>{@code
 * GuiPaginationElement pagination = new GuiPaginationElement(mc);
 *
 * pagination.pages = 12;
 * pagination.current = 2;
 * pagination.prevLabel = "<";
 * pagination.nextLabel = ">";
 * pagination.callback = page -> System.out.println("Selected page " + page);
 * }</pre>
 */
@Environment(EnvType.CLIENT)
public class GuiPaginationElement extends GuiElement
{
    private static final int MAX_INLINE_PAGES = 7;
    private static final int WINDOW_PAGES = 5;
    private static final int MIN_BUTTON_WIDTH = 10;
    private static final int ELLIPSIS_WIDTH = 12;

    private static final int TYPE_PREV = 0;
    private static final int TYPE_PAGE = 1;
    private static final int TYPE_ELLIPSIS = 2;
    private static final int TYPE_NEXT = 3;

    private static final int DEFAULT_BACKGROUND = 0xff0e1623;
    private static final int DEFAULT_HOVER_BACKGROUND = 0xff18263b;
    private static final int DEFAULT_DISABLED_BACKGROUND = 0xff080e17;
    private static final int DEFAULT_ACTIVE_BACKGROUND = 0xff38bdf8;
    private static final int DEFAULT_ACTIVE_HOVER_BACKGROUND = 0xff7dd3fc;
    private static final int DEFAULT_TEXT_COLOR = 0xffe6edf6;
    private static final int DEFAULT_TEXT_HOVER_COLOR = 0xffffffff;
    private static final int DEFAULT_TEXT_ACTIVE_COLOR = 0xff06121c;
    private static final int DEFAULT_TEXT_DISABLED_COLOR = 0xff64748b;
    private static final int DEFAULT_BORDER_COLOR = 0xff25384f;
    private static final int DEFAULT_HOVER_BORDER_COLOR = 0xff4b7196;
    private static final int DEFAULT_DISABLED_BORDER_COLOR = 0xff25384f;
    private static final int DEFAULT_ACTIVE_BORDER_COLOR = 0xff38bdf8;

    /** Total number of pages, clamped to at least one while laying out. */
    public int pages = 1;

    /** Zero-based index of the current page, clamped to {@code 0..pages-1} while laying out. */
    public int current = 0;

    /** Whether first/last pages and ellipsis separators are shown when there are more than seven pages. */
    public boolean showEdges = true;

    /** Label of the previous page button. */
    public String prevLabel = "<";

    /** Label of the next page button. */
    public String nextLabel = ">";

    /** Background color of normal buttons, or {@code null} to use the default dark slate. */
    public Integer background = DEFAULT_BACKGROUND;

    /** Background color of hovered clickable buttons, or {@code null} to use the default hover color. */
    public Integer hoverBackground = DEFAULT_HOVER_BACKGROUND;

    /** Background color of unavailable prev/next buttons and disabled buttons, or {@code null} to use the default. */
    public Integer disabledBackground = DEFAULT_DISABLED_BACKGROUND;

    /** Background color of the active page button, or {@code null} to use the default sky blue. */
    public Integer activeBackground = DEFAULT_ACTIVE_BACKGROUND;

    /** Background color of the hovered active page button, or {@code null} to use the default light sky blue. */
    public Integer activeHoverBackground = DEFAULT_ACTIVE_HOVER_BACKGROUND;

    /** Text color of normal buttons, or {@code null} to use the default soft white. */
    public Integer textColor = DEFAULT_TEXT_COLOR;

    /** Text color of hovered clickable buttons, or {@code null} to use the default white. */
    public Integer textHoverColor = DEFAULT_TEXT_HOVER_COLOR;

    /** Text color of the active page button, or {@code null} to use the default dark text. */
    public Integer textActiveColor = DEFAULT_TEXT_ACTIVE_COLOR;

    /** Text color of unavailable or disabled buttons, or {@code null} to use the default muted gray. */
    public Integer textDisabledColor = DEFAULT_TEXT_DISABLED_COLOR;

    /** Border color of normal buttons, or {@code null} to use the default dark blue-gray. */
    public Integer borderColor = DEFAULT_BORDER_COLOR;

    /** Border color of hovered clickable buttons, or {@code null} to use the default lighter blue-gray. */
    public Integer hoverBorderColor = DEFAULT_HOVER_BORDER_COLOR;

    /** Border color of unavailable or disabled buttons, or {@code null} to use the default dark blue-gray. */
    public Integer disabledBorderColor = DEFAULT_DISABLED_BORDER_COLOR;

    /** Border color of the active page button, or {@code null} to use the default sky blue. */
    public Integer activeBorderColor = DEFAULT_ACTIVE_BORDER_COLOR;

    /** Border thickness in pixels, clamped to {@code 0..16}; {@code 0} disables borders. */
    public int borderThickness = 1;

    /** Horizontal gap between buttons in pixels, clamped to {@code 0..32}. */
    public int gap = 2;

    /** Inner padding between the element edges and the buttons in pixels, clamped to {@code 0..32}. */
    public int padding = 2;

    /**
     * Corner radius of the buttons and their borders in pixels, clamped to
     * {@code 0..32}. Zero draws sharp rectangular corners.
     *
     * <pre>{@code
     * GuiPaginationElement pagination = new GuiPaginationElement(mc);
     * pagination.pages = 12;
     * pagination.radius = 4;
     * }</pre>
     */
    public int radius = 0;

    /** Whether button labels are drawn with a drop shadow. */
    public boolean textShadow = true;

    /** Callback invoked with the new zero-based page index when the player changes the page. */
    public Consumer<Integer> callback;

    /**
     * Create a new pagination element with default styling. Configure
     * {@link #pages}, {@link #current} and the other public fields before
     * displaying it.
     *
     * <pre>{@code
     * GuiPaginationElement pagination = new GuiPaginationElement(mc);
     *
     * pagination.pages = 12;
     * pagination.current = 2;
     * pagination.callback = page -> System.out.println("Selected page " + page);
     * }</pre>
     *
     * @param mc Minecraft client instance
     */
    public GuiPaginationElement(MinecraftClient mc)
    {
        super(mc);
    }

    private static int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    private int radiusValue()
    {
        return clamp(this.radius, 0, 32);
    }

    private static int normalizeColor(int color)
    {
        return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
    }

    private int color(Integer value, int fallback)
    {
        return normalizeColor(value != null ? value : fallback);
    }

    private TextRenderer font()
    {
        if (this.font != null)
        {
            return this.font;
        }

        return this.mc != null ? this.mc.textRenderer : null;
    }

    private int measure(String text)
    {
        if (text == null || text.isEmpty())
        {
            return 0;
        }

        TextRenderer font = this.font();

        if (font == null)
        {
            return text.length() * 6;
        }

        return GuiDraw.textWidth(font, text);
    }

    private static boolean isInside(GuiContext context, int x1, int y1, int x2, int y2)
    {
        return context.mouseX >= x1 && context.mouseX < x2 && context.mouseY >= y1 && context.mouseY < y2;
    }

    private static String fitText(TextRenderer font, String text, int maxWidth)
    {
        if (font == null || text == null || text.isEmpty() || maxWidth <= 0)
        {
            return "";
        }

        if (GuiDraw.textWidth(font, text) <= maxWidth)
        {
            return text;
        }

        String ellipsis = "…";
        int ellipsisWidth = GuiDraw.textWidth(font, ellipsis);

        if (ellipsisWidth > maxWidth)
        {
            return "";
        }

        int end = text.length();

        while (end > 0 && GuiDraw.textWidth(font, text.substring(0, end)) + ellipsisWidth > maxWidth)
        {
            end--;
        }

        return text.substring(0, end) + ellipsis;
    }

    private static class Button
    {
        final int type;
        final int page;
        final String label;
        int x1;
        int y1;
        int x2;
        int y2;

        Button(int type, int page, String label)
        {
            this.type = type;
            this.page = page;
            this.label = label == null ? "" : label;
        }
    }

    private static class Layout
    {
        final List<Button> buttons = new ArrayList<Button>();
        int innerX;
        int innerY;
        int innerW;
        int innerH;
    }

    private List<Button> buildItems(int pages, int current)
    {
        List<Button> items = new ArrayList<Button>();
        String prev = this.prevLabel == null ? "<" : this.prevLabel;
        String next = this.nextLabel == null ? ">" : this.nextLabel;

        items.add(new Button(TYPE_PREV, current - 1, prev));

        if (pages <= MAX_INLINE_PAGES)
        {
            for (int i = 0; i < pages; i++)
            {
                items.add(new Button(TYPE_PAGE, i, String.valueOf(i + 1)));
            }
        }
        else if (this.showEdges)
        {
            TreeSet<Integer> shown = new TreeSet<Integer>();

            shown.add(0);
            shown.add(pages - 1);

            for (int offset = -1; offset <= 1; offset++)
            {
                int page = current + offset;

                if (page >= 0 && page < pages)
                {
                    shown.add(page);
                }
            }

            int previous = -1;

            for (int page : shown)
            {
                if (previous >= 0 && page - previous > 1)
                {
                    items.add(new Button(TYPE_ELLIPSIS, -1, "…"));
                }

                items.add(new Button(TYPE_PAGE, page, String.valueOf(page + 1)));
                previous = page;
            }
        }
        else
        {
            int count = Math.min(WINDOW_PAGES, pages);
            int start = current - count / 2;

            start = Math.max(0, Math.min(pages - count, start));

            for (int i = 0; i < count; i++)
            {
                items.add(new Button(TYPE_PAGE, start + i, String.valueOf(start + i + 1)));
            }
        }

        items.add(new Button(TYPE_NEXT, current + 1, next));

        return items;
    }

    private Layout buildLayout(int pages, int current)
    {
        Layout layout = new Layout();
        int pad = clamp(this.padding, 0, 32);
        int gap = clamp(this.gap, 0, 32);
        int padX = Math.min(pad, Math.max(0, this.area.w / 2));
        int padY = Math.min(pad, Math.max(0, this.area.h / 2));

        layout.innerX = this.area.x + padX;
        layout.innerY = this.area.y + padY;
        layout.innerW = Math.max(0, this.area.w - padX * 2);
        layout.innerH = Math.max(0, this.area.h - padY * 2);

        List<Button> items = this.buildItems(pages, current);

        if (layout.innerW <= 0 || layout.innerH <= 0 || items.isEmpty())
        {
            return layout;
        }

        int regular = 0;
        int ellipses = 0;
        int maxText = 0;

        for (Button item : items)
        {
            if (item.type == TYPE_ELLIPSIS)
            {
                ellipses++;
            }
            else
            {
                regular++;
                maxText = Math.max(maxText, this.measure(item.label));
            }
        }

        int buttonWidth = Math.max(18, maxText + 8);
        int ellipsisWidth = ELLIPSIS_WIDTH;
        int count = items.size();
        int avail = layout.innerW;
        int useGap = gap;
        int useButton = buttonWidth;
        int useEllipsis = ellipsisWidth;
        int total = regular * buttonWidth + ellipses * ellipsisWidth + gap * Math.max(0, count - 1);

        if (total > avail)
        {
            int withoutGaps = regular * buttonWidth + ellipses * ellipsisWidth;

            if (avail >= withoutGaps)
            {
                useGap = count > 1 ? Math.max(0, Math.min(gap, (avail - withoutGaps) / (count - 1))) : 0;
                total = withoutGaps + useGap * Math.max(0, count - 1);
            }
            else
            {
                useGap = 0;

                while (regular * useButton + ellipses * useEllipsis > avail
                    && (useButton > MIN_BUTTON_WIDTH || (ellipses > 0 && useEllipsis > MIN_BUTTON_WIDTH)))
                {
                    if (useButton > useEllipsis && useButton > MIN_BUTTON_WIDTH)
                    {
                        useButton--;
                    }
                    else if (ellipses > 0 && useEllipsis > MIN_BUTTON_WIDTH)
                    {
                        useEllipsis--;
                    }
                    else if (useButton > MIN_BUTTON_WIDTH)
                    {
                        useButton--;
                    }
                    else
                    {
                        break;
                    }
                }

                total = regular * useButton + ellipses * useEllipsis;
            }
        }

        boolean overflow = total > avail;
        int x = overflow ? layout.innerX : layout.innerX + (avail - total) / 2;
        int y1 = layout.innerY;
        int y2 = layout.innerY + layout.innerH;

        for (int i = 0; i < count; i++)
        {
            Button item = items.get(i);
            int width = item.type == TYPE_ELLIPSIS ? useEllipsis : useButton;

            if (overflow && x + width > layout.innerX + avail)
            {
                break;
            }

            item.x1 = x;
            item.y1 = y1;
            item.x2 = x + width;
            item.y2 = y2;
            layout.buttons.add(item);

            x += width;

            if (i < count - 1)
            {
                x += useGap;
            }
        }

        return layout;
    }

    private boolean isActive(Button button, int current)
    {
        return button.type == TYPE_PAGE && button.page == current;
    }

    private boolean isUnavailable(Button button, int pages, int current)
    {
        return button.type == TYPE_PREV && current <= 0
            || button.type == TYPE_NEXT && current >= pages - 1;
    }

    private void drawLabel(DrawContext draw, Button button, String text, int color)
    {
        TextRenderer font = this.font();

        if (font == null || text == null || text.isEmpty())
        {
            return;
        }

        int width = button.x2 - button.x1;
        int inset = width >= 16 ? 2 : 0;
        int maxWidth = Math.max(0, width - inset * 2);
        String fitted = fitText(font, text, maxWidth);

        if (fitted.isEmpty())
        {
            return;
        }

        int textWidth = GuiDraw.textWidth(font, fitted);
        int textHeight = GuiDraw.fontHeight(font);
        int x = button.x1 + (width - textWidth) / 2;
        int y = button.y1 + (button.y2 - button.y1 - textHeight) / 2;

        draw.drawText(font, fitted, x, y, color, this.textShadow);
    }

    /**
     * Render the pagination bar: previous, page and next buttons with their
     * backgrounds, borders and centered labels, as well as ellipsis
     * separators, hover, active and disabled states. Content is clipped to the
     * padded inner area of the element.
     *
     * <pre>{@code
     * // Called automatically by the UI screen every frame
     * pagination.draw(context);
     * }</pre>
     *
     * @param context GUI context for the current frame
     */
    @Override
    public void draw(GuiContext context)
    {
        DrawContext draw = context.drawContext;
        int pages = Math.max(1, this.pages);
        int current = clamp(this.current, 0, pages - 1);

        if (draw != null && this.area.w > 0 && this.area.h > 0)
        {
            Layout layout = this.buildLayout(pages, current);

            if (!layout.buttons.isEmpty() && layout.innerW > 0 && layout.innerH > 0)
            {
                boolean panelDisabled = !this.isEnabled();
                int thickness = clamp(this.borderThickness, 0, 16);
                int radius = this.radiusValue();

                GuiDraw.bindDrawContext(draw);
                draw.draw();
                GuiDraw.scissor(layout.innerX, layout.innerY, layout.innerW, layout.innerH, context);

                for (Button button : layout.buttons)
                {
                    boolean hovered = !panelDisabled
                        && isInside(context, button.x1, button.y1, button.x2, button.y2);

                    if (button.type == TYPE_ELLIPSIS)
                    {
                        int color = panelDisabled
                            ? this.color(this.textDisabledColor, DEFAULT_TEXT_DISABLED_COLOR)
                            : this.color(this.textColor, DEFAULT_TEXT_COLOR);

                        this.drawLabel(draw, button, button.label, color);

                        continue;
                    }

                    boolean active = this.isActive(button, current);
                    boolean unavailable = this.isUnavailable(button, pages, current);
                    boolean disabled = panelDisabled || unavailable;
                    int background;
                    int border;
                    int text;

                    if (disabled)
                    {
                        background = this.color(this.disabledBackground, DEFAULT_DISABLED_BACKGROUND);
                        border = this.color(this.disabledBorderColor, DEFAULT_DISABLED_BORDER_COLOR);
                        text = this.color(this.textDisabledColor, DEFAULT_TEXT_DISABLED_COLOR);
                    }
                    else if (active)
                    {
                        background = hovered
                            ? this.color(this.activeHoverBackground, DEFAULT_ACTIVE_HOVER_BACKGROUND)
                            : this.color(this.activeBackground, DEFAULT_ACTIVE_BACKGROUND);
                        border = this.color(this.activeBorderColor, DEFAULT_ACTIVE_BORDER_COLOR);
                        text = this.color(this.textActiveColor, DEFAULT_TEXT_ACTIVE_COLOR);
                    }
                    else
                    {
                        background = hovered
                            ? this.color(this.hoverBackground, DEFAULT_HOVER_BACKGROUND)
                            : this.color(this.background, DEFAULT_BACKGROUND);
                        border = hovered
                            ? this.color(this.hoverBorderColor, DEFAULT_HOVER_BORDER_COLOR)
                            : this.color(this.borderColor, DEFAULT_BORDER_COLOR);
                        text = hovered
                            ? this.color(this.textHoverColor, DEFAULT_TEXT_HOVER_COLOR)
                            : this.color(this.textColor, DEFAULT_TEXT_COLOR);
                    }

                    GuiUIUtils.fillRounded(draw, button.x1, button.y1, button.x2, button.y2, background, radius);

                    if (thickness > 0)
                    {
                        GuiUIUtils.drawRoundedOutline(draw, button.x1, button.y1, button.x2, button.y2, border,
                            thickness, radius);
                    }

                    this.drawLabel(draw, button, button.label, text);
                }

                draw.draw();
                GuiDraw.unscissor(context);
            }
        }

        super.draw(context);
    }

    /**
     * Handle left clicks on the previous, next and page number buttons.
     * Clicking an enabled button switches {@link #current} to the target page
     * index and invokes {@link #callback} with that zero-based index. Clicks
     * while disabled, clicks outside the element, clicks on the current page,
     * clicks on ellipsis separators and clicks on unavailable previous/next
     * buttons are ignored.
     *
     * <pre>{@code
     * // Called automatically by the UI screen on mouse clicks
     * boolean handled = pagination.mouseClicked(context);
     * }</pre>
     *
     * @param context GUI context containing mouse coordinates and button
     * @return true when the click changed the page, false otherwise
     */
    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (super.mouseClicked(context))
        {
            return true;
        }

        if (!this.isEnabled() || context.mouseButton != 0 || !this.area.isInside(context))
        {
            return false;
        }

        int pages = Math.max(1, this.pages);
        int current = clamp(this.current, 0, pages - 1);
        Layout layout = this.buildLayout(pages, current);

        for (Button button : layout.buttons)
        {
            if (!isInside(context, button.x1, button.y1, button.x2, button.y2))
            {
                continue;
            }

            if (button.type == TYPE_ELLIPSIS)
            {
                return false;
            }

            int target = -1;

            if (button.type == TYPE_PREV)
            {
                if (current > 0)
                {
                    target = current - 1;
                }
            }
            else if (button.type == TYPE_NEXT)
            {
                if (current < pages - 1)
                {
                    target = current + 1;
                }
            }
            else if (button.type == TYPE_PAGE)
            {
                if (button.page >= 0 && button.page < pages && button.page != current)
                {
                    target = button.page;
                }
            }

            if (target < 0 || target == current)
            {
                return false;
            }

            this.current = target;

            if (this.callback != null)
            {
                this.callback.accept(target);
            }

            return true;
        }

        return false;
    }
}
