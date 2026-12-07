package mchorse.mappet.api.scripts.user.triggers.blocks;

import mchorse.metamorph.api.morphs.AbstractMorph;

public interface IScriptMorphTriggerBlock extends IScriptTriggerBlock
{
    AbstractMorph getMorph();

    void setMorph(AbstractMorph morph);

    String getTarget();

    void setTarget(String target);

    String getSelector();

    void setSelector(String selector);
}
