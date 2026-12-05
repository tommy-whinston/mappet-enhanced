package mchorse.mappet.commands;

import mchorse.mappet.Mappet;
import mchorse.mclib.commands.SubCommandBase;
import mchorse.mclib.commands.utils.L10n;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

public abstract class MappetSubCommandBase extends SubCommandBase
{
    public static Entity getEntity(MinecraftServer server, ServerCommandSource source, String selector) throws CommandException
    {
        return MappetCommandBase.getEntity(server, source, selector);
    }

    public static <T extends Entity> T getEntity(MinecraftServer server, ServerCommandSource source, String selector, Class<T> type) throws CommandException
    {
        return MappetCommandBase.getEntity(server, source, selector, type);
    }

    public static ServerPlayerEntity getPlayer(MinecraftServer server, ServerCommandSource source, String selector) throws CommandException
    {
        return MappetCommandBase.getPlayer(server, source, selector);
    }
    @Override
    public L10n getL10n()
    {
        return Mappet.l10n;
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mp {8}" + this.getName() + "{r} {7}...{r}";
    }
}
