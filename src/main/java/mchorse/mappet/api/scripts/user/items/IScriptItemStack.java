package mchorse.mappet.api.scripts.user.items;

import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.item.ItemStack;

import java.util.List;
import java.util.Map;

/**
 * This interface represents an item stack
 *
 * <p>Item stacks can be created with {@code mappet.createItem(...)} or obtained
 * from entities, inventories and containers. They support count and metadata,
 * NBT data, durability, custom names and lore, enchantments, attributes and
 * custom item state properties.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var stack = mappet.createItem("minecraft:diamond_sword");
 *
 *     stack.setDisplayName("Ruby Blade");
 *     stack.addLore("Forged for the arena");
 *     stack.addEnchantment("minecraft:sharpness", 5);
 *     stack.addEnchantment("minecraft:unbreaking", 3);
 *     stack.setUnbreakable(true);
 *     stack.setCustomModelData(12);
 *
 *     c.send("Item: " + stack.getDisplayName() + " x" + stack.getCount()
 *         + ", sharpness " + stack.getEnchantmentLevel("minecraft:sharpness")
 *         + ", unbreakable: " + stack.isUnbreakable());
 * }
 * }</pre>
 */
public interface IScriptItemStack
{
    /**
     * Get MinecraftClient item stack instance. <b>BEWARE:</b> you need to know the MCP
     * mappings in order to directly call methods on this instance!
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *     var vanilla = stack.getMinecraftItemStack();
     *
     *     c.send("Vanilla stack: " + vanilla);
     * }
     * }</pre>
     *
     * @return underlying Minecraft item stack
     */
    public ItemStack getMinecraftItemStack();

    /**
     * Whether this item is empty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     if (stack.isEmpty())
     *     {
     *         c.send("You are not holding any item");
     *     }
     * }
     * }</pre>
     *
     * @return true when this stack contains no item
     */
    public boolean isEmpty();

    /**
     * Get item stack's item.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *     var item = stack.getItem();
     *
     *     c.send("Holding: " + item.getId());
     * }
     * }</pre>
     *
     * @return script item representing this stack's item
     */
    public IScriptItem getItem();

    /**
     * Get a copy of item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var original = c.getSubject().getMainItem();
     *     var copy = original.copy();
     *
     *     copy.setCount(1);
     *     c.send("Original count: " + original.getCount() + ", copy count: " + copy.getCount());
     * }
     * }</pre>
     *
     * @return independent copy of this item stack
     */
    public IScriptItemStack copy();

    /**
     * Get item stack's maximum size.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond");
     *
     *     c.send("Max stack size: " + stack.getMaxCount());
     * }
     * }</pre>
     *
     * @return maximum stack size
     */
    public int getMaxCount();

    /**
     * Get item stack's count.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     c.send("Held amount: " + stack.getCount());
     * }
     * }</pre>
     *
     * @return number of items in this stack
     */
    public int getCount();

    /**
     * Set item stack's count.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond");
     *
     *     stack.setCount(16);
     *     c.send("Count: " + stack.getCount());
     * }
     * }</pre>
     *
     * @param count new item count, clamped between 0 and max stack size
     */
    public void setCount(int count);

    /**
     * Get item stack's meta.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     c.send("Metadata: " + stack.getMeta());
     * }
     * }</pre>
     *
     * @return item metadata/damage value
     */
    public int getMeta();

    /**
     * Set item stack's meta.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *
     *     stack.setMeta(100);
     *     c.send("Damage: " + stack.getMeta());
     * }
     * }</pre>
     *
     * @param meta new metadata/damage value
     */
    public void setMeta(int meta);

    /**
     * Check whether an item stack has an NBT compound tag.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     if (stack.hasData())
     *     {
     *         c.send("NBT: " + stack.getData().stringify());
     *     }
     * }
     * }</pre>
     *
     * @return true when this stack has NBT data
     */
    public boolean hasData();

