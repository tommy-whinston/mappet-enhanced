package mchorse.mappet.network.server;

import mchorse.mappet.Mappet;
import mchorse.mappet.compat.ClientStatesHolder;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.PacketHandshake;
import mchorse.mappet.network.common.content.PacketClientStatesApply;
import mchorse.mappet.server.ClientStatesStore;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class ServerHandlerHandshake extends ServerMessageHandler<PacketHandshake>
{
    @Override
    public void run(ServerPlayerEntity player, PacketHandshake message)
    {
        if (message.protocol != Dispatcher.PROTOCOL_VERSION)
        {
            Mappet.LOGGER.warn(
                "Mappet protocol mismatch: server {} ({}), client {} ({}, {})",
                Dispatcher.PROTOCOL_VERSION, Mappet.VERSION, message.protocol, message.version, player.getName().getString()
            );

            player.networkHandler.disconnect(Text.literal(
                "Mappet protocol mismatch: server " + Dispatcher.PROTOCOL_VERSION + " (" + Mappet.VERSION + "), " +
                "client " + message.protocol + " (" + message.version + "). Update Mappet on both sides."
            ));

            return;
        }

        NbtCompound states = ClientStatesStore.get(player.getUuid());

        if (states != null)
        {
            ((ClientStatesHolder) player).mappet$getClientStates().deserializeNBT(states);
        }

        Dispatcher.sendTo(new PacketClientStatesApply(((ClientStatesHolder) player).mappet$getClientStates().serializeNBT()), player);
    }
}
