package mchorse.mappet.api.scripts.client.user.voicechat;

/**
 * Client-side snapshot of the local player's Simple Voice Chat group.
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
