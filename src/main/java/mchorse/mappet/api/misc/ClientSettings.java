package mchorse.mappet.api.misc;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.misc.hotkeys.TriggerHotkeys;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.events.RegisterClientTriggerEvent;
import mchorse.mappet.utils.NBTToJsonLike;
import mchorse.mappet.compat.INBTSerializable;
import net.minecraft.nbt.NbtCompound;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global client settings stored on the server and synchronized to every
 * client when it joins. Unlike {@link ServerSettings}, these triggers and
 * hotkeys are applied on the client side. Client states stay local to each
 * player and are not stored here.
 */
public class ClientSettings implements INBTSerializable<NbtCompound>
{
    public static final String[] DEFAULT_TRIGGERS = {
            "client_tick", "client_join", "client_leave", "client_chat", "server_data",
            "client_lmb", "client_rmb", "client_jump", "client_death", "client_respawn",
            "client_damage", "client_sneak", "client_sprint", "client_hotbar_slot",
            "client_riding", "client_sleep",
            "client_item_use", "client_health_change", "client_food_change", "client_xp_change",
            "client_elytra", "client_swim", "client_ride_entity", "client_item_pickup",
            "client_block_break", "client_block_place", "client_block_interact", "client_attack_block",
            "client_entity_attack", "client_entity_interact", "client_dimension",
            "client_container_open", "client_container_close",
            "client_gui_open", "client_gui_close",
            "client_voicechat_connection", "client_voicechat_disable", "client_voicechat_mute",
            "client_voicechat_talk_start", "client_voicechat_talk_stop", "client_voicechat_talk",
            "client_key", "client_mouse_click", "client_mouse_scroll", "client_chat_send", "client_block_break_start"
    };

    private final File file;

    public final Map<String, Trigger> triggers = new LinkedHashMap<String, Trigger>();

    public final TriggerHotkeys hotkeys = new TriggerHotkeys();

    public ClientSettings(File file)
    {
        this.file = file;

        this.ensureDefaults();
    }

    private void ensureDefaults()
    {
        for (String key : DEFAULT_TRIGGERS)
        {
            if (!this.triggers.containsKey(key))
            {
                this.triggers.put(key, new Trigger());
            }
        }

        Mappet.EVENT_BUS.post(new RegisterClientTriggerEvent(this));
    }

    /* Serialization */

    public void load()
    {
        if (this.file == null || !this.file.isFile())
        {
            return;
        }

        try
        {
            this.deserializeNBT(NBTToJsonLike.read(this.file));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public void save()
    {
        if (this.file == null)
        {
            return;
        }

        try
        {
            NBTToJsonLike.write(this.file, this.serializeNBT());
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    /**
     * Full data written into {@code client_settings.json} and sent to clients.
     */
    @Override
    public NbtCompound serializeNBT()
    {
        return this.serializeSyncNBT();
    }

    public NbtCompound serializeSyncNBT()
    {
        NbtCompound tag = new NbtCompound();
        NbtCompound triggers = new NbtCompound();

        for (Map.Entry<String, Trigger> entry : this.triggers.entrySet())
        {
            this.writeTrigger(triggers, entry.getKey(), entry.getValue());
        }

        if (!triggers.isEmpty())
        {
            tag.put("Triggers", triggers);
        }

        tag.put("Hotkeys", this.hotkeys.serializeNBT());

        return tag;
    }

    private void writeTrigger(NbtCompound tag, String key, Trigger trigger)
    {
        if (trigger != null)
        {
            NbtCompound triggerTag = trigger.serializeNBT();

            if (!triggerTag.isEmpty())
            {
                tag.put(key, triggerTag);
            }
        }
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.deserializeSyncNBT(tag);
    }

    public void deserializeSyncNBT(NbtCompound tag)
    {
        this.triggers.clear();
        this.ensureDefaults();

        if (tag != null && tag.contains("Triggers"))
        {
            NbtCompound triggers = tag.getCompound("Triggers");

            for (String key : triggers.getKeys())
            {
                Trigger trigger = new Trigger();

                trigger.deserializeNBT(triggers.getCompound(key));
                this.triggers.put(key, trigger);
            }
        }

        this.hotkeys.deserializeNBT(tag == null ? new NbtCompound() : tag.getCompound("Hotkeys"));
    }
}
