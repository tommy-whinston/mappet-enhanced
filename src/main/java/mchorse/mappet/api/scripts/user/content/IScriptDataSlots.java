package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;

import java.util.List;

/**
 * Script access to save slots managed by {@code DataManager} (same slots as
 * {@code /mp data save|load}).
 */
public interface IScriptDataSlots
{
    boolean save(String id, IScriptPlayer player);

    default boolean load(String id, IScriptPlayer player)
    {
        return this.load(id, player, true);
    }

    boolean load(String id, IScriptPlayer player, boolean global);

    boolean has(String id);

    List<String> getIds();

    boolean delete(String id);
}