    /**
     * Get item stack's NBT compound tag, creating it on the stack if it doesn't
     * exist yet. Changes made to the returned compound are saved on the stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *     var data = stack.getData();
     *
     *     data.setString("owner", c.getPlayer().getName());
     *     c.send("NBT: " + stack.getData().stringify());
     * }
     * }</pre>
     *
     * @return this stack's NBT compound
     */
    public INBTCompound getData();

    /**
     * Get the stack's NBT compound, creating it if necessary (alias of
     * {@link #getData()}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *     var data = stack.getOrCreateData();
     *
     *     data.setInt("custom_tag", 1);
     *     c.send("NBT: " + stack.getData().stringify());
     * }
     * }</pre>
     *
     * @return this stack's NBT compound
     */
    public default INBTCompound getOrCreateData()
    {
        return this.getData();
    }

    /**
     * Replace item stack's NBT compound tag.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("rarity", "legendary");
     *     stack.setData(tag);
     *     c.send("NBT: " + stack.getData().stringify());
     * }
     * }</pre>
     *
     * @param tag replacement NBT compound, or {@code null} to remove NBT
     */
    public void setData(INBTCompound tag);

    /**
     * Remove all NBT data from the item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     if (stack.hasData())
     *     {
     *         stack.clearData();
     *         c.send("Cleared item NBT");
     *     }
     * }
     * }</pre>
     */
    public void clearData();

    /**
     * Get the damage value of a damageable item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_pickaxe");
     *
     *     c.send("Damage: " + stack.getDamage() + "/" + stack.getMaxDamage());
     * }
     * }</pre>
     *
     * @return current damage value
     */
    public int getDamage();

    /**
     * Set the damage value of the item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_pickaxe");
     *
     *     stack.setDamage(50);
     *     c.send("Damage: " + stack.getDamage());
     * }
     * }</pre>
     *
     * @param damage new damage value
     */
    public void setDamage(int damage);

    /**
     * Get maximum damage of this item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_pickaxe");
     *
     *     c.send("Max durability: " + stack.getMaxDamage());
     * }
     * }</pre>
     *
     * @return maximum durability/damage value
     */
    public int getMaxDamage();

    /**
     * Whether this item stack can take durability damage.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     if (stack.isDamageable())
     *     {
     *         c.send("This item can lose durability");
     *     }
     * }
     * }</pre>
     *
     * @return true if this item has durability
     */
    public boolean isDamageable();

    /**
     * Serialize item stack to an NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *     var tag = stack.serialize();
     *
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @return NBT representation of this stack
     */
    public INBTCompound serialize();

    /**
     * Get display name of the item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond");
     *
     *     c.send("Name: " + stack.getDisplayName());
     * }
     * }</pre>
     *
     * @return display name
     */
    public String getDisplayName();

    /**
     * Set display name of the item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond");
     *
     *     stack.setDisplayName("Lucky Diamond");
     *     c.send("Renamed to: " + stack.getDisplayName());
     * }
     * }</pre>
     *
     * @param name new display name
     */
    public void setDisplayName(String name);

    /**
     * Get lore of the item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *
     *     stack.addLore("Legendary blade");
     *     c.send("Line 0: " + stack.getLore(0));
     * }
     * }</pre>
     *
     * @param index zero-based lore line index
     * @return lore line at the index, or null when out of bounds
     */
    public String getLore(int index);

    /**
     * Get all lore lines of the item stack as a list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *     var lore = stack.getLoreList();
     *
     *     for (var i = 0; i < lore.size(); i++)
     *     {
     *         c.send(lore.get(i));
     *     }
     * }
     * }</pre>
     *
     * @return list of lore lines
     */
    public List<String> getLoreList();

    /**
     * Set lore of the item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *
     *     stack.addLore("Old line");
     *     stack.setLore(0, "New line");
     *     c.send("Lore: " + stack.getLore(0));
     * }
     * }</pre>
     *
     * @param index zero-based lore line index
     * @param lore new lore line text
     */
    public void setLore(int index, String lore);

