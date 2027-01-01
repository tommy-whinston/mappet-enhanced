package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.ScrollArea;
import mchorse.mclib.utils.TextUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Scrollable table UI component.
 *
 * <p>Displays a header row with column titles and a scrollable list of rows
 * made of text cells. Rows can be clicked to select them; when the component
 * has an ID, the selected row index is written as an integer under {@code id}
 * and the row cells joined with {@link #delimiter} are written as a string
 * under {@code id + ".row"}.</p>
 *
 * <p>Every visual aspect can be styled: header and body backgrounds, zebra
 * stripes, hover and selection colors, text colors, grid lines, border, row
 * heights, cell padding, text shadow, scroll speed and scrollbar appearance.
 * When there are more rows than can fit in the component's height, the body
 * scrolls with the mouse wheel or by dragging the scrollbar, while the header
 * stays fixed at the top.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var table = ui.table().id("players");
 *
 *     table.columns("Player", "Level", "Status");
 *     table.columnWidths(0.5, 0.25, 0.25);
 *     table.addRow("Steve", "30", "Online");
 *     table.addRow("Alex", "24", "Away");
 *     table.addRow("Herobrine", "99", "Unknown");
 *     table.selected(0);
 *     table.rowHeight(16).padding(4).background(0xcc141a24);
 *     table.rxy(0.5, 0.5).wh(240, 120).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *
 *     if (context.getLast() === "players")
 *     {
 *         var data = context.getData();
 *         c.send("Selected row " + data.getInt("players") + ": " + data.getString("players.row"));
 *     }
 * }
 * }</pre>
 */
public class UITableComponent extends UIComponent
{
    /** Column titles displayed in the header row. */
    public List<String> columns = new ArrayList<String>();

    /** Relative column weights used to distribute available width. */
    public List<Float> columnWeights = new ArrayList<Float>();

    /** Table rows, each row being a list of cell strings. */
    public List<List<String>> rows = new ArrayList<List<String>>();

    /** Selected row index, or {@code null} when no row is selected. */
    public Integer selected;

    /** Delimiter used to join cells when writing {@code id + ".row"} data. */
    public String delimiter = ", ";

    /** Optional overall table background color in ARGB format. */
    public Integer background;

    /** Optional header background color in ARGB format. */
    public Integer headerBackground = 0xcc232b38;

    /** Optional normal row background color in ARGB format. */
    public Integer rowBackground;

    /** Optional alternate (odd) row background color in ARGB format. */
    public Integer alternateRowBackground = 0x10ffffff;

    /** Optional row background color on hover in ARGB format. */
    public Integer rowHoverBackground = 0x22ffffff;

    /** Optional selected row background color in ARGB format. */
    public Integer rowSelectedBackground = 0x553b82f6;

    /** Cell text color in ARGB format. */
    public Integer textColor = 0xffe6edf3;

    /** Header title text color in ARGB format. */
    public Integer headerColor = 0xfff1f5f9;

    /** Optional cell text color when a row is hovered. */
    public Integer rowHoverTextColor;

    /** Optional cell text color when a row is selected. */
    public Integer rowSelectedTextColor = 0xffffffff;

    /** Optional grid line color in ARGB format. */
    public Integer gridColor = 0x22ffffff;

    /** Grid line thickness in pixels. */
    public int gridThickness = 1;

    /** Optional border color in ARGB format. */
    public Integer borderColor = 0x66334155;

    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /** Corner radius in pixels applied to the table background, header and border, {@code 0} draws sharp corners. */
    public int radius = 0;

    /** Height of each data row in pixels. */
    public int rowHeight = 16;

    /** Height of the header row in pixels. */
    public int headerHeight = 18;

    /** Horizontal cell padding in pixels. */
    public int padding = 4;

    /** Whether table text is drawn with a drop shadow. */
    public boolean textShadow = true;

    /** Whether the header row is displayed. */
    public boolean showHeader = true;

    /** Whether the vertical scrollbar is displayed when rows overflow. */
    public boolean scrollbar = true;

    /** Scrollbar thumb color in ARGB format. */
    public Integer scrollbarColor = 0xff64748b;

    /** Scrollbar track color in ARGB format. */
    public Integer scrollbarTrackColor = 0x33000000;

    /** Scrollbar width in pixels. */
    public int scrollbarWidth = 4;

    /** Number of pixels scrolled per mouse wheel notch. */
    public int scrollSpeed = 20;

    /**
     * Replace the table column titles. Column weights are kept and are used
     * when their count matches the new column count, otherwise columns are
     * distributed evenly.
     *
     * <pre>{@code ui.table().columns("Player", "Level", "Status");}</pre>
     *
     * @param titles column titles
     * @return this component
     */
    public UITableComponent columns(String... titles)
    {
        this.change("Columns");
        this.columns.clear();

        if (titles != null)
        {
            for (String title : titles)
            {
                this.columns.add(title == null ? "" : title);
            }
        }

        return this;
    }

    /**
     * Replace the table column titles from the given list.
     *
     * <pre>{@code ui.table().columns(["Name", "Score"]);}</pre>
     *
     * @param titles list of column titles
     * @return this component
     */
    public UITableComponent columns(List<String> titles)
    {
        this.change("Columns");
        this.columns.clear();

        if (titles != null)
        {
            for (Object title : titles)
            {
                this.columns.add(title == null ? "" : String.valueOf(title));
            }
        }

        return this;
    }

    /**
     * Set relative column weights used to distribute the table width. Values
     * are proportional (for example {@code 2, 1} makes the first column twice
     * as wide as the second). Non-positive values are clamped to zero. When
     * the number of weights does not match the column count, columns are
     * distributed evenly.
     *
     * <pre>{@code ui.table().columns("Player", "Level").columnWeights(0.7, 0.3);}</pre>
     *
     * @param weights relative column weights
     * @return this component
     */
    public UITableComponent columnWeights(float... weights)
    {
        this.change("ColumnWeights");
        this.columnWeights.clear();

        if (weights != null)
        {
            for (float weight : weights)
            {
                this.columnWeights.add(Math.max(0f, weight));
            }
        }

        return this;
    }

