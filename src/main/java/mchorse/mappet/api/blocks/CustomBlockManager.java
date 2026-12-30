package mchorse.mappet.api.blocks;

import mchorse.mappet.api.utils.manager.BaseManager;
import mchorse.mappet.blocks.BlockCustom;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Loads custom block definitions from config/mappet/blocks. Each definition
 * has a stable registry id; config definitions are registered at startup like
 * ordinary mod blocks, while newly created blocks are added at runtime.
 */
public class CustomBlockManager extends BaseManager<CustomBlockData>
{
    private static final Pattern REGISTRY_ID = Pattern.compile("[a-z0-9_]+");

    private final Map<String, CustomBlockData> byId = new HashMap<String, CustomBlockData>();
    private final Map<String, CustomBlockData> byRegistryId = new HashMap<String, CustomBlockData>();
    /** Bumped whenever the definition catalogs change, so blocks can cache their definition. */
    private volatile int catalogVersion;

    /* Runtime instances registered during mod initialization. */
    private final Map<String, BlockCustom> runtimeBlocks = new LinkedHashMap<String, BlockCustom>();
    private final Map<String, Item> runtimeItems = new LinkedHashMap<String, Item>();

    public CustomBlockManager(File folder)
    {
        super(folder);
    }

    @Override
    protected CustomBlockData createData(String id, NbtCompound tag)
    {
        CustomBlockData data = new CustomBlockData();

        if (tag != null)
        {
            data.deserializeNBT(tag);
        }

        if (data.name == null || data.name.isEmpty())
        {
            data.name = id;
        }

        return data;
    }

    @Override
    public CustomBlockData load(String id)
    {
        CustomBlockData data = super.load(id);

        if (data != null)
        {
            data.setId(id);
        }

        return data;
    }

    public CustomBlockData getDefinition(String id)
    {
        if (id == null || id.isEmpty())
        {
            return null;
        }

        CustomBlockData data = this.byId.get(id);

        if (data == null && this.exists(id))
        {
            data = super.load(id);

            if (data != null)
            {
                data.setId(id);
                this.catalog(data);
            }
        }

        return data;
    }

    /** Looks up a definition by its stable registry slug (used at runtime). */
    public CustomBlockData getByRegistryId(String registryId)
    {
        if (registryId == null || registryId.isEmpty())
        {
            return null;
        }

        return this.byRegistryId.get(registryId);
    }

    /** Version of the definition catalogs; changes whenever definitions are added, replaced or removed. */
    public int getCatalogVersion()
    {
        return this.catalogVersion;
    }

    public List<CustomBlockData> getDefinitions()
    {
        return new ArrayList<CustomBlockData>(this.byId.values());
    }

    public List<String> getDefinitionIds()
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
            this.catalogVersion++;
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
            CustomBlockData data = super.load(id);

            if (data == null)
            {
                continue;
            }

