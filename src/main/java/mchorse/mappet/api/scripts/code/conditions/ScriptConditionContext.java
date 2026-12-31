package mchorse.mappet.api.scripts.code.conditions;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.ScriptEvent;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;

import java.util.Map;

/** Helpers to turn script events into Mappet data contexts for condition/checker evaluation. */
final class ScriptConditionContext
{
    private ScriptConditionContext()
    {}

    static DataContext defaultContext()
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

    static DataContext fromEvent(IScriptEvent event)
    {
        if (event instanceof ScriptEvent)
        {
            DataContext context = ((ScriptEvent) event).getDataContext();

            if (context != null)
            {
                return context;
            }
        }

        DataContext context = null;

        if (event != null)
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

        return context == null ? defaultContext() : context;
    }
}
