package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiListElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiStringListElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiStringSearchListElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.ScrollArea;
import mchorse.mclib.client.gui.utils.ScrollDirection;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.ColorUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/**
 * Searchable string list UI component.
 *
 * <p>This component displays a list of strings together with a text field at
 * the top that filters the visible entries as the user types into it. The
 * label of the search field can be customized through
 * {@link #searchLabel(String)} and defaults to {@code "Search..."}.</p>
 *
 * <p>The value that gets written to the UI context's data (if an ID is
 * present) is the selected string under the component's ID, and its index
 * within the original list under {@code id + ".index"}.</p>
 *
 * <p>This component can be created using the {@code ui.searchList(List)}
 * builder method (for example {@code ui.searchList(["Apple", "Orange"])}).</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var s = c.getSubject();
 *        var ui = mappet.createUI(c, "handler").background();
 *        var fruits = ui.searchList(["Apple", "Orange", "Pineapple", "Avocado"])
 *            .id("fruit")
 *            .searchLabel("Search fruits...")
 *            .tooltip("Start typing to filter...");
 *        var label = ui.label("...").id("picked").visible(false);
 *
 *        fruits.background(0x88000000).rxy(0.5, 0.5).wh(140, 240).anchor(0.5);
 *        label.rx(0.5).ry(0.5, -160).anchor(0.5, 0.5);
 *        label.background(0x88000000).labelAnchor(0.5, 0.5);
 *        s.openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *        var data = uiContext.getData();
 *
 *        if (uiContext.getLast() === "fruit")
 *        {
 *            uiContext.get("picked").label(data.getString("fruit")).visible(true);
 *        }
 *    }
 * }</pre>
 */
public class UISearchListComponent extends UIComponent
{
    public List<String> values = new ArrayList<String>();
    public Integer selected;
    public String searchLabel = "Search...";
    public Integer background;

    public Integer rowColor;
    public Integer rowHoverColor;
    public Integer rowSelectedColor;
    public Integer textColor;
    public Integer textHoverColor;
    public Integer textSelectedColor;
    public boolean textShadow = true;
    public int rowHeight;
    public Integer borderColor;
    public int borderThickness = 1;
    /** Corner radius in pixels applied to the list and search field backgrounds and borders, {@code 0} draws sharp corners. */
    public int radius = 0;
    public Integer searchBackground;
    public Integer searchTextColor;
    public Integer searchPlaceholderColor;
    public Integer searchBorderColor;
    public int searchBorderThickness = 1;
    public int searchHeight;
    public boolean searchVisible = true;
    public Integer scrollbarColor;
    public Integer scrollbarTrackColor;
    public int scrollbarWidth;

    /**
     * Replace the values displayed by this searchable list.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var list = ui.searchList(["Apple", "Orange"]).id("fruit");
     *
     *        list.values("Tomato", "Cucumber", "Pepper", "Cabbage");
     *        list.rxy(0.5, 0.5).wh(140, 200).anchor(0.5);
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     *
     * @param values new strings to display in the list
     * @return this component
     */
    public UISearchListComponent values(String... values)
    {
        List<String> next = Arrays.asList(values);

        if (!this.values.equals(next))
        {
            this.change("Values");
            this.values.clear();
            this.values.addAll(next);
        }

        return this;
    }

    /**
     * Replace the values displayed by this searchable list with the contents
     * of the given list.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var list = ui.searchList(["Apple", "Orange"]).id("fruit");
     *        var vegetables = ["Tomato", "Cucumber", "Pepper", "Cabbage"];
     *
     *        list.values(vegetables);
     *        list.rxy(0.5, 0.5).wh(140, 200).anchor(0.5);
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     *
     * @param values list of strings to display in the list
     * @return this component
     */
    public UISearchListComponent values(List<String> values)
    {
        if (!this.values.equals(values))
        {
            this.change("Values");
            this.values.clear();
            this.values.addAll(values);
        }

        return this;
    }

    /**
     * Return the list of strings currently stored in this component.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var list = ui.searchList(["Apple", "Orange", "Pineapple"]).id("fruit");
     *        var values = list.getValues();
     *
     *        for (var i in values)
     *        {
     *            c.send(values[i]);
     *        }
     *
     *        list.rxy(0.5, 0.5).wh(140, 200).anchor(0.5);
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     *
     * @return mutable list of strings displayed by this component
     */
    public List<String> getValues()
    {
        return this.values;
    }

    /**
     * Set the index of the currently selected entry in the list. The index
     * refers to the position within the unfiltered list of values.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var list = ui.searchList(["Apple", "Orange", "Pineapple"]).id("fruit");
     *
     *        list.selected(1);
     *        list.rxy(0.5, 0.5).wh(140, 200).anchor(0.5);
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     *
     * @param selected index of the entry to select
     * @return this component
     */
    public UISearchListComponent selected(int selected)
    {
        this.change("Selected");

        this.selected = selected;

        return this;
    }

