package mchorse.mappet.network.server.blocks;

import mchorse.mappet.network.common.blocks.PacketEditConditionModel;
import mchorse.mappet.tile.TileConditionModel;
import mchorse.mappet.utils.WorldUtils;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.block.entity.BlockEntity;

public class ServerHandlerEditConditionModel extends ServerMessageHandler<PacketEditConditionModel>
{
    @Override
    public void run(ServerPlayerEntity player, PacketEditConditionModel message)
    {
        if (!player.isCreative())
        {
            return;
        }

        BlockEntity tile = WorldUtils.getBlockEntity(player.getWorld(), message.pos);

        if (tile instanceof TileConditionModel)
        {
            ((TileConditionModel) tile).readFromNBT(message.tag);
        }
    }
}
