package mchorse.mappet.commands.factions;

import mchorse.mappet.api.factions.Faction;
import mchorse.mappet.api.states.States;
import mchorse.mappet.compat.CommandBase;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.MinecraftServer;

public class CommandFactionSet extends CommandFactionBase
{
    @Override
    public String getName()
    {
        return "set";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.faction.set";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}faction set{r} {7}<target> <id> <expression>{r}";
    }

    @Override
    public void executeCommand(MinecraftServer server, ServerCommandSource sender, String[] args) throws CommandException
    {
        String id = args[1];
        Faction faction = this.getFaction(id);
        States states = CommandFaction.getStates(server, sender, args[0]);
        int value = CommandBase.parseInt(args[2]);

        states.setFactionScore(id, value);

        this.getL10n().info(sender, "factions.set", id, states.getFactionScore(id));
    }
}