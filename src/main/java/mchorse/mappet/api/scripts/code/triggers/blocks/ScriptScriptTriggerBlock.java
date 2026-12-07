package mchorse.mappet.api.scripts.code.triggers.blocks;

import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ScriptTriggerBlock;

public class ScriptScriptTriggerBlock extends ScriptDataTriggerBlock<ScriptTriggerBlock> implements IScriptScriptTriggerBlock
{
    public ScriptScriptTriggerBlock(ScriptTriggerBlock triggerBlock)
    {
        super(triggerBlock);
    }

    @Override
    public String getFunction()
    {
        return this.triggerBlock.function;
    }

    @Override
    public void setFunction(String function)
    {
        this.triggerBlock.function = function;
    }

    @Override
    public String getInlineCode()
    {
        return this.triggerBlock.code;
    }

    @Override
    public void setInlineCode(String code)
    {
        this.triggerBlock.code = code;
    }

    @Override
    public boolean isInline()
    {
        return this.triggerBlock.inline;
    }

    @Override
    public void setInline(boolean inline)
    {
        this.triggerBlock.inline = inline;
    }
}
