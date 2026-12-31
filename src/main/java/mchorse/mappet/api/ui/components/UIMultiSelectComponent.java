package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.utils.ScrollDirection;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.TextUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Multi-select list UI component.
 *
 * <p>This component displays a vertically scrollable list of toggleable rows,
 * one for every value in {@link #values}. Players can check any number of rows
 * at the same time. The resulting {@link #selected} list is kept in the order
 * of {@link #values}, and values which are not present in {@link #values} are
 * ignored and never displayed.</p>
 *
 * <p>When this component has a non-empty ID, toggling a row writes an
 * {@link NbtList} of {@link NbtString} entries (the selected values in the
 * order of {@link #values}) under the component's ID into the UI context data,
 * and marks the component as dirty using its update delay. The same list is
 * populated by {@link #populateData(NbtCompound)} so the handler receives the
 * initial selection as well.</p>
 *
 * <p>This component can be created using the {@code ui.multiList(List)} builder
 * method (for example {@code ui.multiList(["PvP", "Quest", "Shop"])}).</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var tags = ui.multiList(["PvP", "Quest", "Shop", "Event"]).id("tags").selected("Quest");
 *
 *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *
 *     if (context.getLast() === "tags")
 *     {
 *         var list = context.getData().getList("tags");
 *         var values = [];
 *
 *         for (var i = 0; i < list.size(); i++)
 *         {
 *             values.push(list.getString(i));
 *         }
 *
 *         var data = context.getDataJS();
 *
 *         c.send("Selected: " + values.join(", "));
 *         c.send("From JS: " + data.tags.join(", "));
 *     }
 * }
 * }</pre>
 */
public class UIMultiSelectComponent extends UIComponent
{
    public List<String> values = new ArrayList<String>();
    public List<String> selected = new ArrayList<String>();

    /**
     * Replace the values displayed by this multi-select list.
     *
     * <p>Any currently selected values which are not present in the new list
     * are removed from {@link #selected}, while existing selected values keep
     * their checked state. The new selection is normalized to the order of the
     * new values list.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest"]).id("tags");
     *
     *     tags.values("PvP", "Quest", "Shop", "Event");
     *     tags.selected("Quest", "Shop");
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         var values = [];
     *
     *         for (var i = 0; i < list.size(); i++)
     *         {
     *             values.push(list.getString(i));
     *         }
     *
     *         c.send("Selected: " + values.join(", "));
     *     }
     * }
     * }</pre>
     *
     * @param values new values to display in the list
     * @return this component for chaining
     */
    public UIMultiSelectComponent values(String... values)
    {
        return this.values(values == null ? Collections.<String>emptyList() : Arrays.asList(values));
    }

    /**
     * Replace the values displayed by this multi-select list with the contents
     * of the given list.
     *
     * <p>Any currently selected values which are not present in the new list
     * are removed from {@link #selected}, while existing selected values keep
     * their checked state. The new selection is normalized to the order of the
     * new values list. {@code null} entries in the input are converted into
     * empty strings.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var options = ["PvP", "Quest", "Shop", "Event"];
     *     var tags = ui.multiList(["PvP", "Quest"]).id("tags").values(options).selected("Shop");
     *
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         var values = [];
     *
     *         for (var i = 0; i < list.size(); i++)
     *         {
     *             values.push(list.getString(i));
     *         }
     *
     *         var data = context.getDataJS();
     *
     *         c.send("Selected: " + values.join(", "));
     *         c.send("From JS: " + data.tags.join(", "));
     *     }
     * }
     * }</pre>
     *
     * @param values list of strings to display in the list
     * @return this component for chaining
     */
    public UIMultiSelectComponent values(List<String> values)
    {
        this.change("Values");

        List<String> previous = new ArrayList<String>(this.selected);

        this.values.clear();

        if (values != null)
        {
            for (String value : values)
            {
                this.values.add(value == null ? "" : value);
            }
        }

        this.normalizeSelected();

        if (!previous.equals(this.selected))
        {
            this.change("Selected");
        }

        return this;
    }

    /**
     * Get the list of values currently displayed by this multi-select list.
     *
     * <p>The returned list is the live internal list. Prefer
     * {@link #values(String...)} or {@link #values(List)} when modifying the
     * available options so the client UI is rebuilt as well.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest", "Shop"]).id("tags");
     *
     *     c.send("Available tags: " + tags.getValues().join(", "));
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         c.send("Selected count: " + list.size());
     *     }
     * }
     * }</pre>
     *
     * @return mutable list of strings displayed by this component
     */
    public List<String> getValues()
    {
        return this.values;
    }

    /**
     * Set the values that are marked as selected.
     *
     * <p>Only strings that are present in {@link #values} are actually stored
     * in {@link #selected}; unknown values are ignored, duplicates are removed,
     * and the resulting selection is ordered like {@link #values}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest", "Shop", "Event"]).id("tags");
     *
     *     tags.selected("PvP", "Shop");
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         var values = [];
     *
     *         for (var i = 0; i < list.size(); i++)
     *         {
     *             values.push(list.getString(i));
     *         }
     *
     *         c.send("Selected: " + values.join(", "));
     *     }
     * }
     * }</pre>
     *
     * @param values values to mark as selected
     * @return this component for chaining
     */
    public UIMultiSelectComponent selected(String... values)
    {
        return this.selected(values == null ? Collections.<String>emptyList() : Arrays.asList(values));
    }

    /**
     * Set the values that are marked as selected using the given list.
     *
     * <p>Only strings that are present in {@link #values} are actually stored
     * in {@link #selected}; unknown values are ignored, duplicates are removed,
     * and the resulting selection is ordered like {@link #values}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var defaults = ["PvP", "Shop"];
     *     var tags = ui.multiList(["PvP", "Quest", "Shop", "Event"]).id("tags").selected(defaults);
     *
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var data = context.getDataJS();
     *
     *         c.send("Selected: " + data.tags.join(", "));
     *     }
     * }
     * }</pre>
     *
     * @param values list of values to mark as selected
     * @return this component for chaining
     */
    public UIMultiSelectComponent selected(List<String> values)
    {
        this.change("Selected");

        this.selected.clear();

        if (values != null)
        {
            for (String value : values)
            {
                if (value != null)
                {
                    this.selected.add(value);
                }
            }
        }

        this.normalizeSelected();

        return this;
    }

    /**
     * Get the list of values currently marked as selected.
     *
     * <p>The returned list is the live internal list and only contains values
     * that are present in {@link #values}, ordered in the same way as
     * {@link #values}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest", "Shop"]).id("tags").selected("Quest", "Shop");
     *
     *     c.send("Preselected: " + tags.getSelected().join(", "));
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         var values = [];
     *
     *         for (var i = 0; i < list.size(); i++)
     *         {
     *             values.push(list.getString(i));
     *         }
     *
     *         c.send("Selected: " + values.join(", "));
     *     }
     * }
     * }</pre>
     *
     * @return mutable list of currently selected values
     */
    public List<String> getSelected()
    {
        return this.selected;
    }

    /**
     * Create the underlying client-side GUI element for the given Minecraft
     * client and UI context.
     *
     * <p>The element is a vertically scrollable
     * {@link mchorse.mclib.client.gui.framework.elements.GuiScrollElement}
     * containing one {@link GuiToggleElement} row per value in {@link #values}.
     * Each row has a fixed height of 18 pixels, stretches to the full width of
     * the list and uses {@code IKey.str(TextUtils.processColoredText(value))}
     * as its label. Its initial toggled state is taken from {@link #selected}.</p>
     *
     * <p>Whenever a row is toggled, {@link #selected} is rebuilt in the order
     * of {@link #values}. When the component has a non-empty ID, an
     * {@link NbtList} of {@link NbtString} entries with the selected values is
     * written under the component's ID into {@code context.data} and the
     * component is marked dirty with its update delay.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest", "Shop"]).id("tags").selected("PvP");
     *
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         var values = [];
     *
     *         for (var i = 0; i < list.size(); i++)
     *         {
     *             values.push(list.getString(i));
     *         }
     *
     *         c.send("Selected: " + values.join(", "));
     *     }
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to register the element and receive the selected values
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiMultiSelectList list = new GuiMultiSelectList(mc);

        list.rebuild(context);

        return this.apply(list, context);
    }

    /**
     * Apply a changed property to the underlying client-side multi-select
     * list element.
     *
     * <p>When {@code "Values"} changes, the toggle rows are rebuilt from the
     * current {@link #values} and {@link #selected} lists. When
     * {@code "Selected"} changes, the existing toggle rows are updated in
     * place to reflect the current selection. All other properties are
     * delegated to the base component implementation.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest"]).id("tags");
     *
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         // The client applies the changed "Values" and "Selected" properties
     *         context.get("tags").values("PvP", "Quest", "Shop").selected("Quest");
     *
     *         var list = context.getData().getList("tags");
     *         var values = [];
     *
     *         for (var i = 0; i < list.size(); i++)
     *         {
     *             values.push(list.getString(i));
     *         }
     *
     *         c.send("Selected: " + values.join(", "));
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

        if (!(element instanceof GuiMultiSelectList list))
        {
            return;
        }

        if (key.equals("Values"))
        {
            list.rebuild(context);
            list.resize();
        }
        else if (key.equals("Selected"))
        {
            list.updateToggles();
        }
    }

    /**
     * Populate the given NBT compound with this component's current data.
     *
     * <p>After populating the base component data, when the component has a
     * non-empty ID, an {@link NbtList} of {@link NbtString} entries is written
     * under the component's ID. The list contains the selected values in the
     * order of {@link #values}, and only values that are actually present in
     * {@link #values} are included.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest", "Shop"]).id("tags").selected("PvP", "Shop");
     *     var tag = mappet.createCompound();
     *
     *     tags.populateData(tag.getNbtCompound());
     *     c.send("Initial data: " + tag.stringify());
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         c.send("Selected count: " + list.size() + ", first: " + list.getString(0));
     *     }
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with the selected values
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.put(this.id, this.createSelectedList());
        }
    }

    /**
     * Serialize this multi-select component's state into the given NBT
     * compound.
     *
     * <p>In addition to the base component properties, the {@code "Values"}
     * key receives an {@link NbtList} of {@link NbtString} entries containing
     * all values in order, and the {@code "Selected"} key receives an
     * {@link NbtList} of {@link NbtString} entries containing the selected
     * values which are present in {@link #values}, ordered like
     * {@link #values}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest", "Shop"]).id("tags").selected("Quest", "Shop");
     *     var tag = mappet.createCompound();
     *
     *     tags.serializeNBT(tag.getNbtCompound());
     *     c.send("Serialized: " + tag.stringify());
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var data = context.getDataJS();
     *
     *         c.send("Selected: " + data.tags.join(", "));
     *     }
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

        NbtList valuesList = new NbtList();

        for (String value : this.values)
        {
            valuesList.add(NbtString.of(value == null ? "" : value));
        }

        tag.put("Values", valuesList);

        NbtList selectedList = new NbtList();

        for (String value : this.collectSelected())
        {
            selectedList.add(NbtString.of(value));
        }

        tag.put("Selected", selectedList);
    }

    /**
     * Deserialize this multi-select component's state from the given NBT
     * compound.
     *
     * <p>Base component properties are restored first. When the compound
     * contains {@code "Values"}, the current values list is replaced with the
     * strings from that list. When it contains {@code "Selected"}, the current
     * selection is replaced with the strings from that list. After reading the
     * present keys, the selection is normalized against the current values so
     * that unknown values are dropped and the order matches {@link #values}.
     * Missing keys leave the corresponding field unchanged, which allows
     * partial UI updates from the server.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tags = ui.multiList(["PvP", "Quest"]).id("tags");
     *     var tag = mappet.createCompound();
     *     var values = tag.getOrCreateList("Values");
     *     var selected = tag.getOrCreateList("Selected");
     *
     *     values.addString("PvP");
     *     values.addString("Quest");
     *     values.addString("Shop");
     *     selected.addString("Quest");
     *     selected.addString("Shop");
     *
     *     tags.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded values: " + tags.getValues().join(", "));
     *     tags.rxy(0.5, 0.5).wh(160, 140).anchor(0.5);
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var context = c.getSubject().getUIContext();
     *
     *     if (context.getLast() === "tags")
     *     {
     *         var list = context.getData().getList("tags");
     *         var values = [];
     *
     *         for (var i = 0; i < list.size(); i++)
     *         {
     *             values.push(list.getString(i));
     *         }
     *
     *         c.send("Selected: " + values.join(", "));
     *     }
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

        if (tag.contains("Values"))
        {
            this.values.clear();

            NbtList list = tag.getList("Values", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                String value = list.getString(i);

                this.values.add(value == null ? "" : value);
            }
        }

        if (tag.contains("Selected"))
        {
            this.selected.clear();

            NbtList list = tag.getList("Selected", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                String value = list.getString(i);

                if (value != null)
                {
                    this.selected.add(value);
                }
            }
        }

        this.normalizeSelected();
    }

    /**
     * Collect selected values which are present in {@link #values}, without
     * duplicates, in the order of {@link #values}.
     *
     * @return ordered list of effective selected values
     */
    @DiscardMethod
    private List<String> collectSelected()
    {
        List<String> result = new ArrayList<String>();

        for (String value : this.values)
        {
            if (this.selected.contains(value) && !result.contains(value))
            {
                result.add(value);
            }
        }

        return result;
    }

    /**
     * Remove unknown values and duplicates from {@link #selected} and reorder
     * it to match {@link #values}.
     */
    @DiscardMethod
    private void normalizeSelected()
    {
        List<String> normalized = this.collectSelected();

        this.selected.clear();
        this.selected.addAll(normalized);
    }

    /**
     * Build a new NBT list containing the currently selected values in the
     * order of {@link #values}.
     *
     * @return NBT list of selected value strings
     */
    @DiscardMethod
    private NbtList createSelectedList()
    {
        NbtList list = new NbtList();

        for (String value : this.collectSelected())
        {
            list.add(NbtString.of(value));
        }

        return list;
    }

    /**
     * Rebuild {@link #selected} from the toggled states of the given rows.
     *
     * @param toggles toggle rows corresponding to {@link #values}
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void updateSelection(List<GuiToggleElement> toggles)
    {
        List<String> result = new ArrayList<String>();
        int count = Math.min(this.values.size(), toggles.size());

        for (int i = 0; i < count; i++)
        {
            String value = this.values.get(i);

            if (toggles.get(i).isToggled() && !result.contains(value))
            {
                result.add(value);
            }
        }

        this.selected.clear();
        this.selected.addAll(result);
    }

    /**
     * Write the current selection into the UI context data under this
     * component's ID and mark the component as dirty. Does nothing when the
     * component has no ID.
     *
     * @param context UI context to write data into
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void writeData(UIContext context)
    {
        if (this.id.isEmpty())
        {
            return;
        }

        context.data.put(this.id, this.createSelectedList());
        context.dirty(this.id, this.updateDelay);
    }

    /**
     * Scrollable vertical list of toggle rows used by this component on the
     * client. Keeps direct references to the created toggle elements so their
     * state can be updated without rebuilding when only {@code "Selected"}
     * changes.
     */
    @Environment(EnvType.CLIENT)
    private class GuiMultiSelectList extends GuiScrollElement
    {
        public final List<GuiToggleElement> toggles = new ArrayList<GuiToggleElement>();

        public GuiMultiSelectList(MinecraftClient mc)
        {
            super(mc, ScrollDirection.VERTICAL);

            this.flex().column(2).vertical().stretch().scroll().padding(4);
        }

        /**
         * Rebuild all toggle rows from {@link UIMultiSelectComponent#values}
         * and {@link UIMultiSelectComponent#selected}.
         *
         * @param context UI context passed to toggle callbacks
         */
        @DiscardMethod
        public void rebuild(UIContext context)
        {
            this.removeAll();
            this.toggles.clear();

            for (final String value : UIMultiSelectComponent.this.values)
            {
                GuiToggleElement toggle = new GuiToggleElement(
                    this.mc,
                    IKey.str(TextUtils.processColoredText(value)),
                    UIMultiSelectComponent.this.selected.contains(value),
                    button ->
                    {
                        UIMultiSelectComponent.this.updateSelection(this.toggles);
                        UIMultiSelectComponent.this.writeData(context);
                    }
                );

                toggle.flex().h(18);

                this.toggles.add(toggle);
                this.add(toggle);
            }
        }

        /**
         * Update the toggled state of existing rows from
         * {@link UIMultiSelectComponent#selected}.
         */
        @DiscardMethod
        public void updateToggles()
        {
            int count = Math.min(this.toggles.size(), UIMultiSelectComponent.this.values.size());

            for (int i = 0; i < count; i++)
            {
                this.toggles.get(i).toggled(UIMultiSelectComponent.this.selected.contains(UIMultiSelectComponent.this.values.get(i)));
            }
        }
    }
}
