package mchorse.mappet.api.scripts.user.items;

import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import net.minecraft.inventory.Inventory;

import java.util.List;

/**
 * This interface represents an inventory.
 *
 * <p>See {@link IScriptPlayer#getInventory()} and
 * {@link IScriptWorld#getInventory(int, int, int)} for ways to get
 * inventories from player and world, respectively.</p>
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        // Get player's inventory
 *        if (c.getSubject().isPlayer())
 *        {
 *            var inventory = c.getSubject().getInventory();
 *
 *            // Do something with player's inventory
 *        }
 *
 *        // Get chest's inventory in the world
 *        if (c.getWorld().hasInventory(214, 4, 512))
 *        {
 *            var inventory = c.getWorld().getInventory(214, 4, 512);
 *
 *            // Do something with chest's inventory
 *        }
 *    }
 * }</pre>
 */
public interface IScriptInventory
{
    /**
     * Get MinecraftClient inventory instance. <b>BEWARE:</b> you need to know the MCP
     * mappings in order to directly call methods on this instance!
     */
    public Inventory getMinecraftInventory();

    /**
     * Check whether this inventory is empty.
     */
    public boolean isEmpty();

    /**
     * Return the maximum amount of item stacks in this inventory.
     *
     * <pre>{@code
     *    // Assuming that c.getSubject() is a player
     *    var inventory = c.getSubject().getInventory();
     *    var item = mappet.createItem("minecraft:stick");
     *
     *    for (var i = 0; i < inventory.size(); i++)
     *    {
     *        // We do a little bit of trolling
     *        inventory.setStack(i, item);
     *    }
     * }</pre>
     */
    public int size();

    /**
     * Get stack in slot at given index.
     *
     * <pre>{@code
     *    // Assuming that c.getSubject() is a player
     *    var inventory = c.getSubject().getInventory();
     *    var first = inventory.getStack(0);
     *
     *    if (first.isEmpty())
     *    {
     *        // Give a stick into first player's hotbar slot
     *        inventory.setStack(0, mappet.createItem("minecraft:stick"));
     *    }
     * }</pre>
     *
     * @return an item stack at given index
     */
    public IScriptItemStack getStack(int index);

    /**
     * Remove a stack at given index
     *
     * <pre>{@code
     *    // Assuming that c.getSubject() is a player
     *    var inventory = c.getSubject().getInventory();
     *    var first = inventory.removeStack(0);
     *
     *    if (first.isEmpty())
     *    {
     *        c.getSubject().send("Oh... you had nothing...");
     *    }
     *    else
     *    {
     *        c.getSubject().send("Ha-ha, I stole your " + first.getItem().getId());
     *    }
     * }</pre>
     *
     * @return removed item stack
     */
    public IScriptItemStack removeStack(int index);

    /**
     * Replace given stack at index.
     *
     * <pre>{@code
     *    // Assuming that c.getSubject() is a player
     *    var inventory = c.getSubject().getInventory();
     *
     *    inventory.setStack(4, mappet.createItem("minecraft:diamond_sword"));
     * }</pre>
     */
    public void setStack(int index, IScriptItemStack stack);

    /**
     * Empty the inventory.
     *
     * <pre>{@code
     *    // Assuming that c.getSubject() is a player
     *    c.getSubject().getInventory().clear();
     * }</pre>
     */
    public void clear();

    /**
     * Insert as much of the given stack as possible into this inventory.
     *
     * @return the remainder that did not fit, or an empty stack.
     */
    public IScriptItemStack insert(IScriptItemStack stack);

    /**
     * Alias for {@link #insert(IScriptItemStack)}.
     */
    public default IScriptItemStack addStack(IScriptItemStack stack)
    {
        return this.insert(stack);
    }

    /**
     * Count total number of items matching the given stack (item type and NBT).
     */
    public int count(IScriptItemStack stack);

    /**
     * Count total number of items with the given registry ID, for example
     * {@code "minecraft:diamond"}.
     */
    public int count(String itemId);

