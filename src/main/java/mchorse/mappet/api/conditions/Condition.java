package mchorse.mappet.api.conditions;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import mchorse.mappet.compat.Constants;
import mchorse.mappet.compat.INBTSerializable;

import java.util.ArrayList;
import java.util.List;

public class Condition implements INBTSerializable<NbtCompound>
{
    public final List<AbstractConditionBlock> blocks = new ArrayList<AbstractConditionBlock>();

    private boolean defaultValue;

    public Condition(boolean defaultValue)
    {
        this.defaultValue = defaultValue;
    }

    public boolean getDefaultValue()
    {
        return this.defaultValue;
    }

    public void setDefaultValue(boolean defaultValue)
    {
        this.defaultValue = defaultValue;
    }

    /** Create a deep copy of this condition. */
    public Condition copy()
    {
        Condition copy = new Condition(this.defaultValue);

        copy.deserializeNBT(this.serializeNBT());

        return copy;
    }

    public boolean execute(DataContext context)
    {
        if (this.blocks.isEmpty())
        {
            return this.defaultValue;
        }

        boolean result = this.blocks.get(0).evaluate(context);

        for (int i = 1; i < this.blocks.size(); i++)
        {
            AbstractConditionBlock block = this.blocks.get(i);
            boolean value = block.evaluate(context);

            if (block.or)
            {
                result = result || value;
            }
            else
            {
                result = result && value;
            }
        }

        return result;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();
        NbtList blocks = new NbtList();

        for (AbstractConditionBlock block : this.blocks)
        {
            NbtCompound blockTag = block.serializeNBT();

            if (CommonProxy.getConditionBlocks() == null)
            {
                continue;
            }

            blockTag.putString("Type", CommonProxy.getConditionBlocks().getType(block));
            blocks.add(blockTag);
        }

        if (blocks.size() > 0)
        {
            tag.put("Blocks", blocks);
        }

        tag.putBoolean("Default", this.defaultValue);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        NbtList blocks = tag.getList("Blocks", Constants.NBT.TAG_COMPOUND);

        this.blocks.clear();

        if (tag.contains("Default"))
        {
            this.defaultValue = tag.getBoolean("Default");
        }

        if (CommonProxy.getConditionBlocks() == null)
        {
            return;
        }

        for (int i = 0; i < blocks.size(); i++)
        {
            NbtCompound blockTag = blocks.getCompound(i);
            AbstractConditionBlock block = CommonProxy.getConditionBlocks().create(blockTag.getString("Type"));

            if (block != null)
            {
                block.deserializeNBT(blockTag);
                this.blocks.add(block);
            }
        }
    }

    @Override
    public String toString()
    {
        String result = "mappet.condition[";
        for (AbstractConditionBlock block : this.blocks)
        {
            result += block.toString() + ",";
        }
        result += "]";
        return result;
    }
}