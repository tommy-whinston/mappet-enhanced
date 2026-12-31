package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.data.ScriptBox;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.entity.Entity;

import java.util.List;

/**
 * Client-safe view of an entity that the client currently knows about.
 *
 * <p>The client only receives entities within its tracking range. This wrapper
 * exposes local entity state and local-only changes; it never sends anything to
 * the server.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var player = c.getPlayer();
 *     var pos = player.getPosition();
 *     var entities = c.getWorld().getEntitiesInRadius(pos.x, pos.y, pos.z, 10);
 *
 *     c.send("Local player: " + player.getName() + " at " + pos.x + ", " + pos.y + ", " + pos.z);
 *
 *     for (var i = 0; i < entities.size(); i++)
 *     {
 *         var entity = entities.get(i);
 *
 *         if (entity.isLivingBase() && !entity.isPlayer())
 *         {
 *             // Highlight nearby mobs locally (client-side only)
 *             entity.setGlowing(true);
 *             c.send("Glowing " + entity.getEntityId() + " with " + entity.getHp() + " HP");
 *         }
 *     }
 * }
 * }</pre>
 */
public interface IScriptEntity
{
    /**
     * Direct Minecraft entity instance. <b>BEWARE:</b> you need to know the Yarn
     * mappings in order to directly call methods on this instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var mcEntity = c.getSubject().getMinecraftEntity();
     *
     *     c.send("Entity X: " + mcEntity.getX());
     * }
     * }</pre>
     */
    Entity getMinecraftEntity();

    /**
     * World in which this entity currently is.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var world = c.getSubject().getWorld();
     *
     *     c.send("Current dimension: " + world.getDimensionId());
     * }
     * }</pre>
     */
    IScriptWorld getWorld();

    /**
     * Entity UUID as a string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var uuid = c.getSubject().getUniqueId();
     *
     *     c.send("Entity UUID: " + uuid);
     * }
     * }</pre>
     */
    String getUniqueId();

    /**
     * Entity display name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getPlayer();
     *
     *     c.send("Player name: " + entity.getName());
     * }
     * }</pre>
     */
    String getName();

    /**
     * Registry ID of the entity type, e.g. {@code minecraft:zombie}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("Entity type: " + entity.getEntityId());
     * }
     * }</pre>
     */
    String getEntityId();

    /**
     * Entity position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *
     *     c.send("Position: " + pos.x + ", " + pos.y + ", " + pos.z);
     * }
     * }</pre>
     */
    ScriptVector getPosition();

    /**
     * Local-only teleport.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *     var pos = entity.getPosition();
     *
     *     // Move the entity locally (the server is not notified)
     *     entity.setPosition(pos.x, pos.y + 5, pos.z);
     * }
     * }</pre>
     */
    void setPosition(double x, double y, double z);

    /**
     * Entity motion.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var motion = c.getSubject().getMotion();
     *
     *     c.send("Motion: " + motion.x + ", " + motion.y + ", " + motion.z);
     * }
     * }</pre>
     */
    ScriptVector getMotion();

    /**
     * Local-only motion change.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *     var motion = entity.getMotion();
     *
     *     // Launch the entity upwards (client-side only)
     *     entity.setMotion(motion.x, 0.5, motion.z);
     * }
     * }</pre>
     */
    void setMotion(double x, double y, double z);

    /**
     * Pitch, yaw and head yaw.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var rot = c.getSubject().getRotations();
     *
     *     c.send("Pitch: " + rot.x + ", yaw: " + rot.y + ", head yaw: " + rot.z);
     * }
     * }</pre>
     */
    ScriptVector getRotations();

    /**
     * Local-only rotation change.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Rotate the entity locally to look slightly down
     *     c.getSubject().setRotations(15, 90, 90);
     * }
     * }</pre>
     */
    void setRotations(float pitch, float yaw, float yawHead);

    /**
     * Get the entity's vertical rotation (pitch) in degrees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Pitch: " + c.getSubject().getPitch() + " degrees");
     * }
     * }</pre>
     */
    float getPitch();

    /**
     * Get the entity's horizontal rotation (yaw) in degrees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Yaw: " + c.getSubject().getYaw() + " degrees");
     * }
     * }</pre>
     */
    float getYaw();

    /**
     * Get the entity's head yaw in degrees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Head yaw: " + c.getSubject().getYawHead() + " degrees");
     * }
     * }</pre>
     */
    float getYawHead();

