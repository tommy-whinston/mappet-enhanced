package mchorse.mappet.api.scripts.user.blocks;

import mchorse.blockbuster.common.tileentity.TileEntityModel;
import mchorse.metamorph.api.morphs.AbstractMorph;

/**
 * Typed script wrapper for a Blockbuster model block entity
 * ({@code blockbuster:model}).
 *
 * <p>Model blocks render a morph in the world and expose their morph, lighting,
 * shadow, render order and other model settings. The wrapper is returned by the
 * world's block entity getter for model block positions, and changes made through
 * it are applied on the server side (use {@link #sendToAll(boolean)} to broadcast
 * the updated model block to clients).</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var model = c.getWorld().getBlockEntity(10, 64, 10);
 *
 *     model.setMorph(mappet.createMorph('{Name:"blockbuster.alex"}'));
 *     model.sendToAll(false);
 * }
 * }</pre>
 */
public interface IScriptModelTileEntity
{
    /**
     * Set the morph displayed by this model block and mark the tile entity dirty.
     * Pass {@code null} to clear the morph.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     model.setMorph(mappet.createMorph('{Name:"blockbuster.alex"}'));
     * }
     * }</pre>
     *
     * @param morph morph to display, or {@code null} to clear it
     */
    void setMorph(AbstractMorph morph);

    /**
     * Get the morph currently stored in this model block, or {@code null} if none
     * is set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (model.getMorph() != null)
     *     {
     *         c.send("This model block has a morph");
     *     }
     * }
     * }</pre>
     *
     * @return stored morph, or {@code null}
     */
    AbstractMorph getMorph();

    /**
     * Get the light level emitted by this model block (from {@code 0} to
     * {@code 15}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     c.send("Model light: " + model.getLight());
     * }
     * }</pre>
     *
     * @return light level in the 0-15 range
     */
    int getLight();

    /**
     * Set the light level emitted by this model block. Values outside the
     * {@code 0-15} range are clamped.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     model.setLight(15);
     * }
     * }</pre>
     *
     * @param light light level to set
     */
    void setLight(int light);

    /**
     * Whether this model block casts a shadow.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     c.send("Shadow enabled: " + model.isShadow());
     * }
     * }</pre>
     *
     * @return whether shadow rendering is enabled
     */
    boolean isShadow();

    /**
     * Enable or disable shadow rendering for this model block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     model.setShadow(false);
     * }
     * }</pre>
     *
     * @param shadow whether the model should cast a shadow
     */
    void setShadow(boolean shadow);

    /**
     * Whether the global rendering option is enabled for this model block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     c.send("Global rendering: " + model.isGlobal());
     * }
     * }</pre>
     *
     * @return whether global rendering is enabled
     */
    boolean isGlobal();

    /**
     * Enable or disable global rendering for this model block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     model.setGlobal(true);
     * }
     * }</pre>
     *
     * @param global whether global rendering should be enabled
     */
    void setGlobal(boolean global);

    /**
     * Enable or disable rendering of this model block.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     model.setEnabled(false);
     * }
     * }</pre>
     *
     * @param enabled whether the model block is enabled
     */
    void setEnabled(boolean enabled);

    /**
     * Whether this model block is enabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     c.send("Model enabled: " + model.isEnabled());
     * }
     * }</pre>
     *
     * @return whether the model block is enabled
     */
    boolean isEnabled();

    /**
     * Set whether this model block should be excluded from playback resets.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     model.setPreventReset(true);
     * }
     * }</pre>
     *
     * @param preventReset whether to exclude the model from playback resets
     */
    void setPreventReset(boolean preventReset);

    /**
     * Whether this model block is excluded from playback resets.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     c.send("Prevents reset: " + model.isPreventReset());
     * }
     * }</pre>
     *
     * @return whether reset playback is excluded
     */
    boolean isPreventReset();

    /**
     * Set whether this model is rendered last (after other world geometry).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     model.setRenderLast(true);
     * }
     * }</pre>
     *
     * @param renderLast whether to render the model last
     */
    void setRenderLast(boolean renderLast);

    /**
     * Whether this model is rendered last (after other world geometry).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     c.send("Render last: " + model.isRenderLast());
     * }
     * }</pre>
     *
     * @return whether the model is rendered last
     */
    boolean isRenderLast();

    /**
     * Set whether this model is always rendered.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     model.setRenderAlways(true);
     * }
     * }</pre>
     *
     * @param renderAlways whether to always render the model
     */
    void setRenderAlways(boolean renderAlways);

    /**
     * Whether this model is always rendered.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     c.send("Render always: " + model.isRenderAlways());
     * }
     * }</pre>
     *
     * @return whether the model is always rendered
     */
    boolean isRenderAlways();

    /**
     * Enable or disable this model block's hitbox.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     model.setEnabledBlockHitbox(true);
     * }
     * }</pre>
     *
     * @param enabled whether the model block's hitbox is enabled
     */
    void setEnabledBlockHitbox(boolean enabled);

    /**
     * Whether this model block's hitbox is enabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     c.send("Block hitbox enabled: " + model.isEnabledBlockHitbox());
     * }
     * }</pre>
     *
     * @return whether the model block's hitbox is enabled
     */
    boolean isEnabledBlockHitbox();

    /**
     * Get the direct Minecraft {@link TileEntityModel} block entity instance.
     * <b>BEWARE:</b> you need to know the Yarn mappings in order to directly call
     * methods on this instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *     var tile = model.getMinecraftTileEntity();
     *
     *     c.send("Model block X: " + tile.getPos().getX());
     * }
     * }</pre>
     *
     * @return the underlying Minecraft model block entity
     */
    TileEntityModel getMinecraftTileEntity();

    /**
     * Broadcast this model block's current state to all players. When {@code merge}
     * is {@code true}, the packet merges with the existing model block settings on
     * clients instead of replacing them completely.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var model = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     model.setMorph(mappet.createMorph('{Name:"blockbuster.alex"}'));
     *     model.sendToAll(false);
     * }
     * }</pre>
     *
     * @param merge whether clients should merge the settings instead of replacing them
     */
    void sendToAll(boolean merge);
}
