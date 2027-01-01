package mchorse.mappet.client.gui.elements;

import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;

/**
 * Scrollable item grid GUI element used by {@code UIItemGridComponent}.
 *
 * <p>This element renders a grid of rounded cells. Every cell contains the
 * 16x16 Minecraft item icon resolved from an item ID string, centered and
 * scaled up or down to fit the configured {@link #cellSize}. If an item has
 * a count greater than one, the count is drawn at the bottom-right corner of
 * the cell on top of the icon. Invalid or empty item IDs produce an empty
 * cell (unknown IDs show a small question mark).</p>
 *
 * <p>Cells highlight on hover and for the selected index. When the grid is
 * taller than the element, the mouse wheel scrolls the content and a rounded
 * scrollbar is drawn at the right edge; the scrollbar thumb can also be
 * dragged with the left mouse button. Clicking a cell selects it and invokes
 * {@link #callback} with the clicked index; {@code UIItemGridComponent} uses
 * that callback to write the selection into the UI context data.</p>
 *
 * <pre>{@code
 * var grid = ui.itemGrid("minecraft:diamond", "minecraft:gold_ingot")
 *     .id("shop").selected(0).columns(4).cellSize(24);
 *
 * grid.rxy(0.5, 0.5).wh(180, 120).anchor(0.5);
 * }</pre>
 */
@Environment(EnvType.CLIENT)
public class GuiItemGridElement extends GuiElement
{
    /** Item IDs rendered by the grid, in row-major order. */
    public List<String> items = new ArrayList<String>();

    /** Optional stack counts matched to {@link #items} by index; missing entries default to 1. */
    public List<Integer> counts = new ArrayList<Integer>();

    /** Index of the currently selected cell, or {@code -1} when nothing is selected. */
    public int selected = -1;

    /** Number of columns in the grid, clamped to {@code 1..64}. */
    public int columns = 5;

    /** Side length of a single cell in pixels, clamped to {@code 12..64}. */
    public int cellSize = 22;

    /** Gap between adjacent cells in pixels, clamped to {@code 0..32}. */
    public int gap = 3;

    /** Inner padding between the element border and the cells, clamped to {@code 0..32}. */
    public int padding = 4;

    /**
     * Custom corner radius in pixels for the outer element background, border
     * and cells. When {@code 0}, the default small rounded corners of cells and
     * background are kept and the outer border stays square.
     */
    public int radius = 0;

    /** Optional background color of the whole element, or {@code null} for none. */
    public Integer background;

    /** Optional background color of the whole element while hovered, or {@code null} for none. */
    public Integer hoverBackground;

    /** Optional background color of the whole element while a cell is selected, or {@code null} for none. */
    public Integer selectedBackground;

    /** Optional background color of the whole element while disabled, or {@code null} for none. */
    public Integer disabledBackground;

    /** Background color of a normal cell. */
    public Integer slotBackground = 0x66101820;

    /** Background color of a hovered cell. */
    public Integer slotHoverBackground = 0x88243446;

    /** Background color of the selected cell. */
    public Integer slotSelectedBackground = 0xCC2A6F9E;

    /** Optional border color around the whole element, or {@code null} for no border. */
    public Integer borderColor;

    /** Border thickness of the whole element in pixels. */
    public int borderThickness = 1;

    /** Optional border color around every cell, or {@code null} for no cell borders. */
    public Integer slotBorderColor;

    /** Border thickness of every cell in pixels. */
    public int slotBorderThickness = 1;

    /** Color of the scrollbar thumb. */
    public Integer scrollbarColor = 0xCC8FA6BF;

    /** Color of the scrollbar track. */
    public Integer scrollbarTrackColor = 0x44101820;

    /** Width of the scrollbar in pixels, clamped to {@code 1..16}. */
    public int scrollbarWidth = 4;

    /** Callback invoked with the clicked cell index (also called for the already selected cell). */
    public IntConsumer callback;

