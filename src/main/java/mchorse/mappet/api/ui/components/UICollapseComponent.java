package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mappet.client.gui.utils.GuiUIUtils;
import mchorse.mclib.client.gui.framework.elements.GuiCollapseSection;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.IconContainer;
import mchorse.mclib.client.gui.utils.Icon;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.TextUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Collapsible section UI component.
 *
 * <p>This component is a container that displays a clickable title bar and,
 * when expanded, stacks its child components vertically underneath that title
 * bar. Clicking the title bar collapses or expands the section. Child
 * components are stored through {@link UIParentComponent} in the
 * {@code "Components"} NBT list, so any regular UI component can be placed
 * inside a section.</p>
 *
 * <p>When the component has an ID, clicking the header writes the resulting
 * collapsed state as a boolean into the UI context data under that ID and
 * notifies the handler script. The collapsed state can also be changed from
 * a script through {@link #collapsed(boolean)}.</p>
 *
 * <p>In scripts this component is created using the
 * {@code ui.collapse("Title")} builder method. The returned builder becomes
 * the current container for child components until {@code end()} is called.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var section = ui.collapse("Advanced settings");
 *
 *     section.getCurrent().id("advanced").collapsed(false).rxy(0.5, 0.5).w(220).anchor(0.5);
 *     section.label("Profile name").h(10);
 *     section.textbox("Steve", 32).id("name").h(20);
 *     section.end();
 *
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var uiContext = c.getSubject().getUIContext();
 *
 *     if (uiContext.getLast() === "advanced")
 *     {
 *         c.send("Section collapsed: " + uiContext.getData().getBoolean("advanced"));
 *     }
 * }
 * }</pre>
 */
public class UICollapseComponent extends UIParentComponent
{
    /**
     * Title text displayed in the section header.
     */
    public String title = "";

    /**
     * Whether this section is currently collapsed.
     */
    public boolean collapsed = false;

    public Integer headerBackground;
    public Integer headerHoverBackground;
    public Integer headerDisabledBackground;
    public Integer headerTextColor;
    public Integer headerHoverTextColor;
    public Integer headerDisabledTextColor;
    public Integer contentBackground;
    public Integer borderColor;
    public int borderThickness = 1;
    /** Corner radius in pixels applied to the header background, content background and outer border, {@code 0} draws sharp corners. */
    public int radius = 0;
    public String openIcon = "";
    public String closedIcon = "";
    public Integer iconColor;
    public Integer hoverIconColor;
    public Integer disabledIconColor;
    public int iconSize = 12;
    public Integer headerHeight;

    /**
     * Change the title text displayed in the section header.
     *
     * <p>The title supports Mappet's colored text formatting using square
     * brackets instead of section signs. Changing the title marks this
     * component's {@code "Title"} property as changed so it can be synchronized
     * to an already opened UI.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var section = ui.collapse("Settings");
     *
     *     section.getCurrent().title("Advanced settings").rxy(0.5, 0.5).w(220).anchor(0.5);
     *     section.label("Profile name").h(10);
     *     section.textbox("Steve", 32).id("name").h(20);
     *     section.end();
     *
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param title new header title text
     * @return this component for chaining
     */
    public UICollapseComponent title(String title)
    {
        this.change("Title");

        this.title = title;

        return this;
    }

    /**
     * Change whether this section is collapsed.
     *
     * <p>When set to {@code true}, the child components are hidden and the
     * section shrinks to its title bar. When set to {@code false}, the child
     * components become visible again. Changing the state marks this
     * component's {@code "Collapsed"} property as changed so it can be
     * synchronized to an already opened UI.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var section = ui.collapse("Advanced settings");
     *
     *     section.getCurrent().id("advanced").collapsed(true).rxy(0.5, 0.5).w(220).anchor(0.5);
     *     section.label("Profile name").h(10);
     *     section.textbox("Steve", 32).id("name").h(20);
     *     section.end();
     *
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param collapsed whether the section should be collapsed
     * @return this component for chaining
     */
    public UICollapseComponent collapsed(boolean collapsed)
    {
        this.change("Collapsed");

        this.collapsed = collapsed;

        return this;
    }

