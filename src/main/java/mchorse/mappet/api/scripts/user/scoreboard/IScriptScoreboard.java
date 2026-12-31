package mchorse.mappet.api.scripts.user.scoreboard;

/**
 * Script wrapper around the server scoreboard.
 */
public interface IScriptScoreboard
{
    /**
     * Create a new objective.
     *
     * @param criterion one of {@code "dummy"}, {@code "health"}, {@code "food"},
     *                  {@code "air"}, {@code "armor"}, {@code "xp"}, {@code "level"},
     *                  {@code "deathCount"}, {@code "playerKillCount"},
     *                  {@code "totalKillCount"}, {@code "trigger"} or a stat criterion
     * @return true if the objective was created
     */
    boolean createObjective(String name, String criterion, String displayName);

    /** Remove an objective by name. */
    boolean removeObjective(String name);

    /** Whether an objective with the given name exists. */
    boolean hasObjective(String name);

    /** Change the display name of an existing objective. */
    void setObjectiveDisplayName(String objective, String displayName);

    /** Display an objective in the sidebar. Pass null or an empty string to hide it. */
    void displaySidebar(String objective);

    /** Display an objective in the tab player list. Pass null or an empty string to hide it. */
    void displayList(String objective);

    /** Get the score of a holder (player name or string key), or 0 when not set. */
    int getScore(String objective, String holder);

    /** Set the score of a holder. */
    void setScore(String objective, String holder, int score);

    /** Add delta to the score of a holder. */
    void addScore(String objective, String holder, int delta);

    /** Remove the score of a holder from the objective. */
    void resetScore(String objective, String holder);

    /** Create a team. */
    boolean createTeam(String name);

    /** Remove a team. */
    boolean removeTeam(String name);

    /** Add a holder to a team (removing it from any previous team). */
    boolean addToTeam(String team, String holder);

    /** Remove a holder from the given team. */
    boolean removeFromTeam(String team, String holder);

    /** Set team prefix. */
    void setTeamPrefix(String team, String prefix);

    /** Set team suffix. */
    void setTeamSuffix(String team, String suffix);

    /** Set team color name (e.g. {@code "red"}, {@code "dark_blue"}). */
    void setTeamColor(String team, String color);

    /** Enable or disable friendly fire inside a team. */
    void setTeamFriendlyFire(String team, boolean enabled);
}
