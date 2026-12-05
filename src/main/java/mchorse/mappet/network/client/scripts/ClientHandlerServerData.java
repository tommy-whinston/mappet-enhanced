package mchorse.mappet.network.client.scripts;

import mchorse.mappet.client.scripts.ClientTriggerManager;
import mchorse.mappet.network.common.scripts.PacketServerData;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public class ClientHandlerServerData extends ClientMessageHandler<PacketServerData>
{
    @Override
    public void run(ClientPlayerEntity player, PacketServerData message)
    {
        ClientTriggerManager.get().run("server_data", message.data);
    }
}
