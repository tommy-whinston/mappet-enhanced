package mchorse.mappet.network.client.npc;

import mchorse.mappet.client.gui.GuiNpcToolScreen;
import mchorse.mappet.network.common.npc.PacketNpcList;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerNpcList extends ClientMessageHandler<PacketNpcList>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketNpcList message)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (message.isStates)
        {
            if (mc.currentScreen instanceof GuiNpcToolScreen)
            {
                GuiNpcToolScreen tool = (GuiNpcToolScreen) mc.currentScreen;

                tool.states.clear();
                tool.states.add(message.states);
                tool.states.sort();
            }
        }
        else
        {
            mc.setScreen(new GuiNpcToolScreen(mc, message.npcs, message.states));
        }
    }
}