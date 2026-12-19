package mchorse.mappet.api.integration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Category registry for global triggers added by other mods.
 *
 * <p>Categories use the localization key
 * {@code mappet.gui.settings.categories.<category>} and are ordered after the
 * built-in categories, before {@code other}.</p>
 */
public final class TriggerCategories
{
    private static final Map<String, String> KEY_CATEGORIES = new ConcurrentHashMap<String, String>();
    private static final List<String> CATEGORIES = new CopyOnWriteArrayList<String>();

    private TriggerCategories()
    {}

    public static void register(String key, String category)
    {
        if (key == null || key.isEmpty() || category == null || category.isEmpty())
        {
            return;
        }

        KEY_CATEGORIES.put(key, category);

        if (!CATEGORIES.contains(category))
        {
            CATEGORIES.add(category);
        }
    }

    public static String getCategory(String key)
    {
        return key == null ? null : KEY_CATEGORIES.get(key);
    }

    public static List<String> order(String... builtIn)
    {
        List<String> result = new ArrayList<String>();

        for (String category : builtIn)
        {
            if (category != null && !result.contains(category))
            {
                result.add(category);
            }
        }

        int insert = result.indexOf("other");

        if (insert < 0)
        {
            insert = result.size();
        }

        for (String category : CATEGORIES)
        {
            if (!result.contains(category))
            {
                result.add(insert++, category);
            }
        }

        return result;
    }
}
