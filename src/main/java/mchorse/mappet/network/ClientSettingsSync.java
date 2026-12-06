package mchorse.mappet.network;

import mchorse.mappet.Mappet;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.network.common.content.PacketClientSettings;
import mchorse.mappet.network.common.content.PacketClientStates;
import net.minecraft.server.network.ServerPlayerEntity;

/** Server-side helper that pushes client settings and states to players. */
public final class ClientSettingsSync
{
    private ClientSettingsSync() {}

    public static void sendTo(ServerPlayerEntity player)
    {
        Character character = Character.get(player);

        if (character != null)
        {
            Dispatcher.sendTo(new PacketClientStates(character.getClientStates().serializeNBT()), player);
        }

        if (Mappet.clientSettings == null)
        {
            return;
        }

        Dispatcher.sendTo(new PacketClientSettings(Mappet.clientSettings.serializeSyncNBT()), player);
    }
}
