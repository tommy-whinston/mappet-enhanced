package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.conditions.Condition;
import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;

import java.util.List;

public interface IScriptCondition
{
    Condition getCondition();

    List<IScriptConditionBlock> getBlocks();

    void setBlocks(List<IScriptConditionBlock> blocks);

    void remove(int index);

    void add(IScriptConditionBlock block);

    IScriptConditionBlock get(int index);

    void set(int index, IScriptConditionBlock block);

    boolean isEmpty();
}
