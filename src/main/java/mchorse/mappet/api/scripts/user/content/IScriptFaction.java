package mchorse.mappet.api.scripts.user.content;

/**
 * Script wrapper around a faction definition from the server's factions
 * folder.
 */
public interface IScriptFaction
{
    String getId();

    String getTitle();

    void setTitle(String title);

    int getColor();

    void setColor(int color);

    int getDefaultScore();

    void setDefaultScore(int score);

    String getPlayerAttitude();

    void setPlayerAttitude(String attitude);

    String getOthersAttitude();

    void setOthersAttitude(String attitude);

    /** Attitude of this faction towards another faction id. */
    String getRelation(String factionId);

    void setRelation(String factionId, String attitude);

    boolean save();

    boolean delete();
}
