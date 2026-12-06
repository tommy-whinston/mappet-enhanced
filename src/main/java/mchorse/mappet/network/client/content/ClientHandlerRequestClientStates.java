package mchorse.mappet.network.client.content;

import mchorse.mappet.client.scripts.ClientScriptManager;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketClientStates;
import mchorse.mappet.network.common.content.PacketRequestClientStates;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public class ClientHandlerRequestClientStates extends ClientMessageHandler<PacketRequestClientStates>
{
    @Override
    public void run(ClientPlayerEntity player, PacketRequestClientStates message)
    {
        Dispatcher.sendToServer(new PacketClientStates(ClientScriptManager.get().getStates().serializeNBT()));
    }
}
