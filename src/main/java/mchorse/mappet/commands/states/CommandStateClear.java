package mchorse.mappet.commands.states;

import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.MinecraftServer;

public class CommandStateClear extends CommandStateBase
{
    @Override
    public String getName()
    {
        return "clear";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.state.clear";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}state clear{r} {7}<target> [id]{r}";
    }

    @Override
    public int getRequiredArgs()
    {
        return 1;
    }

    @Override
    public void executeCommand(MinecraftServer server, ServerCommandSource sender, String[] args) throws CommandException
    {
        if (args.length > 1)
        {
            String id = args[1];

            CommandState.getStates(server, sender, args[0]).resetMasked(id);
            this.getL10n().info(sender, "states.clear", id);
        }
        else
        {
            CommandState.getStates(server, sender, args[0]).clear();
            this.getL10n().info(sender, "states.clear_all", args[0]);
        }
    }
}