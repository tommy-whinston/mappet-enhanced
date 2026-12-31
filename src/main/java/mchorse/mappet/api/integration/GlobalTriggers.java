package mchorse.mappet.api.integration;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.misc.ServerSettings;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.utils.NBTToJsonLike;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.WorldSavePath;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Registers and fires the global triggers that are not declared as fields on
 * {@link ServerSettings}: region events, faction changes and quest events.
 *
 * <p>The triggers are stored in the same {@code registered} map as the built-in
 * server triggers, so they are saved in {@code settings.json}, available through
 * the server settings editor and returned by {@code getGlobalTrigger()}. Because
 * this class cannot change the {@link ServerSettings} constructor, the triggers
 * are registered lazily right after settings are loaded and their saved data is
 * read back from {@code settings.json} on the first access.</p>
 */
public final class GlobalTriggers
{
    public static final String REGION_ENTER = "region_enter";
    public static final String REGION_EXIT = "region_exit";
    public static final String FACTION_CHANGED = "faction_changed";
    public static final String QUEST_STARTED = "quest_started";
    public static final String QUEST_COMPLETED = "quest_completed";
    public static final String QUEST_FAILED = "quest_failed";
    public static final String QUEST_OBJECTIVE = "quest_objective";

    public static final List<String> KEYS = Collections.unmodifiableList(Arrays.asList(
        REGION_ENTER, REGION_EXIT, FACTION_CHANGED,
        QUEST_STARTED, QUEST_COMPLETED, QUEST_FAILED, QUEST_OBJECTIVE
    ));

    private static ServerSettings boundSettings;
    private static boolean diskLoaded;

    private GlobalTriggers()
    {}

    /**
     * Makes sure the extension global triggers exist in the current server
     * settings. Safe to call often; does work only when settings change.
     */
    public static synchronized void ensureRegistered()
    {
        ServerSettings settings = Mappet.settings;

        if (settings == null)
        {
            return;
        }

        if (settings != boundSettings)
        {
            boundSettings = settings;
            diskLoaded = false;
        }

        boolean added = false;

        for (String key : KEYS)
        {
            if (!settings.registered.containsKey(key))
            {
                settings.register(key, new Trigger());
                added = true;
            }
        }

        if (added && !diskLoaded)
        {
            loadFromDisk(settings);
        }

        diskLoaded = true;
    }

    private static void loadFromDisk(ServerSettings settings)
    {
        if (Mappet.server == null)
        {
            return;
        }

        try
        {
            File file = Mappet.server.getSavePath(WorldSavePath.ROOT)
                .resolve(Mappet.MOD_ID).resolve("settings.json").toFile();

            if (!file.isFile())
            {
                return;
            }

            NbtCompound root = NBTToJsonLike.read(file);

            if (root == null || !root.contains("Triggers", 10))
            {
                return;
            }

            NbtCompound triggers = root.getCompound("Triggers");

            for (String key : KEYS)
            {
                if (triggers.contains(key, 10))
                {
                    Trigger trigger = settings.registered.get(key);

                    if (trigger != null)
                    {
                        trigger.deserializeNBT(triggers.getCompound(key));
                    }
                }
            }
        }
        catch (Exception e)
        {
            Mappet.LOGGER.warn("Failed to read extension global triggers: {}", e.toString());
        }
    }

    public static Trigger get(String key)
    {
        ensureRegistered();

        return Mappet.settings == null ? null : Mappet.settings.registered.get(key);
    }

    public static boolean hasTrigger(String key)
    {
        Trigger trigger = get(key);

        return trigger != null && !trigger.isEmpty();
    }

    public static boolean fire(String key, DataContext context)
    {
        Trigger trigger = get(key);

        if (trigger == null || trigger.isEmpty() || context == null)
        {
            return false;
        }

        trigger.trigger(context);

        return true;
    }

    /** Fires {@code faction_changed} with {@code faction}, {@code previous} and {@code current} values. */
    public static boolean fireFactionChanged(String faction, Object previous, Object current, DataContext context)
    {
        if (context == null)
        {
            context = new DataContext(Mappet.server);
        }

        context.put("faction", faction == null ? "" : faction);
        context.put("previous", previous);
        context.put("current", current);

        return fire(FACTION_CHANGED, context);
    }

    /** Fires one of the quest triggers with {@code quest}, {@code objective} and {@code value} values. */
    public static boolean fireQuest(String key, String quest, String objective, double value, Entity subject)
    {
        if (!hasTrigger(key))
        {
            return false;
        }

        DataContext context = subject != null ? new DataContext(subject) : new DataContext(Mappet.server);

        context.put("quest", quest == null ? "" : quest);
        context.put("objective", objective == null ? "" : objective);
        context.put("value", value);

        return fire(key, context);
    }
}
