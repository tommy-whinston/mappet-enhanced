package mchorse.mappet.network.server.content;

import mchorse.mappet.compat.ClientStatesHolder;
import mchorse.mappet.network.common.content.PacketClientStatesPush;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerClientStatesPush extends ServerMessageHandler<PacketClientStatesPush>
{
    @Override
    public void run(ServerPlayerEntity player, PacketClientStatesPush message)
    {
        ((ClientStatesHolder) player).mappet$getClientStates().deserializeNBT(
            message.states == null ? new net.minecraft.nbt.NbtCompound() : message.states
        );
    }
}
