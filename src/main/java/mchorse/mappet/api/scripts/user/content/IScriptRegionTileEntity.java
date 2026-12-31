package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.blocks.IScriptTileEntity;
import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;

import java.util.List;

/**
 * Typed script wrapper for a region block entity ({@code mappet:region}).
 *
 * <p>Obtain a region wrapper through {@code mappet.getRegion(world, x, y, z)},
 * {@code mappet.getRegions(world)} or {@code world.getRegion(x, y, z)}.</p>
 *
 * <p>Regions track entities inside their shapes and run enter, exit and tick
 * triggers. Use this wrapper to edit the region's shapes, triggers, state
 * writing and enabled checker, then call {@link #save()} to broadcast changes.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
 *
 *     if (region === null)
 *     {
 *         return;
 *     }
 *
 *     var factory = mappet.getTriggerFactory();
 *     var trigger = factory.createTrigger();
 *     var block = factory.createCommandTriggerBlock();
 *
 *     block.setString("/say Welcome to the spawn area!");
 *     trigger.add(block);
 *
 *     region.setName("spawn_area");
 *     region.clearShapes();
 *     region.addBox(0, 60, 0, 20, 80, 20);
 *     region.setPassable(false);
 *     region.setDelay(20);
 *     region.setEnterTrigger(trigger);
 *     region.save();
 *
 *     c.send("Updated region " + region.getName() + ", players inside: " + region.getPlayersInside().size());
 * }
 * }</pre>
 */
public interface IScriptRegionTileEntity extends IScriptTileEntity
{
    /**
     * Get the display name of this region, or an empty string when it has no
     * name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         c.send("Region name: " + region.getName());
     *     }
     * }
     * }</pre>
     *
     * @return region name
     */
    String getName();

    /**
     * Set the display name of this region. Passing {@code null} stores an
     * empty string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         region.setName("spawn");
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param name new region name
     */
    void setName(String name);

    /**
     * Check whether the given entity is currently inside any shape of this
     * region. Returns {@code false} for {@code null} entities.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *     var player = c.getPlayer();
     *
     *     if (region !== null && player !== null)
     *     {
     *         c.send("Player inside: " + region.contains(player));
     *     }
     * }
     * }</pre>
     *
     * @param entity entity to check
     * @return true if the entity is inside the region
     */
    boolean contains(IScriptEntity entity);

    /**
     * Check whether the given world coordinates are inside any shape of this
     * region.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         c.send("Point inside: " + region.contains(10.5, 65, 10.5));
     *     }
     * }
     * }</pre>
     *
     * @param x world X coordinate
     * @param y world Y coordinate
     * @param z world Z coordinate
     * @return true if the point is inside the region
     */
    boolean contains(double x, double y, double z);

    /**
     * Get all entities currently inside this region. Returns an empty list when
     * the region has no shapes or the world is unavailable.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         var entities = region.getEntitiesInside();
     *
     *         c.send("Entities inside: " + entities.size());
     *     }
     * }
     * }</pre>
     *
     * @return list of entities inside the region
     */
    List<IScriptEntity> getEntitiesInside();

    /**
     * Get all players currently inside this region. Returns an empty list when
     * nobody is inside.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         var players = region.getPlayersInside();
     *
     *         c.send("Players inside: " + players.size());
     *     }
     * }
     * }</pre>
     *
     * @return list of players inside the region
     */
    List<IScriptPlayer> getPlayersInside();

    /**
     * Check whether this region is currently enabled for the given entity,
     * taking both the enabled checker and the once/state rule into account.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *     var player = c.getPlayer();
     *
     *     if (region !== null && player !== null)
     *     {
     *         c.send("Enabled for player: " + region.isEnabled(player));
     *     }
     * }
     * }</pre>
     *
     * @param entity entity to check
     * @return true if the region is enabled for the entity
     */
    boolean isEnabled(IScriptEntity entity);

    /**
     * Get the enabled checker of this region. The region only triggers for
     * entities for which this checker evaluates to {@code true}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         var checker = region.getEnabled();
     *
     *         c.send("Enabled mode: " + checker.getMode());
     *     }
     * }
     * }</pre>
     *
     * @return enabled checker wrapper
     */
    IScriptChecker getEnabled();

