package mchorse.mappet.network.client.scripts;

import mchorse.mappet.client.RenderingHandler;
import mchorse.mappet.network.common.scripts.PacketWorldMorph;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerWorldMorph extends ClientMessageHandler<PacketWorldMorph>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketWorldMorph message)
    {
        if (message.morph.morph != null)
        {
            RenderingHandler.worldMorphs.add(message.morph);
        }
    }
}