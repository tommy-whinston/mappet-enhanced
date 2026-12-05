package mchorse.mappet.network.server.events;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.events.PacketPlayerJournal;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerPlayerJournal extends ServerMessageHandler<PacketPlayerJournal>
{
    @Override
    public void run(ServerPlayerEntity player, PacketPlayerJournal message)
    {
        DataContext context = new DataContext(player);

        Mappet.settings.playerJournal.trigger(context);

        if (!context.isCanceled())
        {
            Dispatcher.sendTo(message, player);
        }
    }
}