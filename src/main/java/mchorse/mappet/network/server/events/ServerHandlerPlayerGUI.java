package mchorse.mappet.network.server.events;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.network.common.events.PacketPlayerGUI;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerPlayerGUI extends ServerMessageHandler<PacketPlayerGUI>
{
    @Override
    public void run(ServerPlayerEntity player, PacketPlayerGUI message)
    {
        if (Mappet.settings == null)
        {
            return;
        }

        Trigger trigger = message.open ? Mappet.settings.playerGuiOpen : Mappet.settings.playerGuiClose;

        if (trigger.isEmpty())
        {
            return;
        }

        trigger.trigger(new DataContext(player).set("gui", message.gui));
    }
}
