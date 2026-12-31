package mchorse.mappet.api.conditions;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.expressions.ExpressionManager;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.utils.EnumUtils;
import mchorse.mclib.math.IValue;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtString;
import mchorse.mappet.compat.Constants;
import mchorse.mappet.compat.INBTSerializable;

public class Checker implements INBTSerializable<NbtElement>
{
    public String expression = "";
    public Condition condition;
    public Mode mode = Mode.CONDITION;

    private IValue value;
    private boolean defaultValue;

    public Checker()
    {
        this(false);
    }

    public Checker(boolean defaultValue)
    {
        this.defaultValue = defaultValue;
        this.condition = new Condition(defaultValue);
    }

    public boolean getDefaultValue()
    {
        return this.defaultValue;
    }

    public void setDefaultValue(boolean defaultValue)
    {
        this.defaultValue = defaultValue;
    }

    public boolean check(DataContext data)
    {
        if (this.isEmpty())
        {
            return this.defaultValue;
        }

        if (this.mode == Mode.CONDITION)
        {
            return this.condition.execute(data);
        }

        if (this.value == null)
        {
            this.value = Mappet.expressions.parse(this.expression, this.defaultValue ? ExpressionManager.ONE : ExpressionManager.ZERO);
        }

        Mappet.expressions.set(data);

        return this.value.booleanValue();
    }

    public boolean isEmpty()
    {
        if (this.mode == Mode.CONDITION)
        {
            return this.condition.blocks.isEmpty();
        }

        return this.expression.isEmpty();
    }

    public void resetExpressionCache()
    {
        this.value = null;
    }

    public NbtCompound toNBT()
    {
        return (NbtCompound) this.serializeNBT();
    }

    @Override
    public NbtElement serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putInt("Mode", this.mode.ordinal());

        if (!this.expression.isEmpty())
        {
            tag.putString("Expression", this.expression);
        }

        tag.put("Condition", this.condition.serializeNBT());
        tag.putBoolean("Default", this.defaultValue);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtElement base)
    {
        if (base instanceof NbtCompound)
        {
            NbtCompound tag = (NbtCompound) base;

            this.value = null;

            if (tag.contains("Mode", Constants.NBT.TAG_ANY_NUMERIC))
            {
                this.mode = EnumUtils.getValue(tag.getInt("Mode"), Mode.values(), Mode.CONDITION);
            }

            if (tag.contains("Expression"))
            {
                this.expression = tag.getString("Expression");
            }

            if (tag.contains("Condition"))
            {
                this.condition.deserializeNBT(tag.getCompound("Condition"));
            }

            if (tag.contains("Default"))
            {
                this.defaultValue = tag.getBoolean("Default");
            }
        }
        else if (base instanceof NbtString)
        {
            this.value = null;
            this.expression = ((NbtString) base).asString();
            this.mode = Mode.EXPRESSION;
        }
    }

    public static enum Mode
    {
        EXPRESSION, CONDITION
    }

    @Override
    public String toString()
    {
        return "Checker[mode:"+mode+",condition:"+condition.toString()+"]";
    }
}