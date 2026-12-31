package mchorse.mappet.api.scripts.user.entities;

import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.entities.EntityNpc;
import mchorse.metamorph.api.morphs.AbstractMorph;

import java.util.List;

/**
 * Mappet's NPC entity interface.
 *
 * <pre>{@code
 *    function main(c)
 *    {
 *        if (c.getSubject().isNpc())
 *        {
 *            // Do something with the NPC...
 *        }
 *    }
 * }</pre>
 */
public interface IScriptNpc extends IScriptEntity
{
    /**
     * Get Mappet entity NPC instance. <b>BEWARE:</b> you need to know the
     * MCP mappings in order to directly call methods on this instance!
     *
     * <p>But some methods might have human readable method names. Please
     * check <a href="https://github.com/mchorse/mappet/blob/master/src/main/java/mchorse/mappet/entities/EntityNpc.java">EntityNpc</a> class for methods that
     * don't have {@link Override} annotation!</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var entity = npc.getMappetNpc();
     *
     *     c.send("Mappet NPC entity ID: " + entity.getId());
     * }
     * }</pre>
     *
     * @return underlying Mappet NPC entity instance
     */
    public EntityNpc getMappetNpc();

    /**
     * Get NPC's NPC ID.
     *
     * <pre>{@code
     *    var pos = c.getSubject().getPosition();
     *    var npc = c.getWorld().spawnNpc("test", pos.x, pos.y + 2, pos.z);
     *
     *    // This will output "true" as long as you have an NPC configured
     *    // in Mappet's NPC dashboard panel
     *    c.send(npc.getNpcId() === "test");
     * }</pre>
     */
    public String getNpcId();

    /**
     * Get NPC's state.
     *
     * <pre>{@code
     *    c.send(c.getSubject().getNpcState());
     * }</pre>
     */
    public String getNpcState();

    /**
     * Set NPC's state.
     *
     * <pre>{@code
     *    c.getSubject().setNpcState("default");
     * }</pre>
     *
     * @param stateId state ID
     */
    public void setNpcState(String stateId);

    /**
     * Switch this NPC to another template state without falling back to default.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     if (npc.setState("angry"))
     *     {
     *         c.send("NPC switched to angry state");
     *     }
     *     else
     *     {
     *         c.send("State 'angry' does not exist");
     *     }
     * }
     * }</pre>
     *
     * @param stateId ID of an existing template state
     * @return whether the state exists and was applied
     */
    public boolean setState(String stateId);

    /**
     * Set a morph on this NPC that is visible only to the given viewer.
     * Other players keep seeing the NPC's normal morph. The server-side NPC
     * isn't changed. The override is remembered on the server and reapplied
     * when the viewer reconnects, changes dimension or starts tracking this
     * NPC again. It is saved in the world and survives server restarts while
     * the NPC keeps its UUID. Changing the NPC's normal morph (for example
     * with {@code setMorph()} or by switching to a state with another morph)
     * clears the override. Passing null removes the override and restores the
     * NPC's normal morph for that viewer.
     *
     * <pre>{@code
     *    var npc = c.getSubject();
     *    var morph = mappet.createMorph('{Name:"blockbuster.fred"}');
     *    var viewer = c.getServer().getPlayer("Notch");
     *
     *    npc.setMorphVisibleTo(morph, viewer);
     *    npc.setMorphVisibleTo(null, viewer); // remove it for that viewer
     * }</pre>
     *
     * @param morph morph to show, or null to remove it for the viewer.
     * @param viewer player who should see this morph.
     */
    public void setMorphVisibleTo(AbstractMorph morph, IScriptPlayer viewer);

    /**
     * Set a morph on this NPC that is visible only to the given viewers.
     * Other players keep seeing the NPC's normal morph. The server-side NPC
     * isn't changed. The overrides are remembered on the server and reapplied
     * when a viewer reconnects, changes dimension or starts tracking this NPC
     * again. They are saved in the world and survive server restarts while the
     * NPC keeps its UUID. Changing the NPC's normal morph clears the
     * overrides. Passing null restores the NPC's normal morph for those
     * viewers.
     *
     * <pre>{@code
     *    var npc = c.getSubject();
     *    var morph = mappet.createMorph('{Name:"blockbuster.fred"}');
     *    var viewers = [c.getServer().getPlayer("Notch"), c.getServer().getPlayer("Steve")];
     *
     *    npc.setMorphVisibleTo(morph, viewers);
     *    npc.setMorphVisibleTo(null, viewers); // remove it for those viewers
     * }</pre>
     *
     * @param morph morph to show, or null to remove it for the viewers.
     * @param viewers players who should see this morph.
     */
    public void setMorphVisibleTo(AbstractMorph morph, List<IScriptPlayer> viewers);

