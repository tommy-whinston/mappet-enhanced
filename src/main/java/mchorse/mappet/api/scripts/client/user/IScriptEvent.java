package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.client.MinecraftClient;

import java.util.Map;

/**
 * Client-side script event passed to the script's {@code main} function as
 * the {@code c} variable.
 */
public interface IScriptEvent
{
    /** ID of the client script being executed. */
    String getScript();

    /** Function which is currently being executed. */
    String getFunction();

    /** Local client. */
    IScriptClient getClient();

    /** Server connection. */
    IScriptServer getServer();

    /** Local player, or null if no world is loaded. */
    IScriptPlayer getPlayer();

    /** Local world, or null if no world is loaded. */
    IScriptWorld getWorld();

    /** Raw Minecraft client, for advanced use. */
    MinecraftClient getMinecraft();

    /** Sends a chat message to the local player. */
    void send(String message);

    /** Sends a command to the server as the local player. */
    void executeCommand(String command);

    /** Writes a message to the game log. */
    void log(String message);

    /** Client-local states, stored in {@code config/mappet/client_states.json}. */
    IMappetStates getStates();

    /** NBT payload of a client trigger, or null for regular script execution. */
    INBTCompound getData();

    /** Extra event values as a map. */
    Map<String, Object> getValues();

    /**
     * Get one event value. Compounds become JS objects and lists become JS
     * arrays, so nested data can be read as {@code data.id} instead of
     * {@code data.getInt("id")}.
     */
    Object getValue(String key);

    /** Set one event value. */
    void setValue(String key, Object value);

    /**
     * Sends data to the server. The server trigger {@code client_data} runs
     * automatically. Accepts an {@link INBTCompound} or a plain JS object,
     * which is converted to NBT using the same rules as
     * {@link mchorse.mappet.api.scripts.user.IScriptFactory#createCompoundFromJS(Object)}.
     */
    void sendToServer(Object data);
}
