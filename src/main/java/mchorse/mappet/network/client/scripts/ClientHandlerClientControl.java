package mchorse.mappet.network.client.scripts;

import mchorse.mappet.client.scripts.ClientControl;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketClientControl;
import mchorse.mappet.network.common.scripts.PacketClientControlResponse;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ClientHandlerClientControl extends ClientMessageHandler<PacketClientControl>
{
    @Override
    public void run(ClientPlayerEntity player, PacketClientControl message)
    {
        NbtCompound response = ClientControl.handle(message.action, message.data);

        if (message.request != null)
        {
            Dispatcher.sendToServer(new PacketClientControlResponse(message.request, response));
        }
    }
}