    /**
     * Direction the entity is looking at.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *     var look = entity.getLook();
     *
     *     // Push the entity in the direction it is looking
     *     entity.setMotion(look.x * 0.3, look.y * 0.3, look.z * 0.3);
     * }
     * }</pre>
     */
    ScriptVector getLook();

    /**
     * Get the height of the entity's eyes above its feet in blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("Eye height: " + entity.getEyeHeight());
     * }
     * }</pre>
     */
    float getEyeHeight();

    /**
     * Get the current hitbox width (and depth) of this entity in blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Hitbox width: " + c.getSubject().getWidth());
     * }
     * }</pre>
     */
    float getWidth();

    /**
     * Get the current hitbox height of this entity in blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Hitbox height: " + c.getSubject().getHeight());
     * }
     * }</pre>
     */
    float getHeight();

    /**
     * Health of a living entity, or 0.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     if (entity.isLivingBase() && entity.getHp() < 10)
     *     {
     *         c.send(entity.getName() + " is low on health!");
     *     }
     * }
     * }</pre>
     */
    float getHp();

    /**
     * Maximum health of a living entity, or 0.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Max HP: " + c.getSubject().getMaxHp());
     * }
     * }</pre>
     */
    float getMaxHp();

    /**
     * Whether this entity is still alive and present in the world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("Is alive: " + entity.isAlive());
     * }
     * }</pre>
     */
    boolean isAlive();

    /**
     * Whether this entity is dead or has been removed from the world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("Is dead: " + entity.isDead());
     * }
     * }</pre>
     */
    boolean isDead();

    /**
     * Whether this entity is a living entity (players, mobs, armor stands, etc.).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     if (entity.isLivingBase())
     *     {
     *         c.send("Health: " + entity.getHp() + "/" + entity.getMaxHp());
     *     }
     * }
     * }</pre>
     */
    boolean isLivingBase();

    /**
     * Whether this entity is a player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     if (entity.isPlayer())
     *     {
     *         c.send("This entity is a player");
     *     }
     * }
     * }</pre>
     */
    boolean isPlayer();

    /**
     * Whether this entity is a dropped item entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("Is item entity: " + entity.isItem());
     * }
     * }</pre>
     */
    boolean isItem();

    /**
     * Whether this entity is currently sneaking.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("Sneaking: " + entity.isSneaking());
     * }
     * }</pre>
     */
    boolean isSneaking();

    /**
     * Whether this entity is currently sprinting.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("Sprinting: " + entity.isSprinting());
     * }
     * }</pre>
     */
    boolean isSprinting();

    /**
     * Whether this entity is currently standing on the ground.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("On ground: " + entity.isOnGround());
     * }
     * }</pre>
     */
    boolean isOnGround();

    /**
     * Whether this entity is currently in water.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("In water: " + entity.isInWater());
     * }
     * }</pre>
     */
    boolean isInWater();

    /**
     * Whether this entity is currently in lava.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("In lava: " + entity.isInLava());
     * }
     * }</pre>
     */
    boolean isInLava();

    /**
     * Whether this entity is currently on fire.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("Burning: " + entity.isBurning());
     * }
     * }</pre>
     */
    boolean isBurning();

    /**
     * Whether this entity is a baby (child) living entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("Is child: " + entity.isChild());
     * }
     * }</pre>
     */
    boolean isChild();

    /**
     * Whether this entity currently has the glowing outline effect.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("Glowing: " + entity.isGlowing());
     * }
     * }</pre>
     */
    boolean isGlowing();

    /**
     * Whether this entity is silent and produces no sounds.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("Silent: " + entity.isSilent());
     * }
     * }</pre>
     */
    boolean isSilent();

    /**
     * Age in ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send(entity.getName() + " has existed for " + entity.getAge() + " ticks");
     * }
     * }</pre>
     */
    int getAge();

    /**
     * Dimension ID: 0 - overworld, -1 - nether, 1 - end.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var dimension = c.getSubject().getDimension();
     *
     *     if (dimension === 0)
     *     {
     *         c.send("Entity is in the Overworld");
     *     }
     *     else if (dimension === -1)
     *     {
     *         c.send("Entity is in the Nether");
     *     }
     *     else if (dimension === 1)
     *     {
     *         c.send("Entity is in the End");
     *     }
     * }
     * }</pre>
     */
    int getDimension();

