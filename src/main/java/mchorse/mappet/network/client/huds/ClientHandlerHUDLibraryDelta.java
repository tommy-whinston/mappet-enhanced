package mchorse.mappet.network.client.huds;

import mchorse.mappet.client.huds.ClientHUDLibrary;
import mchorse.mappet.network.common.huds.PacketHUDLibraryDelta;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public class ClientHandlerHUDLibraryDelta extends ClientMessageHandler<PacketHUDLibraryDelta>
{
    @Override
    public void run(ClientPlayerEntity player, PacketHUDLibraryDelta message)
    {
        ClientHUDLibrary.receiveDelta(message);
    }
}
