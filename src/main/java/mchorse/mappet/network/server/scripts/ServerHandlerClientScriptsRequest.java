package mchorse.mappet.network.server.scripts;

import mchorse.mappet.network.ClientScriptSync;
import mchorse.mappet.network.common.scripts.PacketClientScriptsRequest;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerClientScriptsRequest extends ServerMessageHandler<PacketClientScriptsRequest>
{
    @Override
    public void run(ServerPlayerEntity player, PacketClientScriptsRequest message)
    {
        ClientScriptSync.sendTo(player);
    }
}
