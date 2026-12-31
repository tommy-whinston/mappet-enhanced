package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.blocks.EntityConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptEntityConditionBlock;

public class ScriptEntityConditionBlock extends ScriptPropertyConditionBlock<EntityConditionBlock> implements IScriptEntityConditionBlock
{
    public ScriptEntityConditionBlock(EntityConditionBlock block)
    {
        super(block);
    }
}
