package mchorse.mappet.api.schematics;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.manager.BaseManager;
import mchorse.mappet.api.utils.manager.ManagerCache;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtCompound;

import java.io.File;
import java.io.IOException;

public class SchematicManager extends BaseManager<Schematic>
{
    public SchematicManager(File folder)
    {
        super(folder);
    }

    @Override
    protected Schematic createData(String id, NbtCompound tag)
    {
        Schematic schematic = new Schematic(0, 0, 0);
        schematic.deserializeNBT(tag);
        return schematic;
    }

    @Override
    public boolean save(String id, Schematic data)
    {
        try
        {
            NbtIo.write(data.serializeNBT(), this.getFile(id));
        }
        catch (IOException e)
        {
            e.printStackTrace();

            return false;
        }

        return true;
    }

    @Override
    protected NbtCompound getCached(String id) throws Exception
    {
        NbtCompound tag = null;
        File file = this.getFile(id);
        boolean isCaching = Mappet.generalDataCaching.get();
        long lastUpdated = file.lastModified();

        if (isCaching)
        {
            ManagerCache cache = this.cache.get(id);

            if (cache != null)
            {
                /* This is necessary for update if the files were edited externally,
                 * because dashboard save will clear the cache for sure */
                if (cache.lastUpdated < lastUpdated)
                {
                    this.cache.remove(id);
                }
                else
                {
                    tag = cache.tag;

                    cache.update();
                }

                this.doExpirationCheck();
            }
        }

        if (tag == null)
        {
            tag = NbtIo.read(file);

            if (isCaching)
            {
                this.cache.put(id, new ManagerCache(tag, lastUpdated));
            }
        }

        return tag;
    }

    @Override
    protected String getExtension()
    {
        return ".schematic";
    }
}