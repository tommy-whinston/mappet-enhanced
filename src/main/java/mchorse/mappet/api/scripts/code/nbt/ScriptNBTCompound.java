package mchorse.mappet.api.scripts.code.nbt;

import mchorse.mappet.api.scripts.user.nbt.INBT;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.nbt.INBTList;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLong;
import net.minecraft.nbt.NbtShort;
import net.minecraft.nbt.NbtString;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScriptNBTCompound implements INBTCompound
{
    private NbtCompound tag;

    public ScriptNBTCompound(NbtCompound tag)
    {
        this.tag = tag == null ? new NbtCompound() : tag;
    }

    @Override
    public NbtCompound getNbtCompound()
    {
        return this.tag;
    }

    @Override
    public boolean isCompound()
    {
        return true;
    }

    @Override
    public boolean isList()
    {
        return false;
    }

    @Override
    public String stringify()
    {
        return this.tag.toString();
    }

    /**
     * Just in case someone will use toString() instead of stringify()
     */
    @Override
    public String toString()
    {
        return this.tag.toString();
    }

    @Override
    public boolean isEmpty()
    {
        return this.tag.isEmpty();
    }

    @Override
    public int size()
    {
        return this.tag.getSize();
    }

    @Override
    public void combine(INBT nbt)
    {
        if (nbt instanceof ScriptNBTCompound)
        {
            this.tag.copyFrom(((ScriptNBTCompound) nbt).tag);
        }
    }

    @Override
    public boolean isSame(INBT nbt)
    {
        if (nbt instanceof ScriptNBTCompound)
        {
            return this.tag.equals(((ScriptNBTCompound) nbt).tag);
        }

        return false;
    }

    @Override
    public boolean has(String key)
    {
        return this.tag.contains(key);
    }

    @Override
    public void remove(String key)
    {
        this.tag.remove(key);
    }

    @Override
    public Set<String> keys()
    {
        return this.tag.getKeys();
    }

    @Override
    public INBTCompound copy()
    {
        return new ScriptNBTCompound(this.tag.copy());
    }

    /* INBTCompound implementation */

    @Override
    public byte getByte(String key)
    {
        return this.tag.getByte(key);
    }

    @Override
    public void setByte(String key, byte value)
    {
        this.tag.putByte(key, value);
    }

    @Override
    public short getShort(String key)
    {
        return this.tag.getShort(key);
    }

    @Override
    public void setShort(String key, short value)
    {
        this.tag.putShort(key, value);
    }

    @Override
    public int getInt(String key)
    {
        return this.tag.getInt(key);
    }

    @Override
    public void setInt(String key, int value)
    {
        this.tag.putInt(key, value);
    }

    @Override
    public long getLong(String key)
    {
        return this.tag.getLong(key);
    }

    @Override
    public void setLong(String key, long value)
    {
        this.tag.putLong(key, value);
    }

    @Override
    public float getFloat(String key)
    {
        return this.tag.getFloat(key);
    }

    @Override
    public void setFloat(String key, float value)
    {
        this.tag.putFloat(key, value);
    }

    @Override
    public double getDouble(String key)
    {
        return this.tag.getDouble(key);
    }

    @Override
    public void setDouble(String key, double value)
    {
        this.tag.putDouble(key, value);
    }

    @Override
    public String getString(String key)
    {
        return this.tag.getString(key);
    }

    @Override
    public void setString(String key, String value)
    {
        this.tag.putString(key, value);
    }

    @Override
    public boolean getBoolean(String key)
    {
        return this.tag.getBoolean(key);
    }

    @Override
    public void setBoolean(String key, boolean value)
    {
        this.tag.putBoolean(key, value);
    }

    @Override
    public INBTCompound getCompound(String key)
    {
        return new ScriptNBTCompound(this.tag.getCompound(key));
    }

    @Override
    public void setCompound(String key, INBTCompound value)
    {
        this.tag.put(key, ((ScriptNBTCompound) value).tag);
    }

    @Override
    public INBTList getList(String key)
    {
        NbtElement tag = this.tag.get(key);

        return new ScriptNBTList(tag instanceof NbtList ? (NbtList) tag : new NbtList());
    }

    @Override
    public void setList(String key, INBTList value)
    {
        this.tag.put(key, value.getNbtList());
    }

    @Override
    public boolean setNBT(String key, String nbt)
    {
        try
        {
            NbtCompound tag = StringNbtReader.parse("{data:" + nbt + "}");

            this.tag.put(key, tag.get("data"));

            return true;
        }
        catch (Exception e)
        {
        }

        return false;
    }

    @Override
    public Object get(String key)
    {
        NbtElement tag = this.tag.get(key);

        if (tag instanceof NbtCompound)
        {
            return new ScriptNBTCompound((NbtCompound) tag);
        }
        else if (tag instanceof NbtList)
        {
            return new ScriptNBTList((NbtList) tag);
        }
        else if (tag instanceof NbtString)
        {
            return this.getString(key);
        }
        else if (tag instanceof NbtInt)
        {
            return this.getInt(key);
        }
        else if (tag instanceof NbtDouble)
        {
            return this.getDouble(key);
        }
        else if (tag instanceof NbtFloat)
        {
            return this.getFloat(key);
        }
        else if (tag instanceof NbtLong)
        {
            return this.getLong(key);
        }
        else if (tag instanceof NbtShort)
        {
            return this.getShort(key);
        }
        else if (tag instanceof NbtByte)
        {
            return this.getByte(key);
        }

        return null;
    }

    @Override
    public boolean equals(INBTCompound compound)
    {
        return compound != null && this.tag.equals(compound.getNbtCompound());
    }

    @Override
    public void addCompound(String key)
    {
        this.tag.put(key, new NbtCompound());
    }

    @Override
    public String dumpJSON()
    {
        String result = stringify().replaceAll("([a-zA-Z0-9_]+):", "\"$1\":");

        Pattern pattern = Pattern.compile("([0-9]+[bLsdf])|0b|1b");
        Matcher matcher = pattern.matcher(result);
        StringBuffer sb = new StringBuffer();

        while (matcher.find())
        {
            if (matcher.group(0).equals("0b"))
            {
                matcher.appendReplacement(sb, "false");
            }
            else if (matcher.group(0).equals("1b"))
            {
                matcher.appendReplacement(sb, "true");
            }
            else
            {
                matcher.appendReplacement(sb, matcher.group(1).substring(0, matcher.group(1).length() - 1));
            }
        }

        matcher.appendTail(sb);

        return sb.toString();
    }
}