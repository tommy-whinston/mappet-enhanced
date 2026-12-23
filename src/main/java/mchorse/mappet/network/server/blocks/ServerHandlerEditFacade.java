package mchorse.mappet.network.server.blocks;

import mchorse.mappet.blocks.FacadeBlockSupport;
import mchorse.mappet.items.ItemFacadeTool;
import mchorse.mappet.network.common.blocks.PacketEditFacade;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.utils.FacadeForm;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;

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
            BlockState beforeState = tile.getCachedState();
            NbtCompound beforeTag = tile.writeFacadeNbt(new NbtCompound());
            boolean newDoor = message.form == FacadeForm.DOOR && FacadeForm.of(beforeState) != FacadeForm.DOOR;
            boolean applied = FacadeBlockSupport.applyEditorForm(player.getWorld(), message.pos, message.form,
                message.facing, message.half);

            if (player.getWorld().getBlockEntity(message.pos) instanceof TileFacade refreshed)
            {
                refreshed.apply(message.tag);

                if (newDoor && applied)
                {
                    FacadeBlockSupport.copyFacadeDataToPartner(player.getWorld(), message.pos, message.tag);
                }

                BlockState afterState = refreshed.getCachedState();
                NbtCompound afterTag = refreshed.writeFacadeNbt(new NbtCompound());

                if (!beforeState.equals(afterState) || !sameSettings(beforeTag, afterTag))
                {
                    FacadeBlockSupport.fireEvent(refreshed.triggerEdit, player.getWorld(), message.pos, player,
                        null, null, afterState);
                }
            }
        }
    }

    private static boolean sameSettings(NbtCompound before, NbtCompound after)
    {
        NbtCompound a = before.copy();
        NbtCompound b = after.copy();

        for (String key : new ArrayList<String>(a.getKeys()))
        {
            if (key.startsWith("Trigger"))
            {
                a.remove(key);
            }
        }

        for (String key : new ArrayList<String>(b.getKeys()))
        {
            if (key.startsWith("Trigger"))
            {
                b.remove(key);
            }
        }

        return a.equals(b);
    }
}
