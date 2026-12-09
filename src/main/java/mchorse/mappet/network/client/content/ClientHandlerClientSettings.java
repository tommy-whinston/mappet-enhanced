package mchorse.mappet.network.client.content;

import mchorse.mappet.api.misc.ClientSettings;
import mchorse.mappet.api.misc.hotkeys.TriggerHotkey;
import mchorse.mappet.client.KeyboardHandler;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.scripts.ClientScriptManager;
import mchorse.mappet.client.scripts.ClientTriggerManager;
import mchorse.mappet.network.common.content.PacketClientSettings;
import mchorse.mclib.network.ClientMessageHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.nbt.NbtCompound;

import java.util.HashSet;
import java.util.Set;

@Environment(EnvType.CLIENT)
public class ClientHandlerClientSettings extends ClientMessageHandler<PacketClientSettings>
{
    @Override
    public void run(ClientPlayerEntity player, PacketClientSettings message)
    {
        apply(message.tag);
    }

    public static void apply(NbtCompound tag)
    {
        ClientSettings settings = new ClientSettings(null);

        settings.deserializeSyncNBT(tag);
        ClientTriggerManager.get().receive(settings.triggers);

        KeyboardHandler.clientHotkeys.clear();
        KeyboardHandler.clientHotkeys.addAll(settings.hotkeys.hotkeys);
        KeyboardHandler.clientHeld.clear();

        Set<String> priority = new HashSet<String>();

        for (TriggerHotkey hotkey : settings.hotkeys.hotkeys)
        {
            priority.addAll(ClientTriggerManager.getScriptIds(hotkey.trigger));
        }

        ClientScriptManager.get().addPriorityScripts(priority);

        if (GuiMappetDashboard.dashboard != null)
        {
            GuiMappetDashboard.dashboard.clientSettings.fill(tag);
        }
    }
}
