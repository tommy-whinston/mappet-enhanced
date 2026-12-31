package mchorse.mappet.api.scripts.user.bossbar;

import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;

/**
 * Script wrapper around a server boss bar.
 *
 * <p>Obtained via {@code c.getServer().getBossBar("id")}. Each id is unique per
 * server; requesting the same id again returns the same boss bar.</p>
 */
public interface IScriptBossBar
{
    /** Unique id of this boss bar. */
    String getId();

    /** Set the boss bar title (supports § formatting codes). */
    void setTitle(String title);

    /** Set progress between 0.0 and 1.0. */
    void setProgress(float progress);

    /** Get current progress between 0.0 and 1.0. */
    float getProgress();

    /**
     * Set bar color: {@code "pink"}, {@code "blue"}, {@code "red"},
     * {@code "green"}, {@code "yellow"}, {@code "purple"} or {@code "white"}.
     */
    void setColor(String color);

    /**
     * Set bar style: {@code "progress"}, {@code "notched_6"},
     * {@code "notched_10"}, {@code "notched_12"} or {@code "notched_20"}.
     */
    void setStyle(String style);

    void setDarkenSky(boolean darkenSky);

    void setDragonMusic(boolean dragonMusic);

    void setThickenFog(boolean thickenFog);

    boolean isVisible();

    void setVisible(boolean visible);

    void addPlayer(IScriptPlayer player);

    void removePlayer(IScriptPlayer player);

    /** Add every online player and keep adding players that join later. */
    void addAllPlayers();

    void clearPlayers();

    /** Remove this boss bar from the server and hide it from all players. */
    void remove();
}
