package mchorse.mappet.api.scripts.code.triggers.blocks;

import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptCommandTriggerBlock;
import mchorse.mappet.api.triggers.blocks.CommandTriggerBlock;

public class ScriptCommandTriggerBlock extends ScriptStringTriggerBlock<CommandTriggerBlock> implements IScriptCommandTriggerBlock
{
    public ScriptCommandTriggerBlock(CommandTriggerBlock triggerBlock)
    {
        super(triggerBlock);
    }
}
