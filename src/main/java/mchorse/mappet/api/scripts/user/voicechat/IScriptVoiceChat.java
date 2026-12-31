package mchorse.mappet.api.scripts.user.voicechat;

import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;

import java.util.List;

/**
 * Server-side Simple Voice Chat manager.
 *
 * <p>Available through {@code c.getServer().getVoiceChat()}, which returns
 * {@code null} when Simple Voice Chat is not installed on the server. Check
 * {@link #isAvailable()} to see whether its voice server is currently
 * running.</p>
 *
 * <pre>{@code
 * var vc = c.getServer().getVoiceChat();
 *
 * if (vc.isAvailable()) {
 *     var group = vc.createGroup("Отряд", { type: "isolated", hidden: true });
 *     c.getSubject().getVoiceChat().joinGroup(group);
 * }
 * }</pre>
 */
public interface IScriptVoiceChat
{
    /**
     * Whether Simple Voice Chat is installed on the server and its voice
     * server is currently running.
     */
    boolean isAvailable();

    /**
     * Get voice chat controls for an online player.
     *
     * <p>This is equivalent to {@link IScriptPlayer#getVoiceChat()}. Returns
     * {@code null} if the given player is {@code null}.</p>
     */
    IScriptVoiceChatPlayer getPlayer(IScriptPlayer player);

    /**
     * Voice chat handles for all online players. Returns an empty list when
     * Simple Voice Chat is unavailable.
     */
    List<IScriptVoiceChatPlayer> getPlayers();

    /** Voice chat handles for players that are currently talking. */
    List<IScriptVoiceChatPlayer> getTalkingPlayers();

    /**
     * All currently existing Simple Voice Chat groups.
     */
    List<IScriptVoiceChatGroup> getGroups();

    /**
     * Get an existing group by its UUID string.
     * Returns {@code null} if the group does not exist or the UUID is invalid.
     */
    IScriptVoiceChatGroup getGroup(String id);

    /**
     * Find an existing voice chat group by its display name (case-insensitive).
     * Returns {@code null} when no group with that name exists.
     */
    IScriptVoiceChatGroup getGroupByName(String name);

    /**
     * Create a temporary (non-persistent) group with default options.
     *
     * <p>A non-persistent group only starts existing on the voice server once
     * a player joins it via {@link IScriptVoiceChatPlayer#joinGroup(IScriptVoiceChatGroup)}.
     * Use {@link #createGroup(String, Object)} with {@code persistent: true}
     * to register it immediately.</p>
     *
     * @param name group name.
     * @return group handle, or {@code null} if SVC is unavailable or the name is invalid.
     */
    IScriptVoiceChatGroup createGroup(String name);

    /**
     * Create a group with options.
     *
     * <p>Available options (all optional):</p>
     * <ul>
     *     <li>{@code password} — string, group password (never revealed by SVC, only {@code hasPassword()}).</li>
     *     <li>{@code persistent} — boolean, whether the group stays on the server (default {@code false}).</li>
     *     <li>{@code hidden} — boolean, whether the group is hidden from the SVC group list (default {@code false}).</li>
     *     <li>{@code type} — string: {@code "normal"}, {@code "open"} or {@code "isolated"} (default {@code "normal"}).</li>
     *     <li>{@code id} — optional UUID string for the group.</li>
     * </ul>
     *
     * <pre>{@code
     * var group = vc.createGroup("Рация", {
     *     password: "1234",
     *     persistent: true,
     *     hidden: true,
     *     type: "isolated"
     * });
     * }</pre>
     *
     * @return group handle, or {@code null} if SVC is unavailable or options are invalid.
     */
    IScriptVoiceChatGroup createGroup(String name, Object options);

    /**
     * Remove a persistent group that has no players in it. Temporary groups
     * are removed automatically by SVC when they become empty.
     *
     * @param id group UUID string.
     * @return whether the group was removed.
     */
    boolean removeGroup(String id);
}
