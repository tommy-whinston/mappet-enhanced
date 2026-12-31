package mchorse.mappet.compat.voicechat;

import net.fabricmc.loader.api.FabricLoader;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Loader-friendly entry point for script wrappers. None of the methods here
 * reference Simple Voice Chat classes directly, so calling them when the mod
 * is absent is safe and simply returns empty/default values.
 */
public final class VoicechatCompat
{
    public static final String MOD_ID = "voicechat";

    private static final String SERVER_SERVER_TYPE = "mchorse.mappet.api.scripts.user.IScriptServer";
    private static final String SERVER_PLAYER_TYPE = "mchorse.mappet.api.scripts.user.entities.IScriptPlayer";
    private static final String CLIENT_CLIENT_TYPE = "mchorse.mappet.api.scripts.client.user.IScriptClient";
    private static final String CLIENT_PLAYER_TYPE = "mchorse.mappet.api.scripts.client.user.IScriptPlayer";
    private static final String SERVER_VOICECHAT_PACKAGE = "mchorse.mappet.api.scripts.user.voicechat.";
    private static final String CLIENT_VOICECHAT_PACKAGE = "mchorse.mappet.api.scripts.client.user.voicechat.";

    private static volatile boolean serverHasVoicechat;

    private VoicechatCompat()
    {}

    public static boolean isModLoaded()
    {
        return FabricLoader.getInstance().isModLoaded(MOD_ID);
    }

    public static boolean hasServerVoicechat()
    {
        return serverHasVoicechat;
    }

    public static void setServerHasVoicechat(boolean value)
    {
        serverHasVoicechat = value;
    }

    /** Whether client-side voice chat API docs and completions are visible. */
    public static boolean isClientApiVisible()
    {
        return isModLoaded();
    }

    /** Whether server-side voice chat API docs and completions are visible. */
    public static boolean isServerApiVisible()
    {
        return serverHasVoicechat;
    }

    /** Peak loudness of a raw 16 bit PCM frame, normalized to 0..1. */
    public static double computeVolume(short[] samples)
    {
        if (samples == null || samples.length == 0)
        {
            return 0D;
        }

        int peak = 0;

        for (short sample : samples)
        {
            int value = sample < 0 ? -(int) sample : sample;

            if (value > peak)
            {
                peak = value;
            }
        }

        return Math.min(1D, peak / 32768D);
    }

    /** Whether an API type or method should be hidden from docs and completion. */
    public static boolean isApiVisibleForType(String type, String method)
    {
        if (type == null)
        {
            return true;
        }

        if (type.startsWith(SERVER_VOICECHAT_PACKAGE))
        {
            return isServerApiVisible();
        }

        if (type.startsWith(CLIENT_VOICECHAT_PACKAGE))
        {
            return isClientApiVisible();
        }

        if ("getVoiceChat".equals(method))
        {
            if (type.equals(SERVER_SERVER_TYPE) || type.equals(SERVER_PLAYER_TYPE))
            {
                return isServerApiVisible();
            }

            if (type.equals(CLIENT_CLIENT_TYPE) || type.equals(CLIENT_PLAYER_TYPE))
            {
                return isClientApiVisible();
            }
        }

        return true;
    }

    /* Server */

    public static boolean isServerAvailable()
    {
        return isModLoaded() && VoicechatServerBridge.isAvailable();
    }

    public static boolean isServerConnected(UUID uuid)
    {
        return uuid != null && isModLoaded() && VoicechatServerBridge.isConnected(uuid);
    }

    public static boolean isServerInstalled(UUID uuid)
    {
        return uuid != null && isModLoaded() && VoicechatServerBridge.isInstalled(uuid);
    }

    public static boolean isServerDisabled(UUID uuid)
    {
        return uuid != null && isModLoaded() && VoicechatServerBridge.isDisabled(uuid);
    }

    public static boolean isServerInGroup(UUID uuid)
    {
        return uuid != null && isModLoaded() && VoicechatServerBridge.isInGroup(uuid);
    }

    public static boolean isServerTalking(UUID uuid)
    {
        return uuid != null && isModLoaded() && VoicechatServerEvents.isTalkingRaw(uuid);
    }

    public static boolean isServerWhispering(UUID uuid)
    {
        return uuid != null && isModLoaded() && VoicechatServerEvents.isWhisperingRaw(uuid);
    }

    public static boolean isServerDisconnected(UUID uuid)
    {
        return uuid == null || !isModLoaded() || VoicechatServerEvents.isDisconnectedRaw(uuid);
    }

