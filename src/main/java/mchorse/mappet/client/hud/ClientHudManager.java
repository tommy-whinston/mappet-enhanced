package mchorse.mappet.client.hud;

import mchorse.mappet.api.scripts.client.user.IScriptHud;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registry and renderer for script-created non-blocking HUD overlays.
 */
@Environment(EnvType.CLIENT)
public final class ClientHudManager
{
    private static final Map<String, ClientHudOverlay> HUDS = new LinkedHashMap<String, ClientHudOverlay>();
    private static int counter;

    private ClientHudManager()
    {}

    public static IScriptHud create(String id)
    {
        if (id == null || id.isEmpty())
        {
            id = "hud_" + (++counter);
        }

        ClientHudOverlay hud = new ClientHudOverlay(id);

        HUDS.put(id, hud);

        return hud;
    }

    public static IScriptHud get(String id)
    {
        return id == null ? null : HUDS.get(id);
    }

    public static boolean remove(String id)
    {
        return id != null && HUDS.remove(id) != null;
    }

    public static boolean removeElement(ClientHudOverlay.Element element)
    {
        for (ClientHudOverlay hud : HUDS.values())
        {
            if (hud.elements.remove(element))
            {
                return true;
            }
        }

        return false;
    }

    public static void clear()
    {
        HUDS.clear();
    }

    public static void reset()
    {
        HUDS.clear();
        counter = 0;
    }

    public static List<String> getIds()
    {
        return new ArrayList<String>(HUDS.keySet());
    }

    public static void render(DrawContext context, float tickDelta)
    {
        if (HUDS.isEmpty())
        {
            return;
        }

        for (ClientHudOverlay hud : new ArrayList<ClientHudOverlay>(HUDS.values()))
        {
            hud.render(context, tickDelta);
        }
    }
}
