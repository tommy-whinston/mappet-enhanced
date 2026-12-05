package mchorse.mappet.network.client.npc;

import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.network.common.npc.PacketNpcStateChange;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerNpcStateChange extends ClientMessageHandler<PacketNpcStateChange>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketNpcStateChange message)
    {
        Entity entity = player.getWorld().getEntityById(message.id);

        if (entity instanceof EntityNpc)
        {
            ((EntityNpc) entity).setState(message.state, true);
        }
    }
}