    /**
     * Set normal, hover and disabled header background colors as RGB hex
     * integers.
     *
     * <pre>{@code ui.collapse("Settings").headerColors(0x2a2f3a, 0x3a4150, 0x1a1d24);}</pre>
     *
     * @param normal normal header background color
     * @param hover hover header background color
     * @param disabled disabled header background color
     * @return this component
     */
    public UICollapseComponent headerColors(int normal, int hover, int disabled)
    {
        this.change("HeaderBackground", "HeaderHoverBackground", "HeaderDisabledBackground");
        this.headerBackground = normal;
        this.headerHoverBackground = hover;
        this.headerDisabledBackground = disabled;

        return this;
    }

    /**
     * Set normal, hover and disabled header text colors as RGB hex integers.
     *
     * <pre>{@code ui.collapse("Settings").headerTextColors(0xffffff, 0xffdd88, 0x888888);}</pre>
     *
     * @param normal normal header text color
     * @param hover hover header text color
     * @param disabled disabled header text color
     * @return this component
     */
    public UICollapseComponent headerTextColors(int normal, int hover, int disabled)
    {
        this.change("HeaderTextColor", "HeaderHoverTextColor", "HeaderDisabledTextColor");
        this.headerTextColor = normal;
        this.headerHoverTextColor = hover;
        this.headerDisabledTextColor = disabled;

        return this;
    }

    /**
     * Set the background color painted behind the expanded content of the
     * section as an RGB hex integer or {@code null} for no background.
     *
     * <pre>{@code ui.collapse("Settings").contentBackground(0x15181d);}</pre>
     *
     * @param color content background color
     * @return this component
     */
    public UICollapseComponent contentBackground(int color)
    {
        this.change("ContentBackground");
        this.contentBackground = color;

        return this;
    }

    /**
     * Set the border color of the whole collapsible section as an RGB hex
     * integer or {@code null} for no border.
     *
     * <pre>{@code ui.collapse("Settings").borderColor(0x444444).borderThickness(1);}</pre>
     *
     * @param color border color
     * @return this component
     */
    public UICollapseComponent borderColor(int color)
    {
        this.change("BorderColor");
        this.borderColor = color;

        return this;
    }

    /**
     * Set the border thickness in pixels. Values below {@code 1} are clamped
     * to {@code 1}.
     *
     * <pre>{@code ui.collapse("Settings").borderColor(0x444444).borderThickness(2);}</pre>
     *
     * @param thickness border thickness in pixels
     * @return this component
     */
    public UICollapseComponent borderThickness(int thickness)
    {
        this.change("BorderThickness");
        this.borderThickness = Math.max(1, thickness);

        return this;
    }

    /**
     * Set the corner radius in pixels used for the header background, content
     * background and outer border. Values are clamped to {@code 0..32};
     * {@code 0} draws sharp corners.
     *
     * <pre>{@code ui.collapse("Settings").headerColors(0x2a2f3a, 0x3a4150, 0x1a1d24).contentBackground(0x15181d).borderColor(0x444444).radius(6);}</pre>
     *
     * @param radius corner radius in pixels
     * @return this component for chaining
     */
    public UICollapseComponent radius(int radius)
    {
        this.change("Radius");
        this.radius = Math.max(0, Math.min(32, radius));

        return this;
    }

    /**
     * Set the icon ID shown in the header when the section is expanded. An
     * empty string uses McLib's default down arrow.
     *
     * <pre>{@code ui.collapse("Settings").openIcon("move_down");}</pre>
     *
     * @param icon icon ID from McLib's icon registry, or empty string for default
     * @return this component
     */
    public UICollapseComponent openIcon(String icon)
    {
        this.change("OpenIcon");
        this.openIcon = icon == null ? "" : icon;

        return this;
    }

