package mchorse.mappet.api.scripts.client.user;

import net.minecraft.inventory.Inventory;

/**
 * Client-safe view of a local inventory. Changes affect only the local copy.
 *
 * <p>Obtain it from the local player with {@code c.getPlayer().getInventory()}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var inventory = c.getPlayer().getInventory();
 *     var first = inventory.getStack(0);
 *
 *     if (!first.isEmpty())
 *     {
 *         inventory.setStack(1, first);
 *         inventory.setStack(0, null);
 *     }
 *
 *     c.send("Inventory " + inventory.getName() + ": " + inventory.size() + " slots, empty: " + inventory.isEmpty());
 * }
 * }</pre>
 */
public interface IScriptInventory
{
    /**
     * Get the underlying Minecraft inventory instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var minecraftInventory = inventory.getMinecraftInventory();
     *
     *     c.send("Slots: " + minecraftInventory.size());
     * }
     * }</pre>
     *
     * @return underlying Minecraft inventory
     */
    Inventory getMinecraftInventory();

    /**
     * Whether this inventory has no items in any slot.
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
     * @return true when every slot is empty
     */
    boolean isEmpty();

    /**
     * Get the total number of slots in this inventory.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     c.send("Inventory size: " + inventory.size());
     * }
     * }</pre>
     *
     * @return number of slots
     */
    int size();

    /**
     * Get the item stack in the given slot, or an empty stack when the index
     * is out of bounds.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var stack = inventory.getStack(0);
     *
     *     if (!stack.isEmpty())
     *     {
     *         c.send("First slot: " + stack.getDisplayName() + " x" + stack.getCount());
     *     }
     * }
     * }</pre>
     *
     * @param index zero-based slot index
     * @return item stack in the slot, or an empty stack
     */
    IScriptItemStack getStack(int index);

    /**
     * Remove and return the item stack in the given slot. Returns an empty
     * stack when the index is out of bounds.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var removed = inventory.removeStack(0);
     *
     *     if (!removed.isEmpty())
     *     {
     *         c.send("Removed " + removed.getDisplayName());
     *     }
     * }
     * }</pre>
     *
     * @param index zero-based slot index
     * @return removed item stack, or an empty stack
     */
    IScriptItemStack removeStack(int index);

    /**
     * Replace the item stack in the given slot. Passing null clears the slot.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *     var stack = inventory.getStack(0);
     *
     *     inventory.setStack(1, stack);
     *     inventory.setStack(0, null);
     * }
     * }</pre>
     *
     * @param index zero-based slot index
     * @param stack item stack to place, or null to clear the slot
     */
    void setStack(int index, IScriptItemStack stack);

    /**
     * Remove all item stacks from this inventory.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     inventory.clear();
     *     c.send("Inventory cleared");
     * }
     * }</pre>
     */
    void clear();

    /**
     * Get the display name of this inventory.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var inventory = c.getPlayer().getInventory();
     *
     *     c.send("Inventory: " + inventory.getName());
     * }
     * }</pre>
     *
     * @return inventory display name
     */
    String getName();
}
