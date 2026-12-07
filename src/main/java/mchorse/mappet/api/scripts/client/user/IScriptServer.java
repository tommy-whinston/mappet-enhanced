package mchorse.mappet.api.scripts.client.user;

/**
 * Client-side view of the server this client is connected to.
 */
public interface IScriptServer
{
    /** Server address from the current connection/server entry. */
    String getAddress();

    /** Display name from the server list entry. */
    String getName();

    /** Server version string from the server list entry. */
    String getVersion();

    /** Number of players currently known by the client. */
    int getPlayerCount();

    /** Maximum player count advertised by the server, or 0 if unavailable. */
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
     */
    void sendToServer(String channel, Object data);

    boolean isSingleplayer();
}
