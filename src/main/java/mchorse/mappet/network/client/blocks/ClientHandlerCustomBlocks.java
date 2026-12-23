package mchorse.mappet.network.client.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.common.blocks.PacketCustomBlocksSync;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;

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

        client.execute(() -> {
            refreshCreativeTabs(client);
            client.reloadResources();
        });
    }

    /** Rebuilds creative tab entries/icons from the refreshed definitions. */
    private static void refreshCreativeTabs(MinecraftClient client)
    {
        if (client.player == null || client.world == null)
        {
            return;
        }

        try
        {
            ItemGroup.DisplayContext context = new ItemGroup.DisplayContext(
                client.player.networkHandler.getEnabledFeatures(),
                client.player.isCreativeLevelTwoOp(),
                client.world.getRegistryManager());
            /* Update every pool slot too, so removed tabs clear their search entries. */
            java.util.List<ItemGroup> groups = Registries.ITEM_GROUP.stream().toList();

            for (ItemGroup group : groups)
            {
                group.updateEntries(context);
            }

            /* Search tab collects stacks from other groups, so refresh it last. */
            ItemGroup search = ItemGroups.getSearchGroup();

            if (search != null)
            {
                search.updateEntries(context);
            }
        }
        catch (Exception ignored)
        {
        }
    }
}
