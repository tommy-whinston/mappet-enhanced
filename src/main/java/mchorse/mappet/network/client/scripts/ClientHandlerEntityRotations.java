package mchorse.mappet.network.client.scripts;

import mchorse.mappet.network.common.scripts.PacketEntityRotations;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerEntityRotations extends ClientMessageHandler<PacketEntityRotations>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketEntityRotations message)
    {
        Entity entity = player.getWorld().getEntityById(message.entityId);

        if (entity != null)
        {
            entity.refreshPositionAndAngles(entity.getX(), entity.getY(), entity.getZ(), message.yaw, message.pitch);
            entity.setHeadYaw(message.yawHead);

            if (entity instanceof LivingEntity)
            {
                ((LivingEntity) entity).bodyYaw = message.yawHead;
            }
        }
    }
}
