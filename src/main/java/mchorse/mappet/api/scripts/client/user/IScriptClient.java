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
     * Client states, stored locally in {@code config/mappet/states/} for the
     * current server or singleplayer world.
     */
    IMappetStates getStates();

    /**
     * Sends data to the server; the server trigger {@code client_data} runs
     * automatically. Accepts an {@link mchorse.mappet.api.scripts.user.nbt.INBTCompound}
     * or a plain JS object.
     */
    void sendToServer(Object data);

    /**
     * Sends data with a channel. The server trigger {@code client_data} sees
     * it as {@code c.getValue("channel")}.
     *
     * <pre>{@code
     * c.getClient().sendToServer("shop:buy", {item: "sword"});
     * }</pre>
     */
    void sendToServer(String channel, Object data);
}
