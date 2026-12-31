package mchorse.mappet.api.scripts.client.user;

/**
 * Client-side view of the server this client is connected to.
 *
 * <p>Available as {@code c.getServer()} in client scripts. It exposes connection
 * information and allows sending data back to the server via
 * {@link #sendToServer(Object)}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var server = c.getServer();
 *
 *     c.send("Connected to " + server.getName() + " (" + server.getAddress() + ")");
 *     c.send("Version: " + server.getVersion() + ", players: " + server.getPlayerCount() + "/" + server.getMaxPlayers());
 *
 *     if (server.isSingleplayer())
 *     {
 *         c.send("Playing in singleplayer");
 *     }
 *
 *     // Notify the server; the client_data trigger receives this payload
 *     server.sendToServer("status", {action: "ping", online: server.getPlayerCount()});
 * }
 * }</pre>
 */
public interface IScriptServer
{
    /**
     * Get the server address from the current connection or server list entry.
     * Returns an empty string when no address is available.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var server = c.getServer();
     *
     *     c.send("Connected to: " + server.getAddress());
     * }
     * }</pre>
     *
     * @return server address, or an empty string
     */
    String getAddress();

    /**
     * Get the display name from the server list entry. Returns
     * {@code "Singleplayer"} when playing in a local world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var server = c.getServer();
     *
     *     c.send("Server name: " + server.getName());
     * }
     * }</pre>
     *
     * @return server display name
     */
    String getName();

    /**
     * Get the server version string from the server list entry. Falls back to
     * the client's game version when the server entry has no version.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var server = c.getServer();
     *
     *     c.send("Server version: " + server.getVersion());
     * }
     * }</pre>
     *
     * @return server version string
     */
    String getVersion();

    /**
     * Get the number of players currently known by the client (the tab player
     * list), or 0/1 in singleplayer when no network handler is available.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var server = c.getServer();
     *
     *     c.send("Players online: " + server.getPlayerCount() + "/" + server.getMaxPlayers());
     * }
     * }</pre>
     *
     * @return number of known online players
     */
    int getPlayerCount();

    /**
     * Get the maximum player count advertised by the server list entry, or 0
     * when that information is unavailable.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var server = c.getServer();
     *
     *     c.send("Max players: " + server.getMaxPlayers());
     * }
     * }</pre>
     *
     * @return maximum player count, or 0
     */
    int getMaxPlayers();

    /**
     * Sends data to the server; the server trigger {@code client_data} runs
     * automatically. Accepts an {@link mchorse.mappet.api.scripts.user.nbt.INBTCompound}
     * or a plain JS object, which is converted to NBT using the same rules as
     * {@link mchorse.mappet.api.scripts.user.factory.IScriptFactory#createCompoundFromJS(Object)}.
     *
     * <pre>{@code
     * server.sendToServer({action: "ping", value: 1});
     * }</pre>
     */
    void sendToServer(Object data);

    /**
     * Sends data with a channel. The server trigger {@code client_data} sees
     * it as {@code c.getValue("channel")}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getServer().sendToServer("shop:buy", {item: "minecraft:diamond", count: 1});
     * }
     * }</pre>
     *
     * @param channel channel name passed to the server trigger
     * @param data NBT compound or plain JS object to send
     */
    void sendToServer(String channel, Object data);

    /**
     * Return whether the client is currently running a singleplayer world.
     * Returns {@code false} when connected to a remote server.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getServer().isSingleplayer())
     *     {
     *         c.send("Playing in singleplayer");
     *     }
     * }
     * }</pre>
     *
     * @return true if playing in singleplayer
     */
    boolean isSingleplayer();
}
