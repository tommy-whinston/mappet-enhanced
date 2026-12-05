package mchorse.mappet.commands.data;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.data.Data;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

public class CommandDataSave extends CommandDataBase
{
    @Override
    public String getName()
    {
        return "save";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.data.save";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}data save{r} {7}<id>{r}";
    }

    @Override
    public void executeCommand(MinecraftServer server, ServerCommandSource sender, String[] args) throws CommandException
    {
        String id = args[0];
        Data data = new Data();
        ServerPlayerEntity player = getCommandSenderAsPlayer(sender);

        data.save(player);

        if (Mappet.data.save(id, data))
        {
            this.getL10n().success(sender, "data.saved", id);
        }
    }
}