    /**
     * Alias for {@link #columnWeights(float...)} that sets relative column
     * widths.
     *
     * <pre>{@code ui.table().columns("Player", "Level").columnWidths(0.6, 0.4);}</pre>
     *
     * @param widths relative column widths
     * @return this component
     */
    public UITableComponent columnWidths(float... widths)
    {
        return this.columnWeights(widths);
    }

    /**
     * Append a row made of the given cell values.
     *
     * <pre>{@code ui.table().addRow("Steve", "30", "Online");}</pre>
     *
     * @param cells row cell values
     * @return this component
     */
    public UITableComponent addRow(String... cells)
    {
        this.change("Rows");

        List<String> row = new ArrayList<String>();

        if (cells != null)
        {
            for (String cell : cells)
            {
                row.add(cell == null ? "" : cell);
            }
        }

        this.rows.add(row);

        return this;
    }

    /**
     * Append a row from the given list of cell values.
     *
     * <pre>{@code ui.table().addRow(["Alex", "24", "Away"]);}</pre>
     *
     * @param cells list of cell values
     * @return this component
     */
    public UITableComponent addRow(List<String> cells)
    {
        this.change("Rows");

        List<String> row = new ArrayList<String>();

        if (cells != null)
        {
            for (Object cell : cells)
            {
                row.add(cell == null ? "" : String.valueOf(cell));
            }
        }

        this.rows.add(row);

        return this;
    }

    /**
     * Append multiple rows at once.
     *
     * <pre>{@code
     * ui.table().addRows([["Steve", "30"], ["Alex", "24"]]);
     * }</pre>
     *
     * @param rows list of rows to append
     * @return this component
     */
    public UITableComponent addRows(List<List<String>> rows)
    {
        this.change("Rows");

        if (rows != null)
        {
            for (Object entry : rows)
            {
                List<String> row = new ArrayList<String>();

                if (entry instanceof Iterable<?> iterable)
                {
                    for (Object cell : iterable)
                    {
                        row.add(cell == null ? "" : String.valueOf(cell));
                    }
                }
                else if (entry instanceof Object[] array)
                {
                    for (Object cell : array)
                    {
                        row.add(cell == null ? "" : String.valueOf(cell));
                    }
                }
                else if (entry instanceof java.util.Map<?, ?> map)
                {
                    for (int i = 0; ; i++)
                    {
                        Object value = map.containsKey(String.valueOf(i))
                            ? map.get(String.valueOf(i)) : map.get(i);

                        if (!map.containsKey(String.valueOf(i)) && !map.containsKey(i))
                        {
                            break;
                        }

                        row.add(value == null ? "" : String.valueOf(value));
                    }
                }
                else
                {
                    continue;
                }

                this.rows.add(row);
            }
        }

        return this;
    }

    /**
     * Replace all table rows with the given list of rows.
     *
     * <pre>{@code
     * ui.table().rows([["Steve", "30"], ["Alex", "24"]]);
     * }</pre>
     *
     * @param rows list of rows to display
     * @return this component
     */
    public UITableComponent rows(List<List<String>> rows)
    {
        this.change("Rows");
        this.rows.clear();

        return this.addRows(rows);
    }

    /**
     * Remove all rows from the table.
     *
     * <pre>{@code ui.table().clearRows();}</pre>
     *
     * @return this component
     */
    public UITableComponent clearRows()
    {
        this.change("Rows");
        this.rows.clear();

        return this;
    }

    /**
     * Set the selected row index. Negative values clear the selection. When
     * the component has an ID, clicking a row writes the selected index under
     * the component's ID and the joined row text under {@code id + ".row"}.
     *
     * <pre>{@code ui.table().id("players").selected(0);}</pre>
     *
     * @param index zero-based row index, or a negative value to clear selection
     * @return this component
     */
    public UITableComponent selected(int index)
    {
        this.change("Selected");
        this.selected = index < 0 ? null : index;

        return this;
    }

    /**
     * Clear the current row selection.
     *
     * <pre>{@code ui.table().id("players").clearSelection();}</pre>
     *
     * @return this component
     */
    public UITableComponent clearSelection()
    {
        this.change("Selected");
        this.selected = null;

        return this;
    }

    /**
     * Set the delimiter used to join row cells when writing
     * {@code id + ".row"} data.
     *
     * <pre>{@code ui.table().id("players").delimiter(" | ");}</pre>
     *
     * @param delimiter string placed between cell values
     * @return this component
     */
    public UITableComponent delimiter(String delimiter)
    {
        this.change("Delimiter");
        this.delimiter = delimiter == null ? "" : delimiter;

        return this;
    }

    /**
     * Set the overall table background color in ARGB format.
     *
     * <pre>{@code ui.table().background(0xcc141a24);}</pre>
     *
     * @param color ARGB background color
     * @return this component
     */
    public UITableComponent background(int color)
    {
        this.change("Background");
        this.background = color;

        return this;
    }

    /**
     * Set the header background color in ARGB format.
     *
     * <pre>{@code ui.table().headerBackground(0xcc202733);}</pre>
     *
     * @param color ARGB header background color
     * @return this component
     */
    public UITableComponent headerBackground(int color)
    {
        this.change("HeaderBackground");
        this.headerBackground = color;

        return this;
    }

    /**
     * Set the normal row background color in ARGB format.
     *
     * <pre>{@code ui.table().rowBackground(0x331e2938);}</pre>
     *
     * @param color ARGB row background color
     * @return this component
     */
    public UITableComponent rowBackground(int color)
    {
        this.change("RowBackground");
        this.rowBackground = color;

        return this;
    }

    /**
     * Set the alternate (odd) row background color in ARGB format.
     *
     * <pre>{@code ui.table().alternateRowBackground(0x14ffffff);}</pre>
     *
     * @param color ARGB alternate row background color
     * @return this component
     */
    public UITableComponent alternateRowBackground(int color)
    {
        this.change("AlternateRowBackground");
        this.alternateRowBackground = color;

        return this;
    }

