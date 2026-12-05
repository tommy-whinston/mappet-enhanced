package mchorse.mappet.commands.huds;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.huds.HUDScene;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.commands.MappetCommandBase;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.List;

public abstract class CommandHudBase extends MappetCommandBase
{
    protected HUDScene getHud(String id) throws CommandException
    {
        HUDScene scene = Mappet.huds.load(id);

        if (scene == null)
        {
            throw new CommandException("hud.missing", id);
        }

        return scene;
    }

    @Override
    public int getRequiredArgs()
    {
        return 2;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ServerCommandSource sender, String[] args)
    {
        if (args.length == 1)
        {
            return getListOfStringsMatchingLastWord(args, server.getPlayerManager().getPlayerNames());
        }
        else if (args.length == 2)
        {
            if (this instanceof CommandHudSetup)
            {
                return getListOfStringsMatchingLastWord(args, Mappet.huds.getKeys());
            }
            else
            {
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(args[0]);
                if (player != null)
                {
                    Character character = Character.get(player);
                    if (character != null)
                    {
                        return getListOfStringsMatchingLastWord(args, character.getDisplayedHUDs().keySet());
                    }
                }
            }
        }

        return super.getTabCompletions(server, sender, args);
    }
}