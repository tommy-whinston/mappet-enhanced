package mchorse.mappet.api.misc.commands;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.server.command.ServerCommandSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Registry of custom argument types for user-defined chat commands.
 *
 * <p>Mods and scripts can register a Brigadier argument type together with an
 * optional suggestion provider and a writer that stores the parsed value into
 * the trigger's {@link DataContext}.</p>
 */
public final class CustomCommandArgumentTypes
{
    @FunctionalInterface
    public interface ArgumentWriter
    {
        void write(DataContext context, String key, Object parsed);
    }

    public record TypeDefinition(String id, ArgumentType<?> argumentType,
        SuggestionProvider<ServerCommandSource> suggestions, ArgumentWriter writer)
    {}

    private static final Map<String, TypeDefinition> TYPES = new LinkedHashMap<String, TypeDefinition>();

    private CustomCommandArgumentTypes()
    {}

    /**
     * Registers a custom command argument type.
     *
     * @param id argument type name as used in {@code CustomCommandArgument.type}
     * @param argumentType Brigadier parser for the argument
     * @param suggestions optional suggestion provider, may be {@code null}
     * @param writer callback that puts the parsed value into a data context
     */
    public static synchronized void register(String id, ArgumentType<?> argumentType,
        SuggestionProvider<ServerCommandSource> suggestions, ArgumentWriter writer)
    {
        if (id == null || argumentType == null)
        {
            return;
        }

        String normalized = id.trim().toLowerCase(Locale.ROOT);

        if (normalized.isEmpty() || !normalized.matches("[a-z0-9_]+") || writer == null)
        {
            return;
        }

        TYPES.put(normalized, new TypeDefinition(normalized, argumentType, suggestions, writer));
    }

    public static void register(String id, ArgumentType<?> argumentType, ArgumentWriter writer)
    {
        register(id, argumentType, null, writer);
    }

    public static synchronized TypeDefinition get(String id)
    {
        return id == null ? null : TYPES.get(id.trim().toLowerCase(Locale.ROOT));
    }

    public static synchronized boolean isRegistered(String id)
    {
        return id != null && TYPES.containsKey(id.trim().toLowerCase(Locale.ROOT));
    }

    public static synchronized void unregister(String id)
    {
        if (id != null)
        {
            TYPES.remove(id.trim().toLowerCase(Locale.ROOT));
        }
    }

    public static synchronized List<String> getIds()
    {
        return new ArrayList<String>(TYPES.keySet());
    }

    /** Unmodifiable snapshot of registered ids for script/editor introspection. */
    public static List<String> getIdsSnapshot()
    {
        return Collections.unmodifiableList(getIds());
    }
}
