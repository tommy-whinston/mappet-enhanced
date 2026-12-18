package mchorse.mappet.compat.voicechat;

import de.maxhenkel.voicechat.api.VoicechatClientApi;
import de.maxhenkel.voicechat.api.Group;

import java.util.UUID;

/**
 * Client-side Simple Voice Chat state used by Mappet's client script API.
 *
 * <p>The SVC client API instance is only available from SVC client events,
 * so it is captured by {@code VoicechatClientEvents} as soon as possible.</p>
 */
public final class VoicechatClientBridge
{
    private static volatile VoicechatClientApi api;

    private VoicechatClientBridge()
    {}

    public static void captureApi(VoicechatClientApi clientApi)
    {
        if (clientApi != null)
        {
            api = clientApi;
        }
    }

    private static VoicechatClientApi api()
    {
        return api;
    }

    public static boolean isAvailable()
    {
        return api() != null;
    }

    public static boolean isConnected()
    {
        VoicechatClientApi api = api();

        return api != null && !api.isDisconnected();
    }

    public static boolean isDisabled()
    {
        VoicechatClientApi api = api();

        return api != null && api.isDisabled();
    }

    public static boolean isMuted()
    {
        VoicechatClientApi api = api();

        return api != null && api.isMuted();
    }

    public static boolean isTalking()
    {
        VoicechatClientApi api = api();

        return api != null && api.isTalking();
    }

    public static boolean isWhispering()
    {
        VoicechatClientApi api = api();

        return api != null && api.isWhispering();
    }

    public static boolean isPushToTalkKeyPressed()
    {
        VoicechatClientApi api = api();

        return api != null && api.isPushToTalkKeyPressed();
    }

    public static boolean isWhisperKeyPressed()
    {
        VoicechatClientApi api = api();

        return api != null && api.isWhisperKeyPressed();
    }

    public static VoicechatGroupData getGroup()
    {
        VoicechatClientApi api = api();

        return api == null ? null : fromGroup(api.getGroup());
    }

    public static boolean isTalking(UUID playerId)
    {
        VoicechatClientApi api = api();

        return api != null && playerId != null && api.isTalking(playerId);
    }

    public static boolean isWhispering(UUID playerId)
    {
        VoicechatClientApi api = api();

        return api != null && playerId != null && api.isWhispering(playerId);
    }

    public static boolean isDisabled(UUID playerId)
    {
        VoicechatClientApi api = api();

        return api != null && playerId != null && api.isDisabled(playerId);
    }

    public static boolean isDisconnected(UUID playerId)
    {
        VoicechatClientApi api = api();

        if (playerId == null)
        {
            return true;
        }

        return api == null || api.isDisconnected(playerId);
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
}
