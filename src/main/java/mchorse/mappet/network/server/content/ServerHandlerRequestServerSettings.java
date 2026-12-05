package mchorse.mappet.network.server.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketRequestServerSettings;
import mchorse.mappet.network.common.content.PacketServerSettings;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerRequestServerSettings extends ServerMessageHandler<PacketRequestServerSettings>
{
    @Override
    public void run(ServerPlayerEntity player, PacketRequestServerSettings message)
    {
        if (!OpHelper.isPlayerOp(player))
        {
            return;
        }

        Dispatcher.sendTo(new PacketServerSettings(Mappet.settings.serializeNBT()), player);
    }
}