    /**
     * Make NPC can pick up stuff.
     *
     * <pre>{@code
     *    c.getSubject().canPickUpLoot(true);
     * }</pre>
     *
     * @param canPickUpLoot true if NPC can pick up stuff, false otherwise
     */
    public void canPickUpLoot(boolean canPickUpLoot);

    /**
     * Make NPC follow a target.
     *
     * <pre>{@code
     *    c.getSubject().follow("@r");
     * }</pre>
     *
     * @param target Target to follow (can be a player name, @r)
     */
    public void follow(String target);

    /**
     * Returns the faction of the NPC as a string
     *
     * <pre>{@code
     * c.send(c.getSubject().getFaction())
     * }</pre>
     */
    public String getFaction();

    /**
     * Set the NPC's faction name (empty string clears the faction).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setFaction("guards");
     * }
     * }</pre>
     *
     * @param faction faction name, or an empty string to clear the faction
     */
    public void setFaction(String faction);

    /**
     * Whether this NPC is marked as unique (doesn't despawn).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     if (npc.isUnique())
     *     {
     *         c.send("This NPC is unique and does not despawn");
     *     }
     * }
     * }</pre>
     *
     * @return whether the NPC is unique
     */
    public boolean isUnique();

    /**
     * Set whether this NPC is unique.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setUnique(true);
     * }
     * }</pre>
     *
     * @param unique whether the NPC should be unique
     */
    public void setUnique(boolean unique);

    /**
     * Get the maximum health stored in the NPC state.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Max health: " + npc.getNpcMaxHealth());
     * }
     * }</pre>
     *
     * @return maximum health stored in the NPC state
     */
    public float getNpcMaxHealth();

    /**
     * Set the maximum health stored in the NPC state and apply it to the entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setNpcMaxHealth(40);
     * }
     * }</pre>
     *
     * @param hp new maximum health; values of 0 or less are ignored
     */
    public void setNpcMaxHealth(float hp);

    /**
     * Get the initial health stored in the NPC state.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Initial health: " + npc.getNpcHealth());
     * }
     * }</pre>
     *
     * @return initial health stored in the NPC state
     */
    public float getNpcHealth();

    /**
     * Set the initial health stored in the NPC state and update the entity's
     * current health (clamped to its maximum health).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setNpcHealth(20);
     * }
     * }</pre>
     *
     * @param health new health value, clamped to the NPC's maximum health
     */
    public void setNpcHealth(float health);

    /**
     * Get the regeneration delay in ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Regeneration delay: " + npc.getRegenDelay() + " ticks");
     * }
     * }</pre>
     *
     * @return regeneration delay in ticks
     */
    public int getRegenDelay();

    /**
     * Set the regeneration delay in ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setRegenDelay(60);
     * }
     * }</pre>
     *
     * @param ticks regeneration delay in ticks
     */
    public void setRegenDelay(int ticks);

    /**
     * Get how often the NPC regenerates one health point, in ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Regeneration frequency: " + npc.getRegenFrequency() + " ticks");
     * }
     * }</pre>
     *
     * @return regeneration frequency in ticks
     */
    public int getRegenFrequency();

    /**
     * Set how often the NPC regenerates one health point, in ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setRegenFrequency(20);
     * }
     * }</pre>
     *
     * @param ticks regeneration frequency in ticks
     */
    public void setRegenFrequency(int ticks);

    /**
     * Whether the NPC can use ranged weapons.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Can use ranged weapons: " + npc.canRanged());
     * }
     * }</pre>
     *
     * @return whether the NPC can use ranged weapons
     */
    public boolean canRanged();

    /**
     * Set whether the NPC can use ranged weapons.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setCanRanged(true);
     * }
     * }</pre>
     *
     * @param value whether the NPC can use ranged weapons
     */
    public void setCanRanged(boolean value);

    /**
     * Whether the NPC stays at its post position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Has post: " + npc.hasPost());
     * }
     * }</pre>
     *
     * @return whether the NPC stays at its post position
     */
    public boolean hasPost();

    /**
     * Set whether the NPC stays at its post position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setHasPost(true);
     * }
     * }</pre>
     *
     * @param value whether the NPC should stay at its post position
     */
    public void setHasPost(boolean value);

    /**
     * Get the NPC's post position, or null if none is set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var pos = npc.getPostPosition();
     *
     *     if (pos !== null)
     *     {
     *         c.send("Post at " + pos.x + ", " + pos.y + ", " + pos.z);
     *     }
     * }
     * }</pre>
     *
     * @return post position, or null if none is set
     */
    public ScriptVector getPostPosition();

