package mchorse.mappet.api.misc.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Registers custom commands in the server Brigadier dispatcher so they show
 * up in chat suggestions, validate arguments and execute their triggers.
 */
public final class CustomCommandNodes
{
    private static final Map<String, LiteralCommandNode<ServerCommandSource>> NODES =
        new LinkedHashMap<String, LiteralCommandNode<ServerCommandSource>>();
    private static final Map<UUID, String> VISIBILITY = new LinkedHashMap<UUID, String>();

    private static final Set<String> RESERVED_KEYS = new HashSet<String>(Arrays.asList(
        "subject", "subject_name", "object", "object_name", "player", "player_name",
        "npc", "npc_name", "command", "args", "x", "y", "z", "world", "block", "form",
        "custom_id", "hand", "face"
    ));

    private CustomCommandNodes() {}

    public static void reset()
    {
        NODES.clear();
        VISIBILITY.clear();
    }

    public static void sync(MinecraftServer server)
    {
        if (server == null)
        {
            return;
        }

        CommandDispatcher<ServerCommandSource> dispatcher = server.getCommandManager().getDispatcher();
        RootCommandNode<ServerCommandSource> root = dispatcher.getRoot();

        removeRegistered(root);

        if (Mappet.settings == null)
        {
            return;
        }

        for (CustomCommand command : Mappet.settings.commands.commands)
        {
            List<String> labels = command.getLabels();

            if (labels.isEmpty())
            {
                continue;
            }

            List<CustomCommandArgument> arguments = command.arguments;
            List<String> keys = command.getArgumentKeys();

            for (String label : labels)
            {
                if (root.getChild(label) != null)
                {
                    /* Do not override vanilla or other mod commands. */
                    continue;
                }

                LiteralCommandNode<ServerCommandSource> node = buildLabel(dispatcher, label, command, arguments, keys);

                if (node != null)
                {
                    NODES.put(label, node);
                }
            }
        }

        VISIBILITY.clear();

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList())
        {
            VISIBILITY.put(player.getUuid(), visibilitySignature(player));
            server.getCommandManager().sendCommandTree(player);
        }
    }

    /**
     * Re-evaluates command availability for online players and resends the
     * command tree only to players whose visible command set has changed.
     */
    public static void refresh(MinecraftServer server)
    {
        if (server == null || Mappet.settings == null || Mappet.settings.commands.commands.isEmpty())
        {
            return;
        }

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList())
        {
            String signature = visibilitySignature(player);
            String previous = VISIBILITY.get(player.getUuid());

            if (!signature.equals(previous))
            {
                VISIBILITY.put(player.getUuid(), signature);
                server.getCommandManager().sendCommandTree(player);
            }
        }
    }

    private static String visibilitySignature(ServerPlayerEntity player)
    {
        StringBuilder builder = new StringBuilder();
        ServerCommandSource source = player.getCommandSource();

        for (CustomCommand command : Mappet.settings.commands.commands)
        {
            builder.append(canUse(command, source) ? '1' : '0');
        }

        return builder.toString();
    }

    private static boolean canUse(CustomCommand command, ServerCommandSource source)
    {
        if (command == null || command.enabled == null)
        {
            return true;
        }

        try
        {
            Entity entity = source.getEntity();
            DataContext data = entity != null ? new DataContext(entity) : new DataContext(source.getServer());

            return command.enabled.check(data);
        }
        catch (Throwable ignored)
        {
            return false;
        }
    }

    private static LiteralCommandNode<ServerCommandSource> buildLabel(CommandDispatcher<ServerCommandSource> dispatcher,
        String label, CustomCommand command, List<CustomCommandArgument> arguments, List<String> keys)
    {
        LiteralArgumentBuilder<ServerCommandSource> literal = CommandManager.literal(label);
        literal.requires(source -> canUse(command, source));
        int lastRequired = -1;

        for (int i = 0; i < arguments.size(); i++)
        {
            if (!arguments.get(i).optional)
            {
                lastRequired = i;
            }
        }

        ArgumentBuilder<ServerCommandSource, ?> child = null;

        for (int i = arguments.size() - 1; i >= 0; i--)
        {
            CustomCommandArgument argument = arguments.get(i);
            String type = CustomCommandArgument.normalizeType(argument.type);
            RequiredArgumentBuilder<ServerCommandSource, ?> node = CommandManager.argument(keys.get(i),
                argumentType(type));
            List<String> choices = argument.getChoicesList();

            if (!choices.isEmpty() && (type.equals("word") || type.equals("string") || type.equals("choices")))
            {
                node.suggests((context, builder) -> CommandSource.suggestMatching(choices, builder));
            }

            if (child != null)
            {
                node.then(child);
            }

            if (i >= lastRequired)
            {
                node.executes(context -> execute(command, keys, context));
            }

            child = node;
        }

        if (child != null)
        {
            literal.then(child);
        }

        if (lastRequired < 0)
        {
            literal.executes(context -> execute(command, keys, context));
        }

        return dispatcher.register(literal);
    }

    private static com.mojang.brigadier.arguments.ArgumentType<?> argumentType(String type)
    {
        return switch (type)
        {
            case "string" -> StringArgumentType.string();
            case "greedy" -> StringArgumentType.greedyString();
            case "integer" -> IntegerArgumentType.integer();
            case "number" -> DoubleArgumentType.doubleArg();
            case "boolean" -> BoolArgumentType.bool();
            case "player" -> EntityArgumentType.player();
            default -> StringArgumentType.word();
        };
    }

    private static int execute(CustomCommand command, List<String> keys, CommandContext<ServerCommandSource> context)
    {
        ServerCommandSource source = context.getSource();
        Entity entity = source.getEntity();
        DataContext data = entity != null ? new DataContext(entity) : new DataContext(source.getServer());
        String input = context.getInput();
        int space = 0;

        while (space < input.length() && !Character.isWhitespace(input.charAt(space)))
        {
            space += 1;
        }

        String args = space < input.length() ? input.substring(space).trim() : "";

        data.set("command", input).set("args", args);

        List<CustomCommandArgument> arguments = command.arguments;

        for (int i = 0; i < arguments.size(); i++)
        {
            CustomCommandArgument argument = arguments.get(i);
            String key = keys.get(i);
            String type = CustomCommandArgument.normalizeType(argument.type);
            Object parsed = null;

            try
            {
                parsed = context.getArgument(key, Object.class);
            }
            catch (IllegalArgumentException ignored)
            {}

            List<String> choices = argument.getChoicesList();

            if (parsed != null && !choices.isEmpty()
                && (type.equals("word") || type.equals("string") || type.equals("choices")))
            {
                String value = String.valueOf(parsed);

                if (!choices.contains(value))
                {
                    source.sendError(Text.translatable("mappet.commands.invalid_choice", value));

                    return 0;
                }
            }

            if (parsed != null)
            {
                setParsedValue(data, key, type, parsed, i);
            }
            else
            {
                setDefaultValue(data, key, type, argument.defaultValue, i);
            }
        }

        if (!command.enabled.check(data))
        {
            return 0;
        }

        command.trigger.trigger(data);

        return 1;
    }

    private static void setParsedValue(DataContext data, String key, String type, Object parsed, int index)
    {
        if ("player".equals(type))
        {
            String value = parsed instanceof Entity entity ? entity.getName().getString() : String.valueOf(parsed);

            setString(data, key, value, index);
        }
        else if ("integer".equals(type) || "number".equals(type))
        {
            double value = parsed instanceof Number number ? number.doubleValue() : parseDouble(parsed, 0D);

            setNumber(data, key, value, index);
        }
        else if ("boolean".equals(type))
        {
            double value = parsed instanceof Boolean bool ? (bool ? 1D : 0D) : parseBoolean(parsed, false) ? 1D : 0D;

            setNumber(data, key, value, index);
        }
        else
        {
            setString(data, key, String.valueOf(parsed), index);
        }
    }

    private static void setDefaultValue(DataContext data, String key, String type, String raw, int index)
    {
        String value = raw == null ? "" : raw.trim();

        if ("integer".equals(type) || "number".equals(type))
        {
            setNumber(data, key, parseDouble(value, 0D), index);
        }
        else if ("boolean".equals(type))
        {
            setNumber(data, key, parseBoolean(value, false) ? 1D : 0D, index);
        }
        else
        {
            setString(data, key, value, index);
        }
    }

    private static void setString(DataContext data, String key, String value, int index)
    {
        data.set("arg" + (index + 1), value);

        if (!isReservedKey(key))
        {
            data.set(key, value);
        }
    }

    private static void setNumber(DataContext data, String key, double value, int index)
    {
        data.set("arg" + (index + 1), value);

        if (!isReservedKey(key))
        {
            data.set(key, value);
        }
    }

    private static boolean isReservedKey(String key)
    {
        return RESERVED_KEYS.contains(key) || key.matches("arg\\d+");
    }

    private static double parseDouble(Object value, double fallback)
    {
        if (value instanceof Number number)
        {
            return number.doubleValue();
        }

        try
        {
            return Double.parseDouble(String.valueOf(value).trim());
        }
        catch (NumberFormatException ignored)
        {
            return fallback;
        }
    }

    private static boolean parseBoolean(Object value, boolean fallback)
    {
        if (value instanceof Boolean bool)
        {
            return bool;
        }

        String text = String.valueOf(value).trim().toLowerCase(java.util.Locale.ROOT);

        if (text.equals("true") || text.equals("1") || text.equals("yes") || text.equals("on"))
        {
            return true;
        }

        if (text.equals("false") || text.equals("0") || text.equals("no") || text.equals("off"))
        {
            return false;
        }

        return fallback;
    }

    private static void removeRegistered(RootCommandNode<ServerCommandSource> root)
    {
        if (NODES.isEmpty())
        {
            return;
        }

        try
        {
            removeFromMap(root, "children");
            removeFromMap(root, "literals");
            removeFromMap(root, "arguments");
        }
        catch (Throwable ignored)
        {
            for (CommandNode<ServerCommandSource> node : NODES.values())
            {
                root.getChildren().remove(node);
            }
        }

        NODES.clear();
    }

    @SuppressWarnings("unchecked")
    private static void removeFromMap(RootCommandNode<ServerCommandSource> root, String fieldName) throws Exception
    {
        Field field = CommandNode.class.getDeclaredField(fieldName);

        field.setAccessible(true);

        Map<String, CommandNode<ServerCommandSource>> map = (Map<String, CommandNode<ServerCommandSource>>) field.get(root);

        for (String label : NODES.keySet())
        {
            map.remove(label);
        }
    }
}
