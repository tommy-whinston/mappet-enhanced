package mchorse.mappet.api.recipes;

import mchorse.mappet.api.utils.manager.BaseManager;
import net.minecraft.nbt.NbtCompound;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Loads custom recipe definitions from config/mappet/recipes. */
public class CustomRecipeManager extends BaseManager<RecipeData>
{
    private final Map<String, RecipeData> byId = new java.util.concurrent.ConcurrentHashMap<String, RecipeData>();

    public CustomRecipeManager(File folder)
    {
        super(folder);
    }

    @Override
    protected RecipeData createData(String id, NbtCompound tag)
    {
        RecipeData data = new RecipeData();

        if (tag != null)
        {
            data.deserializeNBT(tag);
        }

        return data;
    }

    @Override
    public RecipeData load(String id)
    {
        RecipeData data = super.load(id);

        if (data != null)
        {
            data.setId(id);
        }

        return data;
    }

    public RecipeData getDefinition(String id)
    {
        if (id == null || id.isEmpty())
        {
            return null;
        }

        RecipeData data = this.byId.get(id);

        if (data == null && this.exists(id))
        {
            data = super.load(id);

            if (data != null)
            {
                data.setId(id);
                this.byId.put(id, data);
            }
        }

        return data;
    }

    public List<RecipeData> getDefinitions()
    {
        return new ArrayList<RecipeData>(this.byId.values());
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
            RecipeData data = super.load(id);

            if (data != null)
            {
                data.setId(id);
                this.byId.put(id, data);
            }
        }
    }

    @Override
    public boolean save(String name, NbtCompound tag)
    {
        boolean result = super.save(name, tag);

        if (result)
        {
            RecipeData data = new RecipeData();
            data.setId(name);
            data.deserializeNBT(tag);
            this.byId.put(name, data);
        }

        return result;
    }

    @Override
    public boolean delete(String name)
    {
        boolean result = super.delete(name);

        if (result)
        {
            this.byId.remove(name);
        }

        return result;
    }

    @Override
    public boolean rename(String id, String newId)
    {
        boolean result = super.rename(id, newId);

        if (result)
        {
            this.reloadCatalog();
        }

        return result;
    }
}
