package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;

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

    /** Local UI context while a client-side UI handler is running. */
    IMappetUIContext getUIContext();

    /**
     * Opens a Mappet UI locally on this client. The UI handler is taken from
     * the builder, or from the current client script when the builder has no
     * function explicitly set.
     */
    void openUI(IMappetUIBuilder builder);

    /** Closes the locally opened Mappet UI, if there is one. */
    void closeUI();

    /** Client-local states, stored in {@code config/mappet/client_states.json}. */
    IMappetStates getStates();
}
