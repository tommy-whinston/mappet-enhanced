package mchorse.mappet.api.ui.components;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import mchorse.mappet.compat.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for UI components that can contain child components.
 *
 * <p>Parent components (such as {@link UILayoutComponent}) keep their children
 * in {@link #children}, serialize them into a {@code "Components"} NBT list,
 * and recreate them from that list during deserialization. Scripts can access
 * the live list through {@link #getChildComponents()}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var ui = mappet.createUI(c, "handler").background();
 *     var column = ui.column(4, 10);
 *
 *     column.label("Profile");
 *     column.textbox("Steve").id("name");
 *     column.button("Save").id("save");
 *
 *     var children = column.getCurrent().getChildComponents();
 *
 *     c.send("Column contains " + children.size() + " child component(s)");
 *     c.getSubject().openUI(ui);
 * }
 *
 * function handler(c)
 * {
 *     var context = c.getSubject().getUIContext();
 *
 *     if (context.getLast() === "save")
 *     {
 *         c.send("Saved name: " + context.getData().getString("name"));
 *     }
 * }
 * }</pre>
 */
public abstract class UIParentComponent extends UIComponent
{
    public List<UIComponent> children = new ArrayList<UIComponent>();

    /**
     * Get the mutable list of child components contained in this parent
     * component. Changes to the returned list directly affect the component's
     * children.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var column = ui.column(4, 10);
     *
     *     column.label("First");
     *     column.label("Second");
     *
     *     var children = column.getCurrent().getChildComponents();
     *
     *     c.send("Column has " + children.size() + " child component(s)");
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var column = ui.column(4, 10);
     *
     *     column.label("First");
     *     column.label("Second");
     *
     *     var children = column.getCurrent().getChildComponents();
     *
     *     c.send("Column has " + children.size() + " child component(s)");
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return live list of child components
     */
    @Override
    @DiscardMethod
    public List<UIComponent> getChildComponents()
    {
        return this.children;
    }

    private static final ThreadLocal<Boolean> SERIALIZE_OWN_ONLY = ThreadLocal.withInitial(() -> Boolean.FALSE);

    /**
     * Serialize this parent component's own properties without its children.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var column = ui.column(4, 10);
     *
     *     column.label("First");
     *     var tag = column.getCurrent().serializeOwnNBT();
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @return NBT compound with this parent's own properties only
     */
    @Override
    @DiscardMethod
    public NbtCompound serializeOwnNBT()
    {
        Boolean previous = SERIALIZE_OWN_ONLY.get();

        SERIALIZE_OWN_ONLY.set(Boolean.TRUE);

        try
        {
            return this.serializeNBT();
        }
        finally
        {
            SERIALIZE_OWN_ONLY.set(previous);
        }
    }

    /**
     * Serialize this parent component and all of its child components into the
     * given NBT compound. Child components are written as a {@code "Components"}
     * list, with each child's type stored under its {@code "Type"} key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var column = ui.column(4, 10);
     *     var tag = mappet.createCompound();
     *
     *     column.label("First");
     *     column.label("Second");
     *     column.getCurrent().serializeNBT(tag.getNbtCompound());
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

        if (SERIALIZE_OWN_ONLY.get())
        {
            return;
        }

        NbtList list = new NbtList();

        for (UIComponent component : this.children)
        {
            NbtCompound componentTag = component.serializeNBT();

            componentTag.putString("Type", UIComponentRegistry.getType(component));
            list.add(componentTag);
        }

        tag.put("Components", list);
    }

    /**
     * Deserialize this parent component and its child components from the given
     * NBT compound. Children are recreated from the {@code "Components"} list
     * and appended to this component's child list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var source = mappet.createUI(c, "handler").column(4, 10);
     *     var tag = mappet.createCompound();
     *
     *     source.label("First");
     *     source.label("Second");
     *     source.getCurrent().serializeNBT(tag.getNbtCompound());
     *
     *     var ui = mappet.createUI(c, "handler").background();
     *     var column = ui.column(4, 10);
     *
     *     column.getCurrent().deserializeNBT(tag.getNbtCompound());
     *     c.send("Restored children: " + column.getCurrent().getChildComponents().size());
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

        NbtList list = tag.getList("Components", Constants.NBT.TAG_COMPOUND);

        for (int i = 0, c = list.size(); i < c; i++)
        {
            NbtCompound componentTag = list.getCompound(i);
            UIComponent component = UIComponentRegistry.create(componentTag.getString("Type"));

            if (component != null)
            {
                component.deserializeNBT(componentTag);
                this.children.add(component);
            }
        }
    }
}