    /**
     * Set the row background color used while hovering over a row.
     *
     * <pre>{@code ui.table().rowHoverBackground(0x22ffffff);}</pre>
     *
     * @param color ARGB hover background color
     * @return this component
     */
    public UITableComponent rowHoverBackground(int color)
    {
        this.change("RowHoverBackground");
        this.rowHoverBackground = color;

        return this;
    }

    /**
     * Set the background color of the selected row.
     *
     * <pre>{@code ui.table().rowSelectedBackground(0x553b82f6);}</pre>
     *
     * @param color ARGB selected row background color
     * @return this component
     */
    public UITableComponent rowSelectedBackground(int color)
    {
        this.change("RowSelectedBackground");
        this.rowSelectedBackground = color;

        return this;
    }

    /**
     * Set the cell text color in ARGB format.
     *
     * <pre>{@code ui.table().textColor(0xffe6edf3);}</pre>
     *
     * @param color ARGB text color
     * @return this component
     */
    public UITableComponent textColor(int color)
    {
        this.change("TextColor");
        this.textColor = color;

        return this;
    }

    /**
     * Set the header title text color in ARGB format.
     *
     * <pre>{@code ui.table().headerColor(0xfff1f5f9);}</pre>
     *
     * @param color ARGB header text color
     * @return this component
     */
    public UITableComponent headerColor(int color)
    {
        this.change("HeaderColor");
        this.headerColor = color;

        return this;
    }

    /**
     * Set the cell text color used while hovering over a row.
     *
     * <pre>{@code ui.table().rowHoverTextColor(0xffffffff);}</pre>
     *
     * @param color ARGB hover text color
     * @return this component
     */
    public UITableComponent rowHoverTextColor(int color)
    {
        this.change("RowHoverTextColor");
        this.rowHoverTextColor = color;

        return this;
    }

    /**
     * Set the cell text color used for the selected row.
     *
     * <pre>{@code ui.table().rowSelectedTextColor(0xffffffff);}</pre>
     *
     * @param color ARGB selected row text color
     * @return this component
     */
    public UITableComponent rowSelectedTextColor(int color)
    {
        this.change("RowSelectedTextColor");
        this.rowSelectedTextColor = color;

        return this;
    }

    /**
     * Set the grid line color in ARGB format. An alpha of zero hides grid
     * lines.
     *
     * <pre>{@code ui.table().gridColor(0x22ffffff);}</pre>
     *
     * @param color ARGB grid line color
     * @return this component
     */
    public UITableComponent gridColor(int color)
    {
        this.change("GridColor");
        this.gridColor = color;

        return this;
    }

    /**
     * Set the grid line thickness in pixels. Values below {@code 0} are
     * clamped to {@code 0}, which disables grid lines.
     *
     * <pre>{@code ui.table().gridColor(0x22ffffff).gridThickness(1);}</pre>
     *
     * @param thickness grid line thickness in pixels
     * @return this component
     */
    public UITableComponent gridThickness(int thickness)
    {
        this.change("GridThickness");
        this.gridThickness = Math.max(0, Math.min(8, thickness));

        return this;
    }

    /**
     * Set the outer border color in ARGB format.
     *
     * <pre>{@code ui.table().borderColor(0x66334155);}</pre>
     *
     * @param color ARGB border color
     * @return this component
     */
    public UITableComponent borderColor(int color)
    {
        this.change("BorderColor");
        this.borderColor = color;

        return this;
    }

    /**
     * Set the outer border thickness in pixels. Values are clamped to the
     * {@code 0..8} range; zero disables the border.
     *
     * <pre>{@code ui.table().borderColor(0x66334155).borderThickness(1);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UITableComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(0, Math.min(8, thickness));

        return this;
    }

    /**
     * Set the corner radius in pixels used for the table background, header
     * background and outer border. Values are clamped to {@code 0..32};
     * {@code 0} draws sharp corners.
     *
     * <pre>{@code ui.table().background(0xcc141a24).borderColor(0x66334155).radius(6);}</pre>
     *
     * @param radius corner radius in pixels
     * @return this component
     */
    public UITableComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set the height of each data row in pixels. Values are clamped to the
     * {@code 8..48} range.
     *
     * <pre>{@code ui.table().rowHeight(16);}</pre>
     *
     * @param height row height in pixels
     * @return this component
     */
    public UITableComponent rowHeight(int height)
    {
        this.change("RowHeight");
        this.rowHeight = Math.max(8, Math.min(48, height));

        return this;
    }

    /**
     * Set the height of the header row in pixels. Values are clamped to the
     * {@code 8..48} range.
     *
     * <pre>{@code ui.table().headerHeight(18);}</pre>
     *
     * @param height header height in pixels
     * @return this component
     */
    public UITableComponent headerHeight(int height)
    {
        this.change("HeaderHeight");
        this.headerHeight = Math.max(8, Math.min(48, height));

        return this;
    }

    /**
     * Set the horizontal padding in pixels between cell borders and text.
     * Values are clamped to the {@code 0..32} range.
     *
     * <pre>{@code ui.table().padding(4);}</pre>
     *
     * @param padding cell padding in pixels
     * @return this component
     */
    public UITableComponent padding(int padding)
    {
        this.change("Padding");
        this.padding = Math.max(0, Math.min(32, padding));

        return this;
    }

    /**
     * Set whether table text is drawn with a drop shadow.
     *
     * <pre>{@code ui.table().textShadow(false);}</pre>
     *
     * @param shadow {@code true} to draw shadows, {@code false} for flat text
     * @return this component
     */
    public UITableComponent textShadow(boolean shadow)
    {
        this.change("TextShadow");
        this.textShadow = shadow;

        return this;
    }

