package mchorse.mappet.network.client.scripts;

import mchorse.mappet.client.scripts.ClientScriptManager;
import mchorse.mappet.network.common.scripts.PacketClientScripts;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public class ClientHandlerClientScripts extends ClientMessageHandler<PacketClientScripts>
{
    @Override
    public void run(ClientPlayerEntity player, PacketClientScripts message)
    {
        ClientScriptManager.get().receiveChunk(
            message.kind,
            message.version,
            message.baseVersion,
            message.transferId,
            message.index,
            message.total,
            message.compressed,
            message.size,
            message.data
        );
    }
}
