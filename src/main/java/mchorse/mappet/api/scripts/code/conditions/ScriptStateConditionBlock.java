package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.blocks.StateConditionBlock;
import mchorse.mappet.api.scripts.code.ScriptNbtJS;
import mchorse.mappet.api.scripts.user.conditions.IScriptStateConditionBlock;

public class ScriptStateConditionBlock extends ScriptPropertyConditionBlock<StateConditionBlock> implements IScriptStateConditionBlock
{
    public ScriptStateConditionBlock(StateConditionBlock block)
    {
        super(block);
    }

    @Override
    public boolean isArray(String id)
    {
        return this.conditionBlock.isArray(id);
    }

    @Override
    public boolean isObject(String id)
    {
        return this.conditionBlock.isObject(id);
    }

    @Override
    public boolean contains(String id, Object value)
    {
        return this.conditionBlock.contains(id, ScriptNbtJS.fromJSValue(value));
    }

    @Override
    public int size(String id)
    {
        return this.conditionBlock.size(id);
    }
}
