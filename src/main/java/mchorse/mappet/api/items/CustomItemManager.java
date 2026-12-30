package mchorse.mappet.api.items;

import mchorse.mappet.api.utils.manager.BaseManager;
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
 * Loads custom item definitions from config/mappet/items. Each definition has
 * a stable registry slug used by {@code mappet:custom_item/<slug>}.
 *
 * <p>An armor set definition expands into four derived items (helmet,
 * chestplate, leggings, boots), each with its own registry slug, while the
 * entry itself stays a single definition in the dashboard.</p>
 */
public class CustomItemManager extends BaseManager<CustomItemData>
{
    private static final Pattern REGISTRY_ID = Pattern.compile("[a-z0-9_]+");
    private static final String[] PIECE_SUFFIXES = {"helmet", "chestplate", "leggings", "boots"};

    private final Map<String, CustomItemData> byId = new HashMap<String, CustomItemData>();
    private final Map<String, CustomItemData> byRegistryId = new HashMap<String, CustomItemData>();
    private final Map<String, CustomItemData> pieceByRegistryId = new HashMap<String, CustomItemData>();
    private final Map<String, List<CustomItemData>> armorPiecesByEntry = new HashMap<String, List<CustomItemData>>();
    private final Set<String> pendingRegistryIds = new HashSet<String>();
    private final Map<String, Item> runtimeItems = new LinkedHashMap<String, Item>();

    public CustomItemManager(File folder)
    {
        super(folder);
    }

