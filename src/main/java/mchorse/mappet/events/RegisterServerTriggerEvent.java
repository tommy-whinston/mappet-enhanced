package mchorse.mappet.events;

import mchorse.mappet.api.integration.TriggerCategories;
import mchorse.mappet.api.misc.ServerSettings;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.compat.events.Event;

public class RegisterServerTriggerEvent extends Event
{
    private final ServerSettings settings;

    public RegisterServerTriggerEvent(ServerSettings settings)
    {
        this.settings = settings;
    }

    public ServerSettings getSettings()
    {
        return this.settings;
    }

    public Trigger register(String key, Trigger trigger)
    {
        return this.settings.register(key, trigger);
    }

    public Trigger register(String key, String category, Trigger trigger)
    {
        TriggerCategories.register(key, category);

        return this.settings.register(key, trigger);
    }
}