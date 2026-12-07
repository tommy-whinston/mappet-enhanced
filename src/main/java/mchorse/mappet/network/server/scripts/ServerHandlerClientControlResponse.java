package mchorse.mappet.network.server.scripts;

import mchorse.mappet.network.common.scripts.PacketClientControlResponse;
import mchorse.mappet.utils.ClientControlCallbacks;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerClientControlResponse extends ServerMessageHandler<PacketClientControlResponse>
{
    @Override
    public void run(ServerPlayerEntity player, PacketClientControlResponse message)
    {
        ClientControlCallbacks.respond(message.request, message.data);
    }
}
