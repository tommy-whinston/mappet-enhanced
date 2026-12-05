package mchorse.mappet.network.server.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.common.scripts.PacketClick;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;

public class ServerHandlerClick extends ServerMessageHandler<PacketClick>
{
    @Override
    public void run(ServerPlayerEntity player, PacketClick message)
    {
        if (message.hand == Hand.MAIN_HAND && !Mappet.settings.playerLeftClick.isEmpty())
        {
            Mappet.settings.playerLeftClick.trigger(player);
        }
        else if (message.hand == Hand.OFF_HAND && !Mappet.settings.playerRightClick.isEmpty())
        {
            Mappet.settings.playerRightClick.trigger(player);
        }
    }
}