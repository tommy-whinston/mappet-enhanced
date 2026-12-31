package mchorse.mappet.compat.voicechat;

import de.maxhenkel.voicechat.api.Group;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.opus.OpusDecoder;
import de.maxhenkel.voicechat.api.events.CreateGroupEvent;
import de.maxhenkel.voicechat.api.events.Event;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.JoinGroupEvent;
import de.maxhenkel.voicechat.api.events.LeaveGroupEvent;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.events.PlayerConnectedEvent;
import de.maxhenkel.voicechat.api.events.PlayerDisconnectedEvent;
import de.maxhenkel.voicechat.api.events.PlayerStateChangedEvent;
import de.maxhenkel.voicechat.api.events.RemoveGroupEvent;
import de.maxhenkel.voicechat.api.events.VoiceDistanceEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStartedEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStoppedEvent;
import de.maxhenkel.voicechat.api.packets.MicrophonePacket;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.misc.ServerSettings;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Translates Simple Voice Chat server events into Mappet global triggers.
 */
public final class VoicechatServerEvents
{
    private static final long TALK_TIMEOUT_MS = 500L;
    private static final Map<UUID, Boolean> disabledStates = new ConcurrentHashMap<UUID, Boolean>();
    private static final Set<UUID> connectedPlayers = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> talkingPlayers = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Long> lastTalkTimes = new ConcurrentHashMap<UUID, Long>();
    private static final Map<UUID, Boolean> whisperingPlayers = new ConcurrentHashMap<UUID, Boolean>();
    private static final Map<UUID, Double> talkVolumes = new ConcurrentHashMap<UUID, Double>();
    private static final Map<UUID, OpusDecoder> talkDecoders = new ConcurrentHashMap<UUID, OpusDecoder>();
    private static final Object talkDecoderLock = new Object();

    private VoicechatServerEvents()
    {}

    /** Whether the given player is currently transmitting voice data. */
    public static boolean isTalkingRaw(UUID uuid)
    {
        return uuid != null && talkingPlayers.contains(uuid);
    }

    /** Whether the given player is currently transmitting whisper voice data. */
    public static boolean isWhisperingRaw(UUID uuid)
    {
        return uuid != null && Boolean.TRUE.equals(whisperingPlayers.get(uuid));
    }

    /** Whether the given player has an active voice chat connection. */
    public static boolean isDisconnectedRaw(UUID uuid)
    {
        return uuid == null || !connectedPlayers.contains(uuid);
    }

    public static void register(EventRegistration registration)
    {
        registration.registerEvent(VoicechatServerStartedEvent.class, VoicechatServerEvents::onServerStarted);
        registration.registerEvent(VoicechatServerStoppedEvent.class, VoicechatServerEvents::onServerStopped);
        registration.registerEvent(PlayerConnectedEvent.class, VoicechatServerEvents::onPlayerConnected);
        registration.registerEvent(PlayerDisconnectedEvent.class, VoicechatServerEvents::onPlayerDisconnected);
        registration.registerEvent(PlayerStateChangedEvent.class, VoicechatServerEvents::onPlayerStateChanged);
        registration.registerEvent(CreateGroupEvent.class, VoicechatServerEvents::onGroupCreate);
        registration.registerEvent(JoinGroupEvent.class, VoicechatServerEvents::onGroupJoin);
        registration.registerEvent(LeaveGroupEvent.class, VoicechatServerEvents::onGroupLeave);
        registration.registerEvent(RemoveGroupEvent.class, VoicechatServerEvents::onGroupRemove);
        registration.registerEvent(MicrophonePacketEvent.class, VoicechatServerEvents::onMicrophonePacket);
        registration.registerEvent(VoiceDistanceEvent.class, VoicechatServerEvents::onVoiceDistance);

        ServerTickEvents.END_SERVER_TICK.register(VoicechatServerEvents::onServerTick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
        {
            if (handler.player != null)
            {
                VoicechatServerBridge.clearPlayer(handler.player.getUuid());
            }
        });
    }

    private static void onServerStarted(VoicechatServerStartedEvent event)
    {
        disabledStates.clear();
        connectedPlayers.clear();
        clearTalkState();
        VoicechatServerBridge.onServerStarted();
    }

    private static void onServerStopped(VoicechatServerStoppedEvent event)
    {
        disabledStates.clear();
        connectedPlayers.clear();
        clearTalkState();
        VoicechatServerBridge.onServerStopped();
    }

