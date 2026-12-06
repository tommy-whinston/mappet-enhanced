package mchorse.mappet.network.server.content;

import mchorse.mappet.compat.ClientStatesHolder;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientStatesData;
import mchorse.mappet.network.common.content.PacketRequestClientStates;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerRequestClientStates extends ServerMessageHandler<PacketRequestClientStates>
{
    @Override
    public void run(ServerPlayerEntity player, PacketRequestClientStates message)
    {
        if (!OpHelper.isPlayerOp(player))
        {
            return;
        }

        ServerPlayerEntity target = player.getServer().getPlayerManager().getPlayer(message.target);

        if (target != null && target != player)
        {
            NbtCompound states = ((ClientStatesHolder) target).mappet$getClientStates().serializeNBT();

            Dispatcher.sendTo(new PacketClientStatesData(target.getName().getString(), states), player);
        }
    }
}
