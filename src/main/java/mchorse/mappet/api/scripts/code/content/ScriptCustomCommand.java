package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.misc.commands.CustomCommand;
import mchorse.mappet.api.misc.commands.CustomCommandArgument;
import mchorse.mappet.api.scripts.code.conditions.ScriptChecker;
import mchorse.mappet.api.scripts.code.triggers.ScriptTrigger;
import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.mappet.api.scripts.user.content.IScriptCommandArgument;
import mchorse.mappet.api.scripts.user.content.IScriptCustomCommand;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.api.triggers.Trigger;

import java.util.ArrayList;
import java.util.List;

/**
 * Script wrapper around one custom server command.
 */
public class ScriptCustomCommand implements IScriptCustomCommand
{
    private final CustomCommand command;

    public ScriptCustomCommand(CustomCommand command)
    {
        this.command = command;
    }

    public CustomCommand getCommand()
    {
        return this.command;
    }

    @Override
    public String getName()
    {
        return this.command.name == null ? "" : this.command.name;
    }

    @Override
    public void setName(String name)
    {
        this.command.name = CustomCommand.normalizeLabel(name);
    }

    @Override
    public String getAliases()
    {
        return this.command.aliases == null ? "" : this.command.aliases;
    }

    @Override
    public void setAliases(String aliases)
    {
        this.command.aliases = aliases == null ? "" : aliases;
    }

    @Override
    public List<String> getLabels()
    {
        return this.command.getLabels();
    }

    @Override
    public String getUsage()
    {
        return this.command.getUsage();
    }

    @Override
    public IScriptChecker getEnabled()
    {
        return new ScriptChecker(this.command.enabled);
    }

    @Override
    public void setEnabled(IScriptChecker checker)
    {
        if (checker == null)
        {
            this.command.enabled = new Checker(true);
            return;
        }

        if (checker instanceof ScriptChecker scriptChecker)
        {
            this.command.enabled = scriptChecker.getChecker();
            return;
        }

        Checker converted = new Checker(false);

        converted.mode = "EXPRESSION".equalsIgnoreCase(checker.getMode())
            ? Checker.Mode.EXPRESSION : Checker.Mode.CONDITION;
        converted.expression = checker.getExpression() == null ? "" : checker.getExpression();
        converted.condition = checker.getCondition() == null ? converted.condition : checker.getCondition();
        converted.resetExpressionCache();
        this.command.enabled = converted;
    }

    @Override
    public IScriptTrigger getTrigger()
    {
        return new ScriptTrigger(this.command.trigger);
    }

    @Override
    public void setTrigger(IScriptTrigger trigger)
    {
        Trigger value = trigger == null ? null : trigger.getTrigger();

        this.command.trigger = value == null ? new Trigger() : value;
    }

    @Override
    public List<IScriptCommandArgument> getArguments()
    {
        List<IScriptCommandArgument> result = new ArrayList<IScriptCommandArgument>();

        for (CustomCommandArgument argument : this.command.arguments)
        {
            result.add(new ScriptCommandArgument(argument));
        }

        return result;
    }

    @Override
    public IScriptCommandArgument addArgument(String name, String type)
    {
        CustomCommandArgument argument = new CustomCommandArgument();

        argument.name = name == null ? "" : name;
        argument.type = CustomCommandArgument.normalizeType(type);
        this.command.arguments.add(argument);

        return new ScriptCommandArgument(argument);
    }

    @Override
    public void clearArguments()
    {
        this.command.arguments.clear();
    }

    @Override
    public int getPermissionLevel()
    {
        return Math.max(0, Math.min(4, this.command.permissionLevel));
    }

    @Override
    public void setPermissionLevel(int level)
    {
        this.command.permissionLevel = Math.max(0, Math.min(4, level));
    }

    @Override
    public int getCooldown()
    {
        return Math.max(0, this.command.cooldown);
    }

    @Override
    public void setCooldown(int ticks)
    {
        this.command.cooldown = Math.max(0, ticks);
    }

    @Override
    public boolean save()
    {
        ScriptCommandManager.applyAll();

        return true;
    }
}
