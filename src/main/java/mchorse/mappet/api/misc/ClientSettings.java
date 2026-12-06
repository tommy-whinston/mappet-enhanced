package mchorse.mappet.api.misc;

import mchorse.mappet.api.misc.hotkeys.TriggerHotkeys;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.utils.NBTToJsonLike;
import mchorse.mappet.compat.INBTSerializable;
import net.minecraft.nbt.NbtCompound;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global client settings stored on the server and synchronized to every
 * client when it joins. Unlike {@link ServerSettings}, these triggers,
 * hotkeys and states are applied on the client side.
 */
public class ClientSettings implements INBTSerializable<NbtCompound>
{
    public static final String[] DEFAULT_TRIGGERS = {"client_tick", "client_join", "client_leave", "client_chat", "server_data"};

    private final File file;

    public final Map<String, Trigger> triggers = new LinkedHashMap<String, Trigger>();

    public final TriggerHotkeys hotkeys = new TriggerHotkeys();

    public final States states = new States();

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
     * Full data written into {@code client_settings.json}.
     */
    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = this.serializeSyncNBT();

        tag.put("States", this.states.serializeNBT());

        return tag;
    }

    /**
     * Settings snapshot sent to clients and to the dashboard. States are
     * synchronized separately so editing them doesn't reset the editor when
     * another operator changes a trigger.
     */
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
        this.states.deserializeNBT(tag.getCompound("States"));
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