    /**
     * Set the enabled checker of this region. Passing {@code null} resets the
     * checker to one that always returns {@code true}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         var checker = mappet.getConditionFactory().createChecker();
     *
     *         checker.setMode("expression");
     *         checker.setExpression("1 + 1 == 2");
     *         region.setEnabled(checker);
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param checker enabled checker, or null for always enabled
     */
    void setEnabled(IScriptChecker checker);

    /**
     * Get the trigger that runs when an entity enters this region.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         var trigger = region.getEnterTrigger();
     *
     *         c.send("Enter trigger blocks: " + trigger.size());
     *     }
     * }
     * }</pre>
     *
     * @return enter trigger wrapper
     */
    IScriptTrigger getEnterTrigger();

    /**
     * Set the trigger that runs when an entity enters this region. Passing
     * {@code null} resets it to an empty trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         var factory = mappet.getTriggerFactory();
     *         var trigger = factory.createTrigger();
     *         var block = factory.createCommandTriggerBlock();
     *
     *         block.setString("/say Welcome to the region!");
     *         trigger.add(block);
     *         region.setEnterTrigger(trigger);
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param trigger enter trigger, or null to clear it
     */
    void setEnterTrigger(IScriptTrigger trigger);

    /**
     * Get the trigger that runs when an entity leaves this region.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         var trigger = region.getExitTrigger();
     *
     *         c.send("Exit trigger blocks: " + trigger.size());
     *     }
     * }
     * }</pre>
     *
     * @return exit trigger wrapper
     */
    IScriptTrigger getExitTrigger();

    /**
     * Set the trigger that runs when an entity leaves this region. Passing
     * {@code null} resets it to an empty trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         var factory = mappet.getTriggerFactory();
     *         var trigger = factory.createTrigger();
     *         var block = factory.createCommandTriggerBlock();
     *
     *         block.setString("/say Goodbye!");
     *         trigger.add(block);
     *         region.setExitTrigger(trigger);
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param trigger exit trigger, or null to clear it
     */
    void setExitTrigger(IScriptTrigger trigger);

    /**
     * Get the trigger that runs every update tick for entities inside this
     * region.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         var trigger = region.getTickTrigger();
     *
     *         c.send("Tick trigger blocks: " + trigger.size());
     *     }
     * }
     * }</pre>
     *
     * @return tick trigger wrapper
     */
    IScriptTrigger getTickTrigger();

    /**
     * Set the trigger that runs every update tick for entities inside this
     * region. Passing {@code null} resets it to an empty trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         var factory = mappet.getTriggerFactory();
     *         var trigger = factory.createTrigger();
     *         var block = factory.createCommandTriggerBlock();
     *
     *         block.setString("/effect give @s speed 1 0 true");
     *         trigger.add(block);
     *         region.setTickTrigger(trigger);
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param trigger tick trigger, or null to clear it
     */
    void setTickTrigger(IScriptTrigger trigger);

    /**
     * Get the enter trigger delay in ticks. When greater than zero, the enter
     * trigger fires only after the entity stays inside the region for that
     * many ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         c.send("Enter delay: " + region.getDelay() + " tick(s)");
     *     }
     * }
     * }</pre>
     *
     * @return enter trigger delay in ticks
     */
    int getDelay();

    /**
     * Set the enter trigger delay in ticks. Negative values are clamped to
     * {@code 0}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         region.setDelay(20);
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param delay delay in ticks, at least 0
     */
    void setDelay(int delay);

    /**
     * Get how often (in ticks) this region checks which entities are inside.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         c.send("Update rate: " + region.getUpdateRate() + " tick(s)");
     *     }
     * }
     * }</pre>
     *
     * @return update interval in ticks
     */
    int getUpdateRate();

    /**
     * Set how often (in ticks) this region checks which entities are inside.
     * Values below {@code 1} are clamped to {@code 1}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         region.setUpdateRate(5);
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param ticks update interval in ticks, at least 1
     */
    void setUpdateRate(int ticks);

    /**
     * Whether players are allowed to pass through this region when it is
     * disabled for them. When {@code false}, players that fail the enabled
     * check are pushed back out of the region.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         c.send("Passable: " + region.isPassable());
     *     }
     * }
     * }</pre>
     *
     * @return true when the region is passable for players
     */
    boolean isPassable();

