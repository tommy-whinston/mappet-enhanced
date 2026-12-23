package mchorse.mappet.api.blocks;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Definition of one custom block state property stored in a block config. */
public class StatePropertyData
{
    public static final int MAX_PROPERTIES = 8;
    public static final int MAX_COMBINATIONS = 512;

    /** Minecraft block state property key (lowercase, [a-z0-9_]). */
    public String name = "";
    /** Readable label shown in the editor (existing vanilla properties keep their MCreator name). */
    public String label = "";
    /** logic, integer or enum. */
    public String type = "logic";
    public int min = 0;
    public int max = 1;
    /** Comma separated allowed values for enum properties. */
    public String values = "";
    public String defaultValue = "false";

    public StatePropertyData()
    {}

    public StatePropertyData(String name, String label, String type, int min, int max, String values, String defaultValue)
    {
        this.name = name == null ? "" : name;
        this.label = label == null || label.isEmpty() ? this.name : label;
        this.type = type == null ? "logic" : type;
        this.min = min;
        this.max = max;
        this.values = values == null ? "" : values;
        this.defaultValue = defaultValue == null ? "" : defaultValue;
        this.normalize();
    }

    public static boolean isValidName(String value)
    {
        return value != null && value.matches("[a-z][a-z0-9_]{0,31}");
    }

    public void normalize()
    {
        String rawName = this.name == null ? "" : this.name.trim().toLowerCase(Locale.ROOT);

        if (!isValidName(rawName))
        {
            rawName = rawName.replaceAll("[^a-z0-9_]", "_");

            if (rawName.isEmpty() || !Character.isLetter(rawName.charAt(0)))
            {
                rawName = "prop_" + rawName;
            }

            if (rawName.length() > 32)
            {
                rawName = rawName.substring(0, 32);
            }
        }

        this.name = rawName;
        this.type = this.type == null ? "logic" : this.type.trim().toLowerCase(Locale.ROOT);

        if (!this.type.equals("logic") && !this.type.equals("integer") && !this.type.equals("enum"))
        {
            this.type = "logic";
        }

        if (this.label == null || this.label.isEmpty())
        {
            this.label = this.name;
        }

        if (this.type.equals("logic"))
        {
            this.min = 0;
            this.max = 1;
            this.values = "";
            this.defaultValue = "true".equalsIgnoreCase(String.valueOf(this.defaultValue)) ? "true" : "false";
        }
        else if (this.type.equals("integer"))
        {
            this.min = Math.max(0, Math.min(62, this.min));
            this.max = Math.max(this.min + 1, Math.min(63, this.max));
            this.values = "";
            int def = parseInteger(this.defaultValue, this.min);

            def = Math.max(this.min, Math.min(this.max, def));
            this.defaultValue = String.valueOf(def);
        }
        else
        {
            this.min = 0;
            this.max = 0;
            this.values = joinEnumValues(parseEnumValues(this.values));

            if (this.values.isEmpty())
            {
                this.values = "true,false";
            }

            List<String> list = this.getEnumValues();
            String def = this.defaultValue == null ? "" : this.defaultValue.trim().toLowerCase(Locale.ROOT);

            if (!list.contains(def))
            {
                def = list.get(0);
            }

            this.defaultValue = def;
        }
    }

    private static int parseInteger(String value, int fallback)
    {
        try
        {
            return Integer.parseInt(String.valueOf(value).trim());
        }
        catch (Exception ignored)
        {
            return fallback;
        }
    }

    public static List<String> parseEnumValues(String raw)
    {
        List<String> result = new ArrayList<String>();
        Set<String> seen = new LinkedHashSet<String>();

        if (raw != null)
        {
            for (String part : raw.split(","))
            {
                String value = part.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_");

                if (!value.isEmpty() && seen.add(value))
                {
                    result.add(value);
                }
            }
        }

        return result;
    }

    public static String joinEnumValues(List<String> values)
    {
        return String.join(",", values);
    }

    public List<String> getEnumValues()
    {
        return parseEnumValues(this.values);
    }

    public int getValueCount()
    {
        if ("logic".equals(this.type))
        {
            return 2;
        }

        if ("integer".equals(this.type))
        {
            return Math.max(1, this.max - this.min + 1);
        }

        return Math.max(1, this.getEnumValues().size());
    }

    public String getDisplayName()
    {
        return this.label == null || this.label.isEmpty() ? this.name : this.label;
    }

    /** Short human readable list of accepted values. */
    public String describeValues()
    {
        if ("logic".equals(this.type))
        {
            return "false, true";
        }

        if ("integer".equals(this.type))
        {
            return this.min + ".." + this.max;
        }

        List<String> list = this.getEnumValues();

        if (list.size() <= 4)
        {
            return String.join(", ", list);
        }

        return list.get(0) + ", " + list.get(1) + ", " + list.get(2) + ", " + list.get(3) + "… (" + list.size() + ")";
    }

    public StatePropertyData copy()
    {
        return new StatePropertyData(this.name, this.label, this.type, this.min, this.max, this.values, this.defaultValue);
    }

    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putString("Name", this.name == null ? "" : this.name);
        tag.putString("Label", this.label == null ? "" : this.label);
        tag.putString("Type", this.type == null ? "logic" : this.type);

        if ("integer".equals(this.type))
        {
            tag.putInt("Min", this.min);
            tag.putInt("Max", this.max);
        }

        if ("enum".equals(this.type))
        {
            NbtList list = new NbtList();

            for (String value : this.getEnumValues())
            {
                list.add(NbtString.of(value));
            }

            tag.put("Values", list);
        }

        tag.putString("Default", this.defaultValue == null ? "" : this.defaultValue);

        return tag;
    }

    public static StatePropertyData deserializeNBT(NbtCompound tag)
    {
        StatePropertyData data = new StatePropertyData();

        data.name = tag.getString("Name");
        data.label = tag.contains("Label") ? tag.getString("Label") : data.name;
        data.type = tag.contains("Type") ? tag.getString("Type") : "logic";
        data.min = tag.getInt("Min");
        data.max = tag.contains("Max") ? tag.getInt("Max") : Math.max(data.min, 1);

        if (tag.contains("Values", NbtElement.LIST_TYPE))
        {
            NbtList list = tag.getList("Values", NbtElement.STRING_TYPE);
            List<String> values = new ArrayList<String>();

            for (int i = 0; i < list.size(); i++)
            {
                values.add(list.getString(i));
            }

            data.values = joinEnumValues(values);
        }
        else
        {
            data.values = tag.getString("Values");
        }

        data.defaultValue = tag.contains("Default") ? tag.getString("Default") : "";
        data.normalize();

        return data;
    }
}