            data.setId(id);
            this.catalog(data);
        }

        this.catalogVersion++;
    }

    /** Assigns/validates the stable registry id and puts the data into catalogs. */
    private void catalog(CustomBlockData data)
    {
        String id = data.getId();
        String oldRegistry = data.registryId == null ? "" : data.registryId;
        CustomBlockData occupant = this.byRegistryId.get(oldRegistry);
        String registry = oldRegistry;
        boolean save = false;

        if (!this.isValidRegistryId(registry) || (occupant != null && !id.equals(occupant.getId())))
        {
            registry = this.uniqueRegistryId(this.isValidRegistryId(registry) ? registry : id, id);
            save = true;
        }

        if (occupant != null && occupant != data && !registry.equals(oldRegistry))
        {
            /* occupant keeps its id */
        }
        else if (occupant != null && occupant != data && oldRegistry.equals(registry))
        {
            registry = this.uniqueRegistryId(registry, id);
            save = true;
        }

        CustomBlockData existing = this.byId.get(id);

        if (existing != null && existing != data && existing.registryId != null && !existing.registryId.equals(registry))
        {
            CustomBlockData mapped = this.byRegistryId.get(existing.registryId);

            if (mapped == existing)
            {
                this.byRegistryId.remove(existing.registryId);
            }
        }

        data.registryId = registry;
        this.byId.put(id, data);
        this.byRegistryId.put(registry, data);
        this.catalogVersion++;

        if (save)
        {
            this.persist(id, data);
        }
    }

    private boolean isValidRegistryId(String registry)
    {
        return registry != null && !registry.isEmpty() && REGISTRY_ID.matcher(registry).matches();
    }

    public static String sanitizeRegistryId(String source)
    {
        if (source == null)
        {
            return "block";
        }

        String value = source;
        int slash = value.lastIndexOf('/');

        if (slash >= 0)
        {
            value = value.substring(slash + 1);
        }

        value = value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]+", "_").replaceAll("_+", "_");

        while (value.startsWith("_"))
        {
            value = value.substring(1);
        }

        while (value.endsWith("_"))
        {
            value = value.substring(0, value.length() - 1);
        }

        return value.isEmpty() ? "block" : value;
    }

    private String uniqueRegistryId(String source, String selfId)
    {
        String base = sanitizeRegistryId(source);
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
        if (this.runtimeBlocks.containsKey(registry))
        {
            return true;
        }

        CustomBlockData occupant = this.byRegistryId.get(registry);

        return occupant != null && !occupant.getId().equals(selfId);
    }

    private void persist(String name, CustomBlockData data)
    {
        try
        {
            mchorse.mappet.utils.NBTToJsonLike.write(this.getFile(name), data.serializeNBT());
            this.cache.remove(name);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    @Override
    public boolean save(String name, NbtCompound tag)
    {
        CustomBlockData data = new CustomBlockData();

        data.deserializeNBT(tag);
        data.setId(name);

        CustomBlockData existing = this.byId.get(name);
        String requested = data.registryId == null ? "" : data.registryId;
        String registry;

        if (existing != null && this.isValidRegistryId(existing.registryId))
        {
            registry = existing.registryId;
        }
        else if (this.isValidRegistryId(requested))
        {
            CustomBlockData occupant = this.byRegistryId.get(requested);
            registry = occupant != null && !name.equals(occupant.getId())
                ? this.uniqueRegistryId(requested, name) : requested;
        }
        else
        {
            registry = this.uniqueRegistryId(name, name);
        }

        data.registryId = registry;

        boolean result = this.persistChecked(name, data);

        if (result)
        {
            if (existing != null && existing.registryId != null && !existing.registryId.equals(registry))
            {
                CustomBlockData mapped = this.byRegistryId.get(existing.registryId);

                if (mapped == existing)
                {
                    this.byRegistryId.remove(existing.registryId);
                }
            }

            this.byId.put(name, data);
            this.byRegistryId.put(registry, data);
            this.catalogVersion++;
        }

        return result;
    }

    private boolean persistChecked(String name, CustomBlockData data)
    {
        try
        {
            mchorse.mappet.utils.NBTToJsonLike.write(this.getFile(name), data.serializeNBT());
            this.cache.remove(name);

            return true;
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean delete(String name)
    {
        CustomBlockData existing = this.byId.get(name);
        boolean result = super.delete(name);

        if (result && existing != null)
        {
            this.byId.remove(name);

            CustomBlockData mapped = this.byRegistryId.get(existing.registryId);

            if (mapped == existing)
            {
                this.byRegistryId.remove(existing.registryId);
            }

            this.catalogVersion++;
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
            this.renameTabReferences(id, newId, false);
        }

        return result;
    }

    public void renameTabReferences(String oldId, String newId, boolean folder)
    {
        if (mchorse.mappet.Mappet.creativeTabs == null)
        {
            return;
        }

        String oldPrefix = folder ? oldId + "/" : oldId;
        String newPrefix = folder ? newId + "/" : newId;

        for (CreativeTabData tab : mchorse.mappet.Mappet.creativeTabs.getTabs())
        {
            boolean changed = false;

            for (int i = 0; i < tab.blocks.size(); i++)
            {
                String block = tab.blocks.get(i);

                if (folder ? block.startsWith(oldPrefix) : block.equals(oldPrefix))
                {
                    tab.blocks.set(i, newPrefix + block.substring(oldPrefix.length()));
                    changed = true;
                }
            }

            if (folder ? tab.icon.startsWith(oldPrefix) : tab.icon.equals(oldPrefix))
            {
                tab.icon = newPrefix + tab.icon.substring(oldPrefix.length());
                changed = true;
            }

            if (changed)
            {
                mchorse.mappet.Mappet.creativeTabs.save(tab.getId(), tab.serializeNBT());
            }
        }
    }

    /* Runtime registrations (common side, populated during mod init). */

    public void registerRuntime(CustomBlockData data, BlockCustom block, Item item)
    {
        if (data == null || block == null || !this.isValidRegistryId(data.registryId))
        {
            return;
        }

        this.runtimeBlocks.put(data.registryId, block);

        if (item != null)
        {
            this.runtimeItems.put(data.registryId, item);
        }
    }

    public boolean isRegistered(String registryId)
    {
        return registryId != null && this.runtimeBlocks.containsKey(registryId);
    }

    public Set<String> getRegisteredRegistryIds()
    {
        return Collections.unmodifiableSet(this.runtimeBlocks.keySet());
    }

    public Collection<BlockCustom> getRegisteredBlocks()
    {
        return this.runtimeBlocks.values();
    }

    public BlockCustom getBlockInstance(String registryId)
    {
        return registryId == null ? null : this.runtimeBlocks.get(registryId);
    }

    public Item getItemInstance(String registryId)
    {
        return registryId == null ? null : this.runtimeItems.get(registryId);
    }

    public void applySnapshot(NbtCompound snapshot)
    {
        this.byId.clear();
        this.byRegistryId.clear();

        if (snapshot == null)
        {
            this.catalogVersion++;
            return;
        }

        Set<String> claimed = new HashSet<String>();

        for (String id : snapshot.getKeys())
        {
            NbtCompound tag = snapshot.getCompound(id);
            CustomBlockData data = new CustomBlockData();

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

        this.catalogVersion++;
    }

    public NbtCompound createSnapshot()
    {
        NbtCompound snapshot = new NbtCompound();

        for (Map.Entry<String, CustomBlockData> entry : this.byId.entrySet())
        {
            snapshot.put(entry.getKey(), entry.getValue().serializeNBT());
        }

        return snapshot;
    }
}
