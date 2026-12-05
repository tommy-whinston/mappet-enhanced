package mchorse.mappet.commands.data;

import mchorse.mappet.api.data.Data;
import mchorse.mclib.commands.McCommandBase;
import mchorse.mappet.compat.CommandBase;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.List;
import java.util.stream.Collectors;

public class CommandDataLoad extends CommandDataBase
{
    @Override
    public String getName()
    {
        return "load";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.data.load";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}data load{r} {7}<id> [global] [player]{r}";
    }

    @Override
    public void executeCommand(MinecraftServer server, ServerCommandSource sender, String[] args) throws CommandException
    {
        boolean global = args.length <= 1 || CommandBase.parseBoolean(args[1]);

        String id = args[0];
        Data data = this.getData(id);
        PlayerEntity player = args.length > 2 ? getPlayer(server, sender, args[2]) : getCommandSenderAsPlayer(sender);

        data.apply(player, global);

        this.getL10n().success(sender, "data.loaded", id);
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ServerCommandSource sender, String[] args)
    {
        if (args.length == 2)
        {
            return getListOfStringsMatchingLastWord(args, McCommandBase.BOOLEANS);
        }

        if (args.length == 3)
        {
            List<String> list = server.getPlayerManager().getPlayerList().stream().map(player -> player.getName().getString()).collect(Collectors.toList());

            return getListOfStringsMatchingLastWord(args, list);
        }

        return super.getTabCompletions(server, sender, args);
    }
}