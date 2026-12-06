package mchorse.mappet.network.client.scripts;

import mchorse.mappet.client.scripts.ClientScriptSources;
import mchorse.mappet.network.common.scripts.PacketScriptSources;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public class ClientHandlerScriptSources extends ClientMessageHandler<PacketScriptSources>
{
    @Override
    public void run(ClientPlayerEntity player, PacketScriptSources message)
    {
        ClientScriptSources.receive(message.data);
    }
}
