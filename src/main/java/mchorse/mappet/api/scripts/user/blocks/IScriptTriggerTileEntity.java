package mchorse.mappet.api.scripts.user.blocks;

import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.tile.TileTrigger;

/**
 * Typed script wrapper for a Mappet trigger block entity ({@code mappet:trigger}).
 *
 * <p>A trigger block runs its configured left-click or right-click trigger when
 * a player clicks it. The wrapper is returned by the world's block entity getter
 * for trigger block positions and exposes the left/right triggers and collision
 * flag for script editing.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var trigger = c.getWorld().getBlockEntity(10, 64, 10);
 *
 *     c.send("Collidable: " + trigger.isCollidable());
 * }
 * }</pre>
 */
public interface IScriptTriggerTileEntity
{
    /**
     * Get the trigger executed when this block is left-clicked.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getWorld().getBlockEntity(10, 64, 10);
     *     var left = trigger.getLeft();
     *
     *     c.send("Left-click trigger blocks: " + left.size());
     * }
     * }</pre>
     *
     * @return left-click trigger of this block entity
     */
    IScriptTrigger getLeft();

    /**
     * Replace the left-click trigger of this block entity and synchronize the
     * change to clients. Passing {@code null} resets it to an empty trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getWorld().getBlockEntity(10, 64, 10);
     *     var factory = mappet.getTriggerFactory();
     *     var left = factory.createTrigger();
     *     var command = factory.createCommandTriggerBlock();
     *
     *     command.setString("/say Hello from the trigger block!");
     *     left.add(command);
     *     trigger.setLeft(left);
     * }
     * }</pre>
     *
     * @param trigger new left-click trigger, or {@code null} to reset it
     */
    void setLeft(IScriptTrigger trigger);

    /**
     * Get the trigger executed when this block is right-clicked.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getWorld().getBlockEntity(10, 64, 10);
     *     var right = trigger.getRight();
     *
     *     c.send("Right-click trigger blocks: " + right.size());
     * }
     * }</pre>
     *
     * @return right-click trigger of this block entity
     */
    IScriptTrigger getRight();

    /**
     * Replace the right-click trigger of this block entity and synchronize the
     * change to clients. Passing {@code null} resets it to an empty trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getWorld().getBlockEntity(10, 64, 10);
     *     var factory = mappet.getTriggerFactory();
     *     var right = factory.createTrigger();
     *     var command = factory.createCommandTriggerBlock();
     *
     *     command.setString("/say You right-clicked the trigger block!");
     *     right.add(command);
     *     trigger.setRight(right);
     * }
     * }</pre>
     *
     * @param trigger new right-click trigger, or {@code null} to reset it
     */
    void setRight(IScriptTrigger trigger);

    /**
     * Check whether this trigger block currently has collision enabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     c.send("Collidable: " + trigger.isCollidable());
     * }
     * }</pre>
     *
     * @return true if the trigger block is collidable
     */
    boolean isCollidable();

    /**
     * Enable or disable collision for this trigger block and synchronize the
     * change to clients.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     trigger.setCollidable(true);
     * }
     * }</pre>
     *
     * @param collidable true to make the trigger block collidable
     */
    void setCollidable(boolean collidable);

    /**
     * Get the direct Minecraft {@link TileTrigger} block entity instance.
     * <b>BEWARE:</b> you need to know the Yarn mappings in order to directly call
     * methods on this instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var trigger = c.getWorld().getBlockEntity(10, 64, 10);
     *     var tile = trigger.getMinecraftTileEntity();
     *
     *     c.send("Trigger X: " + tile.getPos().getX());
     * }
     * }</pre>
     *
     * @return the underlying Minecraft trigger block entity
     */
    TileTrigger getMinecraftTileEntity();
}
