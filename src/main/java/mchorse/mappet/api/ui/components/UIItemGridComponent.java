package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiItemGridElement;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.utils.ColorUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Item grid UI component.
 *
 * <p>This component displays a grid of items resolved from Minecraft item IDs
 * (for example {@code "minecraft:diamond"} or {@code "diamond"}). Every cell
 * is a rounded square that shows the item icon scaled and centered to fit the
 * cell, with the item count drawn at the bottom-right corner when the count is
 * greater than one. Cells highlight on hover and for the selected index, can
 * have their own background and border colors, and the whole grid can be
 * styled with independent background colors for normal, hovered, selected and
 * disabled states.</p>
 *
 * <p>Counts are matched to item IDs by index through {@link #counts}. When a
 * cell has no entry in {@link #counts} (or the count is less than one), it
 * defaults to {@code 1}. Items or counts that are {@code null} or empty are
 * skipped while rendering: empty IDs render an empty cell and unknown item IDs
 * render a small question mark.</p>
 *
 * <p>If all rows do not fit into the component's height, the grid becomes
 * vertically scrollable with the mouse wheel and shows a scrollbar on the
 * right edge (the scrollbar thumb can also be dragged). Clicking a cell
 * selects it. When this component has a non-empty ID, selecting a cell writes
 * the selected zero-based index as an integer under {@code id}, the item ID
 * string under {@code id + ".item"} and the stack count under
 * {@code id + ".count"} into the UI context data, and marks the component as
 * dirty using its update delay. The same values are populated by
 * {@link #populateData(NbtCompound)} so the handler receives the initial
 * selection as well.</p>
 *
 * <p>By default nothing is selected ({@link #selected} is {@code -1}). The
 * grid has no outer background by default, but it does use translucent dark
 * rounded cells so it stays readable on any screen background. Call
 * {@link #background(int)} to paint a panel behind the whole grid.</p>
 *
 * <p>This component is intended to be created through the {@code ui.itemGrid(...)}
 * builder method on a UI builder obtained with {@code mappet.createUI(...)}.
 * The example below shows a small three-column shop showcase which reports the
 * picked item to the handler script.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var shop = ui.itemGrid("minecraft:diamond", "minecraft:gold_ingot", "minecraft:emerald")
 *         .itemCounts(16, 8, 32).id("shop").columns(3).cellSize(24).selected(0)
 *         .slotBackground(0x66101820).slotHoverBackground(0x88243446)
 *         .slotSelectedBackground(0xCC2A6F9E).tooltip("Pick an item");
 *
 *     shop.rxy(0.5, 0.5).wh(104, 84).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *     var data = context.getData();
 *
 *     if (context.getLast() === "shop")
 *     {
 *         c.send("Picked: " + data.getString("shop.item") + " x" + data.getInt("shop.count") + " (#" + data.getInt("shop") + ")");
 *     }
 * }
 * }</pre>
 */
public class UIItemGridComponent extends UIComponent
{
    /**
     * Item IDs rendered by the grid in row-major order. Entries may use the
     * {@code namespace:path} form or omit the namespace (defaults to
     * {@code minecraft}). The list is live; prefer {@link #items(List)} or
     * {@link #items(String...)} when changing it so the client is notified.
     */
    public List<String> items = new ArrayList<String>();

    /**
     * Stack counts matched to {@link #items} by index. Missing entries and
     * values below one are treated as {@code 1}. The list is live; prefer
     * {@link #itemCounts(List)} or {@link #itemCounts(int...)} when changing
     * it.
     */
    public List<Integer> counts = new ArrayList<Integer>();

    /**
     * Zero-based index of the selected cell, or {@code -1} when nothing is
     * selected. Negative values mean "no selection"; values beyond the last
     * item are clamped to the last item while rendering and serializing data.
     */
    public int selected = -1;

    /** Number of columns in the grid. Clamped to {@code 1..64}; default is 5. */
    public int columns = 5;

    /** Side length of every cell in pixels. Clamped to {@code 12..64}; default is 22. */
    public int cellSize = 22;

    /** Gap between adjacent cells in pixels. Clamped to {@code 0..32}; default is 3. */
    public int gap = 3;

    /** Inner padding between the grid edges and the cells in pixels. Clamped to {@code 0..32}; default is 4. */
    public int padding = 4;

    /**
     * Corner radius in pixels used for the outer grid background, border and
     * cells. Clamped to {@code 0..32}; {@code 0} keeps the default rounded
     * corners of the cells and outer background.
     */
    public int radius = 0;

    /** Optional background color of the whole grid, or {@code null} for no outer background. */
    public Integer background;

    /** Optional background color of the whole grid while hovered, or {@code null} for none. */
    public Integer hoverBackground;

    /** Optional background color of the whole grid while a cell is selected, or {@code null} for none. */
    public Integer selectedBackground;

    /** Optional background color of the whole grid while disabled, or {@code null} for none. */
    public Integer disabledBackground;

    /** Background color of a normal cell. Default is a translucent dark slate. */
    public Integer slotBackground = 0x66101820;

    /** Background color of a hovered cell. Default is a lighter translucent slate. */
    public Integer slotHoverBackground = 0x88243446;

    /** Background color of the selected cell. Default is a translucent blue accent. */
    public Integer slotSelectedBackground = 0xCC2A6F9E;

    /** Optional border color around the whole grid, or {@code null} for no outer border. */
    public Integer borderColor;

    /** Border thickness of the whole grid in pixels. Clamped to {@code 0..16}; default is 1. */
    public int borderThickness = 1;

    /** Optional border color around every cell, or {@code null} for no cell borders. */
    public Integer slotBorderColor;

    /** Border thickness of every cell in pixels. Clamped to {@code 0..16}; default is 1. */
    public int slotBorderThickness = 1;

    /** Color of the scrollbar thumb. Default is a soft blue-gray. */
    public Integer scrollbarColor = 0xCC8FA6BF;

    /** Color of the scrollbar track. Default is a translucent dark slate. */
    public Integer scrollbarTrackColor = 0x44101820;

    /** Width of the scrollbar in pixels. Clamped to {@code 1..16}; default is 4. */
    public int scrollbarWidth = 4;

    /**
     * Create a new empty item grid component with no selected cell. Usually
     * created through the {@code ui.itemGrid(...)} builder method rather than
     * directly.
     *
     * <pre>{@code
     * var grid = ui.itemGrid("minecraft:diamond", "minecraft:gold_ingot").id("shop").selected(0);
     * }</pre>
     */
    public UIItemGridComponent()
    {
        super();
    }

    /**
     * Replace the items displayed by this grid with the given item IDs and
     * mark the {@code "Items"} property as changed.
     *
     * <p>Each argument is an item ID such as {@code "minecraft:diamond"} or
     * {@code "diamond"}. Passing {@code null} stores empty strings; passing
     * {@code null} instead of the array clears the grid. Counts configured
     * through {@link #itemCounts(int...)} are kept and matched to the new list
     * by index.</p>
     *
     * <pre>{@code
     * var grid = ui.itemGrid("minecraft:diamond").id("shop");
     *
     * grid.items("minecraft:diamond", "minecraft:gold_ingot", "minecraft:emerald");
     * grid.rxy(0.5, 0.5).wh(120, 90).anchor(0.5);
     * }</pre>
     *
     * @param itemIds item IDs to display, one per cell
     * @return this component for chaining
     */
    public UIItemGridComponent items(String... itemIds)
    {
        return this.items(itemIds == null ? Collections.<String>emptyList() : Arrays.asList(itemIds));
    }

    /**
     * Replace the items displayed by this grid with the contents of the given
     * list and mark the {@code "Items"} property as changed.
     *
     * <p>List elements are converted to strings; {@code null} entries become
     * empty strings. Passing {@code null} clears the grid. Counts are kept and
     * matched to the new list by index. The previously selected index is
     * preserved when it is still valid after the update.</p>
     *
     * <pre>{@code
     * var ids = ["minecraft:diamond", "minecraft:gold_ingot", "minecraft:emerald"];
     * var grid = ui.itemGrid("minecraft:diamond").id("shop");
     *
     * grid.items(ids);
     * grid.rxy(0.5, 0.5).wh(120, 90).anchor(0.5);
     * }</pre>
     *
     * @param itemIds list of item IDs to display, one per cell
     * @return this component for chaining
     */
    public UIItemGridComponent items(List<String> itemIds)
    {
        this.change("Items");

        this.items.clear();

        if (itemIds != null)
        {
            for (Object value : itemIds)
            {
                this.items.add(value == null ? "" : value.toString());
            }
        }

        return this;
    }

    /**
     * Get the live list of item IDs displayed by this grid. Modifying the
     * returned list directly does not notify the client; prefer
     * {@link #items(String...)} or {@link #items(List)} when updating the
     * grid through the UI context.
     *
     * <pre>{@code
     * var grid = ui.itemGrid("minecraft:diamond", "minecraft:emerald").id("shop");
     *
     * c.send("Grid has " + grid.getItems().size() + " items");
     * }</pre>
     *
     * @return mutable list of item IDs
     */
    public List<String> getItems()
    {
        return this.items;
    }

    /**
     * Set the stack counts displayed on the item cells and mark the
     * {@code "ItemCounts"} property as changed.
     *
     * <p>Counts are matched to {@link #items} by index. Missing entries
     * default to {@code 1}; values below one are stored as {@code 1}. The
     * count text is drawn only when the resulting count is greater than
     * one.</p>
     *
     * <pre>{@code
     * var grid = ui.itemGrid("minecraft:diamond", "minecraft:gold_ingot", "minecraft:emerald").id("shop");
     *
     * grid.itemCounts(16, 8, 32);
     * grid.rxy(0.5, 0.5).wh(120, 90).anchor(0.5);
     * }</pre>
     *
     * @param counts stack counts matched to items by index
     * @return this component for chaining
     */
    public UIItemGridComponent itemCounts(int... counts)
    {
        List<Integer> list = new ArrayList<Integer>();

        if (counts != null)
        {
            for (int count : counts)
            {
                list.add(count);
            }
        }

        return this.itemCounts(list);
    }

    /**
     * Set the stack counts displayed on the item cells from the given list and
     * mark the {@code "ItemCounts"} property as changed.
     *
     * <p>Each element may be a number or a numeric string; invalid entries and
     * values below one are stored as {@code 1}. Passing {@code null} clears
     * the list so every cell falls back to a count of {@code 1}. Counts are
     * matched to {@link #items} by index; extra entries are ignored while
     * rendering.</p>
     *
     * <pre>{@code
     * var grid = ui.itemGrid("minecraft:diamond", "minecraft:gold_ingot").id("shop");
     * var counts = [16, 8];
     *
     * grid.itemCounts(counts);
     * grid.rxy(0.5, 0.5).wh(120, 90).anchor(0.5);
     * }</pre>
     *
     * @param counts list of stack counts matched to items by index
     * @return this component for chaining
     */
    public UIItemGridComponent itemCounts(List<Integer> counts)
    {
        this.change("ItemCounts");

        this.counts.clear();

        if (counts != null)
        {
            for (Object value : counts)
            {
                this.counts.add(Math.max(1, parseCount(value)));
            }
        }

        return this;
    }

    /**
     * Get the live list of stack counts matched to {@link #items} by index.
     * Modifying the returned list directly does not notify the client; prefer
     * {@link #itemCounts(int...)} or {@link #itemCounts(List)} when updating
     * the grid through the UI context.
     *
     * <pre>{@code
     * var grid = ui.itemGrid("minecraft:diamond", "minecraft:emerald").id("shop").itemCounts(16, 4);
     *
     * c.send("First count: " + grid.getItemCounts().get(0));
     * }</pre>
     *
     * @return mutable list of stack counts
     */
    public List<Integer> getItemCounts()
    {
        return this.counts;
    }

    /**
     * Set the zero-based index of the initially selected cell and mark the
     * {@code "Selected"} property as changed.
     *
     * <p>Negative values mean "no selection" and are normalized to {@code -1}.
     * Values beyond the last item are clamped to the last item when the
     * component is rendered, populated or serialized. Clicking a cell on the
     * client updates the selection and calls the handler script.</p>
     *
     * <pre>{@code
     * var grid = ui.itemGrid("minecraft:diamond", "minecraft:gold_ingot", "minecraft:emerald").id("shop");
     *
     * grid.selected(1);
     * grid.rxy(0.5, 0.5).wh(120, 90).anchor(0.5);
     * }</pre>
     *
     * @param selected zero-based selected index, or a negative value for none
     * @return this component for chaining
     */
    public UIItemGridComponent selected(int selected)
    {
        this.change("Selected");

        this.selected = Math.max(-1, selected);

        return this;
    }

    /**
     * Set the number of columns in the grid and mark the {@code "Columns"}
     * property as changed. The value is clamped to {@code 1..64}; the default
     * is 5 columns.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond", "minecraft:gold_ingot", "minecraft:emerald", "minecraft:iron_ingot")
     *     .columns(2);
     * }</pre>
     *
     * @param columns number of columns, clamped to {@code 1..64}
     * @return this component for chaining
     */
    public UIItemGridComponent columns(int columns)
    {
        this.change("Columns");

        this.columns = clamp(columns, 1, 64);

        return this;
    }

    /**
     * Set the side length of every cell in pixels and mark the {@code "CellSize"}
     * property as changed. The value is clamped to {@code 12..64}; the default
     * is 22 pixels. Larger cells scale the item icon up to fit, smaller cells
     * scale it down.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").cellSize(32);
     * }</pre>
     *
     * @param cellSize cell side length in pixels, clamped to {@code 12..64}
     * @return this component for chaining
     */
    public UIItemGridComponent cellSize(int cellSize)
    {
        this.change("CellSize");

        this.cellSize = clamp(cellSize, 12, 64);

        return this;
    }

    /**
     * Set the gap between adjacent cells in pixels and mark the {@code "Gap"}
     * property as changed. The value is clamped to {@code 0..32}; the default
     * is 3 pixels.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond", "minecraft:gold_ingot").gap(6);
     * }</pre>
     *
     * @param gap gap between cells in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIItemGridComponent gap(int gap)
    {
        this.change("Gap");

        this.gap = clamp(gap, 0, 32);

        return this;
    }

    /**
     * Set the inner padding of the grid in pixels and mark the {@code "Padding"}
     * property as changed. Padding is applied on every side between the
     * element edge and the cells. The value is clamped to {@code 0..32}; the
     * default is 4 pixels.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").padding(8);
     * }</pre>
     *
     * @param padding inner padding in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIItemGridComponent padding(int padding)
    {
        this.change("Padding");

        this.padding = clamp(padding, 0, 32);

        return this;
    }

    /**
     * Set the corner radius used for the outer grid background, border and
     * cells in pixels and mark the {@code "Radius"} property as changed. Values
     * are clamped to {@code 0..32}. When set to {@code 0} (the default) the
     * cells use their default small rounded corners and the outer border stays
     * square.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond", "minecraft:gold_ingot").background(0xCC101820).radius(6);
     * }</pre>
     *
     * @param radius corner radius in pixels, clamped to {@code 0..32}
     * @return this component for chaining
     */
    public UIItemGridComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set a translucent dark background behind the whole grid. Equivalent to
     * {@code background(0x88000000)} (see {@link ColorUtils#HALF_BLACK}).
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond", "minecraft:gold_ingot").background();
     * }</pre>
     *
     * @return this component for chaining
     */
    public UIItemGridComponent background()
    {
        return this.background(ColorUtils.HALF_BLACK);
    }

    /**
     * Set the background color of the whole grid as an ARGB or RGB hex
     * integer. The color is only painted when set; by default the grid has no
     * outer background.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond", "minecraft:gold_ingot").background(0xCC101820);
     * }</pre>
     *
     * @param color grid background color
     * @return this component for chaining
     */
    public UIItemGridComponent background(int color)
    {
        this.change("Background");

        this.background = color;

        return this;
    }

    /**
     * Set the background color of the whole grid while the pointer is over
     * it. Takes priority over the selected and normal background while
     * hovered. When not set, the selected or normal background is used
     * instead.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").background(0xCC101820).hoverBackground(0xCC16212C);
     * }</pre>
     *
     * @param color grid hover background color
     * @return this component for chaining
     */
    public UIItemGridComponent hoverBackground(int color)
    {
        this.change("HoverBackground");

        this.hoverBackground = color;

        return this;
    }

    /**
     * Set the background color of the whole grid while a cell is selected.
     * Used when the grid is neither hovered nor disabled. Only paints if
     * {@link #background(int)} is also set, or while hovered with no
     * {@link #hoverBackground(int)}.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").background(0xCC101820).selectedBackground(0xCC152A3A);
     * }</pre>
     *
     * @param color grid background color while something is selected
     * @return this component for chaining
     */
    public UIItemGridComponent selectedBackground(int color)
    {
        this.change("SelectedBackground");

        this.selectedBackground = color;

        return this;
    }

    /**
     * Set the background color of the whole grid while the component is
     * disabled through {@code enabled(false)}. When not set, the regular
     * background is used. A translucent dark overlay is additionally drawn
     * over the cells while disabled.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").background(0xCC101820).disabledBackground(0x88101820);
     * }</pre>
     *
     * @param color grid background color while disabled
     * @return this component for chaining
     */
    public UIItemGridComponent disabledBackground(int color)
    {
        this.change("DisabledBackground");

        this.disabledBackground = color;

        return this;
    }

    /**
     * Set the background color of a normal cell as an ARGB or RGB hex integer.
     * The default is {@code 0x66101820} (translucent dark slate). Cells are
     * drawn as rounded squares.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").slotBackground(0x66101820);
     * }</pre>
     *
     * @param color normal cell background color
     * @return this component for chaining
     */
    public UIItemGridComponent slotBackground(int color)
    {
        this.change("SlotBackground");

        this.slotBackground = color;

        return this;
    }

    /**
     * Set the background color of the cell under the pointer. The default is
     * {@code 0x88243446}. Hovered cells are not highlighted while the
     * component is disabled.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").slotHoverBackground(0x88243446);
     * }</pre>
     *
     * @param color hovered cell background color
     * @return this component for chaining
     */
    public UIItemGridComponent slotHoverBackground(int color)
    {
        this.change("SlotHoverBackground");

        this.slotHoverBackground = color;

        return this;
    }

    /**
     * Set the background color of the selected cell. The default is
     * {@code 0xCC2A6F9E} (translucent blue accent). The selected cell keeps
     * this color even while hovered.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").slotSelectedBackground(0xCC2A6F9E);
     * }</pre>
     *
     * @param color selected cell background color
     * @return this component for chaining
     */
    public UIItemGridComponent slotSelectedBackground(int color)
    {
        this.change("SlotSelectedBackground");

        this.slotSelectedBackground = color;

        return this;
    }

    /**
     * Set the normal, hovered and selected cell background colors at once.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond", "minecraft:emerald")
     *     .slotColors(0x66101820, 0x88243446, 0xCC2A6F9E);
     * }</pre>
     *
     * @param normal normal cell background color
     * @param hover hovered cell background color
     * @param selected selected cell background color
     * @return this component for chaining
     */
    public UIItemGridComponent slotColors(int normal, int hover, int selected)
    {
        this.change("SlotBackground", "SlotHoverBackground", "SlotSelectedBackground");

        this.slotBackground = normal;
        this.slotHoverBackground = hover;
        this.slotSelectedBackground = selected;

        return this;
    }

    /**
     * Set the color of the border drawn around the whole grid as an ARGB or
     * RGB hex integer. No outer border is drawn unless this color is set and
     * {@link #borderThickness(int)} is greater than zero.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").borderColor(0xFF3A4A5C).borderThickness(1);
     * }</pre>
     *
     * @param color border color of the grid
     * @return this component for chaining
     */
    public UIItemGridComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the thickness of the border around the whole grid in pixels. Values
     * are clamped to {@code 0..16}; {@code 0} disables the border even when a
     * border color is set. The default is 1 pixel.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").borderColor(0xFF3A4A5C).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels, clamped to {@code 0..16}
     * @return this component for chaining
     */
    public UIItemGridComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = clamp(thickness, 0, 16);

        return this;
    }

    /**
     * Set the color of the border drawn around every cell as an ARGB or RGB
     * hex integer. No cell borders are drawn unless this color is set and
     * {@link #slotBorderThickness(int)} is greater than zero.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").slotBorderColor(0x33FFFFFF);
     * }</pre>
     *
     * @param color border color of the cells
     * @return this component for chaining
     */
    public UIItemGridComponent slotBorderColor(int color)
    {
        this.change("SlotBorderColor");

        this.slotBorderColor = color;

        return this;
    }

    /**
     * Set the thickness of the border around every cell in pixels. Values are
     * clamped to {@code 0..16}; {@code 0} disables cell borders even when a
     * cell border color is set. The default is 1 pixel.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").slotBorderColor(0x33FFFFFF).slotBorderThickness(2);
     * }</pre>
     *
     * @param thickness cell border thickness in pixels, clamped to {@code 0..16}
     * @return this component for chaining
     */
    public UIItemGridComponent slotBorderThickness(int thickness)
    {
        this.change("SlotBorderThickness");

        this.slotBorderThickness = clamp(thickness, 0, 16);

        return this;
    }

    /**
     * Set the color of the scrollbar thumb. The scrollbar is only shown when
     * the grid content overflows the component's height.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").scrollbarColor(0xCC8FA6BF);
     * }</pre>
     *
     * @param color scrollbar thumb color
     * @return this component for chaining
     */
    public UIItemGridComponent scrollbarColor(int color)
    {
        this.change("ScrollbarColor");

        this.scrollbarColor = color;

        return this;
    }

    /**
     * Set the color of the scrollbar track. The track is only drawn when the
     * grid content overflows the component's height.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").scrollbarTrackColor(0x44101820);
     * }</pre>
     *
     * @param color scrollbar track color
     * @return this component for chaining
     */
    public UIItemGridComponent scrollbarTrackColor(int color)
    {
        this.change("ScrollbarTrackColor");

        this.scrollbarTrackColor = color;

        return this;
    }

    /**
     * Set both the scrollbar track and thumb colors at once.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").scrollbarColors(0x44101820, 0xCC8FA6BF);
     * }</pre>
     *
     * @param track scrollbar track color
     * @param thumb scrollbar thumb color
     * @return this component for chaining
     */
    public UIItemGridComponent scrollbarColors(int track, int thumb)
    {
        this.change("ScrollbarTrackColor", "ScrollbarColor");

        this.scrollbarTrackColor = track;
        this.scrollbarColor = thumb;

        return this;
    }

    /**
     * Set the width of the scrollbar in pixels. Values are clamped to
     * {@code 1..16}; values below one fall back to the default width of 4
     * pixels.
     *
     * <pre>{@code
     * ui.itemGrid("minecraft:diamond").scrollbarWidth(6);
     * }</pre>
     *
     * @param width scrollbar width in pixels
     * @return this component for chaining
     */
    public UIItemGridComponent scrollbarWidth(int width)
    {
        this.change("ScrollbarWidth");

        this.scrollbarWidth = width <= 0 ? 0 : clamp(width, 1, 16);

        return this;
    }

    /**
     * Create the underlying client-side item grid GUI element for the given
     * Minecraft client and UI context.
     *
     * <p>The element is configured from this component's items, counts,
     * selection, layout and style fields. Its click callback updates
     * {@link #selected} on this component and, when the component has a
     * non-empty ID, writes the selected index under {@code id}, the item ID
     * under {@code id + ".item"} and the count under {@code id + ".count"}
     * into {@code context.data} before marking the component as dirty with
     * its update delay.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var grid = ui.itemGrid("minecraft:diamond", "minecraft:emerald").id("shop").selected(0);
     *
     *     grid.rxy(0.5, 0.5).wh(120, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element and receive the selection
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiItemGridElement element = new GuiItemGridElement(mc);

        this.applyTo(element);

        element.callback = index ->
        {
            this.selected = index;

            if (!this.id.isEmpty())
            {
                String itemId = index >= 0 && index < this.items.size() && this.items.get(index) != null ? this.items.get(index) : "";
                int count = this.getCount(index);

                context.data.putInt(this.id, index);
                context.data.putString(this.id + ".item", itemId);
                context.data.putInt(this.id + ".count", count);
                context.dirty(this.id, this.updateDelay);
            }
        };

        return this.apply(element, context);
    }

    /**
     * Apply a changed property to the underlying client-side item grid
     * element.
     *
     * <p>When the changed key is one of this component's properties
     * ({@code "Items"}, {@code "ItemCounts"}, {@code "Selected"},
     * {@code "Columns"}, {@code "CellSize"}, {@code "Gap"}, {@code "Padding"},
     * {@code "Radius"}, {@code "Background"}, {@code "HoverBackground"},
     * {@code "SelectedBackground"}, {@code "DisabledBackground"},
     * {@code "SlotBackground"}, {@code "SlotHoverBackground"},
     * {@code "SlotSelectedBackground"}, {@code "BorderColor"},
     * {@code "BorderThickness"}, {@code "SlotBorderColor"},
     * {@code "SlotBorderThickness"}, {@code "ScrollbarColor"},
     * {@code "ScrollbarTrackColor"} or {@code "ScrollbarWidth"}) all style and
     * data fields are re-applied from this component to the element and the
     * item cache is invalidated. All other properties are delegated to the
     * base component implementation.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var grid = ui.itemGrid("minecraft:diamond", "minecraft:emerald").id("shop");
     *
     *     grid.rxy(0.5, 0.5).wh(120, 80).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "shop")
     *     {
     *         context.get("shop").items("minecraft:gold_ingot", "minecraft:iron_ingot").selected(1);
     *         context.sendToPlayer();
     *     }
     * }
     * }</pre>
     *
     * @param context UI context used to apply the property
     * @param key name of the changed property
     * @param element GUI element to update
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof GuiItemGridElement grid && isCustomProperty(key))
        {
            this.applyTo(grid);
            grid.invalidateCache();
        }
    }

    /**
     * Populate the given NBT compound with this component's initial selection
     * data.
     *
     * <p>After populating the base component data, when the component has a
     * non-empty ID, the normalized selected index is written under {@code id},
     * the selected item ID under {@code id + ".item"} and its count under
     * {@code id + ".count"}. When nothing is selected, {@code -1}, an empty
     * string and {@code 0} are written instead.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var grid = ui.itemGrid("minecraft:diamond", "minecraft:emerald").id("shop").itemCounts(16, 4).selected(1);
     *     var tag = mappet.createCompound();
     *
     *     grid.populateData(tag.getNbtCompound());
     *     c.send("Initial data: " + tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with the selection data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (this.id.isEmpty())
        {
            return;
        }

        int index = this.normalizeSelected(this.selected);

        if (index >= 0)
        {
            String itemId = this.items.get(index);

            tag.putInt(this.id, index);
            tag.putString(this.id + ".item", itemId == null ? "" : itemId);
            tag.putInt(this.id + ".count", this.getCount(index));
        }
        else
        {
            tag.putInt(this.id, -1);
            tag.putString(this.id + ".item", "");
            tag.putInt(this.id + ".count", 0);
        }
    }

    /**
     * Serialize this item grid component and all of its settings into the
     * given NBT compound.
     *
     * <p>In addition to the base component properties, the following keys are
     * written: {@code "Items"} (list of strings), {@code "ItemCounts"} (list
     * of integers), {@code "Selected"}, {@code "Columns"}, {@code "CellSize"},
     * {@code "Gap"}, {@code "Padding"}, {@code "Radius"},
     * {@code "SlotBackground"}, {@code "SlotHoverBackground"},
     * {@code "SlotSelectedBackground"},
     * {@code "BorderThickness"}, {@code "SlotBorderThickness"},
     * {@code "ScrollbarColor"}, {@code "ScrollbarTrackColor"} and
     * {@code "ScrollbarWidth"}. Optional keys {@code "Background"},
     * {@code "HoverBackground"}, {@code "SelectedBackground"},
     * {@code "DisabledBackground"}, {@code "BorderColor"} and
     * {@code "SlotBorderColor"} are written only when their field is not
     * {@code null}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var grid = ui.itemGrid("minecraft:diamond", "minecraft:gold_ingot").id("shop")
     *         .itemCounts(16, 8).selected(1).columns(2).cellSize(24);
     *     var tag = mappet.createCompound();
     *
     *     grid.serializeNBT(tag.getNbtCompound());
     *     c.send("Serialized: " + tag.stringify());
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

        NbtList itemList = new NbtList();

        for (String item : this.items)
        {
            itemList.add(NbtString.of(item == null ? "" : item));
        }

        tag.put("Items", itemList);

        NbtList countList = new NbtList();

        for (Integer count : this.counts)
        {
            countList.add(NbtInt.of(count == null ? 1 : count));
        }

        tag.put("ItemCounts", countList);
        tag.putInt("Selected", this.selected);
        tag.putInt("Columns", this.columns);
        tag.putInt("CellSize", this.cellSize);
        tag.putInt("Gap", this.gap);
        tag.putInt("Padding", this.padding);
        tag.putInt("Radius", this.radius);
        tag.putInt("BorderThickness", this.borderThickness);
        tag.putInt("SlotBorderThickness", this.slotBorderThickness);
        tag.putInt("ScrollbarWidth", this.scrollbarWidth);

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }
        if (this.hoverBackground != null)
        {
            tag.putInt("HoverBackground", this.hoverBackground);
        }
        if (this.selectedBackground != null)
        {
            tag.putInt("SelectedBackground", this.selectedBackground);
        }
        if (this.disabledBackground != null)
        {
            tag.putInt("DisabledBackground", this.disabledBackground);
        }
        if (this.slotBackground != null)
        {
            tag.putInt("SlotBackground", this.slotBackground);
        }
        if (this.slotHoverBackground != null)
        {
            tag.putInt("SlotHoverBackground", this.slotHoverBackground);
        }
        if (this.slotSelectedBackground != null)
        {
            tag.putInt("SlotSelectedBackground", this.slotSelectedBackground);
        }
        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }
        if (this.slotBorderColor != null)
        {
            tag.putInt("SlotBorderColor", this.slotBorderColor);
        }
        if (this.scrollbarColor != null)
        {
            tag.putInt("ScrollbarColor", this.scrollbarColor);
        }
        if (this.scrollbarTrackColor != null)
        {
            tag.putInt("ScrollbarTrackColor", this.scrollbarTrackColor);
        }
    }

    /**
     * Deserialize this item grid component's settings from the given NBT
     * compound. Only keys present in the compound are applied, which allows
     * partial updates from the server to leave other fields untouched.
     *
     * <p>{@code "Items"} is read as a list of strings, {@code "ItemCounts"}
     * as a list of integers, {@code "Selected"} as an integer (negative values
     * mean no selection). Numeric style fields are clamped to their valid
     * ranges. Optional color keys are applied only when present. After
     * reading, the selected index is normalized against the item list.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var grid = ui.itemGrid().id("shop");
     *     var tag = mappet.createCompound();
     *     var items = tag.getOrCreateList("Items");
     *     var counts = tag.getOrCreateList("ItemCounts");
     *
     *     items.addString("minecraft:diamond");
     *     items.addString("minecraft:emerald");
     *     counts.addInt(16);
     *     counts.addInt(4);
     *     tag.setInt("Selected", 1);
     *     tag.setInt("Columns", 2);
     *
     *     grid.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded items: " + grid.getItems().join(", "));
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

        if (tag.contains("Items"))
        {
            this.items.clear();

            NbtList list = tag.getList("Items", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                String item = list.getString(i);

                this.items.add(item == null ? "" : item);
            }
        }

        if (tag.contains("ItemCounts"))
        {
            this.counts.clear();

            NbtList list = tag.getList("ItemCounts", Constants.NBT.TAG_INT);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                this.counts.add(Math.max(1, list.getInt(i)));
            }
        }

        if (tag.contains("Selected"))
        {
            this.selected = Math.max(-1, tag.getInt("Selected"));
        }
        if (tag.contains("Columns"))
        {
            this.columns = clamp(tag.getInt("Columns"), 1, 64);
        }
        if (tag.contains("CellSize"))
        {
            this.cellSize = clamp(tag.getInt("CellSize"), 12, 64);
        }
        if (tag.contains("Gap"))
        {
            this.gap = clamp(tag.getInt("Gap"), 0, 32);
        }
        if (tag.contains("Padding"))
        {
            this.padding = clamp(tag.getInt("Padding"), 0, 32);
        }
        if (tag.contains("Radius"))
        {
            this.radius = clamp(tag.getInt("Radius"), 0, 32);
        }

        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }
        if (tag.contains("HoverBackground"))
        {
            this.hoverBackground = tag.getInt("HoverBackground");
        }
        if (tag.contains("SelectedBackground"))
        {
            this.selectedBackground = tag.getInt("SelectedBackground");
        }
        if (tag.contains("DisabledBackground"))
        {
            this.disabledBackground = tag.getInt("DisabledBackground");
        }
        if (tag.contains("SlotBackground"))
        {
            this.slotBackground = tag.getInt("SlotBackground");
        }
        if (tag.contains("SlotHoverBackground"))
        {
            this.slotHoverBackground = tag.getInt("SlotHoverBackground");
        }
        if (tag.contains("SlotSelectedBackground"))
        {
            this.slotSelectedBackground = tag.getInt("SlotSelectedBackground");
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = clamp(tag.getInt("BorderThickness"), 0, 16);
        }
        if (tag.contains("SlotBorderColor"))
        {
            this.slotBorderColor = tag.getInt("SlotBorderColor");
        }
        if (tag.contains("SlotBorderThickness"))
        {
            this.slotBorderThickness = clamp(tag.getInt("SlotBorderThickness"), 0, 16);
        }
        if (tag.contains("ScrollbarColor"))
        {
            this.scrollbarColor = tag.getInt("ScrollbarColor");
        }
        if (tag.contains("ScrollbarTrackColor"))
        {
            this.scrollbarTrackColor = tag.getInt("ScrollbarTrackColor");
        }
        if (tag.contains("ScrollbarWidth"))
        {
            int width = tag.getInt("ScrollbarWidth");

            this.scrollbarWidth = width <= 0 ? 0 : clamp(width, 1, 16);
        }

        if (tag.contains("Items") || tag.contains("Selected"))
        {
            this.selected = this.normalizeSelected(this.selected);
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(GuiItemGridElement grid)
    {
        grid.items.clear();
        grid.items.addAll(this.items);
        grid.counts.clear();
        grid.counts.addAll(this.counts);
        grid.selected = this.normalizeSelected(this.selected);
        grid.columns = clamp(this.columns, 1, 64);
        grid.cellSize = clamp(this.cellSize, 12, 64);
        grid.gap = clamp(this.gap, 0, 32);
        grid.padding = clamp(this.padding, 0, 32);
        grid.radius = clamp(this.radius, 0, 32);
        grid.background = this.background;
        grid.hoverBackground = this.hoverBackground;
        grid.selectedBackground = this.selectedBackground;
        grid.disabledBackground = this.disabledBackground;
        grid.slotBackground = this.slotBackground;
        grid.slotHoverBackground = this.slotHoverBackground;
        grid.slotSelectedBackground = this.slotSelectedBackground;
        grid.borderColor = this.borderColor;
        grid.borderThickness = clamp(this.borderThickness, 0, 16);
        grid.slotBorderColor = this.slotBorderColor;
        grid.slotBorderThickness = clamp(this.slotBorderThickness, 0, 16);
        grid.scrollbarColor = this.scrollbarColor;
        grid.scrollbarTrackColor = this.scrollbarTrackColor;
        grid.scrollbarWidth = this.scrollbarWidth <= 0 ? 0 : clamp(this.scrollbarWidth, 1, 16);
    }

    @DiscardMethod
    private int normalizeSelected(int index)
    {
        int size = this.items.size();

        if (size <= 0 || index < 0)
        {
            return -1;
        }

        return Math.min(index, size - 1);
    }

    @DiscardMethod
    private int getCount(int index)
    {
        if (index < 0 || index >= this.counts.size())
        {
            return 1;
        }

        Integer count = this.counts.get(index);

        return count == null ? 1 : Math.max(1, count);
    }

    @DiscardMethod
    private static int parseCount(Object value)
    {
        if (value instanceof Number)
        {
            return ((Number) value).intValue();
        }

        if (value instanceof CharSequence)
        {
            try
            {
                return (int) Double.parseDouble(value.toString().trim());
            }
            catch (NumberFormatException ignored)
            {}
        }

        return 1;
    }

    @DiscardMethod
    private static int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    @DiscardMethod
    private static boolean isCustomProperty(String key)
    {
        switch (key)
        {
            case "Items":
            case "ItemCounts":
            case "Selected":
            case "Columns":
            case "CellSize":
            case "Gap":
            case "Padding":
            case "Radius":
            case "Background":
            case "HoverBackground":
            case "SelectedBackground":
            case "DisabledBackground":
            case "SlotBackground":
            case "SlotHoverBackground":
            case "SlotSelectedBackground":
            case "BorderColor":
            case "BorderThickness":
            case "SlotBorderColor":
            case "SlotBorderThickness":
            case "ScrollbarColor":
            case "ScrollbarTrackColor":
            case "ScrollbarWidth":
                return true;
            default:
                return false;
        }
    }
}
