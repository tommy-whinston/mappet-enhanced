package mchorse.mappet.utils;

import mchorse.mappet.api.conditions.Checker;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.compat.INBTSerializable;

public class ConditionModel implements INBTSerializable<NbtCompound>
{
    public AbstractMorph morph;
    public Checker checker;

    public ConditionModel()
    {
        this.morph = this.getDefaultMorph();
        this.checker = new Checker();
    }

    public AbstractMorph getDefaultMorph()
    {
        NbtCompound tag = new NbtCompound();

        tag.putString("Name", "blockbuster.fred");

        return MorphManager.INSTANCE.morphFromNBT(tag);
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();
        tag.put("checker", this.checker.serializeNBT());
        NbtCompound morph = new NbtCompound();
        this.morph.toNBT(morph);
        tag.put("morph", morph);


        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound nbt)
    {
        this.checker.deserializeNBT(nbt.getCompound("checker"));
        this.morph = MorphManager.INSTANCE.morphFromNBT(nbt.getCompound("morph"));
    }

    @Override
    public String toString()
    {
        return "ConditionModel[morph_name:"+morph.name+",condition:"+checker.toString()+"]";
    }
}
