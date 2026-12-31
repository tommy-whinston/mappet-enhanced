package mchorse.mappet.network.server.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.states.States;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.network.common.content.PacketStates;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

public class ServerHandlerStates extends ServerMessageHandler<PacketStates>
{
    public static States getStates(MinecraftServer server, String target)
    {
        if ("~".equals(target))
        {
            return Mappet.states;
        }
        else
        {
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(target);

            if (player != null)
            {
                Character character = Character.get(player);

                return character == null ? null : character.getStates();
            }
        }

        return null;
    }

    @Override
    public void run(ServerPlayerEntity player, PacketStates message)
    {
        if (!OpHelper.isPlayerOp(player))
        {
            return;
        }

        States states = getStates(player.getWorld().getServer(), message.target);

        if (states != null)
        {
            states.deserializeNBT(message.states);
            mchorse.mappet.api.misc.commands.CustomCommandNodes.refresh(player.getServer());
        }
    }
}