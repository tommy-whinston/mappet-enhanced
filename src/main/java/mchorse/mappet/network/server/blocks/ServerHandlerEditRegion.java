package mchorse.mappet.network.server.blocks;

import mchorse.mappet.network.common.blocks.PacketEditRegion;
import mchorse.mappet.tile.TileRegion;
import mchorse.mappet.utils.WorldUtils;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.block.entity.BlockEntity;

public class ServerHandlerEditRegion extends ServerMessageHandler<PacketEditRegion>
{
    @Override
    public void run(ServerPlayerEntity player, PacketEditRegion message)
    {
        if (!player.isCreative())
        {
            return;
        }

        BlockEntity tile = WorldUtils.getBlockEntity(player.getWorld(), message.pos);

        if (tile instanceof TileRegion)
        {
            ((TileRegion) tile).set(message.tag);
        }
    }
}