package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.entities.IScriptEntity;

/**
 * Operator/permission helpers and console command execution for scripts.
 */
public interface IScriptPermissions
{
    boolean isOp(IScriptEntity entity);

    int getPermissionLevel(IScriptEntity entity);

    boolean hasPermissionLevel(IScriptEntity entity, int level);

    boolean isPlayerOp(String username);

    int getPlayerPermissionLevel(String username);

    boolean setOp(String username, boolean op);

    boolean setPermissionLevel(String username, int level);

    /** Executes a command as the server console (permission level 4). */
    int executeCommand(String command);
}
