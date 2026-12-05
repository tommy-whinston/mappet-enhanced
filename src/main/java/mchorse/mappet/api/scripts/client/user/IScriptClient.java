package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.client.MinecraftClient;

/**
 * Client-side view of the local game client.
 */
public interface IScriptClient
{
    IScriptPlayer getPlayer();

    IScriptWorld getWorld();

    MinecraftClient getMinecraft();

    /** Sends NBT data to the server; the server trigger client_data runs automatically. */
    void sendToServer(INBTCompound data);
}
