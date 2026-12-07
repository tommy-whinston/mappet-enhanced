package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;
import mchorse.mappet.api.conditions.blocks.ConditionConditionBlock;
import mchorse.mappet.api.conditions.blocks.ExpressionConditionBlock;
import mchorse.mappet.api.conditions.blocks.ItemConditionBlock;
import mchorse.mappet.api.conditions.blocks.MorphConditionBlock;
import mchorse.mappet.api.conditions.blocks.WorldTimeConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.mappet.api.scripts.user.conditions.IScriptCondition;
import mchorse.mappet.api.scripts.user.conditions.IScriptConditionConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptConditionFactory;
import mchorse.mappet.api.scripts.user.conditions.IScriptExpressionConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptItemConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptMorphConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptWorldTimeConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;

public class ScriptConditionFactory implements IScriptConditionFactory
{
    @Override
    public IScriptChecker createChecker()
    {
        return new ScriptChecker();
    }

    @Override
    public IScriptChecker createChecker(Checker checker)
    {
        return new ScriptChecker(checker);
    }

    @Override
    public IScriptCondition createCondition()
    {
        return new ScriptCondition();
    }

    @Override
    public IScriptCondition createCondition(Condition condition)
    {
        return new ScriptCondition(condition);
    }

    @Override
    public IScriptConditionConditionBlock createConditionConditionBlock()
    {
        return new ScriptConditionConditionBlock(new ConditionConditionBlock());
    }

    @Override
    public IScriptConditionConditionBlock createConditionConditionBlock(ConditionConditionBlock block)
    {
        return new ScriptConditionConditionBlock(block);
    }

    @Override
    public IScriptExpressionConditionBlock createExpressionConditionBlock()
    {
        return new ScriptExpressionConditionBlock(new ExpressionConditionBlock());
    }

    @Override
    public IScriptExpressionConditionBlock createExpressionConditionBlock(ExpressionConditionBlock block)
    {
        return new ScriptExpressionConditionBlock(block);
    }

    @Override
    public IScriptItemConditionBlock createItemConditionBlock()
    {
        return new ScriptItemConditionBlock(new ItemConditionBlock());
    }

    @Override
    public IScriptItemConditionBlock createItemConditionBlock(ItemConditionBlock block)
    {
        return new ScriptItemConditionBlock(block);
    }

    @Override
    public IScriptMorphConditionBlock createMorphConditionBlock()
    {
        return new ScriptMorphConditionBlock(new MorphConditionBlock());
    }

    @Override
    public IScriptMorphConditionBlock createMorphConditionBlock(MorphConditionBlock block)
    {
        return new ScriptMorphConditionBlock(block);
    }

    @Override
    public IScriptWorldTimeConditionBlock createWorldTimeConditionBlock()
    {
        return new ScriptWorldTimeConditionBlock(new WorldTimeConditionBlock());
    }

    @Override
    public IScriptWorldTimeConditionBlock createWorldTimeConditionBlock(WorldTimeConditionBlock block)
    {
        return new ScriptWorldTimeConditionBlock(block);
    }

    @Override
    public IScriptConditionBlock createConditionBlock(AbstractConditionBlock block)
    {
        return wrapConditionBlock(block);
    }

    public static IScriptConditionBlock wrapConditionBlock(AbstractConditionBlock block)
    {
        if (block instanceof ConditionConditionBlock)
        {
            return new ScriptConditionConditionBlock((ConditionConditionBlock) block);
        }

        if (block instanceof ExpressionConditionBlock)
        {
            return new ScriptExpressionConditionBlock((ExpressionConditionBlock) block);
        }

        if (block instanceof ItemConditionBlock)
        {
            return new ScriptItemConditionBlock((ItemConditionBlock) block);
        }

        if (block instanceof MorphConditionBlock)
        {
            return new ScriptMorphConditionBlock((MorphConditionBlock) block);
        }

        if (block instanceof WorldTimeConditionBlock)
        {
            return new ScriptWorldTimeConditionBlock((WorldTimeConditionBlock) block);
        }

        if (block instanceof mchorse.mappet.api.conditions.blocks.TargetConditionBlock)
        {
            return new ScriptTargetConditionBlock<mchorse.mappet.api.conditions.blocks.TargetConditionBlock>((mchorse.mappet.api.conditions.blocks.TargetConditionBlock) block);
        }

        return new ScriptConditionBlock<AbstractConditionBlock>(block);
    }
}