    /**
     * Set the icon ID shown in the header when the section is collapsed. An
     * empty string uses McLib's default right arrow.
     *
     * <pre>{@code ui.collapse("Settings").closedIcon("move_right");}</pre>
     *
     * @param icon icon ID from McLib's icon registry, or empty string for default
     * @return this component
     */
    public UICollapseComponent closedIcon(String icon)
    {
        this.change("ClosedIcon");
        this.closedIcon = icon == null ? "" : icon;

        return this;
    }

    /**
     * Set normal, hover and disabled colors of the collapse/open icon shown in
     * the section header as RGB hex integers. When not set, the icon uses the
     * resolved header text color.
     *
     * <pre>{@code ui.collapse("Settings").iconColors(0xffffff, 0xffdd88, 0x888888);}</pre>
     *
     * @param normal normal icon color
     * @param hover hover icon color
     * @param disabled disabled icon color
     * @return this component for chaining
     */
    public UICollapseComponent iconColors(int normal, int hover, int disabled)
    {
        this.change("IconColor", "HoverIconColor", "DisabledIconColor");
        this.iconColor = normal;
        this.hoverIconColor = hover;
        this.disabledIconColor = disabled;

        return this;
    }

    /**
     * Set the size in pixels of the collapse/open icon shown in the header.
     * Values are clamped to {@code 4..48}.
     *
     * <pre>{@code ui.collapse("Settings").iconSize(14);}</pre>
     *
     * @param size icon size in pixels
     * @return this component for chaining
     */
    public UICollapseComponent iconSize(int size)
    {
        this.change("IconSize");
        this.iconSize = Math.max(4, Math.min(48, size));

        return this;
    }

    /**
     * Set a custom height in pixels for the clickable section header. Values
     * below {@code 10} are clamped to {@code 10}, values above {@code 64} are
     * clamped to {@code 64}, and passing {@code 0} or a negative value resets
     * the header to McLib's default height.
     *
     * <pre>{@code ui.collapse("Settings").headerHeight(22);}</pre>
     *
     * @param height header height in pixels, or {@code 0} to reset to default
     * @return this component for chaining
     */
    public UICollapseComponent headerHeight(int height)
    {
        this.change("HeaderHeight");
        this.headerHeight = height <= 0 ? null : UICollapseComponent.clampHeaderHeight(height);

        return this;
    }

    /**
     * Clamp a custom header height into the supported range.
     *
     * @param height requested height
     * @return clamped header height
     */
    private static int clampHeaderHeight(int height)
    {
        return Math.max(10, Math.min(64, height));
    }

    /**
     * Clamp a custom icon size into the supported range.
     *
     * @param size requested icon size
     * @return clamped icon size
     */
    private static int clampIconSize(int size)
    {
        return Math.max(4, Math.min(48, size));
    }

    /**
     * Copy all visual style fields of this component onto the given client-side
     * collapsible section element.
     *
     * @param section client-side section element to style
     */
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    private void applyTo(GuiCollapsibleSection section)
    {
        section.headerBackground = this.headerBackground;
        section.headerHoverBackground = this.headerHoverBackground;
        section.headerDisabledBackground = this.headerDisabledBackground;
        section.headerTextColor = this.headerTextColor;
        section.headerHoverTextColor = this.headerHoverTextColor;
        section.headerDisabledTextColor = this.headerDisabledTextColor;
        section.contentBackground = this.contentBackground;
        section.borderColor = this.borderColor;
        section.borderThickness = Math.max(1, this.borderThickness);
        section.radius = Math.max(0, Math.min(32, this.radius));
        section.openIcon = this.openIcon == null ? "" : this.openIcon;
        section.closedIcon = this.closedIcon == null ? "" : this.closedIcon;
        section.iconColor = this.iconColor;
        section.hoverIconColor = this.hoverIconColor;
        section.disabledIconColor = this.disabledIconColor;
        section.iconSize = UICollapseComponent.clampIconSize(this.iconSize);
        section.headerHeight = this.headerHeight == null ? null : UICollapseComponent.clampHeaderHeight(this.headerHeight);
        section.applyHeaderHeight();
    }

