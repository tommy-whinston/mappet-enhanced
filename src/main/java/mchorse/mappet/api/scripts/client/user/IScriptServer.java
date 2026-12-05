package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.nbt.INBTCompound;

/**
 * Client-side view of the server this client is connected to.
 */
public interface IScriptServer
{
    /** Sends NBT data to the server; the server trigger client_data runs automatically. */
    void sendToServer(INBTCompound data);

    boolean isSingleplayer();
}