    /**
     * Add a lore line to the item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *
     *     stack.addLore("Forged in fire");
     *     c.send("Lore lines: " + stack.getLoreList().size());
     * }
     * }</pre>
     *
     * @param lore lore line text to append
     */
    public void addLore(String lore);

    /**
     * Remove all lore lines from the item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     stack.clearAllLores();
     *     c.send("Has lore: " + stack.hasLore());
     * }
     * }</pre>
     */
    public void clearAllLores();

    /**
     * Remove a lore line from the item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *
     *     stack.addLore("First");
     *     stack.addLore("Second");
     *     stack.clearLore(0);
     *     c.send("Remaining lore lines: " + stack.getLoreList().size());
     * }
     * }</pre>
     *
     * @param index zero-based lore line index
     */
    public void clearLore(int index);

    /**
     * Replace all lore lines of the item stack with the given list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *     var ArrayList = Java.type("java.util.ArrayList");
     *     var lines = new ArrayList();
     *
     *     lines.add("Line 1");
     *     lines.add("Line 2");
     *     stack.setLoreList(lines);
     *     c.send("Lore lines: " + stack.getLoreList().size());
     * }
     * }</pre>
     *
     * @param lore list of lore lines
     */
    public void setLoreList(List<String> lore);

    /**
     * Check whether the item stack has at least one lore line.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     if (stack.hasLore())
     *     {
     *         c.send("First lore line: " + stack.getLore(0));
     *     }
     * }
     * }</pre>
     *
     * @return true if this stack has lore
     */
    public boolean hasLore();

    /**
     * Clear all enchantments from the item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *
     *     stack.addEnchantment("minecraft:sharpness", 5);
     *     stack.clearAllEnchantments();
     *     c.send("Enchantments: " + stack.getEnchantments().size());
     * }
     * }</pre>
     */
    public void clearAllEnchantments();

    /**
     * Get the level of the given enchantment on this stack, or 0 if absent.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *
     *     stack.addEnchantment("minecraft:sharpness", 3);
     *     c.send("Sharpness level: " + stack.getEnchantmentLevel("minecraft:sharpness"));
     * }
     * }</pre>
     *
     * @param enchantmentId enchantment registry ID
     * @return enchantment level, or 0
     */
    public int getEnchantmentLevel(String enchantmentId);

    /**
     * Check whether this stack has the given enchantment.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     if (stack.hasEnchantment("minecraft:unbreaking"))
     *     {
     *         c.send("This item has Unbreaking");
     *     }
     * }
     * }</pre>
     *
     * @param enchantmentId enchantment registry ID
     * @return true if the enchantment is present
     */
    public boolean hasEnchantment(String enchantmentId);

    /**
     * Get a map of enchantment IDs to their levels on this stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *     var enchantments = stack.getEnchantments();
     *
     *     c.send("Enchantments: " + enchantments);
     * }
     * }</pre>
     *
     * @return map of enchantment IDs to levels
     */
    public Map<String, Integer> getEnchantments();

    /**
     * Get all enchantment IDs present on this stack as a list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     c.send("Enchantment IDs: " + stack.getEnchantmentIds());
     * }
     * }</pre>
     *
     * @return list of enchantment IDs
     */
    public List<String> getEnchantmentIds();

    /**
     * Add or replace an enchantment on this stack. Level 0 or less removes it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *
     *     stack.addEnchantment("minecraft:sharpness", 5);
     *     c.send("Sharpness: " + stack.getEnchantmentLevel("minecraft:sharpness"));
     * }
     * }</pre>
     *
     * @param enchantmentId enchantment registry ID
     * @param level enchantment level; 0 or less removes the enchantment
     */
    public void addEnchantment(String enchantmentId, int level);

