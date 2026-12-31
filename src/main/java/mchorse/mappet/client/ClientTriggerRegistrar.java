package mchorse.mappet.client;

import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.compat.events.SubscribeEvent;
import mchorse.mappet.events.RegisterClientTriggerEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Registers client triggers added by the extended client API into client
 * settings defaults (used by the dashboard when editing triggers).
 */
@Environment(EnvType.CLIENT)
public class ClientTriggerRegistrar
{
    @SubscribeEvent
    public void onRegisterClientTriggers(RegisterClientTriggerEvent event)
    {
        event.register("client_key", "client", new Trigger());
        event.register("client_mouse_click", "client", new Trigger());
        event.register("client_mouse_scroll", "client", new Trigger());
        event.register("client_chat_send", "client", new Trigger());
        event.register("client_block_break_start", "blocks", new Trigger());
    }
}