    /**
     * Resize the whole screen when the given element is attached to one, or
     * resize only the element otherwise.
     *
     * @param element GUI element to resize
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
     * Create the client-side McLib collapsible section element for this
     * component using the given Minecraft client instance and UI context.
     *
     * <p>The created section is a {@link GuiCollapseSection} subclass that
     * observes header clicks and reports state changes through its callback.
     * When this component has an ID, the callback writes the new collapsed
     * boolean into the UI context data and marks the component as dirty. Each
     * child component is created recursively and added as a field of the
     * section so that it is stacked vertically below the header.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var section = ui.collapse("Advanced settings");
     *
     *     section.getCurrent().id("advanced").collapsed(false).rxy(0.5, 0.5).w(220).anchor(0.5);
     *     section.label("Profile name").h(10);
     *     section.textbox("Steve", 32).id("name").h(20);
     *     section.end();
     *
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param client Minecraft client instance
     * @param context UI context used to create and register child components
     * @return created client-side GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        GuiCollapsibleSection section = new GuiCollapsibleSection(
            mc,
            IKey.str(TextUtils.processColoredText(this.title)),
            null,
            this.collapsed,
            (collapsed) ->
            {
                this.collapsed = collapsed;

                if (!this.id.isEmpty())
                {
                    context.data.putBoolean(this.id, collapsed);
                    context.dirty(this.id, this.updateDelay);
                }
            }
        );

        this.applyTo(section);

        for (UIComponent component : this.getChildComponents())
        {
            GuiElement created = (GuiElement) component.create(mc, context);

            created.flex().w(1F);
            section.addField(created);
        }

        section.setCollapsed(this.collapsed);

        return this.apply(section, context);
    }

    /**
     * Apply a property change received from the server or handler script to
     * the given client-side section element.
     *
     * <p>The {@code "Title"} key updates the header label text and the
     * {@code "Collapsed"} key updates the collapsed state of the underlying
     * section, forcing a layout pass when the state actually changed so that
     * surrounding components move accordingly.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var section = ui.collapse("Advanced settings");
     *
     *     section.getCurrent().id("advanced").collapsed(false).rxy(0.5, 0.5).w(220).anchor(0.5);
     *     section.label("Profile name").h(10);
     *     section.textbox("Steve", 32).id("name").h(20);
     *     section.end();
     *
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param context UI context used to apply the property
     * @param key changed property key
     * @param element GUI element to update
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (!(element instanceof GuiCollapsibleSection))
        {
            return;
        }

        GuiCollapsibleSection section = (GuiCollapsibleSection) element;

        if (key.equals("Title"))
        {
            section.getTitle().label = IKey.str(TextUtils.processColoredText(this.title));
        }
        else if (key.equals("Collapsed"))
        {
            boolean wasCollapsed = section.isCollapsed();

            section.setCollapsed(this.collapsed);

            if (wasCollapsed != section.isCollapsed())
            {
                this.resizeElement(section);
            }
        }

        this.applyTo(section);

        if (key.equals("HeaderHeight"))
        {
            this.resizeElement(section);
        }
    }

    /**
     * Write this section's current collapsed state into the given NBT compound
     * under this component's ID when the ID is not empty. Used to populate the
     * initial UI context data before the screen is opened and when the client
     * reports a state change.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var section = ui.collapse("Advanced settings");
     *
     *     section.getCurrent().id("advanced").collapsed(true);
     *     section.label("Profile name").h(10);
     *     section.textbox("Steve", 32).id("name").h(20);
     *     section.end();
     *
     *     var tag = mappet.createCompound();
     *
     *     section.getCurrent().populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     *
     * @param tag NBT compound to populate with this component's data
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.putBoolean(this.id, this.collapsed);
        }
    }

    /**
     * Serialize this collapsible section and its child components into the
     * given NBT compound. The header title is written under the {@code "Title"}
     * key and the collapsed state under the {@code "Collapsed"} key, in
     * addition to all base component properties and child components.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var section = ui.collapse("Advanced settings");
     *
     *     section.getCurrent().id("advanced").collapsed(true);
     *     section.label("Profile name").h(10);
     *     section.textbox("Steve", 32).id("name").h(20);
     *     section.end();
     *
     *     var tag = mappet.createCompound();
     *
     *     section.getCurrent().serializeNBT(tag.getNbtCompound());
     *     c.send(tag.stringify());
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

        tag.putString("Title", this.title);
        tag.putBoolean("Collapsed", this.collapsed);

        if (this.headerBackground != null)
        {
            tag.putInt("HeaderBackground", this.headerBackground);
        }
        if (this.headerHoverBackground != null)
        {
            tag.putInt("HeaderHoverBackground", this.headerHoverBackground);
        }
        if (this.headerDisabledBackground != null)
        {
            tag.putInt("HeaderDisabledBackground", this.headerDisabledBackground);
        }
        if (this.headerTextColor != null)
        {
            tag.putInt("HeaderTextColor", this.headerTextColor);
        }
        if (this.headerHoverTextColor != null)
        {
            tag.putInt("HeaderHoverTextColor", this.headerHoverTextColor);
        }
        if (this.headerDisabledTextColor != null)
        {
            tag.putInt("HeaderDisabledTextColor", this.headerDisabledTextColor);
        }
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
        tag.putString("OpenIcon", this.openIcon == null ? "" : this.openIcon);
        tag.putString("ClosedIcon", this.closedIcon == null ? "" : this.closedIcon);

        if (this.iconColor != null)
        {
            tag.putInt("IconColor", this.iconColor);
        }
        if (this.hoverIconColor != null)
        {
            tag.putInt("HoverIconColor", this.hoverIconColor);
        }
        if (this.disabledIconColor != null)
        {
            tag.putInt("DisabledIconColor", this.disabledIconColor);
        }

        tag.putInt("IconSize", UICollapseComponent.clampIconSize(this.iconSize));
        tag.putInt("HeaderHeight", this.headerHeight == null ? 0 : UICollapseComponent.clampHeaderHeight(this.headerHeight));
    }

    /**
     * Deserialize this collapsible section and its child components from the
     * given NBT compound. The header title is restored from the {@code "Title"}
     * key and the collapsed state from the {@code "Collapsed"} key when those
     * keys are present; missing keys leave the corresponding values unchanged.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var section = ui.collapse("Settings");
     *
     *     section.getCurrent().id("advanced");
     *     section.label("Profile name").h(10);
     *     section.textbox("Steve", 32).id("name").h(20);
     *     section.end();
     *
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Title", "Advanced settings");
     *     tag.setBoolean("Collapsed", true);
     *     section.getCurrent().deserializeNBT(tag.getNbtCompound());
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

        if (tag.contains("Title"))
        {
            this.title = tag.getString("Title");
        }

        if (tag.contains("Collapsed"))
        {
            this.collapsed = tag.getBoolean("Collapsed");
        }

        if (tag.contains("HeaderBackground"))
        {
            this.headerBackground = tag.getInt("HeaderBackground");
        }
        if (tag.contains("HeaderHoverBackground"))
        {
            this.headerHoverBackground = tag.getInt("HeaderHoverBackground");
        }
        if (tag.contains("HeaderDisabledBackground"))
        {
            this.headerDisabledBackground = tag.getInt("HeaderDisabledBackground");
        }
        if (tag.contains("HeaderTextColor"))
        {
            this.headerTextColor = tag.getInt("HeaderTextColor");
        }
        if (tag.contains("HeaderHoverTextColor"))
        {
            this.headerHoverTextColor = tag.getInt("HeaderHoverTextColor");
        }
        if (tag.contains("HeaderDisabledTextColor"))
        {
            this.headerDisabledTextColor = tag.getInt("HeaderDisabledTextColor");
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
        if (tag.contains("OpenIcon"))
        {
            this.openIcon = tag.getString("OpenIcon");
        }
        if (tag.contains("ClosedIcon"))
        {
            this.closedIcon = tag.getString("ClosedIcon");
        }
        if (tag.contains("IconColor"))
        {
            this.iconColor = tag.getInt("IconColor");
        }
        if (tag.contains("HoverIconColor"))
        {
            this.hoverIconColor = tag.getInt("HoverIconColor");
        }
        if (tag.contains("DisabledIconColor"))
        {
            this.disabledIconColor = tag.getInt("DisabledIconColor");
        }
        if (tag.contains("IconSize"))
        {
            this.iconSize = UICollapseComponent.clampIconSize(tag.getInt("IconSize"));
        }
        if (tag.contains("HeaderHeight"))
        {
            int height = tag.getInt("HeaderHeight");

            this.headerHeight = height <= 0 ? null : UICollapseComponent.clampHeaderHeight(height);
        }
    }

    /**
     * Client-side McLib collapse section that reports header click toggles to
     * a callback and paints optional custom header colors, content background,
     * border and collapse/open icons.
     */
    @Environment(EnvType.CLIENT)
    private static class GuiCollapsibleSection extends GuiCollapseSection
    {
        private final Consumer<Boolean> callback;
        private final int defaultTitleHeight;
        private final IconContainer hiddenIcon;
        private Integer headerBackground;
        private Integer headerHoverBackground;
        private Integer headerDisabledBackground;
        private Integer headerTextColor;
        private Integer headerHoverTextColor;
        private Integer headerDisabledTextColor;
        private Integer contentBackground;
        private Integer borderColor;
        private int borderThickness = 1;
        /** Corner radius in pixels applied to the header, content and border. */
        public int radius;
        private String openIcon = "";
        private String closedIcon = "";
        private Integer iconColor;
        private Integer hoverIconColor;
        private Integer disabledIconColor;
        private int iconSize = 12;
        private Integer headerHeight;

