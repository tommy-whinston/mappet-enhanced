package mchorse.mappet.network.client.scripts;

import mchorse.mappet.client.scripts.ClientTriggerManager;
import mchorse.mappet.network.common.scripts.PacketClientTriggers;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public class ClientHandlerClientTriggers extends ClientMessageHandler<PacketClientTriggers>
{
    @Override
    public void run(ClientPlayerEntity player, PacketClientTriggers message)
    {
        ClientTriggerManager.get().receive(message.data);
    }
}
