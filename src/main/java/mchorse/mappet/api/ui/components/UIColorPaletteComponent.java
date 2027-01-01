package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.elements.GuiColorPaletteElement;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;

import java.util.ArrayList;
import java.util.List;

/**
 * Color palette UI component.
 *
 * <p>This component displays a grid of clickable color swatches and lets the
 * player pick a single color from a predefined palette. Colors are drawn in
 * the same order as {@link #colors}: left to right, top to bottom. The
 * palette is configured with a list of ARGB colors ({@code 0xAARRGGBB}), an
 * optional initially selected color index (highlighted with the theme color)
 * and the size of each color cell in pixels (defaults to {@code 12}).</p>
 *
 * <p>When an ID is assigned, clicking a swatch writes the picked color as an
 * ARGB integer under the component's ID and the zero-based index of that color
 * within {@link #colors} under {@code id + ".index"}. Updates are sent
 * according to {@link #updateDelay}. The same values are used by
 * {@link #populateData(NbtCompound)} to provide default data when the UI is
 * opened.</p>
 *
 * <p>This component can be created using {@code ui.colorPalette(...)} on an
 * {@code IMappetUIBuilder} obtained from {@code mappet.createUI(...)}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var palette = ui.colorPalette([0xffe74c3c, 0xff3fa34d, 0xff3498db, 0xfff1c40f]).id("color");
 *
 *     palette.selected(0).cellSize(16);
 *     palette.rxy(0.5, 0.5).wh(160, 80).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var uiContext = c.getSubject().getUIContext();
 *     var data = uiContext.getData();
 *
 *     if (uiContext.getLast() === "color")
 *     {
 *         c.send("Picked color: " + data.getInt("color") + " at index " + data.getInt("color.index"));
 *     }
 * }
 * }</pre>
 */
public class UIColorPaletteComponent extends UIComponent
{
    /**
     * The list of selectable colors as ARGB integers ({@code 0xAARRGGBB}).
     */
    public List<Integer> colors = new ArrayList<Integer>();

    /**
     * The zero-based index of the selected color, or {@code null} when no
     * color is selected.
     */
    public Integer selected;

    /**
     * The size of a single color cell in pixels. Defaults to {@code 12} and is
     * always at least {@code 1} when applied to the GUI.
     */
    public int cellSize = 12;

    /**
     * Replace the available colors of this palette with the given varargs ARGB
     * colors and mark the {@code "Colors"} property as changed.
     *
     * <p>Previously selected index is preserved as-is; if it points outside of
     * the new list, {@link #populateData(NbtCompound)} falls back to the first
     * color and index {@code 0}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var palette = ui.colorPalette([0xffff0000, 0xff00ff00]).id("color");
     *
     *     palette.colors(0xffe74c3c, 0xff3fa34d, 0xff3498db);
     *     palette.rxy(0.5, 0.5).wh(120, 60).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param colors the new ARGB colors to display in the palette
     * @return this component for chaining
     */
    public UIColorPaletteComponent colors(int... colors)
    {
        this.change("Colors");

        this.colors.clear();

        if (colors != null)
        {
            for (int color : colors)
            {
                this.colors.add(color);
            }
        }

        return this;
    }

    /**
     * Replace the available colors of this palette with the given list of ARGB
     * colors and mark the {@code "Colors"} property as changed.
     *
     * <p>The list is copied into this component, so later modifications to the
     * passed list do not affect the component. {@code null} entries are
     * skipped.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var palette = ui.colorPalette([0xffff0000]).id("color");
     *     var colors = [0xff1abc9c, 0xff9b59b6, 0xfff1c40f];
     *
     *     palette.colors(colors);
     *     palette.rxy(0.5, 0.5).wh(120, 40).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param colors the list of new ARGB colors to display in the palette
     * @return this component for chaining
     */
    public UIColorPaletteComponent colors(List<Integer> colors)
    {
        this.change("Colors");

        this.colors.clear();

        if (colors != null)
        {
            for (Object color : colors)
            {
                if (color instanceof Number)
                {
                    this.colors.add(((Number) color).intValue());
                }
                else if (color instanceof CharSequence)
                {
                    try
                    {
                        this.colors.add(Integer.decode(color.toString().trim()));
                    }
                    catch (NumberFormatException ignored)
                    {}
                }
            }
        }

        return this;
    }

