package mchorse.mappet.network.server.blocks;

import mchorse.mappet.network.common.blocks.PacketEditTrigger;
import mchorse.mappet.tile.TileTrigger;
import mchorse.mappet.utils.WorldUtils;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.block.entity.BlockEntity;

public class ServerHandlerEditTrigger extends ServerMessageHandler<PacketEditTrigger>
{
    @Override
    public void run(ServerPlayerEntity player, PacketEditTrigger message)
    {
        if (!player.isCreative())
        {
            return;
        }

        BlockEntity tile = WorldUtils.getBlockEntity(player.getWorld(), message.pos);

        if (tile instanceof TileTrigger)
        {
            ((TileTrigger) tile).set(message.left, message.right, message.collidable, message.boundingBoxPos1, message.boundingBoxPos2);
        }
    }
}