package mchorse.mappet.network.server.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientStates;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerClientStates extends ServerMessageHandler<PacketClientStates>
{
    @Override
    public void run(ServerPlayerEntity player, PacketClientStates message)
    {
        if (!OpHelper.isPlayerOp(player) || Mappet.clientSettings == null)
        {
            return;
        }

        Mappet.clientSettings.states.deserializeNBT(message.states);
        Mappet.clientSettings.save();

        NbtCompound tag = Mappet.clientSettings.states.serializeNBT();

        for (ServerPlayerEntity p : player.getServer().getPlayerManager().getPlayerList())
        {
            if (p != player)
            {
                Dispatcher.sendTo(new PacketClientStates(tag.copy()), p);
            }
        }
    }
}
