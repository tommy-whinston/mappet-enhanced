package mchorse.mappet.api.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.items.ItemCustom;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.TagKey;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Dynamic tag resolver for custom block and item definitions.
 *
 * <p>Tag lists are stored in the definitions and checked by scripts and by
 * the tag mixins. External mods see these tags through {@code BlockState.isIn}
 * and {@code ItemStack.isIn} once the tag mixins delegate to this helper.</p>
 */
public final class CustomContentTags
{
    private CustomContentTags()
    {}

    private static String normalize(TagKey<?> tag)
    {
        return tag == null ? null : tag.id().toString();
    }

    private static boolean hasTag(List<String> tags, TagKey<?> tag)
    {
        String id = normalize(tag);

        if (id == null || tags == null || tags.isEmpty())
        {
            return false;
        }

        for (String value : tags)
        {
            if (value == null)
            {
                continue;
            }

            String normalized = value.trim();

            if (normalized.startsWith("#"))
            {
                normalized = normalized.substring(1);
            }

            if (id.equals(normalized))
            {
                return true;
            }
        }

        return false;
    }

    public static boolean blockHasTag(CustomBlockData data, TagKey<Block> tag)
    {
        return data != null && hasTag(data.blockTags, tag);
    }

    public static boolean itemHasTag(CustomItemData data, TagKey<Item> tag)
    {
        return data != null && hasTag(data.itemTags, tag);
    }

    public static boolean itemHasTag(ItemStack stack, TagKey<Item> tag)
    {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof ItemCustom custom))
        {
            return false;
        }

        CustomItemData data = Mappet.customItems == null ? null : Mappet.customItems.getByRegistryId(custom.getRegistryId());

        return itemHasTag(data, tag);
    }

    public static List<String> getBlockTags(CustomBlockData data)
    {
        return data == null ? Collections.<String>emptyList() : new ArrayList<String>(data.blockTags);
    }

    public static List<String> getItemTags(CustomItemData data)
    {
        return data == null ? Collections.<String>emptyList() : new ArrayList<String>(data.itemTags);
    }
}
