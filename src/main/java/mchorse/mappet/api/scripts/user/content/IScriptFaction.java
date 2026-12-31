package mchorse.mappet.api.scripts.user.content;

/**
 * Script wrapper around a faction definition from the server's factions
 * folder.
 *
 * <p>Get an existing faction with {@code mappet.getFaction(id)} or create a
 * new one with {@code mappet.getFactions().create(id)}. Setters only update
 * the in-memory definition, so call {@link #save()} to persist the changes.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var faction = mappet.getFaction("guards");
 *
 *     if (faction === null)
 *     {
 *         faction = mappet.getFactions().create("guards");
 *     }
 *
 *     if (faction !== null)
 *     {
 *         faction.setTitle("City Guards");
 *         faction.setColor(0x3366ff);
 *         faction.setPlayerAttitude("friendly");
 *         faction.setRelation("bandits", "aggressive");
 *         c.send("Saved " + faction.getTitle() + ": " + faction.save());
 *     }
 * }
 * }</pre>
 */
public interface IScriptFaction
{
    /**
     * Get the unique ID of this faction definition.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         c.send("Faction ID: " + faction.getId());
     *     }
     * }
     * }</pre>
     *
     * @return faction ID
     */
    String getId();

    /**
     * Get the display title of this faction.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         c.send("Faction title: " + faction.getTitle());
     *     }
     * }
     * }</pre>
     *
     * @return faction title
     */
    String getTitle();

    /**
     * Set the display title of this faction. Changes are only persisted after
     * calling {@link #save()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         faction.setTitle("City Guards");
     *         faction.save();
     *     }
     * }
     * }</pre>
     *
     * @param title new faction title
     */
    void setTitle(String title);

    /**
     * Get the faction color as an RGB integer in {@code 0xRRGGBB} format.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         c.send("Faction color: " + faction.getColor());
     *     }
     * }
     * }</pre>
     *
     * @return RGB color value
     */
    int getColor();

    /**
     * Set the faction color as an RGB integer in {@code 0xRRGGBB} format.
     * Changes are only persisted after calling {@link #save()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         faction.setColor(0x3366ff);
     *         faction.save();
     *     }
     * }
     * }</pre>
     *
     * @param color new RGB color value
     */
    void setColor(int color);

    /**
     * Get the default score assigned to entities when they join this faction.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         c.send("Default score: " + faction.getDefaultScore());
     *     }
     * }
     * }</pre>
     *
     * @return default faction score
     */
    int getDefaultScore();

    /**
     * Set the default score assigned to entities when they join this faction.
     * Changes are only persisted after calling {@link #save()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         faction.setDefaultScore(100);
     *         faction.save();
     *     }
     * }
     * }</pre>
     *
     * @param score new default faction score
     */
    void setDefaultScore(int score);

    /**
     * Get this faction's default attitude toward players. Returns
     * {@code "friendly"}, {@code "neutral"} or {@code "aggressive"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         c.send("Attitude to players: " + faction.getPlayerAttitude());
     *     }
     * }
     * }</pre>
     *
     * @return attitude name
     */
    String getPlayerAttitude();

    /**
     * Set this faction's default attitude toward players. Accepts
     * {@code "friendly"}, {@code "neutral"}/{@code "passive"} or
     * {@code "aggressive"} (case-insensitive). Changes are only persisted after
     * calling {@link #save()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         faction.setPlayerAttitude("friendly");
     *         faction.save();
     *     }
     * }
     * }</pre>
     *
     * @param attitude attitude name
     */
    void setPlayerAttitude(String attitude);

    /**
     * Get this faction's default attitude toward NPCs and other entities that
     * do not belong to any faction. Returns {@code "friendly"},
     * {@code "neutral"} or {@code "aggressive"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         c.send("Attitude to others: " + faction.getOthersAttitude());
     *     }
     * }
     * }</pre>
     *
     * @return attitude name
     */
    String getOthersAttitude();

    /**
     * Set this faction's default attitude toward NPCs and other entities
     * without a faction. Accepts {@code "friendly"}, {@code "neutral"}/
     * {@code "passive"} or {@code "aggressive"} (case-insensitive). Changes are
     * only persisted after calling {@link #save()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         faction.setOthersAttitude("neutral");
     *         faction.save();
     *     }
     * }
     * }</pre>
     *
     * @param attitude attitude name
     */
    void setOthersAttitude(String attitude);

    /**
     * Attitude of this faction towards another faction id.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         c.send("Relation to bandits: " + faction.getRelation("bandits"));
     *     }
     * }
     * }</pre>
     *
     * @param factionId ID of the other faction
     * @return attitude name ({@code "friendly"}, {@code "neutral"} or {@code "aggressive"})
     */
    String getRelation(String factionId);

    /**
     * Set this faction's attitude toward another faction. Passing {@code null},
     * an empty string or {@code "default"} removes the custom relation so the
     * default others attitude is used. Changes are only persisted after calling
     * {@link #save()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         faction.setRelation("bandits", "aggressive");
     *         faction.save();
     *     }
     * }
     * }</pre>
     *
     * @param factionId ID of the other faction
     * @param attitude attitude name, or {@code "default"} to remove the relation
     */
    void setRelation(String factionId, String attitude);

    /**
     * Save this faction definition to the server's factions folder. Returns
     * {@code true} when the definition was saved successfully.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         faction.setTitle("City Guards");
     *         c.send("Saved: " + faction.save());
     *     }
     * }
     * }</pre>
     *
     * @return true if the faction was saved
     */
    boolean save();

    /**
     * Delete this faction definition from server storage. Returns {@code true}
     * when the definition was deleted.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFactions().create("temp_faction");
     *
     *     if (faction !== null)
     *     {
     *         c.send("Deleted: " + faction.delete());
     *     }
     * }
     * }</pre>
     *
     * @return true if the faction was deleted
     */
    boolean delete();
}
