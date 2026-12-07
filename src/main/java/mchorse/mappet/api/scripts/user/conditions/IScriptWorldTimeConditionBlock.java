package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;
import mchorse.mappet.api.conditions.blocks.WorldTimeConditionBlock;

public interface IScriptWorldTimeConditionBlock extends IScriptConditionBlock
{
    String getTime();

    void setTime(String time);

    int getMin();

    void setMin(int min);

    int getMax();

    void setMax(int max);

    @Override
    WorldTimeConditionBlock getConditionBlock();
}