    /**
     * Bounding box of this entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var box = c.getSubject().getBoundingBox();
     *
     *     c.send("Box: " + box.minX + ", " + box.minY + ", " + box.minZ + " -> " + box.maxX + ", " + box.maxY + ", " + box.maxZ);
     * }
     * }</pre>
     */
    ScriptBox getBoundingBox();

    /**
     * Ray trace including entities.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *     var hit = player.rayTrace(64);
     *
     *     if (hit.isEntity())
     *     {
     *         c.send("Looking at entity: " + hit.getEntity().getName());
     *     }
     *     else if (hit.isBlock())
     *     {
     *         var block = hit.getBlock();
     *
     *         c.send("Looking at block: " + block.x + ", " + block.y + ", " + block.z);
     *     }
     * }
     * }</pre>
     */
    IScriptRayTrace rayTrace(double maxDistance);

    /**
     * Ray trace blocks only.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var hit = c.getPlayer().rayTraceBlock(32);
     *
     *     if (hit.isBlock())
     *     {
     *         var pos = hit.getHitPosition();
     *
     *         c.send("Block hit at " + pos.x + ", " + pos.y + ", " + pos.z);
     *     }
     * }
     * }</pre>
     */
    IScriptRayTrace rayTraceBlock(double maxDistance);

    /**
     * Current attack target, or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var target = c.getSubject().getTarget();
     *
     *     if (target != null)
     *     {
     *         c.send("Targeting: " + target.getName());
     *     }
     * }
     * }</pre>
     */
    IScriptEntity getTarget();

    /**
     * Local-only target change for mobs.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var mob = c.getSubject();
     *
     *     // Make the mob target the local player (client-side only)
     *     mob.setTarget(c.getPlayer());
     * }
     * }</pre>
     */
    void setTarget(IScriptEntity entity);

    /**
     * Local-only mount.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Make this entity ride the local player (client-side only)
     *     c.getSubject().mount(c.getPlayer());
     * }
     * }</pre>
     */
    void mount(IScriptEntity entity);

    /**
     * Local-only dismount.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().dismount();
     * }
     * }</pre>
     */
    void dismount();

    /**
     * Combined block/sky light at the entity's eyes.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var light = c.getPlayer().getCombinedLight();
     *     var blockLight = (light >> 4) & 15;
     *     var skyLight = (light >> 20) & 15;
     *
     *     c.send("Block light: " + blockLight + ", sky light: " + skyLight);
     * }
     * }</pre>
     */
    int getCombinedLight();

    /**
     * Get the current fall distance of this entity in blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Fall distance: " + c.getPlayer().getFallDistance());
     * }
     * }</pre>
     */
    float getFallDistance();

    /**
     * Set the fall distance of this entity in blocks. Passing {@code 0} resets it
     * and prevents fall damage.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Reset fall distance after a local teleport to avoid fall damage
     *     c.getPlayer().setFallDistance(0);
     * }
     * }</pre>
     */
    void setFallDistance(float distance);

    /**
     * Whether this entity is a living, alive and vulnerable entity that can be attacked.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("Attackable: " + entity.isAttackable());
     * }
     * }</pre>
     */
    boolean isAttackable();

    /**
     * Whether this entity is an undead living entity (such as a zombie or skeleton).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("Undead: " + entity.isUndead());
     * }
     * }</pre>
     */
    boolean isUndead();

    /**
     * Whether this entity is currently walking (moving horizontally).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("Walking: " + entity.isWalking());
     * }
     * }</pre>
     */
    boolean isWalking();

    /**
     * Horizontal facing: north, south, east or west.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var facing = c.getSubject().getFacing();
     *
     *     c.send("Facing: " + facing);
     * }
     * }</pre>
     */
    String getFacing();

    /**
     * Whether this entity is a mob with AI enabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var entity = c.getSubject();
     *
     *     c.send("AI enabled: " + entity.isAIEnabled());
     * }
     * }</pre>
     */
    boolean isAIEnabled();

    /**
     * Enable or disable AI for this mob entity (client-side only).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Freeze the mob locally by disabling its AI
     *     c.getSubject().setAIEnabled(false);
     * }
     * }</pre>
     */
    void setAIEnabled(boolean enabled);

