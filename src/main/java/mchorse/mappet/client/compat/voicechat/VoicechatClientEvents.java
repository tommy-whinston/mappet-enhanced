package mchorse.mappet.client.compat.voicechat;

import de.maxhenkel.voicechat.api.events.ClientVoicechatConnectionEvent;
import de.maxhenkel.voicechat.api.events.ClientVoicechatInitializationEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophoneMuteEvent;
import de.maxhenkel.voicechat.api.events.VoicechatDisableEvent;
import mchorse.mappet.client.scripts.ClientTriggerManager;
import mchorse.mappet.compat.voicechat.VoicechatClientBridge;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

/**
 * Translates Simple Voice Chat client events into Mappet client triggers.
 */
@Environment(EnvType.CLIENT)
public final class VoicechatClientEvents
{
    private VoicechatClientEvents()
    {}

    public static void register(EventRegistration registration)
    {
        registration.registerEvent(ClientVoicechatInitializationEvent.class, VoicechatClientEvents::onInitialization);
        registration.registerEvent(ClientVoicechatConnectionEvent.class, VoicechatClientEvents::onConnection);
        registration.registerEvent(VoicechatDisableEvent.class, VoicechatClientEvents::onDisable);
        registration.registerEvent(MicrophoneMuteEvent.class, VoicechatClientEvents::onMute);
    }

    private static void onInitialization(ClientVoicechatInitializationEvent event)
    {
        VoicechatClientBridge.captureApi(event.getVoicechat());
    }

    private static void onConnection(ClientVoicechatConnectionEvent event)
    {
        VoicechatClientBridge.captureApi(event.getVoicechat());

        NbtCompound data = new NbtCompound();

        data.putBoolean("connected", event.isConnected());
        schedule("client_voicechat_connection", data);
    }

    private static void onDisable(VoicechatDisableEvent event)
    {
        VoicechatClientBridge.captureApi(event.getVoicechat());

        NbtCompound data = new NbtCompound();

        data.putBoolean("disabled", event.isDisabled());
        schedule("client_voicechat_disable", data);
    }

    private static void onMute(MicrophoneMuteEvent event)
    {
        VoicechatClientBridge.captureApi(event.getVoicechat());

        NbtCompound data = new NbtCompound();

        data.putBoolean("muted", event.isDisabled());
        schedule("client_voicechat_mute", data);
    }

    private static void schedule(String trigger, NbtCompound data)
    {
        MinecraftClient client = MinecraftClient.getInstance();

        client.execute(() ->
        {
            if (client.player != null)
            {
                ClientTriggerManager.get().run(trigger, data);
            }
        });
    }
}
