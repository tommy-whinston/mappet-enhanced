package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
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
import java.util.List;

/**
 * Tabs UI component.
 *
 * <p>This component is a parent container that displays its child components as
 * switchable pages. A horizontal bar of buttons is rendered along the top edge
 * (20 pixels tall), and only the page matching the currently selected tab is
 * visible below it. Every entry of {@link #tabs} becomes a tab button; when
 * there are more child components than titles, the remaining tabs receive
 * fallback labels {@code "Tab N"}. When there are more titles than child
 * components, the extra buttons are still displayed but reveal no page.</p>
 *
 * <p>Pages are ordinary child components of this parent, so they are stored in
 * the inherited {@code "Components"} NBT list and can be any UI component
 * (usually a layout created through {@code ui.tabs(...).layout()} or
 * {@code ui.tabs(...).column(...)}). The selected index is clamped to the
 * available tabs whenever the component is created or a property is applied.
 * When the component has an ID, switching tabs writes the active tab title
 * under {@code id} and its zero-based index under {@code id + ".index"} into
 * the UI context data and notifies the handler script.</p>
 *
 * <p>In scripts this component is created through the {@code ui.tabs(...)}
 * builder method on an {@link IMappetUIBuilder}, which returns a child builder
 * whose current component is this tabs component. Pages are added to that
 * builder, and {@code end()} returns to the parent builder. The method
 * {@link #selected(int)} chooses the initially active page.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var tabs = ui.tabs("General", "Advanced");
 *     var rootTabs = tabs.getCurrent();
 *
 *     rootTabs.id("settings").rxy(0.5, 0.5).wh(320, 220).anchor(0.5);
 *     rootTabs.selected(0);
 *
 *     var general = tabs.layout();
 *     general.getCurrent().rwh(1, 1);
 *     general.label("Player name").xy(10, 10).w(120).h(10);
 *     general.textbox("Steve", 32).id("name").xy(10, 22).wh(300, 20);
 *     general.end();
 *
 *     var advanced = tabs.column(6, 10);
 *     advanced.getCurrent().rwh(1, 1);
 *     advanced.toggle("Enable PvP", true).id("pvp").h(14);
 *     advanced.textbox("Welcome message", 32).id("motd").h(20);
 *     advanced.end();
 *
 *     tabs.end();
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var uiContext = c.getSubject().getUIContext();
 *     var data = uiContext.getData();
 *
 *     if (uiContext.getLast() === "settings")
 *     {
 *         c.send("Opened tab: " + data.getString("settings") + " (#" + data.getInt("settings.index") + ")");
 *     }
 * }
 * }</pre>
 */
public class UITabsComponent extends UIParentComponent
{
    private static final int TAB_HEIGHT = 20;
    private static final int ACTIVE_TAB_COLOR = 0xaa3fa34d;
    private static final int INACTIVE_TAB_COLOR = 0x555555;

    /**
     * Tab titles in display order. The list is live and can be inspected
     * through {@link #getTabs()}.
     */
    public List<String> tabs = new ArrayList<String>();

    /**
     * Zero-based index of the active tab. The value is clamped to the
     * available tabs when the component is created or updated on the client.
     */
    public int selected = 0;

    /**
     * Replace the tab titles of this component with the given titles and mark
     * the {@code "Tabs"} property as changed.
     *
     * <p>The number of tab buttons is the larger of the number of titles and
     * the number of child pages. If there are fewer titles than pages, the
     * missing tabs fall back to {@code "Tab 1"}, {@code "Tab 2"} and so on.
     * Passing {@code null} or no titles clears the title list. The titles are
     * copied into {@link #tabs}, so later changes to the passed array do not
     * affect this component. The selected index is preserved until it is
     * clamped during client creation or property application.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *     var rootTabs = tabs.getCurrent();
     *
     *     rootTabs.tabs("Profile", "Settings");
     *     rootTabs.id("settings").rxy(0.5, 0.5).wh(320, 220).anchor(0.5);
     *
     *     var profile = tabs.layout();
     *     profile.getCurrent().rwh(1, 1);
     *     profile.label("Profile page").xy(10, 10).w(200).h(10);
     *     profile.end();
     *
     *     var settings = tabs.column(6, 10);
     *     settings.getCurrent().rwh(1, 1);
     *     settings.toggle("Enable PvP", true).id("pvp").h(14);
     *     settings.end();
     *
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param titles tab titles in display order; {@code null} entries fall back to default labels
     * @return this component for chaining
     */
    public UITabsComponent tabs(String... titles)
    {
        this.change("Tabs");

        this.tabs.clear();

        if (titles != null)
        {
            this.tabs.addAll(Arrays.asList(titles));
        }

        return this;
    }

