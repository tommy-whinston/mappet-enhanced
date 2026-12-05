package mchorse.mappet.api.conditions.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.factions.Faction;
import mchorse.mappet.api.factions.FactionAttitude;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.TargetMode;
import mchorse.mappet.utils.EnumUtils;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class FactionConditionBlock extends PropertyConditionBlock
{
    public FactionCheck faction = FactionCheck.SCORE;

    public FactionConditionBlock()
    {
        super();
    }

    @Override
    protected TargetMode getDefaultTarget()
    {
        return TargetMode.SUBJECT;
    }

    @Override
    public boolean evaluateBlock(DataContext context)
    {
        if (this.target.mode != TargetMode.GLOBAL)
        {
            States states = this.target.getStates(context);

            if (states == null)
            {
                return false;
            }

            if (this.faction == FactionCheck.SCORE)
            {
                if (!states.hasFaction(this.id))
                {
                    return false;
                }

                if (this.comparison.comparison.isString)
                {
                    return this.compareString(String.valueOf(states.getFactionScore(this.id)));
                }

                return this.compare(states.getFactionScore(this.id));
            }

            Faction faction = Mappet.factions.load(this.id);

            if (faction == null)
            {
                return false;
            }

            return faction.get(states) == this.faction.attitude;
        }

        return false;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public String stringify()
    {
        if (this.faction == FactionCheck.SCORE)
        {
            return this.comparison.stringify(this.id);
        }
        else if (this.faction == FactionCheck.AGGRESSIVE)
        {
            return I18n.translate("mappet.gui.conditions.faction.is_aggressive", this.id);
        }
        else if (this.faction == FactionCheck.PASSIVE)
        {
            return I18n.translate("mappet.gui.conditions.faction.is_passive", this.id);
        }

        return I18n.translate("mappet.gui.conditions.faction.is_friendly", this.id);
    }

    @Override
    public void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putInt("Faction", this.faction.ordinal());
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.faction = EnumUtils.getValue(tag.getInt("Faction"), FactionCheck.values(), FactionCheck.SCORE);
    }

    public static enum FactionCheck
    {
        AGGRESSIVE(FactionAttitude.AGGRESSIVE), PASSIVE(FactionAttitude.PASSIVE), FRIENDLY(FactionAttitude.FRIENDLY), SCORE(null);

        public final FactionAttitude attitude;

        FactionCheck(FactionAttitude attitude)
        {
            this.attitude = attitude;
        }
    }
}