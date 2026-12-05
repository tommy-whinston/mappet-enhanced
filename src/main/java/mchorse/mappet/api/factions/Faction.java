package mchorse.mappet.api.factions;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.utils.AbstractData;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;

import java.util.HashMap;
import java.util.Map;

public class Faction extends AbstractData
{
    /**
     * The display name of the faction
     */
    public String title = "";

    /**
     * Enabled condition
     */
    public Checker visible = new Checker(true);

    /**
     * Color of the faction
     */
    public int color = 0xffffff;

    /**
     * Default score upon player joining the faction
     */
    public int score = 500;

    /**
     * Default attitude towards players who has no factions
     */
    public FactionAttitude playerAttitude = FactionAttitude.PASSIVE;

    /**
     * Default attitude towards NPCs or any other entities that can
     * join factions who has no factions
     */
    public FactionAttitude othersAttitude = FactionAttitude.PASSIVE;

    /**
     * It's own relation toward its own
     */
    public FactionRelation ownRelation = new FactionRelation();

    /**
     * Relations to other factions
     */
    public Map<String, FactionAttitude> relations = new HashMap<String, FactionAttitude>();

    public FactionAttitude get(States states)
    {
        if (states.hasFaction(this.getId()))
        {
            return this.ownRelation.getAttitude(states.getFactionScore(this.getId()));
        }

        for (String key : this.relations.keySet())
        {
            if (states.hasFaction(key))
            {
                return this.relations.get(key);
            }
        }

        return this.playerAttitude;
    }

    public FactionAttitude get(String faction)
    {
        if (faction.equals(this.getId()))
        {
            return FactionAttitude.FRIENDLY;
        }

        FactionAttitude attitude = this.relations.get(faction);

        return attitude == null ? this.othersAttitude : attitude;
    }

    public boolean isVisible(PlayerEntity player)
    {
        return this.visible.check(new DataContext(player));
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putString("Title", this.title);
        tag.put("Visible", this.visible.serializeNBT());
        tag.putInt("Color", this.color);
        tag.putInt("DefaultScore", this.score);
        tag.putString("PlayerAttitude", this.playerAttitude.name());
        tag.putString("OthersAttitude", this.othersAttitude.name());
        tag.put("OwnRelation", this.ownRelation.serializeNBT());

        NbtCompound relations = new NbtCompound();

        for (Map.Entry<String, FactionAttitude> entry : this.relations.entrySet())
        {
            relations.putString(entry.getKey(), entry.getValue().name());
        }

        if (relations.getSize() > 0)
        {
            tag.put("Relations", relations);
        }

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        if (tag.contains("Title"))
        {
            this.title = tag.getString("Title");
        }
        if (tag.contains("Visible"))
        {
            this.visible.deserializeNBT(tag.get("Visible"));
        }
        if (tag.contains("Color"))
        {
            this.color = tag.getInt("Color");
        }
        if (tag.contains("DefaultScore"))
        {
            this.score = tag.getInt("DefaultScore");
        }
        if (tag.contains("PlayerAttitude"))
        {
            this.playerAttitude = FactionAttitude.get(tag.getString("PlayerAttitude"));
        }
        if (tag.contains("OthersAttitude"))
        {
            this.othersAttitude = FactionAttitude.get(tag.getString("OthersAttitude"));
        }
        if (tag.contains("OwnRelation"))
        {
            this.ownRelation.deserializeNBT(tag.getCompound("OwnRelation"));
        }
        if (tag.contains("Relations"))
        {
            NbtCompound relations = tag.getCompound("Relations");

            for (String key : relations.getKeys())
            {
                this.relations.put(key, FactionAttitude.get(relations.getString(key)));
            }
        }
    }
}