package mchorse.mappet.api.triggers.blocks;

import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class StringTriggerBlock extends AbstractTriggerBlock
{
    public String string = "";

    public StringTriggerBlock()
    {}

    public StringTriggerBlock(String string)
    {
        this.string = string;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public String stringify()
    {
        if (this.string.isEmpty())
        {
            return super.stringify();
        }

        return this.string;
    }

    @Override
    public boolean isEmpty()
    {
        return this.string.isEmpty();
    }

    @Override
    protected void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putString(this.getKey(), this.string);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.string = tag.getString(this.getKey());
    }

    protected abstract String getKey();
}