    @Override
    protected CustomItemData createData(String id, NbtCompound tag)
    {
        CustomItemData data = new CustomItemData();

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
    public CustomItemData load(String id)
    {
        CustomItemData data = super.load(id);

        if (data != null)
        {
            data.setId(id);
        }

        return data;
    }

    public CustomItemData getDefinition(String id)
    {
        if (id == null || id.isEmpty())
        {
            return null;
        }

        CustomItemData data = this.byId.get(id);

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

    public CustomItemData getByRegistryId(String registryId)
    {
        if (registryId == null || registryId.isEmpty())
        {
            return null;
        }

        CustomItemData piece = this.pieceByRegistryId.get(registryId);

        if (piece != null)
        {
            return piece;
        }

        return this.byRegistryId.get(registryId);
    }

    /** All four derived pieces of an armor set entry (indices 0..3: helmet, chestplate, leggings, boots). */
    public List<CustomItemData> getArmorPieces(CustomItemData parent)
    {
        if (parent == null || !parent.armorSet)
        {
            return Collections.emptyList();
        }

        if (parent.getId() != null)
        {
            List<CustomItemData> cached = this.armorPiecesByEntry.get(parent.getId());

            if (cached != null)
            {
                return cached;
            }
        }

        List<CustomItemData> list = new ArrayList<CustomItemData>(4);

        for (int i = 0; i < 4; i++)
        {
            CustomItemData piece = parent.createArmorPiece(i);
            String id = parent.armorPieceRegistryIds[i];

            if (!this.isValidRegistryId(id))
            {
                String base = this.isValidRegistryId(parent.registryId) ? parent.registryId : "armor";
                id = base + "_" + PIECE_SUFFIXES[i];
            }

            piece.registryId = id;
            list.add(piece);
        }

        return list;
    }

    public CustomItemData getArmorPiece(CustomItemData parent, int index)
    {
        if (parent == null || !parent.armorSet || index < 0 || index > 3)
        {
            return null;
        }

        List<CustomItemData> pieces = this.getArmorPieces(parent);

        return pieces.size() > index ? pieces.get(index) : null;
    }

    /** Derived pieces which are enabled in the armor set editor. */
    public List<CustomItemData> getActiveArmorPieces(CustomItemData parent)
    {
        if (parent == null || !parent.armorSet)
        {
            return Collections.emptyList();
        }

        List<CustomItemData> all = this.getArmorPieces(parent);
        List<CustomItemData> result = new ArrayList<CustomItemData>(4);

        for (int i = 0; i < 4 && i < all.size(); i++)
        {
            if (parent.armorPieceEnabled[i])
            {
                result.add(all.get(i));
            }
        }

        return result;
    }

    /** Item definitions that should be registered in the item registry for a content entry. */
    public List<CustomItemData> getRegisterableItems(CustomItemData data)
    {
        if (data == null)
        {
            return Collections.emptyList();
        }

        if (!data.armorSet)
        {
            return Collections.singletonList(data);
        }

        return this.getActiveArmorPieces(data);
    }

    public List<CustomItemData> getDefinitions()
    {
        return new ArrayList<CustomItemData>(this.byId.values());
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
        this.pieceByRegistryId.clear();
        this.armorPiecesByEntry.clear();
        this.pendingRegistryIds.clear();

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

        List<CustomItemData> loaded = new ArrayList<CustomItemData>();

        for (String id : ids)
        {
            CustomItemData data = super.load(id);

            if (data == null)
            {
                continue;
            }

            data.setId(id);
            loaded.add(data);

            if (this.isValidRegistryId(data.registryId))
            {
                this.pendingRegistryIds.add(data.registryId);
            }
        }

        for (CustomItemData data : loaded)
        {
            this.catalog(data);
        }

        this.pendingRegistryIds.clear();
    }

    private void catalog(CustomItemData data)
    {
        String id = data.getId();
        CustomItemData existing = this.byId.get(id);

        if (existing != null && existing != data)
        {
            this.clearArmorPieces(id);
        }

        String oldRegistry = data.registryId == null ? "" : data.registryId;
        CustomItemData occupant = this.byRegistryId.get(oldRegistry);
        String registry = oldRegistry;
        boolean save = false;

        if (!this.isValidRegistryId(registry)
            || (occupant != null && !id.equals(occupant.getId()))
            || this.pieceByRegistryId.containsKey(registry))
        {
            registry = this.uniqueRegistryId(this.isValidRegistryId(registry) ? registry : id, id);
            save = true;
        }

        if (existing != null && existing != data && existing.registryId != null && !existing.registryId.equals(registry))
        {
            CustomItemData mapped = this.byRegistryId.get(existing.registryId);

            if (mapped == existing)
            {
                this.byRegistryId.remove(existing.registryId);
            }
        }

        data.registryId = registry;
        this.byId.put(id, data);
        this.byRegistryId.put(registry, data);

        boolean piecesChanged = false;

        if (data.armorSet)
        {
            this.clearArmorPieces(id);
            piecesChanged = this.assignArmorPieceIds(data);
            this.indexArmorPieces(data);
        }

        if (save || piecesChanged)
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
            return "item";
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

        return value.isEmpty() ? "item" : value;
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
        if (this.runtimeItems.containsKey(registry))
        {
            return true;
        }

        CustomItemData occupant = this.byRegistryId.get(registry);

        if (occupant != null && !occupant.getId().equals(selfId))
        {
            return true;
        }

        return this.pieceByRegistryId.containsKey(registry);
    }

    private void clearArmorPieces(String entryId)
    {
        if (entryId == null)
        {
            return;
        }

        List<CustomItemData> old = this.armorPiecesByEntry.remove(entryId);

        if (old != null)
        {
            for (CustomItemData piece : old)
            {
                if (piece.registryId != null && this.pieceByRegistryId.get(piece.registryId) == piece)
                {
                    this.pieceByRegistryId.remove(piece.registryId);
                }
            }
        }
    }

    private boolean assignArmorPieceIds(CustomItemData data)
    {
        boolean changed = false;
        Set<String> occupied = new HashSet<String>();

        occupied.addAll(this.byRegistryId.keySet());
        occupied.addAll(this.pieceByRegistryId.keySet());
        occupied.addAll(this.pendingRegistryIds);
        String base = this.isValidRegistryId(data.registryId) ? data.registryId : "armor";

        for (int i = 0; i < 4; i++)
        {
            String id = data.armorPieceRegistryIds[i] == null ? "" : data.armorPieceRegistryIds[i];

            if (!this.isValidRegistryId(id) || occupied.contains(id) || id.equals(data.registryId))
            {
                String root = base + "_" + PIECE_SUFFIXES[i];
                String candidate = root;
                int suffix = 2;

                while (occupied.contains(candidate) || this.runtimeItems.containsKey(candidate)
                    || !this.isValidRegistryId(candidate))
                {
                    candidate = root + suffix;
                    suffix += 1;
                }

                data.armorPieceRegistryIds[i] = candidate;
                id = candidate;
                changed = true;
            }

            occupied.add(id);
        }

        return changed;
    }

    private void indexArmorPieces(CustomItemData data)
    {
        if (data == null || !data.armorSet || data.getId() == null)
        {
            return;
        }

        List<CustomItemData> pieces = new ArrayList<CustomItemData>(4);

        for (int i = 0; i < 4; i++)
        {
            CustomItemData piece = data.createArmorPiece(i);
            piece.registryId = data.armorPieceRegistryIds[i];
            pieces.add(piece);
            this.pieceByRegistryId.put(piece.registryId, piece);
        }

        this.armorPiecesByEntry.put(data.getId(), pieces);
    }

    private void persist(String name, CustomItemData data)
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
        CustomItemData data = new CustomItemData();

        data.deserializeNBT(tag);
        data.setId(name);

        CustomItemData existing = this.byId.get(name);
        String requested = data.registryId == null ? "" : data.registryId;
        String registry;

        if (existing != null && this.isValidRegistryId(existing.registryId))
        {
            registry = existing.registryId;
        }
        else if (this.isValidRegistryId(requested))
        {
            CustomItemData occupant = this.byRegistryId.get(requested);
            boolean takenByParent = occupant != null && !name.equals(occupant.getId());
            boolean takenByPiece = this.pieceByRegistryId.containsKey(requested);

            registry = takenByParent || takenByPiece
                ? this.uniqueRegistryId(requested, name) : requested;
        }
        else
        {
            registry = this.uniqueRegistryId(name, name);
        }

        data.registryId = registry;

        /* Keep the already registered piece ids of an existing armor set. */
        if (existing != null && existing.armorSet && data.armorSet)
        {
            for (int i = 0; i < 4; i++)
            {
                if (this.isValidRegistryId(existing.armorPieceRegistryIds[i]))
                {
                    data.armorPieceRegistryIds[i] = existing.armorPieceRegistryIds[i];
                }
            }
        }

        if (existing != null)
        {
            this.clearArmorPieces(name);
        }

        if (data.armorSet)
        {
            this.assignArmorPieceIds(data);
        }

        boolean result = this.persistChecked(name, data);

        if (result)
        {
            if (existing != null && existing.registryId != null && !existing.registryId.equals(registry))
            {
                CustomItemData mapped = this.byRegistryId.get(existing.registryId);

                if (mapped == existing)
                {
                    this.byRegistryId.remove(existing.registryId);
                }
            }

            this.byId.put(name, data);
            this.byRegistryId.put(registry, data);
            this.clearArmorPieces(name);

            if (data.armorSet)
            {
                this.indexArmorPieces(data);
            }
        }
        else if (existing != null && existing.armorSet)
        {
            /* Restore old piece mappings when writing failed. */
            this.indexArmorPieces(existing);
        }

        return result;
    }

    private boolean persistChecked(String name, CustomItemData data)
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
        CustomItemData existing = this.byId.get(name);
        boolean result = super.delete(name);

        if (result && existing != null)
        {
            this.byId.remove(name);
            this.clearArmorPieces(name);

            CustomItemData mapped = this.byRegistryId.get(existing.registryId);

            if (mapped == existing)
            {
                this.byRegistryId.remove(existing.registryId);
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

        String oldPrefix = "item:" + (folder ? oldId + "/" : oldId);
        String newPrefix = "item:" + (folder ? newId + "/" : newId);

        for (mchorse.mappet.api.blocks.CreativeTabData tab : mchorse.mappet.Mappet.creativeTabs.getTabs())
        {
            boolean changed = false;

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

    public void registerRuntime(CustomItemData data, Item item)
    {
        if (data == null || item == null || !this.isValidRegistryId(data.registryId))
        {
            return;
        }

        this.runtimeItems.put(data.registryId, item);
    }

    public boolean isRegistered(String registryId)
    {
        return registryId != null && this.runtimeItems.containsKey(registryId);
    }

    public Set<String> getRegisteredRegistryIds()
    {
        return Collections.unmodifiableSet(this.runtimeItems.keySet());
    }

    public Collection<Item> getRegisteredItems()
    {
        return this.runtimeItems.values();
    }

    public Map<String, Item> getRuntimeItems()
    {
        return Collections.unmodifiableMap(this.runtimeItems);
    }

    public Item getItemInstance(String registryId)
    {
        return registryId == null ? null : this.runtimeItems.get(registryId);
    }

    public void applySnapshot(NbtCompound snapshot)
    {
        this.byId.clear();
        this.byRegistryId.clear();
        this.pieceByRegistryId.clear();
        this.armorPiecesByEntry.clear();
        this.pendingRegistryIds.clear();

        if (snapshot == null)
        {
            return;
        }

        Set<String> claimed = new HashSet<String>();
        List<CustomItemData> parents = new ArrayList<CustomItemData>();

        for (String id : snapshot.getKeys())
        {
            NbtCompound tag = snapshot.getCompound(id);
            CustomItemData data = new CustomItemData();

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
            parents.add(data);
        }

        for (CustomItemData data : parents)
        {
            if (!data.armorSet)
            {
                continue;
            }

            Set<String> occupied = new HashSet<String>(this.byRegistryId.keySet());
            occupied.addAll(this.pieceByRegistryId.keySet());
            String base = this.isValidRegistryId(data.registryId) ? data.registryId : "armor";

            for (int i = 0; i < 4; i++)
            {
                String pieceId = data.armorPieceRegistryIds[i] == null ? "" : data.armorPieceRegistryIds[i];

                if (!this.isValidRegistryId(pieceId) || occupied.contains(pieceId))
                {
                    String root = base + "_" + PIECE_SUFFIXES[i];
                    String candidate = root;
                    int suffix = 2;

                    while (occupied.contains(candidate) || !this.isValidRegistryId(candidate))
                    {
                        candidate = root + suffix;
                        suffix += 1;
                    }

                    data.armorPieceRegistryIds[i] = candidate;
                    pieceId = candidate;
                }

                occupied.add(pieceId);
            }

            this.indexArmorPieces(data);
        }
    }

    public NbtCompound createSnapshot()
    {
        NbtCompound snapshot = new NbtCompound();

        for (Map.Entry<String, CustomItemData> entry : this.byId.entrySet())
        {
            snapshot.put(entry.getKey(), entry.getValue().serializeNBT());
        }

        return snapshot;
    }
}
