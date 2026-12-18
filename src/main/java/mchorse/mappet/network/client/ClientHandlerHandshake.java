package mchorse.mappet.network.client;

import mchorse.mappet.Mappet;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.PacketHandshake;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;

public class ClientHandlerHandshake extends ClientMessageHandler<PacketHandshake>
{
    @Override
    public void run(ClientPlayerEntity player, PacketHandshake message)
    {
        if (message.protocol != Dispatcher.PROTOCOL_VERSION)
        {
            Mappet.LOGGER.warn(
                "Mappet protocol mismatch: client {} ({}), server {} ({})",
                Dispatcher.PROTOCOL_VERSION, Mappet.VERSION, message.protocol, message.version
            );

            player.networkHandler.getConnection().disconnect(Text.literal(
                "Mappet protocol mismatch: client " + Dispatcher.PROTOCOL_VERSION + " (" + Mappet.VERSION + "), " +
                "server " + message.protocol + " (" + message.version + "). Update Mappet on both sides."
            ));

            return;
        }

        VoicechatCompat.setServerHasVoicechat(message.voicechat);

        if (GuiMappetDashboard.dashboard != null)
        {
            GuiMappetDashboard.dashboard.settings.refreshVoicechatVisibility();
        }
    }
}
