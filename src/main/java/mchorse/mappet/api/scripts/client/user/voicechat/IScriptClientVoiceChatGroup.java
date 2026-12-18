package mchorse.mappet.api.scripts.client.user.voicechat;

/**
 * Client-side snapshot of the local player's Simple Voice Chat group.
 */
public interface IScriptClientVoiceChatGroup
{
    /**
     * Group UUID as a string.
     */
    String getId();

    /**
     * Group display name.
     */
    String getName();

    /**
     * Group type: {@code "normal"}, {@code "open"} or {@code "isolated"}.
     */
    String getType();

    /**
     * Whether the group has a password.
     */
    boolean hasPassword();

    /**
     * Whether the group is persistent.
     */
    boolean isPersistent();

    /**
     * Whether the group is hidden from the SVC group list.
     */
    boolean isHidden();
}
