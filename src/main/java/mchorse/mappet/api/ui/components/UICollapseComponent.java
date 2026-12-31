package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mclib.client.gui.framework.elements.GuiCollapseSection;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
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

        if (!(element instanceof GuiCollapseSection))
        {
            return;
        }

        GuiCollapseSection section = (GuiCollapseSection) element;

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
                if (element.getRoot() != null)
                {
                    element.getRoot().resize();
                }
                else
                {
                    element.resize();
                }
            }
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
    }

    /**
     * Client-side McLib collapse section that reports header click toggles to
     * a callback.
     */
    @Environment(EnvType.CLIENT)
    private static class GuiCollapsibleSection extends GuiCollapseSection
    {
        private final Consumer<Boolean> callback;

        public GuiCollapsibleSection(MinecraftClient mc, IKey title, Supplier<Integer> background, boolean collapsed, Consumer<Boolean> callback)
        {
            super(mc, title, background, collapsed);

            this.callback = callback;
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
