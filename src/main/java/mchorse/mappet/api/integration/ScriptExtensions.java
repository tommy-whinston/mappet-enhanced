package mchorse.mappet.api.integration;

import mchorse.mappet.Mappet;

import javax.script.ScriptEngine;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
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

    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*");
    private static final List<ObjectEntry> OBJECTS = new CopyOnWriteArrayList<ObjectEntry>();
    private static final List<DocumentationEntry> DOCUMENTATION = new CopyOnWriteArrayList<DocumentationEntry>();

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

    private static boolean isVisible(DocumentationSide side, boolean client)
    {
        return side == DocumentationSide.BOTH
                || (side == DocumentationSide.CLIENT && client)
                || (side == DocumentationSide.SERVER && !client);
    }
}
