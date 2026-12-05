package mchorse.mappet.network.server.events;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.common.events.PacketEventHotkey;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerEventHotkey extends ServerMessageHandler<PacketEventHotkey>
{
    @Override
    public void run(ServerPlayerEntity player, PacketEventHotkey message)
    {
        Mappet.settings.hotkeys.execute(player, message.keycode, message.down);
    }
}