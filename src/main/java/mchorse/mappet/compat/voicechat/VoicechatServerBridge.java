package mchorse.mappet.compat.voicechat;

import de.maxhenkel.voicechat.api.Group;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import mchorse.mappet.Mappet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side Simple Voice Chat operations used by Mappet's scripting API.
 *
 * <p>This class is only loaded when Simple Voice Chat is present.</p>
 */
public final class VoicechatServerBridge
{
    private static final Set<UUID> mutedPlayers = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Float> distanceOverrides = new ConcurrentHashMap<UUID, Float>();
    private static final Map<UUID, Group> createdGroups = new ConcurrentHashMap<UUID, Group>();
    private static final ThreadLocal<Integer> suppressionDepth = ThreadLocal.withInitial(() -> 0);

    private static volatile boolean running;

    private VoicechatServerBridge()
    {}

    private static VoicechatServerApi api()
    {
        VoicechatServerApi api = MappetVoicechatPlugin.getServerApi();

        return api != null && running ? api : null;
    }

    public static boolean isAvailable()
    {
        return api() != null;
    }

    public static void onServerStarted()
    {
        clearAll();
        running = true;
    }

    public static void onServerStopped()
    {
        running = false;
        clearAll();
    }

    private static void clearAll()
    {
        mutedPlayers.clear();
        distanceOverrides.clear();
        createdGroups.clear();
    }

    public static void clearPlayer(UUID uuid)
    {
        if (uuid == null)
        {
            return;
        }

        mutedPlayers.remove(uuid);
        distanceOverrides.remove(uuid);
    }

    public static boolean isSuppressingEvents()
    {
        return suppressionDepth.get() > 0;
    }

    private static void beginSuppression()
    {
        suppressionDepth.set(suppressionDepth.get() + 1);
    }

    private static void endSuppression()
    {
        int depth = suppressionDepth.get() - 1;

        if (depth <= 0)
        {
            suppressionDepth.remove();
        }
        else
        {
            suppressionDepth.set(depth);
        }
    }

    /* Player state */

    public static boolean isConnected(UUID uuid)
    {
        VoicechatServerApi api = api();
        VoicechatConnection connection = api == null || uuid == null ? null : api.getConnectionOf(uuid);

        return connection != null && connection.isConnected();
    }

    public static boolean isInstalled(UUID uuid)
    {
        VoicechatServerApi api = api();
        VoicechatConnection connection = api == null || uuid == null ? null : api.getConnectionOf(uuid);

        return connection != null && connection.isInstalled();
    }

    public static boolean isDisabled(UUID uuid)
    {
        VoicechatServerApi api = api();
        VoicechatConnection connection = api == null || uuid == null ? null : api.getConnectionOf(uuid);

        return connection != null && connection.isDisabled();
    }

    public static boolean isMuted(UUID uuid)
    {
        return isAvailable() && uuid != null && mutedPlayers.contains(uuid);
    }

    public static void setMuted(UUID uuid, boolean muted)
    {
        if (uuid == null || !isAvailable())
        {
            return;
        }

        if (muted)
        {
            mutedPlayers.add(uuid);
        }
        else
        {
            mutedPlayers.remove(uuid);
        }
    }

    static boolean isMutedRaw(UUID uuid)
    {
        return uuid != null && mutedPlayers.contains(uuid);
    }

    /* Voice distance */

    public static double getVoiceDistance(UUID uuid)
    {
        VoicechatServerApi api = api();

        if (api == null)
        {
            return 0;
        }

        Float override = uuid == null ? null : distanceOverrides.get(uuid);

        if (override != null)
        {
            return override;
        }

        return api.getVoiceChatDistance();
    }

    public static void setVoiceDistance(UUID uuid, double distance)
    {
        if (uuid == null || !isAvailable())
        {
            return;
        }

        if (!Double.isFinite(distance) || distance <= 0)
        {
            distanceOverrides.remove(uuid);
            return;
        }

        distanceOverrides.put(uuid, (float) Math.min(distance, Float.MAX_VALUE));
    }

    public static void resetVoiceDistance(UUID uuid)
    {
        if (uuid != null)
        {
            distanceOverrides.remove(uuid);
        }
    }

    static Float getDistanceOverride(UUID uuid)
    {
        return uuid == null ? null : distanceOverrides.get(uuid);
    }

    /* Groups */

    public static VoicechatGroupData getPlayerGroup(UUID uuid)
    {
        VoicechatServerApi api = api();

        if (api == null || uuid == null)
        {
            return null;
        }

        VoicechatConnection connection = api.getConnectionOf(uuid);

        return connection == null ? null : fromGroup(connection.getGroup());
    }

    public static boolean isInGroup(UUID uuid)
    {
        VoicechatServerApi api = api();

        if (api == null || uuid == null)
        {
            return false;
        }

        VoicechatConnection connection = api.getConnectionOf(uuid);

        return connection != null && connection.getGroup() != null;
    }