    /**
     * Set the label displayed inside the search field while it is empty.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var list = ui.searchList(["Apple", "Orange", "Pineapple"]).id("fruit");
     *
     *        list.searchLabel("Search fruits...");
     *        list.rxy(0.5, 0.5).wh(140, 200).anchor(0.5);
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     *
     * @param label hint text for the search field
     * @return this component
     */
    public UISearchListComponent searchLabel(String label)
    {
        this.change("SearchLabel");

        this.searchLabel = label;

        return this;
    }

    /**
     * Set a translucent dark background behind the list. Equivalent to
     * {@code background(0x88000000)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var list = ui.searchList(["Apple", "Orange", "Pineapple"]).id("fruit");
     *
     *     list.background().rxy(0.5, 0.5).wh(140, 200).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return this component for chaining
     */
    public UISearchListComponent background()
    {
        return this.background(ColorUtils.HALF_BLACK);
    }

    /**
     * Set a solid ARGB background color behind the list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var list = ui.searchList(["Apple", "Orange", "Pineapple"]).id("fruit");
     *
     *     list.background(0x88000000).rxy(0.5, 0.5).wh(140, 200).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param background background ARGB color
     * @return this component for chaining
     */
    public UISearchListComponent background(int background)
    {
        this.change("Background");

        this.background = background;

        return this;
    }

    /**
     * Set the normal (unhovered, unselected) row background color as an ARGB
     * or RGB hex integer.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).rowColor(0x222222);
     * }</pre>
     *
     * @param color row background color
     * @return this component
     */
    public UISearchListComponent rowColor(int color)
    {
        this.change("RowColor");

        this.rowColor = color;

        return this;
    }

    /**
     * Set the hovered row background color as an ARGB or RGB hex integer.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).rowHoverColor(0x334455);
     * }</pre>
     *
     * @param color hovered row background color
     * @return this component
     */
    public UISearchListComponent rowHoverColor(int color)
    {
        this.change("RowHoverColor");

        this.rowHoverColor = color;

        return this;
    }

    /**
     * Set the selected row background color as an ARGB or RGB hex integer.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).rowSelectedColor(0x3fa34d);
     * }</pre>
     *
     * @param color selected row background color
     * @return this component
     */
    public UISearchListComponent rowSelectedColor(int color)
    {
        this.change("RowSelectedColor");

        this.rowSelectedColor = color;

        return this;
    }

    /**
     * Set normal, hover and selected row background colors at once.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).rowColors(0x222222, 0x334455, 0x3fa34d);
     * }</pre>
     *
     * @param normal normal row background color
     * @param hover hovered row background color
     * @param selected selected row background color
     * @return this component
     */
    public UISearchListComponent rowColors(int normal, int hover, int selected)
    {
        this.change("RowColor", "RowHoverColor", "RowSelectedColor");

        this.rowColor = normal;
        this.rowHoverColor = hover;
        this.rowSelectedColor = selected;

        return this;
    }

    /**
     * Set the normal row text color as an RGB hex integer.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).textColor(0xffffff);
     * }</pre>
     *
     * @param color normal text color
     * @return this component
     */
    public UISearchListComponent textColor(int color)
    {
        this.change("TextColor");

        this.textColor = color;

        return this;
    }

    /**
     * Set the hovered row text color as an RGB hex integer.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).textHoverColor(0xffdd88);
     * }</pre>
     *
     * @param color hovered text color
     * @return this component
     */
    public UISearchListComponent textHoverColor(int color)
    {
        this.change("TextHoverColor");

        this.textHoverColor = color;

        return this;
    }

    /**
     * Set the selected row text color as an RGB hex integer.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).textSelectedColor(0xffffaa);
     * }</pre>
     *
     * @param color selected text color
     * @return this component
     */
    public UISearchListComponent textSelectedColor(int color)
    {
        this.change("TextSelectedColor");

        this.textSelectedColor = color;

        return this;
    }

    /**
     * Set normal, hover and selected row text colors at once.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).textColors(0xffffff, 0xffdd88, 0xffffaa);
     * }</pre>
     *
     * @param normal normal text color
     * @param hover hovered text color
     * @param selected selected text color
     * @return this component
     */
    public UISearchListComponent textColors(int normal, int hover, int selected)
    {
        this.change("TextColor", "TextHoverColor", "TextSelectedColor");

        this.textColor = normal;
        this.textHoverColor = hover;
        this.textSelectedColor = selected;

        return this;
    }

