package mchorse.mappet.api.scripts.code.triggers;

import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptCommandTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptItemTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptMorphTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptScriptTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptSoundTriggerBlock;
import mchorse.mappet.api.scripts.code.triggers.blocks.ScriptStateTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.api.scripts.user.triggers.IScriptTriggerFactory;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptCommandTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptItemTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptMorphTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptScriptTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptSoundTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptStateTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptTriggerBlock;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;
import mchorse.mappet.api.triggers.blocks.CommandTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ItemTriggerBlock;
import mchorse.mappet.api.triggers.blocks.MorphTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.SoundTriggerBlock;
import mchorse.mappet.api.triggers.blocks.StateTriggerBlock;

public class ScriptTriggerFactory implements IScriptTriggerFactory
{
    @Override
    public IScriptTrigger createTrigger()
    {
        return new ScriptTrigger();
    }

    @Override
    public IScriptTrigger createTrigger(Trigger trigger)
    {
        return new ScriptTrigger(trigger);
    }

    @Override
    public IScriptCommandTriggerBlock createCommandTriggerBlock()
    {
        return new ScriptCommandTriggerBlock(new CommandTriggerBlock());
    }

    @Override
    public IScriptCommandTriggerBlock createCommandTriggerBlock(CommandTriggerBlock block)
    {
        return new ScriptCommandTriggerBlock(block);
    }

    @Override
    public IScriptItemTriggerBlock createItemTriggerBlock()
    {
        return new ScriptItemTriggerBlock(new ItemTriggerBlock());
    }

    @Override
    public IScriptItemTriggerBlock createItemTriggerBlock(ItemTriggerBlock block)
    {
        return new ScriptItemTriggerBlock(block);
    }

    @Override
    public IScriptMorphTriggerBlock createMorphTriggerBlock()
    {
        return new ScriptMorphTriggerBlock(new MorphTriggerBlock());
    }

    @Override
    public IScriptMorphTriggerBlock createMorphTriggerBlock(MorphTriggerBlock block)
    {
        return new ScriptMorphTriggerBlock(block);
    }

    @Override
    public IScriptScriptTriggerBlock createScriptTriggerBlock()
    {
        return new ScriptScriptTriggerBlock(new ScriptTriggerBlock());
    }

    @Override
    public IScriptScriptTriggerBlock createScriptTriggerBlock(ScriptTriggerBlock block)
    {
        return new ScriptScriptTriggerBlock(block);
    }

    @Override
    public IScriptSoundTriggerBlock createSoundTriggerBlock()
    {
        return new ScriptSoundTriggerBlock(new SoundTriggerBlock());
    }

    @Override
    public IScriptSoundTriggerBlock createSoundTriggerBlock(SoundTriggerBlock block)
    {
        return new ScriptSoundTriggerBlock(block);
    }

    @Override
    public IScriptStateTriggerBlock createStateTriggerBlock()
    {
        return new ScriptStateTriggerBlock(new StateTriggerBlock());
    }

    @Override
    public IScriptStateTriggerBlock createStateTriggerBlock(StateTriggerBlock block)
    {
        return new ScriptStateTriggerBlock(block);
    }

    @Override
    public IScriptTriggerBlock createTriggerBlock(AbstractTriggerBlock block)
    {
        return ScriptTrigger.createTriggerBlock(block);
    }
}
