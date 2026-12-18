package mchorse.mappet.client.compat.voicechat;

import de.maxhenkel.voicechat.api.events.ClientSoundEvent;
import de.maxhenkel.voicechat.api.events.ClientVoicechatConnectionEvent;
import de.maxhenkel.voicechat.api.events.ClientVoicechatInitializationEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophoneMuteEvent;
import de.maxhenkel.voicechat.api.events.VoicechatDisableEvent;
import mchorse.mappet.client.scripts.ClientTriggerManager;
import mchorse.mappet.compat.voicechat.VoicechatClientBridge;
import mchorse.mappet.compat.voicechat.VoicechatCompat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

/**
 * Translates Simple Voice Chat client events into Mappet client triggers.
 */
@Environment(EnvType.CLIENT)
public final class VoicechatClientEvents
{
    private static boolean wasTalking;
    private static boolean wasWhispering;
    private static double wasVolume;
    private static volatile double localVolume;

    private VoicechatClientEvents()
    {}

    public static void register(EventRegistration registration)
    {
        registration.registerEvent(ClientVoicechatInitializationEvent.class, VoicechatClientEvents::onInitialization);
        registration.registerEvent(ClientVoicechatConnectionEvent.class, VoicechatClientEvents::onConnection);
        registration.registerEvent(VoicechatDisableEvent.class, VoicechatClientEvents::onDisable);
        registration.registerEvent(MicrophoneMuteEvent.class, VoicechatClientEvents::onMute);
        registration.registerEvent(ClientSoundEvent.class, VoicechatClientEvents::onClientSound);
        ClientTickEvents.END_CLIENT_TICK.register(VoicechatClientEvents::tick);
    }

    private static void onClientSound(ClientSoundEvent event)
    {
        localVolume = VoicechatCompat.computeVolume(event.getRawAudio());
    }

    private static void tick(MinecraftClient client)
    {
        if (client.player == null || client.world == null)
        {
            wasTalking = false;
            wasWhispering = false;
            wasVolume = 0D;

            return;
        }

        boolean talking = VoicechatClientBridge.isTalking();
        boolean whispering = VoicechatClientBridge.isWhispering();
        double volume = localVolume;

        if (talking && !wasTalking)
        {
            NbtCompound data = new NbtCompound();

            data.putBoolean("whispering", whispering);
            data.putDouble("volume", volume);
            ClientTriggerManager.get().run("client_voicechat_talk_start", data);
        }
        else if (!talking && wasTalking)
        {
            NbtCompound data = new NbtCompound();

            data.putBoolean("whispering", wasWhispering);
            data.putDouble("volume", wasVolume);
            ClientTriggerManager.get().run("client_voicechat_talk_stop", data);
        }

        if (talking)
        {
            wasWhispering = whispering;
            wasVolume = volume;

            NbtCompound data = new NbtCompound();

            data.putBoolean("whispering", whispering);
            data.putDouble("volume", volume);
            ClientTriggerManager.get().run("client_voicechat_talk", data);
        }
        else
        {
            wasWhispering = false;
            wasVolume = 0D;
        }

        wasTalking = talking;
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
