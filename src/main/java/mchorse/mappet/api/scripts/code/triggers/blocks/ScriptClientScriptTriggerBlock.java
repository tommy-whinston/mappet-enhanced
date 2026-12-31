package mchorse.mappet.api.scripts.code.triggers.blocks;

import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptClientScriptTriggerBlock;
import mchorse.mappet.api.triggers.blocks.ClientScriptTriggerBlock;

public class ScriptClientScriptTriggerBlock extends ScriptScriptTriggerBlock implements IScriptClientScriptTriggerBlock
{
    public ScriptClientScriptTriggerBlock(ClientScriptTriggerBlock triggerBlock)
    {
        super(triggerBlock);
    }
}
