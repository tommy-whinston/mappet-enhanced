package mchorse.mappet.api.expressions.functions.entity;

import mchorse.mappet.Mappet;
import mchorse.mappet.compat.CommandBase;
import mchorse.mclib.math.IValue;
import mchorse.mclib.math.functions.SNFunction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Returns the permission level (0-4) of a player matched by a selector:
 * {@code player_permission("@p")}.
 */
public class PlayerPermission extends SNFunction
{
    public PlayerPermission(IValue[] values, String name) throws Exception
    {
        super(values, name);
    }

    @Override
    public int getRequiredArguments()
    {
        return 1;
    }

    @Override
    public double doubleValue()
    {
        try
        {
            String target = this.getArg(0).stringValue();
            MinecraftServer server = Mappet.expressions.getServer();
            ServerPlayerEntity player = CommandBase.getPlayer(server, server, target);

            if (player != null)
            {
                ServerCommandSource source = player.getCommandSource();

                for (int level = 4; level >= 0; level--)
                {
                    if (source.hasPermissionLevel(level))
                    {
                        return level;
                    }
                }
            }
        }
        catch (Exception ignored)
        {
        }

        return 0;
    }
}
