package mchorse.mappet.api.items;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomContentHelper;
import mchorse.mappet.api.blocks.RuntimeCustomBlocks;
import mchorse.mappet.items.ItemCustom;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Registers custom items into the frozen item registry at startup or runtime. */
public final class RuntimeCustomItems
{
    private static final Object LOCK = new Object();

    private RuntimeCustomItems() {}

    public static ItemCustom buildItem(CustomItemData data)
    {
        return new ItemCustom(data.registryId, new Item.Settings());
    }

    public static ItemCustom ensureRegistered(CustomItemData data)
    {
        if (data == null || Mappet.customItems == null || data.registryId == null
            || !data.registryId.matches("[a-z0-9_]+"))
        {
            return null;
        }

        synchronized (LOCK)
        {
            Identifier id = CustomContentHelper.customItemIdentifier(data.registryId);
            Item existing = Mappet.customItems.getItemInstance(data.registryId);
            Item registered = Registries.ITEM.getOrEmpty(id).orElse(null);

            if (existing instanceof ItemCustom custom && registered == custom)
            {
                custom.syncSettings();
                return custom;
            }

            if (registered instanceof ItemCustom registeredCustom)
            {
                Mappet.customItems.registerRuntime(data, registeredCustom);
                registeredCustom.syncSettings();
                return registeredCustom;
            }

            if (registered != null)
            {
                return null;
            }

            try
            {
                Item registeredItem = RuntimeCustomBlocks.registerUnfrozenIntrusive(Registries.ITEM, id,
                    () -> buildItem(data));

                if (!(registeredItem instanceof ItemCustom item))
                {
                    return null;
                }

                Mappet.customItems.registerRuntime(data, item);
                item.syncSettings();
                Mappet.LOGGER.info("Registered custom item {} at runtime", id);

                return item;
            }
            catch (Exception e)
            {
                Mappet.LOGGER.error("Failed to register custom item {} at runtime", data.registryId, e);
                return null;
            }
        }
    }

    public static List<ItemCustom> ensureActiveItems()
    {
        List<ItemCustom> added = new ArrayList<ItemCustom>();

        if (Mappet.customItems == null)
        {
            return added;
        }

        List<CustomItemData> definitions = Mappet.customItems.getDefinitions();
        definitions.sort(Comparator.comparing(data -> data.getId() == null ? "" : data.getId()));

        for (CustomItemData data : definitions)
        {
            if (data == null)
            {
                continue;
            }

            boolean existed = Mappet.customItems.getItemInstance(data.registryId) != null;
            ItemCustom item = ensureRegistered(data);

            if (item != null && !existed)
            {
                added.add(item);
            }
        }

        return added;
    }

    public static void refreshAll()
    {
        if (Mappet.customItems == null)
        {
            return;
        }

        for (Item item : Mappet.customItems.getRegisteredItems())
        {
            if (item instanceof ItemCustom custom)
            {
                custom.syncSettings();
            }
        }
    }
}
