package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;

import java.util.List;

/**
 * Script access to save slots managed by {@code DataManager} (same slots as
 * {@code /mp data save|load}).
 *
 * <p>Obtained with {@code mappet.getDataSlots()} or
 * {@code c.getServer().getDataSlots()}. Use it to save or restore a player's
 * states and inventory, list existing slots and delete old checkpoints.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var slots = mappet.getDataSlots();
 *     var player = c.getPlayer();
 *
 *     if (player === null)
 *     {
 *         return;
 *     }
 *
 *     if (slots.save("checkpoint_1", player))
 *     {
 *         c.send("Saved checkpoint! Available slots: " + slots.getIds());
 *     }
 *
 *     if (slots.has("checkpoint_1") && slots.load("checkpoint_1", player, false))
 *     {
 *         c.send("Loaded checkpoint_1 (player data only)");
 *     }
 *
 *     if (slots.has("old_checkpoint"))
 *     {
 *         slots.delete("old_checkpoint");
 *     }
 * }
 * }</pre>
 */
public interface IScriptDataSlots
{
    /**
     * Save the given player's data (states and inventory) into a data save slot
     * under the given ID, overwriting any existing slot. Returns false when the
     * ID is blank, the player is invalid, or the data manager is unavailable.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *     var slots = mappet.getDataSlots();
     *
     *     if (player !== null && slots.save("checkpoint_1", player))
     *     {
     *         c.send("Game saved!");
     *     }
     * }
     * }</pre>
     *
     * @param id data slot ID
     * @param player player whose data should be saved
     * @return true if the slot was saved
     */
    boolean save(String id, IScriptPlayer player);

    /**
     * Load a data save slot into the given player, including global states.
     * This is equivalent to calling {@code load(id, player, true)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *     var slots = mappet.getDataSlots();
     *
     *     if (player !== null && slots.load("checkpoint_1", player))
     *     {
     *         c.send("Game loaded!");
     *     }
     * }
     * }</pre>
     *
     * @param id data slot ID
     * @param player player into which the data should be loaded
     * @return true if the slot was loaded
     */
    default boolean load(String id, IScriptPlayer player)
    {
        return this.load(id, player, true);
    }

    /**
     * Load a data save slot into the given player. When {@code global} is true,
     * global states stored in the slot are applied as well.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *     var slots = mappet.getDataSlots();
     *
     *     if (player !== null && slots.load("checkpoint_1", player, false))
     *     {
     *         c.send("Loaded player data without global states");
     *     }
     * }
     * }</pre>
     *
     * @param id data slot ID
     * @param player player into which the data should be loaded
     * @param global whether to apply global states from the slot
     * @return true if the slot was loaded
     */
    boolean load(String id, IScriptPlayer player, boolean global);

    /**
     * Check whether a data save slot with the given ID exists.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var slots = mappet.getDataSlots();
     *
     *     if (slots.has("checkpoint_1"))
     *     {
     *         c.send("Checkpoint exists");
     *     }
     * }
     * }</pre>
     *
     * @param id data slot ID
     * @return true if the slot exists
     */
    boolean has(String id);

    /**
     * Get a sorted list of IDs of all existing data save slots.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var slots = mappet.getDataSlots();
     *     var ids = slots.getIds();
     *
     *     for (var i = 0; i < ids.size(); i++)
     *     {
     *         c.send("Slot: " + ids.get(i));
     *     }
     * }
     * }</pre>
     *
     * @return list of data slot IDs
     */
    List<String> getIds();

    /**
     * Delete the data save slot with the given ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var slots = mappet.getDataSlots();
     *
     *     if (slots.delete("checkpoint_1"))
     *     {
     *         c.send("Checkpoint deleted");
     *     }
     * }
     * }</pre>
     *
     * @param id data slot ID
     * @return true if the slot existed and was deleted
     */
    boolean delete(String id);
}
