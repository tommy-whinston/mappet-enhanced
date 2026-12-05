package mchorse.mappet.network.server.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.ClientTriggerSync;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketServerSettings;
import mchorse.mappet.network.common.events.PacketEventHotkeys;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerServerSettings extends ServerMessageHandler<PacketServerSettings>
{
    @Override
    public void run(ServerPlayerEntity player, PacketServerSettings message)
    {
        if (!OpHelper.isPlayerOp(player))
        {
            return;
        }

        Mappet.settings.deserializeNBT(message.tag);
        Mappet.settings.save();
        ClientTriggerSync.broadcast();

        NbtCompound tag = Mappet.settings.serializeNBT();

        for (ServerPlayerEntity p : player.getServer().getPlayerManager().getPlayerList())
        {
            Dispatcher.sendTo(new PacketEventHotkeys(Mappet.settings), p);

            if (p != player && OpHelper.isPlayerOp(p))
            {
                Dispatcher.sendTo(new PacketServerSettings(tag.copy()), p);
            }
        }
    }
}