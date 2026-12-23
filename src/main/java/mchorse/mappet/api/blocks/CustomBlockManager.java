package mchorse.mappet.api.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.manager.BaseManager;
import net.minecraft.nbt.NbtCompound;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Loads custom block definitions from config/mappet/blocks and assigns pool slots. */
public class CustomBlockManager extends BaseManager<CustomBlockData>
{
    public static final int POOL_SIZE = 256;

    private final Map<String, CustomBlockData> byId = new HashMap<String, CustomBlockData>();
    private final Map<Integer, CustomBlockData> bySlot = new HashMap<Integer, CustomBlockData>();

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

    public CustomBlockData getDefinition(int slot)
    {
        return this.bySlot.get(slot);
    }

    @Override
    public CustomBlockData load(String id)
    {
        CustomBlockData data = super.load(id);

        if (data != null)
        {
            data.setId(id);

            CustomBlockData occupant = data.slot >= 0 && data.slot < POOL_SIZE ? this.bySlot.get(data.slot) : null;

            if (data.slot < 0 || data.slot >= POOL_SIZE || (occupant != null && !id.equals(occupant.getId())))
            {
                int slot = this.findFreeSlot(data.slot);

                if (slot >= 0)
                {
                    data.slot = slot;
                    super.save(id, data.serializeNBT());
                }
            }

            if (data.slot >= 0 && data.slot < POOL_SIZE && (this.bySlot.get(data.slot) == null
                || id.equals(this.bySlot.get(data.slot).getId())))
            {
                this.registerCatalog(data);
            }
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
            data = this.load(id);

            if (data != null)
            {
                this.registerCatalog(data);
            }
        }

        return data;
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
        this.bySlot.clear();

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
            CustomBlockData data = super.load(id);

            if (data == null)
            {
                continue;
            }

            data.setId(id);

            int slot = data.slot;

            if (slot < 0 || slot >= POOL_SIZE || this.bySlot.containsKey(slot))
            {
                slot = this.findFreeSlot();

                if (slot < 0)
                {
                    continue;
                }

                data.slot = slot;
                super.save(id, data.serializeNBT());
            }

            this.byId.put(id, data);
            this.bySlot.put(slot, data);
        }
    }

    @Override
    public boolean save(String name, NbtCompound tag)
    {
        CustomBlockData data = new CustomBlockData();

        data.deserializeNBT(tag);
        data.setId(name);

        int desired = data.slot;
        CustomBlockData existing = this.byId.get(name);
        int slot = desired;

        if (slot < 0 || slot >= POOL_SIZE)
        {
            slot = existing != null && existing.slot >= 0 && existing.slot < POOL_SIZE
                ? existing.slot : this.findFreeSlot(desired);
        }
        else
        {
            CustomBlockData occupant = this.bySlot.get(slot);

            if (occupant != null && occupant != existing && !occupant.getId().equals(name))
            {
                slot = existing != null && existing.slot >= 0 && existing.slot < POOL_SIZE
                    ? existing.slot : this.findFreeSlot(slot);
            }
        }

        if (slot < 0)
        {
            return false;
        }

        data.slot = slot;
        boolean result = super.save(name, data.serializeNBT());

        if (result)
        {
            if (existing != null && existing.slot != slot)
            {
                this.bySlot.remove(existing.slot);
            }

            this.byId.put(name, data);
            this.bySlot.put(slot, data);
        }

        return result;
    }

    @Override
    public boolean delete(String name)
    {
        CustomBlockData existing = this.byId.get(name);
        boolean result = super.delete(name);

        if (result && existing != null)
        {
            this.byId.remove(name);
            this.bySlot.remove(existing.slot);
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
        if (Mappet.creativeTabs == null)
        {
            return;
        }

        String oldPrefix = folder ? oldId + "/" : oldId;
        String newPrefix = folder ? newId + "/" : newId;

        for (CreativeTabData tab : Mappet.creativeTabs.getTabs())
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
                Mappet.creativeTabs.save(tab.getId(), tab.serializeNBT());
            }
        }
    }

    private int findFreeSlot()
    {
        return this.findFreeSlot(-1);
    }

    private int findFreeSlot(int preferred)
    {
        Set<Integer> used = new HashSet<Integer>(this.bySlot.keySet());

        if (preferred >= 0 && preferred < POOL_SIZE && !used.contains(preferred))
        {
            return preferred;
        }

        for (int i = 0; i < POOL_SIZE; i++)
        {
            if (!used.contains(i))
            {
                return i;
            }
        }

        return -1;
    }

    public void registerCatalog(CustomBlockData data)
    {
        if (data == null || data.getId() == null)
        {
            return;
        }

        if (data.slot < 0 || data.slot >= POOL_SIZE)
        {
            data.slot = this.findFreeSlot();

            if (data.slot < 0)
            {
                return;
            }

            super.save(data.getId(), data.serializeNBT());
        }

        this.byId.put(data.getId(), data);
        this.bySlot.put(data.slot, data);
    }

    public void applySnapshot(NbtCompound snapshot)
    {
        this.byId.clear();
        this.bySlot.clear();

        if (snapshot == null)
        {
            return;
        }

        for (String id : snapshot.getKeys())
        {
            NbtCompound tag = snapshot.getCompound(id);
            CustomBlockData data = new CustomBlockData();

            data.deserializeNBT(tag);
            data.setId(id);

            if (data.slot >= 0 && data.slot < POOL_SIZE)
            {
                this.byId.put(id, data);
                this.bySlot.put(data.slot, data);
            }
        }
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
