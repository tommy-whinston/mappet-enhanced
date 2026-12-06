package mchorse.mappet.network.client.content;

import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.scripts.ClientScriptManager;
import mchorse.mappet.network.common.content.PacketClientStates;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public class ClientHandlerClientStates extends ClientMessageHandler<PacketClientStates>
{
    @Override
    public void run(ClientPlayerEntity player, PacketClientStates message)
    {
        ClientScriptManager.get().applySyncedStates(message.states);

        if (GuiMappetDashboard.dashboard != null)
        {
            GuiMappetDashboard.dashboard.clientSettings.fillStates(message.states);
        }
    }
}
