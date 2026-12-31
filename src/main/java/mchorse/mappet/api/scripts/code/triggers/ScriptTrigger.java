package mchorse.mappet.api.scripts.code.triggers;

import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptCommandTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptItemTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptMorphTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptScriptTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptSoundTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptStateTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptTriggerBlock;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;
import mchorse.mappet.api.triggers.blocks.CommandTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ItemTriggerBlock;
import mchorse.mappet.api.triggers.blocks.MorphTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.SoundTriggerBlock;
import mchorse.mappet.api.triggers.blocks.StateTriggerBlock;

import java.util.ArrayList;
import java.util.List;

public class ScriptTrigger implements IScriptTrigger
{
    private final Trigger trigger;

    public ScriptTrigger()
    {
        this(new Trigger());
    }

    public ScriptTrigger(Trigger trigger)
    {
        this.trigger = trigger == null ? new Trigger() : trigger;
    }

    @Override
    public Trigger getTrigger()
    {
        return this.trigger;
    }

    @Override
    public List<IScriptTriggerBlock> getBlocks()
    {
        List<IScriptTriggerBlock> blocks = new ArrayList<IScriptTriggerBlock>();

        for (AbstractTriggerBlock block : this.trigger.blocks)
        {
            blocks.add(createTriggerBlock(block));
        }

        return blocks;
    }

    @Override
    public void setBlocks(List<IScriptTriggerBlock> blocks)
    {
        this.trigger.blocks.clear();

        for (IScriptTriggerBlock block : blocks)
        {
            this.trigger.blocks.add(block.getTriggerBlock());
        }

        this.trigger.recalculateEmpty();
    }

    @Override
    public void remove(int index)
    {
        this.trigger.blocks.remove(index);
        this.trigger.recalculateEmpty();
    }

    @Override
    public void add(IScriptTriggerBlock block)
    {
        this.trigger.blocks.add(block.getTriggerBlock());
        this.trigger.recalculateEmpty();
    }

    @Override
    public IScriptTriggerBlock get(int index)
    {
        return createTriggerBlock(this.trigger.blocks.get(index));
    }

    @Override
    public void set(int index, IScriptTriggerBlock block)
    {
        this.trigger.blocks.set(index, block.getTriggerBlock());
        this.trigger.recalculateEmpty();
    }

    @Override
    public boolean isEmpty()
    {
        return this.trigger.isEmpty();
    }

    public static IScriptTriggerBlock createTriggerBlock(AbstractTriggerBlock block)
    {
        if (block instanceof CommandTriggerBlock)
        {
            return new ScriptCommandTriggerBlock((CommandTriggerBlock) block);
        }

        if (block instanceof mchorse.mappet.api.triggers.blocks.ClientScriptTriggerBlock)
        {
            return new ScriptScriptTriggerBlock((ScriptTriggerBlock) block);
        }

        if (block instanceof ScriptTriggerBlock)
        {
            return new ScriptScriptTriggerBlock((ScriptTriggerBlock) block);
        }

        if (block instanceof ItemTriggerBlock)
        {
            return new ScriptItemTriggerBlock((ItemTriggerBlock) block);
        }

        if (block instanceof MorphTriggerBlock)
        {
            return new ScriptMorphTriggerBlock((MorphTriggerBlock) block);
        }

        if (block instanceof SoundTriggerBlock)
        {
            return new ScriptSoundTriggerBlock((SoundTriggerBlock) block);
        }

        if (block instanceof StateTriggerBlock)
        {
            return new ScriptStateTriggerBlock((StateTriggerBlock) block);
        }

        return new mchorse.mappet.api.scripts.code.triggers.blocks.ScriptTriggerBlock<AbstractTriggerBlock>(block);
    }
}
