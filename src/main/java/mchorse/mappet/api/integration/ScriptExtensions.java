package mchorse.mappet.api.integration;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;

import javax.script.ScriptEngine;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Registry for script globals and documentation provided by other mods.
 *
 * <p>Objects registered here are injected into every new script engine as
 * top-level JavaScript variables. Public methods of the object are available
 * to scripts, and the registered documentation is merged into Mappet's
 * in-game API reference and used for editor autocomplete.</p>
 */
public final class ScriptExtensions
{
    public enum DocumentationSide
    {
        BOTH, SERVER, CLIENT
    }

    public record ObjectEntry(String name, Object object, DocumentationSide side)
    {}

    public record DocumentationEntry(Class<?> anchor, String resourcePath, DocumentationSide side)
    {}

    /**
     * A script method added to a Mappet script type by another mod (usually
     * via a mixin into the implementation class). Used by editor autocomplete
     * and chain type inference because reflection on the original Mappet
     * interface cannot see mixin-added methods.
     */
    public record TypeMethodEntry(Class<?> ownerType, String method, Class<?> returnType, DocumentationSide side)
    {}

    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*");
    private static final List<ObjectEntry> OBJECTS = new CopyOnWriteArrayList<ObjectEntry>();
    private static final List<DocumentationEntry> DOCUMENTATION = new CopyOnWriteArrayList<DocumentationEntry>();
    private static final List<TypeMethodEntry> TYPE_METHODS = new CopyOnWriteArrayList<TypeMethodEntry>();
    private static final List<TriggerWrapperEntry> TRIGGER_WRAPPERS = new CopyOnWriteArrayList<TriggerWrapperEntry>();
    private static final List<ConditionWrapperEntry> CONDITION_WRAPPERS = new CopyOnWriteArrayList<ConditionWrapperEntry>();
    private static volatile int typeMethodsVersion;

    /**
     * Wrapper factory for a trigger block type added by another mod.
     */
    public record TriggerWrapperEntry(Class<? extends AbstractTriggerBlock> type,
        Function<AbstractTriggerBlock, IScriptTriggerBlock> wrapper)
    {}

    /**
     * Wrapper factory for a condition block type added by another mod.
     */
    public record ConditionWrapperEntry(Class<? extends AbstractConditionBlock> type,
        Function<AbstractConditionBlock, IScriptConditionBlock> wrapper)
    {}

    private ScriptExtensions()
    {}

    public static void registerObject(String name, Object object)
    {
        registerObject(name, object, DocumentationSide.BOTH);
    }

    public static void registerServerObject(String name, Object object)
    {
        registerObject(name, object, DocumentationSide.SERVER);
    }

    public static void registerClientObject(String name, Object object)
    {
        registerObject(name, object, DocumentationSide.CLIENT);
    }

    public static synchronized void registerObject(String name, Object object, DocumentationSide side)
    {
        if (name == null || object == null || side == null)
        {
            return;
        }

        if (!IDENTIFIER.matcher(name).matches())
        {
            Mappet.LOGGER.warn("Invalid script API global name '{}'", name);

            return;
        }

        if (name.equals("c") || name.equals("mappet"))
        {
            Mappet.LOGGER.warn("Script API global name '{}' is reserved", name);

            return;
        }

        OBJECTS.removeIf(entry -> entry.name().equals(name));
        OBJECTS.add(new ObjectEntry(name, object, side));
    }

    public static List<String> getNames(boolean client)
    {
        List<String> names = new ArrayList<String>();

        for (ObjectEntry entry : OBJECTS)
        {
            if (isVisible(entry.side(), client))
            {
                names.add(entry.name());
            }
        }

        return names;
    }

    public static String resolveType(String name, boolean client)
    {
        if (name == null)
        {
            return null;
        }

        ObjectEntry found = null;

        for (ObjectEntry entry : OBJECTS)
        {
            if (entry.name().equals(name) && isVisible(entry.side(), client))
            {
                found = entry;
            }
        }

        return found == null ? null : found.object().getClass().getName();
    }

    public static void inject(ScriptEngine engine, boolean client)
    {
        if (engine == null)
        {
            return;
        }

        for (ObjectEntry entry : OBJECTS)
        {
            if (isVisible(entry.side(), client))
            {
                engine.put(entry.name(), entry.object());
            }
        }
    }

