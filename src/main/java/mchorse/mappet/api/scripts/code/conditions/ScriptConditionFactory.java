package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.CommonProxy;
import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;
import mchorse.mappet.api.conditions.blocks.ConditionConditionBlock;
import mchorse.mappet.api.conditions.blocks.EntityConditionBlock;
import mchorse.mappet.api.conditions.blocks.ExpressionConditionBlock;
import mchorse.mappet.api.conditions.blocks.FactionConditionBlock;
import mchorse.mappet.api.conditions.blocks.ItemConditionBlock;
import mchorse.mappet.api.conditions.blocks.MorphConditionBlock;
import mchorse.mappet.api.conditions.blocks.PropertyConditionBlock;
import mchorse.mappet.api.conditions.blocks.StateConditionBlock;
import mchorse.mappet.api.conditions.blocks.TargetConditionBlock;
import mchorse.mappet.api.conditions.blocks.WorldTimeConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.mappet.api.scripts.user.conditions.IScriptCondition;
import mchorse.mappet.api.scripts.user.conditions.IScriptConditionConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptConditionFactory;
import mchorse.mappet.api.scripts.user.conditions.IScriptEntityConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptExpressionConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptFactionConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptItemConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptMorphConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptStateConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptWorldTimeConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.utils.factory.IFactory;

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
    public IScriptChecker createChecker(boolean defaultValue)
    {
        return new ScriptChecker(defaultValue);
    }

    @Override
    public IScriptCondition createCondition()
    {
        return new ScriptCondition();
    }

    @Override
    public IScriptCondition createCondition(boolean defaultValue)
    {
        return new ScriptCondition(defaultValue);
    }

    @Override
    public IScriptCondition createCondition(Condition condition)
    {
        return new ScriptCondition(condition);
    }

    @Override
    public IScriptCondition createCondition(INBTCompound nbt)
    {
        Condition condition = new Condition(false);

        if (nbt != null)
        {
            condition.deserializeNBT(nbt.getNbtCompound());
        }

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
    public IScriptStateConditionBlock createStateConditionBlock()
    {
        return new ScriptStateConditionBlock(new StateConditionBlock());
    }

    @Override
    public IScriptStateConditionBlock createStateConditionBlock(StateConditionBlock block)
    {
        return new ScriptStateConditionBlock(block);
    }

    @Override
    public IScriptFactionConditionBlock createFactionConditionBlock()
    {
        return new ScriptFactionConditionBlock(new FactionConditionBlock());
    }

    @Override
    public IScriptFactionConditionBlock createFactionConditionBlock(FactionConditionBlock block)
    {
        return new ScriptFactionConditionBlock(block);
    }

    @Override
    public IScriptEntityConditionBlock createEntityConditionBlock()
    {
        return new ScriptEntityConditionBlock(new EntityConditionBlock());
    }

    @Override
    public IScriptEntityConditionBlock createEntityConditionBlock(EntityConditionBlock block)
    {
        return new ScriptEntityConditionBlock(block);
    }

    @Override
    public IScriptConditionBlock createConditionBlock(String type)
    {
        IFactory<AbstractConditionBlock> factory = CommonProxy.getConditionBlocks();

        if (factory == null || type == null)
        {
            return null;
        }

        try
        {
            AbstractConditionBlock block = factory.create(type);

            return block == null ? null : wrapConditionBlock(block);
        }
        catch (Exception e)
        {
            return null;
        }
    }

    @Override
    public IScriptConditionBlock createConditionBlock(AbstractConditionBlock block)
    {
        return wrapConditionBlock(block);
    }

    public static IScriptConditionBlock wrapConditionBlock(AbstractConditionBlock block)
    {
        IScriptConditionBlock registered = mchorse.mappet.api.integration.ScriptExtensions.findConditionBlockWrapper(block);

        if (registered != null)
        {
            return registered;
        }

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

        if (block instanceof StateConditionBlock)
        {
            return new ScriptStateConditionBlock((StateConditionBlock) block);
        }

        if (block instanceof FactionConditionBlock)
        {
            return new ScriptFactionConditionBlock((FactionConditionBlock) block);
        }

        if (block instanceof EntityConditionBlock)
        {
            return new ScriptEntityConditionBlock((EntityConditionBlock) block);
        }

        if (block instanceof PropertyConditionBlock)
        {
            return new ScriptPropertyConditionBlock<PropertyConditionBlock>((PropertyConditionBlock) block);
        }

        if (block instanceof TargetConditionBlock)
        {
            return new ScriptTargetConditionBlock<TargetConditionBlock>((TargetConditionBlock) block);
        }

        return new ScriptConditionBlock<AbstractConditionBlock>(block);
    }
}
