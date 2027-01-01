package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mappet.compat.Constants;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.ColorUtils;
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
import java.util.function.Consumer;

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

    /** Optional normal background color (RGB hex) for unselected tabs. */
    public Integer tabBackground;

    /** Optional hover background color (RGB hex) for tabs under the cursor. */
    public Integer hoverTabBackground;

    /** Optional background color (RGB hex) for the selected tab. */
    public Integer selectedTabBackground;

    /** Optional normal text color (RGB hex) for unselected tabs. */
    public Integer tabTextColor;

    /** Optional hover text color (RGB hex) for tabs under the cursor. */
    public Integer hoverTabTextColor;

    /** Optional text color (RGB hex) for the selected tab. */
    public Integer selectedTabTextColor;

    /** Optional icon IDs per tab index. Empty or missing entries draw no icon. */
    public List<String> tabIcons = new ArrayList<String>();

    /** Optional normal color (RGB hex) for tab icons. */
    public Integer tabIconColor;

    /** Optional hover color (RGB hex) for tab icons. */
    public Integer hoverTabIconColor;

    /** Optional color (RGB hex) for the selected tab icon. */
    public Integer selectedTabIconColor;

    /** Size in pixels of tab icons. */
    public int tabIconSize = 12;

    /** Height in pixels of the tab bar. */
    public int tabHeight = TAB_HEIGHT;

    /** Optional background color (RGB hex) behind the tab content pages. */
    public Integer contentBackground;

    /** Optional border color (RGB hex) around the whole tabs element. */
    public Integer borderColor;

    /** Border thickness in pixels. */
    public int borderThickness = 1;

    /** Corner radius in pixels applied to tab buttons and the tab content area, {@code 0} draws sharp corners. */
    public int radius = 0;

    /** Horizontal alignment of tab icons and labels: {@code left}, {@code center} or {@code right}. */
    public String tabAlign = "center";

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
     * Set normal, hover and selected background colors of tab buttons as RGB
     * hex integers. When hover color is not set, McLib's darkening effect is
     * applied on hover; when selected color is not set, the default green is
     * used.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *
     *     tabs.getCurrent().tabColors(0x2a2f3a, 0x3a4150, 0x3fa34d);
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param normal normal background color for unselected tabs
     * @param hover hover background color for hovered tabs
     * @param selected background color for the active tab
     * @return this component for chaining
     */
    public UITabsComponent tabColors(int normal, int hover, int selected)
    {
        this.change("TabBackground", "HoverTabBackground", "SelectedTabBackground");
        this.tabBackground = normal;
        this.hoverTabBackground = hover;
        this.selectedTabBackground = selected;

        return this;
    }

    /**
     * Set normal, hover and selected text colors of tab labels as RGB hex
     * integers.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *
     *     tabs.getCurrent().tabTextColors(0xcccccc, 0xffffff, 0xffdd88);
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param normal normal text color
     * @param hover hover text color
     * @param selected selected tab text color
     * @return this component for chaining
     */
    public UITabsComponent tabTextColors(int normal, int hover, int selected)
    {
        this.change("TabTextColor", "HoverTabTextColor", "SelectedTabTextColor");
        this.tabTextColor = normal;
        this.hoverTabTextColor = hover;
        this.selectedTabTextColor = selected;

        return this;
    }

    /**
     * Replace the per-tab icon IDs with the given array. Icon IDs come from
     * McLib's icon registry; empty strings or {@code null} entries mean no icon
     * for that tab index. Missing entries also draw no icon.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *
     *     tabs.getCurrent().tabIcons("gear", "code");
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param icons icon IDs per tab index, or {@code null} to clear all icons
     * @return this component for chaining
     */
    public UITabsComponent tabIcons(String... icons)
    {
        this.change("TabIcons");
        this.tabIcons.clear();

        if (icons != null)
        {
            for (String icon : icons)
            {
                this.tabIcons.add(icon == null ? "" : icon);
            }
        }

        return this;
    }

    /**
     * Set the icon ID for a single tab index without disturbing the other
     * tab icons. The icon list is grown with empty entries if needed. Passing
     * an empty string or {@code null} removes the icon at that index, and
     * negative indices are ignored.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *
     *     tabs.getCurrent().tabIcon(1, "code");
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param index zero-based tab index
     * @param icon icon ID from McLib's icon registry, or empty for no icon
     * @return this component for chaining
     */
    public UITabsComponent tabIcon(int index, String icon)
    {
        if (index < 0)
        {
            return this;
        }

        this.change("TabIcons");

        while (this.tabIcons.size() <= index)
        {
            this.tabIcons.add("");
        }

        this.tabIcons.set(index, icon == null ? "" : icon);

        return this;
    }

    /**
     * Get the live list of per-tab icon IDs used by this component. Modifying
     * the returned list directly affects rendering; prefer
     * {@link #tabIcons(String...)} or {@link #tabIcon(int, String)} so that
     * an opened UI is updated as well.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *
     *     tabs.getCurrent().tabIcons("gear", "code");
     *     c.send("Tab icons: " + tabs.getCurrent().getTabIcons());
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @return mutable internal list of tab icon IDs
     */
    public List<String> getTabIcons()
    {
        return this.tabIcons;
    }

    /**
     * Set normal, hover and selected colors of the tab icons as RGB hex
     * integers. When not set, icons inherit the resolved tab text color.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *
     *     tabs.getCurrent().tabIcons("gear", "code").tabIconColors(0xcccccc, 0xffffff, 0xffdd88);
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param normal normal icon color
     * @param hover hover icon color
     * @param selected selected tab icon color
     * @return this component for chaining
     */
    public UITabsComponent tabIconColors(int normal, int hover, int selected)
    {
        this.change("TabIconColor", "HoverTabIconColor", "SelectedTabIconColor");
        this.tabIconColor = normal;
        this.hoverTabIconColor = hover;
        this.selectedTabIconColor = selected;

        return this;
    }

    /**
     * Set the size in pixels of tab icons. Values are clamped to
     * {@code 4..48}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *
     *     tabs.getCurrent().tabIcons("gear", "code").tabIconSize(14);
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param size icon size in pixels
     * @return this component for chaining
     */
    public UITabsComponent tabIconSize(int size)
    {
        this.change("TabIconSize");
        this.tabIconSize = UITabsComponent.clampTabIconSize(size);

        return this;
    }

    /**
     * Set the height in pixels of the tab bar. The content area is recomputed
     * to start below the tab bar. Values are clamped to {@code 10..64}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *
     *     tabs.getCurrent().tabHeight(24).rxy(0.5, 0.5).wh(320, 220).anchor(0.5);
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param height tab bar height in pixels
     * @return this component for chaining
     */
    public UITabsComponent tabHeight(int height)
    {
        this.change("TabHeight");
        this.tabHeight = UITabsComponent.clampTabHeight(height);

        return this;
    }

    /**
     * Set an optional background color (RGB hex) painted behind the tab
     * content pages.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *
     *     tabs.getCurrent().contentBackground(0x15181d);
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color content background color
     * @return this component for chaining
     */
    public UITabsComponent contentBackground(int color)
    {
        this.change("ContentBackground");
        this.contentBackground = color;

        return this;
    }

    /**
     * Set the border color (RGB hex) drawn around the whole tabs element.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *
     *     tabs.getCurrent().borderColor(0x444444).borderThickness(1);
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param color border color
     * @return this component for chaining
     */
    public UITabsComponent borderColor(int color)
    {
        this.change("BorderColor");
        this.borderColor = color;

        return this;
    }

    /**
     * Set the border thickness in pixels. Values below {@code 1} are clamped
     * to {@code 1}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *
     *     tabs.getCurrent().borderColor(0x444444).borderThickness(2);
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component for chaining
     */
    public UITabsComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius in pixels used for tab button backgrounds, the tab
     * content background and the outer border. Values are clamped to
     * {@code 0..32}; {@code 0} draws sharp corners.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *
     *     tabs.getCurrent().tabColors(0x2a2f3a, 0x3a4150, 0x3fa34d)
     *         .contentBackground(0x15181d).borderColor(0x444444).radius(8);
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param radius corner radius in pixels
     * @return this component for chaining
     */
    public UITabsComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set the horizontal alignment of tab icons and labels inside each tab
     * button. Supported values are {@code "left"}, {@code "center"} and
     * {@code "right"}; any other value falls back to {@code "center"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var tabs = ui.tabs("General", "Advanced");
     *
     *     tabs.getCurrent().tabIcons("gear", "code").tabAlign("left");
     *     tabs.end();
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param align tab content alignment: {@code left}, {@code center} or {@code right}
     * @return this component for chaining
     */
    public UITabsComponent tabAlign(String align)
    {
        this.change("TabAlign");
        this.tabAlign = UITabsComponent.normalizeTabAlign(align);

        return this;
    }

    private static int clampTabHeight(int height)
    {
        return Math.max(10, Math.min(64, height));
    }

    private static int clampTabIconSize(int size)
    {
        return Math.max(4, Math.min(48, size));
    }

    private static String normalizeTabAlign(String align)
    {
        if ("left".equalsIgnoreCase(align))
        {
            return "left";
        }

        if ("right".equalsIgnoreCase(align))
        {
            return "right";
        }

        return "center";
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
        else if (key.equals("TabHeight"))
        {
            this.updateTabsView(tabs);
            this.resizeElement(tabs);
        }
        else if (this.isTabsStyleKey(key))
        {
            this.updateTabsView(tabs);
        }
    }

    /**
     * Check whether a changed property key affects tabs styling rather than
     * layout or base component properties.
     *
     * @param key changed property key
     * @return true if the key is a tabs style property
     */
    private boolean isTabsStyleKey(String key)
    {
        return key.equals("TabBackground") || key.equals("HoverTabBackground")
            || key.equals("SelectedTabBackground") || key.equals("TabTextColor")
            || key.equals("HoverTabTextColor") || key.equals("SelectedTabTextColor")
            || key.equals("TabIcons") || key.equals("TabIconColor")
            || key.equals("HoverTabIconColor") || key.equals("SelectedTabIconColor")
            || key.equals("TabIconSize") || key.equals("ContentBackground")
            || key.equals("BorderColor") || key.equals("BorderThickness")
            || key.equals("Radius") || key.equals("TabAlign");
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
        tag.putInt("TabHeight", UITabsComponent.clampTabHeight(this.tabHeight));

        if (this.tabBackground != null)
        {
            tag.putInt("TabBackground", this.tabBackground);
        }
        if (this.hoverTabBackground != null)
        {
            tag.putInt("HoverTabBackground", this.hoverTabBackground);
        }
        if (this.selectedTabBackground != null)
        {
            tag.putInt("SelectedTabBackground", this.selectedTabBackground);
        }
        if (this.tabTextColor != null)
        {
            tag.putInt("TabTextColor", this.tabTextColor);
        }
        if (this.hoverTabTextColor != null)
        {
            tag.putInt("HoverTabTextColor", this.hoverTabTextColor);
        }
        if (this.selectedTabTextColor != null)
        {
            tag.putInt("SelectedTabTextColor", this.selectedTabTextColor);
        }

        NbtList icons = new NbtList();

        for (String icon : this.tabIcons)
        {
            icons.add(NbtString.of(icon == null ? "" : icon));
        }

        tag.put("TabIcons", icons);

        if (this.tabIconColor != null)
        {
            tag.putInt("TabIconColor", this.tabIconColor);
        }
        if (this.hoverTabIconColor != null)
        {
            tag.putInt("HoverTabIconColor", this.hoverTabIconColor);
        }
        if (this.selectedTabIconColor != null)
        {
            tag.putInt("SelectedTabIconColor", this.selectedTabIconColor);
        }

        tag.putInt("TabIconSize", UITabsComponent.clampTabIconSize(this.tabIconSize));

        if (this.contentBackground != null)
        {
            tag.putInt("ContentBackground", this.contentBackground);
        }
        if (this.borderColor != null)
        {
            tag.putInt("BorderColor", this.borderColor);
        }

        tag.putInt("BorderThickness", Math.max(1, this.borderThickness));
        tag.putInt("Radius", this.radius);
        tag.putString("TabAlign", UITabsComponent.normalizeTabAlign(this.tabAlign));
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

        if (tag.contains("TabHeight"))
        {
            this.tabHeight = UITabsComponent.clampTabHeight(tag.getInt("TabHeight"));
        }
        if (tag.contains("TabBackground"))
        {
            this.tabBackground = tag.getInt("TabBackground");
        }
        if (tag.contains("HoverTabBackground"))
        {
            this.hoverTabBackground = tag.getInt("HoverTabBackground");
        }
        if (tag.contains("SelectedTabBackground"))
        {
            this.selectedTabBackground = tag.getInt("SelectedTabBackground");
        }
        if (tag.contains("TabTextColor"))
        {
            this.tabTextColor = tag.getInt("TabTextColor");
        }
        if (tag.contains("HoverTabTextColor"))
        {
            this.hoverTabTextColor = tag.getInt("HoverTabTextColor");
        }
        if (tag.contains("SelectedTabTextColor"))
        {
            this.selectedTabTextColor = tag.getInt("SelectedTabTextColor");
        }

        if (tag.contains("TabIcons"))
        {
            this.tabIcons.clear();

            NbtList icons = tag.getList("TabIcons", Constants.NBT.TAG_STRING);

            for (int i = 0, c = icons.size(); i < c; i++)
            {
                this.tabIcons.add(icons.getString(i));
            }
        }

        if (tag.contains("TabIconColor"))
        {
            this.tabIconColor = tag.getInt("TabIconColor");
        }
        if (tag.contains("HoverTabIconColor"))
        {
            this.hoverTabIconColor = tag.getInt("HoverTabIconColor");
        }
        if (tag.contains("SelectedTabIconColor"))
        {
            this.selectedTabIconColor = tag.getInt("SelectedTabIconColor");
        }
        if (tag.contains("TabIconSize"))
        {
            this.tabIconSize = UITabsComponent.clampTabIconSize(tag.getInt("TabIconSize"));
        }
        if (tag.contains("ContentBackground"))
        {
            this.contentBackground = tag.getInt("ContentBackground");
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
        if (tag.contains("TabAlign"))
        {
            this.tabAlign = UITabsComponent.normalizeTabAlign(tag.getString("TabAlign"));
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
     * Get the icon ID for a tab index, or an empty string when no icon is
     * configured for that index.
     *
     * @param index zero-based tab index
     * @return icon ID or an empty string
     */
    private String getTabIcon(int index)
    {
        if (index >= 0 && index < this.tabIcons.size())
        {
            String icon = this.tabIcons.get(index);

            return icon == null ? "" : icon;
        }

        return "";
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
            StyledTabButton button = new StyledTabButton(element.client, IKey.str(TextUtils.processColoredText(title)), b ->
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
     * Clamp the selected index and synchronize page visibility, button
     * selection state and all configured tab styles with it.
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

        this.applyTabsStyle(element);
    }

    /**
     * Apply tab bar layout, content/border colors and per-button colors,
     * icons and selection state to the client-side tabs element.
     *
     * @param element tabs element to style
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTabsStyle(UITabsElement element)
    {
        int height = UITabsComponent.clampTabHeight(this.tabHeight);
        int radius = Math.max(0, Math.min(32, this.radius));

        element.tabHeight = height;
        element.contentBackground = this.contentBackground;
        element.borderColor = this.borderColor;
        element.borderThickness = Math.max(1, this.borderThickness);
        element.radius = radius;
        element.bar.flex().x(0).y(0).w(1F).h(height);
        element.content.flex().x(0).y(height).w(1F).h(1F, -height);

        String align = UITabsComponent.normalizeTabAlign(this.tabAlign);
        int iconSize = UITabsComponent.clampTabIconSize(this.tabIconSize);

        for (int i = 0; i < element.buttons.size(); i++)
        {
            StyledTabButton button = element.buttons.get(i);

            button.selected = i == element.selected;
            button.normalBackground = this.tabBackground;
            button.hoverBackground = this.hoverTabBackground;
            button.selectedBackground = this.selectedTabBackground;
            button.normalTextColor = this.tabTextColor;
            button.hoverTextColor = this.hoverTabTextColor;
            button.selectedTextColor = this.selectedTabTextColor;
            button.icon = this.getTabIcon(i);
            button.iconColor = this.tabIconColor;
            button.hoverIconColor = this.hoverTabIconColor;
            button.selectedIconColor = this.selectedTabIconColor;
            button.iconSize = iconSize;
            button.textAlign = align;
            button.radius = radius;
            button.background(true);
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
     * Client-side tab button with custom state-driven background, text and
     * icon rendering.
     */
    @Environment(EnvType.CLIENT)
    private static class StyledTabButton extends GuiButtonElement
    {
        private boolean selected;
        private Integer normalBackground;
        private Integer hoverBackground;
        private Integer selectedBackground;
        private Integer normalTextColor;
        private Integer hoverTextColor;
        private Integer selectedTextColor;
        private String icon = "";
        private Integer iconColor;
        private Integer hoverIconColor;
        private Integer selectedIconColor;
        private int iconSize = 12;
        private String textAlign = "center";
        /** Corner radius in pixels applied to the tab button background. */
        public int radius;

        private StyledTabButton(MinecraftClient mc, IKey label, Consumer<GuiButtonElement> callback)
        {
            super(mc, label, callback);
        }

        @Override
        protected void drawSkin(GuiContext context)
        {
            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.area.isInside(context);
            Integer baseBackground = this.selected ? this.selectedBackground : this.normalBackground;
            int backgroundArgb = baseBackground != null
                ? GuiUIUtils.solidRgb(baseBackground)
                : GuiUIUtils.solidRgb(this.selected ? ACTIVE_TAB_COLOR : INACTIVE_TAB_COLOR);

            if (hovered)
            {
                if (this.hoverBackground != null)
                {
                    backgroundArgb = GuiUIUtils.solidRgb(this.hoverBackground);
                }
                else
                {
                    backgroundArgb = ColorUtils.multiplyColor(backgroundArgb, 0.85F);
                }
            }

            if (this.background)
            {
                if (this.radius > 0 && context.drawContext != null)
                {
                    if (McLib.enableBorders.get())
                    {
                        GuiUIUtils.fillRounded(context.drawContext, this.area.x, this.area.y, this.area.ex(),
                            this.area.ey(), 0xff000000, this.radius);
                        GuiUIUtils.fillRounded(context.drawContext, this.area.x + 1, this.area.y + 1,
                            this.area.ex() - 1, this.area.ey() - 1, backgroundArgb, Math.max(0, this.radius - 1));
                    }
                    else
                    {
                        GuiUIUtils.fillRounded(context.drawContext, this.area.x, this.area.y, this.area.ex(),
                            this.area.ey(), backgroundArgb, this.radius);
                    }
                }
                else
                {
                    GuiDraw.drawBorder(this.area, backgroundArgb);
                }
            }

            int baseText = this.selected && this.selectedTextColor != null ? this.selectedTextColor
                : (this.normalTextColor != null ? this.normalTextColor : 0xffffff);
            int text = GuiUIUtils.solidRgb(baseText);

            if (hovered)
            {
                if (this.hoverTextColor != null)
                {
                    text = GuiUIUtils.solidRgb(this.hoverTextColor);
                }
                else
                {
                    text = ColorUtils.multiplyColor(text, 0.90F);
                }
            }

            Integer baseIcon = this.selected && this.selectedIconColor != null ? this.selectedIconColor : this.iconColor;

            if (hovered && this.hoverIconColor != null)
            {
                baseIcon = this.hoverIconColor;
            }

            int iconArgb = baseIcon != null ? GuiUIUtils.solidRgb(baseIcon) : text;
            String textLabel = this.label == null ? "" : this.label.get();
            boolean hasIcon = this.icon != null && !this.icon.isEmpty();
            int iconSize = hasIcon ? Math.max(4, Math.min(48, this.iconSize)) : 0;
            int gap = hasIcon ? 3 : 0;
            int textWidth = GuiDraw.textWidth(this.font, textLabel);
            int total = iconSize + gap + textWidth;
            int left = this.area.x + 4;
            int right = this.area.ex() - 4;
            int start;

            if ("left".equalsIgnoreCase(this.textAlign))
            {
                start = left;
            }
            else if ("right".equalsIgnoreCase(this.textAlign))
            {
                start = Math.max(left, right - total);
            }
            else
            {
                start = left + Math.max(0, (right - left - total) / 2);
            }

            int centerY = this.area.my();

            if (hasIcon)
            {
                GuiUIUtils.drawIcon(context, this.icon, start + iconSize / 2, centerY, iconSize, iconArgb);
                start += iconSize + gap;
            }

            int y = centerY - GuiDraw.fontHeight(this.font) / 2;

            GuiDraw.drawString(this.font, textLabel, start, y, text, this.textShadow);
            GuiDraw.drawLockedArea(this);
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
        private final List<StyledTabButton> buttons = new ArrayList<StyledTabButton>();
        private final List<GuiElement> pages = new ArrayList<GuiElement>();
        private int selected;
        private int tabHeight = TAB_HEIGHT;
        private Integer contentBackground;
        private Integer borderColor;
        private int borderThickness = 1;
        /** Corner radius in pixels applied to the content background and outer border. */
        public int radius;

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

        @Override
        public void draw(GuiContext context)
        {
            if (this.contentBackground != null && context.drawContext != null)
            {
                GuiUIUtils.fillRounded(context.drawContext, this.content.area.x, this.content.area.y,
                    this.content.area.ex(), this.content.area.ey(),
                    GuiUIUtils.solidRgb(this.contentBackground), this.radius);
            }

            super.draw(context);

            if (this.borderColor != null)
            {
                GuiUIUtils.drawRoundedOutline(context.drawContext, this.area.x, this.area.y, this.area.ex(),
                    this.area.ey(), GuiUIUtils.solidRgb(this.borderColor), Math.max(1, this.borderThickness),
                    this.radius);
            }
        }
    }
}
