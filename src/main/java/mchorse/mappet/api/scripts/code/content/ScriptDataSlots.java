package mchorse.mappet.api.scripts.code.content;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.data.Data;
import mchorse.mappet.api.scripts.user.content.IScriptDataSlots;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Script implementation of save slots backed by {@code DataManager}.
 */
public class ScriptDataSlots implements IScriptDataSlots
{
    @Override
    public boolean save(String id, IScriptPlayer player)
    {
        if (Mappet.data == null || id == null || id.trim().isEmpty() || player == null || player.getMinecraftPlayer() == null)
        {
            return false;
        }

        Data data = new Data();

        data.save(player.getMinecraftPlayer());

        return Mappet.data.save(id.trim(), data);
    }

    @Override
    public boolean load(String id, IScriptPlayer player, boolean global)
    {
        if (Mappet.data == null || id == null || id.trim().isEmpty() || player == null || player.getMinecraftPlayer() == null)
        {
            return false;
        }

        Data data = Mappet.data.load(id.trim());

        if (data == null)
        {
            return false;
        }

        data.apply(player.getMinecraftPlayer(), global);

        return true;
    }

    @Override
    public boolean has(String id)
    {
        return Mappet.data != null && id != null && Mappet.data.exists(id.trim());
    }

    @Override
    public List<String> getIds()
    {
        List<String> result = new ArrayList<String>();

        if (Mappet.data != null)
        {
            for (String id : Mappet.data.getKeys())
            {
                if (id != null && !id.endsWith("/"))
                {
                    result.add(id);
                }
            }
        }

        Collections.sort(result);

        return result;
    }

    @Override
    public boolean delete(String id)
    {
        return Mappet.data != null && id != null && Mappet.data.delete(id.trim());
    }
}