    public static void registerDocumentation(Class<?> anchor, String resourcePath)
    {
        registerDocumentation(anchor, resourcePath, DocumentationSide.BOTH);
    }

    public static void registerServerDocumentation(Class<?> anchor, String resourcePath)
    {
        registerDocumentation(anchor, resourcePath, DocumentationSide.SERVER);
    }

    public static void registerClientDocumentation(Class<?> anchor, String resourcePath)
    {
        registerDocumentation(anchor, resourcePath, DocumentationSide.CLIENT);
    }

    public static synchronized void registerDocumentation(Class<?> anchor, String resourcePath, DocumentationSide side)
    {
        if (anchor == null || resourcePath == null || resourcePath.isEmpty() || side == null)
        {
            return;
        }

        for (DocumentationEntry entry : DOCUMENTATION)
        {
            if (entry.anchor() == anchor && entry.resourcePath().equals(resourcePath) && entry.side() == side)
            {
                return;
            }
        }

        DOCUMENTATION.add(new DocumentationEntry(anchor, resourcePath, side));
    }

    public static List<DocumentationEntry> getDocumentation(boolean client)
    {
        List<DocumentationEntry> entries = new ArrayList<DocumentationEntry>();

        for (DocumentationEntry entry : DOCUMENTATION)
        {
            if (isVisible(entry.side(), client))
            {
                entries.add(entry);
            }
        }

        return entries;
    }

    /**
     * Registers a script method added by a mod to a Mappet script type for
     * autocomplete and chain type inference (both server and client scripts).
     */
    public static void registerTypeMethod(Class<?> ownerType, String method, Class<?> returnType)
    {
        registerTypeMethod(ownerType, method, returnType, DocumentationSide.BOTH);
    }

    /** Server-scripts-only variant of {@link #registerTypeMethod(Class, String, Class)}. */
    public static void registerServerTypeMethod(Class<?> ownerType, String method, Class<?> returnType)
    {
        registerTypeMethod(ownerType, method, returnType, DocumentationSide.SERVER);
    }

    /** Client-scripts-only variant of {@link #registerTypeMethod(Class, String, Class)}. */
    public static void registerClientTypeMethod(Class<?> ownerType, String method, Class<?> returnType)
    {
        registerTypeMethod(ownerType, method, returnType, DocumentationSide.CLIENT);
    }

    public static synchronized void registerTypeMethod(Class<?> ownerType, String method, Class<?> returnType, DocumentationSide side)
    {
        if (ownerType == null || returnType == null || method == null || !IDENTIFIER.matcher(method).matches() || side == null)
        {
            Mappet.LOGGER.warn("Invalid script extension method registration '{}'", method);

            return;
        }

        TYPE_METHODS.removeIf(entry -> entry.ownerType() == ownerType && entry.method().equals(method) && entry.side() == side);
        TYPE_METHODS.add(new TypeMethodEntry(ownerType, method, returnType, side));
        typeMethodsVersion += 1;
    }

    /** Bumped whenever a type method registration changes (used to refresh completion caches). */
    public static int getTypeMethodsVersion()
    {
        return typeMethodsVersion;
    }

    /** Finds a registered script method return type for the target type (including its supertypes). */
    public static TypeMethodEntry findTypeMethod(Class<?> targetType, String method, boolean client)
    {
        if (targetType == null || method == null)
        {
            return null;
        }

        TypeMethodEntry fallback = null;

        for (TypeMethodEntry entry : TYPE_METHODS)
        {
            if (!entry.method().equals(method) || !isVisible(entry.side(), client))
            {
                continue;
            }

            if (entry.ownerType() == targetType)
            {
                return entry;
            }

            if (fallback == null && entry.ownerType().isAssignableFrom(targetType))
            {
                fallback = entry;
            }
        }

        return fallback;
    }

    /** All registered script methods available on the target type (including supertypes). */
    public static List<TypeMethodEntry> getTypeMethods(Class<?> targetType, boolean client)
    {
        List<TypeMethodEntry> result = new ArrayList<TypeMethodEntry>();

        if (targetType == null)
        {
            return result;
        }

        for (TypeMethodEntry entry : TYPE_METHODS)
        {
            if (isVisible(entry.side(), client) && entry.ownerType().isAssignableFrom(targetType))
            {
                result.add(entry);
            }
        }

        return result;
    }

