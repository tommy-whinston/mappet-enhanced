package mchorse.mappet.network.server.content;

import mchorse.mappet.compat.ClientStatesHolder;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientStatesApply;
import mchorse.mappet.network.common.content.PacketClientStatesUpdate;
import mchorse.mappet.server.ClientStatesStore;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerClientStatesUpdate extends ServerMessageHandler<PacketClientStatesUpdate>
{
    @Override
    public void run(ServerPlayerEntity player, PacketClientStatesUpdate message)
    {
        if (!OpHelper.isPlayerOp(player))
        {
            return;
        }

        ServerPlayerEntity target = player.getServer().getPlayerManager().getPlayer(message.target);

        if (target != null)
        {
            NbtCompound states = message.states == null ? new NbtCompound() : message.states;

            ((ClientStatesHolder) target).mappet$getClientStates().deserializeNBT(states);
            ClientStatesStore.put(target.getUuid(), states);
            Dispatcher.sendTo(new PacketClientStatesApply(states), target);
        }
    }
}
