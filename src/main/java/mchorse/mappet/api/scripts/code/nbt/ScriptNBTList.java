package mchorse.mappet.api.scripts.code.nbt;

import mchorse.mappet.api.scripts.user.nbt.INBT;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.nbt.INBTList;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.AbstractNbtNumber;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLong;
import net.minecraft.nbt.NbtShort;
import net.minecraft.nbt.NbtString;
import mchorse.mappet.compat.Constants;

public class ScriptNBTList implements INBTList
{
    private NbtList list;

    public ScriptNBTList(NbtList list)
    {
        this.list = list == null ? new NbtList() : list;
    }

    @Override
    public NbtList getNbtList()
    {
        return this.list;
    }

    @Override
    public boolean isCompound()
    {
        return false;
    }

    @Override
    public boolean isList()
    {
        return true;
    }

    @Override
    public String stringify()
    {
        return this.list.toString();
    }

    /**
     * Just in case someone will use toString() instead of stringify()
     */
    @Override
    public String toString()
    {
        return this.list.toString();
    }

    @Override
    public boolean isEmpty()
    {
        return this.list.isEmpty();
    }

    @Override
    public int size()
    {
        return this.list.size();
    }

    @Override
    public INBT copy()
    {
        return new ScriptNBTList(this.list.copy());
    }

    @Override
    public void combine(INBT nbt)
    {
        if (nbt instanceof INBTList)
        {
            NbtList list = ((INBTList) nbt).getNbtList();

            if (this.list.getHeldType() == list.getHeldType())
            {
                for (int i = 0; i < list.size(); i++)
                {
                    this.list.add(list.get(i).copy());
                }
            }
        }
    }

    @Override
    public boolean isSame(INBT nbt)
    {
        if (nbt instanceof INBTList)
        {
            return this.list.equals(((INBTList) nbt).getNbtList());
        }

        return false;
    }

    /* INBTCompound implementation */

    @Override
    public boolean has(int index)
    {
        return index >= 0 && index < this.size();
    }

    @Override
    public void remove(int index)
    {
        this.list.remove(index);
    }

    @Override
    public byte getByte(int index)
    {
        NbtElement base = this.list.get(index);

        return base.getType() == Constants.NBT.TAG_BYTE ? ((AbstractNbtNumber) base).byteValue() : (byte) 0;
    }

    @Override
    public void setByte(int index, byte value)
    {
        this.list.set(index, NbtByte.of(value));
    }

    @Override
    public void addByte(byte value)
    {
        this.list.add(NbtByte.of(value));
    }

    @Override
    public short getShort(int index)
    {
        NbtElement base = this.list.get(index);

        return base.getType() == Constants.NBT.TAG_SHORT ? ((AbstractNbtNumber) base).shortValue() : (short) 0;
    }

    @Override
    public void setShort(int index, short value)
    {
        this.list.set(index, NbtShort.of(value));
    }

    @Override
    public void addShort(short value)
    {
        this.list.add(NbtShort.of(value));
    }

    @Override
    public int getInt(int index)
    {
        NbtElement base = this.list.get(index);

        return base.getType() == Constants.NBT.TAG_INT ? ((AbstractNbtNumber) base).intValue() : 0;
    }

    @Override
    public void setInt(int index, int value)
    {
        this.list.set(index, NbtInt.of(value));
    }

    @Override
    public void addInt(int value)
    {
        this.list.add(NbtInt.of(value));
    }

    @Override
    public long getLong(int index)
    {
        NbtElement base = this.list.get(index);

        return base.getType() == Constants.NBT.TAG_LONG ? ((AbstractNbtNumber) base).longValue() : 0;
    }

    @Override
    public void setLong(int index, long value)
    {
        this.list.set(index, NbtLong.of(value));
    }

    @Override
    public void addLong(long value)
    {
        this.list.add(NbtLong.of(value));
    }

    @Override
    public float getFloat(int index)
    {
        NbtElement base = this.list.get(index);

        return base.getType() == Constants.NBT.TAG_FLOAT ? ((AbstractNbtNumber) base).floatValue() : 0;
    }

    @Override
    public void setFloat(int index, float value)
    {
        this.list.set(index, NbtFloat.of(value));
    }

    @Override
    public void addFloat(float value)
    {
        this.list.add(NbtFloat.of(value));
    }

    @Override
    public double getDouble(int index)
    {
        NbtElement base = this.list.get(index);

        return base.getType() == Constants.NBT.TAG_DOUBLE ? ((AbstractNbtNumber) base).doubleValue() : 0;
    }

    @Override
    public void setDouble(int index, double value)
    {
        this.list.set(index, NbtDouble.of(value));
    }

    @Override
    public void addDouble(double value)
    {
        this.list.add(NbtDouble.of(value));
    }

    @Override
    public String getString(int index)
    {
        NbtElement base = this.list.get(index);

        return base.getType() == Constants.NBT.TAG_STRING ? ((NbtString) base).asString() : "";
    }

    @Override
    public void setString(int index, String value)
    {
        this.list.set(index, NbtString.of(value));
    }

    @Override
    public void addString(String value)
    {
        this.list.add(NbtString.of(value));
    }

    @Override
    public boolean getBoolean(int index)
    {
        NbtElement base = this.list.get(index);

        return base.getType() == Constants.NBT.TAG_BYTE && ((AbstractNbtNumber) base).byteValue() != 0;
    }

    @Override
    public void setBoolean(int index, boolean value)
    {
        this.list.set(index, NbtByte.of(value ? (byte) 1 : (byte) 0));
    }

    @Override
    public void addBoolean(boolean value)
    {
        this.list.add(NbtByte.of(value ? (byte) 1 : (byte) 0));
    }

    @Override
    public INBTCompound getCompound(int index)
    {
        return new ScriptNBTCompound(this.list.getCompound(index));
    }

    @Override
    public void setCompound(int index, INBTCompound value)
    {
        this.list.set(index, value.getNbtCompound());
    }

    @Override
    public void addCompound(INBTCompound value)
    {
        this.list.add(value.getNbtCompound());
    }

    @Override
    public INBTList getList(int index)
    {
        NbtElement base = this.list.get(index);

        return new ScriptNBTList(base.getType() == Constants.NBT.TAG_LIST ? (NbtList) base : null);
    }

    @Override
    public void setList(int index, INBTList value)
    {
        this.list.set(index, value.getNbtList());
    }

    @Override
    public void addList(INBTList value)
    {
        this.list.add(value.getNbtList());
    }

    @Override
    public Object[] toArray()
    {
        Object[] array = new Object[this.list.size()];

        for (int i = 0; i < this.list.size(); i++)
        {
            array[i] = this.list.get(i);
        }

        return array;
    }
}