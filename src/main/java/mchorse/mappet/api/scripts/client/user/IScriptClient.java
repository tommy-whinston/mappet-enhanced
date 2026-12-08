package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import net.minecraft.client.MinecraftClient;

/**
 * Client-side view of the local game client.
 */
public interface IScriptClient
{
    IScriptWorld getWorld();

    MinecraftClient getMinecraft();

    /** Current latency to the server in milliseconds (0 in singleplayer). */
    int getPing();

    /** Server address, or an empty string in singleplayer. */
    String getServerAddress();

    /** Whether the client is in singleplayer. */
    boolean isSingleplayer();

    /** Number of players currently listed in the tab list. */
    int getPlayerCount();

    /**
     * Client states, stored locally in {@code config/mappet/states/} for the
     * current server or singleplayer world.
     */
    IMappetStates getStates();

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
}
