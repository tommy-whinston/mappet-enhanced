package mchorse.mappet.api.scripts.user.content;

import java.util.List;

/**
 * Script access to custom recipes and their synchronization.
 */
public interface IScriptRecipeManager
{
    List<String> getIds();

    IScriptRecipe get(String id);

    IScriptRecipe create(String id);

    boolean remove(String id);

    /** Rebuilds and broadcasts the recipe list to every online player. */
    boolean apply();

    /** Reloads recipe definitions from disk and applies them. */
    boolean reload();
}
