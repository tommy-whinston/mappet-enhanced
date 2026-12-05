package mchorse.mappet.api.conditions.blocks;

import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.TargetMode;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.models.IMorphProvider;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.capabilities.morphing.Morphing;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.compat.Constants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class MorphConditionBlock extends TargetConditionBlock
{
    public NbtCompound morph;
    public boolean onlyName;

    private AbstractMorph compiledMorph;

    @Override
    protected TargetMode getDefaultTarget()
    {
        return TargetMode.PLAYER;
    }

    @Override
    protected boolean evaluateBlock(DataContext context)
    {
        Entity entity = this.target.getEntity(context);
        AbstractMorph morph = getMorph(entity);

        if (morph == null && this.morph == null)
        {
            return true;
        }

        if (morph == null || this.morph == null)
        {
            return false;
        }

        if (this.onlyName)
        {
            return morph.name.equals(this.morph.getString("Name"));
        }

        if (this.compiledMorph == null)
        {
            this.compiledMorph = MorphManager.INSTANCE.morphFromNBT(this.morph);
        }

        return morph.equals(this.compiledMorph);
    }

    private AbstractMorph getMorph(Entity entity)
    {
        AbstractMorph morph = null;

        if (entity instanceof IMorphProvider)
        {
            morph = ((IMorphProvider) entity).getMorph();
        }
        else if (entity instanceof PlayerEntity)
        {
            morph = Morphing.get((PlayerEntity) entity).getCurrentMorph();
        }

        return morph;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public String stringify()
    {
        if (this.morph == null)
        {
            return I18n.translate("mappet.gui.conditions.morph.no_morph");
        }

        return I18n.translate("mappet.gui.conditions.morph.string", this.morph.getString("Name"));
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        if (this.morph != null)
        {
            tag.put("Morph", this.morph);
        }

        tag.putBoolean("OnlyName", this.onlyName);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.morph = null;
        this.compiledMorph = null;

        if (tag.contains("Morph", Constants.NBT.TAG_COMPOUND))
        {
            this.morph = tag.getCompound("Morph");
        }

        this.onlyName = tag.getBoolean("OnlyName");
    }
}