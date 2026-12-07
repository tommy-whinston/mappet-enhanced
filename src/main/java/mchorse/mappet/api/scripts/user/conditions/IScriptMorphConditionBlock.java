package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptTargetConditionBlock;
import mchorse.metamorph.api.morphs.AbstractMorph;

public interface IScriptMorphConditionBlock extends IScriptTargetConditionBlock
{
    boolean isOnlyName();

    void setOnlyName(boolean onlyName);

    AbstractMorph getMorph();

    void setMorph(AbstractMorph morph);
}
