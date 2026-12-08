package mchorse.mappet.api.scripts.code;

import mchorse.mappet.utils.ScriptUtils;
import net.minecraft.nbt.AbstractNbtNumber;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtByteArray;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.nbt.NbtString;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;

import javax.script.ScriptEngine;

/**
 * Converts NBT payloads into real JavaScript objects of a given Mappet script
 * engine, so received data can be accessed with {@code data.id} instead of
 * {@code data.getInt("id")}.
 */
public final class ScriptNbtJS
{
    private ScriptNbtJS() {}

    public static Object toJS(ScriptEngine engine, NbtElement element)
    {
        return ScriptUtils.getRhinoEngine(engine).build((cx, scope) -> toJS(cx, scope, element));
    }

    private static Object toJS(Context cx, Scriptable scope, NbtElement element)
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
            Scriptable object = cx.newObject(scope);

            for (String key : compound.getKeys())
            {
                ScriptableObject.putProperty(object, key, Context.javaToJS(toJS(cx, scope, compound.get(key)), scope));
            }

            return object;
        }
        else if (element instanceof NbtList)
        {
            NbtList list = (NbtList) element;
            Scriptable array = cx.newArray(scope, list.size());

            for (int i = 0; i < list.size(); i++)
            {
                ScriptableObject.putProperty(array, i, Context.javaToJS(toJS(cx, scope, list.get(i)), scope));
            }

            return array;
        }
        else if (element instanceof NbtByteArray)
        {
            byte[] values = ((NbtByteArray) element).getByteArray();
            Scriptable array = cx.newArray(scope, values.length);

            for (int i = 0; i < values.length; i++)
            {
                ScriptableObject.putProperty(array, i, (double) values[i]);
            }

            return array;
        }
        else if (element instanceof NbtIntArray)
        {
            int[] values = ((NbtIntArray) element).getIntArray();
            Scriptable array = cx.newArray(scope, values.length);

            for (int i = 0; i < values.length; i++)
            {
                ScriptableObject.putProperty(array, i, (double) values[i]);
            }

            return array;
        }
        else if (element instanceof NbtLongArray)
        {
            long[] values = ((NbtLongArray) element).getLongArray();
            Scriptable array = cx.newArray(scope, values.length);

            for (int i = 0; i < values.length; i++)
            {
                ScriptableObject.putProperty(array, i, (double) values[i]);
            }

            return array;
        }

        return null;
    }
}
