package mchorse.mappet.api.misc.commands;

import mchorse.mappet.compat.INBTSerializable;
import net.minecraft.nbt.NbtCompound;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * One argument of a custom command. The type selects both the Brigadier
 * argument parser and the way the value is passed to the trigger context.
 */
public class CustomCommandArgument implements INBTSerializable<NbtCompound>
{
    public static final String[] TYPES = {
        "word", "string", "greedy", "integer", "number", "boolean", "player", "choices"
    };

    public String name = "arg";
    public String type = "word";
    public boolean optional = false;
    public String choices = "";
    public String defaultValue = "";

    public static String normalizeType(String type)
    {
        if (type == null)
        {
            return "word";
        }

        return switch (type.trim().toLowerCase(Locale.ROOT))
        {
            case "string", "greedy", "integer", "number", "boolean", "player", "choices" ->
                type.trim().toLowerCase(Locale.ROOT);
            case "int" -> "integer";
            case "float", "double" -> "number";
            case "bool" -> "boolean";
            case "choice", "enum" -> "choices";
            case "entity" -> "player";
            case "text", "message", "rest" -> type.equalsIgnoreCase("message") || type.equalsIgnoreCase("rest")
                ? "greedy" : "word";
            default -> "word";
        };
    }

    public List<String> getChoicesList()
    {
        List<String> result = new ArrayList<String>();

        if (this.choices != null)
        {
            for (String part : this.choices.split(","))
            {
                String value = part.trim();

                if (!value.isEmpty() && !result.contains(value))
                {
                    result.add(value);
                }
            }
        }

        return result;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putString("Name", this.name == null ? "" : this.name);
        tag.putString("Type", normalizeType(this.type));
        tag.putBoolean("Optional", this.optional);
        tag.putString("Choices", this.choices == null ? "" : this.choices);
        tag.putString("Default", this.defaultValue == null ? "" : this.defaultValue);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.name = tag.getString("Name");
        this.type = normalizeType(tag.getString("Type"));
        this.optional = tag.getBoolean("Optional");
        this.choices = tag.getString("Choices");
        this.defaultValue = tag.getString("Default");
    }
}
