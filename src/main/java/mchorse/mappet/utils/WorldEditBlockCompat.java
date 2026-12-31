package mchorse.mappet.utils;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * WorldEdit caches each block's state properties in a lazy BlockType when its
 * registries are initialized. Custom blocks can rebuild their state manager at
 * runtime, so the cached WorldEdit BlockType has to be replaced or commands
 * like //stack fail with "has no property named ...".
 *
 * <p>WorldEdit is optional and not a compile dependency, so this is done via
 * reflection and silently skipped when the mod is missing or not initialized.</p>
 */
public final class WorldEditBlockCompat
{
    private static boolean initialized;
    private static Object registry;
    private static Map<Object, Object> registryMap;
    private static Set<String> knownNamespaces;
    private static Constructor<?> blockTypeConstructor;
    private static Field blockTypeValuesField;

    private WorldEditBlockCompat() {}

    /** Replaces a cached WorldEdit block type after the block's state schema changed. */
    public static void refreshBlockType(Block block)
    {
        updateBlockType(block, true);
    }

    /** Adds a runtime-registered custom block if WorldEdit has not seen it yet. */
    public static void ensureBlockType(Block block)
    {
        updateBlockType(block, false);
    }

    private static void updateBlockType(Block block, boolean replaceExisting)
    {
        if (block == null || !FabricLoader.getInstance().isModLoaded("worldedit"))
        {
            return;
        }

        try
        {
            if (!ensureInit())
            {
                return;
            }

            String id = Registries.BLOCK.getId(block).toString();
            Object template = registryMap.get("minecraft:stone");
            Object existing = registryMap.get(id);

            if (existing != null && !replaceExisting)
            {
                return;
            }

            if (existing == null && template == null)
            {
                /* WorldEdit has not registered its block types yet. */
                return;
            }

            Object source = existing != null ? existing : template;

            if (source == null)
            {
                return;
            }

            Object values = blockTypeValuesField.get(source);
            Object replacement = blockTypeConstructor.newInstance(id, values);

            registryMap.put(id, replacement);

            if (knownNamespaces != null)
            {
                int colon = id.indexOf(':');

                if (colon > 0)
                {
                    knownNamespaces.add(id.substring(0, colon));
                }
            }
        }
        catch (Throwable ignored)
        {
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean ensureInit()
    {
        if (initialized)
        {
            return registry != null;
        }

        initialized = true;

        try
        {
            Class<?> blockTypeClass = Class.forName("com.sk89q.worldedit.world.block.BlockType");
            Field registryField = blockTypeClass.getField("REGISTRY");
            Object found = registryField.get(null);

            if (found == null)
            {
                return false;
            }

            Field mapField = findField(found.getClass(), "map");

            if (mapField == null)
            {
                return false;
            }

            mapField.setAccessible(true);

            registry = found;
            registryMap = (Map<Object, Object>) mapField.get(found);
            blockTypeConstructor = blockTypeClass.getConstructor(String.class, Function.class);
            blockTypeValuesField = findField(blockTypeClass, "values");

            if (blockTypeValuesField != null)
            {
                blockTypeValuesField.setAccessible(true);
            }

            Field namespacesField = findField(found.getClass(), "knownNamespaces");

            if (namespacesField != null)
            {
                namespacesField.setAccessible(true);
                Object value = namespacesField.get(found);

                if (value instanceof Set<?> set)
                {
                    knownNamespaces = (Set<String>) set;
                }
            }

            return true;
        }
        catch (Throwable ignored)
        {
            registry = null;
            registryMap = null;
            knownNamespaces = null;
            blockTypeConstructor = null;
            blockTypeValuesField = null;
            return false;
        }
    }

    private static Field findField(Class<?> type, String name)
    {
        for (Class<?> current = type; current != null; current = current.getSuperclass())
        {
            try
            {
                return current.getDeclaredField(name);
            }
            catch (NoSuchFieldException ignored)
            {
            }
        }

        return null;
    }
}
