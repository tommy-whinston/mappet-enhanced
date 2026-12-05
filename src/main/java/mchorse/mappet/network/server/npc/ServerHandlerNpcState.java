package mchorse.mappet.network.server.npc;

import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.network.common.npc.PacketNpcState;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerNpcState extends ServerMessageHandler<PacketNpcState>
{
    @Override
    public void run(ServerPlayerEntity player, PacketNpcState message)
    {
        Entity npc = player.getWorld().getEntityById(message.entityId);

        if (npc instanceof EntityNpc)
        {
            NpcState state = new NpcState();

            state.deserializeNBT(message.state);
            ((EntityNpc) npc).setState(state, true);
        }
    }
}
