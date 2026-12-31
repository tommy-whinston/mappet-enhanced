package mchorse.mappet.api.scripts.user.voicechat;

import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;

import java.util.List;

/**
 * A Simple Voice Chat group handle.
 *
 * <p>Returned by {@code IScriptVoiceChat.createGroup()}, {@code getGroup()},
 * {@code getGroups()} and {@code player.getVoiceChat().getGroup()}.</p>
 *
 * <p>Use it to inspect the group's type and flags, manage member players and
 * remove empty persistent groups.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var vc = c.getServer().getVoiceChat();
 *     var player = c.getPlayer();
 *
 *     if (vc === null || !vc.isAvailable() || player === null)
 *     {
 *         return;
 *     }
 *
 *     var group = vc.createGroup("Squad", { type: "open", hidden: true, persistent: true });
 *
 *     if (group !== null)
 *     {
 *         group.join(player);
 *         c.send("Group: " + group.getName() + " (" + group.getType() + "), members: " + group.getPlayers().size());
 *         group.leave(player);
 *         group.remove();
 *     }
 * }
 * }</pre>
 */
public interface IScriptVoiceChatGroup
{
    /**
     * Group UUID as a string.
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
     *             c.send("Group UUID: " + group.getId());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return group UUID string
     */
    String getId();

    /**
     * Group display name.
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
     *             c.send("Group name: " + group.getName());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return group display name
     */
    String getName();

    /**
     * Group type: {@code "normal"}, {@code "open"} or {@code "isolated"}.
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
     *             c.send("Group type: " + group.getType());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return group type name
     */
    String getType();

    /**
     * Whether the group has a password. The password itself is not exposed by
     * the Simple Voice Chat API.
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
     *             c.send("Password protected: " + group.hasPassword());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return whether the group is password protected
     */
    boolean hasPassword();

    /**
     * Whether the group is persistent.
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
     *             c.send("Persistent group: " + group.isPersistent());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return whether the group is persistent
     */
    boolean isPersistent();

    /**
     * Whether the group is hidden from the SVC group list.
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
     *             c.send("Hidden group: " + group.isHidden());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return whether the group is hidden
     */
    boolean isHidden();

    /**
     * Players currently in this group.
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
     *             for each (var player in group.getPlayers())
     *             {
     *                 c.send("Member: " + player.getName());
     *             }
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return list of players in the group
     */
    List<IScriptPlayer> getPlayers();

    /**
     * Join the given player to this group.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getServer().getVoiceChat();
     *     var player = c.getPlayer();
     *
     *     if (vc !== null && vc.isAvailable() && player !== null)
     *     {
     *         var group = vc.getGroupByName("Squad");
     *
     *         if (group !== null && group.join(player))
     *         {
     *             c.send(player.getName() + " joined " + group.getName());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param player player to add to the group
     * @return whether the join action was performed.
     */
    boolean join(IScriptPlayer player);

    /**
     * Remove the given player from this group if they are currently in it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var vc = c.getServer().getVoiceChat();
     *     var player = c.getPlayer();
     *
     *     if (vc !== null && vc.isAvailable() && player !== null)
     *     {
     *         var group = vc.getGroupByName("Squad");
     *
     *         if (group !== null && group.leave(player))
     *         {
     *             c.send(player.getName() + " left " + group.getName());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param player player to remove from the group
     * @return whether the player left the group.
     */
    boolean leave(IScriptPlayer player);

    /**
     * Remove a persistent group that has no players in it, or discard a
     * temporary group handle that nobody has joined yet.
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
     *         if (group !== null && group.remove())
     *         {
     *             c.send("Group removed");
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return whether the group was removed.
     */
    boolean remove();
}
