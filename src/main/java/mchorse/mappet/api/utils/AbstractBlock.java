package mchorse.mappet.api.utils;

import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.compat.INBTSerializable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class AbstractBlock implements INBTSerializable<NbtCompound>
{
    @Environment(EnvType.CLIENT)
    public abstract String stringify();

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        this.serializeNBT(tag);

        return tag;
    }

    protected abstract void serializeNBT(NbtCompound tag);
}