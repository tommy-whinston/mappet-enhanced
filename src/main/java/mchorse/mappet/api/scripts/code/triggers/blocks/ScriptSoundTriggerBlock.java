package mchorse.mappet.api.scripts.code.triggers.blocks;

import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptSoundTriggerBlock;
import mchorse.mappet.api.triggers.blocks.SoundTriggerBlock;
import mchorse.mappet.api.utils.TargetMode;

public class ScriptSoundTriggerBlock extends ScriptStringTriggerBlock<SoundTriggerBlock> implements IScriptSoundTriggerBlock
{
    public ScriptSoundTriggerBlock(SoundTriggerBlock triggerBlock)
    {
        super(triggerBlock);
    }

    @Override
    public String getTarget()
    {
        return this.triggerBlock.target.name();
    }

    @Override
    public void setTarget(String target)
    {
        this.triggerBlock.target = TargetMode.valueOf(target.toUpperCase());
    }
}
