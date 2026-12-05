package mchorse.mappet.compat.events;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Small synchronous event bus preserving Mappet's old extension-event contract. */
public final class EventBus
{
    private final List<Listener> listeners = new ArrayList<>();

    public synchronized void register(Object owner)
    {
        unregister(owner);

        for (Method method : owner.getClass().getMethods())
        {
            SubscribeEvent annotation = method.getAnnotation(SubscribeEvent.class);

            if (annotation != null && method.getParameterCount() == 1)
            {
                method.setAccessible(true);
                this.listeners.add(new Listener(owner, method, method.getParameterTypes()[0], annotation.priority()));
            }
        }

        this.listeners.sort(Comparator.comparing((Listener listener) -> listener.priority).reversed());
    }

    public synchronized void unregister(Object owner)
    {
        this.listeners.removeIf(listener -> listener.owner == owner);
    }

    public boolean post(Object event)
    {
        List<Listener> snapshot;

        synchronized (this)
        {
            snapshot = List.copyOf(this.listeners);
        }

        for (Listener listener : snapshot)
        {
            if (listener.type.isInstance(event))
            {
                try
                {
                    listener.method.invoke(listener.owner, event);
                }
                catch (ReflectiveOperationException exception)
                {
                    throw new RuntimeException("Mappet event listener failed: " + listener.method, exception);
                }
            }
        }

        return event instanceof Event && ((Event) event).isCanceled();
    }

    private record Listener(Object owner, Method method, Class<?> type, EventPriority priority) {}
}
