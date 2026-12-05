package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.client.MinecraftClient;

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

    /** Sends NBT data to the server. The server trigger {@code client_data} runs automatically. */
    void sendToServer(INBTCompound data);

    /** Runs a synchronized client trigger locally. */
    void runTrigger(String id);

    /** Runs a synchronized client trigger locally with an NBT payload. */
    void runTrigger(String id, INBTCompound data);
}
