package mchorse.mappet.api.scripts.code.triggers.blocks;

import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptDataTriggerBlock;
import mchorse.mappet.api.triggers.blocks.DataTriggerBlock;

public class ScriptDataTriggerBlock<T extends DataTriggerBlock> extends ScriptStringTriggerBlock<T> implements IScriptDataTriggerBlock
{
    public ScriptDataTriggerBlock(T triggerBlock)
    {
        super(triggerBlock);
    }

    @Override
    public String getData()
    {
        return this.triggerBlock.customData;
    }

    @Override
    public void setData(String data)
    {
        this.triggerBlock.customData = data;
    }
}
