package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.item.ItemStack;

/**
 * Client-safe view of an item stack. It only reads the local item copy.
 */
public interface IScriptItemStack
{
    /** Direct Minecraft item stack. */
    ItemStack getMinecraftItemStack();

    /** Item registry ID, e.g. {@code minecraft:stone}. */
    String getItemId();

    /** Localized item name. */
    String getName();

    int getCount();

    int getMaxCount();

    int getDamage();

    int getMaxDamage();

    boolean isEmpty();

    boolean isDamageable();

    /** Item NBT data, or an empty compound if the item has no NBT. */
    INBTCompound getNBT();
}
