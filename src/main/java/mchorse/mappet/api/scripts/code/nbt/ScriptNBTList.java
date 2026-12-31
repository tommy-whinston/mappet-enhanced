package mchorse.mappet.api.scripts.code.nbt;

import mchorse.mappet.api.scripts.code.ScriptNbtJS;
import mchorse.mappet.api.scripts.user.nbt.INBT;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.nbt.INBTList;
import mchorse.mappet.utils.ScriptUtils;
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
    public String getType()
    {
        return "list";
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
        return ScriptNbtJS.toJSOrPlain(ScriptUtils.currentEngine(), this.list);
    }

    @Override
    public String toJson()
    {
        return ScriptNBTCompound.toJsonElement(this.list).toString();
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
        if (!(nbt instanceof INBTList))
        {
            return;
        }

        NbtList list = ((INBTList) nbt).getNbtList();

        if (list.isEmpty() || list == this.list)
        {
            return;
        }

        if (this.list.isEmpty())
        {
            for (int i = 0; i < list.size(); i++)
            {
                this.list.add(list.get(i).copy());
            }

            return;
        }

        if (this.list.getHeldType() == list.getHeldType())
        {
            for (int i = 0; i < list.size(); i++)
            {
                this.list.add(list.get(i).copy());
            }

            return;
        }

        if (isNumeric(this.list.getHeldType()) && isNumeric(list.getHeldType()))
        {
            int target = numericTarget(this.list.getHeldType(), list.getHeldType());
            NbtList merged = new NbtList();

            for (int i = 0; i < this.list.size(); i++)
            {
                merged.add(convertNumber(this.list.get(i), target));
            }

            for (int i = 0; i < list.size(); i++)
            {
                merged.add(convertNumber(list.get(i), target));
            }

            this.list.clear();

            for (int i = 0; i < merged.size(); i++)
            {
                this.list.add(merged.get(i));
            }
        }
    }

    private static boolean isNumeric(int type)
    {
        return type >= Constants.NBT.TAG_BYTE && type <= Constants.NBT.TAG_DOUBLE;
    }

    private static int numericTarget(int a, int b)
    {
        if (a == Constants.NBT.TAG_DOUBLE || b == Constants.NBT.TAG_DOUBLE || a == Constants.NBT.TAG_FLOAT || b == Constants.NBT.TAG_FLOAT)
        {
            return Constants.NBT.TAG_DOUBLE;
        }

        if (a == Constants.NBT.TAG_LONG || b == Constants.NBT.TAG_LONG)
        {
            return Constants.NBT.TAG_LONG;
        }

        if (a == Constants.NBT.TAG_INT || b == Constants.NBT.TAG_INT)
        {
            return Constants.NBT.TAG_INT;
        }

        return Constants.NBT.TAG_SHORT;
    }

    private static NbtElement convertNumber(NbtElement element, int type)
    {
        if (!(element instanceof AbstractNbtNumber))
        {
            return element.copy();
        }

        AbstractNbtNumber number = (AbstractNbtNumber) element;

        if (type == Constants.NBT.TAG_DOUBLE)
        {
            return NbtDouble.of(number.doubleValue());
        }
        else if (type == Constants.NBT.TAG_LONG)
        {
            return NbtLong.of(number.longValue());
        }
        else if (type == Constants.NBT.TAG_INT)
        {
            return NbtInt.of(number.intValue());
        }
        else if (type == Constants.NBT.TAG_SHORT)
        {
            return NbtShort.of(number.shortValue());
        }

        return NbtByte.of(number.byteValue());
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
    public void addAll(INBTList list)
    {
        this.combine(list);
    }

    @Override
    public void clear()
    {
        this.list.clear();
    }

    @Override
    public void insert(int index, INBT value)
    {
        if (value == null)
        {
            return;
        }

        NbtElement element = null;

        if (value instanceof INBTCompound)
        {
            element = ((INBTCompound) value).getNbtCompound();
        }
        else if (value instanceof INBTList)
        {
            element = ((INBTList) value).getNbtList();
        }

        if (element == null)
        {
            return;
        }

        element = coerceElement(element.copy());

        if (element == null)
        {
            return;
        }

        int position = Math.max(0, Math.min(index, this.list.size()));

        this.list.add(position, element);
    }

    @Override
    public boolean contains(INBT value)
    {
        return this.indexOf(value) >= 0;
    }

    @Override
    public int indexOf(INBT value)
    {
        NbtElement target = rawElement(value);

        if (target == null)
        {
            return -1;
        }

        for (int i = 0; i < this.list.size(); i++)
        {
            if (this.list.get(i).equals(target))
            {
                return i;
            }
        }

        return -1;
    }

    private static NbtElement rawElement(INBT value)
    {
        if (value instanceof INBTCompound)
        {
            return ((INBTCompound) value).getNbtCompound();
        }
        else if (value instanceof INBTList)
        {
            return ((INBTList) value).getNbtList();
        }

        return null;
    }

    @Override
    public INBT get(int index)
    {
        if (index < 0 || index >= this.list.size())
        {
            return null;
        }

        NbtElement element = this.list.get(index);

        if (element instanceof net.minecraft.nbt.NbtCompound)
        {
            return new ScriptNBTCompound((net.minecraft.nbt.NbtCompound) element);
        }
        else if (element instanceof NbtList)
        {
            return new ScriptNBTList((NbtList) element);
        }

        return null;
    }

    @Override
    public Object getValue(int index)
    {
        if (index < 0 || index >= this.list.size())
        {
            return null;
        }

        return toJavaValue(this.list.get(index));
    }

    @Override
    public void addValue(Object value)
    {
        NbtElement element = mchorse.mappet.api.scripts.code.ScriptFactory.toNbtElement(value);

        if (element == null)
        {
            return;
        }

        element = coerceElement(element);

        if (element != null)
        {
            this.list.add(element);
        }
    }

    private NbtElement coerceElement(NbtElement element)
    {
        int heldType = this.list.getHeldType();
        int elementType = element.getType();

        if (heldType == 0 || heldType == elementType)
        {
            return element;
        }

        if (isNumeric(heldType) && isNumeric(elementType))
        {
            return convertNumber(element, heldType);
        }

        return null;
    }

    @Override
    public Object[] toArray()
    {
        Object[] array = new Object[this.list.size()];

        for (int i = 0; i < this.list.size(); i++)
        {
            array[i] = toJavaValue(this.list.get(i));
        }

        return array;
    }

    private static Object toJavaValue(NbtElement element)
    {
        if (element instanceof NbtString)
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
        else if (element instanceof net.minecraft.nbt.NbtCompound)
        {
            return new ScriptNBTCompound((net.minecraft.nbt.NbtCompound) element);
        }
        else if (element instanceof NbtList)
        {
            return new ScriptNBTList((NbtList) element);
        }

        return element;
    }
}