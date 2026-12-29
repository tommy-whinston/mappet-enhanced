package mchorse.mappet.api.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.manager.BaseManager;
import mchorse.mappet.mixins.ItemGroupFieldsAccessor;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Loads custom creative tab definitions from config/mappet/creative_tabs.
 * Tabs with persisted registry ids are registered once at mod initialization;
 * editing their title, icon or contents is applied live.
 */
public class CreativeTabManager extends BaseManager<CreativeTabData>
{
    private static final Pattern REGISTRY_ID = Pattern.compile("[a-z0-9_]+");

    private final Map<String, CreativeTabData> byId = new HashMap<String, CreativeTabData>();
    private final Map<String, CreativeTabData> byRegistryId = new HashMap<String, CreativeTabData>();
    private final Map<String, ItemGroup> runtimeGroups = new LinkedHashMap<String, ItemGroup>();

    public CreativeTabManager(File folder)
    {
        super(folder);
    }

    @Override
    protected CreativeTabData createData(String id, NbtCompound tag)
    {
        CreativeTabData data = new CreativeTabData();

        if (tag != null)
        {
            data.deserializeNBT(tag);
        }

        if (data.title == null || data.title.isEmpty())
        {
            data.title = id;
        }

        return data;
    }

    @Override
    public CreativeTabData load(String id)
    {
        CreativeTabData data = super.load(id);

        if (data != null)
        {
            data.setId(id);
        }

        return data;
    }

    public CreativeTabData getTab(String id)
    {
        CreativeTabData data = this.byId.get(id);

        if (data == null && id != null && this.exists(id))
        {
            data = this.load(id);

            if (data != null)
            {
                this.catalog(data);
            }
        }

        return data;
    }

    public CreativeTabData getByRegistryId(String registryId)
    {
        if (registryId == null || registryId.isEmpty())
        {
            return null;
        }

        return this.byRegistryId.get(registryId);
    }

    public List<CreativeTabData> getTabs()
    {
        return new ArrayList<CreativeTabData>(this.byId.values());
    }

    public List<CreativeTabData> getTabsSorted()
    {
        List<String> ids = new ArrayList<String>(this.byId.keySet());

        Collections.sort(ids);

        List<CreativeTabData> tabs = new ArrayList<CreativeTabData>();

        for (String id : ids)
        {
            CreativeTabData tab = this.byId.get(id);

            if (tab != null)
            {
                tabs.add(tab);
            }
        }

        return tabs;
    }

    public List<String> getTabIds()
    {
        List<String> ids = new ArrayList<String>(this.byId.keySet());

        Collections.sort(ids);

        return ids;
    }

    public void reloadCatalog()
    {
        this.cache.clear();
        this.byId.clear();
        this.byRegistryId.clear();

        if (this.folder == null)
        {
            return;
        }

        List<String> ids = new ArrayList<String>();

        for (String id : this.getKeys())
        {
            if (!id.endsWith("/") && this.getFile(id).isFile())
            {
                ids.add(id);
            }
        }

        Collections.sort(ids);

        for (String id : ids)
        {
            CreativeTabData data = super.load(id);

            if (data == null)
            {
                continue;
            }

            data.setId(id);
            this.catalog(data);
        }
    }

