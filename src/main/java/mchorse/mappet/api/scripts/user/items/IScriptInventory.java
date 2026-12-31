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
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var vanilla = inventory.getMinecraftInventory();
     *
     *     c.send("Vanilla inventory: " + vanilla);
     * }
     * }</pre>
     *
     * @return underlying Minecraft inventory
     */
    public Inventory getMinecraftInventory();

    /**
     * Check whether this inventory is empty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     if (inventory.isEmpty())
     *     {
     *         c.send("Your inventory is empty");
     *     }
     * }
     * }</pre>
     *
     * @return true if all slots are empty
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
     *
     * @return number of slots in this inventory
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
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var remainder = inventory.insert(mappet.createItem("minecraft:diamond", 10));
     *
     *     c.send("Items that didn't fit: " + remainder.getCount());
     * }
     * }</pre>
     *
     * @param stack stack to insert
     * @return the remainder that did not fit, or an empty stack.
     */
    public IScriptItemStack insert(IScriptItemStack stack);

    /**
     * Alias for {@link #insert(IScriptItemStack)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     inventory.addStack(mappet.createItem("minecraft:bread", 5));
     * }
     * }</pre>
     *
     * @param stack stack to insert
     * @return the remainder that did not fit, or an empty stack.
     */
    public default IScriptItemStack addStack(IScriptItemStack stack)
    {
        return this.insert(stack);
    }

    /**
     * Count total number of items matching the given stack (item type and NBT).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var diamonds = mappet.createItem("minecraft:diamond");
     *
     *     c.send("Diamonds: " + inventory.count(diamonds));
     * }
     * }</pre>
     *
     * @param stack stack whose item type and NBT are counted
     * @return total number of matching items
     */
    public int count(IScriptItemStack stack);

    /**
     * Count total number of items with the given registry ID, for example
     * {@code "minecraft:diamond"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     c.send("Diamonds: " + inventory.count("minecraft:diamond"));
     * }
     * }</pre>
     *
     * @param itemId item registry ID
     * @return total number of items with this ID
     */
    public int count(String itemId);

    /**
     * Alias for {@link #count(IScriptItemStack)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var diamonds = mappet.createItem("minecraft:diamond");
     *
     *     c.send("Diamonds: " + inventory.getStackCount(diamonds));
     * }
     * }</pre>
     *
     * @param stack stack whose item type and NBT are counted
     * @return total number of matching items
     */
    public default int getStackCount(IScriptItemStack stack)
    {
        return this.count(stack);
    }

    /**
     * Get the number of items in a specific slot, or 0 if the slot is invalid
     * or empty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     c.send("Items in slot 0: " + inventory.getStackCount(0));
     * }
     * }</pre>
     *
     * @param index slot index
     * @return number of items in the slot
     */
    public int getStackCount(int index);

    /**
     * Check whether the inventory contains at least the given amount of items
     * matching the stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var diamonds = mappet.createItem("minecraft:diamond");
     *
     *     if (inventory.has(diamonds, 5))
     *     {
     *         c.send("You have at least 5 diamonds");
     *     }
     * }
     * }</pre>
     *
     * @param stack stack whose item type and NBT are counted
     * @param amount minimum amount required
     * @return true if enough matching items are present
     */
    public boolean has(IScriptItemStack stack, int amount);

    /**
     * Alias for {@link #has(IScriptItemStack, int)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var diamonds = mappet.createItem("minecraft:diamond");
     *
     *     if (inventory.contains(diamonds, 5))
     *     {
     *         c.send("You have at least 5 diamonds");
     *     }
     * }
     * }</pre>
     *
     * @param stack stack whose item type and NBT are counted
     * @param amount minimum amount required
     * @return true if enough matching items are present
     */
    public default boolean contains(IScriptItemStack stack, int amount)
    {
        return this.has(stack, amount);
    }

    /**
     * Check whether the inventory contains at least the given amount of items
     * with the given registry ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     if (inventory.contains("minecraft:diamond", 5))
     *     {
     *         c.send("You have at least 5 diamonds");
     *     }
     * }
     * }</pre>
     *
     * @param itemId item registry ID
     * @param amount minimum amount required
     * @return true if enough items with this ID are present
     */
    public default boolean contains(String itemId, int amount)
    {
        return this.count(itemId) >= amount;
    }

    /**
     * Check whether the inventory contains at least one item matching the stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     if (inventory.hasItem(mappet.createItem("minecraft:diamond")))
     *     {
     *         c.send("You have a diamond");
     *     }
     * }
     * }</pre>
     *
     * @param stack stack to look for
     * @return true if at least one matching item is present
     */
    public default boolean hasItem(IScriptItemStack stack)
    {
        return stack != null && !stack.isEmpty() && this.has(stack, 1);
    }

    /**
     * Check whether the inventory contains at least one item with the given
     * registry ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     if (inventory.hasItem("minecraft:diamond"))
     *     {
     *         c.send("You have a diamond");
     *     }
     * }
     * }</pre>
     *
     * @param itemId item registry ID
     * @return true if at least one item with this ID is present
     */
    public default boolean hasItem(String itemId)
    {
        return this.count(itemId) > 0;
    }

    /**
     * Find the first slot containing an item matching the stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var slot = inventory.find(mappet.createItem("minecraft:diamond"));
     *
     *     if (slot >= 0)
     *     {
     *         c.send("First diamond is in slot " + slot);
     *     }
     * }
     * }</pre>
     *
     * @param stack stack to look for
     * @return slot index or -1 if not found.
     */
    public int find(IScriptItemStack stack);

    /**
     * Remove up to the given amount of items from a specific slot.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var removed = inventory.remove(0, 16);
     *
     *     c.send("Removed " + removed.getCount() + " items from slot 0");
     * }
     * }</pre>
     *
     * @param index slot index
     * @param amount maximum number of items to remove
     * @return the removed stack, or an empty stack.
     */
    public IScriptItemStack remove(int index, int amount);

    /**
     * Alias for {@link #remove(int, int)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var removed = inventory.removeFromSlot(0, 1);
     *
     *     c.send("Removed: " + removed.getDisplayName());
     * }
     * }</pre>
     *
     * @param index slot index
     * @param amount maximum number of items to remove
     * @return the removed stack, or an empty stack.
     */
    public default IScriptItemStack removeFromSlot(int index, int amount)
    {
        return this.remove(index, amount);
    }

    /**
     * Find and remove up to the given amount of items matching the stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var removed = inventory.remove(mappet.createItem("minecraft:diamond"), 3);
     *
     *     c.send("Removed diamonds: " + removed.getCount());
     * }
     * }</pre>
     *
     * @param stack stack to look for
     * @param amount maximum number of items to remove
     * @return the removed stack, or an empty stack.
     */
    public IScriptItemStack remove(IScriptItemStack stack, int amount);

    /**
     * Alias for {@link #remove(IScriptItemStack, int)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var removed = inventory.removeItem(mappet.createItem("minecraft:diamond"), 3);
     *
     *     c.send("Removed diamonds: " + removed.getCount());
     * }
     * }</pre>
     *
     * @param stack stack to look for
     * @param amount maximum number of items to remove
     * @return the removed stack, or an empty stack.
     */
    public default IScriptItemStack removeItem(IScriptItemStack stack, int amount)
    {
        return this.remove(stack, amount);
    }

    /**
     * Find and remove up to the given amount of items with the given registry ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var removed = inventory.removeItem("minecraft:diamond", 3);
     *
     *     c.send("Removed " + removed + " diamonds");
     * }
     * }</pre>
     *
     * @param itemId item registry ID
     * @param amount maximum number of items to remove
     * @return the number of items actually removed.
     */
    public int removeItem(String itemId, int amount);

    /**
     * Swap the contents of two slots.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     if (inventory.swapSlots(0, 8))
     *     {
     *         c.send("Swapped slots 0 and 8");
     *     }
     * }
     * }</pre>
     *
     * @param indexA first slot index
     * @param indexB second slot index
     * @return whether the slots were valid and swapped.
     */
    public boolean swapSlots(int indexA, int indexB);

    /**
     * Alias for {@link #swapSlots(int, int)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     if (inventory.swap(0, 8))
     *     {
     *         c.send("Swapped slots 0 and 8");
     *     }
     * }
     * }</pre>
     *
     * @param indexA first slot index
     * @param indexB second slot index
     * @return whether the slots were valid and swapped.
     */
    public default boolean swap(int indexA, int indexB)
    {
        return this.swapSlots(indexA, indexB);
    }

    /**
     * Get copies of all slots in this inventory (empty slots are included as
     * empty stacks).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stacks = c.getPlayer().getInventory().getStacks();
     *
     *     for (var i = 0; i < stacks.size(); i++)
     *     {
     *         if (!stacks.get(i).isEmpty())
     *         {
     *             c.send(i + ": " + stacks.get(i).getDisplayName());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return list of copied stacks
     */
    public List<IScriptItemStack> getStacks();

    /**
     * Replace the contents of this inventory with the given stacks. Unused
     * slots are cleared.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ArrayList = Java.type("java.util.ArrayList");
     *     var stacks = new ArrayList();
     *     var inventory = c.getPlayer().getInventory();
     *
     *     stacks.add(mappet.createItem("minecraft:diamond_sword"));
     *     inventory.setStacks(stacks);
     * }
     * }</pre>
     *
     * @param stacks replacement stacks
     */
    public void setStacks(List<IScriptItemStack> stacks);

    /**
     * Move as many items as possible from this inventory into the target.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var source = c.getPlayer().getInventory();
     *     var chest = c.getWorld().getInventory(10, 64, 10);
     *
     *     if (chest !== null)
     *     {
     *         var moved = source.transferTo(chest);
     *
     *         c.send("Moved " + moved + " items into the chest");
     *     }
     * }
     * }</pre>
     *
     * @param target destination inventory
     * @return the number of items moved.
     */
    public int transferTo(IScriptInventory target);

    /**
     * Replace the stack at the given slot.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     inventory.setSlot(0, mappet.createItem("minecraft:diamond_sword"));
     * }
     * }</pre>
     *
     * @param index slot index
     * @param stack stack to place into the slot
     */
    public default void setSlot(int index, IScriptItemStack stack)
    {
        this.setStack(index, stack);
    }

    /**
     * Clear the stack at the given slot.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     inventory.clearSlot(0);
     * }
     * }</pre>
     *
     * @param index slot index
     */
    public default void clearSlot(int index)
    {
        this.setStack(index, null);
    }

    /**
     * Get the inventory size (same as {@link #size()}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     c.send("Inventory size: " + inventory.getSize());
     * }
     * }</pre>
     *
     * @return number of slots in this inventory
     */
    public default int getSize()
    {
        return this.size();
    }

    /* Basic inventory */

    /**
     * Get basic inventory's name. This works only for inventories that support
     * naming, like chests.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     c.send("Inventory name: " + inventory.getName());
     * }
     * }</pre>
     *
     * @return inventory name
     */
    public String getName();

    /**
     * Whether this inventory has a name. This works only for inventories that
     * support naming, like chests.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     c.send("Has custom name: " + inventory.hasCustomName());
     * }
     * }</pre>
     *
     * @return true if the inventory has a custom name
     */
    public boolean hasCustomName();

    /**
     * Set basic inventory's name. This works only for inventories that
     * support naming, like chests.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var chest = c.getWorld().getInventory(10, 64, 10);
     *
     *     if (chest !== null)
     *     {
     *         chest.setName("Loot chest");
     *         c.send("Named chest: " + chest.getName());
     *     }
     * }
     * }</pre>
     *
     * @param name new inventory name
     */
    public void setName(String name);
}
