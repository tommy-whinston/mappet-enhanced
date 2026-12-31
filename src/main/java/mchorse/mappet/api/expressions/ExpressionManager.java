package mchorse.mappet.api.expressions;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.expressions.functions.RandomFunction;
import mchorse.mappet.api.expressions.functions.State;
import mchorse.mappet.api.expressions.functions.StateGet;
import mchorse.mappet.api.expressions.functions.StateHas;
import mchorse.mappet.api.expressions.functions.StateLen;
import mchorse.mappet.api.expressions.functions.StateNum;
import mchorse.mappet.api.expressions.functions.StateStr;
import mchorse.mappet.api.expressions.functions.entity.EntityFunction;
import mchorse.mappet.api.expressions.functions.entity.PlayerIsAlive;
import mchorse.mappet.api.expressions.functions.factions.FactionFriendly;
import mchorse.mappet.api.expressions.functions.factions.FactionHas;
import mchorse.mappet.api.expressions.functions.factions.FactionHostile;
import mchorse.mappet.api.expressions.functions.factions.FactionNeutral;
import mchorse.mappet.api.expressions.functions.factions.FactionScore;
import mchorse.mappet.api.expressions.functions.inventory.InventoryArmor;
import mchorse.mappet.api.expressions.functions.inventory.InventoryCount;
import mchorse.mappet.api.expressions.functions.inventory.InventoryHas;
import mchorse.mappet.api.expressions.functions.inventory.InventoryHolds;
import mchorse.mappet.api.expressions.functions.world.WorldIsDay;
import mchorse.mappet.api.expressions.functions.world.WorldIsNight;
import mchorse.mappet.api.expressions.functions.world.WorldTime;
import mchorse.mappet.api.expressions.functions.world.WorldTotalTime;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mclib.math.Constant;
import mchorse.mclib.math.IValue;
import mchorse.mclib.math.MathBuilder;
import mchorse.mclib.math.Variable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

import java.util.Map;

public class ExpressionManager
{
    /** Invalid expressions are reported once instead of flooding the server log every tick. */
    private final java.util.Set<String> reportedInvalidExpressions = java.util.concurrent.ConcurrentHashMap.newKeySet();
    public static IValue ONE = new Constant(1);
    public static IValue ZERO = new Constant(0);

    public MathBuilder builder;
    public DataContext context;

    public ExpressionManager()
    {
        this.builder = new MathBuilder().lenient();

        /* Functions */

        this.builder.functions.put("faction_friendly", FactionFriendly.class);
        this.builder.functions.put("faction_neutral", FactionNeutral.class);
        this.builder.functions.put("faction_hostile", FactionHostile.class);
        this.builder.functions.put("faction_has", FactionHas.class);
        this.builder.functions.put("faction_score", FactionScore.class);

        this.builder.functions.put("state", State.class);
        this.builder.functions.put("state_has", StateHas.class);
        this.builder.functions.put("state_len", StateLen.class);
        this.builder.functions.put("state_num", StateNum.class);
        this.builder.functions.put("state_str", StateStr.class);
        this.builder.functions.put("state_get", StateGet.class);
        this.builder.functions.put("random", RandomFunction.class);

        this.builder.functions.put("inv_has", InventoryHas.class);
        this.builder.functions.put("inv_holds", InventoryHolds.class);
        this.builder.functions.put("inv_armor", InventoryArmor.class);
        this.builder.functions.put("inv_count", InventoryCount.class);

        this.builder.functions.put("entity", EntityFunction.class);
        this.builder.functions.put("player_is_alive", PlayerIsAlive.class);
        this.builder.functions.put("player_permission", mchorse.mappet.api.expressions.functions.entity.PlayerPermission.class);

        this.builder.functions.put("world_time", WorldTime.class);
        this.builder.functions.put("world_total_time", WorldTotalTime.class);
        this.builder.functions.put("world_is_day", WorldIsDay.class);
        this.builder.functions.put("world_is_night", WorldIsNight.class);
    }

    private void reset()
    {
        for (Map.Entry<String, Variable> entry : this.builder.variables.entrySet())
        {
            String key = entry.getKey();
            Variable variable = entry.getValue();

            if (key.equals("PI") || key.equals("E"))
            {
                continue;
            }

            if (variable.isNumber())
            {
                variable.set(0);
            }
            else
            {
                variable.set("");
            }
        }

        this.context = null;
    }

    public ExpressionManager set(World world)
    {
        return this.set(new DataContext(world));
    }

    public ExpressionManager set(LivingEntity subject)
    {
        return this.set(new DataContext(subject));
    }

    public ExpressionManager set(DataContext context)
    {
        this.reset();

        this.context = context;

        for (Map.Entry<String, Object> entry : context.getValues().entrySet())
        {
            String key = entry.getKey();
            Variable variable = this.builder.variables.get(key);

            if (variable == null)
            {
                variable = new Variable(key, 0);
                this.builder.register(variable);
            }

            if (entry.getValue() instanceof Number)
            {
                variable.set(((Number) entry.getValue()).doubleValue());
            }
            else if (entry.getValue() instanceof String)
            {
                variable.set((String) entry.getValue());
            }
        }

        return this;
    }

    public IValue parse(String expression)
    {
        return this.parse(expression, ZERO);
    }

    public IValue parse(String expression, IValue defaultValue)
    {
        if (expression == null || expression.trim().isEmpty())
        {
            return defaultValue;
        }

        try
        {
            IValue value = this.builder.parse(expression);
            this.reportedInvalidExpressions.remove(expression);

            return value;
        }
        catch (Exception e)
        {
            if (this.reportedInvalidExpressions.add(expression))
            {
                Mappet.LOGGER.warn("Invalid Mappet expression '{}': {}", expression, e.getMessage());
            }
        }

        return defaultValue;
    }

    /* External API */

    public World getWorld()
    {
        return this.context.world;
    }

    public MinecraftServer getServer()
    {
        return this.context.getSender().getServer();
    }
}
