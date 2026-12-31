package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.factions.Faction;
import mchorse.mappet.api.factions.FactionAttitude;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.states.States;
import mchorse.mappet.utils.EntityUtils;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Faction state helpers shared by the script faction manager and by hooks in
 * player/NPC script wrappers.
 */
public final class ScriptFactionSupport
{
    private ScriptFactionSupport()
    {}

    public static String attitudeName(FactionAttitude attitude)
    {
        if (attitude == null)
        {
            return null;
        }

        return switch (attitude)
        {
            case FRIENDLY -> "friendly";
            case AGGRESSIVE -> "aggressive";
            default -> "neutral";
        };
    }

    public static FactionAttitude parseAttitude(String value)
    {
        if (value == null)
        {
            return FactionAttitude.PASSIVE;
        }

        String normalized = value.trim().toLowerCase(Locale.ROOT);

        return switch (normalized)
        {
            case "friendly", "ally", "friend" -> FactionAttitude.FRIENDLY;
            case "aggressive", "hostile", "enemy" -> FactionAttitude.AGGRESSIVE;
            case "passive", "neutral" -> FactionAttitude.PASSIVE;
            default -> FactionAttitude.get(value.trim().toUpperCase(Locale.ROOT));
        };
    }

    private static States states(IScriptEntity entity)
    {
        if (entity == null || entity.getMinecraftEntity() == null)
        {
            return null;
        }

        return EntityUtils.getStates(entity.getMinecraftEntity());
    }

    public static int getScore(IScriptEntity entity, String factionId)
    {
        States states = states(entity);

        return states == null || factionId == null ? 0 : states.getFactionScore(factionId);
    }

    public static void setScore(IScriptEntity entity, String factionId, int score)
    {
        States states = states(entity);

        if (states != null && factionId != null)
        {
            states.setFactionScore(factionId, score);
        }
    }

    public static void addScore(IScriptEntity entity, String factionId, int amount)
    {
        States states = states(entity);

        if (states == null || factionId == null)
        {
            return;
        }

        int defaultScore = 0;
        Faction faction = Mappet.factions == null ? null : Mappet.factions.load(factionId);

        if (faction != null)
        {
            defaultScore = faction.score;
        }

        states.addFactionScore(factionId, amount, defaultScore);
    }

    public static boolean hasFaction(IScriptEntity entity, String factionId)
    {
        States states = states(entity);

        return states != null && factionId != null && states.hasFaction(factionId);
    }

    public static boolean join(IScriptEntity entity, String factionId)
    {
        States states = states(entity);

        if (states == null || factionId == null || Mappet.factions == null)
        {
            return false;
        }

        Faction faction = Mappet.factions.load(factionId);

        if (faction == null || states.hasFaction(factionId))
        {
            return false;
        }

        states.setFactionScore(factionId, faction.score);

        return true;
    }

    public static boolean leave(IScriptEntity entity, String factionId)
    {
        States states = states(entity);

        return states != null && factionId != null && states.clearFactionScore(factionId);
    }

    public static Set<String> getFactionNames(IScriptEntity entity)
    {
        States states = states(entity);

        return states == null ? new LinkedHashSet<String>() : new LinkedHashSet<String>(states.getFactionNames());
    }

    public static void clearScores(IScriptEntity entity)
    {
        States states = states(entity);

        if (states != null)
        {
            states.clearAllFactionScores();
        }
    }

    public static String getAttitude(IScriptEntity entity, String factionId)
    {
        States states = states(entity);

        if (states == null || factionId == null || Mappet.factions == null)
        {
            return null;
        }

        Faction faction = Mappet.factions.load(factionId);

        if (faction == null)
        {
            return null;
        }

        return attitudeName(faction.get(states));
    }
}