    /**
     * Set the NPC's post position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var pos = npc.getPosition();
     *
     *     npc.setPostPosition(pos.x, pos.y, pos.z);
     * }
     * }</pre>
     *
     * @param x post X coordinate
     * @param y post Y coordinate
     * @param z post Z coordinate
     */
    public void setPostPosition(double x, double y, double z);

    /**
     * Get the radius around the post in which the NPC may wander.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Post radius: " + npc.getPostRadius());
     * }
     * }</pre>
     *
     * @return post radius in blocks
     */
    public float getPostRadius();

    /**
     * Set the radius around the post in which the NPC may wander.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setPostRadius(8);
     * }
     * }</pre>
     *
     * @param radius new post radius in blocks
     */
    public void setPostRadius(float radius);

    /**
     * Get the distance after which the NPC falls back to its post or patrol.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Fallback distance: " + npc.getFallback());
     * }
     * }</pre>
     *
     * @return fallback distance in blocks
     */
    public float getFallback();

    /**
     * Set the distance after which the NPC falls back to its post or patrol.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setFallback(32);
     * }
     * }</pre>
     *
     * @param distance new fallback distance in blocks
     */
    public void setFallback(float distance);

    /**
     * Whether patrol points should be looped instead of ping-ponged.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Patrol loops: " + npc.isPatrolCirculate());
     * }
     * }</pre>
     *
     * @return whether patrol points are looped instead of ping-ponged
     */
    public boolean isPatrolCirculate();

    /**
     * Set whether patrol points should be looped.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setPatrolCirculate(true);
     * }
     * }</pre>
     *
     * @param circulate whether patrol points should loop
     */
    public void setPatrolCirculate(boolean circulate);

    /**
     * Get the NPC's sight angle in degrees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Sight angle: " + npc.getSightRadius() + " degrees");
     * }
     * }</pre>
     *
     * @return sight angle in degrees
     */
    public float getSightRadius();

    /**
     * Set the NPC's sight angle in degrees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setSightRadius(180);
     * }
     * }</pre>
     *
     * @param angle new sight angle in degrees
     */
    public void setSightRadius(float angle);

    /**
     * Get the health threshold below which the NPC flees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Flees below health: " + npc.getFlee());
     * }
     * }</pre>
     *
     * @return health threshold below which the NPC flees
     */
    public float getFlee();

    /**
     * Set the health threshold below which the NPC flees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setFlee(10);
     * }
     * }</pre>
     *
     * @param health new flee health threshold
     */
    public void setFlee(float health);

    /**
     * Whether the NPC always wanders.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Always wanders: " + npc.doesAlwaysWander());
     * }
     * }</pre>
     *
     * @return whether the NPC always wanders
     */
    public boolean doesAlwaysWander();

    /**
     * Set whether the NPC always wanders.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setAlwaysWander(true);
     * }
     * }</pre>
     *
     * @param value whether the NPC should always wander
     */
    public void setAlwaysWander(boolean value);

    /**
     * Whether the NPC can fly.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Can fly: " + npc.canFly());
     * }
     * }</pre>
     *
     * @return whether the NPC can fly
     */
    public boolean canFly();

    /**
     * Set whether the NPC can fly.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setCanFly(true);
     * }
     * }</pre>
     *
     * @param value whether the NPC can fly
     */
    public void setCanFly(boolean value);

    /**
     * Set the minimum and maximum flight heights.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setCanFly(true);
     *     npc.setFlightHeight(10, 30);
     * }
     * }</pre>
     *
     * @param min minimum flight height
     * @param max maximum flight height
     */
    public void setFlightHeight(float min, float max);

    /**
     * Get the minimum flight height.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Minimum flight height: " + npc.getFlightMinHeight());
     * }
     * }</pre>
     *
     * @return minimum flight height
     */
    public float getFlightMinHeight();

    /**
     * Get the maximum flight height.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Maximum flight height: " + npc.getFlightMaxHeight());
     * }
     * }</pre>
     *
     * @return maximum flight height
     */
    public float getFlightMaxHeight();

    /**
     * Whether the NPC ignores gravity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Ignores gravity: " + npc.hasNoGravity());
     * }
     * }</pre>
     *
     * @return whether the NPC ignores gravity
     */
    public boolean hasNoGravity();

    /**
     * Set whether the NPC ignores gravity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setHasNoGravity(true);
     * }
     * }</pre>
     *
     * @param value whether the NPC should ignore gravity
     */
    public void setHasNoGravity(boolean value);

