package mchorse.mappet.api.npcs;

import com.google.gson.JsonElement;
import io.netty.buffer.ByteBuf;
import mchorse.mclib.config.values.GenericBaseValue;
import mchorse.mclib.config.values.Value;
import mchorse.mclib.utils.Interpolation;
import net.minecraft.nbt.NbtElement;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Adapter that exposes a legacy {@link NpcState} field through the McLib value
 * serializer without changing the public field type. The raw field remains the
 * single source of truth; this value only handles NBT conversion.
 */
class NpcValue<T> extends GenericBaseValue<T>
{
    private final Supplier<T> getter;
    private final Consumer<T> setter;
    private final Function<T, NbtElement> toNbt;
    private final Function<NbtElement, T> fromNbt;

    NpcValue(String id, Supplier<T> getter, Consumer<T> setter, Function<T, NbtElement> toNbt, Function<NbtElement, T> fromNbt)
    {
        super(id);

        this.getter = getter;
        this.setter = setter;
        this.toNbt = toNbt;
        this.fromNbt = fromNbt;
    }

    @Override
    public T get()
    {
        return this.getter.get();
    }

    @Override
    public void set(T value)
    {
        this.setter.accept(value);
    }

    @Override
    public GenericBaseValue<T> copy()
    {
        return new NpcValue<T>(this.id, this.getter, this.setter, this.toNbt, this.fromNbt);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void copy(Value value)
    {
        if (value instanceof NpcValue)
        {
            this.set(((NpcValue<T>) value).get());
        }
    }

    @Override
    public void fromBytes(ByteBuf buffer)
    {}

    @Override
    public void toBytes(ByteBuf buffer)
    {}

    @Override
    public void valueFromBytes(ByteBuf buffer)
    {}

    @Override
    public void valueToBytes(ByteBuf buffer)
    {}

    @Override
    public void valueFromJSON(JsonElement element)
    {}

    @Override
    public JsonElement valueToJSON()
    {
        return null;
    }

    @Override
    public void valueFromNBT(NbtElement element)
    {
        this.set(this.fromNbt.apply(element));
    }

    @Override
    public NbtElement valueToNBT()
    {
        return this.toNbt.apply(this.getter.get());
    }

    @Override
    public T interpolate(Interpolation interpolation, GenericBaseValue<?> to, float factor)
    {
        return this.get();
    }
}
