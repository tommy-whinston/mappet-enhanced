package mchorse.mappet.commands.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.commands.CommandMappet;
import mchorse.mappet.commands.MappetCommandBase;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketClientScriptExec;
import mchorse.mclib.commands.SubCommandBase;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;

public class CommandScriptClientExec extends MappetCommandBase
{
    private final String syntaxCommand;

    public CommandScriptClientExec()
    {
        this("script_client");
    }

    public CommandScriptClientExec(String syntaxCommand)
    {
        this.syntaxCommand = syntaxCommand;
    }

    @Override
    public String getName()
    {
        return "exec";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.script_client.exec";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}" + this.syntaxCommand + " exec{r} {7}<target> <id> [function] [data]{r}";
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
        String id = args[1];
        String function = args.length > 2 ? args[2] : "main";
        NbtCompound data = null;

        if (args.length > 3)
        {
            String nbt = String.join(" ", SubCommandBase.dropFirstArguments(args, 3));

            try
            {
                data = StringNbtReader.parse(nbt);
            }
            catch (Exception e)
            {
                throw new CommandException("script.empty", id, "Invalid NBT: " + e.getMessage());
            }
        }

        for (ServerPlayerEntity target : targets)
        {
            Dispatcher.sendTo(new PacketClientScriptExec(id, function, data), target);
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ServerCommandSource sender, String[] args)
    {
        if (args.length == 1)
        {
            return getListOfStringsMatchingLastWord(args, CommandMappet.listOfPlayers(server));
        }

        if (args.length == 2 && Mappet.clientScripts != null)
        {
            List<String> ids = new ArrayList<String>();

            for (String id : Mappet.clientScripts.getKeys())
            {
                if (!id.endsWith("/"))
                {
                    ids.add(id);
                }
            }

            return getListOfStringsMatchingLastWord(args, ids);
        }

        return super.getTabCompletions(server, sender, args);
    }
}
