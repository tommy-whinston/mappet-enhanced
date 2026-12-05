package mchorse.mappet.network.server.npc;

import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.network.common.npc.PacketNpcJump;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerNpcJump extends ServerMessageHandler<PacketNpcJump>
{
    @Override
    public void run(ServerPlayerEntity player, PacketNpcJump message)
    {
        Entity npc = player.getWorld().getEntityById(message.entityId);

        if (npc instanceof EntityNpc)
        {
            EntityNpc entityNpc = (EntityNpc) npc;
            float jumpPower = message.getJumpPower();

            if (entityNpc.isOnGround())
            {
                entityNpc.setVelocity(entityNpc.getVelocity().add(0, jumpPower, 0));
            }
        }
    }
}