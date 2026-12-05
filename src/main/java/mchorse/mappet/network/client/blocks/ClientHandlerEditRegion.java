package mchorse.mappet.network.client.blocks;

import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.network.common.blocks.PacketEditRegion;
import mchorse.mappet.tile.TileRegion;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.block.entity.BlockEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerEditRegion extends ClientMessageHandler<PacketEditRegion>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketEditRegion message)
    {
        BlockEntity tile = player.getWorld().getBlockEntity(message.pos);

        if (tile instanceof TileRegion)
        {
            TileRegion region = (TileRegion) tile;

            region.set(message.tag);

            if (message.open)
            {
                GuiMappetDashboard dashboard = GuiMappetDashboard.get(MinecraftClient.getInstance());

                dashboard.panels.setPanel(dashboard.region);
                dashboard.region.fill(region, true);

                MinecraftClient.getInstance().setScreen(dashboard);
            }
        }
    }
}