    public static VoicechatGroupData getServerPlayerGroup(UUID uuid)
    {
        return uuid == null || !isModLoaded() ? null : VoicechatServerBridge.getPlayerGroup(uuid);
    }

    public static List<VoicechatGroupData> getServerGroups()
    {
        return isModLoaded() ? VoicechatServerBridge.getGroups() : Collections.emptyList();
    }

    public static VoicechatGroupData getServerGroup(UUID groupId)
    {
        return groupId == null || !isModLoaded() ? null : VoicechatServerBridge.getGroup(groupId);
    }

    public static List<UUID> getServerGroupMembers(UUID groupId)
    {
        return groupId == null || !isModLoaded() ? Collections.emptyList() : VoicechatServerBridge.getGroupMembers(groupId);
    }

    public static VoicechatGroupData createServerGroup(String name, String password, boolean persistent, boolean hidden, String type, UUID id)
    {
        return !isModLoaded() ? null : VoicechatServerBridge.createGroup(name, password, persistent, hidden, type, id);
    }

    public static boolean removeServerGroup(UUID groupId)
    {
        return groupId != null && isModLoaded() && VoicechatServerBridge.removeGroup(groupId);
    }

    public static boolean joinServerGroup(UUID playerUuid, UUID groupId)
    {
        return playerUuid != null && groupId != null && isModLoaded() && VoicechatServerBridge.joinGroup(playerUuid, groupId);
    }

    public static boolean leaveServerGroup(UUID playerUuid)
    {
        return playerUuid != null && isModLoaded() && VoicechatServerBridge.leaveGroup(playerUuid);
    }

    public static boolean isServerMuted(UUID uuid)
    {
        return uuid != null && isModLoaded() && VoicechatServerBridge.isMuted(uuid);
    }

    public static void setServerMuted(UUID uuid, boolean muted)
    {
        if (isModLoaded())
        {
            VoicechatServerBridge.setMuted(uuid, muted);
        }
    }

    public static double getServerVoiceDistance(UUID uuid)
    {
        return uuid == null || !isModLoaded() ? 0 : VoicechatServerBridge.getVoiceDistance(uuid);
    }

    public static void setServerVoiceDistance(UUID uuid, double distance)
    {
        if (isModLoaded())
        {
            VoicechatServerBridge.setVoiceDistance(uuid, distance);
        }
    }

    public static void resetServerVoiceDistance(UUID uuid)
    {
        if (isModLoaded())
        {
            VoicechatServerBridge.resetVoiceDistance(uuid);
        }
    }

    /* Client */

    public static boolean isClientAvailable()
    {
        return isModLoaded() && VoicechatClientBridge.isAvailable();
    }

    public static boolean isClientConnected()
    {
        return isModLoaded() && VoicechatClientBridge.isConnected();
    }

    public static boolean isClientDisabled()
    {
        return isModLoaded() && VoicechatClientBridge.isDisabled();
    }

    public static boolean isClientMuted()
    {
        return isModLoaded() && VoicechatClientBridge.isMuted();
    }

    public static boolean isClientTalking()
    {
        return isModLoaded() && VoicechatClientBridge.isTalking();
    }

    public static boolean isClientWhispering()
    {
        return isModLoaded() && VoicechatClientBridge.isWhispering();
    }

    public static boolean isClientPushToTalkKeyPressed()
    {
        return isModLoaded() && VoicechatClientBridge.isPushToTalkKeyPressed();
    }

    public static boolean isClientWhisperKeyPressed()
    {
        return isModLoaded() && VoicechatClientBridge.isWhisperKeyPressed();
    }

    public static VoicechatGroupData getClientGroup()
    {
        return isModLoaded() ? VoicechatClientBridge.getGroup() : null;
    }

    public static boolean isClientTalking(UUID uuid)
    {
        return uuid != null && isModLoaded() && VoicechatClientBridge.isTalking(uuid);
    }

    public static boolean isClientWhispering(UUID uuid)
    {
        return uuid != null && isModLoaded() && VoicechatClientBridge.isWhispering(uuid);
    }

    public static boolean isClientDisabled(UUID uuid)
    {
        return uuid != null && isModLoaded() && VoicechatClientBridge.isDisabled(uuid);
    }

    public static boolean isClientDisconnected(UUID uuid)
    {
        if (uuid == null)
        {
            return true;
        }

        return !isModLoaded() || VoicechatClientBridge.isDisconnected(uuid);
    }
}
