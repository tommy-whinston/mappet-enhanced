package mchorse.mappet.api.scripts.user.triggers;

import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptClientScriptTriggerBlock;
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

    /** Create a trigger from an NBT compound produced by {@link IScriptTrigger#toNBT()}. */
    IScriptTrigger createTrigger(INBTCompound tag);

    IScriptCommandTriggerBlock createCommandTriggerBlock();

    IScriptCommandTriggerBlock createCommandTriggerBlock(mchorse.mappet.api.triggers.blocks.CommandTriggerBlock block);

    IScriptItemTriggerBlock createItemTriggerBlock();

    IScriptItemTriggerBlock createItemTriggerBlock(mchorse.mappet.api.triggers.blocks.ItemTriggerBlock block);

    IScriptMorphTriggerBlock createMorphTriggerBlock();

    IScriptMorphTriggerBlock createMorphTriggerBlock(mchorse.mappet.api.triggers.blocks.MorphTriggerBlock block);

    IScriptScriptTriggerBlock createScriptTriggerBlock();

    IScriptScriptTriggerBlock createScriptTriggerBlock(mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock block);

    /** Create a client-only script trigger block. */
    IScriptClientScriptTriggerBlock createClientScriptTriggerBlock();

    /** Wrap an existing client-only script trigger block. */
    IScriptClientScriptTriggerBlock createClientScriptTriggerBlock(mchorse.mappet.api.triggers.blocks.ClientScriptTriggerBlock block);

    IScriptSoundTriggerBlock createSoundTriggerBlock();

    IScriptSoundTriggerBlock createSoundTriggerBlock(mchorse.mappet.api.triggers.blocks.SoundTriggerBlock block);

    IScriptStateTriggerBlock createStateTriggerBlock();

    IScriptStateTriggerBlock createStateTriggerBlock(mchorse.mappet.api.triggers.blocks.StateTriggerBlock block);

    /** Create a trigger block by registered type ID (e.g. "script", "client_script", "command"). */
    IScriptTriggerBlock createTriggerBlock(String type);

    IScriptTriggerBlock createTriggerBlock(AbstractTriggerBlock block);
}
