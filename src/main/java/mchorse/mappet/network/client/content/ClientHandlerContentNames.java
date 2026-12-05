package mchorse.mappet.network.client.content;

import mchorse.mappet.ClientProxy;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.panels.GuiMappetDashboardPanel;
import mchorse.mappet.network.common.content.PacketContentNames;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerContentNames extends ClientMessageHandler<PacketContentNames>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketContentNames message)
    {
        if (message.requestId >= 0)
        {
            ClientProxy.process(message.names, message.requestId);

            return;
        }

        GuiMappetDashboard dashboard = GuiMappetDashboard.get(MinecraftClient.getInstance());
        GuiMappetDashboardPanel panel = message.type.get(dashboard);

        if (panel != null)
        {
            panel.fillNames(message.names);
        }
    }
}