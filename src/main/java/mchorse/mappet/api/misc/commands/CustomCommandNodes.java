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
import mchorse.mappet.api.scripts.code.entities.ScriptEntity;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.argument.PosArgument;
import net.minecraft.command.argument.Vec3ArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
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
    private static final Map<String, Map<UUID, Long>> COOLDOWNS = new HashMap<String, Map<UUID, Long>>();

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
        COOLDOWNS.clear();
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
            boolean visible = canUse(command, source)
                && source.hasPermissionLevel(Math.max(0, Math.min(4, command.permissionLevel)));

            builder.append(visible ? '1' : '0');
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
        int permissionLevel = Math.max(0, Math.min(4, command.permissionLevel));

        literal.requires(source -> canUse(command, source) && source.hasPermissionLevel(permissionLevel));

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
            else if (type.equals("item"))
            {
                node.suggests((context, builder) -> CommandSource.suggestIdentifiers(Registries.ITEM.getIds().stream(), builder));
            }
            else if (type.equals("block"))
            {
                node.suggests((context, builder) -> CommandSource.suggestIdentifiers(Registries.BLOCK.getIds().stream(), builder));
            }
            else
            {
                CustomCommandArgumentTypes.TypeDefinition definition = CustomCommandArgumentTypes.get(type);

                if (definition != null && definition.suggestions() != null)
                {
                    node.suggests(definition.suggestions());
                }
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
        CustomCommandArgumentTypes.TypeDefinition definition = CustomCommandArgumentTypes.get(type);

        if (definition != null)
        {
            return definition.argumentType();
        }

        return switch (type)
        {
            case "string" -> StringArgumentType.string();
            case "greedy" -> StringArgumentType.greedyString();
            case "integer" -> IntegerArgumentType.integer();
            case "number" -> DoubleArgumentType.doubleArg();
            case "boolean" -> BoolArgumentType.bool();
            case "player" -> EntityArgumentType.player();
            case "entity" -> EntityArgumentType.entity();
            case "position" -> Vec3ArgumentType.vec3();
            case "item", "block" -> StringArgumentType.word();
            default -> StringArgumentType.word();
        };
    }

    private static int execute(CustomCommand command, List<String> keys, CommandContext<ServerCommandSource> context)
    {
        ServerCommandSource source = context.getSource();

        if (!source.hasPermissionLevel(Math.max(0, Math.min(4, command.permissionLevel))))
        {
            return 0;
        }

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
                if ((type.equals("item") || type.equals("block")) && !isValidRegistryId(type, String.valueOf(parsed)))
                {
                    String value = String.valueOf(parsed);

                    source.sendError(Text.translatable("mappet.commands.invalid_choice", value));

                    return 0;
                }

                setParsedValue(data, key, type, parsed, i, source);
            }
            else
            {
                if ((type.equals("item") || type.equals("block")) && argument.defaultValue != null
                    && !argument.defaultValue.trim().isEmpty()
                    && !isValidRegistryId(type, argument.defaultValue.trim()))
                {
                    source.sendError(Text.translatable("mappet.commands.invalid_choice", argument.defaultValue.trim()));

                    return 0;
                }

                setDefaultValue(data, key, type, argument.defaultValue, i, source);
            }
        }

        if (!command.enabled.check(data))
        {
            return 0;
        }

        String cooldownKey = cooldownKey(command);
        UUID playerId = null;
        long now = 0;
        Map<UUID, Long> commandCooldowns = null;

        if (command.cooldown > 0)
        {
            ServerPlayerEntity player = source.getPlayer();

            if (player != null)
            {
                playerId = player.getUuid();
                now = source.getServer().getTicks();
                commandCooldowns = COOLDOWNS.computeIfAbsent(cooldownKey, key -> new HashMap<UUID, Long>());
                Long until = commandCooldowns.get(playerId);

                if (until != null && until > now)
                {
                    player.sendMessage(Text.translatable("mappet.commands.cooldown", until - now), false);

                    return 0;
                }
            }
        }

        command.trigger.trigger(data);

        if (command.cooldown > 0 && playerId != null && commandCooldowns != null)
        {
            commandCooldowns.put(playerId, now + command.cooldown);
        }

        return 1;
    }

    private static String cooldownKey(CustomCommand command)
    {
        List<String> labels = command.getLabels();
        String label = labels.isEmpty() ? command.name : labels.get(0);

        return label == null ? "" : label.toLowerCase(Locale.ROOT);
    }

    private static boolean isValidRegistryId(String type, String value)
    {
        Identifier id = Identifier.tryParse(value);

        if (id == null)
        {
            return false;
        }

        return type.equals("item") ? Registries.ITEM.containsId(id) : Registries.BLOCK.containsId(id);
    }

    private static void setParsedValue(DataContext data, String key, String type, Object parsed, int index, ServerCommandSource source)
    {
        if ("player".equals(type))
        {
            String value = parsed instanceof Entity entity ? entity.getName().getString() : String.valueOf(parsed);

            setString(data, key, value, index);

            if (parsed instanceof Entity entity)
            {
                IScriptEntity scriptEntity = ScriptEntity.create(entity);

                if (scriptEntity != null)
                {
                    data.put(key + "_player", scriptEntity);
                    data.put("arg" + (index + 1) + "_player", scriptEntity);
                }
            }
        }
        else if ("entity".equals(type))
        {
            if (parsed instanceof Entity entity)
            {
                IScriptEntity scriptEntity = ScriptEntity.create(entity);

                if (scriptEntity != null)
                {
                    data.put("arg" + (index + 1), scriptEntity);

                    if (!isReservedKey(key))
                    {
                        data.put(key, scriptEntity);
                    }
                }
            }
            else
            {
                setString(data, key, String.valueOf(parsed), index);
            }
        }
        else if ("position".equals(type))
        {
            Vec3d vec = null;

            if (parsed instanceof PosArgument posArgument)
            {
                vec = posArgument.toAbsolutePos(source);
            }
            else if (parsed instanceof Vec3d vec3d)
            {
                vec = vec3d;
            }

            if (vec != null)
            {
                ScriptVector vector = new ScriptVector(vec.x, vec.y, vec.z);

                data.put("arg" + (index + 1), vector);

                if (!isReservedKey(key))
                {
                    data.put(key, vector);
                }
            }
            else
            {
                setString(data, key, String.valueOf(parsed), index);
            }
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
            CustomCommandArgumentTypes.TypeDefinition definition = CustomCommandArgumentTypes.get(type);

            if (definition != null && definition.writer() != null)
            {
                data.put("arg" + (index + 1), parsed);
                definition.writer().write(data, isReservedKey(key) ? "arg" + (index + 1) : key, parsed);
            }
            else
            {
                setString(data, key, String.valueOf(parsed), index);
            }
        }
    }

    private static void setDefaultValue(DataContext data, String key, String type, String raw, int index, ServerCommandSource source)
    {
        String value = raw == null ? "" : raw.trim();

        if ("player".equals(type))
        {
            setString(data, key, value, index);

            ServerPlayerEntity player = source.getServer().getPlayerManager().getPlayer(value);

            if (player != null)
            {
                IScriptEntity scriptEntity = ScriptEntity.create(player);

                if (scriptEntity != null)
                {
                    data.put(key + "_player", scriptEntity);
                    data.put("arg" + (index + 1) + "_player", scriptEntity);
                }
            }
        }
        else if ("entity".equals(type))
        {
            ServerPlayerEntity player = value.isEmpty() ? null : source.getServer().getPlayerManager().getPlayer(value);

            if (player != null)
            {
                IScriptEntity scriptEntity = ScriptEntity.create(player);

                if (scriptEntity != null)
                {
                    data.put("arg" + (index + 1), scriptEntity);

                    if (!isReservedKey(key))
                    {
                        data.put(key, scriptEntity);
                    }

                    return;
                }
            }

            setString(data, key, value, index);
        }
        else if ("position".equals(type))
        {
            ScriptVector vector = parseVector(value);

            if (vector != null)
            {
                data.put("arg" + (index + 1), vector);

                if (!isReservedKey(key))
                {
                    data.put(key, vector);
                }
            }
            else
            {
                setString(data, key, value, index);
            }
        }
        else if ("integer".equals(type) || "number".equals(type))
        {
            setNumber(data, key, parseDouble(value, 0D), index);
        }
        else if ("boolean".equals(type))
        {
            setNumber(data, key, parseBoolean(value, false) ? 1D : 0D, index);
        }
        else
        {
            CustomCommandArgumentTypes.TypeDefinition definition = CustomCommandArgumentTypes.get(type);

            if (definition != null && definition.writer() != null)
            {
                data.put("arg" + (index + 1), value);
                definition.writer().write(data, isReservedKey(key) ? "arg" + (index + 1) : key, value);
            }
            else
            {
                setString(data, key, value, index);
            }
        }
    }

    private static ScriptVector parseVector(String raw)
    {
        if (raw == null)
        {
            return null;
        }

        String[] parts = raw.trim().split("\\s+");

        if (parts.length != 3)
        {
            return null;
        }

        try
        {
            return new ScriptVector(Double.parseDouble(parts[0]), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]));
        }
        catch (NumberFormatException e)
        {
            return null;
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

        String text = String.valueOf(value).trim().toLowerCase(Locale.ROOT);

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
