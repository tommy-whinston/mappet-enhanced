package mchorse.mappet.api.scripts.code.bossbar;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Keeps track of script-created boss bars per server instance.
 */
public final class BossBarManager
{
    private static final Map<MinecraftServer, Map<String, ScriptBossBar>> BARS =
        Collections.synchronizedMap(new WeakHashMap<MinecraftServer, Map<String, ScriptBossBar>>());

    private BossBarManager()
    {}

    private static Map<String, ScriptBossBar> getMap(MinecraftServer server)
    {
        if (server == null)
        {
            return null;
        }

        synchronized (BARS)
        {
            return BARS.computeIfAbsent(server, key -> new java.util.LinkedHashMap<String, ScriptBossBar>());
        }
    }

    public static synchronized ScriptBossBar getOrCreate(MinecraftServer server, String id)
    {
        Map<String, ScriptBossBar> map = getMap(server);

        if (map == null || id == null)
        {
            return null;
        }

        return map.computeIfAbsent(id, key -> new ScriptBossBar(server, key));
    }

    public static synchronized ScriptBossBar get(MinecraftServer server, String id)
    {
        Map<String, ScriptBossBar> map = getMap(server);

        if (map == null || id == null)
        {
            return null;
        }

        return map.get(id);
    }

    public static synchronized boolean remove(MinecraftServer server, String id)
    {
        Map<String, ScriptBossBar> map = getMap(server);

        if (map == null || id == null)
        {
            return false;
        }

        return map.remove(id) != null;
    }

    public static synchronized List<String> getIds(MinecraftServer server)
    {
        Map<String, ScriptBossBar> map = getMap(server);

        if (map == null)
        {
            return new ArrayList<String>();
        }

        return new ArrayList<String>(map.keySet());
    }

    /**
     * Hook for player join event: re-adds the player to all-player boss bars.
     */
    public static void onPlayerJoin(MinecraftServer server, ServerPlayerEntity player)
    {
        Map<String, ScriptBossBar> map = getMap(server);

        if (map == null || player == null)
        {
            return;
        }

        List<ScriptBossBar> snapshot;

        synchronized (BARS)
        {
            snapshot = new ArrayList<ScriptBossBar>(map.values());
        }

        for (ScriptBossBar bar : snapshot)
        {
            bar.onPlayerJoin(player);
        }
    }
}
