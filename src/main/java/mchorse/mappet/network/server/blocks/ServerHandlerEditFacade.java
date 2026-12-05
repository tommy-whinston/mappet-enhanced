package mchorse.mappet.network.server.blocks;

import mchorse.mappet.items.ItemFacadeTool;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
import mchorse.mappet.tile.TileFacade;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerEditFacade extends ServerMessageHandler<PacketEditFacade>
{
    @Override
    public void run(ServerPlayerEntity player, PacketEditFacade message)
    {
        if (!ItemFacadeTool.canEdit(player) || player.squaredDistanceTo(
            message.pos.getX() + 0.5D, message.pos.getY() + 0.5D, message.pos.getZ() + 0.5D) > 64.0D)
        {
            return;
        }

        BlockEntity blockEntity = player.getWorld().getBlockEntity(message.pos);

        if (blockEntity instanceof TileFacade tile)
        {
            tile.apply(message.tag);
        }
    }
}
