package mchorse.mappet.commands.scripts;

import mchorse.mappet.Mappet;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

import javax.script.ScriptException;

public class CommandScriptEval extends CommandScriptBase
{
    private final String command;

    public CommandScriptEval()
    {
        this("script");
    }

    public CommandScriptEval(String command)
    {
        this.command = command;
    }

    @Override
    public String getName()
    {
        return "eval";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.script.eval";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}" + this.command + " eval{r} {7}<code...>{r}";
    }

    @Override
    public int getRequiredArgs()
    {
        return 1;
    }

    @Override
    public void executeCommand(MinecraftServer server, ServerCommandSource sender, String[] args) throws CommandException
    {
        Object key = sender.getEntity() instanceof ServerPlayerEntity player ? player : server;
        String code = String.join(" ", args);

        try
        {
            Mappet.scripts.executeRepl(key, code);
        }
        catch (ScriptException e)
        {
            throw new CommandException("script.error", args[1], e.getColumnNumber(), e.getLineNumber(), e.getMessage());
        }
        catch (Exception e)
        {
            throw new CommandException("script.empty", args[1], e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
