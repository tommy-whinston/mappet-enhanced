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

    private VoicechatCompat()
    {}

    private static boolean isLoaded()
    {
        return FabricLoader.getInstance().isModLoaded(MOD_ID);
    }

    /* Server */

    public static boolean isServerAvailable()
    {
        return isLoaded() && VoicechatServerBridge.isAvailable();
    }

    public static boolean isServerConnected(UUID uuid)
    {
        return uuid != null && isLoaded() && VoicechatServerBridge.isConnected(uuid);
    }

    public static boolean isServerInstalled(UUID uuid)
    {
        return uuid != null && isLoaded() && VoicechatServerBridge.isInstalled(uuid);
    }

    public static boolean isServerDisabled(UUID uuid)
    {
        return uuid != null && isLoaded() && VoicechatServerBridge.isDisabled(uuid);
    }

    public static boolean isServerInGroup(UUID uuid)
    {
        return uuid != null && isLoaded() && VoicechatServerBridge.isInGroup(uuid);
    }

    public static VoicechatGroupData getServerPlayerGroup(UUID uuid)
    {
        return uuid == null || !isLoaded() ? null : VoicechatServerBridge.getPlayerGroup(uuid);
    }

    public static List<VoicechatGroupData> getServerGroups()
    {
        return isLoaded() ? VoicechatServerBridge.getGroups() : Collections.emptyList();
    }

    public static VoicechatGroupData getServerGroup(UUID groupId)
    {
        return groupId == null || !isLoaded() ? null : VoicechatServerBridge.getGroup(groupId);
    }

    public static List<UUID> getServerGroupMembers(UUID groupId)
    {
        return groupId == null || !isLoaded() ? Collections.emptyList() : VoicechatServerBridge.getGroupMembers(groupId);
    }

    public static VoicechatGroupData createServerGroup(String name, String password, boolean persistent, boolean hidden, String type, UUID id)
    {
        return !isLoaded() ? null : VoicechatServerBridge.createGroup(name, password, persistent, hidden, type, id);
    }

    public static boolean removeServerGroup(UUID groupId)
    {
        return groupId != null && isLoaded() && VoicechatServerBridge.removeGroup(groupId);
    }

    public static boolean joinServerGroup(UUID playerUuid, UUID groupId)
    {
        return playerUuid != null && groupId != null && isLoaded() && VoicechatServerBridge.joinGroup(playerUuid, groupId);
    }

    public static boolean leaveServerGroup(UUID playerUuid)
    {
        return playerUuid != null && isLoaded() && VoicechatServerBridge.leaveGroup(playerUuid);
    }

    public static boolean isServerMuted(UUID uuid)
    {
        return uuid != null && isLoaded() && VoicechatServerBridge.isMuted(uuid);
    }

    public static void setServerMuted(UUID uuid, boolean muted)
    {
        if (isLoaded())
        {
            VoicechatServerBridge.setMuted(uuid, muted);
        }
    }

    public static double getServerVoiceDistance(UUID uuid)
    {
        return uuid == null || !isLoaded() ? 0 : VoicechatServerBridge.getVoiceDistance(uuid);
    }

    public static void setServerVoiceDistance(UUID uuid, double distance)
    {
        if (isLoaded())
        {
            VoicechatServerBridge.setVoiceDistance(uuid, distance);
        }
    }

    public static void resetServerVoiceDistance(UUID uuid)
    {
        if (isLoaded())
        {
            VoicechatServerBridge.resetVoiceDistance(uuid);
        }
    }

    /* Client */

    public static boolean isClientAvailable()
    {
        return isLoaded() && VoicechatClientBridge.isAvailable();
    }

    public static boolean isClientConnected()
    {
        return isLoaded() && VoicechatClientBridge.isConnected();
    }

    public static boolean isClientDisabled()
    {
        return isLoaded() && VoicechatClientBridge.isDisabled();
    }

    public static boolean isClientMuted()
    {
        return isLoaded() && VoicechatClientBridge.isMuted();
    }

    public static boolean isClientTalking()
    {
        return isLoaded() && VoicechatClientBridge.isTalking();
    }

    public static boolean isClientWhispering()
    {
        return isLoaded() && VoicechatClientBridge.isWhispering();
    }

    public static boolean isClientPushToTalkKeyPressed()
    {
        return isLoaded() && VoicechatClientBridge.isPushToTalkKeyPressed();
    }

    public static boolean isClientWhisperKeyPressed()
    {
        return isLoaded() && VoicechatClientBridge.isWhisperKeyPressed();
    }

    public static VoicechatGroupData getClientGroup()
    {
        return isLoaded() ? VoicechatClientBridge.getGroup() : null;
    }

    public static boolean isClientTalking(UUID uuid)
    {
        return uuid != null && isLoaded() && VoicechatClientBridge.isTalking(uuid);
    }

    public static boolean isClientWhispering(UUID uuid)
    {
        return uuid != null && isLoaded() && VoicechatClientBridge.isWhispering(uuid);
    }

    public static boolean isClientDisabled(UUID uuid)
    {
        return uuid != null && isLoaded() && VoicechatClientBridge.isDisabled(uuid);
    }

    public static boolean isClientDisconnected(UUID uuid)
    {
        if (uuid == null)
        {
            return true;
        }

        return !isLoaded() || VoicechatClientBridge.isDisconnected(uuid);
    }
}
