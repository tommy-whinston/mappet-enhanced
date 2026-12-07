package mchorse.mappet.api.scripts.code.triggers.blocks;

import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptStateTriggerBlock;
import mchorse.mappet.api.triggers.blocks.StateTriggerBlock;
import mchorse.mappet.api.utils.TargetMode;

public class ScriptStateTriggerBlock extends ScriptStringTriggerBlock<StateTriggerBlock> implements IScriptStateTriggerBlock
{
    public ScriptStateTriggerBlock(StateTriggerBlock triggerBlock)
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
    public Object getValue()
    {
        return this.triggerBlock.value;
    }

    @Override
    public void setValue(Object value)
    {
        this.triggerBlock.value = value;
    }

    @Override
    public String getMode()
    {
        return this.triggerBlock.mode.name();
    }

    @Override
    public void setMode(String mode)
    {
        this.triggerBlock.mode = StateTriggerBlock.StateMode.valueOf(mode.toUpperCase());
    }
}
