package mchorse.mappet.api.scripts.user.content;

import java.util.List;

/**
 * Script wrapper around a custom recipe definition from
 * {@code config/mappet/recipes}.
 *
 * <p>Obtained from the recipe manager via
 * {@code mappet.getRecipes().get(id)}. Changes such as result, ingredients,
 * category or cooking time must be persisted with {@link #save()}, which also
 * synchronizes recipes to online players.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
 *
 *     if (recipe === null)
 *     {
 *         c.send("Recipe 'ruby_pickaxe' not found");
 *         return;
 *     }
 *
 *     recipe.setType("crafting_shapeless");
 *     recipe.setResult("minecraft:diamond_pickaxe");
 *     recipe.setResultCount(2);
 *     recipe.setIngredient(0, "minecraft:diamond");
 *     recipe.setIngredient(1, "minecraft:stick");
 *     recipe.setCategory("EQUIPMENT");
 *     recipe.setGroup("tools");
 *
 *     if (recipe.save())
 *     {
 *         c.send("Saved " + recipe.getId() + " (" + recipe.getType() + "): " + recipe.getResult() + " x" + recipe.getResultCount());
 *     }
 * }
 * }</pre>
 */
public interface IScriptRecipe
{
    /**
     * Get the recipe definition ID (the file name without extension).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         c.send("Recipe ID: " + recipe.getId());
     *     }
     * }
     * }</pre>
     *
     * @return recipe definition ID
     */
    String getId();

    /**
     * Get the normalized recipe type: {@code "crafting"},
     * {@code "crafting_shapeless"}, {@code "smelting"}, {@code "blasting"},
     * {@code "smoking"}, {@code "campfire_cooking"}, {@code "stonecutting"} or
     * {@code "smithing"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         c.send("Recipe type: " + recipe.getType());
     *     }
     * }
     * }</pre>
     *
     * @return normalized recipe type
     */
    String getType();

    /**
     * Set the recipe type. Unknown or empty values fall back to
     * {@code "crafting"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         recipe.setType("smelting");
     *         recipe.setCookingTime(200);
     *         recipe.save();
     *     }
     * }
     * }</pre>
     *
     * @param type recipe type name
     */
    void setType(String type);

    /**
     * Get the item ID produced by this recipe, or an empty string when the
     * result is not set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         c.send("Result: " + recipe.getResult());
     *     }
     * }
     * }</pre>
     *
     * @return resulting item ID, or an empty string
     */
    String getResult();

    /**
     * Set the item ID produced by this recipe, for example
     * {@code "minecraft:diamond_pickaxe"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         recipe.setResult("minecraft:diamond_pickaxe");
     *         recipe.save();
     *     }
     * }
     * }</pre>
     *
     * @param result resulting item ID
     */
    void setResult(String result);

    /**
     * Get the number of items produced by this recipe (between 1 and 64).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         c.send("Result count: " + recipe.getResultCount());
     *     }
     * }
     * }</pre>
     *
     * @return number of resulting items
     */
    int getResultCount();

    /**
     * Set the number of items produced by this recipe. The value is clamped
     * between 1 and 64.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         recipe.setResultCount(2);
     *         recipe.save();
     *     }
     * }
     * }</pre>
     *
     * @param count number of resulting items
     */
    void setResultCount(int count);

    /**
     * Get a copy of the recipe's nine ingredient slots. Each entry is an item
     * ID, a {@code #tag} entry or an empty string for an empty slot.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         var ingredients = recipe.getIngredients();
     *
     *         for (var i = 0; i < ingredients.size(); i++)
     *         {
     *             c.send("Slot " + i + ": " + ingredients.get(i));
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return list of nine ingredient slots
     */
    List<String> getIngredients();

    /**
     * Get the ingredient at the given slot index. Returns an empty string when
     * the index is outside of the recipe's nine slots.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         c.send("First ingredient: " + recipe.getIngredient(0));
     *     }
     * }
     * }</pre>
     *
     * @param index ingredient slot index from 0 to 8
     * @return ingredient item ID or tag, or an empty string
     */
    String getIngredient(int index);

