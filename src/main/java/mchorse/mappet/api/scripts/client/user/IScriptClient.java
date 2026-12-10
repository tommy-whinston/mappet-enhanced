package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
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

    /**
     * Executes the {@code main} function of another client script locally.
     *
     * @param scriptName client script's ID/filename.
     */
    void executeScript(String scriptName);

    /**
     * Executes a function of another client script locally.
     *
     * @param scriptName client script's ID/filename.
     * @param function function name; {@code main} when empty.
     */
    void executeScript(String scriptName, String function);

    /**
     * Executes a function of another client script locally with arguments.
     *
     * <pre>{@code
     * c.getClient().executeScript("example_script.js", "func_with_context", c, 1, 2, 3);
     * c.getClient().executeScript("example_script.js", "func_without_context", 1, 2, 3);
     *
     * // example_script.js
     * function func_with_context(c, arg1, arg2, arg3)
     * {
     *     c.send("arg1: " + arg1 + ", arg2: " + arg2 + ", arg3: " + arg3);
     * }
     *
     * function func_without_context(arg1, arg2, arg3)
     * {
     *     print("arg1: " + arg1 + ", arg2: " + arg2 + ", arg3: " + arg3);
     * }
     * }</pre>
     *
     * @param scriptName client script's ID/filename.
     * @param function function name; {@code main} when empty.
     * @param args arguments passed to the function.
     */
    void executeScript(String scriptName, String function, Object... args);
}