    /**
     * Set whether the header row with column titles is displayed.
     *
     * <pre>{@code ui.table().showHeader(false);}</pre>
     *
     * @param show {@code true} to show the header, {@code false} to hide it
     * @return this component
     */
    public UITableComponent showHeader(boolean show)
    {
        this.change("ShowHeader");
        this.showHeader = show;

        return this;
    }

    /**
     * Set whether the vertical scrollbar is displayed when rows overflow the
     * table height.
     *
     * <pre>{@code ui.table().scrollbar(false);}</pre>
     *
     * @param scrollbar {@code true} to show the scrollbar, {@code false} to hide it
     * @return this component
     */
    public UITableComponent scrollbar(boolean scrollbar)
    {
        this.change("Scrollbar");
        this.scrollbar = scrollbar;

        return this;
    }

    /**
     * Set the scrollbar thumb color in ARGB format.
     *
     * <pre>{@code ui.table().scrollbarColor(0xff64748b);}</pre>
     *
     * @param color ARGB scrollbar thumb color
     * @return this component
     */
    public UITableComponent scrollbarColor(int color)
    {
        this.change("ScrollbarColor");
        this.scrollbarColor = color;

        return this;
    }

    /**
     * Set the scrollbar track color in ARGB format.
     *
     * <pre>{@code ui.table().scrollbarTrackColor(0x33000000);}</pre>
     *
     * @param color ARGB scrollbar track color
     * @return this component
     */
    public UITableComponent scrollbarTrackColor(int color)
    {
        this.change("ScrollbarTrackColor");
        this.scrollbarTrackColor = color;

        return this;
    }

    /**
     * Set the scrollbar width in pixels. Values are clamped to the {@code 2..12}
     * range.
     *
     * <pre>{@code ui.table().scrollbarWidth(4);}</pre>
     *
     * @param width scrollbar width in pixels
     * @return this component
     */
    public UITableComponent scrollbarWidth(int width)
    {
        this.change("ScrollbarWidth");
        this.scrollbarWidth = Math.max(2, Math.min(12, width));

        return this;
    }

    /**
     * Set the number of pixels scrolled per mouse wheel notch. Values are
     * clamped to the {@code 1..200} range.
     *
     * <pre>{@code ui.table().scrollSpeed(20);}</pre>
     *
     * @param speed scroll speed in pixels
     * @return this component
     */
    public UITableComponent scrollSpeed(int speed)
    {
        this.change("ScrollSpeed");
        this.scrollSpeed = Math.max(1, Math.min(200, speed));

        return this;
    }

