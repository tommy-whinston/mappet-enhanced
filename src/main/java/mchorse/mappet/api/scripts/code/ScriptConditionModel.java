package mchorse.mappet.api.scripts.code;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.scripts.code.conditions.ScriptChecker;
import mchorse.mappet.api.scripts.user.IScriptConditionModel;
import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.mappet.utils.ConditionModel;
import mchorse.metamorph.api.morphs.AbstractMorph;

public class ScriptConditionModel implements IScriptConditionModel
{
    private final ConditionModel model;

    public ScriptConditionModel(ConditionModel model)
    {
        this.model = model == null ? new ConditionModel() : model;
    }

    public ConditionModel getConditionModel()
    {
        return this.model;
    }

    @Override
    public AbstractMorph getMorph()
    {
        return this.model.morph;
    }

    @Override
    public void setMorph(AbstractMorph morph)
    {
        this.model.morph = morph;
    }

    @Override
    public IScriptChecker getScriptChecker()
    {
        return new ScriptChecker(this.model.checker);
    }

    @Override
    public void setScriptChecker(IScriptChecker checker)
    {
        if (checker instanceof ScriptChecker)
        {
            this.model.checker = ((ScriptChecker) checker).getChecker();
        }
        else if (checker == null)
        {
            this.model.checker = new Checker();
        }
    }

    @Override
    @Deprecated
    public Checker getChecker()
    {
        return this.model.checker;
    }

    @Override
    @Deprecated
    public void setChecker(Checker checker)
    {
        this.model.checker = checker == null ? new Checker() : checker;
    }
}
