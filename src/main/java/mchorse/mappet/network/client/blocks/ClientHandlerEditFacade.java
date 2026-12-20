package mchorse.mappet.network.client.blocks;

import mchorse.mappet.client.gui.GuiFacadeScreen;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
import mchorse.mappet.tile.TileFacade;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public class ClientHandlerEditFacade extends ClientMessageHandler<PacketEditFacade>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketEditFacade message)
    {
        BlockEntity blockEntity = player.getWorld().getBlockEntity(message.pos);

        if (blockEntity instanceof TileFacade tile)
        {
            tile.apply(message.tag);

            MinecraftClient client = MinecraftClient.getInstance();
            client.worldRenderer.scheduleBlockRenders(message.pos.getX(), message.pos.getY(), message.pos.getZ(),
                message.pos.getX(), message.pos.getY(), message.pos.getZ());
            client.execute(() -> {
                if (client.world != null && client.world.getBlockEntity(message.pos) == tile)
                {
                    client.worldRenderer.scheduleBlockRenders(message.pos.getX(), message.pos.getY(), message.pos.getZ(),
                        message.pos.getX(), message.pos.getY(), message.pos.getZ());
                }
            });
        }

        if (message.open)
        {
            MinecraftClient.getInstance().setScreen(new GuiFacadeScreen(message));
        }
    }
}
