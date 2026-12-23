package mchorse.mappet.network.client.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.common.blocks.PacketCustomBlocksSync;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public class ClientHandlerCustomBlocks extends ClientMessageHandler<PacketCustomBlocksSync>
{
    @Override
    public void run(ClientPlayerEntity player, PacketCustomBlocksSync message)
    {
        if (Mappet.customBlocks != null)
        {
            Mappet.customBlocks.applySnapshot(message.blocks);
        }

        if (Mappet.creativeTabs != null)
        {
            Mappet.creativeTabs.applySnapshot(message.tabs);
        }

        MinecraftClient client = MinecraftClient.getInstance();

        client.execute(() -> client.reloadResources());
    }
}
