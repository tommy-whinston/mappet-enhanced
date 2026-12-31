package mchorse.mappet.api.scripts.user.bossbar;

import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;

/**
 * Script wrapper around a server boss bar.
 *
 * <p>Obtained via {@code c.getServer().getBossBar("id")}. Each id is unique per
 * server; requesting the same id again returns the same boss bar.</p>
 *
 * <p>Use it to configure the title, progress, color, style and visibility of
 * the bar and to control which players can see it.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var bar = c.getServer().getBossBar("raid");
 *
 *     bar.setTitle("Raid - Wave 1");
 *     bar.setProgress(0.5);
 *     bar.setColor("purple");
 *     bar.setStyle("notched_10");
 *     bar.setDarkenSky(true);
 *     bar.addAllPlayers();
 *     bar.setVisible(true);
 *
 *     c.send("Boss bar " + bar.getId() + " visible: " + bar.isVisible());
 * }
 * }</pre>
 */
public interface IScriptBossBar
{
    /**
     * Unique id of this boss bar.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *
     *     c.send("Boss bar id: " + bar.getId());
     * }
     * }</pre>
     *
     * @return unique boss bar id
     */
    String getId();

    /**
     * Set the boss bar title (supports § formatting codes).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *
     *     bar.setTitle("§cDragon raid §7- §fWave 2");
     *     bar.setProgress(0.5);
     * }
     * }</pre>
     *
     * @param title new title text
     */
    void setTitle(String title);

    /**
     * Set progress between 0.0 and 1.0. Values outside of that range are
     * clamped.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *
     *     bar.setProgress(0.75);
     *     c.send("Progress is now " + bar.getProgress());
     * }
     * }</pre>
     *
     * @param progress progress value from 0.0 to 1.0
     */
    void setProgress(float progress);

    /**
     * Get current progress between 0.0 and 1.0.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *
     *     if (bar.getProgress() >= 1)
     *     {
     *         bar.remove();
     *     }
     * }
     * }</pre>
     *
     * @return progress value from 0.0 to 1.0
     */
    float getProgress();

    /**
     * Set bar color: {@code "pink"}, {@code "blue"}, {@code "red"},
     * {@code "green"}, {@code "yellow"}, {@code "purple"} or {@code "white"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *
     *     bar.setColor("purple");
     * }
     * }</pre>
     *
     * @param color color name; unknown names are ignored
     */
    void setColor(String color);

    /**
     * Set bar style: {@code "progress"}, {@code "notched_6"},
     * {@code "notched_10"}, {@code "notched_12"} or {@code "notched_20"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *
     *     bar.setStyle("notched_10");
     * }
     * }</pre>
     *
     * @param style style name; unknown names are ignored
     */
    void setStyle(String style);

    /**
     * Set whether the sky should darken while this boss bar is visible, like
     * during an ender dragon fight.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *
     *     bar.setDarkenSky(true);
     *     bar.setVisible(true);
     * }
     * }</pre>
     *
     * @param darkenSky whether to darken the sky
     */
    void setDarkenSky(boolean darkenSky);

    /**
     * Set whether the ender dragon music should play while this boss bar is
     * visible.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *
     *     bar.setDragonMusic(true);
     * }
     * }</pre>
     *
     * @param dragonMusic whether to play dragon music
     */
    void setDragonMusic(boolean dragonMusic);

    /**
     * Set whether the world fog should thicken while this boss bar is visible.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *
     *     bar.setThickenFog(true);
     * }
     * }</pre>
     *
     * @param thickenFog whether to thicken the fog
     */
    void setThickenFog(boolean thickenFog);

    /**
     * Check whether this boss bar is currently visible.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *
     *     if (bar.isVisible())
     *     {
     *         c.send("Boss bar is shown");
     *     }
     * }
     * }</pre>
     *
     * @return whether the boss bar is visible
     */
    boolean isVisible();

    /**
     * Show or hide this boss bar without removing it. Hidden bars keep their
     * configured players, title and progress.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *
     *     bar.setVisible(false);
     * }
     * }</pre>
     *
     * @param visible whether the boss bar should be visible
     */
    void setVisible(boolean visible);

    /**
     * Show this boss bar to the given player. Adding a player who is already
     * subscribed has no effect.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *     var player = c.getServer().getPlayer("Notch");
     *
     *     if (player !== null)
     *     {
     *         bar.addPlayer(player);
     *     }
     * }
     * }</pre>
     *
     * @param player player who should see the boss bar
     */
    void addPlayer(IScriptPlayer player);

    /**
     * Stop showing this boss bar to the given player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *     var player = c.getServer().getPlayer("Notch");
     *
     *     if (player !== null)
     *     {
     *         bar.removePlayer(player);
     *     }
     * }
     * }</pre>
     *
     * @param player player who should no longer see the boss bar
     */
    void removePlayer(IScriptPlayer player);

    /**
     * Add every online player and keep adding players that join later.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *
     *     bar.setTitle("Server event starts soon");
     *     bar.addAllPlayers();
     * }
     * }</pre>
     */
    void addAllPlayers();

    /**
     * Remove all players from this boss bar and stop automatically adding
     * newly joined players.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *
     *     bar.clearPlayers();
     *     bar.setVisible(false);
     * }
     * }</pre>
     */
    void clearPlayers();

    /**
     * Remove this boss bar from the server and hide it from all players.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var bar = c.getServer().getBossBar("event");
     *
     *     bar.remove();
     *     c.send("Remaining boss bars: " + c.getServer().getBossBarIds());
     * }
     * }</pre>
     */
    void remove();
}
