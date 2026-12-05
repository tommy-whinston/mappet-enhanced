package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.nbt.INBTCompound;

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

    /** Sends NBT data to the server; the server trigger client_data runs automatically. */
    void sendToServer(INBTCompound data);

    boolean isSingleplayer();
}
