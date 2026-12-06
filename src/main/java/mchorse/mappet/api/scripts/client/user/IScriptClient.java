package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import net.minecraft.client.MinecraftClient;

/**
 * Client-side view of the local game client.
 */
public interface IScriptClient
{
    IScriptPlayer getPlayer();

    IScriptWorld getWorld();

    MinecraftClient getMinecraft();

    /** Current latency to the server in milliseconds (0 in singleplayer). */
    int getPing();

    /**
     * Client states. They are stored locally and kept separately for every
     * server and singleplayer world in {@code config/mappet/client_states/}.
     */
    IMappetStates getStates();

    /**
     * Sends data to the server; the server trigger {@code client_data} runs
     * automatically. Accepts an {@link mchorse.mappet.api.scripts.user.nbt.INBTCompound}
     * or a plain JS object.
     */
    void sendToServer(Object data);
}
