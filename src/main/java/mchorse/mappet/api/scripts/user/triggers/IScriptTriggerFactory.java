package mchorse.mappet.api.scripts.user.triggers;

import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptCommandTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptItemTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptMorphTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptScriptTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptSoundTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptStateTriggerBlock;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptTriggerBlock;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;

public interface IScriptTriggerFactory
{
    IScriptTrigger createTrigger();

    IScriptTrigger createTrigger(Trigger trigger);

    IScriptCommandTriggerBlock createCommandTriggerBlock();

    IScriptCommandTriggerBlock createCommandTriggerBlock(mchorse.mappet.api.triggers.blocks.CommandTriggerBlock block);

    IScriptItemTriggerBlock createItemTriggerBlock();

    IScriptItemTriggerBlock createItemTriggerBlock(mchorse.mappet.api.triggers.blocks.ItemTriggerBlock block);

    IScriptMorphTriggerBlock createMorphTriggerBlock();

    IScriptMorphTriggerBlock createMorphTriggerBlock(mchorse.mappet.api.triggers.blocks.MorphTriggerBlock block);

    IScriptScriptTriggerBlock createScriptTriggerBlock();

    IScriptScriptTriggerBlock createScriptTriggerBlock(mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock block);

    IScriptSoundTriggerBlock createSoundTriggerBlock();

    IScriptSoundTriggerBlock createSoundTriggerBlock(mchorse.mappet.api.triggers.blocks.SoundTriggerBlock block);

    IScriptStateTriggerBlock createStateTriggerBlock();

    IScriptStateTriggerBlock createStateTriggerBlock(mchorse.mappet.api.triggers.blocks.StateTriggerBlock block);

    IScriptTriggerBlock createTriggerBlock(AbstractTriggerBlock block);
}