    /**
     * Replace the tab titles of this component with the given list and mark
     * the {@code "Tabs"} property as changed.
     *
     * <p>The passed list is copied before replacing the current titles, so it
     * is safe to pass the live list returned by {@link #getTabs()}. Passing
     * {@code null} clears the title list. As with
     * {@link #tabs(String...)}, missing titles for additional child pages are
     * generated automatically as {@code "Tab N"} and the selected index is
     * clamped when applied on the client.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *     var rootTabs = tabs.getCurrent();
     *     var titles = ["Profile", "Settings"];
     *
     *     rootTabs.tabs(titles);
     *     rootTabs.id("settings").rxy(0.5, 0.5).wh(320, 220).anchor(0.5);
     *
     *     var profile = tabs.layout();
     *     profile.getCurrent().rwh(1, 1);
     *     profile.label("Profile page").xy(10, 10).w(200).h(10);
     *     profile.end();
     *
     *     var settings = tabs.column(6, 10);
     *     settings.getCurrent().rwh(1, 1);
     *     settings.toggle("Enable PvP", true).id("pvp").h(14);
     *     settings.end();
     *
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param titles list of tab titles in display order, or {@code null} to clear
     * @return this component for chaining
     */
    public UITabsComponent tabs(List<String> titles)
    {
        List<String> copy = titles == null ? new ArrayList<String>() : new ArrayList<String>(titles);

        this.change("Tabs");

        this.tabs.clear();
        this.tabs.addAll(copy);

        return this;
    }

    /**
     * Get the live list of tab titles displayed by this component.
     *
     * <p>Modifying the returned list directly affects which titles are
     * serialized and rendered after the next UI update, but it does not mark
     * the {@code "Tabs"} property as changed. Use {@link #tabs(String...)} or
     * {@link #tabs(List)} when changing titles from a script so that an
     * already opened UI is updated as well.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *     var rootTabs = tabs.getCurrent();
     *
     *     c.send("Tab titles: " + rootTabs.getTabs());
     *     rootTabs.id("settings").rxy(0.5, 0.5).wh(320, 220).anchor(0.5);
     *
     *     var general = tabs.layout();
     *     general.getCurrent().rwh(1, 1);
     *     general.label("General page").xy(10, 10).w(200).h(10);
     *     general.end();
     *
     *     var advanced = tabs.column(6, 10);
     *     advanced.getCurrent().rwh(1, 1);
     *     advanced.toggle("Enable PvP", true).id("pvp").h(14);
     *     advanced.end();
     *
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return the mutable internal list of tab titles
     */
    public List<String> getTabs()
    {
        return this.tabs;
    }

    /**
     * Set the zero-based index of the active tab and mark the {@code "Selected"}
     * property as changed.
     *
     * <p>The index is not validated inside this setter, which allows titles
     * and pages to be added in any order. It is clamped to the range between
     * {@code 0} and the number of available tabs (the larger of the title
     * count and the child count) minus one whenever the component is created
     * or the property is applied on the client. A UI opened with this value
     * shows the corresponding page and highlights its tab button.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *     var rootTabs = tabs.getCurrent();
     *
     *     rootTabs.id("settings").rxy(0.5, 0.5).wh(320, 220).anchor(0.5);
     *     rootTabs.selected(1);
     *
     *     var general = tabs.layout();
     *     general.getCurrent().rwh(1, 1);
     *     general.label("General page").xy(10, 10).w(200).h(10);
     *     general.end();
     *
     *     var advanced = tabs.column(6, 10);
     *     advanced.getCurrent().rwh(1, 1);
     *     advanced.toggle("Enable PvP", true).id("pvp").h(14);
     *     advanced.end();
     *
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param selected zero-based index of the tab to activate
     * @return this component for chaining
     */
    public UITabsComponent selected(int selected)
    {
        this.change("Selected");

        this.selected = selected;

        return this;
    }