    /**
     * Create the client-side table element for the given Minecraft client and
     * UI context.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var table = ui.table().id("players").columns("Name", "Level")
     *         .addRow("Steve", "30").addRow("Alex", "24").selected(0);
     *
     *     table.rxy(0.5, 0.5).wh(200, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element and send row data
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        TableElement table = new TableElement(mc, (index) ->
        {
            this.selected = index;

            if (!this.id.isEmpty())
            {
                context.data.putInt(this.id, index);
                context.data.putString(this.id + ".row", this.getRowText(index));
                context.dirty(this.id, this.updateDelay);
            }
        });

        this.applyTo(table);
        table.pendingScroll = true;

        return this.apply(table, context);
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (element instanceof TableElement table)
        {
            this.applyTo(table);

            if (key.equals("Selected"))
            {
                table.pendingScroll = true;
            }
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(TableElement table)
    {
        table.columns.clear();

        for (String title : this.columns)
        {
            table.columns.add(TextUtils.processColoredText(title == null ? "" : title));
        }

        table.columnWeights.clear();

        for (Float weight : this.columnWeights)
        {
            table.columnWeights.add(weight == null ? 0f : Math.max(0f, weight));
        }

        table.rows.clear();

        for (List<String> row : this.rows)
        {
            List<String> processed = new ArrayList<String>();

            if (row != null)
            {
                for (String cell : row)
                {
                    processed.add(TextUtils.processColoredText(cell == null ? "" : cell));
                }
            }

            table.rows.add(processed);
        }

        table.selected = this.selected;
        table.background = this.background;
        table.headerBackground = this.headerBackground;
        table.rowBackground = this.rowBackground;
        table.alternateRowBackground = this.alternateRowBackground;
        table.rowHoverBackground = this.rowHoverBackground;
        table.rowSelectedBackground = this.rowSelectedBackground;
        table.textColor = this.textColor;
        table.headerColor = this.headerColor;
        table.rowHoverTextColor = this.rowHoverTextColor;
        table.rowSelectedTextColor = this.rowSelectedTextColor;
        table.gridColor = this.gridColor;
        table.gridThickness = Math.max(0, Math.min(8, this.gridThickness));
        table.borderColor = this.borderColor;
        table.borderThickness = Math.max(0, Math.min(8, this.borderThickness));
        table.radius = Math.max(0, Math.min(32, this.radius));
        table.rowHeight = Math.max(8, Math.min(48, this.rowHeight));
        table.headerHeight = Math.max(8, Math.min(48, this.headerHeight));
        table.padding = Math.max(0, Math.min(32, this.padding));
        table.textShadow = this.textShadow;
        table.showHeader = this.showHeader;
        table.scrollbar = this.scrollbar;
        table.scrollbarColor = this.scrollbarColor;
        table.scrollbarTrackColor = this.scrollbarTrackColor;
        table.scrollbarWidth = Math.max(2, Math.min(12, this.scrollbarWidth));
        table.scrollSpeed = Math.max(1, Math.min(200, this.scrollSpeed));
        table.clampScroll();
    }

    @DiscardMethod
    private String getRowText(int index)
    {
        if (index < 0 || index >= this.rows.size())
        {
            return "";
        }

        List<String> row = this.rows.get(index);
        StringBuilder builder = new StringBuilder();

        if (row != null)
        {
            for (int i = 0; i < row.size(); i++)
            {
                if (i > 0)
                {
                    builder.append(this.delimiter == null ? "" : this.delimiter);
                }

                String cell = row.get(i);

                builder.append(cell == null ? "" : cell);
            }
        }

        return builder.toString();
    }

    @DiscardMethod
    private int resolveSelectedIndex()
    {
        if (this.selected == null || this.selected < 0 || this.selected >= this.rows.size())
        {
            return -1;
        }

        return this.selected;
    }

    /**
     * Write the initial selection data into the given NBT compound. When the
     * component has an ID, the selected row index (or {@code -1} when nothing
     * is selected) is stored under {@code id} and the joined row text is stored
     * under {@code id + ".row"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var table = mappet.createUI(c, "handler").table()
     *         .id("players").columns("Name", "Level")
     *         .addRow("Steve", "30").selected(0);
     *     var tag = mappet.createCompound();
     *
     *     table.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with selected row data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            int index = this.resolveSelectedIndex();

            tag.putInt(this.id, index);
            tag.putString(this.id + ".row", index < 0 ? "" : this.getRowText(index));
        }
    }

    /**
     * Serialize this table component, its columns, column weights, rows,
     * selection, delimiter and all styling properties into the given NBT
     * compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var table = mappet.createUI(c, "handler").table()
     *         .columns("Name", "Level").addRow("Steve", "30").selected(0);
     *     var tag = mappet.createCompound();
     *
     *     table.serializeNBT(tag.getNbtCompound());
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

        NbtList columnsList = new NbtList();

        for (String column : this.columns)
        {
            columnsList.add(NbtString.of(column == null ? "" : column));
        }

        tag.put("Columns", columnsList);

        NbtList weightsList = new NbtList();

        for (Float weight : this.columnWeights)
        {
            weightsList.add(NbtFloat.of(weight == null ? 0f : weight));
        }

        tag.put("ColumnWeights", weightsList);

        NbtList rowsList = new NbtList();

        for (List<String> row : this.rows)
        {
            NbtList rowList = new NbtList();

            if (row != null)
            {
                for (String cell : row)
                {
                    rowList.add(NbtString.of(cell == null ? "" : cell));
                }
            }

            rowsList.add(rowList);
        }

        tag.put("Rows", rowsList);
        tag.putInt("Selected", this.selected == null ? -1 : this.selected);
        tag.putString("Delimiter", this.delimiter == null ? "" : this.delimiter);

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }
        if (this.headerBackground != null)
        {
            tag.putInt("HeaderBackground", this.headerBackground);
        }
        if (this.rowBackground != null)
        {
            tag.putInt("RowBackground", this.rowBackground);
        }
        if (this.alternateRowBackground != null)
        {
            tag.putInt("AlternateRowBackground", this.alternateRowBackground);
        }
        if (this.rowHoverBackground != null)
        {
            tag.putInt("RowHoverBackground", this.rowHoverBackground);
        }
        if (this.rowSelectedBackground != null)
        {
            tag.putInt("RowSelectedBackground", this.rowSelectedBackground);
        }
        if (this.textColor != null)
        {
            tag.putInt("TextColor", this.textColor);
        }
        if (this.headerColor != null)
        {
            tag.putInt("HeaderColor", this.headerColor);
        }
        if (this.rowHoverTextColor != null)
        {
            tag.putInt("RowHoverTextColor", this.rowHoverTextColor);
        }
        if (this.rowSelectedTextColor != null)
        {
            tag.putInt("RowSelectedTextColor", this.rowSelectedTextColor);
        }
        if (this.gridColor != null)
        {
            tag.putInt("GridColor", this.gridColor);
        }

        tag.putInt("GridThickness", this.gridThickness);

        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }

        tag.putInt("BorderThickness", this.borderThickness);
        tag.putInt("Radius", this.radius);
        tag.putInt("RowHeight", this.rowHeight);
        tag.putInt("HeaderHeight", this.headerHeight);
        tag.putInt("Padding", this.padding);
        tag.putBoolean("TextShadow", this.textShadow);
        tag.putBoolean("ShowHeader", this.showHeader);
        tag.putBoolean("Scrollbar", this.scrollbar);

        if (this.scrollbarColor != null)
        {
            tag.putInt("ScrollbarColor", this.scrollbarColor);
        }
        if (this.scrollbarTrackColor != null)
        {
            tag.putInt("ScrollbarTrackColor", this.scrollbarTrackColor);
        }

        tag.putInt("ScrollbarWidth", this.scrollbarWidth);
        tag.putInt("ScrollSpeed", this.scrollSpeed);
    }

    /**
     * Restore this table component's columns, rows, selection and styling from
     * the given NBT compound, only overwriting fields present in the compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var table = mappet.createUI(c, "handler").table();
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("Selected", 1);
     *     tag.setInt("RowHeight", 20);
     *     table.deserializeNBT(tag.getNbtCompound());
     *     c.send("Selected: " + table.selected);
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

        if (tag.contains("Columns"))
        {
            this.columns.clear();

            NbtList list = tag.getList("Columns", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                String column = list.getString(i);

                this.columns.add(column == null ? "" : column);
            }
        }

        if (tag.contains("ColumnWeights"))
        {
            this.columnWeights.clear();

            NbtList list = tag.getList("ColumnWeights", Constants.NBT.TAG_FLOAT);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                this.columnWeights.add(Math.max(0f, list.getFloat(i)));
            }
        }

        if (tag.contains("Rows"))
        {
            this.rows.clear();

            NbtList list = tag.getList("Rows", Constants.NBT.TAG_LIST);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                NbtList rowList = list.getList(i);
                List<String> row = new ArrayList<String>();

                for (int j = 0, rc = rowList.size(); j < rc; j++)
                {
                    String cell = rowList.getString(j);

                    row.add(cell == null ? "" : cell);
                }

                this.rows.add(row);
            }
        }

        if (tag.contains("Selected"))
        {
            int index = tag.getInt("Selected");

            this.selected = index < 0 ? null : index;
        }

        if (tag.contains("Delimiter"))
        {
            this.delimiter = tag.getString("Delimiter");
        }
        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }
        if (tag.contains("HeaderBackground"))
        {
            this.headerBackground = tag.getInt("HeaderBackground");
        }
        if (tag.contains("RowBackground"))
        {
            this.rowBackground = tag.getInt("RowBackground");
        }
        if (tag.contains("AlternateRowBackground"))
        {
            this.alternateRowBackground = tag.getInt("AlternateRowBackground");
        }
        if (tag.contains("RowHoverBackground"))
        {
            this.rowHoverBackground = tag.getInt("RowHoverBackground");
        }
        if (tag.contains("RowSelectedBackground"))
        {
            this.rowSelectedBackground = tag.getInt("RowSelectedBackground");
        }
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }
        if (tag.contains("HeaderColor"))
        {
            this.headerColor = tag.getInt("HeaderColor");
        }
        if (tag.contains("RowHoverTextColor"))
        {
            this.rowHoverTextColor = tag.getInt("RowHoverTextColor");
        }
        if (tag.contains("RowSelectedTextColor"))
        {
            this.rowSelectedTextColor = tag.getInt("RowSelectedTextColor");
        }
        if (tag.contains("GridColor"))
        {
            this.gridColor = tag.getInt("GridColor");
        }
        if (tag.contains("GridThickness"))
        {
            this.gridThickness = Math.max(0, Math.min(8, tag.getInt("GridThickness")));
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(0, Math.min(8, tag.getInt("BorderThickness")));
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
        }
        if (tag.contains("RowHeight"))
        {
            this.rowHeight = Math.max(8, Math.min(48, tag.getInt("RowHeight")));
        }
        if (tag.contains("HeaderHeight"))
        {
            this.headerHeight = Math.max(8, Math.min(48, tag.getInt("HeaderHeight")));
        }
        if (tag.contains("Padding"))
        {
            this.padding = Math.max(0, Math.min(32, tag.getInt("Padding")));
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("ShowHeader"))
        {
            this.showHeader = tag.getBoolean("ShowHeader");
        }
        if (tag.contains("Scrollbar"))
        {
            this.scrollbar = tag.getBoolean("Scrollbar");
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
            this.scrollbarWidth = Math.max(2, Math.min(12, tag.getInt("ScrollbarWidth")));
        }
        if (tag.contains("ScrollSpeed"))
        {
            this.scrollSpeed = Math.max(1, Math.min(200, tag.getInt("ScrollSpeed")));
        }
    }

    private static int clampInt(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Client-side table GUI element with custom drawing, scrolling and row
     * hit-testing.
     */
    @Environment(EnvType.CLIENT)
    private static class TableElement extends GuiElement
    {
        private final IntConsumer onSelect;
        private final ScrollArea scroll = new ScrollArea();

