package mchorse.mappet.api.scripts.user.items;

import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.item.ItemStack;

import java.util.List;
import java.util.Map;

/**
 * This interface represents an item stack
 */
public interface IScriptItemStack
{
    /**
     * Get MinecraftClient item stack instance. <b>BEWARE:</b> you need to know the MCP
     * mappings in order to directly call methods on this instance!
     */
    public ItemStack getMinecraftItemStack();

    /**
     * Whether this item is empty.
     */
    public boolean isEmpty();

    /**
     * Get item stack's item.
     */
    public IScriptItem getItem();

    /**
     * Get a copy of item stack.
     */
    public IScriptItemStack copy();

    /**
     * Get item stack's maximum size.
     */
    public int getMaxCount();

    /**
     * Get item stack's count.
     */
    public int getCount();

    /**
     * Set item stack's count.
     */
    public void setCount(int count);

    /**
     * Get item stack's meta.
     */
    public int getMeta();

    /**
     * Set item stack's meta.
     */
    public void setMeta(int meta);

    /**
     * Check whether an item stack has an NBT compound tag.
     */
    public boolean hasData();

    /**
     * Get item stack's NBT compound tag, creating it on the stack if it doesn't
     * exist yet. Changes made to the returned compound are saved on the stack.
     */
    public INBTCompound getData();

    /**
     * Get the stack's NBT compound, creating it if necessary (alias of
     * {@link #getData()}).
     */
    public default INBTCompound getOrCreateData()
    {
        return this.getData();
    }

    /**
     * Replace item stack's NBT compound tag.
     */
    public void setData(INBTCompound tag);

    /**
     * Remove all NBT data from the item stack.
     */
    public void clearData();

    /**
     * Get the damage value of a damageable item stack.
     */
    public int getDamage();

    /**
     * Set the damage value of the item stack.
     */
    public void setDamage(int damage);

    /**
     * Get maximum damage of this item stack.
     */
    public int getMaxDamage();

    /**
     * Whether this item stack can take durability damage.
     */
    public boolean isDamageable();

    /**
     * Serialize item stack to an NBT compound.
     */
    public INBTCompound serialize();

    /**
     * Get display name of the item stack.
     */
    public String getDisplayName();

    /**
     * Set display name of the item stack.
     */
    public void setDisplayName(String name);

    /**
     * Get lore of the item stack.
     */
    public String getLore(int index);

    /**
     * Get all lore lines of the item stack as a list.
     */
    public List<String> getLoreList();

    /**
     * Set lore of the item stack.
     */
    public void setLore(int index, String lore);

    /**
     * Add a lore line to the item stack.
     */
    public void addLore(String lore);

    /**
     * Remove all lore lines from the item stack.
     */
    public void clearAllLores();

    /**
     * Remove a lore line from the item stack.
     */
    public void clearLore(int index);

    /**
     * Replace all lore lines of the item stack with the given list.
     */
    public void setLoreList(List<String> lore);

    /**
     * Check whether the item stack has at least one lore line.
     */
    public boolean hasLore();

    /**
     * Clear all enchantments from the item stack.
     */
    public void clearAllEnchantments();

    /**
     * Get the level of the given enchantment on this stack, or 0 if absent.
     */
    public int getEnchantmentLevel(String enchantmentId);

    /**
     * Check whether this stack has the given enchantment.
     */
    public boolean hasEnchantment(String enchantmentId);

    /**
     * Get a map of enchantment IDs to their levels on this stack.
     */
    public Map<String, Integer> getEnchantments();

    /**
     * Get all enchantment IDs present on this stack as a list.
     */
    public List<String> getEnchantmentIds();

    /**
     * Add or replace an enchantment on this stack. Level 0 or less removes it.
     */
    public void addEnchantment(String enchantmentId, int level);

    /**
     * Replace all enchantments on this stack with the given map of IDs to levels.
     */
    public void setEnchantments(Map<String, Integer> enchantments);

    /**
     * Remove an enchantment from this stack.
     */
    public void removeEnchantment(String enchantmentId);

    /**
     * Get the custom model data of this stack, or -1 if it isn't set.
     */
    public int getCustomModelData();

    /**
     * Set the custom model data of this stack. Negative values clear it.
     */
    public void setCustomModelData(int data);

    /**
     * Remove custom model data from this stack.
     */
    public void clearCustomModelData();

    /**
     * Get a list of all blocks the item stack can destroy.
     */
    public List<String> getCanDestroyBlocks();

    /**
     * Add a block that the item stack can destroy.
     */
    public void addCanDestroyBlock(String block);

    /**
     * Clear all blocks that the item stack can destroy.
     */
    public void clearAllCanDestroyBlocks();

    /**
     * Clear a block that the item stack can destroy.
     */
    public void clearCanDestroyBlock(String block);

    /**
     * Get a list of all blocks the item stack can place on.
     */
    public List<String> getCanPlaceOnBlocks();

    /**
     * Add a block that the item stack can place on.
     */
    public void addCanPlaceOnBlock(String block);

    /**
     * Clear all blocks that the item stack can place on.
     */
    public void clearAllCanPlaceOnBlocks();

    /**
     * Clear a block that the item stack can place on.
     */
    public void clearCanPlaceOnBlock(String block);

    /**
     * Get repair cost of the item stack.
     */
    public int getRepairCost();

    /**
     * Set repair cost of the item stack.
     */
    public void setRepairCost(int cost);

    /**
     * Check if an item stack is unbreakable.
     */
    public boolean isUnbreakable();

    /**
     * Set whether an item stack is unbreakable or not.
     */
    public void setUnbreakable(boolean unbreakable);

    /**
     * Add/remove more items to the stack.
     */
    public void add(int amount);

    /**
     * Check if this item stack is equal to another item stack.
     */
    public boolean equals(ScriptItemStack other);

    /**
     * Check if this item stack is equal to another item stack implementation.
     * Null-safe.
     */
    public boolean equals(IScriptItemStack other);

    /**
     * Get a custom item state property value from this stack (for items with
     * state properties configured in the item editor), or null when the item
     * has no such property.
     *
     * <pre>{@code
     *    var stack = c.getValue("item_stack");
     *
     *    if (stack.getItemState("energy") === "0")
     *    {
     *        stack.setItemState("energy", "1");
     *    }
     * }</pre>
     */
    public String getItemState(String property);

    /**
     * Set a custom item state property value on this stack. Returns false when
     * the item has no such property or the value is invalid.
     */
    public boolean setItemState(String property, Object value);

    /** Get the custom item definition ID for this stack, or null. */
    public String getCustomItemId();

    /** Get all custom item state properties as a map. */
    public Map<String, String> getItemStates();

    /** Check whether this custom item stack has the given state property. */
    public boolean hasItemState(String property);

    /** Reset the given state property to its default value. */
    public void resetItemState(String property);
}