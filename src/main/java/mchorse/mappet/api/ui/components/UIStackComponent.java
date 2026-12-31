package mchorse.mappet.api.ui.components;

import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.api.ui.utils.DiscardMethod;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiSlotElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Item stack (slot) UI component.
 *
 * <p>This component allows users to input an item stack. The value that gets written
 * to UI context's data (if ID is present) is an NBT compound tag.</p>
 *
 * <p>This component can be created using {@link IMappetUIBuilder#item()} method.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        var ui = mappet.createUI(c, "handler").background();
 *        var stack = ui.item().id("stack").tooltip("To dupe an item, please pick that item.");
 *
 *        stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
 *        c.getSubject().openUI(ui);
 *    }
 *
 *    function handler(c)
 *    {
 *        var uiContext = c.getSubject().getUIContext();
 *        var data = uiContext.getData();
 *
 *        if (uiContext.getLast() === "stack")
 *        {
 *            var item = mappet.createItem(data.getCompound("stack"));
 *            var pos = c.getSubject().getPosition();
 *
 *            c.getWorld().dropItemStack(item, pos.x, pos.y + 2, pos.z);
 *
 *            // Item stack UI component also includes the slot from which
 *            // item was picked from player's inventory. -1 means it was
 *            // picked from elsewhere (from search or pasted into the
 *            // field)
 *            var slot = data.getInt("stack.slot");
 *
 *            if (slot >= 0)
 *            {
 *                // When slot isn't -1, you can access it from player's inventory
 *                var corresponding = c.getSubject().getInventory().getStack(slot);
 *
 *                c.send("Item " + corresponding.getMinecraftItemStack() + " was taken from slot " + slot);
 *            }
 *        }
 *    }
 * }</pre>
 */
public class UIStackComponent extends UIComponent
{
    public ItemStack stack = ItemStack.EMPTY;

    /**
     * Set the item displayed in this slot component from a script item stack.
     * Passing {@code null} clears the slot. Returns this component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var stack = ui.item().id("stack").tooltip("An exhibit D.", 1);
     *
     *        stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     *        stack.stack(mappet.createItem("minecraft:diamond_sword"));
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var stack = ui.item().id("stack").tooltip("An exhibit D.", 1);
     *
     *        stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     *        stack.stack(mappet.createItem("minecraft:diamond_sword"));
     *        c.getClient().openUI(ui);
     *    }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param stack item stack to display, or {@code null} to clear the slot
     * @return this component
     */
    public UIStackComponent stack(IScriptItemStack stack)
    {
        return this.stack(stack == null ? null : stack.getMinecraftItemStack());
    }

    /**
     * Client-script overload accepting a client-side item stack wrapper.
     * Displays the given local item stack in this slot component. Passing
     * {@code null} clears the slot. Returns this component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var stack = ui.item().id("slot");
     *
     *     stack.stack(c.getPlayer().getMainItem());
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var stack = ui.item().id("slot");
     *
     *     stack.stack(c.getPlayer().getMainItem());
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param stack item stack to display, or {@code null} to clear the slot
     * @return this component
     */
    public UIStackComponent stack(mchorse.mappet.api.scripts.client.user.IScriptItemStack stack)
    {
        return this.stack(stack == null ? null : stack.getMinecraftItemStack());
    }

    /**
     * Set the item displayed in this slot component from a raw Minecraft item
     * stack. The stack is copied; passing {@code null} clears the slot. See
     * also {@link #stack(IScriptItemStack)}. Returns this component for chaining.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var stack = ui.item().id("stack");
     *
     *     stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     *     stack.stack(mappet.createItem("minecraft:diamond").getMinecraftItemStack());
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var stack = ui.item().id("stack");
     *
     *     stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     *     stack.stack(mappet.createItem("minecraft:diamond").getMinecraftItemStack());
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param stack Minecraft item stack to display, or {@code null} to clear
     * @return this component
     */
    public UIStackComponent stack(ItemStack stack)
    {
        this.change("Stack");

        this.stack = stack == null ? ItemStack.EMPTY : stack.copy();

        return this;
    }

