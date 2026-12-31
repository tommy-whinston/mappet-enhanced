package mchorse.mappet.api.expressions.functions.inventory;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.compat.CommandBase;
import mchorse.mclib.math.IValue;
import mchorse.mclib.math.functions.SNFunction;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;

/**
 * inv_count(id[, target]) - returns total count of given item in player's inventory.
 */
public class InventoryCount extends SNFunction
{
    public InventoryCount(IValue[] values, String name) throws Exception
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
        String id = this.getArg(0).stringValue();
        String target = this.args.length > 1 ? this.getArg(1).stringValue() : null;
        List<ServerPlayerEntity> players = null;

        try
        {
            if (target != null)
            {
                MinecraftServer server = Mappet.expressions.getServer();

                players = CommandBase.getPlayers(server, server, target);
            }
        }
        catch (Exception e)
        {}

        if (players == null)
        {
            DataContext context = Mappet.expressions.context;

            if (context != null)
            {
                if (context.subject instanceof ServerPlayerEntity)
                {
                    players = java.util.Collections.singletonList((ServerPlayerEntity) context.subject);
                }
                else if (context.getPlayer() instanceof ServerPlayerEntity)
                {
                    players = java.util.Collections.singletonList((ServerPlayerEntity) context.getPlayer());
                }
            }
        }

        if (players == null)
        {
            return 0;
        }

        int count = 0;

        for (ServerPlayerEntity player : players)
        {
            count += countItems(id, player);
        }

        return count;
    }

    private static int countItems(String id, PlayerEntity player)
    {
        int count = 0;

        for (int i = 0; i < player.getInventory().size(); i++)
        {
            ItemStack stack = player.getInventory().getStack(i);

            if (!stack.isEmpty() && InventoryHas.compareItemById(id, stack))
            {
                count += stack.getCount();
            }
        }

        return count;
    }
}
