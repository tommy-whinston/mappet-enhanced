package mchorse.mappet.api.scripts.user.triggers;

import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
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

    /** Number of trigger blocks. */
    int size();

    /** Remove all trigger blocks. */
    void clear();

    /** Create a deep copy of this trigger. */
    IScriptTrigger copy();

    /** Serialize this trigger into an NBT compound. */
    INBTCompound toNBT();

    /** Load trigger blocks from an NBT compound, replacing existing ones. */
    void fromNBT(INBTCompound tag);

    /** Execute this trigger using the context of given script event. */
    void trigger(IScriptEvent event);

    /** Execute this trigger with given entity as subject. */
    void trigger(IScriptEntity target);

    /** Execute this trigger with given entities as subject and object. */
    void trigger(IScriptEntity target, IScriptEntity object);
}