    public static List<VoicechatGroupData> getGroups()
    {
        VoicechatServerApi api = api();

        if (api == null)
        {
            return Collections.emptyList();
        }

        List<VoicechatGroupData> result = new ArrayList<VoicechatGroupData>();

        for (Group group : api.getGroups())
        {
            VoicechatGroupData data = fromGroup(group);

            if (data != null)
            {
                result.add(data);
            }
        }

        return result;
    }

    public static VoicechatGroupData getGroup(UUID id)
    {
        VoicechatServerApi api = api();

        if (api == null || id == null)
        {
            return null;
        }

        Group group = api.getGroup(id);

        if (group == null)
        {
            group = createdGroups.get(id);
        }

        return fromGroup(group);
    }

    public static List<UUID> getGroupMembers(UUID groupId)
    {
        VoicechatServerApi api = api();
        MinecraftServer server = Mappet.server;

        if (api == null || server == null || groupId == null)
        {
            return Collections.emptyList();
        }

        List<UUID> result = new ArrayList<UUID>();

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList())
        {
            VoicechatConnection connection = api.getConnectionOf(player.getUuid());
            Group group = connection == null ? null : connection.getGroup();

            if (group != null && groupId.equals(group.getId()))
            {
                result.add(player.getUuid());
            }
        }

        return result;
    }

    public static VoicechatGroupData createGroup(String name, String password, boolean persistent, boolean hidden, String type, UUID id)
    {
        VoicechatServerApi api = api();

        if (api == null || name == null || name.isEmpty())
        {
            return null;
        }

        Group.Type groupType = parseType(type);

        if (groupType == null)
        {
            Mappet.LOGGER.warn("Unknown Simple Voice Chat group type '{}'", type);
            return null;
        }

        beginSuppression();

        try
        {
            Group.Builder builder = api.groupBuilder()
                    .setName(name)
                    .setPassword(password)
                    .setPersistent(persistent)
                    .setHidden(hidden)
                    .setType(groupType);

            if (id != null)
            {
                builder.setId(id);
            }

            Group group = builder.build();

            if (group == null)
            {
                return null;
            }

            createdGroups.put(group.getId(), group);

            return fromGroup(group);
        }
        catch (RuntimeException e)
        {
            Mappet.LOGGER.warn("Failed to create Simple Voice Chat group '{}': {}", name, e.getMessage());
            return null;
        }
        finally
        {
            endSuppression();
        }
    }

    public static boolean removeGroup(UUID groupId)
    {
        VoicechatServerApi api = api();

        if (api == null || groupId == null)
        {
            return false;
        }

        if (api.getGroup(groupId) == null)
        {
            return createdGroups.remove(groupId) != null;
        }

        beginSuppression();

        try
        {
            boolean removed = api.removeGroup(groupId);

            if (removed)
            {
                createdGroups.remove(groupId);
            }

            return removed;
        }
        catch (RuntimeException e)
        {
            Mappet.LOGGER.warn("Failed to remove Simple Voice Chat group '{}': {}", groupId, e.getMessage());
            return false;
        }
        finally
        {
            endSuppression();
        }
    }

    public static boolean joinGroup(UUID playerUuid, UUID groupId)
    {
        VoicechatServerApi api = api();

        if (api == null || playerUuid == null || groupId == null)
        {
            return false;
        }

        VoicechatConnection connection = api.getConnectionOf(playerUuid);

        if (connection == null)
        {
            return false;
        }

        Group group = api.getGroup(groupId);

        if (group == null)
        {
            group = createdGroups.get(groupId);
        }

        if (group == null)
        {
            return false;
        }

        beginSuppression();

        try
        {
            connection.setGroup(group);
            return true;
        }
        catch (RuntimeException e)
        {
            Mappet.LOGGER.warn("Failed to join Simple Voice Chat group '{}': {}", groupId, e.getMessage());
            return false;
        }
        finally
        {
            endSuppression();
        }
    }

    public static boolean leaveGroup(UUID playerUuid)
    {
        VoicechatServerApi api = api();

        if (api == null || playerUuid == null)
        {
            return false;
        }

        VoicechatConnection connection = api.getConnectionOf(playerUuid);

        if (connection == null || !connection.isInGroup())
        {
            return false;
        }

        beginSuppression();

        try
        {
            connection.setGroup(null);
            return true;
        }
        catch (RuntimeException e)
        {
            Mappet.LOGGER.warn("Failed to leave Simple Voice Chat group: {}", e.getMessage());
            return false;
        }
        finally
        {
            endSuppression();
        }
    }

    private static VoicechatGroupData fromGroup(Group group)
    {
        if (group == null)
        {
            return null;
        }

        String name = group.getName() == null ? "" : group.getName();

        return new VoicechatGroupData(group.getId(), name, getTypeName(group.getType()), group.hasPassword(), group.isPersistent(), group.isHidden());
    }

    private static String getTypeName(Group.Type type)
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

    private static Group.Type parseType(String type)
    {
        if (type == null || type.isEmpty() || type.equalsIgnoreCase("normal"))
        {
            return Group.Type.NORMAL;
        }

        if (type.equalsIgnoreCase("open"))
        {
            return Group.Type.OPEN;
        }

        if (type.equalsIgnoreCase("isolated"))
        {
            return Group.Type.ISOLATED;
        }

        return null;
    }
}
