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
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         var player = voice.getPlayer();
     *
     *         if (player !== null)
     *         {
     *             c.send("Voice chat owner: " + player.getName());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return online player behind this handle, or {@code null}
     */
    IScriptPlayer getPlayer();

    /**
     * Whether Simple Voice Chat is installed on the server and its voice
     * server is running.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         c.send("Voice chat available: " + voice.isAvailable());
     *     }
     * }
     * }</pre>
     *
     * @return whether Simple Voice Chat is available
     */
    boolean isAvailable();

    /**
     * Whether the player is currently connected to Simple Voice Chat.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         c.send("Connected: " + voice.isConnected());
     *     }
     * }
     * }</pre>
     *
     * @return whether the player is connected to voice chat
     */
    boolean isConnected();

    /**
     * Whether the player has a compatible Simple Voice Chat client installed.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         c.send("Voice chat mod installed: " + voice.isInstalled());
     *     }
     * }
     * }</pre>
     *
     * @return whether the player has Simple Voice Chat installed
     */
    boolean isInstalled();

    /**
     * Whether the player is currently talking (sending voice data).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         c.send("Talking: " + voice.isTalking());
     *     }
     * }
     * }</pre>
     *
     * @return whether the player is currently talking
     */
    boolean isTalking();

    /**
     * Whether the player is currently talking with whisper distance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         c.send("Whispering: " + voice.isWhispering());
     *     }
     * }
     * }</pre>
     *
     * @return whether the player is currently whispering
     */
    boolean isWhispering();

    /**
     * Whether the player is disconnected from voice chat.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         c.send("Disconnected: " + voice.isDisconnected());
     *     }
     * }
     * }</pre>
     *
     * @return whether the player is disconnected from voice chat
     */
    boolean isDisconnected();

    /**
     * Whether the player has voice chat disabled in their SVC client settings.
     *
     * <p>This is the SVC {@code disabled} state (the player turned voice chat
     * off), not the server-side mute controlled by {@link #setMute(boolean)}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         c.send("Disabled in client settings: " + voice.isDisabled());
     *     }
     * }
     * }</pre>
     *
     * @return whether voice chat is disabled in the player's client settings
     */
    boolean isDisabled();

    /**
     * Whether the player is muted on the server by Mappet
     * ({@link #setMute(boolean)}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         c.send("Muted: " + voice.isMuted());
     *     }
     * }
     * }</pre>
     *
     * @return whether the player is muted on the server
     */
    boolean isMuted();

    /**
     * Mute or unmute the player's microphone on the server side.
     *
     * <p>While muted, SVC microphone packets from this player are dropped, so
     * other players cannot hear them in any channel, including voice groups.
     * This does not change the player's own SVC mute button or the SVC
     * {@code disabled} flag.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         voice.setMute(true);
     *         c.send("Muted: " + voice.isMuted());
     *     }
     * }
     * }</pre>
     *
     * @param muted true to mute the player, false to unmute
     */
    void setMute(boolean muted);

    /**
     * Whether the player is currently in a voice chat group.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         c.send("In group: " + voice.isInGroup());
     *     }
     * }
     * }</pre>
     *
     * @return whether the player is in a voice chat group
     */
    boolean isInGroup();

    /**
     * The player's current voice chat group, or {@code null} if not in a group
     * or SVC is unavailable.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         var group = voice.getGroup();
     *
     *         if (group !== null)
     *         {
     *             c.send("Current group: " + group.getName());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return current voice chat group, or {@code null}
     */
    IScriptVoiceChatGroup getGroup();

    /**
     * Join the player to the given group. Also works for a temporary group
     * returned by {@code createGroup()} before anyone has joined it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var manager = c.getServer().getVoiceChat();
     *     var player = c.getPlayer();
     *
     *     if (manager !== null && manager.isAvailable() && player !== null)
     *     {
     *         var voice = player.getVoiceChat();
     *         var group = manager.createGroup("Squad");
     *
     *         if (voice !== null && group !== null && voice.joinGroup(group))
     *         {
     *             c.send(player.getName() + " joined the Squad group");
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param group group to join
     * @return whether the join action was performed.
     */
    boolean joinGroup(IScriptVoiceChatGroup group);

    /**
     * Join the player to an existing group by its UUID string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var manager = c.getServer().getVoiceChat();
     *     var player = c.getPlayer();
     *
     *     if (manager !== null && manager.isAvailable() && player !== null)
     *     {
     *         var group = manager.getGroupByName("Squad");
     *         var voice = player.getVoiceChat();
     *
     *         if (voice !== null && group !== null && voice.joinGroup(group.getId()))
     *         {
     *             c.send(player.getName() + " joined the Squad group");
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param groupId group UUID string
     * @return whether the group exists and the join action was performed.
     */
    boolean joinGroup(String groupId);

    /**
     * Leave the player's current voice chat group.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         voice.leaveGroup();
     *         c.send("In group: " + voice.isInGroup());
     *     }
     * }
     * }</pre>
     */
    void leaveGroup();

    /**
     * Current voice distance in blocks: the per-player override set with
     * {@link #setVoiceDistance(double)}, or the SVC server default distance.
     * Returns {@code 0} when SVC is unavailable.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         c.send("Voice distance: " + voice.getVoiceDistance());
     *     }
     * }
     * }</pre>
     *
     * @return current voice distance in blocks
     */
    double getVoiceDistance();

    /**
     * Override the distance at which other players can hear this player.
     *
     * <p>The override replaces SVC's computed distance for every microphone
     * packet, including whisper distance. Pass a non-positive value to reset
     * it. The override is cleared when the player leaves the server.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         voice.setVoiceDistance(32);
     *         c.send("Voice distance: " + voice.getVoiceDistance());
     *     }
     * }
     * }</pre>
     *
     * @param distance voice distance in blocks, or a non-positive value to reset
     */
    void setVoiceDistance(double distance);

    /**
     * Remove the per-player voice distance override and return to SVC defaults.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var voice = c.getSubject().getVoiceChat();
     *
     *     if (voice !== null)
     *     {
     *         voice.resetVoiceDistance();
     *         c.send("Voice distance: " + voice.getVoiceDistance());
     *     }
     * }
     * }</pre>
     */
    void resetVoiceDistance();
}
