package mchorse.mappet.api.scripts.user.items;

import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * This interface represents an item
 *
 * <p>Returned by {@code IScriptItemStack#getItem()}. It wraps a Minecraft item
 * and exposes its registry ID, tags, durability information, stack creation
 * helpers and a few client/server independent checks.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var subject = c.getSubject();
 *
 *     if (subject === null)
 *     {
 *         return;
 *     }
 *
 *     var item = subject.getMainItem().getItem();
 *     var diamond = mappet.createItem("minecraft:diamond").getItem();
 *
 *     if (item.isBlockItem() && item.isInTag("minecraft:planks"))
 *     {
 *         c.send("Holding a wooden block: " + item.getId());
 *     }
 *
 *     c.send("Same as diamond: " + item.isSame(diamond)
 *         + ", max stack: " + item.getMaxCount()
 *         + ", damageable: " + item.isDamageable());
 *
 *     var stack = item.createStack(4);
 *
 *     c.send("Created stack: " + stack.getCount() + "x " + stack.getDisplayName());
 * }
 * }</pre>
 */
public interface IScriptItem
{
    /**
     * Get MinecraftClient item instance. <b>BEWARE:</b> you need to know the MCP
     * mappings in order to directly call methods on this instance!
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getSubject().getMainItem().getItem();
     *     var minecraftItem = item.getMinecraftItem();
     *
     *     c.send("Minecraft item: " + minecraftItem);
     * }
     * }</pre>
     */
    public Item getMinecraftItem();

    /**
     * Get item's ID like "minecraft:stick" or "minecraft:diamond_hoe"
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getSubject().getMainItem().getItem();
     *
     *     c.send("Held item ID: " + item.getId());
     * }
     * }</pre>
     */
    public String getId();

    /**
     * Check whether given item is same as this one
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var held = c.getSubject().getMainItem().getItem();
     *     var diamond = mappet.createItem("minecraft:diamond").getItem();
     *
     *     c.send("Holding a diamond: " + held.isSame(diamond));
     * }
     * }</pre>
     */
    public boolean isSame(IScriptItem item);

    /**
     * Get the custom item definition ID, or null for vanilla items.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getSubject().getMainItem().getItem();
     *     var customId = item.getCustomId();
     *
     *     c.send(customId === null ? "Not a custom item" : "Custom item: " + customId);
     * }
     * }</pre>
     */
    public default String getCustomId()
    {
        return null;
    }

    /**
     * Check whether this item is a block item.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getSubject().getMainItem().getItem();
     *
     *     c.send("Is a block item: " + item.isBlockItem());
     * }
     * }</pre>
     */
    public default boolean isBlockItem()
    {
        return this.getMinecraftItem() instanceof BlockItem;
    }

    /**
     * Get the maximum stack size of this item.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getSubject().getMainItem().getItem();
     *
     *     c.send("Max stack size: " + item.getMaxCount());
     * }
     * }</pre>
     */
    public default int getMaxCount()
    {
        Item item = this.getMinecraftItem();

        return item == null ? 0 : item.getMaxCount();
    }

    /**
     * Get the maximum durability of this item.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pickaxe = mappet.createItem("minecraft:diamond_pickaxe").getItem();
     *
     *     c.send("Max durability: " + pickaxe.getMaxDamage());
     * }
     * }</pre>
     */
    public default int getMaxDamage()
    {
        Item item = this.getMinecraftItem();

        return item == null ? 0 : item.getMaxDamage();
    }

    /**
     * Whether this item can take durability damage.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getSubject().getMainItem().getItem();
     *
     *     if (item.isDamageable())
     *     {
     *         c.send("This item can lose durability.");
     *     }
     * }
     * }</pre>
     */
    public default boolean isDamageable()
    {
        Item item = this.getMinecraftItem();

        return item != null && item.isDamageable();
    }

    /**
     * Create a new item stack of this item with the given count.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getSubject().getMainItem().getItem();
     *     var stack = item.createStack();
     *
     *     c.send("Created stack: " + stack.getCount() + "x " + stack.getDisplayName());
     * }
     * }</pre>
     */
    public default IScriptItemStack createStack()
    {
        return this.createStack(1);
    }

    /**
     * Create a new item stack of this item with the given count.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getSubject().getMainItem().getItem();
     *     var stack = item.createStack(16);
     *
     *     c.send("Created stack of " + stack.getCount());
     * }
     * }</pre>
     */
    public default IScriptItemStack createStack(int count)
    {
        Item item = this.getMinecraftItem();

        if (item == null || count <= 0)
        {
            return ScriptItemStack.EMPTY;
        }

        return ScriptItemStack.create(new ItemStack(item, Math.min(count, item.getMaxCount())));
    }

    /**
     * Create a new item stack of this item with the given count and damage.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getSubject().getMainItem().getItem();
     *     var stack = item.createStack(1, 100);
     *
     *     c.send("Created damaged stack with meta " + stack.getMeta());
     * }
     * }</pre>
     */
    public default IScriptItemStack createStack(int count, int damage)
    {
        Item item = this.getMinecraftItem();

        if (item == null || count <= 0)
        {
            return ScriptItemStack.EMPTY;
        }

        ItemStack stack = new ItemStack(item, Math.min(count, item.getMaxCount()));

        if (stack.isDamageable() && damage > 0)
        {
            stack.setDamage(Math.min(damage, stack.getMaxDamage()));
        }

        return ScriptItemStack.create(stack);
    }

    /**
     * Get the translation key of this item, for example
     * {@code "item.minecraft.diamond"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getSubject().getMainItem().getItem();
     *
     *     c.send("Translation key: " + item.getTranslationKey());
     * }
     * }</pre>
     */
    public default String getTranslationKey()
    {
        Item item = this.getMinecraftItem();

        return item == null ? "" : item.getTranslationKey();
    }

    /**
     * Get all item tags this item belongs to as registry IDs, for example
     * {@code "minecraft:planks"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getSubject().getMainItem().getItem();
     *     var tags = item.getTags();
     *
     *     c.send("Item tags: " + tags);
     * }
     * }</pre>
     */
    public default List<String> getTags()
    {
        List<String> tags = new ArrayList<>();
        Item item = this.getMinecraftItem();

        if (item == null)
        {
            return tags;
        }

        try
        {
            item.getRegistryEntry().streamTags().forEach(tag -> tags.add(tag.id().toString()));
        }
        catch (RuntimeException ignored)
        {
        }

        return tags;
    }

    /**
     * Check whether this item belongs to the given item tag, for example
     * {@code "minecraft:planks"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getSubject().getMainItem().getItem();
     *
     *     if (item.isInTag("minecraft:planks"))
     *     {
     *         c.send("This item is made of planks!");
     *     }
     * }
     * }</pre>
     */
    public default boolean isInTag(String tagId)
    {
        Item item = this.getMinecraftItem();

        if (item == null || tagId == null || tagId.isEmpty())
        {
            return false;
        }

        Identifier id = Identifier.tryParse(tagId);

        if (id == null)
        {
            return false;
        }

        try
        {
            return item.getRegistryEntry().isIn(TagKey.of(RegistryKeys.ITEM, id));
        }
        catch (RuntimeException ignored)
        {
            return false;
        }
    }
}
