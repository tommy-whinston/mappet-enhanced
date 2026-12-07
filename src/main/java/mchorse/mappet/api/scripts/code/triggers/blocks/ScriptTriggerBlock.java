package mchorse.mappet.api.scripts.code.triggers.blocks;

import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.AbstractTriggerBlock;

public class ScriptTriggerBlock<T extends AbstractTriggerBlock> implements IScriptTriggerBlock
{
    protected T triggerBlock;

    public ScriptTriggerBlock(T triggerBlock)
    {
        this.triggerBlock = triggerBlock;
    }

    @Override
    public T getTriggerBlock()
    {
        return this.triggerBlock;
    }

    @Override
    public boolean isEmpty()
    {
        return this.triggerBlock.isEmpty();
    }
}
