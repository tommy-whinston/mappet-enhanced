package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.factions.Faction;
import mchorse.mappet.api.scripts.user.content.IScriptFaction;

/**
 * Script wrapper around a {@link Faction} definition.
 */
public class ScriptFaction implements IScriptFaction
{
    private final String id;
    private Faction faction;

    public ScriptFaction(String id, Faction faction)
    {
        this.id = id;
        this.faction = faction;
    }

    private Faction faction()
    {
        if (this.faction == null && Mappet.factions != null)
        {
            this.faction = Mappet.factions.load(this.id);
        }

        if (this.faction == null)
        {
            this.faction = new Faction();
        }

        return this.faction;
    }

    @Override
    public String getId()
    {
        return this.id;
    }

    @Override
    public String getTitle()
    {
        return this.faction().title == null ? "" : this.faction().title;
    }

    @Override
    public void setTitle(String title)
    {
        this.faction().title = title == null ? "" : title;
    }

    @Override
    public int getColor()
    {
        return this.faction().color;
    }

    @Override
    public void setColor(int color)
    {
        this.faction().color = color;
    }

    @Override
    public int getDefaultScore()
    {
        return this.faction().score;
    }

    @Override
    public void setDefaultScore(int score)
    {
        this.faction().score = score;
    }

    @Override
    public String getPlayerAttitude()
    {
        return ScriptFactionSupport.attitudeName(this.faction().playerAttitude);
    }

    @Override
    public void setPlayerAttitude(String attitude)
    {
        this.faction().playerAttitude = ScriptFactionSupport.parseAttitude(attitude);
    }

    @Override
    public String getOthersAttitude()
    {
        return ScriptFactionSupport.attitudeName(this.faction().othersAttitude);
    }

    @Override
    public void setOthersAttitude(String attitude)
    {
        this.faction().othersAttitude = ScriptFactionSupport.parseAttitude(attitude);
    }

    @Override
    public String getRelation(String factionId)
    {
        return ScriptFactionSupport.attitudeName(this.faction().get(factionId == null ? "" : factionId));
    }

    @Override
    public void setRelation(String factionId, String attitude)
    {
        if (factionId == null || factionId.isEmpty())
        {
            return;
        }

        if (attitude == null || attitude.trim().isEmpty() || "default".equalsIgnoreCase(attitude.trim()))
        {
            this.faction().relations.remove(factionId);
            return;
        }

        this.faction().relations.put(factionId, ScriptFactionSupport.parseAttitude(attitude));
    }

    @Override
    public boolean save()
    {
        if (Mappet.factions == null || this.id == null)
        {
            return false;
        }

        this.faction().setId(this.id);

        return Mappet.factions.save(this.id, this.faction());
    }

    @Override
    public boolean delete()
    {
        return Mappet.factions != null && Mappet.factions.delete(this.id);
    }
}