    private static void clearTalkState()
    {
        talkingPlayers.clear();
        lastTalkTimes.clear();
        whisperingPlayers.clear();
        talkVolumes.clear();

        synchronized (talkDecoderLock)
        {
            for (OpusDecoder decoder : talkDecoders.values())
            {
                closeDecoder(decoder);
            }

            talkDecoders.clear();
        }
    }

    private static void onPlayerConnected(PlayerConnectedEvent event)
    {
        VoicechatConnection connection = event.getConnection();

        if (connection == null || connection.getPlayer() == null)
        {
            return;
        }

        UUID uuid = connection.getPlayer().getUuid();
        MinecraftServer server = Mappet.server;

        connectedPlayers.add(uuid);

        if (server == null)
        {
            return;
        }

        server.execute(() ->
        {
            if (Mappet.server != server || Mappet.settings == null)
            {
                return;
            }

            Trigger trigger = Mappet.settings.voicechatConnect;

            if (trigger.isEmpty())
            {
                return;
            }

            ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);

            if (player != null)
            {
                trigger.trigger(new DataContext(player));
            }
        });
    }

    private static void onPlayerDisconnected(PlayerDisconnectedEvent event)
    {
        UUID uuid = event.getPlayerUuid();
        boolean wasConnected = connectedPlayers.remove(uuid);

        disabledStates.remove(uuid);
        stopTalking(uuid);

        MinecraftServer server = Mappet.server;

        if (server == null || !wasConnected)
        {
            return;
        }

        server.execute(() ->
        {
            if (Mappet.server != server || Mappet.settings == null)
            {
                return;
            }

            Trigger trigger = Mappet.settings.voicechatDisconnect;

            if (trigger.isEmpty())
            {
                return;
            }

            ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);
            DataContext context;
            String name;

            if (player != null)
            {
                context = new DataContext(player);
                name = player.getName().getString();
            }
            else
            {
                context = new DataContext(server);
                name = server.getUserCache().getByUuid(uuid).map(profile -> profile.getName()).orElse("");
            }

            context.set("uuid", uuid.toString()).set("name", name);
            trigger.trigger(context);
        });
    }

    private static void onPlayerStateChanged(PlayerStateChangedEvent event)
    {
        UUID uuid = event.getPlayerUuid();
        boolean disabled = event.isDisabled();
        Boolean previous = disabledStates.put(uuid, disabled);

        if (previous == null || previous == disabled)
        {
            return;
        }

        MinecraftServer server = Mappet.server;

        if (server == null)
        {
            return;
        }

        server.execute(() ->
        {
            if (Mappet.server != server || Mappet.settings == null)
            {
                return;
            }

            Trigger trigger = Mappet.settings.voicechatDisable;

            if (trigger.isEmpty())
            {
                return;
            }

            ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);

            if (player != null)
            {
                trigger.trigger(new DataContext(player).set("disabled", disabled ? 1 : 0));
            }
        });
    }

    private static void onGroupCreate(CreateGroupEvent event)
    {
        VoicechatConnection connection = event.getConnection();

        if (connection == null || connection.getPlayer() == null)
        {
            return;
        }

        handleGroupEvent(event, GroupTrigger.CREATE, connection.getPlayer().getUuid(), event.getGroup());
    }

    private static void onGroupJoin(JoinGroupEvent event)
    {
        VoicechatConnection connection = event.getConnection();

        if (connection == null || connection.getPlayer() == null)
        {
            return;
        }

        handleGroupEvent(event, GroupTrigger.JOIN, connection.getPlayer().getUuid(), event.getGroup());
    }

    private static void onGroupLeave(LeaveGroupEvent event)
    {
        VoicechatConnection connection = event.getConnection();

        if (connection == null || connection.getPlayer() == null)
        {
            return;
        }

        handleGroupEvent(event, GroupTrigger.LEAVE, connection.getPlayer().getUuid(), event.getGroup());
    }

    private static void onGroupRemove(RemoveGroupEvent event)
    {
        handleGroupEvent(event, GroupTrigger.REMOVE, null, event.getGroup());
    }

    private static void handleGroupEvent(Event event, GroupTrigger type, UUID playerUuid, Group group)
    {
        if (VoicechatServerBridge.isSuppressingEvents())
        {
            return;
        }

        MinecraftServer server = Mappet.server;

        if (server == null)
        {
            return;
        }

        GroupSnapshot snapshot = GroupSnapshot.from(group);

        if (server.isOnThread())
        {
            runGroupTrigger(event, server, type, playerUuid, snapshot);
        }
        else
        {
            /* Group events are normally dispatched on the server thread. If
             * another plugin fires one from another thread, defer the trigger
             * and skip cancellation because the event call has already ended. */
            server.execute(() ->
            {
                if (Mappet.server == server)
                {
                    runGroupTrigger(null, server, type, playerUuid, snapshot);
                }
            });
        }
    }

    private static void runGroupTrigger(Event event, MinecraftServer server, GroupTrigger type, UUID playerUuid, GroupSnapshot group)
    {
        ServerSettings settings = Mappet.settings;

        if (settings == null)
        {
            return;
        }

        Trigger trigger = getGroupTrigger(settings, type);

        if (trigger == null || trigger.isEmpty())
        {
            return;
        }

        ServerPlayerEntity player = null;

        if (playerUuid != null)
        {
            player = server.getPlayerManager().getPlayer(playerUuid);

            if (player == null)
            {
                return;
            }
        }

        DataContext context = player != null ? new DataContext(player) : new DataContext(server);

        context.set("group", group.id)
                .set("group_name", group.name)
                .set("group_type", group.type)
                .set("has_password", group.hasPassword ? 1 : 0)
                .set("persistent", group.persistent ? 1 : 0)
                .set("hidden", group.hidden ? 1 : 0);
        trigger.trigger(context);

        if (event != null && event.isCancellable() && context.isCanceled())
        {
            event.cancel();
        }
    }

    private static void onMicrophonePacket(MicrophonePacketEvent event)
    {
        VoicechatConnection sender = event.getSenderConnection();

        if (sender == null || sender.getPlayer() == null)
        {
            return;
        }

        UUID uuid = sender.getPlayer().getUuid();

        if (VoicechatServerBridge.isMutedRaw(uuid))
        {
            event.cancel();
            stopTalking(uuid);
            return;
        }

        MicrophonePacket packet = event.getPacket();
        byte[] data = packet == null ? null : packet.getOpusEncodedData();

        if (data != null && data.length > 0)
        {
            double volume = needsTalkVolume() ? decodeVolume(uuid, data) : 0D;

            onAudioPacket(uuid, packet.isWhispering(), volume);
        }
        else
        {
            stopTalking(uuid);
        }
    }

    private static void onAudioPacket(UUID uuid, boolean whispering, double volume)
    {
        lastTalkTimes.put(uuid, System.currentTimeMillis());
        whisperingPlayers.put(uuid, whispering);
        talkVolumes.put(uuid, volume);

        if (talkingPlayers.add(uuid))
        {
            queueTalkTrigger(TalkTrigger.START, uuid, whispering, volume);
        }
    }

    private static void stopTalking(UUID uuid)
    {
        Boolean whispering = whisperingPlayers.remove(uuid);
        Double volume = talkVolumes.remove(uuid);

        lastTalkTimes.remove(uuid);
        closePlayerDecoder(uuid);

        boolean wasTalking = talkingPlayers.remove(uuid);

        if (wasTalking)
        {
            queueTalkTrigger(TalkTrigger.STOP, uuid, Boolean.TRUE.equals(whispering), volume == null ? 0D : volume);
        }
    }

    private static void onServerTick(MinecraftServer server)
    {
        if (talkingPlayers.isEmpty() || Mappet.server != server || Mappet.settings == null)
        {
            return;
        }

        long now = System.currentTimeMillis();
        Trigger talkTrigger = Mappet.settings.voicechatTalk;

        for (UUID uuid : new ArrayList<UUID>(talkingPlayers))
        {
            Long last = lastTalkTimes.get(uuid);

            if (last == null || now - last > TALK_TIMEOUT_MS)
            {
                Boolean whispering = whisperingPlayers.remove(uuid);
                Double volume = talkVolumes.remove(uuid);

                lastTalkTimes.remove(uuid);
                closePlayerDecoder(uuid);

                boolean wasTalking = talkingPlayers.remove(uuid);

                if (wasTalking)
                {
                    fireTalkTrigger(server, TalkTrigger.STOP, uuid, Boolean.TRUE.equals(whispering), volume == null ? 0D : volume);
                }

                continue;
            }

            if (talkTrigger != null && !talkTrigger.isEmpty())
            {
                boolean whispering = Boolean.TRUE.equals(whisperingPlayers.get(uuid));
                Double volume = talkVolumes.get(uuid);

                fireTalkTrigger(server, TalkTrigger.TALK, uuid, whispering, volume == null ? 0D : volume);
            }
        }
    }

    private static void queueTalkTrigger(TalkTrigger type, UUID uuid, boolean whispering, double volume)
    {
        MinecraftServer server = Mappet.server;

        if (server == null)
        {
            return;
        }

        server.execute(() ->
        {
            if (Mappet.server == server)
            {
                fireTalkTrigger(server, type, uuid, whispering, volume);
            }
        });
    }

    private static void fireTalkTrigger(MinecraftServer server, TalkTrigger type, UUID uuid, boolean whispering, double volume)
    {
        ServerSettings settings = Mappet.settings;

        if (settings == null)
        {
            return;
        }

        Trigger trigger = getTalkTrigger(settings, type);

        if (trigger == null || trigger.isEmpty())
        {
            return;
        }

        ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);

        if (player != null)
        {
            trigger.trigger(new DataContext(player).set("whispering", whispering ? 1 : 0).set("volume", volume));
        }
    }

    private static boolean needsTalkVolume()
    {
        ServerSettings settings = Mappet.settings;

        return settings != null
                && (!settings.voicechatTalkStart.isEmpty() || !settings.voicechatTalkStop.isEmpty() || !settings.voicechatTalk.isEmpty());
    }

    private static double decodeVolume(UUID uuid, byte[] data)
    {
        synchronized (talkDecoderLock)
        {
            OpusDecoder decoder = talkDecoders.get(uuid);

            if (decoder == null)
            {
                VoicechatServerApi api = MappetVoicechatPlugin.getServerApi();

                if (api == null)
                {
                    return 0D;
                }

                try
                {
                    decoder = api.createDecoder();
                }
                catch (Throwable ignored)
                {
                    return 0D;
                }

                if (decoder == null)
                {
                    return 0D;
                }

                talkDecoders.put(uuid, decoder);
            }

            try
            {
                return VoicechatCompat.computeVolume(decoder.decode(data));
            }
            catch (Throwable ignored)
            {
                talkDecoders.remove(uuid);
                closeDecoder(decoder);

                return 0D;
            }
        }
    }

    private static void closePlayerDecoder(UUID uuid)
    {
        synchronized (talkDecoderLock)
        {
            closeDecoder(talkDecoders.remove(uuid));
        }
    }

    private static void closeDecoder(OpusDecoder decoder)
    {
        if (decoder == null)
        {
            return;
        }

        try
        {
            decoder.close();
        }
        catch (Throwable ignored)
        {}
    }

    private static Trigger getTalkTrigger(ServerSettings settings, TalkTrigger type)
    {
        switch (type)
        {
            case START:
                return settings.voicechatTalkStart;
            case STOP:
                return settings.voicechatTalkStop;
            case TALK:
                return settings.voicechatTalk;
            default:
                return null;
        }
    }

    private static void onVoiceDistance(VoiceDistanceEvent event)
    {
        VoicechatConnection sender = event.getSenderConnection();

        if (sender == null || sender.getPlayer() == null)
        {
            return;
        }

        Float distance = VoicechatServerBridge.getDistanceOverride(sender.getPlayer().getUuid());

        if (distance != null)
        {
            event.setDistance(distance);
        }
    }

    private static Trigger getGroupTrigger(ServerSettings settings, GroupTrigger type)
    {
        switch (type)
        {
            case CREATE:
                return settings.voicechatGroupCreate;
            case JOIN:
                return settings.voicechatGroupJoin;
            case LEAVE:
                return settings.voicechatGroupLeave;
            case REMOVE:
                return settings.voicechatGroupRemove;
            default:
                return null;
        }
    }

    private static String getGroupType(Group.Type type)
    {
        if (type == Group.Type.ISOLATED)
        {
            return "isolated";
        }

        if (type == Group.Type.OPEN)
        {
            return "open";
        }

        return "normal";
    }

    private enum GroupTrigger
    {
        CREATE, JOIN, LEAVE, REMOVE
    }

    private enum TalkTrigger
    {
        START, STOP, TALK
    }

    private record GroupSnapshot(String id, String name, String type, boolean hasPassword, boolean persistent, boolean hidden)
    {
        private static final GroupSnapshot EMPTY = new GroupSnapshot("", "", "", false, false, false);

        private static GroupSnapshot from(Group group)
        {
            if (group == null)
            {
                return EMPTY;
            }

            String id = group.getId() == null ? "" : group.getId().toString();
            String name = group.getName() == null ? "" : group.getName();

            return new GroupSnapshot(id, name, getGroupType(group.getType()), group.hasPassword(), group.isPersistent(), group.isHidden());
        }
    }
}