    /**
     * Get the current list of ARGB colors available in this palette.
     *
     * <p>The returned list is the live internal list, so it can be inspected
     * from a script to show the available colors. Prefer
     * {@link #colors(int...)} or {@link #colors(List)} when modifying the
     * palette so that the client UI is updated as well.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var palette = ui.colorPalette([0xffe74c3c, 0xff3498db]).id("color");
     *
     *     palette.rxy(0.5, 0.5).wh(120, 40).anchor(0.5);
     *     c.send("Available colors: " + palette.getColors());
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return the mutable list of ARGB colors in this palette
     */
    public List<Integer> getColors()
    {
        return this.colors;
    }

    /**
     * Set the zero-based index of the currently selected color and mark the
     * {@code "Selected"} property as changed.
     *
     * <p>This value is used by {@link #populateData(NbtCompound)} to provide
     * the initially selected color and index to the UI handler, and the
     * selected cell is outlined with the primary theme color. Clicking another
     * swatch moves the highlight to it.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var palette = ui.colorPalette([0xffe74c3c, 0xff3fa34d, 0xff3498db]).id("color");
     *
     *     palette.selected(1);
     *     palette.rxy(0.5, 0.5).wh(120, 40).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param selected the zero-based index of the selected color
     * @return this component for chaining
     */
    public UIColorPaletteComponent selected(int selected)
    {
        this.change("Selected");

        this.selected = selected;

        return this;
    }

    /**
     * Set the size of each color cell in pixels and mark the {@code "CellSize"}
     * property as changed.
     *
     * <p>Values smaller than {@code 1} are clamped to {@code 1} so the palette
     * can always be rendered and clicked safely.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var palette = ui.colorPalette([0xffe74c3c, 0xff3fa34d, 0xff3498db]).id("color");
     *
     *     palette.cellSize(16);
     *     palette.rxy(0.5, 0.5).wh(144, 48).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param cellSize the size of a single color cell in pixels (minimum {@code 1})
     * @return this component for chaining
     */
    public UIColorPaletteComponent cellSize(int cellSize)
    {
        this.change("CellSize");

        this.cellSize = Math.max(1, cellSize);

        return this;
    }

