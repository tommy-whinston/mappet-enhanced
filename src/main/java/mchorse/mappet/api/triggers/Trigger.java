package mchorse.mappet.api.triggers;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;
import mchorse.mappet.api.triggers.blocks.CommandTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.SoundTriggerBlock;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import mchorse.mappet.compat.Constants;
import mchorse.mappet.compat.INBTSerializable;

import java.util.ArrayList;
import java.util.List;

public class Trigger implements INBTSerializable<NbtCompound>
{
    public Trigger(){

    }

    public Trigger(List<AbstractTriggerBlock> blocks)
    {
        this.blocks.addAll(blocks);

        this.recalculateEmpty();
    }

    public final List<AbstractTriggerBlock> blocks = new ArrayList<AbstractTriggerBlock>();

    /**
     * A trigger without blocks has nothing to run, so it starts out empty.
     * Anything that edits {@link #blocks} directly must call
     * {@link #recalculateEmpty()} afterwards.
     */
    private boolean empty = true;

    public void copy(Trigger trigger)
    {
        this.blocks.clear();

        for (AbstractTriggerBlock block : trigger.blocks)
        {
            String type = CommonProxy.getTriggerBlocks().getType(block);
            AbstractTriggerBlock newBlock = CommonProxy.getTriggerBlocks().create(type);

            if (newBlock == null)
            {
                continue;
            }

            newBlock.deserializeNBT(block.serializeNBT());

            this.blocks.add(newBlock);
        }

        this.recalculateEmpty();
    }

    public void recalculateEmpty()
    {
        this.empty = true;

        for (AbstractTriggerBlock block : this.blocks)
        {
            if (!block.isEmpty())
            {
                this.empty = false;
            }
        }
    }

    public void trigger(LivingEntity target)
    {
        this.trigger(new DataContext(target));
    }

    public void trigger(LivingEntity target, Entity entity)
    {
        this.trigger(new DataContext(target, entity));
    }

    public void trigger(DataContext context)
    {
        /* Nothing to run: skip before touching the block list at all. Callers
         * that build a DataContext should check isEmpty() themselves, this is
         * the safety net for the ones that cannot. */
        if (this.empty)
        {
            return;
        }

        for (AbstractTriggerBlock block : this.blocks)
        {
            if (context.isCanceled())
            {
                return;
            }

            try
            {
                block.triggerWithFrequency(context);
            }
            catch (Exception e)
            {
                /* A malformed trigger must not crash the server tick or the
                 * network handler that fired it. */
                String message = "Trigger block " + block.getClass().getSimpleName() + " failed: " + e;

                Mappet.LOGGER.error(message, e);

                if (Mappet.logger != null)
                {
                    Mappet.logger.error(message);
                }
            }
        }
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();
        NbtList blocks = new NbtList();

        for (AbstractTriggerBlock block : this.blocks)
        {
            NbtCompound blockTag = block.serializeNBT();

            if (CommonProxy.getTriggerBlocks() == null)
            {
                continue;
            }

            blockTag.putString("Type", CommonProxy.getTriggerBlocks().getType(block));
            blocks.add(blockTag);
        }

        tag.put("Blocks", blocks);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.blocks.clear();

        /* Backward compatibility with alpha and beta builds */
        if (tag.contains("Sound"))
        {
            this.blocks.add(new SoundTriggerBlock(tag.getString("Sound")));
        }
        if (tag.contains("Command"))
        {
            this.blocks.add(new CommandTriggerBlock(tag.getString("Command")));
        }
        if (tag.contains("Script"))
        {
            this.blocks.add(new ScriptTriggerBlock(tag.getString("Script"), tag.getString("ScriptFunction")));
        }

        if (tag.contains("Blocks") && CommonProxy.getTriggerBlocks() != null)
        {
            NbtList blocks = tag.getList("Blocks", Constants.NBT.TAG_COMPOUND);

            for (int i = 0; i < blocks.size(); i++)
            {
                NbtCompound blockTag = blocks.getCompound(i);
                AbstractTriggerBlock block = CommonProxy.getTriggerBlocks().create(blockTag.getString("Type"));

                if (block != null)
                {
                    block.deserializeNBT(blockTag);
                    this.blocks.add(block);
                }
            }
        }

        this.recalculateEmpty();
    }

    public boolean isEmpty()
    {
        return this.empty;
    }
}