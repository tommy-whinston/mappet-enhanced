package mchorse.mappet.api.triggers.blocks;

import mchorse.mappet.api.states.States;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.Target;
import mchorse.mappet.api.utils.TargetMode;
import mchorse.mappet.utils.EnumUtils;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import mchorse.mappet.compat.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class StateTriggerBlock extends StringTriggerBlock
{
    public Target target = new Target(TargetMode.GLOBAL);
    public StateMode mode = StateMode.SET;
    public Object value = 0D;

    @Override
    public void trigger(DataContext context)
    {
        States states = this.target.getStates(context);

        if (states == null)
        {
            return;
        }

        this.apply(states);
    }

    /** Apply this block's state operation to given states repository. */
    public void apply(States states)
    {
        if (states == null)
        {
            return;
        }

        Object value = normalizeValue(this.value);

        if (this.mode == StateMode.ADD)
        {
            if (value instanceof Number)
            {
                states.add(this.string, ((Number) value).doubleValue());
            }
        }
        else if (this.mode == StateMode.SET)
        {
            if (value instanceof Number)
            {
                states.setNumber(this.string, ((Number) value).doubleValue());
            }
            else if (value instanceof Boolean)
            {
                states.setBoolean(this.string, (Boolean) value);
            }
            else if (value instanceof String)
            {
                states.setString(this.string, (String) value);
            }
            else if (value instanceof List)
            {
                states.setArray(this.string, (List<?>) value);
            }
            else if (value instanceof Map)
            {
                states.setObject(this.string, (Map<?, ?>) value);
            }
        }
        else if (this.mode == StateMode.APPEND)
        {
            if (value != null)
            {
                List<Object> list = states.getArray(this.string);

                if (value instanceof List)
                {
                    for (Object item : (List<?>) value)
                    {
                        list.add(States.copyValue(item));
                    }
                }
                else
                {
                    list.add(States.copyValue(value));
                }

                states.setArray(this.string, list);
            }
        }
        else if (this.mode == StateMode.REMOVE_ELEMENT)
        {
            if (value == null || !states.isArray(this.string))
            {
                return;
            }

            List<Object> list = states.getArray(this.string);
            boolean changed = false;

            if (value instanceof List)
            {
                for (Object item : (List<?>) value)
                {
                    changed |= removeValue(list, item);
                }
            }
            else
            {
                changed = removeValue(list, value);
            }

            if (changed)
            {
                states.setArray(this.string, list);
            }
        }
        else
        {
            states.resetMasked(this.string);
        }
    }

    private static Object normalizeValue(Object value)
    {
        if (value instanceof NbtElement)
        {
            return States.valueFromNbt((NbtElement) value);
        }

        return value;
    }

    private static boolean removeValue(List<Object> list, Object value)
    {
        for (int i = 0; i < list.size(); i++)
        {
            if (Objects.equals(list.get(i), value) || (list.get(i) instanceof Number && value instanceof Number
                && Double.compare(((Number) list.get(i)).doubleValue(), ((Number) value).doubleValue()) == 0))
            {
                list.remove(i);

                return true;
            }
        }

        return false;
    }

    @Override
    protected String getKey()
    {
        return "State";
    }

    @Override
    protected void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.put("Target", this.target.serializeNBT());
        tag.putInt("Mode", this.mode.ordinal());

        Object value = normalizeValue(this.value);

        if (value instanceof Number)
        {
            tag.putDouble("Value", ((Number) value).doubleValue());
        }
        else if (value instanceof Boolean)
        {
            tag.putBoolean("Value", (Boolean) value);
        }
        else if (value instanceof String)
        {
            tag.putString("Value", (String) value);
        }
        else if (value instanceof List || value instanceof Map)
        {
            tag.put("Value", States.valueToNbt(value));
        }
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.target.deserializeNBT(tag.getCompound("Target"));
        this.mode = EnumUtils.getValue(tag.getInt("Mode"), StateMode.values(), StateMode.SET);
        this.value = 0D;

        if (tag.contains("Value", Constants.NBT.TAG_ANY_NUMERIC))
        {
            NbtElement element = tag.get("Value");

            if (element instanceof NbtByte)
            {
                this.value = ((NbtByte) element).byteValue() != 0;
            }
            else
            {
                this.value = tag.getDouble("Value");
            }
        }
        else if (tag.contains("Value", Constants.NBT.TAG_STRING))
        {
            this.value = tag.getString("Value");
        }
        else if (tag.contains("Value", Constants.NBT.TAG_LIST) || tag.contains("Value", Constants.NBT.TAG_COMPOUND))
        {
            this.value = States.valueFromNbt(tag.get("Value"));
        }
    }

    public static enum StateMode
    {
        ADD, SET, REMOVE, APPEND, REMOVE_ELEMENT
    }
}
