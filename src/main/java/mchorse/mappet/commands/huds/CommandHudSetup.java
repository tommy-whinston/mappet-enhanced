package mchorse.mappet.commands.huds;

import mchorse.mappet.capabilities.character.Character;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

public class CommandHudSetup extends CommandHudBase
{
    @Override
    public String getName()
    {
        return "setup";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.hud.setup";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}hud setup{r} {7}<target> <id>{r}";
    }
    public boolean isUsernameIndex(String[] args, int index)
    {
        return index == 0;
    }

    @Override
    public void executeCommand(MinecraftServer server, ServerCommandSource sender, String[] args) throws CommandException
    {
        ServerPlayerEntity player = getPlayer(server, sender, args[0]);
        Character.get(player).setupHUD(args[1], true);
    }
}