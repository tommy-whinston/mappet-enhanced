package mchorse.mappet.network.client.content;

import mchorse.mappet.client.scripts.ClientScriptManager;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientStatesRequest;
import mchorse.mappet.network.common.content.PacketClientStatesResponse;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public class ClientHandlerClientStatesRequest extends ClientMessageHandler<PacketClientStatesRequest>
{
    @Override
    public void run(ClientPlayerEntity player, PacketClientStatesRequest message)
    {
        Dispatcher.sendToServer(new PacketClientStatesResponse(message.requester, ClientScriptManager.get().getStates().serializeNBT()));
    }
}