    @Override
    @DiscardMethod
    protected int getDefaultUpdateDelay()
    {
        return UIComponent.DELAY;
    }

    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    protected void applyProperty(UIContext context, String key, GuiElement element)
    {
        super.applyProperty(context, key, element);

        if (key.equals("Stack"))
        {
            ((GuiSlotElement) element).setStack(this.stack);
        }
    }

    /**
     * Create the client-side item slot GUI element for the given Minecraft
     * client and UI context. When the component has an ID, selecting an item
     * writes its NBT under the component's ID and the source inventory slot
     * index under {@code id + ".slot"} in the context data. You normally create
     * stack components through {@link IMappetUIBuilder#item()}.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var stack = ui.item().id("stack");
     *
     *     stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     *     stack.stack(mappet.createItem("minecraft:diamond_sword"));
     *     c.getSubject().openUI(ui);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var stack = ui.item().id("stack");
     *
     *     stack.rxy(0.5, 0.5).wh(24, 24).anchor(0.5);
     *     stack.stack(mappet.createItem("minecraft:diamond_sword"));
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param client Minecraft client instance
     * @param context UI context used to apply this component's properties
     * @return created GUI element
     */
    @Override
    @DiscardMethod
    @Environment(EnvType.CLIENT)
    public GuiElement create(Object client, UIContext context)
    {
        MinecraftClient mc = (MinecraftClient) client;
        final GuiSlotElement element = new GuiSlotElement(mc, 0, null);


        element.callback = this.id.isEmpty() ? null : (stack) ->
        {
            context.data.put(this.id, mchorse.mappet.compat.NbtCompat.write(stack));
            context.data.putInt(this.id + ".slot", element.lastSlot);
            context.dirty(this.id, this.updateDelay);
        };
        element.setStack(this.stack);
        element.drawDisabled = false;

        return this.apply(element, context);
    }

    /**
     * Write this component's current item stack into the given NBT compound
     * under the component's ID when the ID is not empty. Used to populate the
     * initial UI context data before the screen is opened.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var stack = ui.item();
     *     var tag = mappet.createCompound();
     *
     *     stack.id("stack");
     *     stack.stack(mappet.createItem("minecraft:diamond"));
     *     stack.populateData(tag.getNbtCompound());
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param tag NBT compound to write component data into
     */
    @Override
    @DiscardMethod
    public void populateData(NbtCompound tag)
    {
        super.populateData(tag);

        if (!this.id.isEmpty())
        {
            tag.put(this.id, mchorse.mappet.compat.NbtCompat.write(this.stack));
        }
    }

    /**
     * Serialize this stack component and its current item stack into the given
     * NBT compound. The item stack is stored under the {@code "Stack"} key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var stack = ui.item();
     *     var tag = mappet.createCompound();
     *
     *     stack.id("stack");
     *     stack.stack(mappet.createItem("minecraft:diamond"));
     *     stack.serializeNBT(tag.getNbtCompound());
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

        tag.put("Stack", mchorse.mappet.compat.NbtCompat.write(this.stack));
    }

    /**
     * Load this stack component's item stack from the {@code "Stack"} compound
     * in the given NBT data when that key is present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler");
     *     var stack = ui.item();
     *     var tag = mappet.createCompound();
     *
     *     stack.stack(mappet.createItem("minecraft:diamond"));
     *     stack.serializeNBT(tag.getNbtCompound());
     *
     *     var copy = ui.item();
     *
     *     copy.deserializeNBT(tag.getNbtCompound());
     *     c.send("Loaded item count: " + copy.stack.getCount());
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

        if (tag.contains("Stack"))
        {
            this.stack = ItemStack.fromNbt(tag.getCompound("Stack"));
        }
    }
}
