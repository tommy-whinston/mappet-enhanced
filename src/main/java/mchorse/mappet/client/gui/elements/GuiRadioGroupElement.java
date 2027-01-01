package mchorse.mappet.client.gui.elements;

import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.utils.TextUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Radio group GUI element used by {@code UIRadioGroupComponent}.
 *
 * <p>This element renders a single-choice list of options. Every option is a
 * clickable row with a pixel-perfect radio circle (ring, fill and inner dot),
 * a label and hover/selected/disabled colors. In vertical mode every option
 * occupies a full-width row; in horizontal mode options flow left to right
 * and wrap onto new rows when they no longer fit the available width.</p>
 *
 * <p>When the laid out options are taller than the element, a scrollbar is
 * shown on the right edge (scroll wheel and thumb dragging are supported).
 * Clicking an option updates {@link #selected} and invokes
 * {@link #callback} with the clicked index; {@code UIRadioGroupComponent}
 * uses that callback to write the selected string and index into the UI
 * context data.</p>
 *
 * <pre>{@code
 * var quality = ui.radioGroup("Low", "Medium", "High")
 *     .id("quality").selected(1).horizontal(false);
 *
 * quality.rxy(0.5, 0.5).wh(160, 90).anchor(0.5);
 * }</pre>
 */
@Environment(EnvType.CLIENT)
public class GuiRadioGroupElement extends GuiElement
{
    /** Option labels displayed by the group, in display order. */
    public List<String> options = new ArrayList<String>();

    /** Index of the selected option, or {@code -1} when nothing is selected. */
    public int selected = 0;

    /** Whether options flow left to right (wrapping) instead of stacking vertically. */
    public boolean horizontal = false;

    /** Gap between options (and between wrapped rows in horizontal mode) in pixels. */
    public int gap = 2;

    /** Inner padding between the element border and the options in pixels. */
    public int padding = 4;

    /** Diameter of the radio circle in pixels, clamped to {@code 8..24}. */
    public int radioSize = 12;

    /** Optional background color of the whole group, or {@code null} for none. */
    public Integer background;

    /** Background color of the hovered option row, or {@code null} for none. */
    public Integer hoverBackground = 0x22FFFFFF;

    /** Optional background color of the whole group while disabled, or {@code null} to fall back to {@link #background}. */
    public Integer disabledBackground;

    /** Optional background color of a normal option row, or {@code null} for none. */
    public Integer optionBackground;

    /** Optional background color of the selected option row, or {@code null} for none. */
    public Integer optionSelectedBackground = 0x262E7DD1;

    /** Optional background color of option rows while the group is disabled, or {@code null} to fall back to {@link #optionBackground}. */
    public Integer optionDisabledBackground;

    /** Fill color of a normal radio circle. */
    public Integer radioColor = 0xFF131C26;

    /** Fill color of a hovered radio circle. */
    public Integer radioHoverColor = 0xFF1D2C3C;

    /** Fill color of a radio circle while the group is disabled. */
    public Integer radioDisabledColor = 0xFF12161B;

    /** Fill color of a selected radio circle. */
    public Integer radioSelectedColor = 0xFF1F5FA8;

    /** Ring (outline) color of a normal or hovered radio circle. */
    public Integer circleColor = 0xFF6B7C8F;

    /** Ring (outline) color of a selected radio circle. */
    public Integer selectedColor = 0xFF6CC0FF;

    /** Color of the inner dot drawn inside a selected radio circle. */
    public Integer checkColor = 0xFFFFFFFF;

    /** Text color of a normal option. */
    public Integer textColor = 0xFFE6EDF3;

    /** Text color of a hovered option. */
    public Integer textHoverColor = 0xFFFFFFFF;

    /** Text color of the selected option. */
    public Integer textSelectedColor = 0xFF8CCBFF;

    /** Text color of options while the group is disabled. */
    public Integer textDisabledColor = 0xFF7A8694;

    /** Whether option labels are drawn with a drop shadow. */
    public boolean textShadow = true;

    /** Optional border color around the whole group, or {@code null} for no border. */
    public Integer borderColor;

    /** Border thickness of the group in pixels. */
    public int borderThickness = 1;

    /** Color of the scrollbar thumb. */
    public Integer scrollbarColor = 0xCC8FA6BF;

    /** Color of the scrollbar track. */
    public Integer scrollbarTrackColor = 0x44101820;

    /** Width of the scrollbar in pixels, clamped to {@code 1..16}. */
    public int scrollbarWidth = 4;

    /** Callback invoked with the clicked option index. */
    public IntConsumer callback;

    /** Current vertical scroll offset in pixels. */
    private int scroll;

    /** Whether the scrollbar thumb is currently being dragged. */
    private boolean draggingScrollbar;

    /**
     * Create a new empty radio group element.
     *
     * <pre>{@code
     * var group = new GuiRadioGroupElement(mc);
     * group.options.add("Low");
     * group.options.add("High");
     * }</pre>
     *
     * @param mc Minecraft client instance
     */
    public GuiRadioGroupElement(MinecraftClient mc)
    {
        super(mc);
    }

    private int gapValue()
    {
        return Math.max(0, Math.min(32, this.gap));
    }

    private int paddingValue()
    {
        return Math.max(0, Math.min(32, this.padding));
    }

    private int radioSizeValue()
    {
        return Math.max(8, Math.min(24, this.radioSize));
    }

    private int scrollbarWidthValue()
    {
        return this.scrollbarWidth <= 0 ? 4 : Math.max(1, Math.min(16, this.scrollbarWidth));
    }

    private int validSelected()
    {
        int size = this.options.size();

        if (size <= 0 || this.selected < 0)
        {
            return -1;
        }

        return Math.min(this.selected, size - 1);
    }

    private static String processed(String option)
    {
        return TextUtils.processColoredText(option == null ? "" : option);
    }

    /**
     * Precomputed placement of all options relative to the current element
     * area and scroll offset.
     */
    private static class Layout
    {
        final List<int[]> boxes = new ArrayList<int[]>();
        int innerX;
        int innerY;
        int innerW;
        int innerH;
        int pad;
        int contentHeight;
        int maxScroll;
    }

    private Layout computeLayout(int reserve, int scroll)
    {
        Layout layout = new Layout();
        int pad = this.paddingValue();
        int size = this.radioSizeValue();
        int gap = this.gapValue();
        int rowHeight = Math.max(size + 6, 16);
        int count = this.options.size();

        layout.pad = pad;
        layout.innerX = this.area.x + pad;
        layout.innerY = this.area.y + pad;
        layout.innerW = Math.max(1, this.area.w - pad * 2 - reserve);
        layout.innerH = Math.max(0, this.area.h - pad * 2);

        if (this.horizontal)
        {
            int x = 0;
            int relY = 0;

            for (int i = 0; i < count; i++)
            {
                String text = processed(this.options.get(i));
                int textWidth = this.font == null ? 0 : this.font.getWidth(text);
                int width = Math.min(layout.innerW, 4 + size + 6 + textWidth + 4);

                if (x > 0 && x + width > layout.innerW)
                {
                    x = 0;
                    relY += rowHeight + gap;
                }

                layout.boxes.add(new int[] {layout.innerX + x, layout.innerY + relY - scroll, width, rowHeight});
                x += width + gap;
            }

            layout.contentHeight = pad * 2 + (count == 0 ? 0 : relY + rowHeight);
        }
        else
        {
            int relY = 0;

            for (int i = 0; i < count; i++)
            {
                layout.boxes.add(new int[] {layout.innerX, layout.innerY + relY - scroll, layout.innerW, rowHeight});
                relY += rowHeight + gap;
            }

            layout.contentHeight = pad * 2 + (count == 0 ? 0 : relY - gap);
        }

        return layout;
    }

    private Layout buildLayout()
    {
        int visible = Math.max(0, this.area.h);
        Layout probe = this.computeLayout(0, 0);
        int maxScroll = Math.max(0, probe.contentHeight - visible);
        int reserve = 0;

        if (maxScroll > 0)
        {
            reserve = this.scrollbarWidthValue() + 3;
            Layout withBar = this.computeLayout(reserve, 0);

            maxScroll = Math.max(0, withBar.contentHeight - visible);
        }

        this.scroll = Math.max(0, Math.min(maxScroll, this.scroll));

        Layout layout = reserve > 0 ? this.computeLayout(reserve, this.scroll) : probe;

        layout.maxScroll = maxScroll;

        return layout;
    }

    private int scrollbarX(Layout layout)
    {
        return this.area.ex() - layout.pad - this.scrollbarWidthValue();
    }

    private int trackY(Layout layout)
    {
        return this.area.y + layout.pad;
    }

    private int trackHeight(Layout layout)
    {
        return Math.max(0, this.area.h - layout.pad * 2);
    }

    private int thumbHeight(Layout layout)
    {
        int track = this.trackHeight(layout);

        if (track <= 0 || layout.contentHeight <= 0)
        {
            return track;
        }

        double visibleRatio = Math.max(0, this.area.h) / (double) layout.contentHeight;
        int height = (int) Math.round(track * visibleRatio);

        return Math.max(10, Math.min(track, height));
    }

    private int thumbY(Layout layout)
    {
        int track = this.trackHeight(layout);
        int thumb = this.thumbHeight(layout);

        if (layout.maxScroll <= 0 || track <= thumb)
        {
            return this.trackY(layout);
        }

        return this.trackY(layout) + (int) Math.round((track - thumb) * (this.scroll / (double) layout.maxScroll));
    }

    private boolean isOverScrollbar(Layout layout, int mouseX, int mouseY)
    {
        if (layout.maxScroll <= 0)
        {
            return false;
        }

        int x = this.scrollbarX(layout);
        int width = this.scrollbarWidthValue();
        int y = this.trackY(layout);
        int height = this.trackHeight(layout);

        return height > 0 && mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    private void scrollToMouse(Layout layout, int mouseY)
    {
        if (layout.maxScroll <= 0)
        {
            return;
        }

        int track = this.trackHeight(layout);
        int thumb = this.thumbHeight(layout);
        double ratio = (mouseY - this.trackY(layout) - thumb / 2.0) / Math.max(1, track - thumb);

        ratio = Math.max(0, Math.min(1, ratio));
        this.scroll = (int) Math.round(ratio * layout.maxScroll);
    }

    private int getOptionAt(Layout layout, int mouseX, int mouseY)
    {
        if (layout.innerH <= 0 || layout.innerW <= 0)
        {
            return -1;
        }

        if (mouseX < layout.innerX || mouseX >= layout.innerX + layout.innerW
            || mouseY < layout.innerY || mouseY >= layout.innerY + layout.innerH)
        {
            return -1;
        }

        for (int i = 0; i < layout.boxes.size(); i++)
        {
            int[] box = layout.boxes.get(i);

            if (mouseX >= box[0] && mouseX < box[0] + box[2] && mouseY >= box[1] && mouseY < box[1] + box[3])
            {
                return i;
            }
        }

        return -1;
    }

    private static int normalizeColor(int color)
    {
        return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
    }

    private static int colorOr(Integer color, int fallback)
    {
        return normalizeColor(color != null ? color : fallback);
    }

    /**
     * Draw a filled rectangle with small pixel-rounded corners.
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

    /**
     * Draw a filled pixel circle as a series of horizontal spans.
     *
     * @param draw target draw context
     * @param centerX circle center X in GUI pixels
     * @param centerY circle center Y in GUI pixels
     * @param radius circle radius in GUI pixels
     * @param color ARGB color
     */
    private static void fillCircle(DrawContext draw, float centerX, float centerY, float radius, int color)
    {
        if (radius <= 0f)
        {
            return;
        }

        int minY = (int) Math.floor(centerY - radius);
        int maxY = (int) Math.ceil(centerY + radius);
        float radiusSq = radius * radius;

        for (int y = minY; y < maxY; y++)
        {
            float dy = y + 0.5f - centerY;
            float remaining = radiusSq - dy * dy;

            if (remaining <= 0f)
            {
                continue;
            }

            float half = (float) Math.sqrt(remaining);
            int x1 = (int) Math.ceil(centerX - half - 0.5f);
            int x2 = (int) Math.floor(centerX + half - 0.5f) + 1;

            if (x2 > x1)
            {
                draw.fill(x1, y, x2, y + 1, color);
            }
        }
    }

    /**
     * Render the radio group: container background, option rows, radio
     * circles with inner selection dots, labels, scrollbar and border.
     *
     * <pre>{@code
     * // Called automatically by the UI screen every frame
     * group.draw(context);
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

        if (this.draggingScrollbar)
        {
            this.scrollToMouse(this.buildLayout(), context.mouseY);
        }

        Layout layout = this.buildLayout();
        boolean disabled = !this.isEnabled();
        int selected = this.validSelected();
        Integer background = disabled
            ? (this.disabledBackground != null ? this.disabledBackground : this.background)
            : this.background;

        if (background != null)
        {
            fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(), normalizeColor(background), 3);
        }

        if (layout.innerH > 0 && layout.innerW > 0)
        {
            int hoverIndex = -1;

            if (!disabled && !this.draggingScrollbar && !this.isOverScrollbar(layout, context.mouseX, context.mouseY))
            {
                hoverIndex = this.getOptionAt(layout, context.mouseX, context.mouseY);
            }

            int size = this.radioSizeValue();
            float radius = size / 2f;
            float ringThickness = Math.max(1f, size / 8f);
            float dotRadius = Math.max(1.5f, size * 0.2f);

            /* Flush already batched draws before changing GL scissor state */
            draw.draw();
            GuiDraw.scissor(layout.innerX, layout.innerY, layout.innerW, layout.innerH, context);

            for (int i = 0; i < layout.boxes.size() && i < this.options.size(); i++)
            {
                int[] box = layout.boxes.get(i);

                if (box[1] + box[3] <= layout.innerY || box[1] >= layout.innerY + layout.innerH)
                {
                    continue;
                }

                boolean isSelected = i == selected;
                boolean hovered = i == hoverIndex;
                Integer rowBackground;

                if (disabled)
                {
                    rowBackground = this.optionDisabledBackground != null ? this.optionDisabledBackground : this.optionBackground;
                }
                else if (isSelected && this.optionSelectedBackground != null)
                {
                    rowBackground = this.optionSelectedBackground;
                }
                else if (hovered && this.hoverBackground != null)
                {
                    rowBackground = this.hoverBackground;
                }
                else
                {
                    rowBackground = this.optionBackground;
                }

                if (rowBackground != null)
                {
                    fillRounded(draw, box[0], box[1], box[0] + box[2], box[1] + box[3], normalizeColor(rowBackground), 2);
                }

                Integer fill;
                Integer ring;

                if (disabled)
                {
                    fill = GuiUIUtils.stateColor(this.radioColor, this.radioHoverColor, this.radioDisabledColor, true, false);
                    ring = this.circleColor;
                }
                else if (isSelected)
                {
                    fill = this.radioSelectedColor != null ? this.radioSelectedColor : this.radioColor;
                    ring = this.selectedColor != null ? this.selectedColor : this.circleColor;
                }
                else
                {
                    fill = GuiUIUtils.stateColor(this.radioColor, this.radioHoverColor, this.radioDisabledColor, false, hovered);
                    ring = this.circleColor;
                }

                int fillColor = colorOr(fill, 0xFF131C26);
                int ringColor = colorOr(ring, 0xFF6B7C8F);
                int circleX = box[0] + 4;
                int circleY = box[1] + (box[3] - size) / 2;
                float centerX = circleX + size / 2f;
                float centerY = circleY + size / 2f;

                fillCircle(draw, centerX, centerY, radius, ringColor);
                fillCircle(draw, centerX, centerY, Math.max(0f, radius - ringThickness), fillColor);

                if (isSelected)
                {
                    fillCircle(draw, centerX, centerY, dotRadius, colorOr(this.checkColor, 0xFFFFFFFF));
                }

                if (this.font != null)
                {
                    String text = processed(this.options.get(i));
                    Integer base = isSelected ? this.textSelectedColor : this.textColor;
                    Integer hover = isSelected ? this.textSelectedColor : this.textHoverColor;
                    Integer stateColor = GuiUIUtils.stateColor(base, hover, this.textDisabledColor, disabled, hovered);
                    int textX = circleX + size + 6;
                    int textY = box[1] + (box[3] - this.font.fontHeight) / 2;

                    draw.drawText(this.font, text, textX, textY, colorOr(stateColor, 0xFFFFFFFF), this.textShadow);
                }
            }

            /* Flush clipped draws while scissor is still active */
            draw.draw();
            GuiDraw.unscissor(context);
        }

        if (layout.maxScroll > 0)
        {
            int scrollbarX = this.scrollbarX(layout);
            int scrollbarW = this.scrollbarWidthValue();
            int trackY = this.trackY(layout);
            int trackH = this.trackHeight(layout);
            int thumbH = this.thumbHeight(layout);
            int thumbY = this.thumbY(layout);
            int radius = Math.min(2, scrollbarW / 2);

            if (trackH > 0)
            {
                if (this.scrollbarTrackColor != null)
                {
                    fillRounded(draw, scrollbarX, trackY, scrollbarX + scrollbarW, trackY + trackH,
                        normalizeColor(this.scrollbarTrackColor), radius);
                }

                if (this.scrollbarColor != null && thumbH > 0)
                {
                    fillRounded(draw, scrollbarX, thumbY, scrollbarX + scrollbarW, thumbY + thumbH,
                        normalizeColor(this.scrollbarColor), radius);
                }
            }
        }

        if (this.borderColor != null)
        {
            int thickness = Math.max(0, Math.min(16, this.borderThickness));

            if (thickness > 0)
            {
                GuiUIUtils.drawOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    normalizeColor(this.borderColor), thickness);
            }
        }

        super.draw(context);
    }

    /**
     * Handle left clicks on options and on the scrollbar. Clicking an option
     * selects it and invokes {@link #callback} with its index.
     *
     * <pre>{@code
     * // Called automatically by the UI screen on mouse clicks
     * boolean handled = group.mouseClicked(context);
     * }</pre>
     *
     * @param context GUI context containing mouse coordinates and button
     * @return true when the click was consumed by this element
     */
    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (super.mouseClicked(context))
        {
            return true;
        }

        if (!this.isEnabled() || !this.area.isInside(context) || context.mouseButton != 0)
        {
            return false;
        }

        Layout layout = this.buildLayout();

        if (this.isOverScrollbar(layout, context.mouseX, context.mouseY))
        {
            this.draggingScrollbar = true;
            this.scrollToMouse(layout, context.mouseY);

            return true;
        }

        int index = this.getOptionAt(layout, context.mouseX, context.mouseY);

        if (index >= 0)
        {
            this.selected = index;

            if (this.callback != null)
            {
                this.callback.accept(index);
            }

            return true;
        }

        return false;
    }

    /**
     * Scroll the options vertically with the mouse wheel while the cursor is
     * inside the element and the content overflows the visible height.
     *
     * <pre>{@code
     * // Called automatically by the UI screen on mouse wheel events
     * boolean handled = group.mouseScrolled(context);
     * }</pre>
     *
     * @param context GUI context containing mouse coordinates and wheel delta
     * @return true when the wheel event was consumed
     */
    @Override
    public boolean mouseScrolled(GuiContext context)
    {
        if (super.mouseScrolled(context))
        {
            return true;
        }

        if (!this.isEnabled() || !this.area.isInside(context) || context.mouseWheel == 0)
        {
            return false;
        }

        Layout layout = this.buildLayout();

        if (layout.maxScroll <= 0)
        {
            return false;
        }

        int step = Math.max(this.radioSizeValue() + 8, 16);

        this.scroll = Math.max(0, Math.min(layout.maxScroll, this.scroll + (context.mouseWheel > 0 ? step : -step)));

        return true;
    }

    /**
     * Stop dragging the scrollbar when the left mouse button is released.
     *
     * <pre>{@code
     * // Called automatically by the UI screen when a mouse button is released
     * group.mouseReleased(context);
     * }</pre>
     *
     * @param context GUI context of the release event
     */
    @Override
    public void mouseReleased(GuiContext context)
    {
        this.draggingScrollbar = false;
        super.mouseReleased(context);
    }
}