    /**
     * Enable or disable the text shadow behind list row labels.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).textShadow(false);
     * }</pre>
     *
     * @param shadow {@code true} to draw a text shadow
     * @return this component
     */
    public UISearchListComponent textShadow(boolean shadow)
    {
        this.change("TextShadow");

        this.textShadow = shadow;

        return this;
    }

    /**
     * Set the height of every list row in pixels. Values are clamped to
     * {@code 8..64}; a value of {@code 0} or less restores the default height
     * of {@code 20}.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).rowHeight(24);
     * }</pre>
     *
     * @param height row height in pixels
     * @return this component
     */
    public UISearchListComponent rowHeight(int height)
    {
        this.change("RowHeight");

        this.rowHeight = height <= 0 ? 0 : Math.max(8, Math.min(64, height));

        return this;
    }

    /**
     * Set the color of the border drawn around the list as an ARGB or RGB hex
     * integer.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).borderColor(0x555555).borderThickness(2);
     * }</pre>
     *
     * @param color border color
     * @return this component
     */
    public UISearchListComponent borderColor(int color)
    {
        this.change("BorderColor");

        this.borderColor = color;

        return this;
    }

    /**
     * Set the thickness of the list border in pixels. Values below {@code 1}
     * are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).borderColor(0x555555).borderThickness(2);
     * }</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UISearchListComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");

        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius in pixels used for the list and search field
     * backgrounds and borders. Values are clamped to {@code 0..32}; {@code 0}
     * draws sharp corners.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).background(0x88000000)
     *     .borderColor(0x555555).searchBackground(0x222831).radius(6);
     * }</pre>
     *
     * @param radius corner radius in pixels
     * @return this component for chaining
     */
    public UISearchListComponent radius(int radius)
    {
        this.change("Radius");

        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set a custom background color for the search field as an ARGB or RGB hex
     * integer. Passing a color replaces the default Minecraft text field
     * background with a solid fill.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).searchBackground(0x222831);
     * }</pre>
     *
     * @param color search field background color
     * @return this component
     */
    public UISearchListComponent searchBackground(int color)
    {
        this.change("SearchBackground");

        this.searchBackground = color;

        return this;
    }

    /**
     * Set the color of the text typed into the search field as an RGB hex
     * integer.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).searchTextColor(0xffffff);
     * }</pre>
     *
     * @param color search input text color
     * @return this component
     */
    public UISearchListComponent searchTextColor(int color)
    {
        this.change("SearchTextColor");

        this.searchTextColor = color;

        return this;
    }

    /**
     * Set the color of the placeholder label shown inside the search field
     * while it is empty.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).searchLabel("Search...").searchPlaceholderColor(0x888888);
     * }</pre>
     *
     * @param color placeholder text color
     * @return this component
     */
    public UISearchListComponent searchPlaceholderColor(int color)
    {
        this.change("SearchPlaceholderColor");

        this.searchPlaceholderColor = color;

        return this;
    }

    /**
     * Set the color of the border drawn around the search field as an ARGB or
     * RGB hex integer.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).searchBorderColor(0x555555).searchBorderThickness(1);
     * }</pre>
     *
     * @param color search field border color
     * @return this component
     */
    public UISearchListComponent searchBorderColor(int color)
    {
        this.change("SearchBorderColor");

        this.searchBorderColor = color;

        return this;
    }

    /**
     * Set the thickness of the search field border in pixels. Values below
     * {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).searchBorderColor(0x555555).searchBorderThickness(2);
     * }</pre>
     *
     * @param thickness search field border thickness in pixels
     * @return this component
     */
    public UISearchListComponent searchBorderThickness(int thickness)
    {
        this.change("SearchBorderThickness");

        this.searchBorderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the height of the search field in pixels. Values are clamped to
     * {@code 12..48}; a value of {@code 0} or less restores the default height
     * of {@code 20}. The list below automatically occupies the remaining
     * height.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).searchHeight(24);
     * }</pre>
     *
     * @param height search field height in pixels
     * @return this component
     */
    public UISearchListComponent searchHeight(int height)
    {
        this.change("SearchHeight");

        this.searchHeight = height <= 0 ? 0 : Math.max(12, Math.min(48, height));

        return this;
    }

    /**
     * Show or hide the search field. When hidden, the list expands to use the
     * full component height and the filter text is no longer displayed.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).searchVisible(false);
     * }</pre>
     *
     * @param visible {@code true} to show the search field
     * @return this component
     */
    public UISearchListComponent searchVisible(boolean visible)
    {
        this.change("SearchVisible");

        this.searchVisible = visible;

        return this;
    }

    /**
     * Set the color of the scrollbar thumb as an ARGB or RGB hex integer.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).scrollbarColor(0xffffff);
     * }</pre>
     *
     * @param color scrollbar thumb color
     * @return this component
     */
    public UISearchListComponent scrollbarColor(int color)
    {
        this.change("ScrollbarColor");

        this.scrollbarColor = color;

        return this;
    }

    /**
     * Set the background color of the scrollbar track as an ARGB or RGB hex
     * integer.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).scrollbarTrackColor(0x222222);
     * }</pre>
     *
     * @param color scrollbar track color
     * @return this component
     */
    public UISearchListComponent scrollbarTrackColor(int color)
    {
        this.change("ScrollbarTrackColor");

        this.scrollbarTrackColor = color;

        return this;
    }

    /**
     * Set both scrollbar track and thumb colors at once.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).scrollbarColors(0x222222, 0xffffff);
     * }</pre>
     *
     * @param track scrollbar track color
     * @param thumb scrollbar thumb color
     * @return this component
     */
    public UISearchListComponent scrollbarColors(int track, int thumb)
    {
        this.change("ScrollbarTrackColor", "ScrollbarColor");

        this.scrollbarTrackColor = track;
        this.scrollbarColor = thumb;

        return this;
    }

    /**
     * Set the width of the scrollbar in pixels. Values are clamped to
     * {@code 1..16}; a value of {@code 0} or less restores McLib's configured
     * scrollbar width.
     *
     * <pre>{@code
     * ui.searchList(["Apple", "Orange"]).scrollbarWidth(6);
     * }</pre>
     *
     * @param width scrollbar width in pixels
     * @return this component
     */
    public UISearchListComponent scrollbarWidth(int width)
    {
        this.change("ScrollbarWidth");

        this.scrollbarWidth = width <= 0 ? 0 : Math.max(1, Math.min(16, width));

        return this;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        GuiStringSearchListElement list = (GuiStringSearchListElement) element;

        if (key.equals("Values"))
        {
            list.list.clear();
            list.list.add(this.values);
        }
        else if (key.equals("Selected") && this.selected != null)
        {
            list.list.setIndex(this.selected);
        }
        else if (key.equals("SearchLabel"))
        {
            list.label(IKey.str(this.searchLabel));
        }
        else if (key.equals("Background") && this.background != null)
        {
            list.list.background(this.background);
        }

        if (list instanceof CustomSearchListElement custom && isCustomProperty(key))
        {
            this.applyTo(custom);
            custom.resize();
        }
    }

    /**
     * Create the client-side searchable list GUI element for the given
     * Minecraft client and UI context. This is an internal client method called
     * when the UI screen is built; selections are written to the UI context
     * data as the selected string plus its index in the original values list.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var list = ui.searchList(["Apple", "Orange", "Pineapple"])
     *            .id("fruit")
     *            .searchLabel("Search fruits...");
     *
     *        list.rxy(0.5, 0.5).wh(140, 200).anchor(0.5);
     *        c.getSubject().openUI(ui);
     *    }
     *
     *    function handler(c)
     *    {
     *        var uiContext = c.getSubject().getUIContext();
     *        var data = uiContext.getData();
     *
     *        if (uiContext.getLast() === "fruit")
     *        {
     *            c.send("Picked: " + data.getString("fruit") + " (#" + data.getInt("fruit.index") + ")");
     *        }
     *    }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context that receives the selected value and index
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        CustomSearchListElement element = new CustomSearchListElement(mc, (list) ->
        {
            if (!this.id.isEmpty() && !list.isEmpty())
            {
                String value = list.get(0);
                int index = this.values.indexOf(value);

                context.data.putString(this.id, value);
                context.data.putInt(this.id + ".index", index);
                context.dirty(this.id, this.updateDelay);
            }
        });

        element.label(IKey.str(this.searchLabel));
        element.list.add(this.values);

        if (this.selected != null)
        {
            element.list.setIndex(this.selected);
        }

        if (this.background != null)
        {
            element.list.background(this.background);
        }

        this.applyTo(element);

        return this.apply(element, context);
    }

    /**
     * Write the currently selected string and its index into the given NBT
     * compound under the component's ID ({@code id} and {@code id + ".index"}).
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var list = mappet.createUI(c, "handler")
     *            .searchList(["Apple", "Orange", "Pineapple"]);
     *        var tag = mappet.createCompound();
     *
     *        list.id("fruit");
     *        list.selected(1);
     *        list.populateData(tag.getNbtCompound());
     *        c.send(tag.stringify());
     *    }
     * }</pre>
     *
     * @param tag NBT compound to populate with the selected value and index
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            String value = "";
            int index = 0;

            if (this.selected != null && this.selected >= 0 && this.selected < this.values.size())
            {
                value = this.values.get(this.selected);
                index = this.selected;
            }

            tag.putInt(this.id + ".index", index);
            tag.putString(this.id, value);
        }
    }

    /**
     * Serialize this component's state, including its values, selected index,
     * search field label and style properties such as corner radius, into the
     * given NBT compound.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var list = mappet.createUI(c, "handler")
     *            .searchList(["Apple", "Orange", "Pineapple"]);
     *        var tag = mappet.createCompound();
     *
     *        list.id("fruit");
     *        list.selected(0);
     *        list.searchLabel("Search fruits...");
     *        list.serializeNBT(tag.getNbtCompound());
     *        c.send(tag.stringify());
     *    }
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

        for (String value : this.values)
        {
            list.add(NbtString.of(value));
        }

        if (list.size() > 0 || this.changedProperties.contains("Values"))
        {
            tag.put("Values", list);
        }

        if (this.selected != null)
        {
            tag.putInt("Selected", this.selected);
        }

        if (this.searchLabel != null)
        {
            tag.putString("SearchLabel", this.searchLabel);
        }

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }

        if (this.rowColor != null)
        {
            tag.putInt("RowColor", this.rowColor);
        }
        if (this.rowHoverColor != null)
        {
            tag.putInt("RowHoverColor", this.rowHoverColor);
        }
        if (this.rowSelectedColor != null)
        {
            tag.putInt("RowSelectedColor", this.rowSelectedColor);
        }
        if (this.textColor != null)
        {
            tag.putInt("TextColor", this.textColor);
        }
        if (this.textHoverColor != null)
        {
            tag.putInt("TextHoverColor", this.textHoverColor);
        }
        if (this.textSelectedColor != null)
        {
            tag.putInt("TextSelectedColor", this.textSelectedColor);
        }
        if (!this.textShadow)
        {
            tag.putBoolean("TextShadow", this.textShadow);
        }
        if (this.rowHeight > 0)
        {
            tag.putInt("RowHeight", this.rowHeight);
        }
        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }
        if (this.borderThickness != 1)
        {
            tag.putInt("BorderThickness", this.borderThickness);
        }
        tag.putInt("Radius", this.radius);
        if (this.searchBackground != null)
        {
            tag.putInt("SearchBackground", this.searchBackground);
        }
        if (this.searchTextColor != null)
        {
            tag.putInt("SearchTextColor", this.searchTextColor);
        }
        if (this.searchPlaceholderColor != null)
        {
            tag.putInt("SearchPlaceholderColor", this.searchPlaceholderColor);
        }
        if (this.searchBorderColor != null)
        {
            tag.putInt("SearchBorderColor", this.searchBorderColor);
        }
        if (this.searchBorderThickness != 1)
        {
            tag.putInt("SearchBorderThickness", this.searchBorderThickness);
        }
        if (this.searchHeight > 0)
        {
            tag.putInt("SearchHeight", this.searchHeight);
        }
        if (!this.searchVisible)
        {
            tag.putBoolean("SearchVisible", this.searchVisible);
        }
        if (this.scrollbarColor != null)
        {
            tag.putInt("ScrollbarColor", this.scrollbarColor);
        }
        if (this.scrollbarTrackColor != null)
        {
            tag.putInt("ScrollbarTrackColor", this.scrollbarTrackColor);
        }
        if (this.scrollbarWidth > 0)
        {
            tag.putInt("ScrollbarWidth", this.scrollbarWidth);
        }
    }

    /**
     * Replace this component's values, selected index, search field label and
     * style properties from the given NBT compound when those fields are
     * present.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var list = mappet.createUI(c, "handler")
     *            .searchList(["Apple", "Orange", "Pineapple"]);
     *        var tag = mappet.createCompound();
     *        var values = tag.getOrCreateList("Values");
     *
     *        values.addString("Tomato");
     *        values.addString("Cucumber");
     *        tag.setInt("Selected", 1);
     *        tag.setString("SearchLabel", "Search vegetables...");
     *
     *        list.id("vegetables");
     *        list.deserializeNBT(tag.getNbtCompound());
     *        c.send("Loaded values: " + list.getValues());
     *    }
     * }</pre>
     *
     * @param tag NBT compound to read this component's data from
     */
    @Override
    @DiscardMethod
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.values.clear();

        if (tag.contains("Values"))
        {
            NbtList list = tag.getList("Values", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                this.values.add(list.getString(i));
            }
        }

        if (tag.contains("Selected"))
        {
            this.selected = tag.getInt("Selected");
        }

        if (tag.contains("SearchLabel"))
        {
            this.searchLabel = tag.getString("SearchLabel");
        }

        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }

        if (tag.contains("RowColor"))
        {
            this.rowColor = tag.getInt("RowColor");
        }
        if (tag.contains("RowHoverColor"))
        {
            this.rowHoverColor = tag.getInt("RowHoverColor");
        }
        if (tag.contains("RowSelectedColor"))
        {
            this.rowSelectedColor = tag.getInt("RowSelectedColor");
        }
        if (tag.contains("TextColor"))
        {
            this.textColor = tag.getInt("TextColor");
        }
        if (tag.contains("TextHoverColor"))
        {
            this.textHoverColor = tag.getInt("TextHoverColor");
        }
        if (tag.contains("TextSelectedColor"))
        {
            this.textSelectedColor = tag.getInt("TextSelectedColor");
        }
        if (tag.contains("TextShadow"))
        {
            this.textShadow = tag.getBoolean("TextShadow");
        }
        if (tag.contains("RowHeight"))
        {
            int height = tag.getInt("RowHeight");
            this.rowHeight = height <= 0 ? 0 : Math.max(8, Math.min(64, height));
        }
        if (tag.contains("BorderColor"))
        {
            this.borderColor = tag.getInt("BorderColor");
        }
        if (tag.contains("BorderThickness"))
        {
            this.borderThickness = Math.max(1, tag.getInt("BorderThickness"));
        }
        if (tag.contains("Radius"))
        {
            this.radius = Math.max(0, Math.min(32, tag.getInt("Radius")));
        }
        if (tag.contains("SearchBackground"))
        {
            this.searchBackground = tag.getInt("SearchBackground");
        }
        if (tag.contains("SearchTextColor"))
        {
            this.searchTextColor = tag.getInt("SearchTextColor");
        }
        if (tag.contains("SearchPlaceholderColor"))
        {
            this.searchPlaceholderColor = tag.getInt("SearchPlaceholderColor");
        }
        if (tag.contains("SearchBorderColor"))
        {
            this.searchBorderColor = tag.getInt("SearchBorderColor");
        }
        if (tag.contains("SearchBorderThickness"))
        {
            this.searchBorderThickness = Math.max(1, tag.getInt("SearchBorderThickness"));
        }
        if (tag.contains("SearchHeight"))
        {
            int height = tag.getInt("SearchHeight");
            this.searchHeight = height <= 0 ? 0 : Math.max(12, Math.min(48, height));
        }
        if (tag.contains("SearchVisible"))
        {
            this.searchVisible = tag.getBoolean("SearchVisible");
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
            this.scrollbarWidth = width <= 0 ? 0 : Math.max(1, Math.min(16, width));
        }
    }

    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(CustomSearchListElement element)
    {
        GuiListElement<String> list = element.list;
        int height = this.getRowHeightValue();
        int radius = Math.max(0, Math.min(32, this.radius));

        list.scroll.scrollItemSize = height;
        list.scroll.scrollbarWidth = this.scrollbarWidth > 0 ? this.scrollbarWidth : -1;

        if (this.background != null)
        {
            list.background(this.background);
        }

        element.radius = radius;

        if (list instanceof CustomStringListElement customList)
        {
            customList.radius = radius;
        }

        StyledSearchTextElement search = (StyledSearchTextElement) element.search;
        boolean customBackground = this.searchBackground != null;

        search.radius = radius;
        search.background(!customBackground);

        if (this.searchTextColor != null)
        {
            int color = normalizeColor(this.searchTextColor);

            search.field.setTextColor(color);
            search.field.setDisabledTextColour(color);
        }
        else
        {
            search.field.setTextColor(0xFFE0E0E0);
            search.field.setDisabledTextColour(0xFF707070);
        }

        int searchH = this.getSearchHeightValue();

        if (this.searchVisible)
        {
            search.setVisible(true);
            search.flex().y(0).h(searchH);
            list.flex().y(searchH).h(1f, -searchH);
        }
        else
        {
            search.setVisible(false);
            search.flex().y(0).h(0);
            list.flex().y(0).h(1f, 0);

            if (element.search.field != null && !element.search.field.getText().isEmpty())
            {
                element.filter("", true);
            }
        }

        list.update();
        list.resize();
        search.resize();
    }

    @DiscardMethod
    private int getRowHeightValue()
    {
        return this.rowHeight <= 0 ? 20 : Math.max(8, Math.min(64, this.rowHeight));
    }

    @DiscardMethod
    private int getSearchHeightValue()
    {
        return this.searchHeight <= 0 ? 20 : Math.max(12, Math.min(48, this.searchHeight));
    }

    @DiscardMethod
    private static int normalizeColor(int color)
    {
        return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
    }

    @DiscardMethod
    private static boolean isCustomProperty(String key)
    {
        switch (key)
        {
            case "Values":
            case "Background":
            case "RowColor":
            case "RowHoverColor":
            case "RowSelectedColor":
            case "RowHeight":
            case "TextColor":
            case "TextHoverColor":
            case "TextSelectedColor":
            case "TextShadow":
            case "BorderColor":
            case "BorderThickness":
            case "Radius":
            case "SearchBackground":
            case "SearchTextColor":
            case "SearchPlaceholderColor":
            case "SearchBorderColor":
            case "SearchBorderThickness":
            case "SearchHeight":
            case "SearchVisible":
            case "ScrollbarColor":
            case "ScrollbarTrackColor":
            case "ScrollbarWidth":
                return true;
            default:
                return false;
        }
    }

    @Environment(EnvType.CLIENT)
    private class CustomSearchListElement extends GuiStringSearchListElement
    {
        /** Corner radius in pixels applied to the embedded list and search field. */
        public int radius;

        CustomSearchListElement(MinecraftClient mc, Consumer<List<String>> callback)
        {
            super(mc, callback);

            GuiTextElement oldSearch = this.search;
            StyledSearchTextElement styled = new StyledSearchTextElement(mc, 100,
                text -> this.filter(text, false));

            this.remove(oldSearch);
            this.search = styled;
            styled.flex().relative(this).set(0, 0, 0, 20).w(1, 0);
            this.prepend(styled);
        }

        @Override
        protected GuiListElement<String> createList(MinecraftClient mc, Consumer<List<String>> callback)
        {
            return new CustomStringListElement(mc, callback);
        }

        @Override
        public void draw(GuiContext context)
        {
            IKey original = this.label;
            boolean shown = this.search.isVisible();
            boolean empty = !this.search.field.isFocused() && this.search.field.getText().isEmpty();
            String text = original == null ? "" : original.get();
            boolean drawPlaceholder = shown && empty && !text.isEmpty();

            this.label = IKey.EMPTY;
            super.draw(context);
            this.label = original;

            if (drawPlaceholder && this.font != null)
            {
                Integer placeholder = UISearchListComponent.this.searchPlaceholderColor;
                int color = placeholder != null ? normalizeColor(placeholder) : 0x888888;
                int lineHeight = UISearchListComponent.this.searchBackground != null
                    ? GuiDraw.fontHeight(this.font) : 10;

                GuiDraw.drawStringWithShadow(this.font, text,
                    this.search.area.x + 5,
                    this.search.area.y + 1 + (this.search.area.h - lineHeight) / 2,
                    color);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private class StyledSearchTextElement extends GuiTextElement
    {
        /** Corner radius in pixels applied to the custom search field background and border. */
        public int radius;

        StyledSearchTextElement(MinecraftClient mc, int maxLength, Consumer<String> callback)
        {
            super(mc, maxLength, callback);
        }

        @Override
        public void resize()
        {
            super.resize();

            if (!this.field.getEnableBackgroundDrawing())
            {
                /* Expand the clickable text field over the whole custom
                   background instead of leaving only a single text line. */
                this.field.x = this.area.x + 5;
                this.field.y = this.area.y + 1;
                this.field.width = Math.max(1, this.area.w - 10);
                this.field.height = Math.max(1, this.area.h - 2);
            }
        }

        @Override
        public void draw(GuiContext context)
        {
            Integer background = UISearchListComponent.this.searchBackground;
            Integer border = UISearchListComponent.this.searchBorderColor;
            int thickness = Math.max(1, UISearchListComponent.this.searchBorderThickness);
            DrawContext draw = context.drawContext;
            boolean custom = background != null;

            if (custom && draw != null)
            {
                GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    normalizeColor(background), this.radius);

                if (border != null)
                {
                    GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                        normalizeColor(border), thickness, this.radius);
                }
            }

            super.draw(context);

            if (!custom && border != null && draw != null)
            {
                GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    normalizeColor(border), thickness, this.radius);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private class CustomStringListElement extends GuiStringListElement
    {
        /** Corner radius in pixels applied to the list background, border and row backgrounds. */
        public int radius;
        private GuiContext renderingContext;

        CustomStringListElement(MinecraftClient mc, Consumer<List<String>> callback)
        {
            super(mc, callback);

            StyledScrollArea styled = new StyledScrollArea(20);

            this.scroll = styled;
            this.area = styled;
        }

        @Override
        public void draw(GuiContext context)
        {
            DrawContext draw = context.drawContext;
            boolean roundedBackground = draw != null && this.radius > 0 && this.background;
            boolean savedBackground = this.background;

            if (roundedBackground)
            {
                GuiUIUtils.fillRounded(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    this.color, this.radius);
                this.background = false;
            }

            this.renderingContext = context;

            try
            {
                super.draw(context);
            }
            finally
            {
                this.background = savedBackground;
                this.renderingContext = null;
            }

            Integer border = UISearchListComponent.this.borderColor;

            if (border != null && draw != null)
            {
                GuiUIUtils.drawRoundedOutline(draw, this.area.x, this.area.y, this.area.ex(), this.area.ey(),
                    normalizeColor(border), Math.max(1, UISearchListComponent.this.borderThickness), this.radius);
            }
        }

        @Override
        public void drawListElement(String element, int i, int x, int y, boolean hover, boolean selected)
        {
            boolean customRows = UISearchListComponent.this.rowColor != null
                || UISearchListComponent.this.rowHoverColor != null
                || UISearchListComponent.this.rowSelectedColor != null;
            boolean customText = UISearchListComponent.this.textColor != null
                || UISearchListComponent.this.textHoverColor != null
                || UISearchListComponent.this.textSelectedColor != null;
            boolean shadow = UISearchListComponent.this.textShadow;

            if (!customRows && !customText && shadow && this.radius <= 0)
            {
                super.drawListElement(element, i, x, y, hover, selected);
                return;
            }

            int width = this.isHorizontal() ? this.scroll.scrollItemSize : this.scroll.w;
            int height = this.isHorizontal() ? this.scroll.h : this.scroll.scrollItemSize;
            Integer background = null;

            if (customRows)
            {
                background = this.resolveRowBackground(hover, selected);
            }
            else if (selected)
            {
                background = 0x88000000 + McLib.primaryColor.get();
            }

            if (background != null)
            {
                DrawContext draw = this.renderingContext == null ? null : this.renderingContext.drawContext;

                if (this.radius > 0 && draw != null)
                {
                    GuiUIUtils.fillRounded(draw, x, y, x + width, y + height, normalizeColor(background), this.radius);
                }
                else
                {
                    GuiDraw.drawRect(x, y, x + width, y + height, normalizeColor(background));
                }
            }

            String text = this.elementToString(element);
            int color = this.resolveTextColor(hover, selected);
            int textY = y + this.scroll.scrollItemSize / 2 - GuiDraw.fontHeight(this.font) / 2;

            GuiDraw.drawString(this.font, text, x + 4, textY, normalizeColor(color), shadow);
        }

        private Integer resolveRowBackground(boolean hover, boolean selected)
        {
            if (selected)
            {
                if (UISearchListComponent.this.rowSelectedColor != null)
                {
                    return UISearchListComponent.this.rowSelectedColor;
                }
                if (UISearchListComponent.this.rowColor != null)
                {
                    return UISearchListComponent.this.rowColor;
                }

                return 0x88000000 + McLib.primaryColor.get();
            }

            if (hover && UISearchListComponent.this.rowHoverColor != null)
            {
                return UISearchListComponent.this.rowHoverColor;
            }

            return UISearchListComponent.this.rowColor;
        }

        private int resolveTextColor(boolean hover, boolean selected)
        {
            Integer color = null;

            if (selected && UISearchListComponent.this.textSelectedColor != null)
            {
                color = UISearchListComponent.this.textSelectedColor;
            }
            else if (hover && UISearchListComponent.this.textHoverColor != null)
            {
                color = UISearchListComponent.this.textHoverColor;
            }
            else if (UISearchListComponent.this.textColor != null)
            {
                color = UISearchListComponent.this.textColor;
            }

            if (color == null)
            {
                color = hover ? 0xfffff0 : 0xffffff;
            }

            return color;
        }
    }

    @Environment(EnvType.CLIENT)
    private class StyledScrollArea extends ScrollArea
    {
        StyledScrollArea(int scrollItemSize)
        {
            super(scrollItemSize);
        }

        @Override
        public void drawScrollbar()
        {
            Integer thumb = UISearchListComponent.this.scrollbarColor;
            Integer track = UISearchListComponent.this.scrollbarTrackColor;

            if (thumb == null && track == null)
            {
                super.drawScrollbar();
                return;
            }

            int side = this.direction.getSide(this);

            if (this.scrollSize <= side)
            {
                return;
            }

            int width = this.getScrollbarWidth();
            int bar = this.getScrollBar(side / 2);
            int x1;
            int y1;
            int x2;
            int y2;

            if (this.direction == ScrollDirection.VERTICAL)
            {
                x1 = this.opposite ? this.x : this.ex() - width;
                x2 = x1 + width;
                y1 = this.y + (int) ((float) this.scroll / (float) (this.scrollSize - this.h) * (float) (this.h - bar));
                y2 = y1 + bar;
            }
            else
            {
                y1 = this.opposite ? this.y : this.ey() - width;
                y2 = y1 + width;
                x1 = this.x + (int) ((float) this.scroll / (float) (this.scrollSize - this.w) * (float) (this.w - bar));
                x2 = x1 + bar;
            }

            if (track != null)
            {
                if (this.direction == ScrollDirection.VERTICAL)
                {
                    GuiDraw.drawRect(x1, this.y, x2, this.ey(), normalizeColor(track));
                }
                else
                {
                    GuiDraw.drawRect(this.x, y1, this.ex(), y2, normalizeColor(track));
                }
            }

            GuiDraw.drawRect(x1, y1, x2, y2,
                thumb != null ? normalizeColor(thumb) : 0xffa0a0a0);
        }
    }
}
