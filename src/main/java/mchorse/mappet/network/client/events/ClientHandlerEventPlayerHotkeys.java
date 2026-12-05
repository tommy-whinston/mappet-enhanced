package mchorse.mappet.network.client.events;

import mchorse.mappet.client.KeyboardHandler;
import mchorse.mappet.network.common.events.PacketEventHotkeys;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerEventPlayerHotkeys extends ClientMessageHandler<PacketEventHotkeys>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketEventHotkeys message)
    {
        KeyboardHandler.hotkeys.clear();
        KeyboardHandler.hotkeys.addAll(message.hotkeys);
        KeyboardHandler.clientPlayerJournal = !message.journalTrigger;
    }
}