package mchorse.mappet.api.scripts.user;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.metamorph.api.morphs.AbstractMorph;

public interface IScriptConditionModel
{
    AbstractMorph getMorph();

    void setMorph(AbstractMorph morph);

    /** Get wrapped checker that controls when this model is displayed. */
    IScriptChecker getScriptChecker();

    /** Set wrapped checker that controls when this model is displayed. */
    void setScriptChecker(IScriptChecker checker);

    @Deprecated
    Checker getChecker();

    @Deprecated
    void setChecker(Checker checker);
}
