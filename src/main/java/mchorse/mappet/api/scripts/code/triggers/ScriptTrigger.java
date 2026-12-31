package mchorse.mappet.api.scripts.code.triggers;

import mchorse.mappet.api.scripts.code.ScriptEvent;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptClientScriptTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptCommandTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptItemTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptMorphTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptScriptTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptSoundTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptStateTriggerBlock;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptTriggerBlock;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ClientScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.CommandTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ItemTriggerBlock;
import mchorse.mappet.api.triggers.blocks.MorphTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.SoundTriggerBlock;
import mchorse.mappet.api.triggers.blocks.StateTriggerBlock;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;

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

    @Override
    public int size()
    {
        return this.trigger.blocks.size();
    }

    @Override
    public void clear()
    {
        this.trigger.blocks.clear();
        this.trigger.recalculateEmpty();
    }

    @Override
    public IScriptTrigger copy()
    {
        Trigger copy = new Trigger();

        copy.copy(this.trigger);

        return new ScriptTrigger(copy);
    }

    @Override
    public INBTCompound toNBT()
    {
        return new ScriptNBTCompound(this.trigger.serializeNBT());
    }

    @Override
    public void fromNBT(INBTCompound tag)
    {
        this.trigger.deserializeNBT(tag == null ? new NbtCompound() : tag.getNbtCompound());
    }

    @Override
    public void trigger(IScriptEvent event)
    {
        if (event instanceof ScriptEvent)
        {
            DataContext context = ((ScriptEvent) event).getDataContext();

            if (context != null)
            {
                this.trigger.trigger(context);

                return;
            }
        }

        if (event != null)
        {
            IScriptEntity target = event.getSubject();
            IScriptEntity object = event.getObject();

            if (target != null || object != null)
            {
                this.trigger(target, object);
            }
        }
    }

    @Override
    public void trigger(IScriptEntity target)
    {
        this.trigger(target, null);
    }

    @Override
    public void trigger(IScriptEntity target, IScriptEntity object)
    {
        Entity targetEntity = target == null ? null : target.getMinecraftEntity();
        Entity objectEntity = object == null ? null : object.getMinecraftEntity();

        if (targetEntity != null)
        {
            DataContext context = objectEntity != null ? new DataContext(targetEntity, objectEntity) : new DataContext(targetEntity);

            this.trigger.trigger(context);
        }
        else if (objectEntity != null)
        {
            this.trigger.trigger(new DataContext(objectEntity));
        }
    }

    public static IScriptTriggerBlock createTriggerBlock(AbstractTriggerBlock block)
    {
        IScriptTriggerBlock registered = mchorse.mappet.api.integration.ScriptExtensions.findTriggerBlockWrapper(block);

        if (registered != null)
        {
            return registered;
        }

        if (block instanceof CommandTriggerBlock)
        {
            return new ScriptCommandTriggerBlock((CommandTriggerBlock) block);
        }

        if (block instanceof ClientScriptTriggerBlock)
        {
            return new ScriptClientScriptTriggerBlock((ClientScriptTriggerBlock) block);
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
