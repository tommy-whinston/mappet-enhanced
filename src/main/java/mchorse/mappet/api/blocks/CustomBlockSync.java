package mchorse.mappet.api.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.blocks.PacketCustomBlocksSync;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

/** Broadcasts config definitions to clients so blocks/models/tabs update without restarts. */
public final class CustomBlockSync
{
    private CustomBlockSync() {}

    public static PacketCustomBlocksSync createPacket()
    {
        NbtCompound blocks = Mappet.customBlocks == null ? new NbtCompound() : Mappet.customBlocks.createSnapshot();
        NbtCompound tabs = Mappet.creativeTabs == null ? new NbtCompound() : Mappet.creativeTabs.createSnapshot();
        NbtCompound items = Mappet.customItems == null ? new NbtCompound() : Mappet.customItems.createSnapshot();

        return new PacketCustomBlocksSync(blocks, tabs, items);
    }

    public static void sendTo(ServerPlayerEntity player)
    {
        if (player != null)
        {
            Dispatcher.sendTo(createPacket(), player);
        }
    }

    public static void broadcast()
    {
        MinecraftServer server = Mappet.server;

        if (server == null)
        {
            return;
        }

        PacketCustomBlocksSync packet = createPacket();

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList())
        {
            Dispatcher.sendTo(packet, player);
        }
    }
}
