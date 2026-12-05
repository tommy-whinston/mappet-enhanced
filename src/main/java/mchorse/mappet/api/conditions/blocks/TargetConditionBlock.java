package mchorse.mappet.api.conditions.blocks;

import mchorse.mappet.api.utils.Target;
import mchorse.mappet.api.utils.TargetMode;
import net.minecraft.nbt.NbtCompound;

public abstract class TargetConditionBlock extends AbstractConditionBlock
{
    public String id = "";
    public Target target = new Target(this.getDefaultTarget());

    protected TargetMode getDefaultTarget()
    {
        return TargetMode.GLOBAL;
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putString("Id", this.id.trim());
        tag.copyFrom(this.target.serializeNBT());
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.id = tag.getString("Id");
        this.target.deserializeNBT(tag);
    }
}