package mchorse.mappet.network.server.content;

import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.network.common.content.PacketClientStates;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;

public class ServerHandlerClientStates extends ServerMessageHandler<PacketClientStates>
{
    @Override
    public void run(ServerPlayerEntity player, PacketClientStates message)
    {
        Character character = Character.get(player);

        if (character != null && message.states != null)
        {
            character.getClientStates().deserializeNBT(message.states);
        }
    }
}
