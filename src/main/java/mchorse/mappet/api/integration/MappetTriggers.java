package mchorse.mappet.api.integration;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Helper methods for firing Mappet global triggers from other mods.
 */
public final class MappetTriggers
{
    private MappetTriggers()
    {}

    public static Trigger getServerTrigger(String key)
    {
        if (key == null || Mappet.settings == null)
        {
            return null;
        }

        return Mappet.settings.registered.get(key);
    }

    /**
     * Fires a registered server trigger with the given context.
     *
     * <p>If the script canceled the event via {@code c.cancel("reason")}, the
     * reason string is available afterwards through
     * {@link DataContext#getCancelReason()} on the same context.</p>
     *
     * @return whether the context was canceled by the trigger (for cancelable
     *         events the caller should cancel its own event in that case).
     */
    public static boolean fireServer(String key, DataContext context)
    {
        Trigger trigger = getServerTrigger(key);

        if (trigger == null || trigger.isEmpty() || context == null)
        {
            return false;
        }

        trigger.trigger(context);

        return context.isCanceled();
    }

    public static boolean fireServer(String key, ServerPlayerEntity player)
    {
        return player != null && fireServer(key, new DataContext(player));
    }

    public static boolean fireServer(String key, MinecraftServer server)
    {
        return server != null && fireServer(key, new DataContext(server));
    }
}