    /** Current vertical scroll offset in pixels. */
    private int scroll;

    /** Whether the scrollbar thumb is currently being dragged. */
    private boolean draggingScrollbar;

    /** Cache of resolved item stacks keyed by trimmed item ID. */
    private final Map<String, ItemStack> stackCache = new HashMap<String, ItemStack>();

    /**
     * Create a new empty item grid element.
     *
     * <pre>{@code
     * var grid = ui.itemGrid("minecraft:diamond").id("shop");
     * }</pre>
     *
     * @param mc Minecraft client instance
     */
    public GuiItemGridElement(MinecraftClient mc)
    {
        super(mc);
    }

    /**
     * Drop all cached item stacks so item IDs are resolved again on the next
     * frame. Call this after replacing {@link #items} or when custom items
     * might have been registered at runtime.
     *
     * <pre>{@code
     * this.applyTo(grid);
     * grid.invalidateCache();
     * }</pre>
     */
    public void invalidateCache()
    {
        this.stackCache.clear();
    }

    private int columnsValue()
    {
        return Math.max(1, Math.min(64, this.columns));
    }

    private int cellSizeValue()
    {
        return Math.max(12, Math.min(64, this.cellSize));
    }

    private int gapValue()
    {
        return Math.max(0, Math.min(32, this.gap));
    }

    private int paddingValue()
    {
        return Math.max(0, Math.min(32, this.padding));
    }

    private int scrollbarWidthValue()
    {
        return this.scrollbarWidth <= 0 ? 4 : Math.max(1, Math.min(16, this.scrollbarWidth));
    }

    private int validSelected()
    {
        if (this.selected < 0 || this.selected >= this.items.size())
        {
            return -1;
        }

        return this.selected;
    }

    private int getCount(int index)
    {
        if (index < 0 || index >= this.counts.size())
        {
            return 1;
        }

        Integer count = this.counts.get(index);

        return count == null ? 1 : Math.max(1, count);
    }

    private int contentHeight()
    {
        int cols = this.columnsValue();
        int rows = this.items.isEmpty() ? 0 : (this.items.size() + cols - 1) / cols;
        int pad = this.paddingValue();

        return pad * 2 + rows * this.cellSizeValue() + Math.max(0, rows - 1) * this.gapValue();
    }

    private int maxScroll()
    {
        return Math.max(0, this.contentHeight() - Math.max(0, this.area.h));
    }

    private int clampScroll()
    {
        this.scroll = Math.max(0, Math.min(this.maxScroll(), this.scroll));

        return this.scroll;
    }

    private int innerX()
    {
        return this.area.x + this.paddingValue();
    }

    private int innerY()
    {
        return this.area.y + this.paddingValue();
    }

    private int innerHeight()
    {
        return Math.max(0, this.area.h - this.paddingValue() * 2);
    }

    private int innerWidth(boolean scrollbar)
    {
        int width = this.area.w - this.paddingValue() * 2 - (scrollbar ? this.scrollbarWidthValue() + 3 : 0);

        return Math.max(1, width);
    }

    private int scrollbarX()
    {
        return this.area.ex() - this.paddingValue() - this.scrollbarWidthValue();
    }

    private int trackY()
    {
        return this.area.y + this.paddingValue();
    }

    private int trackHeight()
    {
        return Math.max(0, this.area.h - this.paddingValue() * 2);
    }

    private int thumbHeight(int contentHeight)
    {
        int track = this.trackHeight();

        if (track <= 0 || contentHeight <= 0)
        {
            return track;
        }

        double visibleRatio = Math.max(0, this.area.h) / (double) contentHeight;
        int height = (int) Math.round(track * visibleRatio);

        return Math.max(10, Math.min(track, height));
    }

