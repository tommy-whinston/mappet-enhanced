package mchorse.mappet.network.server.content;

import mchorse.mappet.api.utils.AbstractData;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketContentData;
import mchorse.mappet.network.common.content.PacketContentExit;
import mchorse.mappet.utils.CurrentSession;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;

public class ServerHandlerContentExit extends ServerMessageHandler<PacketContentExit>
{
    public static void syncData(ServerPlayerEntity except)
    {
        /* Before clearing current session, update the data for players that
         * are browsing this data */
        CurrentSession session = Character.get(except).getCurrentSession();
        NbtCompound data = null;
        int i = 0;

        if (session.type == null)
        {
            return;
        }

        for (ServerPlayerEntity player : except.getServer().getPlayerManager().getPlayerList())
        {
            if (player == except)
            {
                continue;
            }

            CurrentSession otherSession = Character.get(player).getCurrentSession();

            if (otherSession.isActive(session.type, session.id))
            {
                if (data == null)
                {
                    AbstractData loaded = session.type.getManager().load(session.id);

                    if (loaded == null)
                    {
                        return;
                    }

                    data = loaded.serializeNBT();
                }

                PacketContentData packet = new PacketContentData(session.type, session.id, data);

                if (i > 0)
                {
                    packet.disallow();
                }

                Dispatcher.sendTo(packet, player);

                /* The first dog, gets the data editing privilege */
                if (i == 0)
                {
                    otherSession.set(session.type, session.id);
                }

                i += 1;
            }
        }
    }

    @Override
    public void run(ServerPlayerEntity player, PacketContentExit message)
    {
        syncData(player);

        /* Clear current session */
        Character.get(player).getCurrentSession().reset();
    }
}