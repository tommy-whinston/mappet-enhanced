package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;

import java.util.List;

/**
 * Script wrapper around a user-defined server command configured in the
 * server settings.
 */
public interface IScriptCustomCommand
{
    String getName();

    void setName(String name);

    String getAliases();

    void setAliases(String aliases);

    List<String> getLabels();

    String getUsage();

    IScriptChecker getEnabled();

    void setEnabled(IScriptChecker checker);

    IScriptTrigger getTrigger();

    void setTrigger(IScriptTrigger trigger);

    List<IScriptCommandArgument> getArguments();

    IScriptCommandArgument addArgument(String name, String type);

    void clearArguments();

    int getPermissionLevel();

    void setPermissionLevel(int level);

    int getCooldown();

    void setCooldown(int ticks);

    /** Persists server settings and synchronizes the custom command tree. */
    boolean save();
}
