package mchorse.mappet.network.client.npc;

import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.client.gui.GuiNpcStateScreen;
import mchorse.mappet.network.common.npc.PacketNpcState;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerNpcState extends ClientMessageHandler<PacketNpcState>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketNpcState message)
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        NpcState state = new NpcState();

        state.deserializeNBT(message.state);
        mc.setScreen(new GuiNpcStateScreen(mc, message.entityId, state));
    }
}