package mchorse.mappet.api.scripts.user.triggers.blocks;

import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;

public interface IScriptTriggerBlock
{
    AbstractTriggerBlock getTriggerBlock();

    boolean isEmpty();

    /** Get trigger block execution frequency. */
    int getFrequency();

    /** Set trigger block execution frequency. */
    void setFrequency(int frequency);

    /** Get registered trigger block type ID (e.g. "script", "client_script", "command", "state"). */
    String getType();

    /** Create a deep copy of this trigger block wrapped into a new script object. */
    IScriptTriggerBlock copy();
}
