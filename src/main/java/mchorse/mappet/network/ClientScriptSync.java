package mchorse.mappet.network;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.IContentType;
import mchorse.mappet.network.common.scripts.PacketClientScripts;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Collection;

/** Server-side helper that pushes the client-script snapshot to players. */
public final class ClientScriptSync
{
    private ClientScriptSync() {}

    public static boolean isClientScripts(IContentType type)
    {
        return type != null && "CLIENT_SCRIPTS".equals(type.getName());
    }

    public static void sendTo(ServerPlayerEntity player)
    {
        if (Mappet.clientScripts == null)
        {
            return;
        }

        Dispatcher.sendTo(new PacketClientScripts(Mappet.clientScripts.getDefinitions()), player);
    }

    public static void broadcast()
    {
        if (Mappet.server == null)
        {
            return;
        }

        Collection<ServerPlayerEntity> players = Mappet.server.getPlayerManager().getPlayerList();

        for (ServerPlayerEntity player : players)
        {
            sendTo(player);
        }
    }
}