        private List<String> columns = new ArrayList<String>();
        private List<Float> columnWeights = new ArrayList<Float>();
        private List<List<String>> rows = new ArrayList<List<String>>();
        private Integer selected;

        private Integer background;
        private Integer headerBackground;
        private Integer rowBackground;
        private Integer alternateRowBackground;
        private Integer rowHoverBackground;
        private Integer rowSelectedBackground;
        private Integer textColor;
        private Integer headerColor;
        private Integer rowHoverTextColor;
        private Integer rowSelectedTextColor;
        private Integer gridColor;
        private int gridThickness;
        private Integer borderColor;
        private int borderThickness;
        /** Corner radius in pixels applied to the table background, header and outer border. */
        public int radius;
        private int rowHeight;
        private int headerHeight;
        private int padding;
        private boolean textShadow;
        private boolean showHeader;
        private boolean scrollbar;
        private Integer scrollbarColor;
        private Integer scrollbarTrackColor;
        private int scrollbarWidth;
        private int scrollSpeed;

        private boolean pendingScroll;

        private int innerX;
        private int innerY;
        private int innerW;
        private int innerH;
        private int contentLeft;
        private int contentWidth;
        private int headerHeightPx;
        private int bodyTop;
        private int bodyHeight;
        private int rowHeightPx;
        private int columnCount;
        private int[] columnX = new int[0];
        private int[] columnW = new int[0];
        private boolean overflow;
        private boolean showingBar;

        public TableElement(MinecraftClient mc, IntConsumer onSelect)
        {
            super(mc);
            this.onSelect = onSelect;
            this.scroll.direction = mchorse.mclib.client.gui.utils.ScrollDirection.VERTICAL;
        }

        public void clampScroll()
        {
            this.layoutMetrics();
        }

        private int resolveSelected()
        {
            if (this.selected == null || this.selected < 0 || this.selected >= this.rows.size())
            {
                return -1;
            }

            return this.selected;
        }

        private int computeColumnCount()
        {
            int count = Math.max(this.columns.size(), this.columnWeights.size());

            for (List<String> row : this.rows)
            {
                if (row != null)
                {
                    count = Math.max(count, row.size());
                }
            }

            return count;
        }

