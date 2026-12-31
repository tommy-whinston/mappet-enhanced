package mchorse.mappet.api.conditions.blocks;

import com.google.gson.Gson;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.utils.DataContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class StateConditionBlock extends PropertyConditionBlock
{
    private static final Gson GSON = new Gson();

    public StateConditionBlock()
    {}

    @Override
    public boolean evaluateBlock(DataContext context)
    {
        States states = this.target.getStates(context);

        if (states == null)
        {
            return false;
        }

        Object raw = states.values.get(this.id);

        if (this.comparison.comparison.isString)
        {
            return this.compareString(this.valueToString(raw));
        }

        if (raw instanceof Number)
        {
            return this.compare(((Number) raw).doubleValue());
        }
        else if (raw instanceof Boolean)
        {
            return this.compare(((Boolean) raw) ? 1 : 0);
        }

        return this.compare(0);
    }

    private String valueToString(Object value)
    {
        if (value instanceof String)
        {
            return (String) value;
        }
        else if (value == null)
        {
            return "0.0";
        }
        else if (value instanceof List || value instanceof Map)
        {
            return GSON.toJson(value);
        }

        return String.valueOf(value);
    }

    private static DataContext defaultContext()
    {
        if (Mappet.server != null)
        {
            DataContext context = new DataContext(Mappet.server);

            if (context.world == null)
            {
                context.world = Mappet.server.getOverworld();
            }

            return context;
        }

        return new DataContext((MinecraftServer) null);
    }

    public boolean isArray(String id)
    {
        return this.isArray(defaultContext(), id);
    }

    public boolean isArray(DataContext context, String id)
    {
        States states = this.target.getStates(context);

        return states != null && states.isArray(id);
    }

    public boolean isObject(String id)
    {
        return this.isObject(defaultContext(), id);
    }

    public boolean isObject(DataContext context, String id)
    {
        States states = this.target.getStates(context);

        return states != null && states.isObject(id);
    }

    public boolean contains(String id, Object value)
    {
        return this.contains(defaultContext(), id, value);
    }

    public boolean contains(DataContext context, String id, Object value)
    {
        States states = this.target.getStates(context);

        if (states == null)
        {
            return false;
        }

        if (states.isArray(id))
        {
            for (Object item : states.getArray(id))
            {
                if (valuesEqual(item, value))
                {
                    return true;
                }
            }

            return false;
        }

        if (states.isObject(id))
        {
            Map<String, Object> object = states.getObject(id);

            for (Object item : object.values())
            {
                if (valuesEqual(item, value))
                {
                    return true;
                }
            }
        }

        return false;
    }

    public int size(String id)
    {
        return this.size(defaultContext(), id);
    }

    public int size(DataContext context, String id)
    {
        States states = this.target.getStates(context);

        if (states == null)
        {
            return 0;
        }

        if (states.isArray(id))
        {
            return states.getArray(id).size();
        }
        else if (states.isObject(id))
        {
            return states.getObject(id).size();
        }
        else if (states.isString(id))
        {
            return states.getString(id).length();
        }

        return 0;
    }

    private static boolean valuesEqual(Object a, Object b)
    {
        if (a == b)
        {
            return true;
        }

        if (a == null || b == null)
        {
            return false;
        }

        if (a instanceof Number && b instanceof Number)
        {
            return Double.compare(((Number) a).doubleValue(), ((Number) b).doubleValue()) == 0;
        }

        return Objects.equals(a, b);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public String stringify()
    {
        return this.comparison.stringify(this.id);
    }
}