    /**
     * Add an item drop with the given chance (0..1).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var diamond = mappet.createItem("minecraft:diamond");
     *
     *     npc.addDrop(diamond, 0.5);
     * }
     * }</pre>
     *
     * @param stack item stack to drop
     * @param chance drop chance from 0 to 1
     */
    public void addDrop(IScriptItemStack stack, float chance);

    /**
     * Remove all configured item drops.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.clearDrops();
     * }
     * }</pre>
     */
    public void clearDrops();

    /**
     * Whether the NPC respawns after death.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Respawns after death: " + npc.doesRespawn());
     * }
     * }</pre>
     *
     * @return whether the NPC respawns after death
     */
    public boolean doesRespawn();

    /**
     * Set whether the NPC respawns after death.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setRespawn(true);
     * }
     * }</pre>
     *
     * @param value whether the NPC should respawn after death
     */
    public void setRespawn(boolean value);

    /**
     * Get the respawn delay in ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Respawn delay: " + npc.getRespawnDelay() + " ticks");
     * }
     * }</pre>
     *
     * @return respawn delay in ticks
     */
    public int getRespawnDelay();

    /**
     * Set the respawn delay in ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setRespawnDelay(100);
     * }
     * }</pre>
     *
     * @param ticks respawn delay in ticks
     */
    public void setRespawnDelay(int ticks);

    /**
     * Whether the NPC respawns at fixed coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Respawns at fixed coordinates: " + npc.doesRespawnOnCoordinates());
     * }
     * }</pre>
     *
     * @return whether the NPC respawns at fixed coordinates
     */
    public boolean doesRespawnOnCoordinates();

    /**
     * Set whether the NPC respawns at fixed coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setRespawnOnCoordinates(true);
     * }
     * }</pre>
     *
     * @param value whether the NPC should respawn at fixed coordinates
     */
    public void setRespawnOnCoordinates(boolean value);

    /**
     * Get the configured respawn X coordinate.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Respawn X: " + npc.getRespawnPosX());
     * }
     * }</pre>
     *
     * @return configured respawn X coordinate
     */
    public double getRespawnPosX();

    /**
     * Set the respawn X coordinate.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setRespawnPosX(100.5);
     * }
     * }</pre>
     *
     * @param x new respawn X coordinate
     */
    public void setRespawnPosX(double x);

    /**
     * Get the configured respawn Y coordinate.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Respawn Y: " + npc.getRespawnPosY());
     * }
     * }</pre>
     *
     * @return configured respawn Y coordinate
     */
    public double getRespawnPosY();

    /**
     * Set the respawn Y coordinate.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setRespawnPosY(64);
     * }
     * }</pre>
     *
     * @param y new respawn Y coordinate
     */
    public void setRespawnPosY(double y);

    /**
     * Get the configured respawn Z coordinate.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Respawn Z: " + npc.getRespawnPosZ());
     * }
     * }</pre>
     *
     * @return configured respawn Z coordinate
     */
    public double getRespawnPosZ();

    /**
     * Set the respawn Z coordinate.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setRespawnPosZ(-200.5);
     * }
     * }</pre>
     *
     * @param z new respawn Z coordinate
     */
    public void setRespawnPosZ(double z);

    /**
     * Get the configured respawn position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var pos = npc.getRespawnPosition();
     *
     *     c.send("Respawn at " + pos.x + ", " + pos.y + ", " + pos.z);
     * }
     * }</pre>
     *
     * @return configured respawn position
     */
    public ScriptVector getRespawnPosition();

    /**
     * Set the respawn position and enable respawning on coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var pos = npc.getPosition();
     *
     *     npc.setRespawnPosition(pos.x, pos.y, pos.z);
     * }
     * }</pre>
     *
     * @param x respawn X coordinate
     * @param y respawn Y coordinate
     * @param z respawn Z coordinate
     */
    public void setRespawnPosition(double x, double y, double z);

    /**
     * Clear the respawn position and disable respawning on coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.clearRespawnPosition();
     * }
     * }</pre>
     */
    public void clearRespawnPosition();

    /**
     * Whether the NPC keeps its UUID when respawning.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     c.send("Saves UUID on respawn: " + npc.doesRespawnSaveUuid());
     * }
     * }</pre>
     *
     * @return whether the NPC keeps its UUID when respawning
     */
    public boolean doesRespawnSaveUuid();

    /**
     * Set whether the NPC keeps its UUID when respawning.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.setRespawnSaveUuid(true);
     * }
     * }</pre>
     *
     * @param value whether the NPC should keep its UUID when respawning
     */
    public void setRespawnSaveUuid(boolean value);

