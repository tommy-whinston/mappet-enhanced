package mchorse.mappet.api.triggers.blocks;

import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.TargetMode;
import mchorse.mappet.utils.EnumUtils;
import mchorse.mappet.utils.WorldUtils;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;

public class SoundTriggerBlock extends StringTriggerBlock
{
    public TargetMode target = TargetMode.GLOBAL;

    public SoundTriggerBlock()
    {
        super();
    }

    public SoundTriggerBlock(String string)
    {
        super(string);
    }

    @Override
    public void trigger(DataContext context)
    {
        if (this.string.isEmpty())
        {
            return;
        }

        if (this.target == TargetMode.GLOBAL)
        {
            for (ServerPlayerEntity player : context.server.getPlayerManager().getPlayerList())
            {
                WorldUtils.playSound(player, this.string);
            }
        }
        else
        {
            PlayerEntity player = context.getPlayer();

            if (player instanceof ServerPlayerEntity)
            {
                WorldUtils.playSound((ServerPlayerEntity) player, this.string);
            }
        }
    }

    @Override
    protected String getKey()
    {
        return "Sound";
    }

    @Override
    protected void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("Target", this.target.ordinal());
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.target = EnumUtils.getValue(tag.getInt("Target"), TargetMode.values(), TargetMode.GLOBAL);
    }
}