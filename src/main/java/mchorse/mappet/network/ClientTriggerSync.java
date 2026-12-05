package mchorse.mappet.network;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.common.scripts.PacketClientTriggers;
import net.minecraft.server.network.ServerPlayerEntity;

/** Server-side helper that pushes the client-trigger snapshot to players. */
public final class ClientTriggerSync
{
    private ClientTriggerSync() {}

    public static void sendTo(ServerPlayerEntity player)
    {
        if (Mappet.settings == null)
        {
            return;
        }

        Dispatcher.sendTo(new PacketClientTriggers(Mappet.settings.registeredClient), player);
    }

    public static void broadcast()
    {
        if (Mappet.server == null || Mappet.settings == null)
        {
            return;
        }

        for (ServerPlayerEntity player : Mappet.server.getPlayerManager().getPlayerList())
        {
            sendTo(player);
        }
    }
}
