package mchorse.mappet.network.client.content;

import mchorse.mappet.client.scripts.ClientScriptManager;
import mchorse.mappet.network.common.content.PacketClientStatesApply;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public class ClientHandlerClientStatesApply extends ClientMessageHandler<PacketClientStatesApply>
{
    @Override
    public void run(ClientPlayerEntity player, PacketClientStatesApply message)
    {
        ClientScriptManager.get().applyServerStates(message.states);
    }
}