        private void layoutMetrics()
        {
            int bt = Math.max(0, this.borderThickness);
            int rowH = clampInt(this.rowHeight, 8, 48);
            int headH = this.showHeader && !this.columns.isEmpty() ? clampInt(this.headerHeight, 8, 48) : 0;

            this.innerX = this.area.x + bt;
            this.innerY = this.area.y + bt;
            this.innerW = Math.max(0, this.area.w - bt * 2);
            this.innerH = Math.max(0, this.area.h - bt * 2);
            this.headerHeightPx = headH;
            this.bodyTop = this.innerY + headH;
            this.bodyHeight = Math.max(0, this.innerH - headH);
            this.rowHeightPx = rowH;

            int total = this.rows.size() * rowH;
            this.overflow = total > this.bodyHeight;

            int barW = clampInt(this.scrollbarWidth, 2, 12);
            this.showingBar = this.scrollbar && this.overflow;

            int lane = this.showingBar ? barW + 2 : 0;

            this.contentLeft = this.innerX;
            this.contentWidth = Math.max(0, this.innerW - lane);
            this.columnCount = this.computeColumnCount();

            int[] xs = new int[this.columnCount];
            int[] ws = new int[this.columnCount];

            if (this.columnCount > 0)
            {
                int available = Math.max(1, this.contentWidth);
                float[] weights = new float[this.columnCount];
                float totalWeight = 0f;

                for (int i = 0; i < this.columnCount; i++)
                {
                    float weight = i < this.columnWeights.size() && this.columnWeights.get(i) != null
                        ? Math.max(0f, this.columnWeights.get(i)) : 1f;

                    weights[i] = weight;
                    totalWeight += weight;
                }

                if (totalWeight <= 0f)
                {
                    for (int i = 0; i < this.columnCount; i++)
                    {
                        weights[i] = 1f;
                    }

                    totalWeight = this.columnCount;
                }

                float cumulative = 0f;
                int previous = 0;

                for (int i = 0; i < this.columnCount; i++)
                {
                    cumulative += weights[i];

                    int edge = i == this.columnCount - 1
                        ? available : Math.round(available * cumulative / totalWeight);

                    xs[i] = this.innerX + previous;
                    ws[i] = Math.max(0, edge - previous);
                    previous = edge;
                }
            }

            this.columnX = xs;
            this.columnW = ws;

            this.scroll.x = this.innerX;
            this.scroll.y = this.bodyTop;
            this.scroll.w = this.innerW;
            this.scroll.h = this.bodyHeight;
            this.scroll.scrollItemSize = rowH;
            this.scroll.scrollSize = total;
            this.scroll.scrollSpeed = clampInt(this.scrollSpeed, 1, 200);
            this.scroll.scrollbarWidth = barW;
            this.scroll.clamp();
        }

        private void scrollToSelected()
        {
            int index = this.resolveSelected();

            if (index < 0 || this.bodyHeight <= 0)
            {
                return;
            }

            int top = index * this.rowHeightPx;
            int bottom = top + this.rowHeightPx;

            if (top < this.scroll.scroll)
            {
                this.scroll.scrollTo(top);
            }
            else if (bottom > this.scroll.scroll + this.bodyHeight)
            {
                this.scroll.scrollTo(bottom - this.bodyHeight);
            }

            this.scroll.clamp();
        }