        public GuiCollapsibleSection(MinecraftClient mc, IKey title, Supplier<Integer> background, boolean collapsed, Consumer<Boolean> callback)
        {
            super(mc, title, background, collapsed);

            this.callback = callback;
            int defaultHeight = this.title.flex().getH();
            this.defaultTitleHeight = defaultHeight > 0 ? defaultHeight : 9;
            this.hiddenIcon = new IconContainer(Icons.NONE, 14, 10, 0.5F, 0.5F, 0, 0);
        }

        /**
         * Apply the configured custom header height to the title label, or
         * restore McLib's default height when no custom height is set.
         */
        public void applyHeaderHeight()
        {
            this.title.flex().h(this.headerHeight == null ? this.defaultTitleHeight : this.headerHeight);
        }

        /**
         * Whether any header-specific customization is configured and custom
         * header rendering is needed.
         *
         * @return true if the header should be drawn manually
         */
        private boolean hasCustomHeader()
        {
            return this.headerBackground != null || this.headerHoverBackground != null
                || this.headerDisabledBackground != null || this.headerTextColor != null
                || this.headerHoverTextColor != null || this.headerDisabledTextColor != null
                || this.iconColor != null || this.hoverIconColor != null || this.disabledIconColor != null
                || this.iconSize != 12 || this.headerHeight != null
                || (this.openIcon != null && !this.openIcon.isEmpty())
                || (this.closedIcon != null && !this.closedIcon.isEmpty());
        }

