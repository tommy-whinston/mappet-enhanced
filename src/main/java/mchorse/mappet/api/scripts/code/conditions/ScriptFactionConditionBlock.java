package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.api.conditions.blocks.FactionConditionBlock;
import mchorse.mappet.api.scripts.user.conditions.IScriptFactionConditionBlock;

import java.util.Locale;

public class ScriptFactionConditionBlock extends ScriptPropertyConditionBlock<FactionConditionBlock> implements IScriptFactionConditionBlock
{
    public ScriptFactionConditionBlock(FactionConditionBlock block)
    {
        super(block);
    }

    @Override
    public String getFactionCheck()
    {
        return this.conditionBlock.faction.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public void setFactionCheck(String check)
    {
        if (check == null)
        {
            return;
        }

        this.conditionBlock.faction = FactionConditionBlock.FactionCheck.valueOf(check.trim().toUpperCase(Locale.ROOT));
    }
}