    /**
     * Create the client-side tabs container for this component using the given
     * Minecraft client and UI context.
     *
     * <p>The returned element is a {@link UITabsElement} containing two child
     * containers: a 20 pixel tall tab bar at the top and a page container that
     * fills the remaining area below it. Both containers are positioned with
     * flex layouts relative to the root area supplied by
     * {@link #apply(GuiElement, UIContext)}.</p>
     *
     * <p>The tab bar receives one {@link GuiButtonElement} per tab. Button
     * labels use {@link #tabs}, or fall back to {@code "Tab N"} when there are
     * more child pages than titles. Each button is positioned as an equal
     * share of the bar width, styled green ({@code 0xaa3fa34d}) when active
     * and dark gray ({@code 0x555555}) otherwise. Clicking a button selects
     * that tab, updates page visibility, writes the active tab title and index
     * to the UI context data when the component has an ID, and marks it
     * dirty.</p>
     *
     * <p>Every child component is created recursively as a page, attached to
     * the page container with {@code created.flex().relative(content)} and
     * added to it. The page whose index equals the clamped
     * {@link #selected} is visible, unless the corresponding child component
     * itself has {@link #visible} set to {@code false}; all other pages are
     * hidden. Finally, the root element is passed through
     * {@link #apply(GuiElement, UIContext)} to apply position, size, margins,
     * tooltip, visibility, enabled state and registration under this
     * component's ID.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *     var rootTabs = tabs.getCurrent();
     *
     *     rootTabs.id("settings").rxy(0.5, 0.5).wh(320, 220).anchor(0.5);
     *     rootTabs.selected(0);
     *
     *     var general = tabs.layout();
     *     general.getCurrent().rwh(1, 1);
     *     general.label("Player name").xy(10, 10).w(120).h(10);
     *     general.textbox("Steve", 32).id("name").xy(10, 22).wh(300, 20);
     *     general.end();
     *
     *     var advanced = tabs.column(6, 10);
     *     advanced.getCurrent().rwh(1, 1);
     *     advanced.toggle("Enable PvP", true).id("pvp").h(14);
     *     advanced.textbox("Welcome message", 32).id("motd").h(20);
     *     advanced.end();
     *
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance used to construct GUI elements
     * @param context UI context used to register elements and store tab selections
     * @return the root tabs GUI element configured and applied for this component
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        UITabsElement root = new UITabsElement(mc);

        for (UIComponent component : this.getChildComponents())
        {
            GuiElement created = (GuiElement) component.create(mc, context);

            created.flex().relative(root.content);
            root.content.add(created);
            root.pages.add(created);
        }

        this.rebuildTabs(root, context);

        return this.apply(root, context);
    }

    /**
     * Apply a changed property received from the server or handler script to
     * the client-side tabs element.
     *
     * <p>For the {@code "Tabs"} key the tab bar is rebuilt from the current
     * {@link #tabs} list and child pages, the selected index is clamped and
     * the tab view is refreshed. For the {@code "Selected"} key the stored
     * index is clamped, the matching page visibility and button highlight are
     * updated. In both cases the UI layout is resized if the element is
     * already attached to a screen. All other keys are handled by the base
     * component implementation.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *     var rootTabs = tabs.getCurrent();
     *
     *     rootTabs.id("settings").rxy(0.5, 0.5).wh(320, 220).anchor(0.5);
     *
     *     var general = tabs.layout();
     *     general.getCurrent().rwh(1, 1);
     *     general.textbox("Steve", 32).id("name").h(20);
     *     general.end();
     *
     *     var advanced = tabs.column(6, 10);
     *     advanced.getCurrent().rwh(1, 1);
     *     advanced.toggle("Enable PvP", true).id("pvp").h(14);
     *     advanced.end();
     *
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getSubject().getUIContext();
     *
     *     if (uiContext.getLast() === "pvp")
     *     {
     *         // The client applies "Selected" and switches to the Advanced page
     *         uiContext.get("settings").selected(1);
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

        if (!(element instanceof UITabsElement))
        {
            return;
        }

        UITabsElement tabs = (UITabsElement) element;

        if (key.equals("Tabs"))
        {
            this.rebuildTabs(tabs, context);
            this.resizeElement(tabs);
        }
        else if (key.equals("Selected"))
        {
            this.updateTabsView(tabs);
            this.resizeElement(tabs);
        }
    }

    /**
     * Write the currently active tab title and index into the given NBT
     * compound when this component has an ID.
     *
     * <p>After populating the base component data, the active title is stored
     * as a string under {@code id} and the zero-based index is stored as an
     * integer under {@code id + ".index"}. The index is clamped to the
     * available tabs before writing. When no tabs or pages exist, an empty
     * string and index {@code 0} are written. When there are more pages than
     * titles, the generated fallback title ({@code "Tab N"}) is written.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *     var rootTabs = tabs.getCurrent();
     *
     *     rootTabs.id("settings").rxy(0.5, 0.5).wh(320, 220).anchor(0.5);
     *     rootTabs.selected(1);
     *
     *     var general = tabs.layout();
     *     general.getCurrent().rwh(1, 1);
     *     general.label("General page").xy(10, 10).w(200).h(10);
     *     general.end();
     *
     *     var advanced = tabs.column(6, 10);
     *     advanced.getCurrent().rwh(1, 1);
     *     advanced.toggle("Enable PvP", true).id("pvp").h(14);
     *     advanced.end();
     *
     *     var tag = mappet.createCompound();
     *
     *     rootTabs.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     *
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with this component's active tab data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            int count = this.getTabCount();
            int index = this.clampSelected(this.selected, count);

            tag.putString(this.id, this.getTabTitle(index, count));
            tag.putInt(this.id + ".index", index);
        }
    }

    /**
     * Serialize this tabs component, its child pages, tab titles and selected
     * index into the given NBT compound.
     *
     * <p>In addition to the base component properties and the inherited
     * {@code "Components"} list of child pages, this method writes the
     * {@code "Tabs"} key as an {@link NbtList} of {@link NbtString} entries
     * and the {@code "Selected"} key as an integer.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *     var rootTabs = tabs.getCurrent();
     *
     *     rootTabs.id("settings").rxy(0.5, 0.5).wh(320, 220).anchor(0.5);
     *     rootTabs.selected(1);
     *
     *     var general = tabs.layout();
     *     general.getCurrent().rwh(1, 1);
     *     general.label("General page").xy(10, 10).w(200).h(10);
     *     general.end();
     *
     *     var advanced = tabs.column(6, 10);
     *     advanced.getCurrent().rwh(1, 1);
     *     advanced.toggle("Enable PvP", true).id("pvp").h(14);
     *     advanced.end();
     *
     *     var tag = mappet.createCompound();
     *
     *     rootTabs.serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
     *
     *     tabs.end();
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

        for (String title : this.tabs)
        {
            list.add(NbtString.of(title == null ? "" : title));
        }

        tag.put("Tabs", list);
        tag.putInt("Selected", this.selected);
    }

    /**
     * Deserialize this tabs component, its child pages, tab titles and
     * selected index from the given NBT compound.
     *
     * <p>Base properties and child components are restored first. When the
     * {@code "Tabs"} key is present, the current title list is replaced with
     * the strings from that list. When the {@code "Selected"} key is present,
     * the active index is restored as an integer. Missing keys leave the
     * corresponding fields unchanged, which allows partial updates from the
     * server. The selected index is clamped later when the component is
     * created or the property is applied on the client.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *     var rootTabs = tabs.getCurrent();
     *
     *     rootTabs.id("settings").rxy(0.5, 0.5).wh(320, 220).anchor(0.5);
     *
     *     var general = tabs.layout();
     *     general.getCurrent().rwh(1, 1);
     *     general.textbox("Steve", 32).id("name").h(20);
     *     general.end();
     *
     *     var advanced = tabs.column(6, 10);
     *     advanced.getCurrent().rwh(1, 1);
     *     advanced.toggle("Enable PvP", true).id("pvp").h(14);
     *     advanced.end();
     *
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("Selected", 1);
     *     rootTabs.deserializeNBT(tag.getNbtCompound());
     *
     *     tabs.end();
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

        if (tag.contains("Tabs"))
        {
            this.tabs.clear();

            NbtList list = tag.getList("Tabs", Constants.NBT.TAG_STRING);

            for (int i = 0, c = list.size(); i < c; i++)
            {
                this.tabs.add(list.getString(i));
            }
        }

        if (tag.contains("Selected"))
        {
            this.selected = tag.getInt("Selected");
        }
    }

    /**
     * Get the total number of tabs, which is the larger of the title count and
     * the child page count.
     *
     * @return number of tab buttons to display
     */
    private int getTabCount()
    {
        return Math.max(this.tabs.size(), this.children.size());
    }

