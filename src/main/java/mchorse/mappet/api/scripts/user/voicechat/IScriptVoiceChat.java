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
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getServer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         c.send("Simple Voice Chat is available!");
     *     }
     * }
     * }</pre>
     */
    boolean isAvailable();

    /**
     * Get voice chat controls for an online player.
     *
     * <p>This is equivalent to {@link IScriptPlayer#getVoiceChat()}. Returns
     * {@code null} if the given player is {@code null}.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getServer().getVoiceChat();
     *     var player = c.getPlayer();
     *
     *     if (vc !== null && player !== null)
     *     {
     *         var voice = vc.getPlayer(player);
     *
     *         if (voice !== null && voice.isConnected())
     *         {
     *             c.send("Voice chat connected for " + player.getName());
     *         }
     *     }
     * }
     * }</pre>
     */
    IScriptVoiceChatPlayer getPlayer(IScriptPlayer player);

    /**
     * Voice chat handles for all online players. Returns an empty list when
     * Simple Voice Chat is unavailable.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getServer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         for each (var voice in vc.getPlayers())
     *         {
     *             c.send(voice.getPlayer().getName() + " connected: " + voice.isConnected());
     *         }
     *     }
     * }
     * }</pre>
     */
    List<IScriptVoiceChatPlayer> getPlayers();

    /**
     * Voice chat handles for players that are currently talking.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getServer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         var talking = vc.getTalkingPlayers();
     *
     *         if (talking.size() > 0)
     *         {
     *             c.send("Players talking now: " + talking.size());
     *         }
     *     }
     * }
     * }</pre>
     */
    List<IScriptVoiceChatPlayer> getTalkingPlayers();

    /**
     * All currently existing Simple Voice Chat groups.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getServer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         for each (var group in vc.getGroups())
     *         {
     *             c.send(group.getName() + " [" + group.getType() + "]");
     *         }
     *     }
     * }
     * }</pre>
     */
    List<IScriptVoiceChatGroup> getGroups();

    /**
     * Get an existing group by its UUID string.
     * Returns {@code null} if the group does not exist or the UUID is invalid.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getServer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         var group = vc.getGroup("29a91933-86f2-4683-8a87-218084d8c927");
     *
     *         if (group !== null)
     *         {
     *             c.send("Group: " + group.getName());
     *         }
     *     }
     * }
     * }</pre>
     */
    IScriptVoiceChatGroup getGroup(String id);

    /**
     * Find an existing voice chat group by its display name (case-insensitive).
     * Returns {@code null} when no group with that name exists.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getServer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         var group = vc.getGroupByName("Squad");
     *
     *         if (group !== null)
     *         {
     *             c.send("Squad group UUID: " + group.getId());
     *         }
     *     }
     * }
     * }</pre>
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
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getServer().getVoiceChat();
     *     var player = c.getPlayer();
     *
     *     if (vc !== null && vc.isAvailable() && player !== null)
     *     {
     *         var group = vc.createGroup("Squad");
     *
     *         if (group !== null)
     *         {
     *             player.getVoiceChat().joinGroup(group);
     *         }
     *     }
     * }
     * }</pre>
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
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getServer().getVoiceChat();
     *
     *     if (vc !== null && vc.isAvailable())
     *     {
     *         var group = vc.getGroupByName("Squad");
     *
     *         if (group !== null && vc.removeGroup(group.getId()))
     *         {
     *             c.send("Group removed");
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param id group UUID string.
     * @return whether the group was removed.
     */
    boolean removeGroup(String id);
}
