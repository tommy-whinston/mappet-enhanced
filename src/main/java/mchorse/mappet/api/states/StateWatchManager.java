package mchorse.mappet.api.states;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.capabilities.character.ICharacter;
import mchorse.mappet.compat.events.SubscribeEvent;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.events.StateChangedEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

/**
 * Registry of script subscriptions to state changes. Watches are created from
 * {@code IMappetStates.watch(mask, script, function)} and receive a normal
 * script event with {@code key}, {@code previous} and {@code current} values.
 *
 * <p>The manager registers itself on the Mappet event bus, so no extra hook in
 * {@code EventHandler} is required.</p>
 */
public final class StateWatchManager
{
    private static final Map<Integer, Watch> WATCHES = new ConcurrentHashMap<Integer, Watch>();
    private static final AtomicInteger NEXT_HANDLE = new AtomicInteger(1);
    private static final Listener LISTENER = new Listener();
    private static boolean registered;

    private StateWatchManager()
    {}

    /**
     * Subscribe a script function to state changes matching given mask.
     *
     * @return handle that can be passed to {@link #unwatch(int)}, or -1 on error
     */
    public static int watch(States states, String mask, String script, String function)
    {
        if (states == null || script == null || script.isEmpty())
        {
            return -1;
        }

        String actualMask = mask == null || mask.isEmpty() ? "*" : mask;
        String actualFunction = function == null ? "" : function;
        int handle = NEXT_HANDLE.getAndIncrement();

        ensureRegistered();
        WATCHES.put(handle, new Watch(states, actualMask, compileMask(actualMask), script, actualFunction));

        return handle;
    }

    /** Remove a previously created watch. */
    public static void unwatch(int handle)
    {
        WATCHES.remove(handle);
    }

    /** Remove all watches. */
    public static void clear()
    {
        WATCHES.clear();
    }

    /** Number of active watches. */
    public static int size()
    {
        return WATCHES.size();
    }

    /** Dispatch a state change event to all matching watches. */
    public static void notify(StateChangedEvent event)
    {
        if (event == null || event.states == null || event.key == null || event.states.isClientSide() || WATCHES.isEmpty())
        {
            return;
        }

        if (Mappet.scripts == null || Mappet.server == null)
        {
            return;
        }

        List<Watch> matching = new ArrayList<Watch>();

        for (Watch watch : WATCHES.values())
        {
            if (watch.states == event.states && watch.pattern.matcher(event.key).matches())
            {
                matching.add(watch);
            }
        }

        if (matching.isEmpty())
        {
            return;
        }

        DataContext context = createContext(event);

        context.getValues().put("key", event.key);
        context.getValues().put("previous", event.previous);
        context.getValues().put("current", event.current);

        for (Watch watch : matching)
        {
            if (!WATCHES.containsValue(watch))
            {
                continue;
            }

            try
            {
                Mappet.scripts.execute(watch.script, watch.function, context.copy());
            }
            catch (Exception e)
            {
                Mappet.LOGGER.error("State watch script '{}:{}' failed for key '{}'", watch.script, watch.function, event.key, e);

                if (Mappet.logger != null)
                {
                    Mappet.logger.error("State watch script '" + watch.script + ":" + watch.function + "' failed: " + e.getMessage());
                }
            }
        }
    }

    private static void ensureRegistered()
    {
        if (registered)
        {
            return;
        }

        synchronized (StateWatchManager.class)
        {
            if (!registered)
            {
                Mappet.EVENT_BUS.register(LISTENER);
                registered = true;
            }
        }
    }

    private static DataContext createContext(StateChangedEvent event)
    {
        States states = event.states;

        if (states == Mappet.states)
        {
            return new DataContext(Mappet.server);
        }

        for (PlayerEntity player : Mappet.server.getPlayerManager().getPlayerList())
        {
            ICharacter character = Character.get(player);

            if (character != null && character.getStates() == states)
            {
                return new DataContext(player);
            }
        }

        for (ServerWorld world : Mappet.server.getWorlds())
        {
            for (Entity entity : world.iterateEntities())
            {
                if (entity instanceof EntityNpc)
                {
                    EntityNpc npc = (EntityNpc) entity;

                    if (npc.getStates() == states)
                    {
                        return new DataContext(npc);
                    }
                }
            }
        }

        return new DataContext(Mappet.server);
    }

    private static Pattern compileMask(String mask)
    {
        StringBuilder builder = new StringBuilder("^");
        String[] parts = mask.split("\\*", -1);

        for (int i = 0; i < parts.length; i++)
        {
            if (i > 0)
            {
                builder.append(".*");
            }

            builder.append(Pattern.quote(parts[i]));
        }

        builder.append("$");

        return Pattern.compile(builder.toString());
    }

    private static final class Watch
    {
        private final States states;
        private final String mask;
        private final Pattern pattern;
        private final String script;
        private final String function;

        private Watch(States states, String mask, Pattern pattern, String script, String function)
        {
            this.states = states;
            this.mask = mask;
            this.pattern = pattern;
            this.script = script;
            this.function = function;
        }
    }

    public static final class Listener
    {
        @SubscribeEvent
        public void onStateChanged(StateChangedEvent event)
        {
            StateWatchManager.notify(event);
        }
    }
}
