package mchorse.mappet.network.server.content;

import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketContentNames;
import mchorse.mappet.network.common.content.PacketContentRequestNames;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;

public class ServerHandlerContentRequestNames extends ServerMessageHandler<PacketContentRequestNames>
{
    @Override
    public void run(ServerPlayerEntity player, PacketContentRequestNames message)
    {
        List<String> names = new ArrayList<String>(message.type.getManager().getKeys());

        Dispatcher.sendTo(new PacketContentNames(message.type, names, message.requestId), player);
    }
}
