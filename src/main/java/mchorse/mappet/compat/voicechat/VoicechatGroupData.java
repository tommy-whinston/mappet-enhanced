package mchorse.mappet.compat.voicechat;

import java.util.UUID;

/**
 * Plain snapshot of a Simple Voice Chat group used by the scripting API.
 * Kept free of SVC API types so scripts can use it even when SVC is absent.
 */
public record VoicechatGroupData(UUID id, String name, String type, boolean hasPassword, boolean persistent, boolean hidden)
{
    public String getIdString()
    {
        return this.id == null ? "" : this.id.toString();
    }
}