    /**
     * Get the movement speed used by this entity's AI.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("AI move speed: " + c.getSubject().getAIMoveSpeed());
     * }
     * }</pre>
     */
    float getAIMoveSpeed();

    /**
     * Set the movement speed used by this entity's AI (client-side only).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Make the mob move faster locally
     *     c.getSubject().setAIMoveSpeed(0.35);
     * }
     * }</pre>
     */
    void setAIMoveSpeed(float speed);

    /**
     * Whether this entity is currently able to clip through blocks (no-clip mode).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("No clip: " + c.getSubject().getNoClip());
     * }
     * }</pre>
     */
    boolean getNoClip();

    /**
     * Enable or disable clipping through blocks for this entity (client-side only).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Allow the entity to pass through blocks locally
     *     c.getSubject().setNoClip(true);
     * }
     * }</pre>
     */
    void setNoClip(boolean clip);

    /**
     * Swing this entity's arm. Pass {@code 0} for the main hand or {@code 1} for
     * the off-hand.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Swing the main hand
     *     c.getPlayer().swingArm(0);
     * }
     * }</pre>
     */
    void swingArm(int arm);

    /* Item setters, local-only */

    /**
     * Set the item in this living entity's main hand (client-side only). Pass
     * {@code null} to clear the slot.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().setMainItem(mappet.createItem("minecraft:diamond_sword"));
     * }
     * }</pre>
     */
    void setMainItem(IScriptItemStack stack);

    /**
     * Set the item in this living entity's off-hand (client-side only). Pass
     * {@code null} to clear the slot.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().setOffItem(mappet.createItem("minecraft:shield"));
     * }
     * }</pre>
     */
    void setOffItem(IScriptItemStack stack);

    /**
     * Item in the main hand, or null for non-living entities.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getPlayer().getMainItem();
     *
     *     if (item != null && !item.isEmpty())
     *     {
     *         c.send("Holding: " + item.getDisplayName());
     *     }
     * }
     * }</pre>
     */
    IScriptItemStack getMainItem();

    /**
     * Item in the offhand, or null for non-living entities.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getPlayer().getOffItem();
     *
     *     if (item != null && !item.isEmpty())
     *     {
     *         c.send("Off hand: " + item.getDisplayName());
     *     }
     * }
     * }</pre>
     */
    IScriptItemStack getOffItem();

    /**
     * Get the item stack equipped in this living entity's helmet slot, or null
     * for non-living entities.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var helmet = c.getPlayer().getHelmet();
     *
     *     if (helmet != null && !helmet.isEmpty())
     *     {
     *         c.send("Helmet: " + helmet.getDisplayName());
     *     }
     * }
     * }</pre>
     */
    IScriptItemStack getHelmet();

    /**
     * Get the item stack equipped in this living entity's chestplate slot, or null
     * for non-living entities.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var chestplate = c.getPlayer().getChestplate();
     *
     *     if (chestplate != null && !chestplate.isEmpty())
     *     {
     *         c.send("Chestplate: " + chestplate.getDisplayName());
     *     }
     * }
     * }</pre>
     */
    IScriptItemStack getChestplate();

    /**
     * Get the item stack equipped in this living entity's leggings slot, or null
     * for non-living entities.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var leggings = c.getPlayer().getLeggings();
     *
     *     if (leggings != null && !leggings.isEmpty())
     *     {
     *         c.send("Leggings: " + leggings.getDisplayName());
     *     }
     * }
     * }</pre>
     */
    IScriptItemStack getLeggings();

    /**
     * Get the item stack equipped in this living entity's boots slot, or null
     * for non-living entities.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var boots = c.getPlayer().getBoots();
     *
     *     if (boots != null && !boots.isEmpty())
     *     {
     *         c.send("Boots: " + boots.getDisplayName());
     *     }
     * }
     * }</pre>
     */
    IScriptItemStack getBoots();

    /**
     * Vehicle this entity rides, or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var mount = c.getSubject().getMount();
     *
     *     if (mount != null)
     *     {
     *         c.send("Riding: " + mount.getName());
     *     }
     * }
     * }</pre>
     */
    IScriptEntity getMount();

    /**
     * Passengers of this entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var passengers = c.getSubject().getPassengers();
     *
     *     for (var i = 0; i < passengers.size(); i++)
     *     {
     *         c.send("Passenger: " + passengers.get(i).getName());
     *     }
     * }
     * }</pre>
     */
    List<IScriptEntity> getPassengers();

