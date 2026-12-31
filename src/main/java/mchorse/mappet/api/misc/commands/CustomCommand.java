package mchorse.mappet.api.misc.commands;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.compat.INBTSerializable;
import net.minecraft.nbt.NbtCompound;

/**
 * One custom chat command bound to a trigger.
 */
public class CustomCommand implements INBTSerializable<NbtCompound>
{
    public String name = "";
    public Trigger trigger = new Trigger();
    public Checker enabled = new Checker(true);

    public CustomCommand()
    {
        this.trigger = new Trigger();
        this.enabled = new Checker(true);
    }

    public static String normalizeName(String name)
    {
        if (name == null)
        {
            return "";
        }

        String value = name.trim();

        while (value.startsWith("/"))
        {
            value = value.substring(1);
        }

        return value.trim();
    }

    public boolean matches(String label)
    {
        String normalized = normalizeName(this.name);

        return !normalized.isEmpty() && normalized.equalsIgnoreCase(label);
    }

    /**
     * Runs the command trigger for the given input. The line can optionally
     * start with a slash. Returns the label and arguments through context
     * values {@code command} and {@code args}.
     */
    public boolean execute(DataContext context, String line)
    {
        String value = line == null ? "" : line.trim();

        while (value.startsWith("/"))
        {
            value = value.substring(1);
        }

        if (value.isEmpty())
        {
            return false;
        }

        int space = 0;

        while (space < value.length() && !Character.isWhitespace(value.charAt(space)))
        {
            space += 1;
        }

        String label = value.substring(0, space);
        String args = space < value.length() ? value.substring(space).trim() : "";

        if (!this.matches(label))
        {
            return false;
        }

        context.set("command", value).set("args", args);

        if (!this.enabled.check(context))
        {
            return false;
        }

        this.trigger.trigger(context);

        return true;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putString("Name", normalizeName(this.name));
        tag.put("Trigger", this.trigger.serializeNBT());
        tag.put("Enabled", this.enabled.serializeNBT());

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.name = normalizeName(tag.getString("Name"));
        this.trigger.deserializeNBT(tag.getCompound("Trigger"));
        this.enabled.deserializeNBT(tag.get("Enabled"));
    }
}
