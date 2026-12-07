package mchorse.mappet.api.scripts.user.triggers;

import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptTriggerBlock;
import mchorse.mappet.api.triggers.Trigger;

import java.util.List;

/**
 * Script wrapper around a Mappet trigger.
 */
public interface IScriptTrigger
{
    Trigger getTrigger();

    List<IScriptTriggerBlock> getBlocks();

    void setBlocks(List<IScriptTriggerBlock> blocks);

    void remove(int index);

    void add(IScriptTriggerBlock block);

    IScriptTriggerBlock get(int index);

    void set(int index, IScriptTriggerBlock block);

    boolean isEmpty();
}
