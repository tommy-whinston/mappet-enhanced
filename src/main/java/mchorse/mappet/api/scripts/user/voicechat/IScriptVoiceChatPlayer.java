package mchorse.mappet.api.scripts.user.voicechat;

import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;

/**
 * Voice chat controls and state of a player.
 *
 * <p>Obtained through {@code player.getVoiceChat()} or
 * {@code c.getServer().getVoiceChat().getPlayer(player)}. Those methods return
 * {@code null} when Simple Voice Chat is not installed on the server. When
 * Simple Voice Chat is installed but its voice server is not running, state
 * getters return {@code false} and actions do nothing.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var player = c.getSubject();
 *     var vc = player.getVoiceChat();
 *
 *     vc.setMute(true);        // server-side mute: nobody hears the player
 *     vc.setVoiceDistance(4);  // override hearing distance
 * }
 * }</pre>
 */
public interface IScriptVoiceChatPlayer
{
    /**
     * The online player behind this voice chat handle, or {@code null} if the
     * player is no longer online.
     */
    IScriptPlayer getPlayer();

    /**
     * Whether Simple Voice Chat is installed on the server and its voice
     * server is running.
     */
    boolean isAvailable();

    /**
     * Whether the player is currently connected to Simple Voice Chat.
     */
    boolean isConnected();

    /**
     * Whether the player has a compatible Simple Voice Chat client installed.
     */
    boolean isInstalled();

    /** Whether the player is currently talking (sending voice data). */
    boolean isTalking();

    /** Whether the player is currently talking with whisper distance. */
    boolean isWhispering();

    /** Whether the player is disconnected from voice chat. */
    boolean isDisconnected();

    /**
     * Whether the player has voice chat disabled in their SVC client settings.
     *
     * <p>This is the SVC {@code disabled} state (the player turned voice chat
     * off), not the server-side mute controlled by {@link #setMute(boolean)}.</p>
     */
    boolean isDisabled();

    /**
     * Whether the player is muted on the server by Mappet
     * ({@link #setMute(boolean)}).
     */
    boolean isMuted();

    /**
     * Mute or unmute the player's microphone on the server side.
     *
     * <p>While muted, SVC microphone packets from this player are dropped, so
     * other players cannot hear them in any channel, including voice groups.
     * This does not change the player's own SVC mute button or the SVC
     * {@code disabled} flag.</p>
     */
    void setMute(boolean muted);

    /**
     * Whether the player is currently in a voice chat group.
     */
    boolean isInGroup();

    /**
     * The player's current voice chat group, or {@code null} if not in a group
     * or SVC is unavailable.
     */
    IScriptVoiceChatGroup getGroup();

    /**
     * Join the player to the given group. Also works for a temporary group
     * returned by {@code createGroup()} before anyone has joined it.
     *
     * @return whether the join action was performed.
     */
    boolean joinGroup(IScriptVoiceChatGroup group);

    /**
     * Join the player to an existing group by its UUID string.
     *
     * @return whether the group exists and the join action was performed.
     */
    boolean joinGroup(String groupId);

    /**
     * Leave the player's current voice chat group.
     */
    void leaveGroup();

    /**
     * Current voice distance in blocks: the per-player override set with
     * {@link #setVoiceDistance(double)}, or the SVC server default distance.
     * Returns {@code 0} when SVC is unavailable.
     */
    double getVoiceDistance();

    /**
     * Override the distance at which other players can hear this player.
     *
     * <p>The override replaces SVC's computed distance for every microphone
     * packet, including whisper distance. Pass a non-positive value to reset
     * it. The override is cleared when the player leaves the server.</p>
     */
    void setVoiceDistance(double distance);

    /**
     * Remove the per-player voice distance override and return to SVC defaults.
     */
    void resetVoiceDistance();
}
