package mchorse.mappet.api.expressions.functions.inventory;

import mchorse.mclib.math.IValue;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.registry.Registries;

public class InventoryHas extends InventoryFunction
{
    public static boolean compareItemById(String id, ItemStack stack)
    {
        return Registries.ITEM.getId(stack.getItem()).toString().equals(id);
    }

    public static boolean compareInventory(String id, DefaultedList<ItemStack> inventory)
    {
        for (ItemStack stack : inventory)
        {
            if (stack.isEmpty())
            {
                continue;
            }

            if (compareItemById(id, stack))
            {
                return true;
            }
        }

        return false;
    }

    public InventoryHas(IValue[] values, String name) throws Exception
    {
        super(values, name);
    }

    @Override
    protected boolean isTrue(String id, PlayerEntity player)
    {
        return compareInventory(id, player.getInventory().main);
    }
}
