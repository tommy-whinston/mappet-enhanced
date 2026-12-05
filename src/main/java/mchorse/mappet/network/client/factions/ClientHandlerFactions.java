package mchorse.mappet.network.client.factions;

import mchorse.mappet.client.gui.GuiJournalScreen;
import mchorse.mappet.network.common.factions.PacketFactions;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerFactions extends ClientMessageHandler<PacketFactions>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketFactions message)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.currentScreen instanceof GuiJournalScreen)
        {
            ((GuiJournalScreen) mc.currentScreen).fillFactions(message.factions, message.states);
        }
    }
}