package mchorse.mappet.network.server.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientSettings;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerClientSettings extends ServerMessageHandler<PacketClientSettings>
{
    @Override
    public void run(ServerPlayerEntity player, PacketClientSettings message)
    {
        if (!OpHelper.isPlayerOp(player) || Mappet.clientSettings == null)
        {
            return;
        }

        Mappet.clientSettings.deserializeSyncNBT(message.tag);
        Mappet.clientSettings.save();

        NbtCompound tag = Mappet.clientSettings.serializeSyncNBT();

        for (ServerPlayerEntity p : player.getServer().getPlayerManager().getPlayerList())
        {
            Dispatcher.sendTo(new PacketClientSettings(tag.copy()), p);
        }
    }
}