    /**
     * Get the full serialized NPC state as NBT.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var data = npc.getStateData();
     *
     *     c.send("State NBT: " + data.stringify());
     * }
     * }</pre>
     *
     * @return serialized NPC state as NBT
     */
    public INBTCompound getStateData();

    /**
     * Replace the NPC state from serialized NBT and apply it to the entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var data = npc.getStateData();
     *
     *     data.setBoolean("Invincible", true);
     *     npc.setStateData(data);
     * }
     * }</pre>
     *
     * @param data serialized NPC state to apply
     */
    public void setStateData(INBTCompound data);

    /**
     * Sets whether the NPC can be steered.
     *
     * <pre>{@code
     * c.getSubject().setCanBeSteered(true);
     * }</pre>
     */
    public void setCanBeSteered(boolean enabled);

    /**
     * Checks if the NPC can be steered.
     *
     * <pre>{@code
     * c.getSubject().canBeSteered();
     * }</pre>
     */
    public boolean canBeSteered();

    /**
     * Sets the steering offset for the NPC.
     *
     * <pre>{@code
     * c.getSubject().setSteeringOffset(index, x, y, z);
     * }</pre>
     */
    public void setSteeringOffset(int index, float x, float y, float z);

    /**
     * Gets the steering offset of the NPC.
     *
     * <pre>{@code
     * c.getSubject().addSteeringOffset(x, y, z);
     * }</pre>
     */
    public void addSteeringOffset(float x, float y, float z);

    /**
     * Gets the steering offset of the NPC.
     *
     * <pre>{@code
     * c.getSubject().getSteeringOffsets().forEach((offset) -> {
     *     c.send(offset.x + ", " + offset.y + ", " + offset.z);
     * });
     * }</pre>
     */
    public List<ScriptVector> getSteeringOffsets();

    /**
     * Sets the speed of the NPC.
     *
     * <pre>{@code
     * c.getSubject().setNpcSpeed(speed);
     * }</pre>
     */
    public void setNpcSpeed(float speed);

    /**
     * Gets the speed of the NPC.
     *
     * <pre>{@code
     * c.getSubject().getNpcSpeed();
     * }</pre>
     */
    public float getNpcSpeed();

    /**
     * Sets the jump power of the NPC.
     *
     * <pre>{@code
     * c.getSubject().setJumpPower(jumpHeight);
     * }</pre>
     */
    public void setJumpPower(float jumpHeight);

    /**
     * Gets the jump power of the NPC.
     *
     * <pre>{@code
     * c.getSubject().getjumpPower();
     * }</pre>
     */
    public float getJumpPower();

    /**
     * Sets whether the NPC is invincible.
     *
     * <pre>{@code
     * c.getSubject().setInvincible(true);
     * }</pre>
     */
    public void setInvincible(boolean invincible);

    /**
     * Checks if the NPC is invincible.
     *
     * <pre>{@code
     * c.getSubject().isInvincible();
     * }</pre>
     */
    public boolean isInvincible();

    /**
     * Sets whether the NPC can swim.
     *
     * <pre>{@code
     * c.getSubject().setCanSwim(true);
     * }</pre>
     */
    public void setCanSwim(boolean canSwim);

    /**
     * Checks if the NPC can swim.
     *
     * <pre>{@code
     * c.getSubject().canSwim();
     * }</pre>
     */
    public boolean canSwim();

    /**
     * Sets whether the NPC is immovable.
     *
     * <pre>{@code
     * c.getSubject().setImmovable(true);
     * }</pre>
     */
    public void setImmovable(boolean immovable);

    /**
     * Checks if the NPC is immovable.
     *
     * <pre>{@code
     * c.getSubject().isImmovable();
     * }</pre>
     */
    public boolean isImmovable();

    /**
     * Sets the shadow size of the NPC.
     *
     * <pre>{@code
     * c.getSubject().setShadowSize(0.8);
     * }</pre>
     *
     * @param size the new shadow size for the NPC.
     */
    public void setShadowSize(float size);

    /**
     * Gets the shadow size of the NPC.
     *
     * <pre>{@code
     * var size = c.getSubject().getShadowSize();
     * }</pre>
     *
     * @return the shadow size of the NPC.
     */
    public float getShadowSize();

    /**
     * Sets the XP value of the NPC.
     *
     * <pre>{@code
     * c.getSubject().setXpValue(10);
     * }</pre>
     *
     * @param xp the new XP value for the NPC.
     * @return the new XP value.
     */
    public float setXpValue(int xp);

    /**
     * Gets the XP value of the NPC.
     *
     * <pre>{@code
     * var xp = c.getSubject().getXpValue();
     * }</pre>
     *
     * @return the XP value of the NPC.
     */
    public int getXpValue();

