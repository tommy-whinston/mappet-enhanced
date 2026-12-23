package mchorse.mappet.api.blocks;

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

/** Loads custom creative tab definitions from config/mappet/creative_tabs. */
public class CreativeTabManager extends BaseManager<CreativeTabData>
{
    public static final int POOL_SIZE = 32;

    private final Map<String, CreativeTabData> byId = new HashMap<String, CreativeTabData>();
    private final Map<Integer, CreativeTabData> bySlot = new HashMap<Integer, CreativeTabData>();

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

            CreativeTabData occupant = data.slot >= 0 && data.slot < POOL_SIZE ? this.bySlot.get(data.slot) : null;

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

    public CreativeTabData getTab(int slot)
    {
        return this.bySlot.get(slot);
    }

    public CreativeTabData getTab(String id)
    {
        if (id == null || id.isEmpty())
        {
            return null;
        }

        CreativeTabData data = this.byId.get(id);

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

    public List<CreativeTabData> getTabs()
    {
        return new ArrayList<CreativeTabData>(this.byId.values());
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
            CreativeTabData data = super.load(id);

            if (data == null)
            {
                continue;
            }

            data.setId(id);

            int slot = data.slot;

            if (slot < 0 || slot >= POOL_SIZE || this.bySlot.containsKey(slot))
            {
                slot = this.findFreeSlot(-1);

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
        CreativeTabData data = new CreativeTabData();

        data.deserializeNBT(tag);
        data.setId(name);

        CreativeTabData existing = this.byId.get(name);
        int slot = data.slot;

        if (slot < 0 || slot >= POOL_SIZE)
        {
            slot = existing != null && existing.slot >= 0 ? existing.slot : this.findFreeSlot(slot);
        }
        else
        {
            CreativeTabData occupant = this.bySlot.get(slot);

            if (occupant != null && occupant != existing && !occupant.getId().equals(name))
            {
                slot = existing != null && existing.slot >= 0 ? existing.slot : this.findFreeSlot(slot);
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
        CreativeTabData existing = this.byId.get(name);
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
        }

        return result;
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

    public void registerCatalog(CreativeTabData data)
    {
        if (data == null || data.getId() == null)
        {
            return;
        }

        if (data.slot < 0 || data.slot >= POOL_SIZE)
        {
            data.slot = this.findFreeSlot(-1);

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
            CreativeTabData data = new CreativeTabData();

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

        for (Map.Entry<String, CreativeTabData> entry : this.byId.entrySet())
        {
            snapshot.put(entry.getKey(), entry.getValue().serializeNBT());
        }

        return snapshot;
    }
}
