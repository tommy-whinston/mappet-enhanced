package mchorse.mappet.api.scripts.client.user.voicechat;

import mchorse.mappet.api.scripts.client.user.IScriptEntity;

/**
 * Read-only view of Simple Voice Chat state on the client.
 *
 * <p>Available through {@code c.getClient().getVoiceChat()} and
 * {@code c.getPlayer().getVoiceChat()}, which return {@code null} when Simple
 * Voice Chat is not installed on the client. Check {@link #isAvailable()}
 * before the SVC client has initialized.</p>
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
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getClient().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         c.send("Simple Voice Chat is ready");
     *     }
     * }
     * }</pre>
     */
    boolean isAvailable();

    /**
     * Whether the local client is connected to the voice server.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getPlayer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         c.send("Connected to voice chat: " + vc.isConnected());
     *     }
     * }
     * }</pre>
     */
    boolean isConnected();

    /**
     * Whether the local player has voice chat disabled in SVC settings.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getClient().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable() && vc.isDisabled())
     *     {
     *         c.send("Voice chat is disabled in Simple Voice Chat settings");
     *     }
     * }
     * }</pre>
     */
    boolean isDisabled();

    /**
     * Whether the local player's microphone is muted in SVC settings.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getPlayer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable() && vc.isMuted())
     *     {
     *         c.send("Your microphone is muted");
     *     }
     * }
     * }</pre>
     */
    boolean isMuted();

    /**
     * Whether the local player is currently talking.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getPlayer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable() && vc.isTalking())
     *     {
     *         c.send("You are talking");
     *     }
     * }
     * }</pre>
     */
    boolean isTalking();

    /**
     * Whether the local player is currently whispering.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getPlayer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable() && vc.isWhispering())
     *     {
     *         c.send("You are whispering");
     *     }
     * }
     * }</pre>
     */
    boolean isWhispering();

    /**
     * Whether the push-to-talk key is currently pressed.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getPlayer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable() && vc.isPushToTalkKeyPressed())
     *     {
     *         c.send("Push-to-talk key is pressed");
     *     }
     * }
     * }</pre>
     */
    boolean isPushToTalkKeyPressed();

    /**
     * Whether the whisper key is currently pressed.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getPlayer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable() && vc.isWhisperKeyPressed())
     *     {
     *         c.send("Whisper key is pressed");
     *     }
     * }
     * }</pre>
     */
    boolean isWhisperKeyPressed();

    /**
     * Whether the local player is currently in a voice chat group.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getClient().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         c.send("In voice group: " + vc.isInGroup());
     *     }
     * }
     * }</pre>
     */
    boolean isInGroup();

    /**
     * The local player's current voice chat group, or {@code null} if not in a
     * group or SVC is unavailable.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getPlayer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable() && vc.isInGroup())
     *     {
     *         var group = vc.getGroup();
     *
     *         if (group !== null)
     *         {
     *             c.send("Voice group: " + group.getName());
     *         }
     *     }
     * }
     * }</pre>
     */
    IScriptClientVoiceChatGroup getGroup();

    /**
     * Whether a player with the given UUID is currently talking.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getPlayer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         var uuid = c.getSubject().getUniqueId();
     *
     *         c.send("Talking: " + vc.isTalking(uuid));
     *     }
     * }
     * }</pre>
     */
    boolean isTalking(String uuid);

    /**
     * Whether the given entity is currently talking.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getPlayer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         for each (var player in c.getWorld().getPlayers())
     *         {
     *             if (vc.isTalking(player))
     *             {
     *                 c.send(player.getName() + " is talking");
     *             }
     *         }
     *     }
     * }
     * }</pre>
     */
    boolean isTalking(IScriptEntity player);

    /**
     * Whether a player with the given UUID is currently whispering.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getClient().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         var uuid = c.getPlayer().getUniqueId();
     *
     *         c.send("Whispering: " + vc.isWhispering(uuid));
     *     }
     * }
     * }</pre>
     */
    boolean isWhispering(String uuid);

    /**
     * Whether the given entity is currently whispering.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getPlayer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         var target = c.getSubject();
     *
     *         c.send("Whispering: " + vc.isWhispering(target));
     *     }
     * }
     * }</pre>
     */
    boolean isWhispering(IScriptEntity player);

    /**
     * Whether a player with the given UUID has voice chat disabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getPlayer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         var uuid = c.getSubject().getUniqueId();
     *
     *         if (vc.isDisabled(uuid))
     *         {
     *             c.send("This player has voice chat disabled");
     *         }
     *     }
     * }
     * }</pre>
     */
    boolean isDisabled(String uuid);

    /**
     * Whether the given entity has voice chat disabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getClient().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         var target = c.getSubject();
     *
     *         c.send("Voice chat disabled: " + vc.isDisabled(target));
     *     }
     * }
     * }</pre>
     */
    boolean isDisabled(IScriptEntity player);

    /**
     * Whether a player with the given UUID is disconnected from voice chat.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getPlayer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         var uuid = c.getPlayer().getUniqueId();
     *
     *         if (vc.isDisconnected(uuid))
     *         {
     *             c.send("Voice chat connection is lost");
     *         }
     *     }
     * }
     * }</pre>
     */
    boolean isDisconnected(String uuid);

    /**
     * Whether the given entity is disconnected from voice chat.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getPlayer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         for each (var player in c.getWorld().getPlayers())
     *         {
     *             if (vc.isDisconnected(player))
     *             {
     *                 c.send(player.getName() + " is disconnected from voice chat");
     *             }
     *         }
     *     }
     * }
     * }</pre>
     */
    boolean isDisconnected(IScriptEntity player);
}
