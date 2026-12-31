package mchorse.mappet.api.misc.commands;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.compat.Constants;
import mchorse.mappet.compat.INBTSerializable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * One custom chat command bound to a trigger.
 */
public class CustomCommand implements INBTSerializable<NbtCompound>
{
    public String name = "";
    public String aliases = "";
    public List<CustomCommandArgument> arguments = new ArrayList<CustomCommandArgument>();
    public Trigger trigger = new Trigger();
    public Checker enabled = new Checker(true);
    /** Required vanilla permission level (0..4) to see and run the command. */
    public int permissionLevel = 0;
    /** Per-player cooldown in ticks (0 = disabled). */
    public int cooldown = 0;

    public CustomCommand()
    {
        this.trigger = new Trigger();
        this.enabled = new Checker(true);
    }

    public static String normalizeLabel(String raw)
    {
        if (raw == null)
        {
            return "";
        }

        String value = raw.trim();

        while (value.startsWith("/"))
        {
            value = value.substring(1).trim();
        }

        int space = 0;

        while (space < value.length() && !Character.isWhitespace(value.charAt(space)))
        {
            space += 1;
        }

        value = value.substring(0, space);

        StringBuilder builder = new StringBuilder(value.length());

        for (int i = 0; i < value.length(); i++)
        {
            char c = value.charAt(i);

            if (Character.isLetterOrDigit(c) || c == '_' || c == '-' || c == '.')
            {
                builder.append(c);
            }
        }

        return builder.toString();
    }

    /** Main command name followed by all aliases, without duplicates. */
    public List<String> getLabels()
    {
        Map<String, String> labels = new LinkedHashMap<String, String>();

        addLabel(labels, this.name);

        if (this.aliases != null)
        {
            for (String part : this.aliases.split("[,\\s]+"))
            {
                addLabel(labels, part);
            }
        }

        return new ArrayList<String>(labels.values());
    }

    private static void addLabel(Map<String, String> labels, String raw)
    {
        String label = normalizeLabel(raw);

        if (!label.isEmpty())
        {
            labels.putIfAbsent(label.toLowerCase(Locale.ROOT), label);
        }
    }

    /** Human readable usage preview like {@code /kit <item> [amount]}. */
    public String getUsage()
    {
        List<String> labels = this.getLabels();
        StringBuilder builder = new StringBuilder(labels.isEmpty() ? "/command" : "/" + labels.get(0));
        List<String> keys = this.getArgumentKeys();

        for (int i = 0; i < keys.size(); i++)
        {
            boolean optional = i < this.arguments.size() && this.arguments.get(i).optional;

            builder.append(' ').append(optional ? '[' : '<').append(keys.get(i)).append(optional ? ']' : '>');
        }

        return builder.toString();
    }

    /**
     * Unique, script-friendly keys for arguments: {@code arg1}, {@code item},
     * etc. Keys are used both as Brigadier argument names and as trigger
     * context values.
     */
    public List<String> getArgumentKeys()
    {
        List<String> keys = new ArrayList<String>();
        Map<String, Integer> used = new LinkedHashMap<String, Integer>();

        for (int i = 0; i < this.arguments.size(); i++)
        {
            CustomCommandArgument argument = this.arguments.get(i);
            String raw = argument.name == null ? "" : argument.name.trim();
            StringBuilder builder = new StringBuilder(raw.length() + 4);

            for (int j = 0; j < raw.length(); j++)
            {
                char c = raw.charAt(j);

                if (Character.isLetterOrDigit(c) || c == '_')
                {
                    builder.append(c);
                }
                else
                {
                    builder.append('_');
                }
            }

            String key = builder.toString();

            if (key.isEmpty())
            {
                key = "arg" + (i + 1);
            }
            else if (Character.isDigit(key.charAt(0)))
            {
                key = "arg_" + key;
            }

            Integer count = used.get(key);
            used.put(key, count == null ? 1 : count + 1);
            keys.add(count == null ? key : key + "_" + (count + 1));
        }

        return keys;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putString("Name", normalizeLabel(this.name));
        tag.putString("Aliases", this.aliases == null ? "" : this.aliases);

        NbtList arguments = new NbtList();

        for (CustomCommandArgument argument : this.arguments)
        {
            arguments.add(argument.serializeNBT());
        }

        tag.put("Arguments", arguments);
        tag.put("Trigger", this.trigger.serializeNBT());
        tag.put("Enabled", this.enabled.serializeNBT());
        tag.putInt("PermissionLevel", Math.max(0, Math.min(4, this.permissionLevel)));
        tag.putInt("Cooldown", Math.max(0, this.cooldown));

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.name = normalizeLabel(tag.getString("Name"));
        this.aliases = tag.getString("Aliases");
        this.arguments.clear();

        if (tag.contains("Arguments", Constants.NBT.TAG_LIST))
        {
            NbtList list = tag.getList("Arguments", Constants.NBT.TAG_COMPOUND);

            for (int i = 0; i < list.size(); i++)
            {
                CustomCommandArgument argument = new CustomCommandArgument();

                argument.deserializeNBT(list.getCompound(i));
                this.arguments.add(argument);
            }
        }

        this.trigger.deserializeNBT(tag.getCompound("Trigger"));
        this.enabled.deserializeNBT(tag.get("Enabled"));
        this.permissionLevel = tag.contains("PermissionLevel")
            ? Math.max(0, Math.min(4, tag.getInt("PermissionLevel"))) : 0;
        this.cooldown = tag.contains("Cooldown") ? Math.max(0, tag.getInt("Cooldown")) : 0;
    }
}
