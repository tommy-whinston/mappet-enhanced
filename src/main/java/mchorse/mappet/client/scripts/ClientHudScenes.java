package mchorse.mappet.client.scripts;

import mchorse.mappet.api.huds.HUDScene;
import mchorse.mappet.client.RenderingHandler;
import mchorse.mappet.client.huds.ClientHUDLibrary;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tracks HUD scenes shown by client scripts separately from server-sent
 * scenes so closing client scenes does not remove server scenes.
 */
public final class ClientHudScenes
{
    private static final Set<String> localIds = new LinkedHashSet<String>();
    private static final Map<String, HUDScene> serverBackups = new LinkedHashMap<String, HUDScene>();

    private ClientHudScenes()
    {}

    public static boolean setup(String id)
    {
        if (id == null || id.isEmpty())
        {
            return false;
        }

        HUDScene scene = ClientHUDLibrary.copy(id);

        if (scene == null)
        {
            if (localIds.remove(id))
            {
                RenderingHandler.stage.scenes.remove(id);

                HUDScene backup = serverBackups.remove(id);

                if (backup != null)
                {
                    RenderingHandler.stage.scenes.put(id, backup);
                }
            }

            return false;
        }

        if (!localIds.contains(id))
        {
            HUDScene existing = RenderingHandler.stage.scenes.get(id);

            if (existing != null)
            {
                serverBackups.put(id, existing);
            }
        }

        localIds.add(id);
        RenderingHandler.stage.scenes.put(id, scene);

        return true;
    }

    public static boolean close(String id)
    {
        if (id == null || id.isEmpty())
        {
            return closeAll();
        }

        if (!localIds.remove(id))
        {
            return false;
        }

        RenderingHandler.stage.scenes.remove(id);

        HUDScene backup = serverBackups.remove(id);

        if (backup != null)
        {
            RenderingHandler.stage.scenes.put(id, backup);
        }

        return true;
    }

    private static boolean closeAll()
    {
        if (localIds.isEmpty())
        {
            return false;
        }

        for (String id : new LinkedHashSet<String>(localIds))
        {
            RenderingHandler.stage.scenes.remove(id);

            HUDScene backup = serverBackups.remove(id);

            if (backup != null)
            {
                RenderingHandler.stage.scenes.put(id, backup);
            }
        }

        localIds.clear();

        return true;
    }

    public static boolean isLocal(String id)
    {
        return id != null && localIds.contains(id);
    }

    /** Store a server scene without overwriting an open local copy. */
    public static boolean onServerScene(String id, HUDScene scene)
    {
        if (id == null || scene == null)
        {
            return false;
        }

        if (localIds.contains(id))
        {
            serverBackups.put(id, scene);

            return true;
        }

        return false;
    }

    /** Handle server scene removal while keeping an open local copy. */
    public static boolean onServerRemove(String id)
    {
        if (id == null)
        {
            return false;
        }

        if (localIds.contains(id))
        {
            serverBackups.remove(id);

            return true;
        }

        return false;
    }

    /** Drop all server backups when the server clears its HUD scenes. */
    public static void onServerClear()
    {
        serverBackups.clear();
    }

    public static Set<String> getDisplayedIds()
    {
        return new LinkedHashSet<String>(RenderingHandler.stage.scenes.keySet());
    }

    public static boolean isShown(String id)
    {
        return id != null && RenderingHandler.stage.scenes.containsKey(id);
    }

    public static void reset()
    {
        localIds.clear();
        serverBackups.clear();
    }
}
