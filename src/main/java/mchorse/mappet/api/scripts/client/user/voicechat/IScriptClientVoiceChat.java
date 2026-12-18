package mchorse.mappet.api.scripts.client.user.voicechat;

import mchorse.mappet.api.scripts.client.user.IScriptEntity;

/**
 * Read-only view of Simple Voice Chat state on the client.
 *
 * <p>Available through {@code c.getClient().getVoiceChat()} and
 * {@code c.getPlayer().getVoiceChat()}. The object is never {@code null}.
 * Check {@link #isAvailable()} when the script should behave differently
 * without Simple Voice Chat, or before the SVC client has initialized.</p>
 *
 * <pre>{@code
 * var vc = c.getPlayer().getVoiceChat();
 *
 * if (vc.isAvailable() && vc.isMuted()) {
 *     c.send("Микрофон выключен");
 * }
 * }</pre>
 */
public interface IScriptClientVoiceChat
{
    /**
     * Whether Simple Voice Chat is installed and its client API is available.
     * The client API becomes available after SVC initializes its connection.
     */
    boolean isAvailable();

    /**
     * Whether the local client is connected to the voice server.
     */
    boolean isConnected();

    /**
     * Whether the local player has voice chat disabled in SVC settings.
     */
    boolean isDisabled();

    /**
     * Whether the local player's microphone is muted in SVC settings.
     */
    boolean isMuted();

    /**
     * Whether the local player is currently talking.
     */
    boolean isTalking();

    /**
     * Whether the local player is currently whispering.
     */
    boolean isWhispering();

    /**
     * Whether the push-to-talk key is currently pressed.
     */
    boolean isPushToTalkKeyPressed();

    /**
     * Whether the whisper key is currently pressed.
     */
    boolean isWhisperKeyPressed();

    /**
     * Whether the local player is currently in a voice chat group.
     */
    boolean isInGroup();

    /**
     * The local player's current voice chat group, or {@code null} if not in a
     * group or SVC is unavailable.
     */
    IScriptClientVoiceChatGroup getGroup();

    /**
     * Whether a player with the given UUID is currently talking.
     */
    boolean isTalking(String uuid);

    /**
     * Whether the given entity is currently talking.
     */
    boolean isTalking(IScriptEntity player);

    /**
     * Whether a player with the given UUID is currently whispering.
     */
    boolean isWhispering(String uuid);

    /**
     * Whether the given entity is currently whispering.
     */
    boolean isWhispering(IScriptEntity player);

    /**
     * Whether a player with the given UUID has voice chat disabled.
     */
    boolean isDisabled(String uuid);

    /**
     * Whether the given entity has voice chat disabled.
     */
    boolean isDisabled(IScriptEntity player);

    /**
     * Whether a player with the given UUID is disconnected from voice chat.
     */
    boolean isDisconnected(String uuid);

    /**
     * Whether the given entity is disconnected from voice chat.
     */
    boolean isDisconnected(IScriptEntity player);
}
