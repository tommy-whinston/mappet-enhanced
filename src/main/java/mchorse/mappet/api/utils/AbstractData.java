package mchorse.mappet.api.utils;

import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.compat.INBTSerializable;

public abstract class AbstractData implements INBTSerializable<NbtCompound>, IID
{
    private String id;

    @Override
    public String getId()
    {
        return this.id;
    }

    @Override
    public void setId(String id)
    {
        this.id = id;
    }
}