    /**
     * Gets the path distance of the NPC. Also determines the NPC's sight radius of "look at player" option.
     *
     * <pre>{@code
     * var distance = c.getSubject().getPathDistance();
     * }</pre>
     *
     * @return the path distance of the NPC.
     */
    public float getPathDistance();

    /**
     * Sets the path distance of the NPC. Also determines the NPC's sight radius of "look at player" option.
     *
     * <pre>{@code
     * c.getSubject().setPathDistance(10);
     * }</pre>
     *
     * @param sightRadius the new path distance for the NPC.
     */
    public void setPathDistance(float sightRadius);

    /**
     * Sets the attack range of the NPC.
     *
     * <pre>{@code
     * c.getSubject().setAttackRange(5);
     * }</pre>
     *
     * @param sightDistance the new attack range for the NPC.
     */
    public void setAttackRange(float sightDistance);

    /**
     * Gets the attack range of the NPC.
     *
     * <pre>{@code
     * var range = c.getSubject().getAttackRange();
     * }</pre>
     *
     * @return the attack range of the NPC.
     */
    public float getAttackRange();

    /**
     * Sets the killable status of the NPC.
     * If false, then NPCs can be killed only by a command.
     * Regardless of the state, killable allows to make this NPC damaged
     * until 0 health.
     *
     * <pre>{@code
     * c.getSubject().setKillable(true);
     * }</pre>
     *
     * @param killable the new killable status for the NPC.
     */
    public void setKillable(boolean killable);

    /**
     * Gets the killable status of the NPC.
     * If false, then NPCs can be killed only by a command.
     * Regardless of the state, killable allows to make this NPC damaged
     * until 0 health.
     *
     * <pre>{@code
     * var isKillable = c.getSubject().isKillable();
     * }</pre>
     *
     * @return true if the NPC is killable, false otherwise.
     */
    public boolean isKillable();

    /**
     * Gets the burnable status of the NPC.
     *
     * <pre>{@code
     * var canGetBurned = c.getSubject().canGetBurned();
     * }</pre>
     *
     * @return true if the NPC can get burned, false otherwise.
     */
    public boolean canGetBurned();

    /**
     * Sets the burnable status of the NPC.
     *
     * <pre>{@code
     * c.getSubject().canGetBurned(true);
     * }</pre>
     *
     * @param canGetBurned the new burnable status for the NPC.
     */
    public void canGetBurned(boolean canGetBurned);

    /**
     * Gets the status if the NPC can take fall damage.
     *
     * <pre>{@code
     * var canFallDamage = c.getSubject().canFallDamage();
     * }</pre>
     *
     * @return true if the NPC can take fall damage, false otherwise.
     */
    public boolean canFallDamage();

    /**
     * Sets the status if the NPC can take fall damage.
     *
     * <pre>{@code
     * c.getSubject().canFallDamage(true);
     * }</pre>
     *
     * @param canFallDamage the new status for the NPC's fall damage.
     */
    public void canFallDamage(boolean canFallDamage);

    /**
     * Gets the damage strength points of the NPC.
     *
     * <pre>{@code
     * var damage = c.getSubject().getDamage();
     * }</pre>
     *
     * @return the damage of the NPC.
     */
    public float getDamage();

    /**
     * Sets the damage strength points of the NPC.
     *
     * <pre>{@code
     * c.getSubject().setDamage(10);
     * }</pre>
     *
     * @param damage the new damage for the NPC.
     */
    public void setDamage(float damage);

    /**
     * Gets the damage delay of the NPC.
     *
     * <pre>{@code
     * var delay = c.getSubject().getDamageDelay();
     * }</pre>
     *
     * @return the damage delay of the NPC.
     */
    public int getDamageDelay();

    /**
     * Sets the damage delay of the NPC.
     *
     * <pre>{@code
     * c.getSubject().setDamageDelay(5);
     * }</pre>
     *
     * @param damageDelay the new damage delay for the NPC.
     */
    public void setDamageDelay(int damageDelay);

    /**
     * Gets the wandering status of the NPC.
     *
     * <pre>{@code
     * var doesWander = c.getSubject().doesWander();
     * }</pre>
     *
     * @return true if the NPC wanders, false otherwise.
     */
    public boolean doesWander();

    /**
     * Sets the wandering status of the NPC.
     *
     * <pre>{@code
     * c.getSubject().setWander(true);
     * }</pre>
     *
     * @param wander the new wandering status for the NPC.
     */
    public void setWander(boolean wander);

