package mchorse.mappet.api.scripts.user.scoreboard;

/**
 * Script wrapper around the server scoreboard.
 */
public interface IScriptScoreboard
{
    /**
     * Create a new objective.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     if (scoreboard.createObjective("kills", "dummy", "Kills"))
     *     {
     *         c.send("Objective created");
     *     }
     * }
     * }</pre>
     *
     * @param criterion one of {@code "dummy"}, {@code "health"}, {@code "food"},
     *                  {@code "air"}, {@code "armor"}, {@code "xp"}, {@code "level"},
     *                  {@code "deathCount"}, {@code "playerKillCount"},
     *                  {@code "totalKillCount"}, {@code "trigger"} or a stat criterion
     * @return true if the objective was created
     */
    boolean createObjective(String name, String criterion, String displayName);

    /**
     * Remove an objective by name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     if (scoreboard.removeObjective("kills"))
     *     {
     *         c.send("Objective removed");
     *     }
     * }
     * }</pre>
     *
     * @return true if the objective existed and was removed
     */
    boolean removeObjective(String name);

    /**
     * Whether an objective with the given name exists.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     if (scoreboard.hasObjective("kills"))
     *     {
     *         c.send("Kills objective exists");
     *     }
     * }
     * }</pre>
     *
     * @return true if the objective exists
     */
    boolean hasObjective(String name);

    /**
     * Change the display name of an existing objective.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     scoreboard.setObjectiveDisplayName("kills", "Total Kills");
     * }
     * }</pre>
     */
    void setObjectiveDisplayName(String objective, String displayName);

    /**
     * Display an objective in the sidebar. Pass null or an empty string to hide it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     scoreboard.displaySidebar("kills");
     *
     *     // Hide the sidebar again
     *     scoreboard.displaySidebar(null);
     * }
     * }</pre>
     */
    void displaySidebar(String objective);

    /**
     * Display an objective in the tab player list. Pass null or an empty string to hide it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     scoreboard.displayList("kills");
     *
     *     // Hide the player list objective again
     *     scoreboard.displayList("");
     * }
     * }</pre>
     */
    void displayList(String objective);

    /**
     * Get the score of a holder (player name or string key), or 0 when not set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *     var score = scoreboard.getScore("kills", c.getPlayer().getName());
     *
     *     c.send("Your kills: " + score);
     * }
     * }</pre>
     *
     * @return score of the holder, or 0
     */
    int getScore(String objective, String holder);

    /**
     * Set the score of a holder.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     scoreboard.setScore("kills", c.getPlayer().getName(), 10);
     *     c.send("Kills set to 10");
     * }
     * }</pre>
     */
    void setScore(String objective, String holder, int score);

    /**
     * Add delta to the score of a holder.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *     var name = c.getPlayer().getName();
     *
     *     scoreboard.addScore("kills", name, 1);
     *     c.send("Your kills: " + scoreboard.getScore("kills", name));
     * }
     * }</pre>
     */
    void addScore(String objective, String holder, int delta);

    /**
     * Remove the score of a holder from the objective.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     scoreboard.resetScore("kills", c.getPlayer().getName());
     *     c.send("Your kills were reset");
     * }
     * }</pre>
     */
    void resetScore(String objective, String holder);

    /**
     * Create a team.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     if (scoreboard.createTeam("red"))
     *     {
     *         c.send("Team red created");
     *     }
     * }
     * }</pre>
     *
     * @return true if the team was created
     */
    boolean createTeam(String name);

    /**
     * Remove a team.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     if (scoreboard.removeTeam("red"))
     *     {
     *         c.send("Team red removed");
     *     }
     * }
     * }</pre>
     *
     * @return true if the team existed and was removed
     */
    boolean removeTeam(String name);

    /**
     * Add a holder to a team (removing it from any previous team).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     scoreboard.createTeam("red");
     *     scoreboard.addToTeam("red", c.getPlayer().getName());
     * }
     * }</pre>
     *
     * @return true if the holder was added to the team
     */
    boolean addToTeam(String team, String holder);

    /**
     * Remove a holder from the given team.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     scoreboard.removeFromTeam("red", c.getPlayer().getName());
     * }
     * }</pre>
     *
     * @return true if the holder was removed from the team
     */
    boolean removeFromTeam(String team, String holder);

    /**
     * Set team prefix.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     scoreboard.setTeamPrefix("red", "[RED] ");
     * }
     * }</pre>
     */
    void setTeamPrefix(String team, String prefix);

    /**
     * Set team suffix.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     scoreboard.setTeamSuffix("red", " [R]");
     * }
     * }</pre>
     */
    void setTeamSuffix(String team, String suffix);

    /**
     * Set team color name (e.g. {@code "red"}, {@code "dark_blue"}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     scoreboard.setTeamColor("red", "red");
     * }
     * }</pre>
     */
    void setTeamColor(String team, String color);

    /**
     * Enable or disable friendly fire inside a team.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scoreboard = c.getServer().getScoreboard();
     *
     *     scoreboard.setTeamFriendlyFire("red", false);
     * }
     * }</pre>
     */
    void setTeamFriendlyFire(String team, boolean enabled);
}