    /**
     * Replace all enchantments on this stack with the given map of IDs to levels.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *     var HashMap = Java.type("java.util.HashMap");
     *     var enchantments = new HashMap();
     *
     *     enchantments.put("minecraft:sharpness", 5);
     *     enchantments.put("minecraft:unbreaking", 3);
     *     stack.setEnchantments(enchantments);
     *     c.send("Enchantments: " + stack.getEnchantmentIds());
     * }
     * }</pre>
     *
     * @param enchantments map of enchantment IDs to levels
     */
    public void setEnchantments(Map<String, Integer> enchantments);

    /**
     * Remove an enchantment from this stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *
     *     stack.addEnchantment("minecraft:sharpness", 5);
     *     stack.removeEnchantment("minecraft:sharpness");
     *     c.send("Has sharpness: " + stack.hasEnchantment("minecraft:sharpness"));
     * }
     * }</pre>
     *
     * @param enchantmentId enchantment registry ID
     */
    public void removeEnchantment(String enchantmentId);

    /**
     * Get the custom model data of this stack, or -1 if it isn't set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     c.send("Custom model data: " + stack.getCustomModelData());
     * }
     * }</pre>
     *
     * @return custom model data, or -1 when not set
     */
    public int getCustomModelData();

    /**
     * Set the custom model data of this stack. Negative values clear it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *
     *     stack.setCustomModelData(12);
     *     c.send("Custom model data: " + stack.getCustomModelData());
     * }
     * }</pre>
     *
     * @param data custom model data value
     */
    public void setCustomModelData(int data);

    /**
     * Remove custom model data from this stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     stack.clearCustomModelData();
     *     c.send("Custom model data: " + stack.getCustomModelData());
     * }
     * }</pre>
     */
    public void clearCustomModelData();

    /**
     * Get a list of all blocks the item stack can destroy.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     c.send("Can destroy: " + stack.getCanDestroyBlocks());
     * }
     * }</pre>
     *
     * @return list of block IDs
     */
    public List<String> getCanDestroyBlocks();

    /**
     * Add a block that the item stack can destroy.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_pickaxe");
     *
     *     stack.addCanDestroyBlock("minecraft:stone");
     *     c.send("Can destroy: " + stack.getCanDestroyBlocks());
     * }
     * }</pre>
     *
     * @param block block ID to add
     */
    public void addCanDestroyBlock(String block);

    /**
     * Clear all blocks that the item stack can destroy.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     stack.clearAllCanDestroyBlocks();
     *     c.send("Can destroy: " + stack.getCanDestroyBlocks());
     * }
     * }</pre>
     */
    public void clearAllCanDestroyBlocks();

    /**
     * Clear a block that the item stack can destroy.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_pickaxe");
     *
     *     stack.addCanDestroyBlock("minecraft:stone");
     *     stack.clearCanDestroyBlock("minecraft:stone");
     *     c.send("Can destroy: " + stack.getCanDestroyBlocks());
     * }
     * }</pre>
     *
     * @param block block ID to remove
     */
    public void clearCanDestroyBlock(String block);

    /**
     * Get a list of all blocks the item stack can place on.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     c.send("Can place on: " + stack.getCanPlaceOnBlocks());
     * }
     * }</pre>
     *
     * @return list of block IDs
     */
    public List<String> getCanPlaceOnBlocks();

    /**
     * Add a block that the item stack can place on.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:stone");
     *
     *     stack.addCanPlaceOnBlock("minecraft:grass_block");
     *     c.send("Can place on: " + stack.getCanPlaceOnBlocks());
     * }
     * }</pre>
     *
     * @param block block ID to add
     */
    public void addCanPlaceOnBlock(String block);

    /**
     * Clear all blocks that the item stack can place on.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     stack.clearAllCanPlaceOnBlocks();
     *     c.send("Can place on: " + stack.getCanPlaceOnBlocks());
     * }
     * }</pre>
     */
    public void clearAllCanPlaceOnBlocks();

