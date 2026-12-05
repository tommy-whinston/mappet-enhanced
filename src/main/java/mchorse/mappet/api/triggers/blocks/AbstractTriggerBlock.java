package mchorse.mappet.api.triggers.blocks;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.utils.AbstractBlock;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class AbstractTriggerBlock extends AbstractBlock
{
    public int frequency = 1;

    private int tick;

    @Override
    @Environment(EnvType.CLIENT)
    public String stringify()
    {
        return I18n.translate("mappet.gui.trigger_types." + CommonProxy.getTriggerBlocks().getType(this));
    }

    public void triggerWithFrequency(DataContext context)
    {
        this.tick += 1;

        if (this.tick > 0 && this.tick % Math.max(this.frequency, 1) == 0)
        {
            this.trigger(context);
            this.tick = 0;
        }
    }

    public abstract void trigger(DataContext context);

    public abstract boolean isEmpty();

    @Override
    protected void serializeNBT(NbtCompound tag)
    {
        tag.putInt("Frequency", this.frequency);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        /* Backward compatibility with rc3 and below */
        if (tag.contains("Delay"))
        {
            tag.put("Frequency", tag.get("Delay"));
        }

        this.frequency = tag.getInt("Frequency");
    }

    public NbtCompound toNBT()
    {
        NbtCompound tag = new NbtCompound();
        this.serializeNBT(tag);
        return tag;
    }
}