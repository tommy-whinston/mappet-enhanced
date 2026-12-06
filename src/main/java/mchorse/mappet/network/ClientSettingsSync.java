package mchorse.mappet.network;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.common.content.PacketClientSettings;
import net.minecraft.server.network.ServerPlayerEntity;

/** Server-side helper that pushes client settings to players. */
public final class ClientSettingsSync
{
    private ClientSettingsSync() {}

    public static void sendTo(ServerPlayerEntity player)
    {
        if (Mappet.clientSettings == null)
        {
            return;
        }

        Dispatcher.sendTo(new PacketClientSettings(Mappet.clientSettings.serializeSyncNBT()), player);
    }
}
