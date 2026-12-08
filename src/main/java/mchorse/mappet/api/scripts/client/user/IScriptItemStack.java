package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.items.IScriptItem;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.item.ItemStack;

/**
 * Client-safe view of an item stack. It only reads the local item copy.
 */
public interface IScriptItemStack
{
    /** Direct Minecraft item stack. */
    ItemStack getMinecraftItemStack();

    /** Item type. */
    IScriptItem getItem();

    /** Localized item name. */
    String getDisplayName();

    int getCount();

    int getMaxCount();

    int getMeta();

    int getMaxDamage();

    boolean isEmpty();

    boolean isDamageable();

    /** Whether the item can't take durability damage. */
    boolean isUnbreakable();

    int getRepairCost();

    /** Item NBT data, or an empty compound if the item has no NBT. */
    INBTCompound getData();
}