        @Override
        @DiscardMethod
        @Environment(EnvType.CLIENT)
        public void draw(GuiContext context)
        {
            if (context.drawContext != null && this.contentBackground != null && !this.collapsed
                && this.fields != null && this.fields.area.h > 0)
            {
                GuiUIUtils.fillRounded(context.drawContext, this.fields.area.x, this.fields.area.y,
                    this.fields.area.ex(), this.fields.area.ey(),
                    GuiUIUtils.solidRgb(this.contentBackground), this.radius);
            }

            boolean customHeader = this.hasCustomHeader();
            IKey savedLabel = null;
            IconContainer savedIcon = null;

            if (customHeader && context.drawContext != null)
            {
                boolean disabled = !this.isEnabled();
                boolean hovered = !disabled && this.title.area.isInside(context);
                Integer background = GuiUIUtils.stateColor(this.headerBackground, this.headerHoverBackground,
                    this.headerDisabledBackground, disabled, hovered);

                if (background != null)
                {
                    GuiUIUtils.fillRounded(context.drawContext, this.title.area.x, this.title.area.y,
                        this.title.area.ex(), this.title.area.ey(),
                        GuiUIUtils.solidRgb(background), this.radius);
                }
            }

            if (customHeader)
            {
                savedLabel = this.title.label;
                savedIcon = this.title.getLeftIcon();
                this.title.label = IKey.str("");
                this.title.setLeftIconContainer(this.hiddenIcon);
            }

            try
            {
                super.draw(context);
            }
            finally
            {
                if (customHeader)
                {
                    this.title.label = savedLabel;
                    this.title.setLeftIconContainer(savedIcon);
                }
            }

            if (customHeader)
            {
                this.drawCustomHeader(context);
            }

            if (this.borderColor != null)
            {
                GuiUIUtils.drawRoundedOutline(context.drawContext, this.area.x, this.area.y, this.area.ex(),
                    this.area.ey(), GuiUIUtils.solidRgb(this.borderColor), Math.max(1, this.borderThickness), this.radius);
            }
        }

