package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.data.ScriptVector;

/**
 * Client-safe view of the local player.
 */
public interface IScriptPlayer
{
    /** Player's profile name. */
    String getName();

    /** Player's UUID as a string. */
    String getUUID();

    /** Player's position as a script vector ({@code .x}, {@code .y}, {@code .z}). */
    ScriptVector getPosition();

    /** Player's yaw in degrees. */
    float getYaw();

    /** Player's pitch in degrees. */
    float getPitch();

    /** World in which the player currently is. */
    IScriptWorld getWorld();

    /** Sends a chat message to this player. */
    void send(String message);

    /** Player's game mode ID (0 - survival, 1 - creative, etc.). */
    int getGameMode();
}
