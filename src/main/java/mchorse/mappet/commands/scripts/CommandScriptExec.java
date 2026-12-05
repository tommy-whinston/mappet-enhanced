package mchorse.mappet.commands.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.commands.CommandMappet;
import mchorse.mclib.commands.SubCommandBase;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import javax.script.ScriptException;
import java.util.List;

public class CommandScriptExec extends CommandScriptBase
{
    private final String command;

    public CommandScriptExec()
    {
        this("script");
    }

    public CommandScriptExec(String command)
    {
        this.command = command;
    }

    @Override
    public String getName()
    {
        return "exec";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.script.exec";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}" + this.command + " exec{r} {7}<target> <id> [function] [data]{r}";
    }
    public boolean isUsernameIndex(String[] args, int index)
    {
        return index == 0;
    }

    @Override
    public void executeCommand(MinecraftServer server, ServerCommandSource sender, String[] args) throws CommandException
    {
        DataContext context = CommandMappet.createContext(server, sender, args[0]);
        String function = args.length > 2 ? args[2] : "main";

        if (args.length > 3)
        {
            context.parse(String.join(" ", SubCommandBase.dropFirstArguments(args, 3)));
        }

        try
        {
            Mappet.scripts.execute(args[1], function, context);
        }
        catch (ScriptException e)
        {
            String fileName = e.getFileName() == null ? args[1] : e.getFileName();

            e.printStackTrace();
            Mappet.logger.error(e.getMessage());

            throw new CommandException("script.error", fileName, e.getLineNumber(), e.getColumnNumber(), e.getMessage());
        }
        catch (Exception e)
        {
            e.printStackTrace();
            Mappet.logger.error(e.getMessage());

            throw new CommandException("script.empty", args[1], e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ServerCommandSource sender, String[] args)
    {
        if (args.length == 1)
        {
            return getListOfStringsMatchingLastWord(args, CommandMappet.listOfPlayersAndServer(server));
        }

        return super.getTabCompletions(server, sender, args);
    }
}