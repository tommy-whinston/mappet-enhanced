package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;
import mchorse.mappet.api.conditions.blocks.ConditionConditionBlock;
import mchorse.mappet.api.conditions.blocks.EntityConditionBlock;
import mchorse.mappet.api.conditions.blocks.ExpressionConditionBlock;
import mchorse.mappet.api.conditions.blocks.FactionConditionBlock;
import mchorse.mappet.api.conditions.blocks.ItemConditionBlock;
import mchorse.mappet.api.conditions.blocks.MorphConditionBlock;
import mchorse.mappet.api.conditions.blocks.StateConditionBlock;
import mchorse.mappet.api.conditions.blocks.WorldTimeConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;

public interface IScriptConditionFactory
{
    IScriptChecker createChecker();

    IScriptChecker createChecker(Checker checker);

    IScriptChecker createChecker(boolean defaultValue);

    IScriptCondition createCondition();

    IScriptCondition createCondition(boolean defaultValue);

    IScriptCondition createCondition(Condition condition);

    /** Create a condition from an NBT compound produced by {@link IScriptCondition#toNBT()}. */
    IScriptCondition createCondition(INBTCompound nbt);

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

    IScriptStateConditionBlock createStateConditionBlock();

    IScriptStateConditionBlock createStateConditionBlock(StateConditionBlock block);

    IScriptFactionConditionBlock createFactionConditionBlock();

    IScriptFactionConditionBlock createFactionConditionBlock(FactionConditionBlock block);

    IScriptEntityConditionBlock createEntityConditionBlock();

    IScriptEntityConditionBlock createEntityConditionBlock(EntityConditionBlock block);

    /** Create a condition block by registered type ID (e.g. "state", "expression", "item"). */
    IScriptConditionBlock createConditionBlock(String type);

    IScriptConditionBlock createConditionBlock(AbstractConditionBlock block);
}
