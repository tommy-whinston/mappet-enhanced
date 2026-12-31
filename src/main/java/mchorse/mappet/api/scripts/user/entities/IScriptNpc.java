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

    /** Switch this NPC to another template state without falling back to default. */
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
     */
    public void setFaction(String faction);

    /**
     * Whether this NPC is marked as unique (doesn't despawn).
     */
    public boolean isUnique();

    /**
     * Set whether this NPC is unique.
     */
    public void setUnique(boolean unique);

    /**
     * Get the maximum health stored in the NPC state.
     */
    public float getNpcMaxHealth();

    /**
     * Set the maximum health stored in the NPC state and apply it to the entity.
     */
    public void setNpcMaxHealth(float hp);

    /**
     * Get the initial health stored in the NPC state.
     */
    public float getNpcHealth();

    /**
     * Set the initial health stored in the NPC state and update the entity's
     * current health (clamped to its maximum health).
     */
    public void setNpcHealth(float health);

    /**
     * Get the regeneration delay in ticks.
     */
    public int getRegenDelay();

    /**
     * Set the regeneration delay in ticks.
     */
    public void setRegenDelay(int ticks);

    /**
     * Get how often the NPC regenerates one health point, in ticks.
     */
    public int getRegenFrequency();

    /**
     * Set how often the NPC regenerates one health point, in ticks.
     */
    public void setRegenFrequency(int ticks);

    /**
     * Whether the NPC can use ranged weapons.
     */
    public boolean canRanged();

    /**
     * Set whether the NPC can use ranged weapons.
     */
    public void setCanRanged(boolean value);

    /**
     * Whether the NPC stays at its post position.
     */
    public boolean hasPost();

    /**
     * Set whether the NPC stays at its post position.
     */
    public void setHasPost(boolean value);

    /**
     * Get the NPC's post position, or null if none is set.
     */
    public ScriptVector getPostPosition();

    /**
     * Set the NPC's post position.
     */
    public void setPostPosition(double x, double y, double z);

    /**
     * Get the radius around the post in which the NPC may wander.
     */
    public float getPostRadius();

    /**
     * Set the radius around the post in which the NPC may wander.
     */
    public void setPostRadius(float radius);

    /**
     * Get the distance after which the NPC falls back to its post or patrol.
     */
    public float getFallback();

    /**
     * Set the distance after which the NPC falls back to its post or patrol.
     */
    public void setFallback(float distance);

    /**
     * Whether patrol points should be looped instead of ping-ponged.
     */
    public boolean isPatrolCirculate();

    /**
     * Set whether patrol points should be looped.
     */
    public void setPatrolCirculate(boolean circulate);

    /**
     * Get the NPC's sight angle in degrees.
     */
    public float getSightRadius();

    /**
     * Set the NPC's sight angle in degrees.
     */
    public void setSightRadius(float angle);

    /**
     * Get the health threshold below which the NPC flees.
     */
    public float getFlee();

    /**
     * Set the health threshold below which the NPC flees.
     */
    public void setFlee(float health);

    /**
     * Whether the NPC always wanders.
     */
    public boolean doesAlwaysWander();

    /**
     * Set whether the NPC always wanders.
     */
    public void setAlwaysWander(boolean value);

    /**
     * Whether the NPC can fly.
     */
    public boolean canFly();

    /**
     * Set whether the NPC can fly.
     */
    public void setCanFly(boolean value);

    /**
     * Set the minimum and maximum flight heights.
     */
    public void setFlightHeight(float min, float max);

    /**
     * Get the minimum flight height.
     */
    public float getFlightMinHeight();

    /**
     * Get the maximum flight height.
     */
    public float getFlightMaxHeight();

    /**
     * Whether the NPC is affected by gravity.
     */
    public boolean hasNoGravity();

    /**
     * Set whether the NPC ignores gravity.
     */
    public void setHasNoGravity(boolean value);

    /**
     * Add an item drop with the given chance (0..1).
     */
    public void addDrop(IScriptItemStack stack, float chance);

    /**
     * Remove all configured item drops.
     */
    public void clearDrops();

    /**
     * Whether the NPC respawns after death.
     */
    public boolean doesRespawn();

    /**
     * Set whether the NPC respawns after death.
     */
    public void setRespawn(boolean value);

    /**
     * Get the respawn delay in ticks.
     */
    public int getRespawnDelay();

    /**
     * Set the respawn delay in ticks.
     */
    public void setRespawnDelay(int ticks);

    /**
     * Whether the NPC respawns at fixed coordinates.
     */
    public boolean doesRespawnOnCoordinates();

    /**
     * Set whether the NPC respawns at fixed coordinates.
     */
    public void setRespawnOnCoordinates(boolean value);

    /**
     * Get the configured respawn X coordinate.
     */
    public double getRespawnPosX();

    /**
     * Set the respawn X coordinate.
     */
    public void setRespawnPosX(double x);

    /**
     * Get the configured respawn Y coordinate.
     */
    public double getRespawnPosY();

    /**
     * Set the respawn Y coordinate.
     */
    public void setRespawnPosY(double y);

    /**
     * Get the configured respawn Z coordinate.
     */
    public double getRespawnPosZ();

    /**
     * Set the respawn Z coordinate.
     */
    public void setRespawnPosZ(double z);

    /**
     * Get the configured respawn position.
     */
    public ScriptVector getRespawnPosition();

    /**
     * Set the respawn position and enable respawning on coordinates.
     */
    public void setRespawnPosition(double x, double y, double z);

    /**
     * Clear the respawn position and disable respawning on coordinates.
     */
    public void clearRespawnPosition();

    /**
     * Whether the NPC keeps its UUID when respawning.
     */
    public boolean doesRespawnSaveUuid();

    /**
     * Set whether the NPC keeps its UUID when respawning.
     */
    public void setRespawnSaveUuid(boolean value);

    /**
     * Get the full serialized NPC state as NBT.
     */
    public INBTCompound getStateData();

    /**
     * Replace the NPC state from serialized NBT and apply it to the entity.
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

    /** Adds a patrol point to this Mappet NPC's configured patrol route. */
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

    /** Set a patrol point and its trigger at the given index. */
    public void setPatrolPoint(int index, int x, int y, int z, IScriptTrigger trigger);

    /** Get a patrol point at the given index. */
    public ScriptVector getPatrolPoint(int index);

    /** Get the trigger attached to a patrol point. */
    public IScriptTrigger getPatrolTrigger(int index);

    /** Get the initialization trigger. */
    public IScriptTrigger getInitializationTrigger();

    /** Set the initialization trigger. */
    public void setInitializationTrigger(IScriptTrigger trigger);

    /** Get the interaction trigger. */
    public IScriptTrigger getInteractionTrigger();

    /** Set the interaction trigger. */
    public void setInteractionTrigger(IScriptTrigger trigger);

    /** Get the damaged trigger. */
    public IScriptTrigger getDamagedTrigger();

    /** Set the damaged trigger. */
    public void setDamagedTrigger(IScriptTrigger trigger);

    /** Get the death trigger. */
    public IScriptTrigger getDeathTrigger();

    /** Set the death trigger. */
    public void setDeathTrigger(IScriptTrigger trigger);

    /** Get the tick trigger. */
    public IScriptTrigger getTickTrigger();

    /** Set the tick trigger. */
    public void setTickTrigger(IScriptTrigger trigger);

    /** Get the target trigger. */
    public IScriptTrigger getTargetTrigger();

    /** Set the target trigger. */
    public void setTargetTrigger(IScriptTrigger trigger);

    /** Get the collision trigger. */
    public IScriptTrigger getCollisionTrigger();

    /** Set the collision trigger. */
    public void setCollisionTrigger(IScriptTrigger trigger);

    /** Get the respawn trigger. */
    public IScriptTrigger getRespawnTrigger();

    /** Set the respawn trigger. */
    public void setRespawnTrigger(IScriptTrigger trigger);
}
