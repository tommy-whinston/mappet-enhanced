package mchorse.mappet.network.server.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientSettings;
import mchorse.mappet.network.common.content.PacketRequestClientSettings;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerRequestClientSettings extends ServerMessageHandler<PacketRequestClientSettings>
{
    @Override
    public void run(ServerPlayerEntity player, PacketRequestClientSettings message)
    {
        if (!OpHelper.isPlayerOp(player) || Mappet.clientSettings == null)
        {
            return;
        }

        Dispatcher.sendTo(new PacketClientSettings(Mappet.clientSettings.serializeSyncNBT()), player);
    }
}
