package mchorse.mappet.api.scripts.user.triggers.blocks;

import mchorse.mappet.api.scripts.user.items.IScriptItemStack;

public interface IScriptItemTriggerBlock extends IScriptTriggerBlock
{
    String getTarget();

    void setTarget(String target);

    String getMode();

    void setMode(String mode);

    /** Get item stack given or taken by this block. */
    IScriptItemStack getItemStack();

    /** Set item stack given or taken by this block. */
    void setItemStack(IScriptItemStack stack);

    /** Whether item comparison ignores NBT data when taking items. */
    boolean isIgnoreNBT();

    /** Set whether item comparison ignores NBT data when taking items. */
    void setIgnoreNBT(boolean ignore);

    /** Get entity selector used in "selector" target mode. */
    String getSelector();

    /** Set entity selector used in "selector" target mode. */
    void setSelector(String selector);
}
