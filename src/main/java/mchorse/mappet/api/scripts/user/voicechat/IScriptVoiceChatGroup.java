package mchorse.mappet.api.scripts.user.voicechat;

import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;

import java.util.List;

/**
 * A Simple Voice Chat group handle.
 *
 * <p>Returned by {@code IScriptVoiceChat.createGroup()}, {@code getGroup()},
 * {@code getGroups()} and {@code player.getVoiceChat().getGroup()}.</p>
 */
public interface IScriptVoiceChatGroup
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
     * Whether the group has a password. The password itself is not exposed by
     * the Simple Voice Chat API.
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

    /**
     * Players currently in this group.
     */
    List<IScriptPlayer> getPlayers();

    /**
     * Join the given player to this group.
     *
     * @return whether the join action was performed.
     */
    boolean join(IScriptPlayer player);

    /**
     * Remove the given player from this group if they are currently in it.
     *
     * @return whether the player left the group.
     */
    boolean leave(IScriptPlayer player);

    /**
     * Remove a persistent group that has no players in it, or discard a
     * temporary group handle that nobody has joined yet.
     *
     * @return whether the group was removed.
     */
    boolean remove();
}
