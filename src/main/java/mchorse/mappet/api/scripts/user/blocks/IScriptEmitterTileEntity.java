package mchorse.mappet.api.scripts.user.blocks;

import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.mappet.tile.TileEmitter;

/**
 * Typed script wrapper for a Mappet emitter block entity ({@code mappet:emitter}).
 *
 * <p>An emitter periodically evaluates a checker and updates its block's powered
 * state depending on the result. The wrapper is returned by the world's block
 * entity getter for emitter positions and exposes the checker, radius, update
 * interval and disable flag for script editing.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var emitter = c.getWorld().getBlockEntity(10, 64, 10);
 *
 *     c.send("Emitter radius: " + emitter.getRadius());
 * }
 * }</pre>
 */
public interface IScriptEmitterTileEntity
{
    /**
     * Get the checker evaluated by this emitter.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var emitter = c.getWorld().getBlockEntity(10, 64, 10);
     *     var checker = emitter.getChecker();
     *
     *     c.send("Emitter checker mode: " + checker.getMode());
     * }
     * }</pre>
     *
     * @return checker used by this emitter
     */
    IScriptChecker getChecker();

    /**
     * Replace the emitter's checker and synchronize the change to clients. If the
     * given checker is null or not a script checker, the current checker is kept.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var emitter = c.getWorld().getBlockEntity(10, 64, 10);
     *     var checker = mappet.getConditionFactory().createChecker();
     *
     *     checker.setMode("expression");
     *     checker.setExpression("1 + 1 == 2");
     *     emitter.setChecker(checker);
     * }
     * }</pre>
     *
     * @param checker checker to evaluate
     */
    void setChecker(IScriptChecker checker);

    /**
     * Get the emitter's activation radius in blocks. A radius of {@code 0} means
     * that no radius check is applied.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var emitter = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     c.send("Activation radius: " + emitter.getRadius());
     * }
     * }</pre>
     *
     * @return activation radius in blocks
     */
    float getRadius();

    /**
     * Set the emitter's activation radius in blocks and synchronize the change
     * to clients. Pass {@code 0} to disable the radius check.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var emitter = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     // Only evaluate the emitter when a player is within 16 blocks
     *     emitter.setRadius(16);
     * }
     * }</pre>
     *
     * @param radius activation radius in blocks
     */
    void setRadius(float radius);

    /**
     * Get how often, in ticks, the emitter re-evaluates its checker.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var emitter = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     c.send("Emitter updates every " + emitter.getUpdate() + " ticks");
     * }
     * }</pre>
     *
     * @return update interval in ticks
     */
    int getUpdate();

    /**
     * Set how often, in ticks, the emitter re-evaluates its checker. Values below
     * {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var emitter = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     // Re-evaluate the checker once every second
     *     emitter.setUpdate(20);
     * }
     * }</pre>
     *
     * @param update update interval in ticks
     */
    void setUpdate(int update);

    /**
     * Whether the emitter turns off its powered state when no player is inside
     * its radius.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var emitter = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     c.send("Disables outside radius: " + emitter.isDisable());
     * }
     * }</pre>
     *
     * @return whether the emitter disables its output outside the radius
     */
    boolean isDisable();

    /**
     * Set whether the emitter should turn off its powered state when no player is
     * inside its radius, and synchronize the change to clients.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var emitter = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     emitter.setDisable(true);
     * }
     * }</pre>
     *
     * @param disable whether to disable the output outside the radius
     */
    void setDisable(boolean disable);

    /**
     * Get the direct Minecraft {@link TileEmitter} block entity instance.
     * <b>BEWARE:</b> you need to know the Yarn mappings in order to directly call
     * methods on this instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var emitter = c.getWorld().getBlockEntity(10, 64, 10);
     *     var tile = emitter.getMinecraftTileEntity();
     *
     *     c.send("Emitter X: " + tile.getPos().getX());
     * }
     * }</pre>
     *
     * @return the underlying Minecraft emitter block entity
     */
    TileEmitter getMinecraftTileEntity();
}
