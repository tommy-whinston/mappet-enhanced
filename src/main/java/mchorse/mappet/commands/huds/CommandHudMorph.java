package mchorse.mappet.commands.huds;

import mchorse.mappet.capabilities.character.Character;
import mchorse.mclib.commands.SubCommandBase;
import mchorse.mappet.compat.CommandBase;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;

public class CommandHudMorph extends CommandHudBase
{
    @Override
    public String getName()
    {
        return "morph";
    }

    @Override
    public String getUsage(ServerCommandSource sender)
    {
        return "mappet.commands.mp.hud.morph";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}hud morph{r} {7}<target> <id> <index> <nbt>{r}";
    }

    @Override
    public int getRequiredArgs()
    {
        return 4;
    }
    public boolean isUsernameIndex(String[] args, int index)
    {
        return index == 0;
    }

    @Override
    public void executeCommand(MinecraftServer server, ServerCommandSource sender, String[] args) throws CommandException
    {
        ServerPlayerEntity player = getPlayer(server, sender, args[0]);
        String scene = args[1];
        int index = CommandBase.parseInt(args[2]);
        NbtCompound tag = null;

        try
        {
            tag = StringNbtReader.parse(String.join(" ", SubCommandBase.dropFirstArguments(args, 3)));
        }
        catch (Exception e)
        {
        }

        Character.get(player).changeHUDMorph(scene, index, tag);
    }
}