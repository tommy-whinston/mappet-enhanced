package mchorse.mappet.network.client.blocks;

import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.client.gui.GuiTriggerBlockScreen;
import mchorse.mappet.network.common.blocks.PacketEditTrigger;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerEditTrigger extends ClientMessageHandler<PacketEditTrigger>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketEditTrigger message)
    {
        Trigger left = new Trigger();
        Trigger right = new Trigger();

        left.deserializeNBT(message.left);
        right.deserializeNBT(message.right);

        MinecraftClient.getInstance().setScreen(new GuiTriggerBlockScreen(message.pos, left, right, message.collidable, message.boundingBoxPos1, message.boundingBoxPos2));
    }
}