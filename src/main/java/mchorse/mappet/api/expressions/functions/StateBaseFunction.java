package mchorse.mappet.api.expressions.functions;

import com.google.gson.Gson;
import mchorse.mappet.api.states.States;
import mchorse.mclib.math.IValue;
import mchorse.mclib.math.functions.Function;

import java.util.List;
import java.util.Map;

/**
 * Base class for expression functions that read values from states.
 */
public abstract class StateBaseFunction extends Function
{
    protected static final Gson GSON = new Gson();

    public StateBaseFunction(IValue[] values, String name) throws Exception
    {
        super(values, name);
    }

    protected String getId()
    {
        return this.getArg(0).stringValue();
    }

    protected States getStates(int targetIndex)
    {
        String target = this.args.length > targetIndex ? this.getArg(targetIndex).stringValue() : "~";

        return State.getState(target);
    }

    public abstract Object getValue();

    protected static String formatNumber(double value)
    {
        if (value == Math.rint(value) && !Double.isInfinite(value))
        {
            return String.valueOf((long) value);
        }

        return String.valueOf(value);
    }

    @Override
    public IValue get()
    {
        Object value = this.getValue();

        if (value instanceof Number)
        {
            this.result.set(((Number) value).doubleValue());
        }
        else
        {
            String string = this.stringValue();

            if (string.isEmpty())
            {
                this.result.set(0);
            }
            else
            {
                this.result.set(string);
            }
        }

        return this.result;
    }

    @Override
    public boolean isNumber()
    {
        return this.getValue() instanceof Number;
    }

    @Override
    public double doubleValue()
    {
        Object value = this.getValue();

        if (value instanceof Number)
        {
            return ((Number) value).doubleValue();
        }
        else if (value instanceof Boolean)
        {
            return ((Boolean) value) ? 1 : 0;
        }

        return 0;
    }

    @Override
    public boolean booleanValue()
    {
        Object value = this.getValue();

        if (value == null)
        {
            return false;
        }
        else if (value instanceof Boolean)
        {
            return (Boolean) value;
        }
        else if (value instanceof Number)
        {
            return ((Number) value).doubleValue() != 0;
        }
        else if (value instanceof String)
        {
            return !((String) value).isEmpty();
        }

        return true;
    }

    @Override
    public String stringValue()
    {
        Object value = this.getValue();

        if (value == null)
        {
            return "";
        }
        else if (value instanceof String)
        {
            return (String) value;
        }
        else if (value instanceof Number)
        {
            return formatNumber(((Number) value).doubleValue());
        }
        else if (value instanceof Boolean)
        {
            return String.valueOf(value);
        }
        else if (value instanceof List || value instanceof Map)
        {
            return GSON.toJson(value);
        }

        return String.valueOf(value);
    }
}
