package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.entities.IScriptEntity;

import java.util.List;
import java.util.Set;

/**
 * Script manager for factions and faction membership/score manipulation on
 * players, NPCs and other entities with states.
 *
 * <p>Obtain it through {@code mappet.getFactions()}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var player = c.getPlayer();
 *
 *     if (player === null)
 *     {
 *         return;
 *     }
 *
 *     var factions = mappet.getFactions();
 *
 *     factions.join(player, "guards");
 *     factions.addScore(player, "guards", 25);
 *     c.send("Guards score: " + factions.getScore(player, "guards"));
 *     c.send("Attitude: " + factions.getAttitude(player, "guards"));
 *     c.send("Saved factions: " + factions.getIds().size());
 * }
 * }</pre>
 */
public interface IScriptFactions
{
    /**
     * Get IDs of all saved faction definitions, sorted alphabetically.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ids = mappet.getFactions().getIds();
     *
     *     for (var i = 0; i < ids.size(); i++)
     *     {
     *         c.send("Faction: " + ids.get(i));
     *     }
     * }
     * }</pre>
     *
     * @return list of saved faction IDs
     */
    List<String> getIds();

    /**
     * Get script wrappers for all saved faction definitions.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factions = mappet.getFactions().getAll();
     *
     *     for (var i = 0; i < factions.size(); i++)
     *     {
     *         var faction = factions.get(i);
     *
     *         c.send(faction.getId() + ": " + faction.getTitle());
     *     }
     * }
     * }</pre>
     *
     * @return list of all faction definitions
     */
    List<IScriptFaction> getAll();

    /**
     * Get a faction definition by its ID, or {@code null} when it doesn't
     * exist or the ID is empty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFactions().get("guards");
     *
     *     if (faction !== null)
     *     {
     *         c.send("Faction title: " + faction.getTitle());
     *     }
     * }
     * }</pre>
     *
     * @param id faction ID
     * @return faction definition, or null when missing
     */
    IScriptFaction get(String id);

    /**
     * Check whether a saved faction definition with the given ID exists.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (mappet.getFactions().has("guards"))
     *     {
     *         c.send("Guards faction exists");
     *     }
     * }
     * }</pre>
     *
     * @param id faction ID
     * @return true if the faction exists
     */
    boolean has(String id);

    /**
     * Creates and persists a new faction with default settings. Returns
     * {@code null} when the ID is null, empty, already taken or saving fails.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFactions().create("guards");
     *
     *     if (faction !== null)
     *     {
     *         faction.setTitle("City Guards");
     *         faction.save();
     *         c.send("Created faction: " + faction.getId());
     *     }
     * }
     * }</pre>
     *
     * @param id unique faction ID
     * @return created faction, or null when it couldn't be created
     */
    IScriptFaction create(String id);

    /**
     * Delete a saved faction definition by its ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var removed = mappet.getFactions().remove("guards");
     *
     *     c.send("Removed guards faction: " + removed);
     * }
     * }</pre>
     *
     * @param id faction ID
     * @return true if the faction was deleted
     */
    boolean remove(String id);

    /**
     * Get the given entity's score in the given faction, or {@code 0} when the
     * entity has no score in that faction.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         c.send("Guards score: " + mappet.getFactions().getScore(player, "guards"));
     *     }
     * }
     * }</pre>
     *
     * @param entity entity whose faction score to read
     * @param factionId faction ID
     * @return faction score, or 0
     */
    int getScore(IScriptEntity entity, String factionId);

    /**
     * Set the given entity's score in the given faction.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         mappet.getFactions().setScore(player, "guards", 500);
     *         c.send("Guards score set to 500");
     *     }
     * }
     * }</pre>
     *
     * @param entity entity whose faction score to change
     * @param factionId faction ID
     * @param score new score
     */
    void setScore(IScriptEntity entity, String factionId, int score);

    /**
     * Add the given amount to the entity's score in the given faction. When
     * the entity isn't in the faction yet, the faction's default score is used
     * as the base value.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         mappet.getFactions().addScore(player, "guards", 25);
     *         c.send("Guards score: " + mappet.getFactions().getScore(player, "guards"));
     *     }
     * }
     * }</pre>
     *
     * @param entity entity whose faction score to change
     * @param factionId faction ID
     * @param amount score delta (can be negative)
     */
    void addScore(IScriptEntity entity, String factionId, int amount);

    /**
     * Check whether the given entity belongs to the given faction.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         c.send("In guards: " + mappet.getFactions().hasFaction(player, "guards"));
     *     }
     * }
     * }</pre>
     *
     * @param entity entity to check
     * @param factionId faction ID
     * @return true if the entity belongs to the faction
     */
    boolean hasFaction(IScriptEntity entity, String factionId);

    /**
     * Add the given entity to the given faction with its default score.
     * Returns {@code false} when the faction doesn't exist, the entity is
     * invalid or already belongs to that faction.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null && mappet.getFactions().join(player, "guards"))
     *     {
     *         c.send("Welcome to the guards!");
     *     }
     * }
     * }</pre>
     *
     * @param entity entity to add
     * @param factionId faction ID
     * @return true if the entity joined the faction
     */
    boolean join(IScriptEntity entity, String factionId);

    /**
     * Remove the given entity from the given faction by clearing its faction
     * score. Returns {@code true} when a faction score was removed.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null && mappet.getFactions().leave(player, "guards"))
     *     {
     *         c.send("You left the guards");
     *     }
     * }
     * }</pre>
     *
     * @param entity entity to remove
     * @param factionId faction ID
     * @return true if the entity's faction score was removed
     */
    boolean leave(IScriptEntity entity, String factionId);

    /**
     * Get the set of IDs of all factions the given entity currently belongs to.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         for each (var id in mappet.getFactions().getEntityFactions(player))
     *         {
     *             c.send("Faction: " + id);
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param entity entity whose factions to read
     * @return set of faction IDs the entity belongs to
     */
    Set<String> getEntityFactions(IScriptEntity entity);

    /**
     * Remove all faction scores (and therefore all faction memberships) from
     * the given entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         mappet.getFactions().clearScores(player);
     *         c.send("Cleared all faction scores");
     *     }
     * }
     * }</pre>
     *
     * @param entity entity whose faction scores to clear
     */
    void clearScores(IScriptEntity entity);

    /**
     * Returns friendly/neutral/aggressive attitude, or null when the faction is missing.
     * The attitude is calculated for the given entity based on its faction
     * memberships and scores.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         c.send("Guards attitude: " + mappet.getFactions().getAttitude(player, "guards"));
     *     }
     * }
     * }</pre>
     *
     * @param entity entity to evaluate the attitude for
     * @param factionId faction ID
     * @return {@code "friendly"}, {@code "neutral"} or {@code "aggressive"},
     *         or null when the faction is missing
     */
    String getAttitude(IScriptEntity entity, String factionId);

    /**
     * Get the attitude of one faction towards another faction, falling back to
     * the first faction's default attitude toward other factions. Returns
     * {@code null} when the source faction doesn't exist.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var relation = mappet.getFactions().getRelation("guards", "bandits");
     *
     *     if (relation !== null)
     *     {
     *         c.send("Guards relation to bandits: " + relation);
     *     }
     * }
     * }</pre>
     *
     * @param fromFactionId ID of the faction whose attitude is read
     * @param toFactionId ID of the faction the attitude is directed at
     * @return {@code "friendly"}, {@code "neutral"} or {@code "aggressive"},
     *         or null when the source faction is missing
     */
    String getRelation(String fromFactionId, String toFactionId);
}
