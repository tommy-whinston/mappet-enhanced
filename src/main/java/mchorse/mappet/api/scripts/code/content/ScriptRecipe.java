package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.recipes.CustomRecipes;
import mchorse.mappet.api.recipes.RecipeData;
import mchorse.mappet.api.scripts.user.content.IScriptRecipe;

import java.util.ArrayList;
import java.util.List;

/**
 * Script wrapper around a {@link RecipeData} definition.
 */
public class ScriptRecipe implements IScriptRecipe
{
    private final String id;
    private RecipeData data;

    public ScriptRecipe(String id, RecipeData data)
    {
        this.id = id;
        this.data = data;
    }

    public RecipeData getData()
    {
        return this.data;
    }

    @Override
    public String getId()
    {
        return this.id;
    }

    @Override
    public String getType()
    {
        return RecipeData.normalizeType(this.data.type);
    }

    @Override
    public void setType(String type)
    {
        this.data.type = RecipeData.normalizeType(type);
    }

    @Override
    public String getResult()
    {
        return this.data.result == null ? "" : this.data.result;
    }

    @Override
    public void setResult(String result)
    {
        this.data.result = result == null ? "" : result;
    }

    @Override
    public int getResultCount()
    {
        return this.data.resultCount;
    }

    @Override
    public void setResultCount(int count)
    {
        this.data.resultCount = Math.max(1, Math.min(64, count));
    }

    @Override
    public List<String> getIngredients()
    {
        return new ArrayList<String>(this.data.ingredients);
    }

    @Override
    public String getIngredient(int index)
    {
        return this.data.getIngredient(index);
    }

    @Override
    public void setIngredient(int index, String value)
    {
        this.data.setIngredient(index, value);
    }

    @Override
    public String getGroup()
    {
        return this.data.group == null ? "" : this.data.group;
    }

    @Override
    public void setGroup(String group)
    {
        this.data.group = group == null ? "" : group;
    }

    @Override
    public String getCategory()
    {
        return RecipeData.normalizeCategory(this.getType(), this.data.category);
    }

    @Override
    public void setCategory(String category)
    {
        this.data.category = category == null ? "MISC" : category;
    }

    @Override
    public double getExperience()
    {
        return this.data.experience;
    }

    @Override
    public void setExperience(double experience)
    {
        this.data.experience = Math.max(0D, Math.min(1000D, experience));
    }

    @Override
    public int getCookingTime()
    {
        return this.data.cookingTime;
    }

    @Override
    public void setCookingTime(int ticks)
    {
        this.data.cookingTime = Math.max(1, Math.min(72000, ticks));
    }

    @Override
    public boolean isShowNotification()
    {
        return this.data.showNotification;
    }

    @Override
    public void setShowNotification(boolean show)
    {
        this.data.showNotification = show;
    }

    @Override
    public boolean save()
    {
        if (Mappet.customRecipes == null || this.id == null || this.id.isEmpty())
        {
            return false;
        }

        this.data.setId(this.id);

        boolean result = Mappet.customRecipes.save(this.id, this.data.serializeNBT());

        if (result)
        {
            RecipeData updated = Mappet.customRecipes.getDefinition(this.id);

            if (updated != null)
            {
                this.data = updated;
            }

            CustomRecipes.applyAndSync(Mappet.server);
        }

        return result;
    }

    @Override
    public boolean delete()
    {
        if (Mappet.customRecipes == null || this.id == null)
        {
            return false;
        }

        boolean result = Mappet.customRecipes.delete(this.id);

        if (result)
        {
            CustomRecipes.applyAndSync(Mappet.server);
        }

        return result;
    }
}
