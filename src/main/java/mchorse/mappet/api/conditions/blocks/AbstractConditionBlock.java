package mchorse.mappet.api.conditions.blocks;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.utils.AbstractBlock;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.nbt.NbtCompound;

public abstract class AbstractConditionBlock extends AbstractBlock
{
    public boolean not;
    public boolean or;

    public boolean evaluate(DataContext context)
    {
        boolean result = this.evaluateBlock(context);

        return this.not != result;
    }

    protected abstract boolean evaluateBlock(DataContext context);

    @Override
    protected void serializeNBT(NbtCompound tag)
    {
        tag.putBoolean("Not", this.not);
        tag.putBoolean("Or", this.or);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.not = tag.getBoolean("Not");
        this.or = tag.getBoolean("Or");
    }

    public NbtCompound toNBT(){
        NbtCompound tag = new NbtCompound();
        this.serializeNBT(tag);
        return tag;
    }

    @Override
    public String toString(){
        return "AbstractConditionBlock[type:"+CommonProxy.getConditionBlocks().getType(this)+"]";
    }
}