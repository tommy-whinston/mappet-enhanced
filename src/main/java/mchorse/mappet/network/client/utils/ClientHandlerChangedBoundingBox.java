package mchorse.mappet.network.client.utils;

import mchorse.mappet.network.common.utils.PacketChangedBoundingBox;
import mchorse.mappet.tile.TileTrigger;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.block.entity.BlockEntity;

public class ClientHandlerChangedBoundingBox extends ClientMessageHandler<PacketChangedBoundingBox>
{

    @Override
    public void run(ClientPlayerEntity entityPlayerSP, PacketChangedBoundingBox message)
    {
        BlockEntity tile = MinecraftClient.getInstance().world.getBlockEntity(message.pos);

        if (tile instanceof TileTrigger)
        {
            ((TileTrigger)tile).boundingBoxPos1 = message.boundingBoxPos1;
            ((TileTrigger)tile).boundingBoxPos2 = message.boundingBoxPos2;
        }

    }
}
