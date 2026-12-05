package mchorse.mappet.network.client.scripts;

import mchorse.mappet.client.scripts.ClientTriggerManager;
import mchorse.mappet.network.common.scripts.PacketRunClientTrigger;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public class ClientHandlerRunClientTrigger extends ClientMessageHandler<PacketRunClientTrigger>
{
    @Override
    public void run(ClientPlayerEntity player, PacketRunClientTrigger message)
    {
        ClientTriggerManager.get().run(message.id, message.data);
    }
}