    /**
     * Registers a script wrapper for a custom trigger block class. The script
     * trigger factory should call {@link #findTriggerBlockWrapper(AbstractTriggerBlock)}
     * before falling back to the generic trigger block wrapper.
     */
    public static synchronized void registerTriggerBlockWrapper(Class<? extends AbstractTriggerBlock> type,
        Function<AbstractTriggerBlock, IScriptTriggerBlock> wrapper)
    {
        if (type == null || wrapper == null)
        {
            return;
        }

        TRIGGER_WRAPPERS.removeIf(entry -> entry.type() == type);
        TRIGGER_WRAPPERS.add(new TriggerWrapperEntry(type, wrapper));
    }

    /**
     * Registers a script wrapper for a custom condition block class. The
     * condition factory should call {@link #findConditionBlockWrapper(AbstractConditionBlock)}
     * before creating a generic wrapper.
     */
    public static synchronized void registerConditionBlockWrapper(Class<? extends AbstractConditionBlock> type,
        Function<AbstractConditionBlock, IScriptConditionBlock> wrapper)
    {
        if (type == null || wrapper == null)
        {
            return;
        }

        CONDITION_WRAPPERS.removeIf(entry -> entry.type() == type);
        CONDITION_WRAPPERS.add(new ConditionWrapperEntry(type, wrapper));
    }

    /** Finds a registered wrapper for the exact or closest registered trigger block type. */
    public static IScriptTriggerBlock findTriggerBlockWrapper(AbstractTriggerBlock block)
    {
        if (block == null)
        {
            return null;
        }

        for (TriggerWrapperEntry entry : TRIGGER_WRAPPERS)
        {
            if (entry.type() == block.getClass())
            {
                return wrapTrigger(entry, block);
            }
        }

        for (TriggerWrapperEntry entry : TRIGGER_WRAPPERS)
        {
            if (entry.type().isInstance(block))
            {
                return wrapTrigger(entry, block);
            }
        }

        return null;
    }

    private static IScriptTriggerBlock wrapTrigger(TriggerWrapperEntry entry, AbstractTriggerBlock block)
    {
        try
        {
            return entry.wrapper().apply(block);
        }
        catch (Exception e)
        {
            Mappet.LOGGER.warn("Trigger block wrapper for {} failed: {}", entry.type().getName(), e.toString());

            return null;
        }
    }

    /** Finds a registered wrapper for the exact or closest registered condition block type. */
    public static IScriptConditionBlock findConditionBlockWrapper(AbstractConditionBlock block)
    {
        if (block == null)
        {
            return null;
        }

        for (ConditionWrapperEntry entry : CONDITION_WRAPPERS)
        {
            if (entry.type() == block.getClass())
            {
                return wrapCondition(entry, block);
            }
        }

        for (ConditionWrapperEntry entry : CONDITION_WRAPPERS)
        {
            if (entry.type().isInstance(block))
            {
                return wrapCondition(entry, block);
            }
        }

        return null;
    }

    private static IScriptConditionBlock wrapCondition(ConditionWrapperEntry entry, AbstractConditionBlock block)
    {
        try
        {
            return entry.wrapper().apply(block);
        }
        catch (Exception e)
        {
            Mappet.LOGGER.warn("Condition block wrapper for {} failed: {}", entry.type().getName(), e.toString());

            return null;
        }
    }

    /** All registered trigger block wrapper entries (read-only snapshot). */
    public static List<TriggerWrapperEntry> getTriggerBlockWrappers()
    {
        return new ArrayList<TriggerWrapperEntry>(TRIGGER_WRAPPERS);
    }

    /** All registered condition block wrapper entries (read-only snapshot). */
    public static List<ConditionWrapperEntry> getConditionBlockWrappers()
    {
        return new ArrayList<ConditionWrapperEntry>(CONDITION_WRAPPERS);
    }

    private static boolean isVisible(DocumentationSide side, boolean client)
    {
        return side == DocumentationSide.BOTH
                || (side == DocumentationSide.CLIENT && client)
                || (side == DocumentationSide.SERVER && !client);
    }
}
