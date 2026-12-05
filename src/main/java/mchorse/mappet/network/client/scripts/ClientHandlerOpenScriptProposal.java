package mchorse.mappet.network.client.scripts;

import mchorse.mappet.client.gui.GuiScriptProposalScreen;
import mchorse.mappet.network.common.scripts.PacketOpenScriptProposal;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public class ClientHandlerOpenScriptProposal extends ClientMessageHandler<PacketOpenScriptProposal>
{
    @Override @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketOpenScriptProposal message)
    {
        MinecraftClient.getInstance().setScreen(new GuiScriptProposalScreen());
    }
}