    /**
     * Clear a block that the item stack can place on.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:stone");
     *
     *     stack.addCanPlaceOnBlock("minecraft:grass_block");
     *     stack.clearCanPlaceOnBlock("minecraft:grass_block");
     *     c.send("Can place on: " + stack.getCanPlaceOnBlocks());
     * }
     * }</pre>
     *
     * @param block block ID to remove
     */
    public void clearCanPlaceOnBlock(String block);

    /**
     * Get repair cost of the item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     c.send("Repair cost: " + stack.getRepairCost());
     * }
     * }</pre>
     *
     * @return repair cost
     */
    public int getRepairCost();

    /**
     * Set repair cost of the item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *
     *     stack.setRepairCost(5);
     *     c.send("Repair cost: " + stack.getRepairCost());
     * }
     * }</pre>
     *
     * @param cost new repair cost
     */
    public void setRepairCost(int cost);

    /**
     * Check if an item stack is unbreakable.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     c.send("Unbreakable: " + stack.isUnbreakable());
     * }
     * }</pre>
     *
     * @return true if this stack is unbreakable
     */
    public boolean isUnbreakable();

    /**
     * Set whether an item stack is unbreakable or not.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond_sword");
     *
     *     stack.setUnbreakable(true);
     *     c.send("Unbreakable: " + stack.isUnbreakable());
     * }
     * }</pre>
     *
     * @param unbreakable whether the stack should be unbreakable
     */
    public void setUnbreakable(boolean unbreakable);

    /**
     * Add/remove more items to the stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createItem("minecraft:diamond", 10);
     *
     *     stack.add(5);
     *     c.send("Count: " + stack.getCount());
     * }
     * }</pre>
     *
     * @param amount amount to add; negative values remove items
     */
    public void add(int amount);

    /**
     * Check if this item stack is equal to another item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *     var copy = stack.copy();
     *
     *     c.send("Equal to copy: " + stack.equals(copy));
     * }
     * }</pre>
     *
     * @param other ScriptItemStack to compare with
     * @return true if both stacks can be combined
     */
    public boolean equals(ScriptItemStack other);

    /**
     * Check if this item stack is equal to another item stack implementation.
     * Null-safe.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var held = c.getSubject().getMainItem();
     *     var diamond = mappet.createItem("minecraft:diamond");
     *
     *     c.send("Holding a diamond: " + held.equals(diamond));
     * }
     * }</pre>
     *
     * @param other item stack to compare with
     * @return true if both stacks can be combined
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
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     if (stack.hasItemState("energy"))
     *     {
     *         var changed = stack.setItemState("energy", 1);
     *
     *         c.send("Changed: " + changed + ", value: " + stack.getItemState("energy"));
     *     }
     * }
     * }</pre>
     *
     * @param property state property name
     * @param value new state property value
     * @return true if the value was applied
     */
    public boolean setItemState(String property, Object value);

    /**
     * Get the custom item definition ID for this stack, or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     c.send("Custom item ID: " + stack.getCustomItemId());
     * }
     * }</pre>
     *
     * @return custom item definition ID, or null
     */
    public String getCustomItemId();

    /**
     * Get all custom item state properties as a map.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     c.send("Item states: " + stack.getItemStates());
     * }
     * }</pre>
     *
     * @return map of state property names to values
     */
    public Map<String, String> getItemStates();

    /**
     * Check whether this custom item stack has the given state property.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     if (stack.hasItemState("energy"))
     *     {
     *         c.send("Energy: " + stack.getItemState("energy"));
     *     }
     * }
     * }</pre>
     *
     * @param property state property name
     * @return true if the property exists
     */
    public boolean hasItemState(String property);

    /**
     * Reset the given state property to its default value.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     stack.resetItemState("energy");
     *     c.send("Energy: " + stack.getItemState("energy"));
     * }
     * }</pre>
     *
     * @param property state property name
     */
    public void resetItemState(String property);
}