    /**
     * Gets the status of the NPC's idle look around behavior.
     *
     * <pre>{@code
     * var doesLookAround = c.getSubject().doesLookAround();
     * }</pre>
     *
     * @return true if the NPC looks around while idle, false otherwise.
     */
    public boolean doesLookAround();

    /**
     * Sets the status of the NPC's idle look around behavior.
     *
     * <pre>{@code
     * c.getSubject().setLookAround(true);
     * }</pre>
     *
     * @param lookAround the new idle look around status for the NPC.
     */
    public void setLookAround(boolean lookAround);

    /**
     * Gets the status of the NPC's behavior to look at the player.
     *
     * <pre>{@code
     * var doesLookAtPlayer = c.getSubject().doesLookAtPlayer();
     * }</pre>
     *
     * @return true if the NPC looks at the player, false otherwise.
     */
    public boolean doesLookAtPlayer();

    /**
     * Sets the status of the NPC's behavior to look at the player.
     *
     * <pre>{@code
     * c.getSubject().setLookAtPlayer(true);
     * }</pre>
     *
     * @param lookAtPlayer the new status for the NPC's behavior to look at the player.
     */
    public void setLookAtPlayer(boolean lookAtPlayer);

    /* Triggers */

    /**
     * Adds a patrol point to this Mappet NPC's configured patrol route.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *
     *     npc.addPatrolPoint(100, 64, 200);
     * }
     * }</pre>
     *
     * @param x patrol point X coordinate
     * @param y patrol point Y coordinate
     * @param z patrol point Z coordinate
     */
    public void addPatrolPoint(int x, int y, int z);

    /**
     * Removes a patrol point at a certain indext from the NPC.
     *
     * <pre>{@code
     * c.getSubject().removePatrolPoint(0);
     * }</pre>
     *
     * @param index index of the patrol point to be removed
     */
    public void removePatrolPoint(int index);

    /**
     * Removes a patrol point at a certain position from the NPC.
     *
     * <pre>{@code
     * var npc = c.getSubject();
     * var pos = npc.getPosition();
     * npc.removePatrolPoint(pos.x, pos.y, pos.z);
     * }</pre>
     *
     * @param x x coordinate
     * @param y y coordinate
     * @param z z coordinate
     */
    public void removePatrolPoint(int x, int y, int z);

    /**
     * Removes all NPC's patrol points.
     *
     * <pre>{@code
     * c.getSubject().clearPatrolPoints();
     * }</pre>
     */
    public void clearPatrolPoints();

    /**
     * Set a patrol point and its trigger at the given index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var block = factory.createCommandTriggerBlock();
     *
     *     block.setString("say Reached the patrol point!");
     *     trigger.add(block);
     *     npc.setPatrolPoint(0, 100, 64, 200, trigger);
     * }
     * }</pre>
     *
     * @param index zero-based patrol point index
     * @param x patrol point X coordinate
     * @param y patrol point Y coordinate
     * @param z patrol point Z coordinate
     * @param trigger trigger executed at the point, or null to clear it
     */
    public void setPatrolPoint(int index, int x, int y, int z, IScriptTrigger trigger);

    /**
     * Get a patrol point at the given index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var point = npc.getPatrolPoint(0);
     *
     *     c.send("First patrol point: " + point.x + ", " + point.y + ", " + point.z);
     * }
     * }</pre>
     *
     * @param index zero-based patrol point index
     * @return patrol point coordinates
     */
    public ScriptVector getPatrolPoint(int index);

    /**
     * Get the trigger attached to a patrol point.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var trigger = npc.getPatrolTrigger(0);
     *
     *     c.send("Patrol trigger blocks: " + trigger.size());
     * }
     * }</pre>
     *
     * @param index zero-based patrol point index
     * @return trigger attached to the patrol point
     */
    public IScriptTrigger getPatrolTrigger(int index);

    /**
     * Get the initialization trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var trigger = npc.getInitializationTrigger();
     *
     *     c.send("Initialization trigger blocks: " + trigger.size());
     * }
     * }</pre>
     *
     * @return initialization trigger
     */
    public IScriptTrigger getInitializationTrigger();

    /**
     * Set the initialization trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var block = factory.createCommandTriggerBlock();
     *
     *     block.setString("say NPC initialized!");
     *     trigger.add(block);
     *     npc.setInitializationTrigger(trigger);
     * }
     * }</pre>
     *
     * @param trigger trigger to run on initialization, or null to clear it
     */
    public void setInitializationTrigger(IScriptTrigger trigger);

