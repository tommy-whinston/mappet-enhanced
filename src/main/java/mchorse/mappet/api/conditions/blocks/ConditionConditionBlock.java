package mchorse.mappet.api.conditions.blocks;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ConditionConditionBlock extends AbstractConditionBlock
{
    public Condition condition = new Condition(false);

    @Override
    public boolean evaluateBlock(DataContext context)
    {
        return this.condition.execute(context);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public String stringify()
    {
        return I18n.translate("mappet.gui.conditions.condition.string", this.condition.blocks.size());
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.put("Condition", this.condition.serializeNBT());
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.condition.deserializeNBT(tag.getCompound("Condition"));
    }
}