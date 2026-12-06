package mchorse.mappet.network.client.content;

import mchorse.mappet.api.misc.ClientSettings;
import mchorse.mappet.client.KeyboardHandler;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.scripts.ClientTriggerManager;
import mchorse.mappet.network.common.content.PacketClientSettings;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public class ClientHandlerClientSettings extends ClientMessageHandler<PacketClientSettings>
{
    @Override
    public void run(ClientPlayerEntity player, PacketClientSettings message)
    {
        ClientSettings settings = new ClientSettings(null);

        settings.deserializeSyncNBT(message.tag);
        ClientTriggerManager.get().receive(settings.triggers);

        KeyboardHandler.clientHotkeys.clear();
        KeyboardHandler.clientHotkeys.addAll(settings.hotkeys.hotkeys);
        KeyboardHandler.clientHeld.clear();

        if (GuiMappetDashboard.dashboard != null)
        {
            GuiMappetDashboard.dashboard.clientSettings.fill(message.tag);
        }
    }
}
