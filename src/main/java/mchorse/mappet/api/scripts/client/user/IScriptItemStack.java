package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.items.IScriptItem;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.item.ItemStack;

/**
 * Client-safe view of an item stack. It only reads the local item copy.
 *
 * <p>Obtained from the local player's hand or inventory, for example through
 * {@code c.getPlayer().getMainItem()} or {@code inventory.getStack(index)}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var stack = c.getPlayer().getMainItem();
 *
 *     if (stack.isEmpty())
 *     {
 *         c.send("You are not holding any item");
 *         return;
 *     }
 *
 *     c.send("Holding " + stack.getDisplayName() + " x" + stack.getCount());
 *     c.send("Durability: " + stack.getMeta() + "/" + stack.getMaxDamage() + ", NBT: " + stack.getData().stringify());
 * }
 * }</pre>
 */
public interface IScriptItemStack
{
    /**
     * Direct Minecraft item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getPlayer().getMainItem();
     *     var vanilla = stack.getMinecraftItemStack();
     *
     *     c.send("Vanilla stack: " + vanilla);
     * }
     * }</pre>
     *
     * @return underlying Minecraft item stack
     */
    ItemStack getMinecraftItemStack();

    /**
     * Item type.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getPlayer().getMainItem();
     *     var item = stack.getItem();
     *
     *     c.send("Holding: " + item.getId());
     * }
     * }</pre>
     *
     * @return script item representing this stack's item
     */
    IScriptItem getItem();

    /**
     * Localized item name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getPlayer().getMainItem();
     *
     *     c.send("Item: " + stack.getDisplayName());
     * }
     * }</pre>
     *
     * @return localized display name of the item
     */
    String getDisplayName();

    /**
     * Get the number of items in this stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getPlayer().getMainItem();
     *
     *     c.send("Held amount: " + stack.getCount());
     * }
     * }</pre>
     *
     * @return number of items in this stack
     */
    int getCount();

    /**
     * Get the maximum stack size of this item.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getPlayer().getMainItem();
     *
     *     c.send("Max stack size: " + stack.getMaxCount());
     * }
     * }</pre>
     *
     * @return maximum stack size
     */
    int getMaxCount();

    /**
     * Get the item's metadata/damage value.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getPlayer().getMainItem();
     *
     *     c.send("Metadata: " + stack.getMeta());
     * }
     * }</pre>
     *
     * @return item metadata/damage value
     */
    int getMeta();

    /**
     * Get the maximum durability of this item, or 0 when it isn't damageable.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getPlayer().getMainItem();
     *
     *     c.send("Durability: " + stack.getMeta() + "/" + stack.getMaxDamage());
     * }
     * }</pre>
     *
     * @return maximum durability of this item
     */
    int getMaxDamage();

    /**
     * Check whether this stack contains no item.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getPlayer().getMainItem();
     *
     *     if (stack.isEmpty())
     *     {
     *         c.send("You are not holding any item");
     *     }
     * }
     * }</pre>
     *
     * @return true when this stack is empty
     */
    boolean isEmpty();

    /**
     * Check whether this item can take durability damage.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getPlayer().getMainItem();
     *
     *     c.send("Damageable: " + stack.isDamageable());
     * }
     * }</pre>
     *
     * @return true when the item is damageable
     */
    boolean isDamageable();

    /**
     * Whether the item can't take durability damage.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getPlayer().getMainItem();
     *
     *     c.send("Unbreakable: " + stack.isUnbreakable());
     * }
     * }</pre>
     *
     * @return true when the item is unbreakable
     */
    boolean isUnbreakable();

    /**
     * Get the item's repair cost (anvil prior work penalty).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getPlayer().getMainItem();
     *
     *     c.send("Repair cost: " + stack.getRepairCost());
     * }
     * }</pre>
     *
     * @return repair cost of this item stack
     */
    int getRepairCost();

    /**
     * Item NBT data, or an empty compound if the item has no NBT.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getPlayer().getMainItem();
     *
     *     c.send("NBT: " + stack.getData().stringify());
     * }
     * }</pre>
     *
     * @return copy of this item stack's NBT data
     */
    INBTCompound getData();
}
