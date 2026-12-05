package mchorse.mappet.api.scripts.code;

import net.minecraft.nbt.AbstractNbtNumber;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtByteArray;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.nbt.NbtString;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;

import javax.script.ScriptEngine;
import javax.script.ScriptException;

/**
 * Converts NBT payloads into real JavaScript objects of a given Nashorn
 * engine, so received data can be accessed with {@code data.id} instead of
 * {@code data.getInt("id")}.
 */
public final class ScriptNbtJS
{
    private ScriptNbtJS() {}

    public static Object toJS(ScriptEngine engine, NbtElement element)
    {
        if (element == null)
        {
            return null;
        }
        else if (element instanceof NbtString)
        {
            return ((NbtString) element).asString();
        }
        else if (element instanceof NbtByte)
        {
            /* JS booleans are stored as NBT bytes by createCompoundFromJS(). */
            byte value = ((NbtByte) element).byteValue();

            return value == 0 ? Boolean.FALSE : (value == 1 ? Boolean.TRUE : (double) value);
        }
        else if (element instanceof AbstractNbtNumber)
        {
            return ((AbstractNbtNumber) element).doubleValue();
        }
        else if (element instanceof NbtCompound)
        {
            NbtCompound compound = (NbtCompound) element;
            ScriptObjectMirror object = (ScriptObjectMirror) eval(engine, "({})");

            for (String key : compound.getKeys())
            {
                object.put(key, toJS(engine, compound.get(key)));
            }

            return object;
        }
        else if (element instanceof NbtList)
        {
            NbtList list = (NbtList) element;
            ScriptObjectMirror array = (ScriptObjectMirror) eval(engine, "[]");

            for (int i = 0; i < list.size(); i++)
            {
                array.put(String.valueOf(i), toJS(engine, list.get(i)));
            }

            return array;
        }
        else if (element instanceof NbtByteArray)
        {
            byte[] values = ((NbtByteArray) element).getByteArray();
            ScriptObjectMirror array = (ScriptObjectMirror) eval(engine, "[]");

            for (int i = 0; i < values.length; i++)
            {
                array.put(String.valueOf(i), (double) values[i]);
            }

            return array;
        }
        else if (element instanceof NbtIntArray)
        {
            int[] values = ((NbtIntArray) element).getIntArray();
            ScriptObjectMirror array = (ScriptObjectMirror) eval(engine, "[]");

            for (int i = 0; i < values.length; i++)
            {
                array.put(String.valueOf(i), (double) values[i]);
            }

            return array;
        }
        else if (element instanceof NbtLongArray)
        {
            long[] values = ((NbtLongArray) element).getLongArray();
            ScriptObjectMirror array = (ScriptObjectMirror) eval(engine, "[]");

            for (int i = 0; i < values.length; i++)
            {
                array.put(String.valueOf(i), (double) values[i]);
            }

            return array;
        }

        return null;
    }

    private static Object eval(ScriptEngine engine, String code)
    {
        try
        {
            return engine.eval(code);
        }
        catch (ScriptException e)
        {
            throw new IllegalStateException("Failed to create a JS object for NBT payload", e);
        }
    }
}
