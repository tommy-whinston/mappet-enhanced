package mchorse.mappet.api.scripts.code.triggers.blocks;

import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptStringTriggerBlock;
import mchorse.mappet.api.triggers.blocks.StringTriggerBlock;

public class ScriptStringTriggerBlock<T extends StringTriggerBlock> extends ScriptTriggerBlock<T> implements IScriptStringTriggerBlock
{
    public ScriptStringTriggerBlock(T triggerBlock)
    {
        super(triggerBlock);
    }

    @Override
    public String getString()
    {
        return this.triggerBlock.string;
    }

    @Override
    public void setString(String string)
    {
        this.triggerBlock.string = string;
    }
}
