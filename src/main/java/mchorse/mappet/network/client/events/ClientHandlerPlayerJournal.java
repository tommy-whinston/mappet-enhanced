package mchorse.mappet.network.client.events;

import mchorse.mappet.client.gui.GuiJournalScreen;
import mchorse.mappet.network.common.events.PacketPlayerJournal;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerPlayerJournal extends ClientMessageHandler<PacketPlayerJournal>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketPlayerJournal message)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        mc.setScreen(new GuiJournalScreen(mc));
    }
}