        /**
         * Draw the custom header icon and title text on top of the header
         * background using the configured state colors.
         *
         * @param context GUI context used for rendering
         */
        private void drawCustomHeader(GuiContext context)
        {
            boolean disabled = !this.isEnabled();
            boolean hovered = !disabled && this.title.area.isInside(context);
            Integer textState = GuiUIUtils.stateColor(this.headerTextColor, this.headerHoverTextColor,
                this.headerDisabledTextColor, disabled, hovered);
            int textColor = textState != null
                ? GuiUIUtils.solidRgb(textState) : (0xff000000 | (this.title.color & 0xffffff));
            Integer iconState = GuiUIUtils.stateColor(this.iconColor, this.hoverIconColor,
                this.disabledIconColor, disabled, hovered);
            int iconColor = iconState != null ? GuiUIUtils.solidRgb(iconState) : textColor;
            Icon icon;

            if (this.collapsed)
            {
                icon = this.closedIcon != null && !this.closedIcon.isEmpty()
                    ? GuiUIUtils.icon(this.closedIcon) : Icons.MOVE_RIGHT;
            }
            else
            {
                icon = this.openIcon != null && !this.openIcon.isEmpty()
                    ? GuiUIUtils.icon(this.openIcon) : Icons.MOVE_DOWN;
            }

            int size = UICollapseComponent.clampIconSize(this.iconSize);
            int centerY = this.title.area.my();

            GuiUIUtils.drawIcon(context, icon, this.title.area.x + 7, centerY, size, iconColor);

            String text = this.title.label == null ? "" : this.title.label.get();
            int textX = this.title.area.x + 14;
            int textY = centerY - GuiDraw.fontHeight(this.font) / 2;

            GuiDraw.drawString(this.font, text, textX, textY, textColor, this.title.textShadow);
        }

        /**
         * Remember the collapsed state before delegating the click to McLib
         * and invoke the callback when the section state changed.
         *
         * @param context GUI context of the click
         * @return whether the click was handled
         */
        @Override
        @DiscardMethod
        @Environment(EnvType.CLIENT)
        public boolean mouseClicked(GuiContext context)
        {
            boolean wasCollapsed = this.isCollapsed();
            boolean result = super.mouseClicked(context);
            boolean isCollapsed = this.isCollapsed();

            if (wasCollapsed != isCollapsed && this.callback != null)
            {
                this.callback.accept(isCollapsed);
            }

            return result;
        }
    }
}