    private int thumbY(int contentHeight, int maxScroll)
    {
        int track = this.trackHeight();
        int thumb = this.thumbHeight(contentHeight);

        if (maxScroll <= 0 || track <= thumb)
        {
            return this.trackY();
        }

        return this.trackY() + (int) Math.round((track - thumb) * (this.scroll / (double) maxScroll));
    }

    private boolean isOverScrollbar(int mouseX, int mouseY)
    {
        if (this.maxScroll() <= 0)
        {
            return false;
        }

        int x = this.scrollbarX();
        int width = this.scrollbarWidthValue();
        int y = this.trackY();
        int height = this.trackHeight();

        return height > 0 && mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    private void scrollToMouse(int mouseY)
    {
        int max = this.maxScroll();

        if (max <= 0)
        {
            return;
        }

        int track = this.trackHeight();
        int thumb = this.thumbHeight(this.contentHeight());
        double ratio = (mouseY - this.trackY() - thumb / 2.0) / Math.max(1, track - thumb);

        ratio = Math.max(0, Math.min(1, ratio));
        this.scroll = (int) Math.round(ratio * max);
    }

    private int getCellAt(int mouseX, int mouseY)
    {
        if (this.items.isEmpty() || this.area.w <= 0 || this.area.h <= 0)
        {
            return -1;
        }

        int innerH = this.innerHeight();

        if (innerH <= 0)
        {
            return -1;
        }

        int innerX = this.innerX();
        int innerY = this.innerY();
        int innerW = this.innerWidth(this.maxScroll() > 0);

        if (mouseX < innerX || mouseX >= innerX + innerW || mouseY < innerY || mouseY >= innerY + innerH)
        {
            return -1;
        }

        int size = this.cellSizeValue();
        int step = size + this.gapValue();
        int relX = mouseX - innerX;
        int relY = mouseY - innerY + this.scroll;
        int col = relX / step;
        int row = relY / step;

        if (col < 0 || col >= this.columnsValue() || row < 0)
        {
            return -1;
        }

        if (relX % step >= size || relY % step >= size)
        {
            return -1;
        }

        int index = row * this.columnsValue() + col;

        return index >= 0 && index < this.items.size() ? index : -1;
    }

    private ItemStack resolveStack(String id)
    {
        if (id == null)
        {
            return ItemStack.EMPTY;
        }

        String trimmed = id.trim();

        if (trimmed.isEmpty())
        {
            return ItemStack.EMPTY;
        }

        ItemStack cached = this.stackCache.get(trimmed);

        if (cached != null)
        {
            return cached;
        }

        ItemStack stack = ItemStack.EMPTY;
        Identifier location = Identifier.tryParse(trimmed);

        if (location != null)
        {
            Item item = Registries.ITEM.getOrEmpty(location).orElse(null);

            if (item != null && item != Items.AIR)
            {
                stack = new ItemStack(item);
            }
        }

        this.stackCache.put(trimmed, stack);

        return stack;
    }

    private static int normalizeColor(int color)
    {
        return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
    }

    /**
     * Render the grid, its cells, item icons, counts, scrollbar and borders.
     *
     * <p>Item icons are drawn with {@link DrawContext#drawItem(ItemStack, int, int)}
     * under a matrix that centers and scales the 16x16 icon inside the cell.
     * Because the item renderer writes depth values, the draw buffer is
     * flushed and the depth buffer cleared after every item so later cells,
     * overlays and siblings are never hidden behind an icon.</p>
     *
     * <pre>{@code
     * // Called automatically by the UI screen every frame
     * grid.draw(context);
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
            this.scrollToMouse(context.mouseY);
        }

        int maxScroll = this.clampScroll();
        boolean disabled = !this.isEnabled();
        boolean hovered = !disabled && this.area.isInside(context);
        int selected = this.validSelected();
        boolean hasSelection = selected >= 0;

        Integer background = null;

        if (disabled)
        {
            background = this.disabledBackground != null ? this.disabledBackground : this.background;
        }
        else if (hovered)
        {
            background = this.hoverBackground != null
                ? this.hoverBackground
                : (hasSelection && this.selectedBackground != null ? this.selectedBackground : this.background);
        }
        else if (hasSelection)
        {
            background = this.selectedBackground != null ? this.selectedBackground : this.background;
        }
        else
        {
            background = this.background;
        }

        int customRadius = Math.max(0, this.radius);
        int containerRadius = customRadius > 0 ? customRadius : 3;
        int slotRadius = customRadius > 0 ? customRadius : 2;

        if (background != null)
        {
            GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                normalizeColor(background), containerRadius);
        }

        int pad = this.paddingValue();
        int innerX = this.innerX();
        int innerY = this.innerY();
        int innerH = this.innerHeight();
        boolean scrollbar = maxScroll > 0;
        int innerW = this.innerWidth(scrollbar);

        if (innerH > 0)
        {
            int size = this.cellSizeValue();
            int step = size + this.gapValue();
            int cols = this.columnsValue();
            float scale = Math.max(0.25f, Math.min(4f, (size - 4) / 16f));
            int hoverIndex = -1;

            if (!disabled && !this.draggingScrollbar && !this.isOverScrollbar(context.mouseX, context.mouseY))
            {
                hoverIndex = this.getCellAt(context.mouseX, context.mouseY);
            }

            /* Flush already batched draws before changing GL scissor state */
            draw.draw();
            GuiDraw.scissor(innerX, innerY, innerW, innerH, context);

            for (int i = 0; i < this.items.size(); i++)
            {
                int cellX = innerX + (i % cols) * step;
                int cellY = innerY + (i / cols) * step - this.scroll;

                if (cellY + size <= innerY || cellY >= innerY + innerH)
                {
                    continue;
                }

                boolean cellSelected = i == selected;
                Integer slotBg;

                if (cellSelected && this.slotSelectedBackground != null)
                {
                    slotBg = this.slotSelectedBackground;
                }
                else if (!disabled && i == hoverIndex && this.slotHoverBackground != null)
                {
                    slotBg = this.slotHoverBackground;
                }
                else
                {
                    slotBg = this.slotBackground;
                }

                if (slotBg != null)
                {
                    GuiUIUtils.fillRounded(draw, cellX, cellY, cellX + size, cellY + size,
                        normalizeColor(slotBg), slotRadius);
                }

                String itemId = this.items.get(i);
                ItemStack stack = this.resolveStack(itemId);
                float centerX = cellX + size / 2f;
                float centerY = cellY + size / 2f;

                if (!stack.isEmpty())
                {
                    MatrixStack matrices = draw.getMatrices();

                    matrices.push();
                    matrices.translate(centerX, centerY, 0f);
                    matrices.scale(scale, scale, 1f);
                    draw.drawItem(stack, -8, -8);
                    matrices.pop();

                    /* Flush the item and clear the depth it wrote so following
                       fills/texts and sibling elements stay on top. */
                    draw.draw();
                    GuiDraw.clearDepth();

                    int count = this.getCount(i);

                    if (count > 1 && this.font != null)
                    {
                        String text = String.valueOf(count);
                        float countScale = Math.max(0.75f, Math.min(2f, scale));
                        float textWidth = this.font.getWidth(text) * countScale;
                        float textX = Math.max(cellX + 1f, centerX + size / 2f - 1f - textWidth);
                        float textY = centerY + size / 2f - 1f - this.font.fontHeight * countScale;

                        matrices.push();
                        matrices.translate(textX, textY, 0f);
                        matrices.scale(countScale, countScale, 1f);
                        draw.drawText(this.font, text, 0, 0, 0xFFFFFFFF, true);
                        matrices.pop();
                    }
                }
                else if (itemId != null && !itemId.trim().isEmpty() && this.font != null)
                {
                    String mark = "?";
                    int markWidth = this.font.getWidth(mark);

                    draw.drawText(this.font, mark, (int) (cellX + (size - markWidth) / 2f),
                        (int) (cellY + (size - this.font.fontHeight) / 2f), 0xFF8A97A6, false);
                }

                if (this.slotBorderColor != null)
                {
                    int thickness = Math.max(0, Math.min(16, this.slotBorderThickness));

                    if (thickness > 0)
                    {
                        if (customRadius > 0)
                        {
                            GuiUIUtils.drawRoundedOutline(draw, cellX, cellY, cellX + size, cellY + size,
                                normalizeColor(this.slotBorderColor), thickness, slotRadius);
                        }
                        else
                        {
                            GuiUIUtils.drawOutline(draw, cellX, cellY, cellX + size, cellY + size,
                                normalizeColor(this.slotBorderColor), thickness);
                        }
                    }
                }
            }

            if (disabled)
            {
                draw.fill(innerX, innerY, innerX + innerW, innerY + innerH, 0x66000000);
            }

            /* Flush clipped draws while scissor is still active */
            draw.draw();
            GuiDraw.unscissor(context);
        }

