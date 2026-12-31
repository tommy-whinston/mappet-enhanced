package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.list.GuiStringListElement;
import mchorse.mclib.utils.ColorUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import mchorse.mappet.compat.Constants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * String list UI component.
 *
 * <p>This component allows users to pick a string out of a list of strings
 * that you provided.</p>
 *
 * <p>The value that gets written to UI context's data (if ID is present) is
 * the selected string that picked in the list.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#stringList(List)} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var s = c.getSubject();
 *        var ui = mappet.createUI(c, "handler").background();
 *        var strings = ui.stringList(["Apple", "Orange", "Pineapple", "Avocado"]).id("strings").tooltip("Pick a fruit...");
 *        var label = ui.label("...").id("fruit").visible(false);
 *
 *        strings.background(0x88000000).rxy(0.5, 0.5).wh(100, 240).anchor(0.5);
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
 *        if (uiContext.getLast() === "strings")
 *        {
 *            uiContext.get("fruit").label(data.getString("strings")).visible(true);
 *        }
 *    }
 * }</pre>
 */
public class UIStringListComponent extends UIComponent
{
    public List<String> values = new ArrayList<String>();
    public Integer selected;
    public Integer background;

    /**
     * Replace values within this string list.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Replace values in strings
     *    uiContext.get("strings").values("Tomato", "Cucumber", "Pepper", "Cabbage");
     * }</pre>
     */
    public UIStringListComponent values(String... values)
    {
        this.change("Values");

        this.values.clear();
        this.values.addAll(Arrays.asList(values));

        return this;
    }

    /**
     * Replace values within this string list.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    var vegetables = ["Tomato", "Cucumber", "Pepper", "Cabbage"];
     *
     *    // Replace values in strings
     *    uiContext.get("strings").values(vegetables);
     * }</pre>
     */
    public UIStringListComponent values(List<String> values)
    {
        this.change("Values");

        this.values.clear();
        this.values.addAll(values);

        return this;
    }

    /**
     * Replace values within this string list.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *    var vegetables = ["Tomato", "Cucumber", "Pepper", "Cabbage"];
     *
     *    // Replace values in strings
     *    uiContext.get("strings").setValues(vegetables);
     * }</pre>
     */
    public UIStringListComponent setValues(List<String> values)
    {
        return this.values(values);
    }

    /**
     * Returns values of this string list.
     *
     * <pre>{@code
     *    var values = uiContext.get("strings").getValues();
     *
     *    for (var i in values)
     *    {
     *        c.send(values[i]);
     *    }
     * }</pre>
     */
    public List<String> getValues()
    {
        return this.values;
    }

    /**
     * Set the currently selected element.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Set first string in the list to be selected
     *    uiContext.get("strings").selected(0);
     * }</pre>
     */
    public UIStringListComponent selected(int selected)
    {
        this.change("Selected");

        this.selected = selected;

        return this;
    }

    /**
     * Set component's solid color background.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Set half transparent black background
     *    uiContext.get("strings").background();
     * }</pre>
     */
    public UIStringListComponent background()
    {
        return this.background(ColorUtils.HALF_BLACK);
    }

    /**
     * Set component's solid color background.
     *
     * <pre>{@code
     *    // Assuming that uiContext is a IMappetUIContext
     *
     *    // Set half transparent toxic green background
     *    uiContext.get("strings").background(0x8800ff00);
     * }</pre>
     */
    public UIStringListComponent background(int background)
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

        GuiStringListElement list = (GuiStringListElement) element;

        if (key.equals("Values"))
        {
            list.clear();
            list.add(this.values);
        }
        else if (key.equals("Selected") && this.selected != null)
        {
            list.setIndex(this.selected);
        }
        else if (key.equals("Background") && this.background != null)
        {
            list.background(this.background);
        }
    }

    /**
     * Create the underlying client-side string list GUI element for the given Minecraft client and UI context. This is an internal client method called when the UI screen is built, and selection changes are written to the UI context data as the selected string plus its index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var list = ui.stringList(["Apple", "Orange", "Pineapple"]).id("fruit");
     *
     *     list.rxy(0.5, 0.5).wh(140, 120).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *     var data = uiContext.getData();
     *
     *     if (uiContext.getLast() === "fruit")
     *     {
     *         c.send("Picked: " + data.getString("fruit"));
     *     }
     * }
     * }</pre>
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiStringListElement element = new GuiStringListElement(mc, null);

        element.callback = (v) ->
        {
            if (!this.id.isEmpty())
            {
                context.data.putString(this.id, v.get(0));
                context.data.putInt(this.id + ".index", element.getIndex());
                context.dirty(this.id, this.updateDelay);
            }
        };

        element.add(this.values);

        if (this.selected != null)
        {
            element.setIndex(this.selected);
        }

        if (this.background != null)
        {
            element.background(this.background);
        }

        return this.apply(element, context);
    }

    /**
     * Write the currently selected string and its index into the given NBT compound under the component's ID ({@code id} and {@code id + ".index"}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createUI(c, "handler").stringList(["Apple", "Orange", "Pineapple"]);
     *     var tag = mappet.createCompound();
     *
     *     list.id("fruit");
     *     list.selected(1);
     *     list.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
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
     * Serialize this component's state, including its values, selected index and optional background color, into the given NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createUI(c, "handler").stringList(["Apple", "Orange"]);
     *     var tag = mappet.createCompound();
     *
     *     list.id("fruit");
     *     list.selected(0);
     *     list.background(0x88000000);
     *     list.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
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

        if (this.background != null)
        {
            tag.putInt("Background", this.background);
        }
    }

    /**
     * Replace this component's values, selected index and background color from the given NBT compound when those fields are present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createUI(c, "handler").stringList(["Apple", "Orange"]);
     *     var tag = mappet.createCompound();
     *     var values = tag.getOrCreateList("Values");
     *
     *     values.addString("Tomato");
     *     values.addString("Cucumber");
     *     tag.setInt("Selected", 1);
     *     tag.setInt("Background", 0x88000000);
     *
     *     list.id("vegetables");
     *     list.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded values: " + list.getValues());
     * }
     * }</pre>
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

        if (tag.contains("Background"))
        {
            this.background = tag.getInt("Background");
        }
    }
}
