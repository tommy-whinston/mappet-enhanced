package mchorse.mappet.api.scripts.code.nbt;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import mchorse.mappet.api.scripts.code.ScriptNbtJS;
import mchorse.mappet.api.scripts.user.nbt.INBT;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.nbt.INBTList;
import mchorse.mappet.utils.ScriptUtils;
import net.minecraft.nbt.AbstractNbtNumber;
import net.minecraft.nbt.NbtByteArray;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.nbt.NbtLongArray;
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
    public String getType()
    {
        return "compound";
    }

    @Override
    public boolean isNumber()
    {
        return false;
    }

    @Override
    public boolean isString()
    {
        return false;
    }

    @Override
    public Object toJS()
    {
        return ScriptNbtJS.toJSOrPlain(ScriptUtils.currentEngine(), this.tag);
    }

    @Override
    public String toJson()
    {
        return toJsonElement(this.tag).toString();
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
        if (nbt instanceof INBTCompound)
        {
            this.tag.copyFrom(((INBTCompound) nbt).getNbtCompound());
        }
    }

    @Override
    public boolean isSame(INBT nbt)
    {
        if (nbt instanceof INBTCompound)
        {
            return this.tag.equals(((INBTCompound) nbt).getNbtCompound());
        }

        return false;
    }

    @Override
    public boolean has(String key)
    {
        return this.tag.contains(key);
    }

    @Override
    public String getType(String key)
    {
        NbtElement element = key == null ? null : this.tag.get(key);

        return element == null ? null : typeName(element);
    }

    @Override
    public boolean has(String key, String type)
    {
        if (key == null || type == null)
        {
            return false;
        }

        String actual = this.getType(key);

        return actual != null && actual.equalsIgnoreCase(type.trim());
    }

    @Override
    public byte[] getByteArray(String key)
    {
        return this.tag.getByteArray(key);
    }

    @Override
    public void setByteArray(String key, byte[] value)
    {
        this.tag.putByteArray(key, value == null ? new byte[0] : value);
    }

    @Override
    public int[] getIntArray(String key)
    {
        return this.tag.getIntArray(key);
    }

    @Override
    public void setIntArray(String key, int[] value)
    {
        this.tag.putIntArray(key, value == null ? new int[0] : value);
    }

    @Override
    public long[] getLongArray(String key)
    {
        return this.tag.getLongArray(key);
    }

    @Override
    public void setLongArray(String key, long[] value)
    {
        this.tag.putLongArray(key, value == null ? new long[0] : value);
    }

    @Override
    public INBTCompound getOrCreateCompound(String key)
    {
        NbtElement element = this.tag.get(key);

        if (element instanceof NbtCompound)
        {
            return new ScriptNBTCompound((NbtCompound) element);
        }

        NbtCompound created = new NbtCompound();

        this.tag.put(key, created);

        return new ScriptNBTCompound(created);
    }

    @Override
    public INBTList getOrCreateList(String key)
    {
        NbtElement element = this.tag.get(key);

        if (element instanceof NbtList)
        {
            return new ScriptNBTList((NbtList) element);
        }

        NbtList created = new NbtList();

        this.tag.put(key, created);

        return new ScriptNBTList(created);
    }

    @Override
    public void clear()
    {
        for (String key : new java.util.ArrayList<String>(this.tag.getKeys()))
        {
            this.tag.remove(key);
        }
    }

    @Override
    public INBTCompound merge(INBTCompound other)
    {
        if (other != null)
        {
            NbtCompound source = other.getNbtCompound();

            for (String key : source.getKeys())
            {
                if (!this.tag.contains(key))
                {
                    this.tag.put(key, source.get(key).copy());
                }
            }
        }

        return this;
    }

    @Override
    public INBTCompound mergeDeep(INBTCompound other)
    {
        if (other != null)
        {
            mergeDeepRaw(this.tag, other.getNbtCompound());
        }

        return this;
    }

    private static void mergeDeepRaw(NbtCompound target, NbtCompound source)
    {
        for (String key : source.getKeys())
        {
            NbtElement value = source.get(key);

            if (!target.contains(key))
            {
                target.put(key, value.copy());
            }
            else if (target.get(key) instanceof NbtCompound && value instanceof NbtCompound)
            {
                mergeDeepRaw((NbtCompound) target.get(key), (NbtCompound) value);
            }
        }
    }

    @Override
    public boolean removeIfPresent(String key)
    {
        if (this.tag.contains(key))
        {
            this.tag.remove(key);

            return true;
        }

        return false;
    }

    private static String typeName(NbtElement element)
    {
        switch (element.getType())
        {
            case 1: return "byte";
            case 2: return "short";
            case 3: return "int";
            case 4: return "long";
            case 5: return "float";
            case 6: return "double";
            case 7: return "byte_array";
            case 8: return "string";
            case 9: return "list";
            case 10: return "compound";
            case 11: return "int_array";
            case 12: return "long_array";
            default: return "unknown";
        }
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
        if (value != null)
        {
            this.tag.put(key, value.getNbtCompound());
        }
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
        else if (tag instanceof NbtByteArray)
        {
            return this.getByteArray(key);
        }
        else if (tag instanceof NbtIntArray)
        {
            return this.getIntArray(key);
        }
        else if (tag instanceof NbtLongArray)
        {
            return this.getLongArray(key);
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
        return toJsonElement(this.tag).toString();
    }

    public static JsonElement toJsonElement(NbtElement element)
    {
        if (element instanceof NbtCompound)
        {
            NbtCompound compound = (NbtCompound) element;
            JsonObject object = new JsonObject();

            for (String key : compound.getKeys())
            {
                object.add(key, toJsonElement(compound.get(key)));
            }

            return object;
        }
        else if (element instanceof NbtList)
        {
            NbtList list = (NbtList) element;
            JsonArray array = new JsonArray();

            for (int i = 0; i < list.size(); i++)
            {
                array.add(toJsonElement(list.get(i)));
            }

            return array;
        }
        else if (element instanceof NbtByteArray)
        {
            JsonArray array = new JsonArray();

            for (byte value : ((NbtByteArray) element).getByteArray())
            {
                array.add(new JsonPrimitive(value));
            }

            return array;
        }
        else if (element instanceof NbtIntArray)
        {
            JsonArray array = new JsonArray();

            for (int value : ((NbtIntArray) element).getIntArray())
            {
                array.add(new JsonPrimitive(value));
            }

            return array;
        }
        else if (element instanceof NbtLongArray)
        {
            JsonArray array = new JsonArray();

            for (long value : ((NbtLongArray) element).getLongArray())
            {
                array.add(new JsonPrimitive(value));
            }

            return array;
        }
        else if (element instanceof NbtByte)
        {
            byte value = ((NbtByte) element).byteValue();

            if (value == 0 || value == 1)
            {
                return new JsonPrimitive(value == 1);
            }

            return new JsonPrimitive(value);
        }
        else if (element instanceof AbstractNbtNumber)
        {
            Number value = ((AbstractNbtNumber) element).numberValue();

            return new JsonPrimitive(value);
        }
        else if (element instanceof NbtString)
        {
            return new JsonPrimitive(((NbtString) element).asString());
        }
        else if (element == null)
        {
            return com.google.gson.JsonNull.INSTANCE;
        }

        return new JsonPrimitive(element.asString());
    }
}