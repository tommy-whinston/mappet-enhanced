package mchorse.mappet.commands.states;

import mchorse.mappet.api.states.States;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.text.Text;

public class CommandStatePrint extends CommandStateBase
{
    @Override
    public String getName()
    {
        return "print";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.state.print";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}state print{r} {7}<target>{r}";
    }
    public boolean isUsernameIndex(String[] args, int index)
    {
        return false;
    }

    @Override
    public int getRequiredArgs()
    {
        return 1;
    }

    @Override
    public void executeCommand(MinecraftServer server, ServerCommandSource sender, String[] args) throws CommandException
    {
        States states = CommandState.getStates(server, sender, args[0]);
        net.minecraft.text.MutableText component = this.getL10n().info("states.print", args[0]).copy();
        int i = 0;

        for (String key : states.values.keySet())
        {
            Object value = states.values.get(key);

            component.append(Text.literal(key + " " + (value instanceof String ? "(s)" : "(n)") + " §7=§r " + value + "\n"));

            i++;
        }

        if (i > 0)
        {
            sender.sendMessage(component);
        }
    }
}
