package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;
import mchorse.mappet.api.conditions.blocks.ConditionConditionBlock;
import mchorse.mappet.api.conditions.blocks.ExpressionConditionBlock;
import mchorse.mappet.api.conditions.blocks.ItemConditionBlock;
import mchorse.mappet.api.conditions.blocks.MorphConditionBlock;
import mchorse.mappet.api.conditions.blocks.WorldTimeConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;

public interface IScriptConditionFactory
{
    IScriptChecker createChecker();

    IScriptChecker createChecker(Checker checker);

    IScriptCondition createCondition();

    IScriptCondition createCondition(Condition condition);

    IScriptConditionConditionBlock createConditionConditionBlock();

    IScriptConditionConditionBlock createConditionConditionBlock(ConditionConditionBlock block);

    IScriptExpressionConditionBlock createExpressionConditionBlock();

    IScriptExpressionConditionBlock createExpressionConditionBlock(ExpressionConditionBlock block);

    IScriptItemConditionBlock createItemConditionBlock();

    IScriptItemConditionBlock createItemConditionBlock(ItemConditionBlock block);

    IScriptMorphConditionBlock createMorphConditionBlock();

    IScriptMorphConditionBlock createMorphConditionBlock(MorphConditionBlock block);

    IScriptWorldTimeConditionBlock createWorldTimeConditionBlock();

    IScriptWorldTimeConditionBlock createWorldTimeConditionBlock(WorldTimeConditionBlock block);

    IScriptConditionBlock createConditionBlock(AbstractConditionBlock block);
}
