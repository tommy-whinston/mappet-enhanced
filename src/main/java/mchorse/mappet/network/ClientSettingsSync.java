package mchorse.mappet.network;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.common.content.PacketClientScope;
import mchorse.mappet.network.common.content.PacketClientSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;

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

        MinecraftServer server = player.getServer();
        String world = server == null ? "" : server.getSavePath(WorldSavePath.ROOT).getFileName().toString();

        Dispatcher.sendTo(new PacketClientScope(world), player);
        Dispatcher.sendTo(new PacketClientSettings(Mappet.clientSettings.serializeSyncNBT()), player);
    }
}
