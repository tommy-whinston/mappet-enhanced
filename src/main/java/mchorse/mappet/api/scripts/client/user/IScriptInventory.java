package mchorse.mappet.api.scripts.client.user;

import net.minecraft.inventory.Inventory;

/**
 * Client-safe view of a local inventory. Changes affect only the local copy.
 */
public interface IScriptInventory
{
    Inventory getMinecraftInventory();

    boolean isEmpty();

    int size();

    IScriptItemStack getStack(int index);

    IScriptItemStack removeStack(int index);

    void setStack(int index, IScriptItemStack stack);

    void clear();

    String getName();
}