    private void catalog(CreativeTabData data)
    {
        String id = data.getId();
        String oldRegistry = data.registryId == null ? "" : data.registryId;
        CreativeTabData occupant = this.byRegistryId.get(oldRegistry);
        String registry = oldRegistry;
        boolean save = false;

        if (!this.isValidRegistryId(registry) || (occupant != null && !id.equals(occupant.getId())))
        {
            registry = this.uniqueRegistryId(this.isValidRegistryId(registry) ? registry : id, id);
            save = true;
        }

        CreativeTabData existing = this.byId.get(id);

        if (existing != null && existing != data && existing.registryId != null && !existing.registryId.equals(registry))
        {
            CreativeTabData mapped = this.byRegistryId.get(existing.registryId);

            if (mapped == existing)
            {
                this.byRegistryId.remove(existing.registryId);
            }
        }

        data.registryId = registry;
        this.byId.put(id, data);
        this.byRegistryId.put(registry, data);

        if (save)
        {
            try
            {
                mchorse.mappet.utils.NBTToJsonLike.write(this.getFile(id), data.serializeNBT());
                this.cache.remove(id);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }
    }

    private boolean isValidRegistryId(String registry)
    {
        return registry != null && !registry.isEmpty() && REGISTRY_ID.matcher(registry).matches();
    }

    private String uniqueRegistryId(String source, String selfId)
    {
        String base = CustomBlockManager.sanitizeRegistryId(source);

        if ("block".equals(base))
        {
            base = "tab";
        }

        String result = base;
        int index = 2;

        while (this.runtimeOrCatalogOccupied(result, selfId))
        {
            result = base + "_" + index;
            index += 1;
        }

        return result;
    }

    private boolean runtimeOrCatalogOccupied(String registry, String selfId)
    {
        if (this.runtimeGroups.containsKey(registry))
        {
            return true;
        }

        CreativeTabData occupant = this.byRegistryId.get(registry);

        return occupant != null && !occupant.getId().equals(selfId);
    }

    @Override
    public boolean save(String name, NbtCompound tag)
    {
        CreativeTabData data = new CreativeTabData();

        data.deserializeNBT(tag);
        data.setId(name);

        CreativeTabData existing = this.byId.get(name);
        String requested = data.registryId == null ? "" : data.registryId;
        String registry;

        if (existing != null && this.isValidRegistryId(existing.registryId))
        {
            registry = existing.registryId;
        }
        else if (this.isValidRegistryId(requested))
        {
            CreativeTabData occupant = this.byRegistryId.get(requested);
            registry = occupant != null && !name.equals(occupant.getId())
                ? this.uniqueRegistryId(requested, name) : requested;
        }
        else
        {
            registry = this.uniqueRegistryId(name, name);
        }

        data.registryId = registry;

        boolean result;

        try
        {
            mchorse.mappet.utils.NBTToJsonLike.write(this.getFile(name), data.serializeNBT());
            this.cache.remove(name);
            result = true;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            result = false;
        }

        if (result)
        {
            if (existing != null && existing.registryId != null && !existing.registryId.equals(registry))
            {
                CreativeTabData mapped = this.byRegistryId.get(existing.registryId);

                if (mapped == existing)
                {
                    this.byRegistryId.remove(existing.registryId);
                }
            }

            this.byId.put(name, data);
            this.byRegistryId.put(registry, data);
        }

        return result;
    }

    @Override
    public boolean delete(String name)
    {
        CreativeTabData existing = this.byId.get(name);
        boolean result = super.delete(name);

        if (result && existing != null)
        {
            this.byId.remove(name);

            CreativeTabData mapped = this.byRegistryId.get(existing.registryId);

            if (mapped == existing)
            {
                this.byRegistryId.remove(existing.registryId);
            }

            if (existing.registryId != null && !existing.registryId.isEmpty())
            {
                if (mchorse.mappet.Mappet.customBlocks != null)
                {
                    for (CustomBlockData block : mchorse.mappet.Mappet.customBlocks.getDefinitions())
                    {
                        if (block != null && block.creativeTabs.remove(existing.registryId))
                        {
                            mchorse.mappet.Mappet.customBlocks.save(block.getId(), block.serializeNBT());
                        }
                    }
                }

                if (mchorse.mappet.Mappet.customItems != null)
                {
                    for (mchorse.mappet.api.items.CustomItemData item : mchorse.mappet.Mappet.customItems.getDefinitions())
                    {
                        if (item != null && item.creativeTabs.remove(existing.registryId))
                        {
                            mchorse.mappet.Mappet.customItems.save(item.getId(), item.serializeNBT());
                        }
                    }
                }
            }
        }

        return result;
    }

    @Override
    public boolean rename(String id, String newId)
    {
        boolean result = super.rename(id, newId);

        if (result)
        {
            this.cache.remove(newId);
            this.reloadCatalog();
        }

        return result;
    }

    /* Runtime registrations (common side, populated during mod init). */

    /** Registers a creative tab group in the item group registry if it is missing. */
    public ItemGroup ensureRegistered(CreativeTabData data)
    {
        if (data == null || !this.isValidRegistryId(data.registryId))
        {
            return null;
        }

        synchronized (this.runtimeGroups)
        {
            String registryId = data.registryId;
            Identifier id = new Identifier(Mappet.MOD_ID, "tab/" + registryId);
            ItemGroup existing = Registries.ITEM_GROUP.getOrEmpty(id).orElse(null);

            if (existing != null)
            {
                this.registerRuntimeTab(data, existing);
                return existing;
            }

            try
            {
                ItemGroup group = FabricItemGroup.builder()
                    .displayName(new CustomTabText(registryId))
                    .icon(() -> CustomContentHelper.getTabIcon(registryId))
                    .entries((context, entries) -> CustomContentHelper.addTabEntries(registryId, entries))
                    .build();

                ((net.fabricmc.fabric.impl.itemgroup.FabricItemGroup) group).setPage(1);
                ((ItemGroupFieldsAccessor) group).mappet$setRow(ItemGroup.Row.TOP);
                ((ItemGroupFieldsAccessor) group).mappet$setColumn(0);

                RuntimeCustomBlocks.registerUnfrozen(Registries.ITEM_GROUP, id, group);

                this.registerRuntimeTab(data, group);
                Mappet.LOGGER.info("Registered creative tab {} at runtime", id);

                return group;
            }
            catch (Exception e)
            {
                Mappet.LOGGER.error("Failed to register creative tab {} at runtime", registryId, e);
                return null;
            }
        }
    }

    public void registerRuntimeTab(CreativeTabData data, ItemGroup group)
    {
        if (data == null || group == null || !this.isValidRegistryId(data.registryId))
        {
            return;
        }

        this.runtimeGroups.put(data.registryId, group);
    }

    public boolean isRegisteredTab(String registryId)
    {
        return registryId != null && this.runtimeGroups.containsKey(registryId);
    }

    public ItemGroup getRuntimeGroup(String registryId)
    {
        return registryId == null ? null : this.runtimeGroups.get(registryId);
    }

    public List<ItemGroup> getRuntimeGroups()
    {
        return new ArrayList<ItemGroup>(this.runtimeGroups.values());
    }

    public void applySnapshot(NbtCompound snapshot)
    {
        this.byId.clear();
        this.byRegistryId.clear();

        if (snapshot == null)
        {
            return;
        }

        java.util.Set<String> claimed = new java.util.HashSet<String>();

        for (String id : snapshot.getKeys())
        {
            NbtCompound tag = snapshot.getCompound(id);
            CreativeTabData data = new CreativeTabData();

            data.deserializeNBT(tag);
            data.setId(id);

            String registry = data.registryId == null ? "" : data.registryId;

            if (!this.isValidRegistryId(registry) || claimed.contains(registry))
            {
                continue;
            }

            claimed.add(registry);
            this.byId.put(id, data);
            this.byRegistryId.put(registry, data);
        }
    }

    public NbtCompound createSnapshot()
    {
        NbtCompound snapshot = new NbtCompound();

        for (Map.Entry<String, CreativeTabData> entry : this.byId.entrySet())
        {
            snapshot.put(entry.getKey(), entry.getValue().serializeNBT());
        }

        return snapshot;
    }
}
