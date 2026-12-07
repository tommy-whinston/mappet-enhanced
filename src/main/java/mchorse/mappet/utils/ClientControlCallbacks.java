package mchorse.mappet.utils;

import mchorse.mappet.api.scripts.user.data.ScriptVector;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

public final class ClientControlCallbacks
{
    private static final Map<UUID, Consumer<Object>> CALLBACKS = new HashMap<UUID, Consumer<Object>>();

    private ClientControlCallbacks() {}

    public static UUID request(Consumer<Object> callback)
    {
        UUID id = UUID.randomUUID();

        if (callback != null)
        {
            CALLBACKS.put(id, callback);
        }

        return id;
    }

    public static void respond(UUID id, NbtCompound data)
    {
        Consumer<Object> callback = CALLBACKS.remove(id);

        if (callback != null)
        {
            callback.accept(toValue(data));
        }
    }

    private static Object toValue(NbtCompound data)
    {
        if (data == null)
        {
            return null;
        }

        if (data.contains("x") && data.contains("y"))
        {
            return new ScriptVector(data.getDouble("x"), data.getDouble("y"), 0);
        }

        if (!data.contains("value"))
        {
            return null;
        }

        NbtElement value = data.get("value");

        if (value == null)
        {
            return null;
        }

        switch (value.getType())
        {
            case 1: return data.getByte("value");
            case 2: return data.getShort("value");
            case 3: return data.getInt("value");
            case 4: return data.getLong("value");
            case 5: return data.getFloat("value");
            case 6: return data.getDouble("value");
            case 8: return data.getString("value");
            case 7: return data.getByteArray("value");
            case 11: return data.getIntArray("value");
            case 12: return data.getLongArray("value");
            default: return null;
        }
    }
}
