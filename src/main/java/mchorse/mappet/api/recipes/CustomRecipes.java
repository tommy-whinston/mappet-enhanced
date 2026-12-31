package mchorse.mappet.api.recipes;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.blocks.CustomContentHelper;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Builds and injects recipes from config/mappet/recipes into the server recipe manager. */
public final class CustomRecipes
{
    private static final Map<RecipeManager, Set<Identifier>> INJECTED = new java.util.concurrent.ConcurrentHashMap<RecipeManager, Set<Identifier>>();
    private static final char[] PATTERN_KEYS = "ABCDEFGHI".toCharArray();

    private CustomRecipes()
    {}

    public static Identifier recipeIdFor(RecipeData data)
    {
        String namespace = CustomContentHelper.resourceNamespace();
        String raw = data == null || data.getId() == null ? "recipe" : data.getId().toLowerCase(Locale.ROOT);
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < raw.length(); i++)
        {
            char c = raw.charAt(i);

            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '/' || c == '.' || c == '_' || c == '-')
            {
                builder.append(c);
            }
            else
            {
                builder.append('_');
            }
        }

        String path = builder.toString();

        while (path.startsWith("/"))
        {
            path = path.substring(1);
        }

        while (path.endsWith("/"))
        {
            path = path.substring(0, path.length() - 1);
        }

        if (path.isEmpty())
        {
            path = "recipe";
        }

        return new Identifier(namespace, path);
    }

    /** Rebuilds and injects all custom recipes, then sends the recipe list to every player. */
    public static void applyAndSync(MinecraftServer server)
    {
        if (server == null)
        {
            return;
        }

        RecipeManager manager = server.getRecipeManager();

        if (manager == null)
        {
            return;
        }

        applyToManager(manager);

        try
        {
            if (server.getPlayerManager() != null)
            {
                server.getPlayerManager().sendToAll(
                    new net.minecraft.network.packet.s2c.play.SynchronizeRecipesS2CPacket(manager.values()));
            }
        }
        catch (Exception e)
        {
            Mappet.LOGGER.error("Failed to synchronize custom recipes", e);
        }
    }

    /** Merges custom recipes into the given recipe manager without losing vanilla recipes. */
    public static void applyToManager(RecipeManager manager)
    {
        if (manager == null)
        {
            return;
        }

        Map<Identifier, Recipe<?>> custom = buildRecipes();
        Set<Identifier> previous = INJECTED.get(manager);

        if (previous == null)
        {
            previous = Collections.emptySet();
        }

        if (custom.isEmpty() && previous.isEmpty())
        {
            return;
        }

        List<Recipe<?>> merged = new ArrayList<Recipe<?>>();

        for (Recipe<?> recipe : manager.values())
        {
            Identifier id = recipe.getId();

            if (!custom.containsKey(id) && !previous.contains(id))
            {
                merged.add(recipe);
            }
        }

        merged.addAll(custom.values());
        manager.setRecipes(merged);
        INJECTED.put(manager, new HashSet<Identifier>(custom.keySet()));
    }

    public static Map<Identifier, Recipe<?>> buildRecipes()
    {
        Map<Identifier, Recipe<?>> result = new LinkedHashMap<Identifier, Recipe<?>>();

        if (Mappet.customRecipes == null)
        {
            return result;
        }

        List<RecipeData> definitions = Mappet.customRecipes.getDefinitions();
        definitions.sort((a, b) -> String.valueOf(a.getId()).compareTo(String.valueOf(b.getId())));

        for (RecipeData data : definitions)
        {
            try
            {
                Identifier id = recipeIdFor(data);
                JsonObject json = buildJson(data);

                if (json == null)
                {
                    continue;
                }

                Recipe<?> recipe = RecipeManager.deserialize(id, json);

                if (recipe != null)
                {
                    result.put(id, recipe);
                }
            }
            catch (Exception e)
            {
                Mappet.LOGGER.warn("Failed to build custom recipe {}: {}", data == null ? "?" : data.getId(), e.toString());
            }
        }

        return result;
    }

    private static JsonObject buildJson(RecipeData data)
    {
        if (data == null)
        {
            return null;
        }

        String type = RecipeData.normalizeType(data.type);
        String resultId = data.result == null ? "" : data.result.trim();

        if (resultId.isEmpty() || Identifier.tryParse(resultId) == null)
        {
            return null;
        }

        JsonObject json = new JsonObject();
        String group = data.group == null ? "" : data.group;

        switch (type)
        {
            case "crafting" ->
            {
                json.addProperty("type", "minecraft:crafting_shaped");
                JsonArray pattern = new JsonArray();
                JsonObject key = new JsonObject();
                boolean any = false;

                for (int row = 0; row < 3; row++)
                {
                    StringBuilder line = new StringBuilder();

                    for (int col = 0; col < 3; col++)
                    {
                        int index = row * 3 + col;
                        String ingredient = data.getIngredient(index).trim();

                        if (ingredient.isEmpty())
                        {
                            line.append(' ');
                        }
                        else
                        {
                            JsonElementHolder holder = ingredientJson(ingredient);

                            if (holder == null)
                            {
                                return null;
                            }

                            char symbol = PATTERN_KEYS[index];
                            line.append(symbol);
                            key.add(String.valueOf(symbol), holder.json);
                            any = true;
                        }
                    }

                    pattern.add(new JsonPrimitive(line.toString()));
                }

                if (!any)
                {
                    return null;
                }

                json.add("pattern", pattern);
                json.add("key", key);
                json.add("result", resultJson(resultId, data.resultCount));
                json.addProperty("category", RecipeData.normalizeCategory(type, data.category));
                json.addProperty("show_notification", data.showNotification);
            }
            case "crafting_shapeless" ->
            {
                json.addProperty("type", "minecraft:crafting_shapeless");
                JsonArray ingredients = new JsonArray();

                for (int i = 0; i < 9; i++)
                {
                    String ingredient = data.getIngredient(i).trim();

                    if (!ingredient.isEmpty())
                    {
                        JsonElementHolder holder = ingredientJson(ingredient);

                        if (holder == null)
                        {
                            return null;
                        }

                        ingredients.add(holder.json);
                    }
                }

                if (ingredients.size() == 0)
                {
                    return null;
                }

                json.add("ingredients", ingredients);
                json.add("result", resultJson(resultId, data.resultCount));
                json.addProperty("category", RecipeData.normalizeCategory(type, data.category));
                json.addProperty("show_notification", data.showNotification);
            }
            case "smelting", "blasting", "smoking", "campfire_cooking" ->
            {
                JsonElementHolder ingredient = ingredientJson(data.getIngredient(0).trim());

                if (ingredient == null)
                {
                    return null;
                }

                json.addProperty("type", "minecraft:" + type);
                json.add("ingredient", ingredient.json);
                json.addProperty("result", resultId);
                json.addProperty("experience", Math.max(0D, Math.min(1000D, data.experience)));
                json.addProperty("cookingtime", Math.max(1, Math.min(72000, data.cookingTime)));
                json.addProperty("category", RecipeData.normalizeCategory(type, data.category));
                json.addProperty("show_notification", data.showNotification);
            }
            case "stonecutting" ->
            {
                JsonElementHolder ingredient = ingredientJson(data.getIngredient(0).trim());

                if (ingredient == null)
                {
                    return null;
                }

                json.addProperty("type", "minecraft:stonecutting");
                json.add("ingredient", ingredient.json);
                json.addProperty("result", resultId);
                json.addProperty("count", Math.max(1, Math.min(64, data.resultCount)));
            }
            case "smithing" ->
            {
                JsonElementHolder template = ingredientJson(data.getIngredient(0).trim());
                JsonElementHolder base = ingredientJson(data.getIngredient(1).trim());
                JsonElementHolder addition = ingredientJson(data.getIngredient(2).trim());

                if (template == null || base == null || addition == null)
                {
                    return null;
                }

                json.addProperty("type", "minecraft:smithing_transform");
                json.add("template", template.json);
                json.add("base", base.json);
                json.add("addition", addition.json);
                JsonObject result = new JsonObject();
                result.addProperty("item", resultId);
                json.add("result", result);
            }
            default ->
            {
                return null;
            }
        }

        if (!group.isEmpty() && !"smithing".equals(type))
        {
            json.addProperty("group", group);
        }

        return json;
    }

    private record JsonElementHolder(JsonObject json) {}

    private static JsonElementHolder ingredientJson(String value)
    {
        if (value == null || value.isEmpty())
        {
            return null;
        }

        JsonObject json = new JsonObject();

        if (value.startsWith("#"))
        {
            String tag = value.substring(1).trim();

            if (Identifier.tryParse(tag) == null)
            {
                return null;
            }

            json.addProperty("tag", tag);
        }
        else
        {
            if (Identifier.tryParse(value) == null)
            {
                return null;
            }

            json.addProperty("item", value);
        }

        return new JsonElementHolder(json);
    }

    private static JsonObject resultJson(String item, int count)
    {
        JsonObject json = new JsonObject();
        json.addProperty("item", item);

        if (count > 1)
        {
            json.addProperty("count", Math.max(1, Math.min(64, count)));
        }

        return json;
    }

    public static void clearCache()
    {
        INJECTED.clear();
    }
}