    /**
     * Set whether players are allowed to pass through this region when it is
     * disabled for them.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         region.setPassable(false);
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param passable true to let players pass through when disabled
     */
    void setPassable(boolean passable);

    /**
     * Whether this region checks non-player entities too. When {@code false},
     * only players are checked.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         c.send("Checks entities: " + region.isCheckEntities());
     *     }
     * }
     * }</pre>
     *
     * @return true when non-player entities are checked too
     */
    boolean isCheckEntities();

    /**
     * Set whether this region checks non-player entities too.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         region.setCheckEntities(true);
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param check true to check all entities, false to check only players
     */
    void setCheckEntities(boolean check);

    /**
     * Whether this region works only the first time it gets triggered (before
     * the state was written). Usually used together with state writing and
     * additive mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         c.send("Once: " + region.isOnce());
     *     }
     * }
     * }</pre>
     *
     * @return true when the region only triggers once
     */
    boolean isOnce();

    /**
     * Set whether this region works only the first time it gets triggered
     * (before the state was written).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         region.setOnce(true);
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param once true to trigger the region only once
     */
    void setOnce(boolean once);

    /**
     * Whether this region automatically writes a state when entities enter
     * and/or leave it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         c.send("Writes state: " + region.isWriteState());
     *     }
     * }
     * }</pre>
     *
     * @return true when automatic state writing is enabled
     */
    boolean isWriteState();

    /**
     * Enable or disable automatic state writing when entities enter or leave
     * this region.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         region.setWriteState(true);
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param write true to enable automatic state writing
     */
    void setWriteState(boolean write);

    /**
     * Get the state key that this region writes when state writing is enabled,
     * or an empty string when no state name is set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         c.send("State name: " + region.getStateName());
     *     }
     * }
     * }</pre>
     *
     * @return state key written by this region
     */
    String getStateName();

    /**
     * Set the state key that this region writes. Passing {@code null} stores
     * an empty string, and an empty state name disables writing even when
     * state writing is enabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         region.setStateName("in_region");
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param name state key to write
     */
    void setStateName(String name);

    /**
     * Get the target mode whose states are written by this region, in upper
     * case: {@code "GLOBAL"}, {@code "SUBJECT"}, {@code "OBJECT"},
     * {@code "SELECTOR"}, {@code "PLAYER"} or {@code "NPC"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         c.send("State target: " + region.getStateTarget());
     *     }
     * }
     * }</pre>
     *
     * @return uppercase target mode name
     */
    String getStateTarget();

    /**
     * Set the target mode whose states are written by this region
     * (case-insensitive). Invalid values are ignored.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         region.setStateTarget("player");
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param mode target mode name, for example {@code "global"},
     *             {@code "subject"}, {@code "player"} or {@code "npc"}
     */
    void setStateTarget(String mode);

    /**
     * Whether additive state writing is enabled. When {@code true}, entering
     * adds {@code 1} to the state and exiting doesn't remove it; when
     * {@code false}, entering sets the state to {@code 1} and exiting resets
     * it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         c.send("Additive: " + region.isAdditive());
     *     }
     * }
     * }</pre>
     *
     * @return true when additive state writing is enabled
     */
    boolean isAdditive();

    /**
     * Set whether additive state writing is enabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         region.setAdditive(true);
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param additive true to enable additive state writing
     */
    void setAdditive(boolean additive);

    /**
     * Remove all shapes from this region.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         region.clearShapes();
     *         region.save();
     *     }
     * }
     * }</pre>
     */
    void clearShapes();

    /**
     * Adds a box shape in world coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         region.clearShapes();
     *         region.addBox(10, 64, 10, 20, 70, 20);
     *         region.save();
     *     }
     * }
     * }</pre>
     *
     * @param x1 first corner X coordinate
     * @param y1 first corner Y coordinate
     * @param z1 first corner Z coordinate
     * @param x2 opposite corner X coordinate
     * @param y2 opposite corner Y coordinate
     * @param z2 opposite corner Z coordinate
     */
    void addBox(double x1, double y1, double z1, double x2, double y2, double z2);

    /**
     * Marks the region dirty and broadcasts the updated region data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 10, 64, 10);
     *
     *     if (region !== null)
     *     {
     *         region.setName("spawn");
     *         c.send("Saved: " + region.save());
     *     }
     * }
     * }</pre>
     *
     * @return always {@code true}
     */
    boolean save();
}
