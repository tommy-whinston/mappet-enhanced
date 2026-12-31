package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.factions.Faction;
import mchorse.mappet.api.scripts.user.content.IScriptFaction;
import mchorse.mappet.api.scripts.user.content.IScriptFactions;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Script manager for factions and faction state operations.
 */
public class ScriptFactions implements IScriptFactions
{
    @Override
    public List<String> getIds()
    {
        List<String> ids = new ArrayList<String>();

        if (Mappet.factions != null)
        {
            for (String id : Mappet.factions.getKeys())
            {
                if (id != null && !id.endsWith("/"))
                {
                    ids.add(id);
                }
            }
        }

        ids.sort(String::compareTo);

        return ids;
    }

    @Override
    public List<IScriptFaction> getAll()
    {
        List<IScriptFaction> result = new ArrayList<IScriptFaction>();

        for (String id : this.getIds())
        {
            IScriptFaction faction = this.get(id);

            if (faction != null)
            {
                result.add(faction);
            }
        }

        return result;
    }

    @Override
    public IScriptFaction get(String id)
    {
        if (Mappet.factions == null || id == null || id.isEmpty())
        {
            return null;
        }

        Faction faction = Mappet.factions.load(id);

        return faction == null ? null : new ScriptFaction(id, faction);
    }

    @Override
    public boolean has(String id)
    {
        return Mappet.factions != null && id != null && Mappet.factions.exists(id);
    }

    @Override
    public IScriptFaction create(String id)
    {
        if (Mappet.factions == null || id == null)
        {
            return null;
        }

        String trimmed = id.trim();

        if (trimmed.isEmpty() || Mappet.factions.exists(trimmed))
        {
            return null;
        }

        Faction faction = new Faction();

        faction.setId(trimmed);

        if (!Mappet.factions.save(trimmed, faction))
        {
            return null;
        }

        return new ScriptFaction(trimmed, faction);
    }

    @Override
    public boolean remove(String id)
    {
        return Mappet.factions != null && id != null && Mappet.factions.delete(id);
    }

    @Override
    public int getScore(IScriptEntity entity, String factionId)
    {
        return ScriptFactionSupport.getScore(entity, factionId);
    }

    @Override
    public void setScore(IScriptEntity entity, String factionId, int score)
    {
        ScriptFactionSupport.setScore(entity, factionId, score);
    }

    @Override
    public void addScore(IScriptEntity entity, String factionId, int amount)
    {
        ScriptFactionSupport.addScore(entity, factionId, amount);
    }

    @Override
    public boolean hasFaction(IScriptEntity entity, String factionId)
    {
        return ScriptFactionSupport.hasFaction(entity, factionId);
    }

    @Override
    public boolean join(IScriptEntity entity, String factionId)
    {
        return ScriptFactionSupport.join(entity, factionId);
    }

    @Override
    public boolean leave(IScriptEntity entity, String factionId)
    {
        return ScriptFactionSupport.leave(entity, factionId);
    }

    @Override
    public Set<String> getEntityFactions(IScriptEntity entity)
    {
        return ScriptFactionSupport.getFactionNames(entity);
    }

    @Override
    public void clearScores(IScriptEntity entity)
    {
        ScriptFactionSupport.clearScores(entity);
    }

    @Override
    public String getAttitude(IScriptEntity entity, String factionId)
    {
        return ScriptFactionSupport.getAttitude(entity, factionId);
    }

    @Override
    public String getRelation(String fromFactionId, String toFactionId)
    {
        if (Mappet.factions == null || fromFactionId == null || toFactionId == null)
        {
            return null;
        }

        Faction faction = Mappet.factions.load(fromFactionId);

        return faction == null ? null : ScriptFactionSupport.attitudeName(faction.get(toFactionId));
    }
}
