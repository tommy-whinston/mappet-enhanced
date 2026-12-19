package mchorse.mappet.events;

import mchorse.mappet.api.integration.TriggerCategories;
import mchorse.mappet.api.misc.ClientSettings;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.compat.events.Event;

/**
 * Fired when Mappet builds the default client trigger list. Other mods can
 * register their own client triggers here. The event runs on both the server
 * and the client, so listeners must be registered on both sides.
 */
public class RegisterClientTriggerEvent extends Event
{
    private final ClientSettings settings;

    public RegisterClientTriggerEvent(ClientSettings settings)
    {
        this.settings = settings;
    }

    public ClientSettings getSettings()
    {
        return this.settings;
    }

    public Trigger register(String key, Trigger trigger)
    {
        Trigger existing = this.settings.triggers.get(key);

        if (existing != null)
        {
            return existing;
        }

        this.settings.triggers.put(key, trigger);

        return trigger;
    }

    public Trigger register(String key, String category, Trigger trigger)
    {
        TriggerCategories.register(key, category);

        return this.register(key, trigger);
    }
}
