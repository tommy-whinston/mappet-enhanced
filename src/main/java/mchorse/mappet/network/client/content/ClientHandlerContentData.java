package mchorse.mappet.network.client.content;

import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.api.utils.ContentFactory;
import mchorse.mappet.client.gui.panels.GuiMappetDashboardPanel;
import mchorse.mappet.network.common.content.PacketContentData;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.gui.screen.Screen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerContentData extends ClientMessageHandler<PacketContentData>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketContentData message)
    {
        Screen screen = MinecraftClient.getInstance().currentScreen;

        if (screen instanceof GuiMappetDashboard)
        {
            GuiMappetDashboard dashboard = (GuiMappetDashboard) screen;
            GuiMappetDashboardPanel panel = message.type.get(dashboard);

            if (panel != null)
            {
                if (message.data == null)
                {
                    if (panel.getData() != null && message.name.equals(panel.getData().getId()))
                    {
                        panel.fill(null, false);
                    }
                }
                else
                {
                    panel.receive(ContentFactory.create(message.type, message.name, message.data), message.allowed);
                }
            }
        }
    }
}
