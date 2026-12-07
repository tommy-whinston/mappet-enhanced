package mchorse.mappet.api.scripts.code.triggers.blocks;

import mchorse.mappet.api.scripts.user.triggers.blocks.IScriptMorphTriggerBlock;
import mchorse.mappet.api.triggers.blocks.MorphTriggerBlock;
import mchorse.mappet.api.utils.TargetMode;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;

public class ScriptMorphTriggerBlock extends ScriptTriggerBlock<MorphTriggerBlock> implements IScriptMorphTriggerBlock
{
    public ScriptMorphTriggerBlock(MorphTriggerBlock triggerBlock)
    {
        super(triggerBlock);
    }

    @Override
    public AbstractMorph getMorph()
    {
        return MorphManager.INSTANCE.morphFromNBT(this.triggerBlock.morph);
    }

    @Override
    public void setMorph(AbstractMorph morph)
    {
        this.triggerBlock.morph = morph == null ? null : morph.toNBT();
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
    public String getSelector()
    {
        return this.triggerBlock.target.selector;
    }

    @Override
    public void setSelector(String selector)
    {
        this.triggerBlock.target.selector = selector;
    }
}
