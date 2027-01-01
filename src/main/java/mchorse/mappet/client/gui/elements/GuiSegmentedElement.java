package mchorse.mappet.client.gui.elements;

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

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Segmented control GUI element used by {@code UISegmentedComponent}.
 *
 * <p>This element renders a single horizontal row of equal-width segments in
 * the style of a CSS segmented control. The row of segments fills the whole
 * element area minus {@link #padding} on every side, with {@link #gap} pixels
 * between adjacent segments. The selected segment uses the selected
 * background colors and an optional outline in {@link #selectedBorderColor};
 * unselected segments use the normal or hover background colors. While the
 * element is disabled, all segments use the disabled background and text
 * colors and mouse clicks are ignored.</p>
 *
 * <p>Every color field is nullable and falls back to sensible defaults when
 * {@code null}: dark slate unselected segments, a bright sky blue selected
 * segment and soft white text. Clicking a segment with the left mouse button
 * updates {@link #selected} and invokes {@link #callback} with the clicked
 * index; {@code UISegmentedComponent} uses that callback to write the selected
 * string and index into the UI context data. Labels are centered within their
 * segment and trimmed with an ellipsis when they do not fit.</p>
 *
 * <pre>{@code
 * var mode = ui.segmented("Day", "Week", "Month").id("mode").selected(0);
 *
 * mode.rxy(0.5, 0.5).wh(180, 24).anchor(0.5);
 * }</pre>
 */
@Environment(EnvType.CLIENT)
public class GuiSegmentedElement extends GuiElement
{
    private static final int DEFAULT_BACKGROUND = 0xFF1E293B;
    private static final int DEFAULT_HOVER_BACKGROUND = 0xFF334155;
    private static final int DEFAULT_DISABLED_BACKGROUND = 0xFF151E2A;
    private static final int DEFAULT_SELECTED_BACKGROUND = 0xFF38BDF8;
    private static final int DEFAULT_SELECTED_HOVER_BACKGROUND = 0xFF7DD3FC;
    private static final int DEFAULT_TEXT_COLOR = 0xFFE6EDF6;
    private static final int DEFAULT_TEXT_HOVER_COLOR = 0xFFFFFFFF;
    private static final int DEFAULT_TEXT_SELECTED_COLOR = 0xFFFFFFFF;
    private static final int DEFAULT_TEXT_DISABLED_COLOR = 0xFF64748B;
    private static final int DEFAULT_BORDER_COLOR = 0xFF334155;
    private static final int DEFAULT_HOVER_BORDER_COLOR = 0xFF475569;
    private static final int DEFAULT_DISABLED_BORDER_COLOR = 0xFF1E293B;

    /** Segment labels displayed by the control, in display order. */
    public List<String> options = new ArrayList<String>();

    /** Index of the selected segment, or {@code -1} when nothing is selected. */
    public int selected = 0;

    /** Gap between adjacent segments in pixels, clamped to {@code 0..32}. */
    public int gap = 2;

    /** Inner padding between the element edges and the segments in pixels, clamped to {@code 0..32}. */
    public int padding = 2;

    /** Whether segment labels are drawn with a drop shadow. */
    public boolean textShadow = true;

    /** Background color of unselected segments, or {@code null} for the default dark slate. */
    public Integer background = DEFAULT_BACKGROUND;

    /** Background color of an unselected segment under the pointer, or {@code null} to fall back to {@link #background}. */
    public Integer hoverBackground = DEFAULT_HOVER_BACKGROUND;

    /** Background color of all segments while the element is disabled, or {@code null} to fall back to {@link #background}. */
    public Integer disabledBackground = DEFAULT_DISABLED_BACKGROUND;

    /** Background color of the selected segment, or {@code null} for the default sky blue accent. */
    public Integer selectedBackground = DEFAULT_SELECTED_BACKGROUND;

    /** Background color of the selected segment under the pointer, or {@code null} to fall back to {@link #selectedBackground}. */
    public Integer selectedHoverBackground = DEFAULT_SELECTED_HOVER_BACKGROUND;

    /** Text color of unselected segments, or {@code null} for the default soft white. */
    public Integer textColor = DEFAULT_TEXT_COLOR;

    /** Text color of an unselected segment under the pointer, or {@code null} for the default white. */
    public Integer textHoverColor = DEFAULT_TEXT_HOVER_COLOR;

    /** Text color of the selected segment, or {@code null} for the default white. */
    public Integer textSelectedColor = DEFAULT_TEXT_SELECTED_COLOR;

    /** Text color of segments while the element is disabled, or {@code null} for the default muted gray. */
    public Integer textDisabledColor = DEFAULT_TEXT_DISABLED_COLOR;

    /** Color of the outer frame around the whole control, or {@code null} for the default dark slate frame. */
    public Integer borderColor = DEFAULT_BORDER_COLOR;

    /** Color of the outer frame while the pointer is over the control, or {@code null} to fall back to {@link #borderColor}. */
    public Integer hoverBorderColor = DEFAULT_HOVER_BORDER_COLOR;

    /** Color of the outer frame while the element is disabled, or {@code null} to fall back to {@link #borderColor}. */
    public Integer disabledBorderColor = DEFAULT_DISABLED_BORDER_COLOR;

    /** Color of the outline drawn around the selected segment, or {@code null} for no selected outline. */
    public Integer selectedBorderColor = DEFAULT_SELECTED_BACKGROUND;

    /** Thickness of the outer frame and the selected segment outline in pixels, clamped to {@code 0..16}. */
    public int borderThickness = 1;

    /** Callback invoked with the clicked segment index. */
    public Consumer<Integer> callback;

    /**
     * Create a new empty segmented control element. Fill {@link #options}
     * before displaying it.
     *
     * <pre>{@code
     * var control = new GuiSegmentedElement(mc);
     * control.options.add("Day");
     * control.options.add("Week");
     * control.options.add("Month");
     * }</pre>
     *
     * @param mc Minecraft client instance
     */
    public GuiSegmentedElement(MinecraftClient mc)
    {
        super(mc);
    }

    private static int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    private int gapValue()
    {
        return clamp(this.gap, 0, 32);
    }

    private int paddingValue()
    {
        return clamp(this.padding, 0, 32);
    }

    private int borderThicknessValue()
    {
        return clamp(this.borderThickness, 0, 16);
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

    private static int normalizeColor(int color)
    {
        return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
    }

    private static int colorOr(Integer color, int fallback)
    {
        return normalizeColor(color != null ? color : fallback);
    }

    private static Integer pick(Integer primary, Integer fallback)
    {
        return primary != null ? primary : fallback;
    }

    /**
     * Compute the horizontal bounds of a segment inside the inner content
     * rectangle, splitting the available width evenly while accounting for the
     * gaps between segments.
     *
     * @param index segment index
     * @param count total amount of segments
     * @param innerX left edge of the inner content rectangle
     * @param innerW width of the inner content rectangle
     * @param gap gap between segments in pixels
     * @return two-element array containing the left and right X coordinates
     */
    private static int[] segmentBounds(int index, int count, int innerX, int innerW, int gap)
    {
        int x1 = innerX + (int) Math.round(index * (double) (innerW + gap) / count);
        int x2 = index == count - 1
            ? innerX + innerW
            : innerX + (int) Math.round((index + 1) * (double) (innerW + gap) / count) - gap;

        return new int[] {x1, x2};
    }

    /**
     * Find which segment is located under the given mouse coordinates.
     *
     * @param mouseX mouse X coordinate
     * @param mouseY mouse Y coordinate
     * @return zero-based segment index, or {@code -1} when the pointer is not over a segment
     */
    private int getSegmentAt(int mouseX, int mouseY)
    {
        int count = this.options.size();
        int pad = this.paddingValue();
        int gap = this.gapValue();
        int innerX = this.area.x + pad;
        int innerY = this.area.y + pad;
        int innerW = this.area.w - pad * 2;
        int innerH = this.area.h - pad * 2;

        if (count <= 0 || innerW <= 0 || innerH <= 0)
        {
            return -1;
        }

        if (mouseX < innerX || mouseX >= innerX + innerW || mouseY < innerY || mouseY >= innerY + innerH)
        {
            return -1;
        }

        for (int i = 0; i < count; i++)
        {
            int[] bounds = segmentBounds(i, count, innerX, innerW, gap);

            if (bounds[1] > bounds[0] && mouseX >= bounds[0] && mouseX < bounds[1])
            {
                return i;
            }
        }

        return -1;
    }

    /**
     * Fit a label into the available width, trimming it and appending an
     * ellipsis when it is too wide.
     *
     * @param font font used to measure the text
     * @param text label to fit
     * @param maxWidth maximum width in pixels
     * @return fitted label, or an empty string when nothing fits
     */
    private static String fitText(TextRenderer font, String text, int maxWidth)
    {
        if (font == null || text == null || text.isEmpty() || maxWidth <= 0)
        {
            return "";
        }

        if (font.getWidth(text) <= maxWidth)
        {
            return text;
        }

        String ellipsis = "…";
        int ellipsisWidth = font.getWidth(ellipsis);

        if (ellipsisWidth > maxWidth)
        {
            return "";
        }

        int end = text.length();

        while (end > 0 && font.getWidth(text.substring(0, end)) + ellipsisWidth > maxWidth)
        {
            end--;
        }

        return text.substring(0, end) + ellipsis;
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
     * Render the segmented control: segment backgrounds, selected outline,
     * trimmed and centered labels, and the outer frame.
     *
     * <p>When there is no draw context, the element has no area or the options
     * list is empty, nothing is painted. Out-of-range selected indices are
     * clamped and negative indices mean that no segment is selected.</p>
     *
     * <pre>{@code
     * // Called automatically by the UI screen every frame
     * control.draw(context);
     * }</pre>
     *
     * @param context GUI context for the current frame
     */
    @Override
    public void draw(GuiContext context)
    {
        DrawContext draw = context.drawContext;

        if (draw == null || this.area.w <= 0 || this.area.h <= 0 || this.options.isEmpty())
        {
            super.draw(context);
            return;
        }

        GuiDraw.bindDrawContext(draw);

        int count = this.options.size();
        int pad = this.paddingValue();
        int gap = this.gapValue();
        int thickness = this.borderThicknessValue();
        boolean disabled = !this.isEnabled();
        boolean hovered = !disabled && this.area.isInside(context);
        int selected = this.validSelected();
        int innerX = this.area.x + pad;
        int innerY = this.area.y + pad;
        int innerW = this.area.w - pad * 2;
        int innerH = this.area.h - pad * 2;

        if (innerW > 0 && innerH > 0)
        {
            int hoverIndex = disabled ? -1 : this.getSegmentAt(context.mouseX, context.mouseY);

            for (int i = 0; i < count; i++)
            {
                int[] bounds = segmentBounds(i, count, innerX, innerW, gap);
                int x1 = bounds[0];
                int x2 = bounds[1];

                if (x2 <= x1)
                {
                    continue;
                }

                boolean isSelected = i == selected;
                boolean isHovered = i == hoverIndex;
                int segmentBackground;

                if (disabled)
                {
                    segmentBackground = colorOr(pick(this.disabledBackground, this.background), DEFAULT_DISABLED_BACKGROUND);
                }
                else if (isSelected)
                {
                    Integer selectedColor = isHovered
                        ? pick(this.selectedHoverBackground, this.selectedBackground)
                        : this.selectedBackground;

                    segmentBackground = colorOr(selectedColor, DEFAULT_SELECTED_BACKGROUND);
                }
                else
                {
                    segmentBackground = isHovered
                        ? colorOr(pick(this.hoverBackground, this.background), DEFAULT_HOVER_BACKGROUND)
                        : colorOr(this.background, DEFAULT_BACKGROUND);
                }

                fillRounded(draw, x1, innerY, x2, innerY + innerH, segmentBackground, 3);

                if (isSelected && thickness > 0 && this.selectedBorderColor != null)
                {
                    GuiUIUtils.drawOutline(draw, x1, innerY, x2, innerY + innerH,
                        normalizeColor(this.selectedBorderColor), thickness);
                }

                if (this.font != null)
                {
                    String raw = i < this.options.size() ? this.options.get(i) : "";
                    String text = TextUtils.processColoredText(raw == null ? "" : raw);
                    String fitted = fitText(this.font, text, x2 - x1 - 6);

                    if (!fitted.isEmpty())
                    {
                        int textColor;

                        if (disabled)
                        {
                            textColor = colorOr(this.textDisabledColor, DEFAULT_TEXT_DISABLED_COLOR);
                        }
                        else if (isSelected)
                        {
                            textColor = colorOr(this.textSelectedColor, DEFAULT_TEXT_SELECTED_COLOR);
                        }
                        else if (isHovered)
                        {
                            textColor = colorOr(this.textHoverColor, DEFAULT_TEXT_HOVER_COLOR);
                        }
                        else
                        {
                            textColor = colorOr(this.textColor, DEFAULT_TEXT_COLOR);
                        }

                        int textWidth = this.font.getWidth(fitted);
                        int textX = x1 + (x2 - x1 - textWidth) / 2;
                        int textY = innerY + (innerH - this.font.fontHeight) / 2;

                        draw.drawText(this.font, fitted, textX, textY, textColor, this.textShadow);
                    }
                }
            }
        }

        if (thickness > 0)
        {
            int frameColor;

            if (disabled)
            {
                frameColor = this.disabledBorderColor != null
                    ? normalizeColor(this.disabledBorderColor)
                    : colorOr(this.borderColor, DEFAULT_DISABLED_BORDER_COLOR);
            }
            else if (hovered)
            {
                frameColor = this.hoverBorderColor != null
                    ? normalizeColor(this.hoverBorderColor)
                    : colorOr(this.borderColor, DEFAULT_HOVER_BORDER_COLOR);
            }
            else
            {
                frameColor = colorOr(this.borderColor, DEFAULT_BORDER_COLOR);
            }

            GuiUIUtils.drawOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(), frameColor, thickness);
        }

        super.draw(context);
    }

    /**
     * Handle left clicks on segments. Clicking a segment selects it and
     * invokes {@link #callback} with its index. Clicks are ignored when the
     * element is disabled, when the click is outside the element area, when
     * no segment is under the pointer, or when a button other than the left
     * mouse button was used.
     *
     * <pre>{@code
     * // Called automatically by the UI screen on mouse clicks
     * boolean handled = control.mouseClicked(context);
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

        int index = this.getSegmentAt(context.mouseX, context.mouseY);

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
}
