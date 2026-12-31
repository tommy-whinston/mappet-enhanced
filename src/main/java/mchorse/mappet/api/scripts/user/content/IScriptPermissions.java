package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.entities.IScriptEntity;

/**
 * Operator/permission helpers and console command execution for scripts.
 *
 * <p>Obtained with {@code mappet.getPermissions()}. Use it to query or change
 * operator status and permission levels by entity or username, and to run
 * commands as the server console.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var permissions = mappet.getPermissions();
 *     var player = c.getPlayer();
 *
 *     if (player === null)
 *     {
 *         return;
 *     }
 *
 *     c.send(player.getName() + " op: " + permissions.isOp(player) + ", level: " + permissions.getPermissionLevel(player));
 *
 *     if (permissions.hasPermissionLevel(player, 2))
 *     {
 *         permissions.executeCommand("give " + player.getName() + " minecraft:diamond 1");
 *     }
 *
 *     if (permissions.setPermissionLevel("Helper", 2))
 *     {
 *         c.send("Helper permission level updated");
 *     }
 * }
 * }</pre>
 */
public interface IScriptPermissions
{
    /**
     * Check whether the given entity is an operator. Only server players can
     * be operators; for {@code null} and non-player entities this returns
     * {@code false}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var permissions = mappet.getPermissions();
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         c.send(player.getName() + " is op: " + permissions.isOp(player));
     *     }
     * }
     * }</pre>
     *
     * @param entity entity to check
     * @return true if the entity is a player with permission level above 0
     */
    boolean isOp(IScriptEntity entity);

    /**
     * Get the permission level of the given entity, from {@code 0} to
     * {@code 4}. Returns {@code 0} for {@code null}, non-player entities and
     * players without permissions.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var permissions = mappet.getPermissions();
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         c.send("Permission level: " + permissions.getPermissionLevel(player));
     *     }
     * }
     * }</pre>
     *
     * @param entity entity whose permission level is queried
     * @return permission level in the {@code 0..4} range
     */
    int getPermissionLevel(IScriptEntity entity);

    /**
     * Check whether the given entity has at least the requested permission
     * level. The requested level is clamped to the {@code 0..4} range.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var permissions = mappet.getPermissions();
     *     var player = c.getPlayer();
     *
     *     if (player !== null && permissions.hasPermissionLevel(player, 2))
     *     {
     *         player.send("You have permission to use this command!");
     *     }
     * }
     * }</pre>
     *
     * @param entity entity whose permission level is checked
     * @param level minimum permission level required
     * @return true if the entity's permission level is at least the requested level
     */
    boolean hasPermissionLevel(IScriptEntity entity, int level);

    /**
     * Check whether the player with the given username is an operator. Works
     * for both online and offline players using the server's operator list;
     * returns {@code false} for a {@code null} or empty username.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var permissions = mappet.getPermissions();
     *
     *     c.send("Notch is op: " + permissions.isPlayerOp("Notch"));
     * }
     * }</pre>
     *
     * @param username player name to check
     * @return true if the player is an operator
     */
    boolean isPlayerOp(String username);

    /**
     * Get the permission level of the player with the given username, from
     * {@code 0} to {@code 4}. Online players return their effective level;
     * offline players found in the operator list return {@code 4}, otherwise
     * {@code 0}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var permissions = mappet.getPermissions();
     *
     *     c.send("Notch permission level: " + permissions.getPlayerPermissionLevel("Notch"));
     * }
     * }</pre>
     *
     * @param username player name to check
     * @return permission level in the {@code 0..4} range
     */
    int getPlayerPermissionLevel(String username);

    /**
     * Grant or revoke operator status for the given username by setting their
     * permission level to {@code 4} or {@code 0}. The operator list is saved
     * and online players receive an updated command tree.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var permissions = mappet.getPermissions();
     *
     *     if (permissions.setOp("Notch", true))
     *     {
     *         c.send("Notch is now an operator");
     *     }
     * }
     * }</pre>
     *
     * @param username player name
     * @param op true to grant operator status, false to revoke it
     * @return true if the operator list was saved successfully
     */
    boolean setOp(String username, boolean op);

    /**
     * Set the permission level of the given username and save the server
     * operator list. The level is clamped to the {@code 0..4} range; setting
     * {@code 0} removes the op entry, and online players receive an updated
     * command tree.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var permissions = mappet.getPermissions();
     *
     *     if (permissions.setPermissionLevel("Notch", 2))
     *     {
     *         c.send("Notch now has permission level 2");
     *     }
     * }
     * }</pre>
     *
     * @param username player name
     * @param level permission level to set, clamped to {@code 0..4}
     * @return true if the operator list was saved successfully
     */
    boolean setPermissionLevel(String username, int level);

    /**
     * Executes a command as the server console (permission level 4).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var permissions = mappet.getPermissions();
     *     var result = permissions.executeCommand("give @a minecraft:apple 1");
     *
     *     c.send("Command result: " + result);
     * }
     * }</pre>
     *
     * @param command command to execute, with or without a leading slash
     * @return command result count returned by the command manager, or {@code 0} when unavailable
     */
    int executeCommand(String command);
}
