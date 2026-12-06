package mchorse.mappet.network.server.content;

import mchorse.mappet.compat.ClientStatesHolder;
import mchorse.mappet.network.common.content.PacketClientStatesPush;
import mchorse.mappet.server.ClientStatesStore;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerClientStatesPush extends ServerMessageHandler<PacketClientStatesPush>
{
    @Override
    public void run(ServerPlayerEntity player, PacketClientStatesPush message)
    {
        NbtCompound states = message.states == null ? new NbtCompound() : message.states;
        ClientStatesHolder holder = (ClientStatesHolder) player;

        holder.mappet$getClientStates().deserializeNBT(states);
        ClientStatesStore.put(player.getUuid(), states);
    }
}
