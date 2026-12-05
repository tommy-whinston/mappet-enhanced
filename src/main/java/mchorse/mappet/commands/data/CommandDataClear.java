package mchorse.mappet.commands.data;

import mchorse.mappet.Mappet;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.capabilities.character.ICharacter;
import mchorse.mappet.commands.MappetCommandBase;
import mchorse.mappet.network.Dispatcher;
import mchorse.mclib.commands.McCommandBase;
import mchorse.mappet.compat.CommandBase;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.time.Instant;
import java.util.List;

public class CommandDataClear extends MappetCommandBase
{
    public static void clear(ServerPlayerEntity player, boolean inventory)
    {
        ICharacter character = Character.get(player);

        if (character != null)
        {
            character.getStates().clear();
        }

        if (inventory)
        {
            player.getInventory().clear();
        }
    }

    @Override
    public String getName()
    {
        return "clear";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.data.clear";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}data clear{r} {7}[inventory]{r}";
    }

    @Override
    public void executeCommand(MinecraftServer server, ServerCommandSource sender, String[] args) throws CommandException
    {
        boolean inventory = args.length != 0 && CommandBase.parseBoolean(args[0]);

        Mappet.states.clear();
        Mappet.data.updateLastClear(inventory);

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList())
        {
            clear(player, inventory);

            ICharacter character = Character.get(player);

            if (character != null)
            {
                character.updateLastClear(Instant.now());
            }
        }

        this.getL10n().info(sender, inventory ? "data.cleared_inventory" : "data.cleared");
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ServerCommandSource sender, String[] args)
    {
        if (args.length == 1)
        {
            return getListOfStringsMatchingLastWord(args, McCommandBase.BOOLEANS);
        }

        return super.getTabCompletions(server, sender, args);
    }
}
