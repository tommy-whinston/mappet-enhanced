package mchorse.mappet.client.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketRequestScriptSources;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Client-side cache of server script sources. It is only used by the script
 * editor for import autocomplete and validation; execution still happens on
 * the server.
 */
public final class ClientScriptSources
{
    private static final Map<String, String> sources = new HashMap<String, String>();

    private ClientScriptSources()
    {}

    public static void request()
    {
        Dispatcher.sendToServer(new PacketRequestScriptSources());
    }

    public static boolean hasAny()
    {
        return !sources.isEmpty();
    }

    public static String get(String id)
    {
        if (id == null)
        {
            return null;
        }

        if (id.endsWith(".js"))
        {
            id = id.substring(0, id.length() - 3);
        }

        return sources.get(id);
    }

    public static void receive(NbtCompound tag)
    {
        Map<String, String> next = new HashMap<String, String>();
        NbtList list = tag == null ? null : tag.getList("Scripts", NbtElement.COMPOUND_TYPE);

        if (list != null)
        {
            for (int i = 0; i < list.size(); i++)
            {
                NbtCompound entry = list.getCompound(i);
                String id = entry.getString("Id");

                if (!id.isEmpty())
                {
                    next.put(id, new String(entry.getByteArray("Code"), StandardCharsets.UTF_8));
                }
            }
        }

        boolean changed = !sources.equals(next);

        sources.clear();
        sources.putAll(next);

        if (changed)
        {
            Mappet.LOGGER.info("Received {} server script source(s) for editor autocomplete", sources.size());
        }

        GuiMappetDashboard dashboard = GuiMappetDashboard.dashboard;

        if (dashboard != null && dashboard.script != null)
        {
            dashboard.script.refreshImports();
        }
    }

    public static void clear()
    {
        sources.clear();
    }
}
