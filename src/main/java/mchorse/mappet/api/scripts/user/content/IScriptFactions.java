package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.entities.IScriptEntity;

import java.util.List;
import java.util.Set;

/**
 * Script manager for factions and faction membership/score manipulation on
 * players, NPCs and other entities with states.
 */
public interface IScriptFactions
{
    List<String> getIds();

    List<IScriptFaction> getAll();

    IScriptFaction get(String id);

    boolean has(String id);

    /** Creates and persists a new faction with default settings. */
    IScriptFaction create(String id);

    boolean remove(String id);

    int getScore(IScriptEntity entity, String factionId);

    void setScore(IScriptEntity entity, String factionId, int score);

    void addScore(IScriptEntity entity, String factionId, int amount);

    boolean hasFaction(IScriptEntity entity, String factionId);

    boolean join(IScriptEntity entity, String factionId);

    boolean leave(IScriptEntity entity, String factionId);

    Set<String> getEntityFactions(IScriptEntity entity);

    void clearScores(IScriptEntity entity);

    /** Returns friendly/neutral/aggressive attitude, or null when the faction is missing. */
    String getAttitude(IScriptEntity entity, String factionId);

    String getRelation(String fromFactionId, String toFactionId);
}
