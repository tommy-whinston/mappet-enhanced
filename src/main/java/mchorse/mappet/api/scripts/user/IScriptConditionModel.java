package mchorse.mappet.api.scripts.user;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.conditions.Condition;
import mchorse.metamorph.api.morphs.AbstractMorph;

public interface IScriptConditionModel
{
    AbstractMorph getMorph();

    void setMorph(AbstractMorph morph);

    Checker getChecker();

    void setChecker(Checker checker);
}
