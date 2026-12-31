package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.recipes.CustomRecipeManager;
import mchorse.mappet.api.recipes.CustomRecipes;
import mchorse.mappet.api.recipes.RecipeData;
import mchorse.mappet.api.scripts.user.content.IScriptRecipe;
import mchorse.mappet.api.scripts.user.content.IScriptRecipeManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Script implementation for the custom recipe manager.
 */
public class ScriptRecipeManager implements IScriptRecipeManager
{
    private CustomRecipeManager manager()
    {
        return Mappet.customRecipes;
    }

    @Override
    public List<String> getIds()
    {
        CustomRecipeManager manager = this.manager();

        return manager == null ? new ArrayList<String>() : manager.getDefinitionIds();
    }

    @Override
    public IScriptRecipe get(String id)
    {
        CustomRecipeManager manager = this.manager();

        if (manager == null || id == null || id.isEmpty())
        {
            return null;
        }

        RecipeData data = manager.getDefinition(id);

        return data == null ? null : new ScriptRecipe(id, data);
    }

    @Override
    public IScriptRecipe create(String id)
    {
        CustomRecipeManager manager = this.manager();

        if (manager == null || id == null)
        {
            return null;
        }

        String trimmed = id.trim();

        if (trimmed.isEmpty() || manager.exists(trimmed))
        {
            return null;
        }

        RecipeData data = new RecipeData();

        data.setId(trimmed);

        return new ScriptRecipe(trimmed, data);
    }

    @Override
    public boolean remove(String id)
    {
        CustomRecipeManager manager = this.manager();

        if (manager == null || id == null || !manager.delete(id))
        {
            return false;
        }

        CustomRecipes.applyAndSync(Mappet.server);

        return true;
    }

    @Override
    public boolean apply()
    {
        if (Mappet.server == null)
        {
            return false;
        }

        CustomRecipes.applyAndSync(Mappet.server);

        return true;
    }

    @Override
    public boolean reload()
    {
        CustomRecipeManager manager = this.manager();

        if (manager == null)
        {
            return false;
        }

        manager.reloadCatalog();

        if (Mappet.server != null)
        {
            CustomRecipes.applyAndSync(Mappet.server);
        }

        return true;
    }
}