    /**
     * Clamp the given selected index to the valid range for the given tab
     * count, returning {@code 0} when there are no tabs.
     *
     * @param value selected index to clamp
     * @param count total number of tabs
     * @return valid zero-based tab index
     */
    private int clampSelected(int value, int count)
    {
        if (count <= 0)
        {
            return 0;
        }

        return Math.max(0, Math.min(value, count - 1));
    }

    /**
     * Get the display and data title for a tab index, falling back to
     * {@code "Tab N"} for pages without an explicit title.
     *
     * @param index zero-based tab index
     * @param count total number of tabs
     * @return non-null title for the tab, or an empty string when out of range
     */
    private String getTabTitle(int index, int count)
    {
        if (index < 0 || index >= count)
        {
            return "";
        }

        if (index < this.tabs.size())
        {
            String title = this.tabs.get(index);

            if (title != null)
            {
                return title;
            }
        }

        return "Tab " + (index + 1);
    }

    /**
     * Rebuild the tab bar buttons for the current titles and child pages,
     * update the active tab view and keep all buttons relative to the bar.
     *
     * @param element tabs element whose bar should be rebuilt
     * @param context UI context passed to click handlers for tab selection
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void rebuildTabs(UITabsElement element, UIContext context)
    {
        element.bar.removeAll();
        element.buttons.clear();

        int count = this.getTabCount();

        for (int i = 0; i < count; i++)
        {
            final int index = i;
            String title = this.getTabTitle(i, count);
            GuiButtonElement button = new GuiButtonElement(element.client, IKey.str(TextUtils.processColoredText(title)), b ->
            {
                this.selectTab(element, index, context);
            });

            button.background(true);
            button.flex().relative(element.bar).x((float) i / count).y(0).w(1F / count).h(1F);

            element.bar.add(button);
            element.buttons.add(button);
        }

        this.updateTabsView(element);
    }

    /**
     * Clamp the selected index and synchronize page visibility and button
     * highlight colors with it.
     *
     * @param element tabs element to update
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void updateTabsView(UITabsElement element)
    {
        int count = this.getTabCount();
        int safe = this.clampSelected(this.selected, count);

        this.selected = safe;
        element.selected = safe;

        for (int i = 0; i < element.pages.size(); i++)
        {
            boolean childVisible = i < this.children.size() && this.children.get(i).visible;

            element.pages.get(i).setVisible(i == safe && childVisible);
        }

        for (int i = 0; i < element.buttons.size(); i++)
        {
            GuiButtonElement button = element.buttons.get(i);

            button.background(true);
            button.color(i == safe ? ACTIVE_TAB_COLOR : INACTIVE_TAB_COLOR);
        }
    }

    /**
     * Handle a tab button click by selecting the tab, refreshing the view,
     * resizing the layout and sending the new selection to the handler.
     *
     * @param element tabs element that was clicked
     * @param index index of the clicked tab
     * @param context UI context used to store data and mark the component dirty
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void selectTab(UITabsElement element, int index, UIContext context)
    {
        this.selected = index;

        this.updateTabsView(element);
        this.resizeElement(element);

        if (!this.id.isEmpty())
        {
            context.data.putString(this.id, this.getTabTitle(this.selected, this.getTabCount()));
            context.data.putInt(this.id + ".index", this.selected);
            context.dirty(this.id, this.updateDelay);
        }
    }

    /**
     * Resize the whole screen when the tabs element is attached to one, or
     * resize only the element otherwise.
     *
     * @param element tabs element to resize
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void resizeElement(GuiElement element)
    {
        if (element.getRoot() != null)
        {
            element.getRoot().resize();
        }
        else
        {
            element.resize();
        }
    }

    /**
     * Client-side tabs GUI element holding the tab bar buttons, the page
     * container and their flex layout relative to the root area.
     */
    @Environment(EnvType.CLIENT)
    private static class UITabsElement extends GuiElement
    {
        private final MinecraftClient client;
        private final GuiElement bar;
        private final GuiElement content;
        private final List<GuiButtonElement> buttons = new ArrayList<GuiButtonElement>();
        private final List<GuiElement> pages = new ArrayList<GuiElement>();
        private int selected;

        private UITabsElement(MinecraftClient mc)
        {
            super(mc);

            this.client = mc;
            this.bar = new GuiElement(mc);
            this.content = new GuiElement(mc);

            this.bar.flex().relative(this).x(0).y(0).w(1F).h(TAB_HEIGHT);
            this.content.flex().relative(this).x(0).y(TAB_HEIGHT).w(1F).h(1F, -TAB_HEIGHT);

            this.add(this.bar);
            this.add(this.content);
        }
    }
}