    /**
     * Get the interaction trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var trigger = npc.getInteractionTrigger();
     *
     *     c.send("Interaction trigger blocks: " + trigger.size());
     * }
     * }</pre>
     *
     * @return interaction trigger
     */
    public IScriptTrigger getInteractionTrigger();

    /**
     * Set the interaction trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var block = factory.createCommandTriggerBlock();
     *
     *     block.setString("say You interacted with me!");
     *     trigger.add(block);
     *     npc.setInteractionTrigger(trigger);
     * }
     * }</pre>
     *
     * @param trigger trigger to run on interaction, or null to clear it
     */
    public void setInteractionTrigger(IScriptTrigger trigger);

    /**
     * Get the damaged trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var trigger = npc.getDamagedTrigger();
     *
     *     c.send("Damaged trigger blocks: " + trigger.size());
     * }
     * }</pre>
     *
     * @return damaged trigger
     */
    public IScriptTrigger getDamagedTrigger();

    /**
     * Set the damaged trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var block = factory.createCommandTriggerBlock();
     *
     *     block.setString("say Ouch!");
     *     trigger.add(block);
     *     npc.setDamagedTrigger(trigger);
     * }
     * }</pre>
     *
     * @param trigger trigger to run when the NPC is damaged, or null to clear it
     */
    public void setDamagedTrigger(IScriptTrigger trigger);

    /**
     * Get the death trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var trigger = npc.getDeathTrigger();
     *
     *     c.send("Death trigger blocks: " + trigger.size());
     * }
     * }</pre>
     *
     * @return death trigger
     */
    public IScriptTrigger getDeathTrigger();

    /**
     * Set the death trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var block = factory.createCommandTriggerBlock();
     *
     *     block.setString("say I will be back!");
     *     trigger.add(block);
     *     npc.setDeathTrigger(trigger);
     * }
     * }</pre>
     *
     * @param trigger trigger to run when the NPC dies, or null to clear it
     */
    public void setDeathTrigger(IScriptTrigger trigger);

    /**
     * Get the tick trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var trigger = npc.getTickTrigger();
     *
     *     c.send("Tick trigger blocks: " + trigger.size());
     * }
     * }</pre>
     *
     * @return tick trigger
     */
    public IScriptTrigger getTickTrigger();

    /**
     * Set the tick trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var block = factory.createScriptTriggerBlock();
     *
     *     block.setString("npc_tick.js");
     *     block.setFunction("main");
     *     trigger.add(block);
     *     npc.setTickTrigger(trigger);
     * }
     * }</pre>
     *
     * @param trigger trigger to run every tick, or null to clear it
     */
    public void setTickTrigger(IScriptTrigger trigger);

    /**
     * Get the target trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var trigger = npc.getTargetTrigger();
     *
     *     c.send("Target trigger blocks: " + trigger.size());
     * }
     * }</pre>
     *
     * @return target trigger
     */
    public IScriptTrigger getTargetTrigger();

    /**
     * Set the target trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var block = factory.createCommandTriggerBlock();
     *
     *     block.setString("say Found a target!");
     *     trigger.add(block);
     *     npc.setTargetTrigger(trigger);
     * }
     * }</pre>
     *
     * @param trigger trigger to run when the NPC acquires a target, or null to clear it
     */
    public void setTargetTrigger(IScriptTrigger trigger);

    /**
     * Get the collision trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var trigger = npc.getCollisionTrigger();
     *
     *     c.send("Collision trigger blocks: " + trigger.size());
     * }
     * }</pre>
     *
     * @return collision trigger
     */
    public IScriptTrigger getCollisionTrigger();

    /**
     * Set the collision trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var block = factory.createCommandTriggerBlock();
     *
     *     block.setString("say Hey, watch where you walk!");
     *     trigger.add(block);
     *     npc.setCollisionTrigger(trigger);
     * }
     * }</pre>
     *
     * @param trigger trigger to run on entity collision, or null to clear it
     */
    public void setCollisionTrigger(IScriptTrigger trigger);

    /**
     * Get the respawn trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var trigger = npc.getRespawnTrigger();
     *
     *     c.send("Respawn trigger blocks: " + trigger.size());
     * }
     * }</pre>
     *
     * @return respawn trigger
     */
    public IScriptTrigger getRespawnTrigger();

    /**
     * Set the respawn trigger.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = c.getSubject();
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var block = factory.createCommandTriggerBlock();
     *
     *     block.setString("say I have returned!");
     *     trigger.add(block);
     *     npc.setRespawnTrigger(trigger);
     * }
     * }</pre>
     *
     * @param trigger trigger to run when the NPC respawns, or null to clear it
     */
    public void setRespawnTrigger(IScriptTrigger trigger);
}