        private int getHoveredRow(GuiContext context)
        {
            if (!this.isEnabled() || this.rows.isEmpty())
            {
                return -1;
            }

            if (context.mouseX < this.contentLeft || context.mouseX >= this.contentLeft + this.contentWidth)
            {
                return -1;
            }

            if (context.mouseY < this.bodyTop || context.mouseY >= this.bodyTop + this.bodyHeight)
            {
                return -1;
            }

            int row = (context.mouseY - this.bodyTop + this.scroll.scroll) / Math.max(1, this.rowHeightPx);

            if (row < 0 || row >= this.rows.size())
            {
                return -1;
            }

            return row;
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

        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;

            if (draw != null && this.area.w > 0 && this.area.h > 0)
            {
                this.layoutMetrics();

                if (this.pendingScroll)
                {
                    this.scrollToSelected();
                    this.pendingScroll = false;
                }

                this.scroll.drag(context);

                if (this.background != null)
                {
                    GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        this.background, this.radius);
                }

                int hoveredRow = this.getHoveredRow(context);
                int fontSize = GuiDraw.fontHeight(this.font);
                int pad = Math.max(0, this.padding);

                /* Header background and title cells */
                if (this.headerHeightPx > 0)
                {
                    if (this.headerBackground != null)
                    {
                        int headerRadius = this.radius > 0
                            ? Math.max(0, Math.min(this.radius - Math.max(0, this.borderThickness),
                                Math.min(this.innerW, this.headerHeightPx) / 2))
                            : 0;

                        if (headerRadius > 0)
                        {
                            GuiUIUtils.fillRounded(draw, this.innerX, this.innerY, this.innerX + this.innerW,
                                this.innerY + this.headerHeightPx, this.headerBackground, headerRadius);
                            draw.fill(this.innerX, this.innerY + this.headerHeightPx - headerRadius,
                                this.innerX + this.innerW, this.innerY + this.headerHeightPx, this.headerBackground);
                        }
                        else
                        {
                            draw.fill(this.innerX, this.innerY, this.innerX + this.innerW,
                                this.innerY + this.headerHeightPx, this.headerBackground);
                        }
                    }

                    int headerText = this.headerColor != null ? this.headerColor : 0xfff1f5f9;
                    int headerTextY = this.innerY + (this.headerHeightPx - fontSize) / 2;

                    for (int i = 0; i < this.columnCount; i++)
                    {
                        if (this.columnW[i] <= 0)
                        {
                            continue;
                        }

                        String title = i < this.columns.size() && this.columns.get(i) != null ? this.columns.get(i) : "";
                        String fitted = fitText(this.font, title, this.columnW[i] - pad * 2);

                        if (!fitted.isEmpty())
                        {
                            GuiDraw.drawString(this.font, fitted, this.columnX[i] + pad, headerTextY,
                                headerText, this.textShadow);
                        }
                    }
                }

                /* Scrollable body */
                if (this.bodyHeight > 0 && this.contentWidth > 0)
                {
                    GuiDraw.scissor(this.contentLeft, this.bodyTop, this.contentWidth, this.bodyHeight, context);

                    try
                    {
                        int startRow = Math.max(0, this.scroll.scroll / Math.max(1, this.rowHeightPx));
                        int endRow = Math.min(this.rows.size(),
                            (this.scroll.scroll + this.bodyHeight) / Math.max(1, this.rowHeightPx) + 2);

                        for (int row = startRow; row < endRow; row++)
                        {
                            int rowY = this.bodyTop - this.scroll.scroll + row * this.rowHeightPx;
                            boolean selected = row == this.resolveSelected();
                            boolean hovered = row == hoveredRow;
                            Integer bg = null;

                            if (selected && this.rowSelectedBackground != null)
                            {
                                bg = this.rowSelectedBackground;
                            }
                            else if (hovered && this.rowHoverBackground != null)
                            {
                                bg = this.rowHoverBackground;
                            }
                            else if ((row & 1) == 1 && this.alternateRowBackground != null)
                            {
                                bg = this.alternateRowBackground;
                            }
                            else
                            {
                                bg = this.rowBackground;
                            }

                            if (bg != null)
                            {
                                draw.fill(this.contentLeft, rowY, this.contentLeft + this.contentWidth,
                                    rowY + this.rowHeightPx, bg);
                            }

                            List<String> cells = this.rows.get(row);
                            int textColor = this.textColor != null ? this.textColor : 0xffe6edf3;

                            if (selected && this.rowSelectedTextColor != null)
                            {
                                textColor = this.rowSelectedTextColor;
                            }
                            else if (hovered && this.rowHoverTextColor != null)
                            {
                                textColor = this.rowHoverTextColor;
                            }

                            if (cells != null && !cells.isEmpty())
                            {
                                int textY = rowY + (this.rowHeightPx - fontSize) / 2;

                                for (int i = 0; i < this.columnCount && i < cells.size(); i++)
                                {
                                    if (this.columnW[i] <= 0)
                                    {
                                        continue;
                                    }

                                    String fitted = fitText(this.font, cells.get(i), this.columnW[i] - pad * 2);

                                    if (!fitted.isEmpty())
                                    {
                                        GuiDraw.drawString(this.font, fitted, this.columnX[i] + pad, textY,
                                            textColor, this.textShadow);
                                    }
                                }
                            }
                        }

                        /* Body grid lines */
                        if (this.gridColor != null && this.gridThickness > 0)
                        {
                            int gt = clampInt(this.gridThickness, 1, 8);

                            for (int row = startRow; row < endRow; row++)
                            {
                                int rowY = this.bodyTop - this.scroll.scroll + row * this.rowHeightPx;
                                int bottom = Math.min(this.bodyTop + this.bodyHeight, rowY + this.rowHeightPx);

                                if (bottom > this.bodyTop)
                                {
                                    draw.fill(this.contentLeft, bottom - gt, this.contentLeft + this.contentWidth,
                                        bottom, this.gridColor);
                                }
                            }

                            for (int i = 1; i < this.columnCount; i++)
                            {
                                draw.fill(this.columnX[i] - gt / 2, this.bodyTop,
                                    this.columnX[i] - gt / 2 + gt, this.bodyTop + this.bodyHeight, this.gridColor);
                            }
                        }
                    }
                    finally
                    {
                        GuiDraw.unscissor(context);
                    }
                }

                /* Header grid lines */
                if (this.gridColor != null && this.gridThickness > 0)
                {
                    int gt = clampInt(this.gridThickness, 1, 8);

                    if (this.headerHeightPx > 0)
                    {
                        draw.fill(this.contentLeft, this.innerY + this.headerHeightPx - gt,
                            this.contentLeft + this.contentWidth, this.innerY + this.headerHeightPx,
                            this.gridColor);

                        for (int i = 1; i < this.columnCount; i++)
                        {
                            draw.fill(this.columnX[i] - gt / 2, this.innerY,
                                this.columnX[i] - gt / 2 + gt, this.innerY + this.headerHeightPx,
                                this.gridColor);
                        }
                    }
                }

                /* Scrollbar */
                if (this.showingBar)
                {
                    int barW = clampInt(this.scrollbarWidth, 2, 12);
                    int barX = this.innerX + this.innerW - barW;
                    int barTop = this.bodyTop;
                    int barBottom = this.bodyTop + this.bodyHeight;

                    if (barBottom > barTop)
                    {
                        if (this.scrollbarTrackColor != null)
                        {
                            draw.fill(barX, barTop, barX + barW, barBottom, this.scrollbarTrackColor);
                        }

                        if (this.scrollbarColor != null)
                        {
                            int maxScroll = Math.max(1, this.scroll.scrollSize - this.bodyHeight);
                            int thumbH = Math.max(8, Math.min(this.bodyHeight,
                                Math.round(this.bodyHeight * (this.bodyHeight / (float) Math.max(1, this.scroll.scrollSize)))));
                            int thumbY = barTop + Math.round((this.bodyHeight - thumbH)
                                * (this.scroll.scroll / (float) maxScroll));

                            draw.fill(barX, thumbY, barX + barW, thumbY + thumbH, this.scrollbarColor);
                        }
                    }
                }

                /* Outer border */
                if (this.borderColor != null && this.borderThickness > 0)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        this.borderColor, clampInt(this.borderThickness, 0, 8), this.radius);
                }
            }

            super.draw(context);
        }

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

            this.layoutMetrics();

            if (this.showingBar && this.scroll.mouseClicked(context))
            {
                return true;
            }

            if (context.mouseX < this.contentLeft || context.mouseX >= this.contentLeft + this.contentWidth)
            {
                return false;
            }

            if (context.mouseY < this.bodyTop || context.mouseY >= this.bodyTop + this.bodyHeight)
            {
                return false;
            }

            int row = (context.mouseY - this.bodyTop + this.scroll.scroll) / Math.max(1, this.rowHeightPx);

            if (row >= 0 && row < this.rows.size())
            {
                this.selected = row;

                if (this.onSelect != null)
                {
                    this.onSelect.accept(row);
                }

                return true;
            }

            return false;
        }

        @Override
        public boolean mouseScrolled(GuiContext context)
        {
            if (super.mouseScrolled(context))
            {
                return true;
            }

            if (!this.isEnabled() || !this.area.isInside(context))
            {
                return false;
            }

            this.layoutMetrics();

            if (!this.overflow || context.mouseWheel == 0)
            {
                return false;
            }

            this.scroll.scrollBy(context.mouseWheel > 0 ? this.scroll.scrollSpeed : -this.scroll.scrollSpeed);

            return true;
        }

        @Override
        public void mouseReleased(GuiContext context)
        {
            this.scroll.mouseReleased(context);
            super.mouseReleased(context);
        }
    }
}
