package mchorse.mappet.api.scripts.code;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.scripts.user.IScriptConditionModel;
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
    public Checker getChecker()
    {
        return this.model.checker;
    }

    @Override
    public void setChecker(Checker checker)
    {
        this.model.checker = checker == null ? new Checker() : checker;
    }
}
