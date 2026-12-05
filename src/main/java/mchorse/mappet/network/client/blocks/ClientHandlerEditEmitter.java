package mchorse.mappet.network.client.blocks;

import mchorse.mappet.client.gui.GuiEmitterBlockScreen;
import mchorse.mappet.network.common.blocks.PacketEditEmitter;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerEditEmitter extends ClientMessageHandler<PacketEditEmitter>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketEditEmitter message)
    {
        MinecraftClient.getInstance().setScreen(new GuiEmitterBlockScreen(message));
    }
}