    /**
     * Distance to another entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var distance = c.getSubject().distanceTo(c.getPlayer());
     *
     *     c.send("Distance to player: " + distance);
     * }
     * }</pre>
     */
    double distanceTo(IScriptEntity entity);

    /**
     * Whether this entity intersects the given area.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().isInArea(-10, 60, -10, 10, 80, 10))
     *     {
     *         c.send("The entity is inside the specified area");
     *     }
     * }
     * }</pre>
     */
    boolean isInArea(double x1, double y1, double z1, double x2, double y2, double z2);

    /* Local-only setters */

    /**
     * Make this entity sneak or stop sneaking (client-side only).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().setSneaking(true);
     * }
     * }</pre>
     */
    void setSneaking(boolean sneaking);

    /**
     * Make this entity sprint or stop sprinting (client-side only).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getPlayer().setSprinting(true);
     * }
     * }</pre>
     */
    void setSprinting(boolean sprinting);

    /**
     * Make this entity invisible or visible again (client-side only).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().setInvisible(true);
     * }
     * }</pre>
     */
    void setInvisible(boolean invisible);

    /**
     * Enable or disable the glowing outline on this entity (client-side only).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().setGlowing(true);
     * }
     * }</pre>
     */
    void setGlowing(boolean glowing);

    /**
     * Make this entity silent or restore its sounds (client-side only).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().setSilent(true);
     * }
     * }</pre>
     */
    void setSilent(boolean silent);

    /**
     * Set this entity on fire for the given number of seconds (client-side only).
     * Pass {@code 0} to extinguish it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Set the entity on fire for 5 seconds
     *     c.getSubject().setBurning(5);
     * }
     * }</pre>
     */
    void setBurning(int seconds);

    /* Client-side introspection */

    /**
     * Local morph of a player entity, or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var morph = c.getPlayer().getMorph();
     *
     *     if (morph != null)
     *     {
     *         c.send("Player is currently morphed");
     *     }
     * }
     * }</pre>
     */
    AbstractMorph getMorph();

    /**
     * Local-only morph change for a player entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var morph = mappet.createMorph('{Name:"blockbuster.alex"}');
     *     var result = c.getPlayer().setMorph(morph);
     *
     *     c.send("Morph changed: " + result);
     * }
     * }</pre>
     */
    boolean setMorph(AbstractMorph morph);

    /**
     * Player skin texture identifier, or null for non-player entities.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var skin = c.getPlayer().getSkin();
     *
     *     if (skin != null)
     *     {
     *         c.send("Skin: " + skin);
     *     }
     * }
     * }</pre>
     */
    String getSkin();

    /**
     * Whether this entity is currently using an item (for example eating food or
     * blocking with a shield).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player.isUsingItem())
     *     {
     *         c.send("Using item: " + player.getUseItem().getDisplayName());
     *     }
     * }
     * }</pre>
     */
    boolean isUsingItem();

    /**
     * Item currently being used, or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = c.getPlayer().getUseItem();
     *
     *     if (item != null && !item.isEmpty())
     *     {
     *         c.send("Using item: " + item.getDisplayName());
     *     }
     * }
     * }</pre>
     */
    IScriptItemStack getUseItem();

    /**
     * Ticks the current item has been in use.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player.isUsingItem())
     *     {
     *         c.send("Item in use for " + player.getUseTicks() + " ticks");
     *     }
     * }
     * }</pre>
     */
    int getUseTicks();

    /**
     * Absorption health amount.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Absorption: " + c.getPlayer().getAbsorption());
     * }
     * }</pre>
     */
    float getAbsorption();

    /**
     * Get the maximum air supply of this living entity in ticks (300 for players).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Max air: " + c.getPlayer().getMaxAir() + " ticks");
     * }
     * }</pre>
     */
    int getMaxAir();

    /**
     * Active status effects of a living entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var effects = c.getPlayer().getEffects();
     *
     *     for (var i = 0; i < effects.size(); i++)
     *     {
     *         var effect = effects.get(i);
     *
     *         c.send(effect.getId() + " x" + (effect.getAmplifier() + 1) + " (" + effect.getDuration() + " ticks)");
     *     }
     * }
     * }</pre>
     */
    List<IScriptStatusEffect> getEffects();
}
