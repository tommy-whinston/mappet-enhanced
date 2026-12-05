package mchorse.mappet.utils;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;

public class InventoryUtils
{
    public static boolean areStacksSimilar(ItemStack a, ItemStack b)
    {
        return areStacksSimilar(a, b, false);
    }

    public static boolean areStacksSimilar(ItemStack a, ItemStack b, boolean ignoreNBT)
    {
        if (a.isEmpty() && b.isEmpty())
        {
            return true;
        }

        if (ignoreNBT)
        {
            return a.getItem() == b.getItem();
        }

        if (a.getItem() != b.getItem()) return false;
        net.minecraft.nbt.NbtCompound an = a.getNbt() == null ? null : a.getNbt().copy();
        net.minecraft.nbt.NbtCompound bn = b.getNbt() == null ? null : b.getNbt().copy();
        if (an != null) an.remove("Damage");
        if (bn != null) bn.remove("Damage");
        return java.util.Objects.equals(an, bn);
    }

    public static int countItems(PlayerEntity player, ItemStack target)
    {
        return countItems(player, target, true, false);
    }

    public static int countItems(PlayerEntity player, ItemStack target, boolean stopUponTargetCount, boolean ignoreNBT)
    {
        int count = 0;

        for (int i = 0, c = player.getInventory().size(); i < c; i++)
        {
            ItemStack stack = player.getInventory().getStack(i);

            if (areStacksSimilar(target, stack, ignoreNBT))
            {
                count += stack.getCount();

                if (stopUponTargetCount && count >= target.getCount())
                {
                    return count;
                }
            }
        }

        return count;
    }

    public static int removeItems(PlayerEntity player, ItemStack target, int amount, boolean ignoreNBT)
    {
        int remaining = amount;
        for (int i = 0; i < player.getInventory().size() && remaining > 0; i++)
        {
            ItemStack stack = player.getInventory().getStack(i);
            if (areStacksSimilar(target, stack, ignoreNBT))
            {
                int remove = Math.min(remaining, stack.getCount());
                stack.decrement(remove);
                remaining -= remove;
            }
        }
        player.getInventory().markDirty();
        return amount - remaining;
    }

    public static int countItems(DefaultedList<ItemStack> inventory, ItemStack target, boolean stopUponTargetCount)
    {
        int count = 0;

        for (int i = 0, c = inventory.size(); i < c; i++)
        {
            ItemStack stack = inventory.get(i);

            if (areStacksSimilar(target, stack))
            {
                count += stack.getCount();

                if (stopUponTargetCount && count >= target.getCount())
                {
                    return count;
                }
            }
        }

        return count;
    }
}
