package mchorse.mappet.network.client.scripts;

import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.network.common.scripts.PacketRepl;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerRepl extends ClientMessageHandler<PacketRepl>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketRepl message)
    {
        GuiMappetDashboard.get(MinecraftClient.getInstance()).script.repl.log(message.code);
    }
}