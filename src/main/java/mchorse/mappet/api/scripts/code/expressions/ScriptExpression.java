package mchorse.mappet.api.scripts.code.expressions;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.expressions.ExpressionManager;
import mchorse.mappet.api.scripts.code.ScriptEvent;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.expressions.IScriptExpression;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mclib.math.IValue;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;

import java.util.Map;

public class ScriptExpression implements IScriptExpression
{
    private final String expression;
    private IValue compiled;

    public ScriptExpression(String expression)
    {
        this.expression = expression == null ? "" : expression;
    }

    public ScriptExpression(IValue value)
    {
        this.compiled = value;
        this.expression = value == null ? "" : value.toString();
    }

    public String getExpression()
    {
        return this.expression;
    }

    private IValue compile()
    {
        if (Mappet.expressions == null)
        {
            return ExpressionManager.ZERO;
        }

        if (this.compiled == null)
        {
            this.compiled = Mappet.expressions.parse(this.expression, ExpressionManager.ZERO);
        }

        return this.compiled;
    }

    private void applyContext(IScriptEvent event)
    {
        if (Mappet.expressions == null)
        {
            return;
        }

        DataContext context = null;

        if (event instanceof ScriptEvent)
        {
            context = ((ScriptEvent) event).getDataContext();
        }

        if (context == null && event != null)
        {
            IScriptEntity subject = event.getSubject();
            IScriptEntity object = event.getObject();
            Entity subjectEntity = subject == null ? null : subject.getMinecraftEntity();
            Entity objectEntity = object == null ? null : object.getMinecraftEntity();

            if (subjectEntity != null)
            {
                context = objectEntity != null ? new DataContext(subjectEntity, objectEntity) : new DataContext(subjectEntity);
            }
            else if (objectEntity != null)
            {
                context = new DataContext(objectEntity);
            }
            else
            {
                IScriptWorld world = event.getWorld();

                if (world != null && world.getMinecraftWorld() != null)
                {
                    context = new DataContext(world.getMinecraftWorld());
                }
            }

            if (context != null)
            {
                try
                {
                    for (Map.Entry<String, Object> entry : event.getValues().entrySet())
                    {
                        context.getValues().put(entry.getKey(), entry.getValue());
                    }
                }
                catch (Exception ignored)
                {}
            }
        }

        if (context == null)
        {
            if (Mappet.expressions.context == null)
            {
                context = this.defaultContext();
            }
            else
            {
                return;
            }
        }

        Mappet.expressions.set(context);
    }

    private DataContext defaultContext()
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

    @Override
    public double asNumber()
    {
        if (Mappet.expressions == null)
        {
            return 0;
        }

        if (Mappet.expressions.context == null)
        {
            Mappet.expressions.set(this.defaultContext());
        }

        return this.compile().doubleValue();
    }

    @Override
    public boolean asBoolean()
    {
        if (Mappet.expressions == null)
        {
            return false;
        }

        if (Mappet.expressions.context == null)
        {
            Mappet.expressions.set(this.defaultContext());
        }

        return this.compile().booleanValue();
    }

    @Override
    public String asString()
    {
        if (Mappet.expressions == null)
        {
            return "";
        }

        if (Mappet.expressions.context == null)
        {
            Mappet.expressions.set(this.defaultContext());
        }

        IValue value = this.compile();

        if (value.isNumber())
        {
            double number = value.doubleValue();

            if (number == Math.rint(number) && !Double.isInfinite(number))
            {
                return String.valueOf((long) number);
            }

            return String.valueOf(number);
        }

        return value.stringValue();
    }

    @Override
    public Object eval(IScriptEvent event)
    {
        if (Mappet.expressions == null)
        {
            return null;
        }

        this.applyContext(event);

        IValue value = this.compile();

        if (value.isNumber())
        {
            return value.doubleValue();
        }

        return value.stringValue();
    }
}
