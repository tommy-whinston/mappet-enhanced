package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.blocks.MorphConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptMorphConditionBlock;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;

public class ScriptMorphConditionBlock extends ScriptTargetConditionBlock<MorphConditionBlock> implements IScriptMorphConditionBlock
{
    public ScriptMorphConditionBlock(MorphConditionBlock block)
    {
        super(block);
    }

    @Override
    public boolean isOnlyName()
    {
        return this.conditionBlock.onlyName;
    }

    @Override
    public void setOnlyName(boolean onlyName)
    {
        this.conditionBlock.onlyName = onlyName;
    }

    @Override
    public AbstractMorph getMorph()
    {
        return MorphManager.INSTANCE.morphFromNBT(this.conditionBlock.morph);
    }

    @Override
    public void setMorph(AbstractMorph morph)
    {
        this.conditionBlock.morph = morph == null ? null : morph.toNBT();
    }
}
