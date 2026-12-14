package mchorse.mappet.network.server.blocks;

import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.items.ItemFacadeTool;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
import mchorse.mappet.tile.TileFacade;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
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
            BlockState target = BlockFacade.buildState(message.form, message.facing, message.half);

            if (target.getBlock() == mchorse.mappet.Mappet.facadeStairsBlock)
            {
                target = mchorse.mappet.blocks.BlockFacadeStairs.withShape(target,
                    player.getWorld(), message.pos);
            }

            if (target != tile.getCachedState() && (target.getBlock() != tile.getCachedState().getBlock()
                || !target.equals(tile.getCachedState())))
            {
                player.getWorld().setBlockState(message.pos, target,
                    Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
                player.getWorld().updateNeighbors(message.pos, target.getBlock());

                if (target.getBlock() == mchorse.mappet.Mappet.facadeStairsBlock)
                {
                    mchorse.mappet.blocks.BlockFacadeStairs.updateNeighborhood(player.getWorld(), message.pos);
                }

                if (player.getWorld().getBlockEntity(message.pos) instanceof TileFacade refreshed)
                {
                    tile = refreshed;
                }
            }

            tile.apply(message.tag);
        }
    }
}
