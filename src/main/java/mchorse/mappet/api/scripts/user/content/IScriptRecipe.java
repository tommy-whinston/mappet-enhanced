package mchorse.mappet.api.scripts.user.content;

import java.util.List;

/**
 * Script wrapper around a custom recipe definition from
 * {@code config/mappet/recipes}.
 */
public interface IScriptRecipe
{
    String getId();

    String getType();

    void setType(String type);

    String getResult();

    void setResult(String result);

    int getResultCount();

    void setResultCount(int count);

    List<String> getIngredients();

    String getIngredient(int index);

    void setIngredient(int index, String value);

    String getGroup();

    void setGroup(String group);

    String getCategory();

    void setCategory(String category);

    double getExperience();

    void setExperience(double experience);

    int getCookingTime();

    void setCookingTime(int ticks);

    boolean isShowNotification();

    void setShowNotification(boolean show);

    /** Persists the recipe and synchronizes recipes to online players. */
    boolean save();

    /** Deletes the recipe from disk and synchronizes the recipe list. */
    boolean delete();
}
