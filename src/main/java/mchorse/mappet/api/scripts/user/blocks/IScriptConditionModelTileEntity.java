package mchorse.mappet.api.scripts.user.blocks;

import mchorse.mappet.api.scripts.user.IScriptConditionModel;
import mchorse.mappet.tile.TileConditionModel;

import java.util.List;

/**
 * Typed script wrapper for a condition model block entity
 * ({@code mappet:condition_model}).
 *
 * <p>A condition model block displays a morph chosen by per-entry checkers
 * that are evaluated for each nearby player. The wrapper is returned by
 * {@code c.getWorld().getBlockEntity(...)} for condition model positions and
 * exposes the model entries, update frequency, global rendering and shadow
 * settings.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
 *
 *     if (tile !== null && tile.getId() === "mappet:condition_model")
 *     {
 *         c.send("Condition models: " + tile.getConditionModels().size());
 *     }
 * }
 * }</pre>
 */
public interface IScriptConditionModelTileEntity
{
    /**
     * Get a snapshot list of script wrappers for all condition model entries
     * stored in this block entity. The returned list is a fresh copy, so adding
     * or removing elements from it does not modify the block entity; use
     * {@link #add(IScriptConditionModel)}, {@link #remove(int)} or
     * {@link #setConditionModels(List)} instead.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         var models = tile.getConditionModels();
     *
     *         c.send("Condition model entries: " + models.size());
     *     }
     * }
     * }</pre>
     *
     * @return list of condition model wrappers
     */
    List<IScriptConditionModel> getConditionModels();

    /**
     * Replace all condition model entries with the given list and mark the
     * block entity dirty. Only script wrappers created through this API are
     * accepted; other elements are ignored.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         var models = tile.getConditionModels();
     *
     *         if (!models.isEmpty())
     *         {
     *             models.remove(0);
     *             tile.setConditionModels(models);
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param models new list of condition model entries
     */
    void setConditionModels(List<IScriptConditionModel> models);

    /**
     * Create a new empty condition model entry, append it to this block entity
     * and return its script wrapper. The new entry has no morph and an empty
     * checker until configured.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         var model = tile.addNew();
     *
     *         model.setMorph(mappet.createMorph('{Name:"blockbuster.alex"}'));
     *     }
     * }
     * }</pre>
     *
     * @return wrapper for the newly created condition model entry
     */
    IScriptConditionModel addNew();

    /**
     * Append an existing condition model entry to this block entity and mark it
     * dirty. Only script wrappers created through this API are accepted; other
     * values are ignored.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         var models = tile.getConditionModels();
     *
     *         if (!models.isEmpty())
     *         {
     *             tile.add(models.get(0));
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param model condition model entry to append
     */
    void add(IScriptConditionModel model);

    /**
     * Remove the condition model entry at the given zero-based index and mark
     * the block entity dirty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         if (!tile.getConditionModels().isEmpty())
     *         {
     *             tile.remove(0);
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param index zero-based index of the entry to remove
     */
    void remove(int index);

    /**
     * Replace the condition model entry at the given zero-based index with the
     * given wrapper and mark the block entity dirty. Only script wrappers
     * created through this API are accepted.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         if (!tile.getConditionModels().isEmpty())
     *         {
     *             var replacement = tile.addNew();
     *
     *             replacement.setMorph(mappet.createMorph('{Name:"blockbuster.alex"}'));
     *             tile.set(0, replacement);
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param index zero-based index of the entry to replace
     * @param model replacement condition model entry
     */
    void set(int index, IScriptConditionModel model);

    /**
     * Get a script wrapper for the condition model entry at the given
     * zero-based index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         if (!tile.getConditionModels().isEmpty())
     *         {
     *             var model = tile.get(0);
     *
     *             c.send("Has morph: " + (model.getMorph() !== null));
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param index zero-based index of the entry
     * @return wrapper for the condition model entry at the given index
     */
    IScriptConditionModel get(int index);

    /**
     * Get the underlying Minecraft {@link TileConditionModel} block entity.
     * <b>BEWARE:</b> you need to know the Yarn mappings in order to directly
     * call methods on this instance!
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         var raw = tile.getMinecraftTileEntity();
     *
     *         c.send("Underlying tile: " + raw);
     *     }
     * }
     * }</pre>
     *
     * @return the underlying Minecraft condition model block entity
     */
    TileConditionModel getMinecraftTileEntity();

    /**
     * Get how often, in ticks, this condition model block re-evaluates its
     * entries for nearby players.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         c.send("Update frequency: " + tile.getFrequency());
     *     }
     * }
     * }</pre>
     *
     * @return update frequency in ticks
     */
    int getFrequency();

    /**
     * Set how often, in ticks, this condition model block re-evaluates its
     * entries and mark the block entity dirty. Values below {@code 1} are
     * treated as {@code 1} during evaluation.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         tile.setFrequency(10);
     *         c.send("Update frequency: " + tile.getFrequency());
     *     }
     * }
     * }</pre>
     *
     * @param frequency update frequency in ticks
     */
    void setFrequency(int frequency);

    /**
     * Whether global rendering is enabled for this condition model block. When
     * enabled, the block's model is rendered regardless of its bounding box.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         c.send("Global rendering: " + tile.isGlobal());
     *     }
     * }
     * }</pre>
     *
     * @return whether global rendering is enabled
     */
    boolean isGlobal();

    /**
     * Enable or disable global rendering for this condition model block and
     * mark the block entity dirty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         tile.setGlobal(true);
     *     }
     * }
     * }</pre>
     *
     * @param global whether global rendering should be enabled
     */
    void setGlobal(boolean global);

    /**
     * Whether this condition model block casts a shadow.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         c.send("Shadow enabled: " + tile.isShadow());
     *     }
     * }
     * }</pre>
     *
     * @return whether shadow rendering is enabled
     */
    boolean isShadow();

    /**
     * Enable or disable shadow rendering for this condition model block and
     * mark the block entity dirty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         tile.setShadow(false);
     *     }
     * }
     * }</pre>
     *
     * @param shadow whether the model should cast a shadow
     */
    void setShadow(boolean shadow);
}
