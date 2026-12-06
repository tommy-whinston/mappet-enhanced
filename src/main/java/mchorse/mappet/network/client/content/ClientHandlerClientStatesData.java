package mchorse.mappet.network.client.content;

import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.network.common.content.PacketClientStatesData;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public class ClientHandlerClientStatesData extends ClientMessageHandler<PacketClientStatesData>
{
    @Override
    public void run(ClientPlayerEntity player, PacketClientStatesData message)
    {
        if (GuiMappetDashboard.dashboard != null)
        {
            GuiMappetDashboard.dashboard.clientSettings.fillStates(message.target, message.states);
        }
    }
}
