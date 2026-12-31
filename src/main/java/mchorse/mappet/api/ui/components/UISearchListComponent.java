package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiStringSearchListElement;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.ColorUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
        this.change("Values");

        this.values.clear();
        this.values.addAll(Arrays.asList(values));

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
        this.change("Values");

        this.values.clear();
        this.values.addAll(values);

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
        GuiStringSearchListElement element = new GuiStringSearchListElement(mc, (list) ->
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
     * Serialize this component's state, including its values, selected index
     * and search field label, into the given NBT compound.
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
    }

    /**
     * Replace this component's values, selected index and search field label
     * from the given NBT compound when those fields are present.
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
    }
}