    /**
     * Set the ingredient in the given slot to an item ID or a {@code #tag}
     * entry. Passing {@code null} clears the slot; indices outside 0..8 are
     * ignored.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         recipe.setIngredient(0, "minecraft:diamond");
     *         recipe.setIngredient(1, "minecraft:stick");
     *         recipe.setIngredient(2, "minecraft:stick");
     *         recipe.save();
     *     }
     * }
     * }</pre>
     *
     * @param index ingredient slot index from 0 to 8
     * @param value ingredient item ID or tag, or {@code null} to clear
     */
    void setIngredient(int index, String value);

    /**
     * Get the recipe book group name, or an empty string when the recipe is
     * not grouped.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         c.send("Recipe group: " + recipe.getGroup());
     *     }
     * }
     * }</pre>
     *
     * @return recipe book group name, or an empty string
     */
    String getGroup();

    /**
     * Set the recipe book group name. Passing {@code null} clears the group.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         recipe.setGroup("tools");
     *         recipe.save();
     *     }
     * }
     * }</pre>
     *
     * @param group recipe book group name
     */
    void setGroup(String group);

    /**
     * Get the normalized recipe category: {@code "MISC"}, {@code "BUILDING"},
     * {@code "REDSTONE"}, {@code "EQUIPMENT"}, {@code "FOOD"} or
     * {@code "BLOCKS"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         c.send("Recipe category: " + recipe.getCategory());
     *     }
     * }
     * }</pre>
     *
     * @return recipe category
     */
    String getCategory();

    /**
     * Set the recipe category. Categories unsupported by the current recipe
     * type are normalized to {@code "MISC"}; {@code null} also becomes
     * {@code "MISC"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         recipe.setCategory("EQUIPMENT");
     *         recipe.save();
     *     }
     * }
     * }</pre>
     *
     * @param category recipe category name
     */
    void setCategory(String category);

    /**
     * Get the experience awarded when this recipe is used for smelting or
     * cooking.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         c.send("Experience: " + recipe.getExperience());
     *     }
     * }
     * }</pre>
     *
     * @return experience awarded by the recipe
     */
    double getExperience();

    /**
     * Set the experience awarded by this recipe. The value is clamped between
     * 0 and 1000.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         recipe.setExperience(0.7);
     *         recipe.save();
     *     }
     * }
     * }</pre>
     *
     * @param experience experience value from 0 to 1000
     */
    void setExperience(double experience);

    /**
     * Get the cooking time in ticks used by smelting, blasting, smoking and
     * campfire cooking recipes.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         c.send("Cooking time: " + recipe.getCookingTime() + " ticks");
     *     }
     * }
     * }</pre>
     *
     * @return cooking time in ticks
     */
    int getCookingTime();

    /**
     * Set the cooking time in ticks. The value is clamped between 1 and 72000.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         recipe.setCookingTime(100);
     *         recipe.save();
     *     }
     * }
     * }</pre>
     *
     * @param ticks cooking time in ticks
     */
    void setCookingTime(int ticks);

    /**
     * Check whether the recipe toast notification is shown when this recipe is
     * unlocked.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         c.send("Shows notification: " + recipe.isShowNotification());
     *     }
     * }
     * }</pre>
     *
     * @return whether the toast notification is shown
     */
    boolean isShowNotification();

    /**
     * Enable or disable the recipe toast notification shown when this recipe
     * is unlocked.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         recipe.setShowNotification(false);
     *         recipe.save();
     *     }
     * }
     * }</pre>
     *
     * @param show whether to show the toast notification
     */
    void setShowNotification(boolean show);

    /**
     * Persists the recipe and synchronizes recipes to online players.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         recipe.setResultCount(2);
     *
     *         if (recipe.save())
     *         {
     *             c.send("Recipe saved");
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return whether the recipe was saved
     */
    boolean save();

    /**
     * Deletes the recipe from disk and synchronizes the recipe list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null && recipe.delete())
     *     {
     *         c.send("Recipe deleted");
     *     }
     * }
     * }</pre>
     *
     * @return whether the recipe was deleted
     */
    boolean delete();
}
