package mchorse.mappet.api.scripts.code.triggers.blocks;

import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptItemTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ItemTriggerBlock;
import mchorse.mappet.api.utils.TargetMode;

public class ScriptItemTriggerBlock extends ScriptTriggerBlock<ItemTriggerBlock> implements IScriptItemTriggerBlock
{
    public ScriptItemTriggerBlock(ItemTriggerBlock triggerBlock)
    {
        super(triggerBlock);
    }

    @Override
    public String getTarget()
    {
        return this.triggerBlock.target.mode.name();
    }

    @Override
    public void setTarget(String target)
    {
        this.triggerBlock.target.mode = TargetMode.valueOf(target.toUpperCase());
    }

    @Override
    public String getMode()
    {
        return this.triggerBlock.mode.name();
    }

    @Override
    public void setMode(String mode)
    {
        this.triggerBlock.mode = ItemTriggerBlock.ItemMode.valueOf(mode.toUpperCase());
    }
}
