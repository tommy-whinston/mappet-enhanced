package mchorse.mappet.api.triggers.blocks;

import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.Target;
import mchorse.mappet.api.utils.TargetMode;
import mchorse.mappet.entities.EntityNpc;
import mchorse.metamorph.api.MorphAPI;
import mchorse.metamorph.api.MorphManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class MorphTriggerBlock extends AbstractTriggerBlock
{
    public Target target = new Target(TargetMode.SUBJECT);
    public NbtCompound morph;

    @Override
    @Environment(EnvType.CLIENT)
    public String stringify()
    {
        if (this.morph == null)
        {
            return I18n.translate("mappet.gui.triggers.morph.demorph");
        }

        return I18n.translate("mappet.gui.triggers.morph.morph", this.morph.getString("Name"));
    }

    @Override
    public void trigger(DataContext context)
    {
        Entity entity = this.target.getEntity(context);

        if (entity instanceof ServerPlayerEntity)
        {
            ServerPlayerEntity player = (ServerPlayerEntity) entity;

            if (this.morph == null)
            {
                MorphAPI.demorph(player);
            }
            else
            {
                MorphAPI.morph(player, MorphManager.INSTANCE.morphFromNBT(this.morph), true);
            }
        }
        else if (entity instanceof EntityNpc)
        {
            EntityNpc npc = (EntityNpc) entity;

            npc.setMorph(MorphManager.INSTANCE.morphFromNBT(this.morph));
            npc.sendNpcStateChangePacket();
        }
    }

    @Override
    public boolean isEmpty()
    {
        return this.morph == null;
    }

    @Override
    protected void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.put("Target", this.target.serializeNBT());

        if (this.morph != null)
        {
            tag.put("Morph", this.morph);
        }
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("Target"))
        {
            this.target.deserializeNBT(tag.getCompound("Target"));
        }

        this.morph = null;

        if (tag.contains("Morph"))
        {
            this.morph = tag.getCompound("Morph");
        }
    }
}