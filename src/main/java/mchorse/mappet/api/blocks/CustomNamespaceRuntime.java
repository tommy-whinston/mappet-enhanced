package mchorse.mappet.api.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.items.ItemCustom;
import mchorse.mappet.mixins.RegistryEntryReferenceAccessor;
import mchorse.mappet.mixins.SimpleRegistryAccessor;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.SimpleRegistry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Remaps already registered custom blocks/items when the ID namespace changes live. */
public final class CustomNamespaceRuntime
{
    private static final Object LOCK = new Object();

    private CustomNamespaceRuntime() {}

    private record Remap<T>(Registry<T> registry, T value, Identifier newId) {}

    public static boolean apply(String newNamespace)
    {
        String target = newNamespace == null ? "" : newNamespace;

        synchronized (LOCK)
        {
            String current = CustomContentHelper.customNamespace();

            if (current.equals(target))
            {
                return true;
            }

            boolean clean = !target.isEmpty();
            String resourceNamespace = clean ? target : Mappet.MOD_ID;
            List<Remap<?>> remaps = new ArrayList<Remap<?>>();
            Set<String> blockSlugs = new HashSet<String>();
            Set<String> reservedItemPaths = new HashSet<String>();

            List<CustomBlockData> blocks = Mappet.customBlocks == null
                ? new ArrayList<CustomBlockData>() : Mappet.customBlocks.getDefinitions();
            blocks.sort(Comparator.comparing(data -> String.valueOf(data.getId())));

            for (CustomBlockData data : blocks)
            {
                if (data == null || data.registryId == null || data.registryId.isEmpty())
                {
                    continue;
                }

                String slug = data.registryId;
                BlockCustom block = Mappet.customBlocks.getBlockInstance(slug);

                if (block == null)
                {
                    continue;
                }

                blockSlugs.add(slug);

                Item blockItem = Mappet.customBlocks.getItemInstance(slug);
                Identifier blockId = clean ? new Identifier(resourceNamespace, slug)
                    : new Identifier(Mappet.MOD_ID, CustomContentHelper.LEGACY_BLOCK_PREFIX + slug);

                if (occupied(Registries.BLOCK, blockId, block)
                    || (blockItem != null && occupied(Registries.ITEM, blockId, blockItem)))
                {
                    Mappet.LOGGER.warn("Cannot change ID namespace to '{}': {} already exists", target, blockId);
                    return false;
                }

                if (!blockId.equals(Registries.BLOCK.getId(block)))
                {
                    remaps.add(new Remap<net.minecraft.block.Block>(Registries.BLOCK, block, blockId));
                }

                if (blockItem != null && !blockId.equals(Registries.ITEM.getId(blockItem)))
                {
                    remaps.add(new Remap<Item>(Registries.ITEM, blockItem, blockId));
                }
            }

            List<CustomItemData> definitions = Mappet.customItems == null
                ? new ArrayList<CustomItemData>() : Mappet.customItems.getDefinitions();
            definitions.sort(Comparator.comparing(data -> String.valueOf(data.getId())));
            List<CustomItemData> items = new ArrayList<CustomItemData>();

            for (CustomItemData definition : definitions)
            {
                if (definition != null && Mappet.customItems != null)
                {
                    items.addAll(Mappet.customItems.getRegisterableItems(definition));
                }
            }

            for (CustomItemData data : items)
            {
                if (data == null || data.registryId == null || data.registryId.isEmpty())
                {
                    continue;
                }

                String slug = data.registryId;
                Item registered = Mappet.customItems.getItemInstance(slug);

                if (!(registered instanceof ItemCustom item))
                {
                    continue;
                }

                Identifier itemId;

                if (clean)
                {
                    String base = slug;
                    String path = base;
                    int suffix = 1;

                    while (blockSlugs.contains(path) || reservedItemPaths.contains(path)
                        || occupied(Registries.ITEM, new Identifier(resourceNamespace, path), item))
                    {
                        path = base + "_item" + (suffix > 1 ? suffix : "");
                        suffix++;
                    }

                    reservedItemPaths.add(path);
                    itemId = new Identifier(resourceNamespace, path);
                }
                else
                {
                    itemId = new Identifier(Mappet.MOD_ID, CustomContentHelper.LEGACY_ITEM_PREFIX + slug);

                    if (occupied(Registries.ITEM, itemId, item))
                    {
                        Mappet.LOGGER.warn("Cannot change ID namespace to '{}': {} already exists", target, itemId);
                        return false;
                    }
                }

                if (!itemId.equals(Registries.ITEM.getId(item)))
                {
                    remaps.add(new Remap<Item>(Registries.ITEM, item, itemId));
                }
            }

            Mappet.customNamespace = target;

            try
            {
                for (Remap<?> remap : remaps)
                {
                    if (!remap(remap))
                    {
                        Mappet.customNamespace = current;
                        Mappet.LOGGER.warn("Could not remap custom content ID to {}", remap.newId());
                        return false;
                    }
                }
            }
            catch (Exception e)
            {
                Mappet.customNamespace = current;
                Mappet.LOGGER.error("Failed to remap custom content IDs", e);
                return false;
            }

            return true;
        }
    }

    private static <T> boolean occupied(Registry<T> registry, Identifier id, T value)
    {
        T existing = registry.getOrEmpty(id).orElse(null);

        return existing != null && existing != value;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <T> boolean remap(Remap<T> remap)
    {
        Registry<T> registry = remap.registry();
        T value = remap.value();
        Identifier newId = remap.newId();

        if (!(registry instanceof SimpleRegistry<?> simple))
        {
            return false;
        }

        Identifier oldId = registry.getId(value);

        if (oldId == null || oldId.equals(newId))
        {
            return true;
        }

        T existing = registry.getOrEmpty(newId).orElse(null);

        if (existing != null && existing != value)
        {
            return false;
        }

        SimpleRegistryAccessor accessor = (SimpleRegistryAccessor) simple;
        Map<Identifier, Object> idToEntry = accessor.mappet$getIdToEntry();
        Map<Object, Object> keyToEntry = accessor.mappet$getKeyToEntry();
        Object entry = idToEntry.get(oldId);

        if (entry == null)
        {
            return false;
        }

        RegistryKey<T> oldKey = registry.getKey(value).orElse(null);
        RegistryKey<T> newKey = RegistryKey.of((RegistryKey<? extends Registry<T>>) (Object) registry.getKey(), newId);

        if (oldKey != null)
        {
            keyToEntry.remove(oldKey);
        }

        ((RegistryEntryReferenceAccessor) entry).mappet$setRegistryKeyDirect(newKey);

        /* Replace the old identifier instead of keeping an alias: Fabric's
           registry sync builds a HashBiMap from idToEntry and crashes on
           duplicate registry entry values. */
        idToEntry.remove(oldId);
        idToEntry.put(newId, entry);
        keyToEntry.put(newKey, entry);

        return true;
    }
}
