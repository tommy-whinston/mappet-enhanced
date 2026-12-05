package mchorse.mappet.network.client.ui;

import mchorse.mappet.network.common.ui.PacketCloseUI;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerCloseUI extends ClientMessageHandler<PacketCloseUI>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketCloseUI message)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        /* Just in case there will server side grievers who will spam the
         * close UI packets to some players. This check should at least allow
         * players to leave that server/world */
        if (!(mc.currentScreen instanceof GameMenuScreen))
        {
            mc.setScreen(null);
        }
    }
}
