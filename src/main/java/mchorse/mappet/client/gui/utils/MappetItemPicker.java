package mchorse.mappet.client.gui.utils;

import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiSlotElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiInventoryElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;

import java.util.function.Consumer;

/** Opens McLib's inventory/item picker for Mappet editors. */
public final class MappetItemPicker
{
    private MappetItemPicker() {}

    public static void open(MinecraftClient mc, ItemStack current, Consumer<ItemStack> callback)
    {
        GuiContext context = GuiBase.getCurrent();

        if (context == null || context.screen == null)
        {
            return;
        }

        GuiSlotElement slot = new GuiSlotElement(mc, 0, stack ->
        {
            if (callback != null)
            {
                callback.accept(stack == null ? ItemStack.EMPTY : stack.copy());
            }
        });

        slot.setStack(current == null ? ItemStack.EMPTY : current.copy());

        GuiInventoryElement inventory = slot.inventory;
        inventory.flex().wh(220, 150);
        inventory.flex().relative(context.screen.root).xy(0.5F, 0.5F).anchor(0.5F, 0.5F);
        inventory.resize();
        inventory.updateInventory();
        context.screen.root.add(inventory);
    }
}
