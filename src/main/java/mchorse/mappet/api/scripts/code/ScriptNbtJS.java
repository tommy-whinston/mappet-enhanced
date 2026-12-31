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

import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.nbt.INBTList;
import mchorse.mappet.api.states.States;

import javax.script.ScriptEngine;
import javax.script.ScriptException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    /**
     * Converts NBT into a real JS value when an engine is available, or into
     * plain Java maps/lists/scalars otherwise.
     */
    public static Object toJSOrPlain(ScriptEngine engine, NbtElement element)
    {
        if (engine == null)
        {
            return toPlain(element);
        }

        return toJS(engine, element);
    }

    /** Converts NBT into plain Java maps, lists and scalars. */
    public static Object toPlain(NbtElement element)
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
            Map<String, Object> map = new LinkedHashMap<String, Object>();

            for (String key : compound.getKeys())
            {
                map.put(key, toPlain(compound.get(key)));
            }

            return map;
        }
        else if (element instanceof NbtList)
        {
            NbtList list = (NbtList) element;
            List<Object> result = new ArrayList<Object>(list.size());

            for (int i = 0; i < list.size(); i++)
            {
                result.add(toPlain(list.get(i)));
            }

            return result;
        }
        else if (element instanceof NbtByteArray)
        {
            byte[] values = ((NbtByteArray) element).getByteArray();
            List<Object> result = new ArrayList<Object>(values.length);

            for (byte value : values)
            {
                result.add((double) value);
            }

            return result;
        }
        else if (element instanceof NbtIntArray)
        {
            int[] values = ((NbtIntArray) element).getIntArray();
            List<Object> result = new ArrayList<Object>(values.length);

            for (int value : values)
            {
                result.add((double) value);
            }

            return result;
        }
        else if (element instanceof NbtLongArray)
        {
            long[] values = ((NbtLongArray) element).getLongArray();
            List<Object> result = new ArrayList<Object>(values.length);

            for (long value : values)
            {
                result.add((double) value);
            }

            return result;
        }

        return null;
    }

    /**
     * Converts a plain Java state value (number, string, boolean, list or map)
     * into a real JavaScript value of the given engine.
     */
    public static Object toJSValue(ScriptEngine engine, Object value)
    {
        if (value instanceof Map)
        {
            if (engine == null)
            {
                return value;
            }

            ScriptObjectMirror object = (ScriptObjectMirror) eval(engine, "({})");

            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet())
            {
                object.put(String.valueOf(entry.getKey()), toJSValue(engine, entry.getValue()));
            }

            return object;
        }
        else if (value instanceof List)
        {
            if (engine == null)
            {
                return value;
            }

            ScriptObjectMirror array = (ScriptObjectMirror) eval(engine, "[]");
            List<?> list = (List<?>) value;

            for (int i = 0; i < list.size(); i++)
            {
                array.put(String.valueOf(i), toJSValue(engine, list.get(i)));
            }

            return array;
        }
        else if (value instanceof Number)
        {
            return ((Number) value).doubleValue();
        }

        return value;
    }

    /**
     * Converts a JS value (including arrays, objects and NBT wrappers) into a
     * plain Java state value.
     */
    public static Object fromJSValue(Object value)
    {
        if (value == null || value instanceof String || value instanceof Boolean)
        {
            return value;
        }
        else if (value.getClass().getSimpleName().equals("Undefined"))
        {
            return null;
        }
        else if (value instanceof Number)
        {
            return ((Number) value).doubleValue();
        }
        else if (value instanceof INBTCompound)
        {
            return States.valueFromNbt(((INBTCompound) value).getNbtCompound());
        }
        else if (value instanceof INBTList)
        {
            return States.valueFromNbt(((INBTList) value).getNbtList());
        }
        else if (value instanceof ScriptObjectMirror)
        {
            ScriptObjectMirror mirror = (ScriptObjectMirror) value;

            if (mirror.isArray())
            {
                List<Object> list = new ArrayList<Object>(mirror.size());

                for (int i = 0; i < mirror.size(); i++)
                {
                    list.add(fromJSValue(mirror.getSlot(i)));
                }

                return list;
            }

            Map<String, Object> map = new LinkedHashMap<String, Object>();

            for (String key : mirror.keySet())
            {
                map.put(key, fromJSValue(mirror.get(key)));
            }

            return map;
        }
        else if (value instanceof Map)
        {
            Map<String, Object> map = new LinkedHashMap<String, Object>();

            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet())
            {
                map.put(String.valueOf(entry.getKey()), fromJSValue(entry.getValue()));
            }

            return map;
        }
        else if (value instanceof Iterable)
        {
            List<Object> list = new ArrayList<Object>();

            for (Object item : (Iterable<?>) value)
            {
                list.add(fromJSValue(item));
            }

            return list;
        }
        else if (value.getClass().isArray())
        {
            int length = java.lang.reflect.Array.getLength(value);
            List<Object> list = new ArrayList<Object>(length);

            for (int i = 0; i < length; i++)
            {
                list.add(fromJSValue(java.lang.reflect.Array.get(value, i)));
            }

            return list;
        }

        return String.valueOf(value);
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
