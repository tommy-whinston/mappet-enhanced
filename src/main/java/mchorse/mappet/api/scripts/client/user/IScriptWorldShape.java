package mchorse.mappet.api.scripts.client.user;

/**
 * A local shape drawn in the world by {@link IScriptWorldOverlay}.
 *
 * <p>Shapes are returned by the overlay's drawing methods and automatically
 * disappear after their duration expires, when removed manually, or when the
 * overlay is cleared. Other settings like depth test, color, entity attachment
 * and maximum render distance can be chained.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var overlay = c.getClient().getWorldOverlay();
 *     var player = c.getPlayer();
 *
 *     if (player === null)
 *     {
 *         return;
 *     }
 *
 *     var pos = player.getPosition();
 *     var shape = overlay.beam(
 *         mappet.vector(pos.x, pos.y, pos.z),
 *         mappet.vector(pos.x, pos.y + 8, pos.z),
 *         0xff00ffff, 4);
 *
 *     shape.setDuration(120).setColor(0xffff00ff).setMaxDistance(48);
 *     shape.attachTo(player);
 *
 *     c.getClient().schedule(100, function (event)
 *     {
 *         if (!shape.isRemoved())
 *         {
 *             shape.remove();
 *             event.send("Beam removed");
 *         }
 *     });
 * }
 * }</pre>
 */
public interface IScriptWorldShape
{
    /**
     * Auto-removes this shape after the given number of ticks. Values
     * {@code <= 0} keep the shape until {@link #remove()} or world unload.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var shape = c.getClient().getWorldOverlay().line(
     *         mappet.vector(0, 64, 0), mappet.vector(10, 64, 0), 0xffff0000, 2.0);
     *
     *     // Disappear after 5 seconds (100 ticks)
     *     shape.setDuration(100);
     * }
     * }</pre>
     *
     * @param ticks lifetime in ticks; {@code <= 0} keeps the shape alive
     * @return this shape for chaining
     */
    IScriptWorldShape setDuration(int ticks);

    /**
     * When {@code true}, the shape is rendered without depth testing.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var shape = c.getClient().getWorldOverlay().line(
     *         mappet.vector(0, 64, 0), mappet.vector(10, 64, 0), 0xffff0000, 2.0);
     *
     *     shape.setThroughWalls(true);
     * }
     * }</pre>
     *
     * @param throughWalls true to render the shape through solid blocks
     * @return this shape for chaining
     */
    IScriptWorldShape setThroughWalls(boolean throughWalls);

    /**
     * Sets the color used to draw this shape in ARGB hex format.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var shape = c.getClient().getWorldOverlay().line(
     *         mappet.vector(0, 64, 0), mappet.vector(10, 64, 0), 0xffff0000, 2.0);
     *
     *     shape.setColor(0xff00ff00);
     * }
     * }</pre>
     *
     * @param color color in ARGB hex format
     * @return this shape for chaining
     */
    IScriptWorldShape setColor(int color);

    /**
     * Binds this shape to a local entity so it follows the entity as it moves.
     * Pass {@code null} to detach.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var shape = c.getClient().getWorldOverlay().line(
     *         mappet.vector(0, 64, 0), mappet.vector(10, 64, 0), 0xffff0000, 2.0);
     *
     *     shape.attachTo(c.getPlayer());
     * }
     * }</pre>
     *
     * @param entity local entity to follow, or {@code null} to detach
     * @return this shape for chaining
     */
    IScriptWorldShape attachTo(IScriptEntity entity);

    /**
     * Maximum render distance from the camera in blocks; {@code <= 0} means unlimited.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var shape = c.getClient().getWorldOverlay().line(
     *         mappet.vector(0, 64, 0), mappet.vector(10, 64, 0), 0xffff0000, 2.0);
     *
     *     // Only draw the shape when the camera is within 32 blocks
     *     shape.setMaxDistance(32);
     * }
     * }</pre>
     *
     * @param distance maximum render distance in blocks, or {@code <= 0} for unlimited
     * @return this shape for chaining
     */
    IScriptWorldShape setMaxDistance(double distance);

    /**
     * Removes this shape from the world overlay immediately.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var shape = c.getClient().getWorldOverlay().line(
     *         mappet.vector(0, 64, 0), mappet.vector(10, 64, 0), 0xffff0000, 2.0);
     *
     *     shape.remove();
     * }
     * }</pre>
     */
    void remove();

    /**
     * Checks whether this shape has been removed, either manually through
     * {@link #remove()}, because its duration expired, or because the overlay was
     * cleared.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var shape = c.getClient().getWorldOverlay().line(
     *         mappet.vector(0, 64, 0), mappet.vector(10, 64, 0), 0xffff0000, 2.0);
     *
     *     shape.remove();
     *     c.send("Shape removed: " + shape.isRemoved());
     * }
     * }</pre>
     *
     * @return true if the shape is no longer rendered
     */
    boolean isRemoved();
}
