package mchorse.mappet.api.utils.manager;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.AbstractData;
import mchorse.mappet.utils.NBTToJsonLike;
import net.minecraft.nbt.NbtCompound;

import java.io.File;

/**
 * Base JSON manager which loads and saves different data
 * structures based upon NBT
 */
public abstract class BaseManager <T extends AbstractData> extends FolderManager<T>
{
    /**
     * External file edits are only detected this often per cached entry. This
     * avoids a {@link File#lastModified()} syscall on every load, which is
     * especially expensive on Windows when HUDs/scripts are queried per tick.
     */
    private static final long CACHE_VALIDATION_INTERVAL = 500L;

    public BaseManager(File folder)
    {
        super(folder);
    }

    @Override
    public final T create(String id, NbtCompound tag)
    {
        T data = this.createData(id, tag);

        data.setId(id);

        return data;
    }

    protected abstract T createData(String id, NbtCompound tag);

    @Override
    public T load(String id)
    {
        try
        {
            NbtCompound tag = this.getCached(id);
            T data = this.create(id, tag);

            return data;
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Get cached NBT tag compound from given file by ID
     */
    protected NbtCompound getCached(String id) throws Exception
    {
        NbtCompound tag = null;
        File file = this.getFile(id);
        boolean isCaching = Mappet.generalDataCaching.get();
        long lastUpdated = -1L;

        if (isCaching)
        {
            ManagerCache cache = this.cache.get(id);

            if (cache != null)
            {
                long now = System.currentTimeMillis();

                /* Checking the file timestamp on every load is expensive (and
                 * especially so on Windows). Dashboard saves clear the cache
                 * directly, so external edits can safely be picked up with a
                 * small delay instead. */
                if (now - cache.lastChecked >= CACHE_VALIDATION_INTERVAL)
                {
                    cache.lastChecked = now;
                    lastUpdated = file.lastModified();

                    if (cache.lastUpdated < lastUpdated)
                    {
                        this.cache.remove(id);
                        cache = null;
                    }
                }

                if (cache != null)
                {
                    tag = cache.tag;

                    cache.update();
                    this.doExpirationCheck();
                }
            }
        }

        if (tag == null)
        {
            if (lastUpdated < 0L)
            {
                lastUpdated = file.lastModified();
            }

            tag = NBTToJsonLike.read(file);

            if (isCaching)
            {
                this.cache.put(id, new ManagerCache(tag, lastUpdated));
            }
        }

        return tag;
    }

    public boolean save(String id, T data)
    {
        return this.save(id, data.serializeNBT());
    }

    @Override
    public boolean save(String name, NbtCompound tag)
    {
        try
        {
            NBTToJsonLike.write(this.getFile(name), tag);
            this.cache.remove(name);

            return true;
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        return false;
    }
}