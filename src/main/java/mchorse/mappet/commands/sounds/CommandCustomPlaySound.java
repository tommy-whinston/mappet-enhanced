package mchorse.mappet.commands.sounds;

import mchorse.mappet.client.SoundPack;
import mchorse.mappet.commands.MappetSubCommandBase;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import java.util.ArrayList;
import java.util.List;

public class CommandCustomPlaySound extends MappetSubCommandBase
{
    @Override public String getName() { return "playsound"; }
    @Override public String getUsage(ServerCommandSource sender) { return "mappet.commands.mp.playsound"; }
    @Override public int getRequiredArgs() { return 3; }

    @Override
    public void executeCommand(MinecraftServer server, ServerCommandSource sender, String[] args) throws CommandException
    {
        server.getCommandManager().executeWithPrefix(sender, "playsound " + String.join(" ", args));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ServerCommandSource sender, String[] args)
    {
        return args.length == 1 ? new ArrayList<>(SoundPack.getCustomSoundEvents()) : java.util.Collections.emptyList();
    }
}
