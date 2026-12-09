package mchorse.mappet.commands.scripts;

import mchorse.mappet.commands.MappetCommandBase;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketClientScriptExec;
import mchorse.mclib.commands.SubCommandBase;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;

public class CommandScriptClientEval extends MappetCommandBase
{
    private final String syntaxCommand;

    public CommandScriptClientEval()
    {
        this("script_client");
    }

    public CommandScriptClientEval(String syntaxCommand)
    {
        this.syntaxCommand = syntaxCommand;
    }

    @Override
    public String getName()
    {
        return "eval";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.script_client.eval";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}" + this.syntaxCommand + " eval{r} {7}<target> <code...>{r}";
    }

    @Override
    public int getRequiredArgs()
    {
        return 2;
    }

    @Override
    public void executeCommand(MinecraftServer server, ServerCommandSource sender, String[] args) throws CommandException
    {
        List<ServerPlayerEntity> targets = getPlayers(server, sender, args[0]);
        String code = String.join(" ", SubCommandBase.dropFirstArguments(args, 1));

        for (ServerPlayerEntity target : targets)
        {
            Dispatcher.sendTo(new PacketClientScriptExec(code), target);
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ServerCommandSource sender, String[] args)
    {
        if (args.length == 1)
        {
            return getListOfStringsMatchingLastWord(args, mchorse.mappet.commands.CommandMappet.listOfPlayers(server));
        }

        return super.getTabCompletions(server, sender, args);
    }
}
