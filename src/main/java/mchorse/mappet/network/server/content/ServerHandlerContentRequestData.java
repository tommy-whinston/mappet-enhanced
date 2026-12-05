package mchorse.mappet.network.server.content;

import mchorse.mappet.api.utils.AbstractData;
import mchorse.mappet.api.utils.IContentType;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.content.PacketContentData;
import mchorse.mappet.network.common.content.PacketContentNames;
import mchorse.mappet.network.common.content.PacketContentRequestData;
import mchorse.mappet.utils.CurrentSession;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;

import java.util.ArrayList;

public class ServerHandlerContentRequestData extends ServerMessageHandler<PacketContentRequestData>
{
    public static boolean isOtherPlayerEdits(ServerPlayerEntity except, IContentType type, String id)
    {
        for (ServerPlayerEntity player : except.getServer().getPlayerManager().getPlayerList())
        {
            if (player == except)
            {
                continue;
            }

            if (Character.get(player).getCurrentSession().isActive(type, id))
            {
                return true;
            }
        }

        return false;
    }

    @Override
    public void run(ServerPlayerEntity player, PacketContentRequestData message)
    {
        if (!OpHelper.isPlayerOp(player))
        {
            return;
        }

        boolean otherEdit = isOtherPlayerEdits(player, message.type, message.name);
        AbstractData data = message.type.getManager().load(message.name);

        if (data == null)
        {
            ServerHandlerContentExit.syncData(player);
            Character.get(player).getCurrentSession().reset();

            Dispatcher.sendTo(new PacketContentNames(message.type, new ArrayList<String>(message.type.getManager().getKeys())), player);
            Dispatcher.sendTo(new PacketContentData(message.type, message.name, null).disallow(), player);

            return;
        }

        NbtCompound tag = data.serializeNBT();
        PacketContentData packet = new PacketContentData(message.type, message.name, tag);
        CurrentSession session = Character.get(player).getCurrentSession();

        if (otherEdit)
        {
            packet.disallow();
        }

        Dispatcher.sendTo(packet, player);

        if (!session.isEditing(message.type, message.name))
        {
            ServerHandlerContentExit.syncData(player);
        }

        if (!otherEdit)
        {
            session.set(message.type, message.name);
        }

        session.setActive(message.type, message.name);
    }
}
