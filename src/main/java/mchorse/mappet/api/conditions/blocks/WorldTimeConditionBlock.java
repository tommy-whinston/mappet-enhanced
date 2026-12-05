package mchorse.mappet.api.conditions.blocks;

import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.utils.EnumUtils;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class WorldTimeConditionBlock extends AbstractConditionBlock
{
    public TimeCheck check = TimeCheck.DAY;
    public int min;
    public int max = 24000;

    public WorldTimeConditionBlock()
    {}

    @Override
    public boolean evaluateBlock(DataContext context)
    {
        long time = context.world.getTimeOfDay();

        if (this.check == TimeCheck.DAY)
        {
            return time % 24000 < 12000;
        }
        else if (this.check == TimeCheck.NIGHT)
        {
            return time % 24000 >= 12000;
        }
        else if (this.check == TimeCheck.RANGE)
        {
            return time % 24000 >= this.min && time % 24000 <= this.max;
        }

        return false;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public String stringify()
    {
        String label = this.check.stringify();

        if (this.check == TimeCheck.RANGE)
        {
            label += " " + this.min + "-" + this.max;
        }

        return label;
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("Check", this.check.ordinal());
        tag.putInt("Min", this.min);
        tag.putInt("Max", this.max);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.check = EnumUtils.getValue(tag.getInt("Check"), TimeCheck.values(), TimeCheck.DAY);
        this.min = tag.getInt("Min");
        this.max = tag.getInt("Max");
    }

    public static enum TimeCheck
    {
        DAY, NIGHT, RANGE;

        @Environment(EnvType.CLIENT)
        public String stringify()
        {
            return I18n.translate(this.getKey());
        }

        public String getKey()
        {
            return "mappet.gui.conditions.world_time.types." + this.name().toLowerCase();
        }
    }
}