    /**
     * Apply a changed property to the underlying client-side
     * {@link GuiColorPaletteElement}. This internal client method is used when
     * the UI handler modifies this component from a script. The
     * {@code "Colors"} property rebuilds the displayed colors from
     * {@link #colors}, the {@code "CellSize"} property updates the cell size
     * (clamped to at least {@code 1}) and refreshes the palette layout, and
     * the {@code "Selected"} property moves the selection highlight. All
     * other properties are delegated to the base component implementation.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var palette = ui.colorPalette([0xffe74c3c, 0xff3fa34d]).id("color");
     *
     *     palette.rxy(0.5, 0.5).wh(120, 48).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.getLast() === "color")
     *     {
     *         // The client applies these changed properties to its palette
     *         uiContext.get("color").colors(0xff1abc9c, 0xff9b59b6, 0xfff1c40f).selected(1).cellSize(16);
     *         uiContext.sendToPlayer();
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

        if (element instanceof GuiColorPaletteElement palette)
        {
            if (key.equals("Colors"))
            {
                palette.setColors(this.colors);
                palette.resize();
            }
            else if (key.equals("CellSize"))
            {
                palette.cellSize = Math.max(1, this.cellSize);
                palette.resize();
            }
            else if (key.equals("Selected"))
            {
                palette.selected = this.selected == null ? -1 : this.selected;
            }
        }
    }

    /**
     * Create the underlying client-side {@link GuiColorPaletteElement} for the
     * given Minecraft client and UI context. This internal client method is
     * called when the UI screen is built. The palette receives all colors from
     * {@link #colors} and the configured {@link #cellSize} (clamped to at
     * least {@code 1}). Colors are drawn in list order from left to right and
     * top to bottom, and the selected cell is highlighted. Clicking a swatch
     * writes the picked ARGB color under the component ID and its exact index
     * under {@code id + ".index"} into the UI context data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var palette = ui.colorPalette([0xffe74c3c, 0xff3fa34d, 0xff3498db]).id("color");
     *
     *     palette.cellSize(16);
     *     palette.rxy(0.5, 0.5).wh(120, 48).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var data = uiContext.getData();
     *
     *     if (uiContext.getLast() === "color")
     *     {
     *         c.send("Color: " + data.getInt("color") + " (index " + data.getInt("color.index") + ")");
     *     }
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element and receive the picked color
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiColorPaletteElement palette = new GuiColorPaletteElement(mc, index ->
        {
            this.selected = index;

            if (!this.id.isEmpty())
            {
                int argb = index >= 0 && index < this.colors.size() && this.colors.get(index) != null
                    ? this.colors.get(index) : 0;

                context.data.putInt(this.id, argb);
                context.data.putInt(this.id + ".index", index);
                context.dirty(this.id, this.updateDelay);
            }
        });

        palette.setColors(this.colors);
        palette.cellSize = Math.max(1, this.cellSize);
        palette.selected = this.selected == null ? -1 : this.selected;

        return this.apply(palette, context);
    }

    /**
     * Populate the given NBT compound with this palette's current data under
     * its component ID when the ID is not empty, after populating the base
     * component data.
     *
     * <p>When {@link #selected} is a valid index into {@link #colors}, the
     * color at that index is written under {@code id} and the index is written
     * under {@code id + ".index"}. Otherwise the first available color (or
     * {@code 0} for an empty palette) is written with index {@code 0}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var palette = ui.colorPalette([0xffe74c3c, 0xff3fa34d, 0xff3498db]).id("color");
     *     var tag = mappet.createCompound();
     *
     *     palette.selected(1);
     *     palette.rxy(0.5, 0.5).wh(120, 48).anchor(0.5);
     *     palette.populateData(tag.getNbtCompound());
     *     c.send("Initial color: " + tag.getInt("color") + " at index " + tag.getInt("color.index"));
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with component data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            int color = 0;
            int index = 0;

            if (this.selected != null && this.selected >= 0 && this.selected < this.colors.size())
            {
                Integer selectedColor = this.colors.get(this.selected);

                color = selectedColor == null ? 0 : selectedColor;
                index = this.selected;
            }
            else if (!this.colors.isEmpty())
            {
                Integer firstColor = this.colors.get(0);

                color = firstColor == null ? 0 : firstColor;
            }

            tag.putInt(this.id, color);
            tag.putInt(this.id + ".index", index);
        }
    }

    /**
     * Serialize this palette component's state into the given NBT compound.
     *
     * <p>In addition to the base component properties, the {@code "Colors"}
     * key receives an {@link NbtList} of {@link NbtInt} entries, the
     * {@code "Selected"} key receives the selected index as an integer when it
     * is not {@code null}, and the {@code "CellSize"} key always receives the
     * cell size as an integer.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var palette = ui.colorPalette([0xffe74c3c, 0xff3fa34d, 0xff3498db]).id("color");
     *     var tag = mappet.createCompound();
     *
     *     palette.selected(2).cellSize(16);
     *     palette.serializeNBT(tag.getNbtCompound());
     *     c.send("Serialized: " + tag.stringify());
     *     palette.rxy(0.5, 0.5).wh(144, 48).anchor(0.5);
     *     c.getSubject().openUI(ui);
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

        NbtList list = new NbtList();

        for (Integer color : this.colors)
        {
            if (color != null)
            {
                list.add(NbtInt.of(color));
            }
        }

        tag.put("Colors", list);

        if (this.selected != null)
        {
            tag.putInt("Selected", this.selected);
        }

        tag.putInt("CellSize", this.cellSize);
    }

    /**
     * Deserialize this palette component's state from the given NBT compound.
     *
     * <p>Base component properties are restored first. When the compound
     * contains {@code "Colors"}, the current colors list is replaced with the
     * integers from that list. When it contains {@code "Selected"}, the
     * selected index is restored as an integer, and when it contains
     * {@code "CellSize"}, the cell size is restored as an integer. Missing keys
     * leave the corresponding fields unchanged, which allows partial UI updates
     * from the server.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var palette = ui.colorPalette([0xffffffff]).id("color");
     *     var tag = mappet.createCompound();
     *     var colors = tag.getOrCreateList("Colors");
     *
     *     colors.addInt(0xffe74c3c);
     *     colors.addInt(0xff3fa34d);
     *     tag.setInt("Selected", 1);
     *     tag.setInt("CellSize", 16);
     *
     *     palette.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded colors: " + palette.getColors());
     *     palette.rxy(0.5, 0.5).wh(144, 48).anchor(0.5);
     *     c.getSubject().openUI(ui);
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

        if (tag.contains("Colors"))
        {
            this.colors.clear();

            NbtList list = tag.getList("Colors", Constants.NBT.TAG_INT);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                this.colors.add(list.getInt(i));
            }
        }

        if (tag.contains("Selected"))
        {
            this.selected = tag.getInt("Selected");
        }

        if (tag.contains("CellSize"))
        {
            this.cellSize = tag.getInt("CellSize");
        }
    }
}
