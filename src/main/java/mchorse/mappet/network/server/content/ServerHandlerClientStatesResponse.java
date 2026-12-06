package mchorse.mappet.network.server.content;

import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientStatesData;
import mchorse.mappet.network.common.content.PacketClientStatesResponse;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerClientStatesResponse extends ServerMessageHandler<PacketClientStatesResponse>
{
    @Override
    public void run(ServerPlayerEntity player, PacketClientStatesResponse message)
    {
        ServerPlayerEntity requester = player.getServer().getPlayerManager().getPlayer(message.requester);

        if (requester == null || !OpHelper.isPlayerOp(requester))
        {
            return;
        }

        Dispatcher.sendTo(new PacketClientStatesData(player.getName().getString(), message.states), requester);
    }
}
