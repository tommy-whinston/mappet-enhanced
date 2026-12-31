package mchorse.mappet.api.scripts.client.user.voicechat;

/**
 * Client-side snapshot of the local player's Simple Voice Chat group.
 *
 * <p>Obtained from {@code c.getPlayer().getVoiceChat().getGroup()} when the
 * client voice chat integration is available and the local player is in a
 * group. All values reflect the client's current view of the group.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var vc = c.getPlayer().getVoiceChat();
 *
 *     if (vc === null || !vc.isAvailable() || !vc.isInGroup())
 *     {
 *         c.send("You are not in a voice chat group");
 *         return;
 *     }
 *
 *     var group = vc.getGroup();
 *
 *     c.send("Group: " + group.getName() + " (" + group.getId() + ")");
 *     c.send("Type: " + group.getType() + ", password protected: " + group.hasPassword());
 *     c.send("Persistent: " + group.isPersistent() + ", hidden: " + group.isHidden());
 * }
 * }</pre>
 */
public interface IScriptClientVoiceChatGroup
{
    /**
     * Group UUID as a string.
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
     *         c.send("Group UUID: " + group.getId());
     *     }
     * }
     * }</pre>
     */
    String getId();

    /**
     * Group display name.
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
     *         c.send("You are in group: " + group.getName());
     *     }
     * }
     * }</pre>
     */
    String getName();

    /**
     * Group type: {@code "normal"}, {@code "open"} or {@code "isolated"}.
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
     *         c.send("Group type: " + group.getType());
     *     }
     * }
     * }</pre>
     */
    String getType();

    /**
     * Whether the group has a password.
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
     *         if (group.hasPassword())
     *         {
     *             c.send("This group is password protected");
     *         }
     *     }
     * }
     * }</pre>
     */
    boolean hasPassword();

    /**
     * Whether the group is persistent.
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
     *         c.send("Persistent group: " + group.isPersistent());
     *     }
     * }
     * }</pre>
     */
    boolean isPersistent();

    /**
     * Whether the group is hidden from the SVC group list.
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
     *         c.send("Hidden group: " + group.isHidden());
     *     }
     * }
     * }</pre>
     */
    boolean isHidden();
}