    /**
     * Alias for {@link #count(IScriptItemStack)}.
     */
    public default int getStackCount(IScriptItemStack stack)
    {
        return this.count(stack);
    }

    /**
     * Get the number of items in a specific slot, or 0 if the slot is invalid
     * or empty.
     */
    public int getStackCount(int index);

    /**
     * Check whether the inventory contains at least the given amount of items
     * matching the stack.
     */
    public boolean has(IScriptItemStack stack, int amount);

    /**
     * Alias for {@link #has(IScriptItemStack, int)}.
     */
    public default boolean contains(IScriptItemStack stack, int amount)
    {
        return this.has(stack, amount);
    }

    /**
     * Check whether the inventory contains at least the given amount of items
     * with the given registry ID.
     */
    public default boolean contains(String itemId, int amount)
    {
        return this.count(itemId) >= amount;
    }

    /**
     * Check whether the inventory contains at least one item matching the stack.
     */
    public default boolean hasItem(IScriptItemStack stack)
    {
        return stack != null && !stack.isEmpty() && this.has(stack, 1);
    }

    /**
     * Check whether the inventory contains at least one item with the given
     * registry ID.
     */
    public default boolean hasItem(String itemId)
    {
        return this.count(itemId) > 0;
    }

    /**
     * Find the first slot containing an item matching the stack.
     *
     * @return slot index or -1 if not found.
     */
    public int find(IScriptItemStack stack);

    /**
     * Remove up to the given amount of items from a specific slot.
     *
     * @return the removed stack, or an empty stack.
     */
    public IScriptItemStack remove(int index, int amount);

    /**
     * Alias for {@link #remove(int, int)}.
     */
    public default IScriptItemStack removeFromSlot(int index, int amount)
    {
        return this.remove(index, amount);
    }

    /**
     * Find and remove up to the given amount of items matching the stack.
     *
     * @return the removed stack, or an empty stack.
     */
    public IScriptItemStack remove(IScriptItemStack stack, int amount);

    /**
     * Alias for {@link #remove(IScriptItemStack, int)}.
     */
    public default IScriptItemStack removeItem(IScriptItemStack stack, int amount)
    {
        return this.remove(stack, amount);
    }

    /**
     * Find and remove up to the given amount of items with the given registry ID.
     *
     * @return the number of items actually removed.
     */
    public int removeItem(String itemId, int amount);

    /**
     * Swap the contents of two slots.
     *
     * @return whether the slots were valid and swapped.
     */
    public boolean swapSlots(int indexA, int indexB);

    /**
     * Alias for {@link #swapSlots(int, int)}.
     */
    public default boolean swap(int indexA, int indexB)
    {
        return this.swapSlots(indexA, indexB);
    }

    /**
     * Get copies of all slots in this inventory (empty slots are included as
     * empty stacks).
     */
    public List<IScriptItemStack> getStacks();

    /**
     * Replace the contents of this inventory with the given stacks. Unused
     * slots are cleared.
     */
    public void setStacks(List<IScriptItemStack> stacks);

    /**
     * Move as many items as possible from this inventory into the target.
     *
     * @return the number of items moved.
     */
    public int transferTo(IScriptInventory target);

    /**
     * Replace the stack at the given slot.
     */
    public default void setSlot(int index, IScriptItemStack stack)
    {
        this.setStack(index, stack);
    }

    /**
     * Clear the stack at the given slot.
     */
    public default void clearSlot(int index)
    {
        this.setStack(index, null);
    }

    /**
     * Get the inventory size (same as {@link #size()}).
     */
    public default int getSize()
    {
        return this.size();
    }

    /* Basic inventory */

    /**
     * Get basic inventory's name. This works only for inventories that support
     * naming, like chests.
     */
    public String getName();

    /**
     * Whether this inventory has a name. This works only for inventories that
     * support naming, like chests.
     */
    public boolean hasCustomName();

    /**
     * Set basic inventory's name. This works only for inventories that
     * support naming, like chests.
     */
    public void setName(String name);
}