package mchorse.mappet.network.server.blocks;

import mchorse.mappet.network.common.blocks.PacketEditEmitter;
import mchorse.mappet.tile.TileEmitter;
import mchorse.mappet.utils.WorldUtils;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.block.entity.BlockEntity;

public class ServerHandlerEditEmitter extends ServerMessageHandler<PacketEditEmitter>
{
    @Override
    public void run(ServerPlayerEntity player, PacketEditEmitter message)
    {
        if (!player.isCreative())
        {
            return;
        }

        BlockEntity tile = WorldUtils.getBlockEntity(player.getWorld(), message.pos);

        if (tile instanceof TileEmitter)
        {
            ((TileEmitter) tile).setExpression(message);
        }
    }
}