        if (scrollbar)
        {
            int scrollbarX = this.scrollbarX();
            int scrollbarW = this.scrollbarWidthValue();
            int trackY = this.trackY();
            int trackH = this.trackHeight();
            int contentH = this.contentHeight();
            int thumbH = this.thumbHeight(contentH);
            int thumbY = this.thumbY(contentH, maxScroll);
            int scrollRadius = Math.min(2, scrollbarW / 2);

            if (trackH > 0)
            {
                if (this.scrollbarTrackColor != null)
                {
                    GuiUIUtils.fillRounded(draw, scrollbarX, trackY, scrollbarX + scrollbarW, trackY + trackH,
                        normalizeColor(this.scrollbarTrackColor), scrollRadius);
                }

                if (this.scrollbarColor != null && thumbH > 0)
                {
                    GuiUIUtils.fillRounded(draw, scrollbarX, thumbY, scrollbarX + scrollbarW, thumbY + thumbH,
                        normalizeColor(this.scrollbarColor), scrollRadius);
                }
            }
        }

        if (this.borderColor != null)
        {
            int thickness = Math.max(0, Math.min(16, this.borderThickness));

            if (thickness > 0)
            {
                if (customRadius > 0)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(this.borderColor), thickness, customRadius);
                }
                else
                {
                    GuiUIUtils.drawOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(this.borderColor), thickness);
                }
            }
        }

        super.draw(context);
    }

    /**
     * Handle left clicks: clicking the scrollbar starts dragging it, clicking
     * a cell selects that cell and invokes {@link #callback}. The click
     * calculation accounts for {@link #padding}, {@link #gap},
     * {@link #columns} and the current scroll offset.
     *
     * <pre>{@code
     * // Called automatically by the UI screen on mouse clicks
     * boolean handled = grid.mouseClicked(context);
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

        this.clampScroll();

        if (this.isOverScrollbar(context.mouseX, context.mouseY))
        {
            this.draggingScrollbar = true;
            this.scrollToMouse(context.mouseY);

            return true;
        }

        int index = this.getCellAt(context.mouseX, context.mouseY);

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
     * Scroll the grid vertically with the mouse wheel while the cursor is
     * inside the element and the content overflows the visible height.
     *
     * <pre>{@code
     * // Called automatically by the UI screen on mouse wheel events
     * boolean handled = grid.mouseScrolled(context);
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

        int max = this.maxScroll();

        if (max <= 0)
        {
            return false;
        }

        int step = Math.max(this.cellSizeValue() + this.gapValue(), 12);

        this.scroll = Math.max(0, Math.min(max, this.scroll + (context.mouseWheel > 0 ? step : -step)));

        return true;
    }

    /**
     * Stop dragging the scrollbar when the left mouse button is released.
     *
     * <pre>{@code
     * // Called automatically by the UI screen when a mouse button is released
     * grid.mouseReleased(context);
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
