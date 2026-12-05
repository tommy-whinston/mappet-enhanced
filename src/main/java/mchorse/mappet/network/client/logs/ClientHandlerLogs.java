package mchorse.mappet.network.client.logs;

import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.network.common.logs.PacketLogs;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerLogs extends ClientMessageHandler<PacketLogs>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketLogs message)
    {
        GuiMappetDashboard.get(MinecraftClient.getInstance()).logs.receiveServerLogs(message.text);
    }
}