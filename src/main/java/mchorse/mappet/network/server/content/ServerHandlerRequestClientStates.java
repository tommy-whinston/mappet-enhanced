package mchorse.mappet.network.server.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientStates;
import mchorse.mappet.network.common.content.PacketRequestClientStates;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerRequestClientStates extends ServerMessageHandler<PacketRequestClientStates>
{
    @Override
    public void run(ServerPlayerEntity player, PacketRequestClientStates message)
    {
        if (!OpHelper.isPlayerOp(player) || Mappet.clientSettings == null)
        {
            return;
        }

        Dispatcher.sendTo(new PacketClientStates(Mappet.clientSettings.states.serializeNBT()), player);
    }
}
