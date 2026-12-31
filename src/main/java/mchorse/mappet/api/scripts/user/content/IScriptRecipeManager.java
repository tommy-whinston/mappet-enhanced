package mchorse.mappet.api.scripts.user.content;

import java.util.List;

/**
 * Script access to custom recipes and their synchronization. Obtain the
 * manager through {@code mappet.getRecipes()}.
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var recipes = mappet.getRecipes();
 *     var recipe = recipes.create("ruby_pickaxe");
 *
 *     if (recipe !== null)
 *     {
 *         recipe.setType("crafting");
 *         recipe.setResult("minecraft:diamond_pickaxe");
 *         recipe.setIngredient(0, "minecraft:diamond");
 *         recipe.save();
 *     }
 *
 *     c.send("Recipes: " + recipes.getIds().size() + ", applied: " + recipes.apply());
 * }
 * }</pre>
 */
public interface IScriptRecipeManager
{
    /**
     * Get definition IDs of all custom recipes.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipes = mappet.getRecipes();
     *
     *     for each (var id in recipes.getIds())
     *     {
     *         c.send("Recipe: " + id);
     *     }
     * }
     * }</pre>
     */
    List<String> getIds();

    /**
     * Get a custom recipe by its definition ID, or null when it doesn't exist.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().get("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         c.send("Result: " + recipe.getResult() + " x" + recipe.getResultCount());
     *     }
     * }
     * }</pre>
     */
    IScriptRecipe get(String id);

    /**
     * Create a new unsaved custom recipe with the given ID. Returns null when
     * the ID is empty or a recipe with that ID already exists. Call
     * {@link IScriptRecipe#save()} to persist it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipes().create("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         recipe.setType("crafting");
     *         recipe.setResult("minecraft:diamond_pickaxe");
     *         recipe.setIngredient(0, "minecraft:diamond");
     *         recipe.save();
     *     }
     * }
     * }</pre>
     */
    IScriptRecipe create(String id);

    /**
     * Remove a custom recipe by its ID and synchronize the recipe list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (mappet.getRecipes().remove("ruby_pickaxe"))
     *     {
     *         c.send("Recipe removed");
     *     }
     * }
     * }</pre>
     *
     * @return whether the recipe existed and was removed.
     */
    boolean remove(String id);

    /**
     * Rebuilds and broadcasts the recipe list to every online player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipes = mappet.getRecipes();
     *
     *     if (!recipes.apply())
     *     {
     *         c.send("Recipes could not be applied");
     *     }
     * }
     * }</pre>
     *
     * @return whether the recipes were applied.
     */
    boolean apply();

    /**
     * Reloads recipe definitions from disk and applies them.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipes = mappet.getRecipes();
     *
     *     if (recipes.reload())
     *     {
     *         c.send("Recipes reloaded: " + recipes.getIds().size());
     *     }
     * }
     * }</pre>
     *
     * @return whether the recipes were reloaded.
     */
    boolean reload();
}
