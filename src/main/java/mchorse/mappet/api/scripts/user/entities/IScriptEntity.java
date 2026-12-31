package mchorse.mappet.api.scripts.user.entities;

import mchorse.mappet.api.scripts.code.entities.ScriptEntityItem;
import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.scripts.user.factory.IScriptFactory;
import mchorse.mappet.api.scripts.user.IScriptRayTrace;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.data.ScriptBox;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffect;

import java.util.List;
import java.util.UUID;

/**
 * Entity interface.
 *
 * <p>This interface represents an entity, it could be a player, NPC,
 * or any other entity. <b>IMPORTANT</b>: any method that marks an argument or return
 * as of {@link IScriptEntity} type can return also {@link IScriptPlayer} if it's an
 * actual player, or {@link IScriptNpc} if it's a Mappet NPC!</p>
 *
 * <pre>{@code
 *     function main(c)
 *     {
 *         if (c.getSubject().isPlayer())
 *         {
 *             // Do something with the player...
 *         }
 *         if (c.getSubject().isNpc())
 *         {
 *             // Do something with the NPC...
 *         }
 *         else
 *         {
 *             // Do something with the entity...
 *         }
 *     }
 * }</pre>
 */
public interface IScriptEntity
{
    /**
     * Get MinecraftClient entity instance. <b>BEWARE:</b> you need to know the MCP
     * mappings in order to directly call methods on this instance!
     *
     * <pre>{@code
     * function main(c)
     * {
     *     //c.getSubject().getMinecraftEntity().abilities.disableDamage = true
     *     c.getSubject().getMinecraftEntity().field_71075_bZ.field_75102_a = true // or false
     * }
     * }</pre>
     */
    public Entity getMinecraftEntity();

    /**
     * Get entity's world.
     *
     * <pre>{@code
     *    var s = c.getSubject();
     *    var world = s.getWorld();
     *
     *    world.setRaining(true);
     * }</pre>
     */
    public IScriptWorld getWorld();

    /* Entity properties */

    /**
     * Get entity's position.
     *
     * <pre>{@code
     *    var pos = c.getSubject().getPosition();
     *
     *    c.send(c.getSubject().getName() + "'s position is (" + pos.x + ", " + pos.y + ", " + pos.z + ")");
     * }</pre>
     */
    public ScriptVector getPosition();

    /**
     * Set entity's position (teleport).
     *
     * <pre>{@code
     *    c.getSubject().setPosition(800, 8, -135);
     * }</pre>
     */
    public void setPosition(double x, double y, double z);

    /**
     * Returns the dimension of the entity.
     *
     * <pre>{@code
     *   var dimension = c.getSubject().getDimension();
     *   switch (dimension)
     *   {
     *       case 0: c.send("Overworld"); break;
     *       case 1: c.send("The End"); break;
     *       case -1: c.send("The Nether"); break;
     *       default: c.send("Unknown dimension"); break;
     *   }
     * }</pre>
     *
     * @return The dimension of the entity as an integer.
     */
    public int getDimension();

    /**
     * Set the dimension of the entity.
     *
     * <pre>{@code
     *   c.getSubject().setDimension(1); // Teleport to The End
     * }</pre>
     *
     * @param dimension The dimension to teleport the entity to.
     */
    public void setDimension(int dimension);

    /**
     * Get entity's motion.
     *
     * <pre>{@code
     *    var motion = c.getSubject().getMotion();
     *
     *    c.send(c.getSubject().getName() + "'s motion is (" + motion.x + ", " + motion.y + ", " + motion.z + ")");
     * }</pre>
     */
    public ScriptVector getMotion();

    /**
     * Set entity's motion.
     *
     * <pre>{@code
     *    var motion = c.getSubject().getMotion();
     *
     *    if (motion.y < 0)
     *    {
     *        // Reverse the falling motion into a jumping up motion
     *        c.getSubject().setMotion(motion.x, -motion.y, motion.z);
     *    }
     * }</pre>
     */
    public void setMotion(double x, double y, double z);

    /**
     * Set entity's server-sided motion. (<code>.setMotion()</code> causes rubber banding)
     * Adds to the current velocity of the entity.
     *
     * <pre>{@code
     *     // Throw all items in the air
     *     for each (var item in c.getServer().getEntities("@e[type=item]"))
     *     {
     *         item.addVelocity(0, 0.3, 0);
     *     }
     * }</pre>
     */
    public void addMotion(double x, double y, double z);

    /**
     * Get entity's rotation (x is pitch, y is yaw, and z is yaw head, if entity
     * is living base).
     *
     * <pre>{@code
     *     var rotations = c.getSubject().getRotations();
     *     var pitch = rotations.x;
     *     var yaw = rotations.y;
     *     var yaw_head = rotations.z;
     *
     *     c.send(c.getSubject().getName() + "'s rotations are (" + pitch + ", " + yaw + ", " + yaw_head + ")");
     * }</pre>
     */
    public ScriptVector getRotations();

    /**
     * Set entity's rotation.
     *
     * <pre>{@code
     *    // Make entity look at west
     *    c.getSubject().setRotations(0, 0, 0);
     * }</pre>
     */
    public void setRotations(float pitch, float yaw, float yawHead);

    /**
     * Get entity's pitch (vertical rotation).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pitch = c.getSubject().getPitch();
     *
     *     c.send("Pitch: " + pitch);
     * }
     * }</pre>
     */
    public float getPitch();

    /**
     * Get entity's yaw (horizontal rotation).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var yaw = c.getSubject().getYaw();
     *
     *     c.send("Yaw: " + yaw);
     * }
     * }</pre>
     */
    public float getYaw();

    /**
     * Get entity's head yaw.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var yawHead = c.getSubject().getYawHead();
     *
     *     c.send("Head yaw: " + yawHead);
     * }
     * }</pre>
     */
    public float getYawHead();

    /**
     * Get a vector in which direction entity looks.
     *
     * <pre>{@code
     *     var look = c.getSubject().getLook();
     *
     *     c.getSubject().setMotion(look.x * 0.5, look.y * 0.5, look.z * 0.5);
     * }</pre>
     */
    public ScriptVector getLook();

    /**
     * Returns the eye height of the entity.
     *
     * <pre>{@code
     *    var s = c.getSubject();
     *
     *    c.send("This entity's eye height is: " + s.getEyeHeight());
     * }</pre>
     */
    public float getEyeHeight();

    /**
     * Get entity's current hitbox width (and depth, it's the same number).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Hitbox width: " + c.getSubject().getWidth());
     * }
     * }</pre>
     */
    public float getWidth();

    /**
     * Get entity's current hitbox height.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Hitbox height: " + c.getSubject().getHeight());
     * }
     * }</pre>
     */
    public float getHeight();

    /**
     * Get health points of this entity (20 is the max default for players).
     *
     * <pre>{@code
     *    var subject = c.getSubject();
     *
     *    if (subject.getHp() < 10)
     *    {
     *        subject.send("Man, you need to replenish your health!");
     *    }
     * }</pre>
     */
    public float getHp();

    /**
     * Set entity's health points. Given value that is more than max HP will get limited to max HP.
     *
     * <pre>{@code
     *    // If entity's health goes below 5 hearts, restore to max
     *    var subject = c.getSubject();
     *
     *    if (subject.getHp() < 10)
     *    {
     *        subject.setHp(subject.getMaxHp());
     *    }
     * }</pre>
     */
    public void setHp(float hp);

    /**
     * Get maximum health points this entity can have.
     *
     * <pre>{@code
     *    var subject = c.getSubject();
     *
     *    subject.send(subject.getName() + " can have up to " + subject.getMaxHp() + " HP!");
     * }</pre>
     */
    public float getMaxHp();

    /**
     * Set entity's maximum health points.
     *
     * <pre>{@code
     *    var subject = c.getSubject();
     *    subject.setMaxHp(100);
     *    subject.send(subject.getName() + " can have up to " + subject.getMaxHp() + " HP!");
     * }</pre>
     */
    public void setMaxHp(float hp);

    /**
     * Check whether this entity is in water.
     *
     * <pre>{@code
     *     var subject = c.getSubject();
     *
     *     c.send("Is the entity in water? " + subject.isInWater());
     * }</pre>
     */
    public boolean isInWater();

    /**
     * Check whether this entity is in lava.
     *
     * <pre>{@code
     *     var subject = c.getSubject();
     *
     *     c.send("Is the entity in lava? " + subject.isInLava());
     * }</pre>
     */
    public boolean isInLava();

    /**
     * Check whether this entity is on fire.
     *
     * <pre>{@code
     *    var subject = c.getSubject();
     *
     *    // Extinguish the entity if it's on fire
     *    if (subject.isBurning())
     *    {
     *        subject.setBurning(0);
     *    }
     * }</pre>
     */
    public boolean isBurning();

    /**
     * Set entity on fire for given amount of ticks. If <code>0</code> will be
     * provided as the sole argument, then entity's fire will be extinguished.
     *
     * <pre>{@code
     *    var subject = c.getSubject();
     *    var ray = subject.rayTrace(32);
     *
     *    if (ray.isEntity())
     *    {
     *        ray.getEntity().setBurning(2);
     *    }
     * }</pre>
     */
    public void setBurning(int seconds);

    /**
     * Get the remaining fire ticks on this entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ticks = c.getSubject().getFireTicks();
     *
     *     c.send("Remaining fire ticks: " + ticks);
     * }
     * }</pre>
     */
    public int getFireTicks();

    /**
     * Set the remaining fire ticks on this entity directly. Unlike
     * {@link #setBurning(int)}, this value is measured in ticks, not seconds.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Extinguish the entity by clearing its remaining fire ticks
     *     c.getSubject().setFireTicks(0);
     * }
     * }</pre>
     */
    public void setFireTicks(int ticks);

    /**
     * Check whether this entity is currently invulnerable.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().isInvulnerable())
     *     {
     *         c.send("This entity ignores regular damage.");
     *     }
     * }
     * }</pre>
     */
    public boolean isInvulnerable();

    /**
     * Set whether this entity ignores regular damage.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().setInvulnerable(true);
     *     c.send("Invulnerable: " + c.getSubject().isInvulnerable());
     * }
     * }</pre>
     */
    public void setInvulnerable(boolean invulnerable);

    /**
     * Is this entity is sneaking.
     *
     * <pre>{@code
     *    var subject = c.getSubject();
     *
     *    if (subject.isSneaking())
     *    {
     *        subject.send("You completed Simon's task!");
     *    }
     * }</pre>
     */
    public boolean isSneaking();

    /**
     * Is this entity is sprinting.
     *
     * <pre>{@code
     *    var subject = c.getSubject();
     *
     *    if (subject.isSprinting())
     *    {
     *        subject.send("This way, you'll run away way faster from zombies!");
     *    }
     * }</pre>
     */
    public boolean isSprinting();

    /**
     * Is this entity on the ground.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().isOnGround())
     *     {
     *         c.send("The entity is standing on the ground.");
     *     }
     * }
     * }</pre>
     */
    public boolean isOnGround();

    /* Ray tracing */

    /**
     * Ray trace from entity's looking direction (including any entity intersection).
     * Check {@link IScriptRayTrace} for an example.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var result = c.getSubject().rayTrace(32);
     *
     *     if (result.isEntity())
     *     {
     *         result.getEntity().setFireTicks(40);
     *     }
     * }
     * }</pre>
     */
    public IScriptRayTrace rayTrace(double maxDistance);

    /**
     * Ray trace from entity's looking direction (excluding entities).
     * Check {@link IScriptRayTrace} for an example.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var result = c.getSubject().rayTraceBlock(64);
     *
     *     if (result.isBlock())
     *     {
     *         var pos = result.getBlock();
     *
     *         c.send("Hit block at " + pos.x + ", " + pos.y + ", " + pos.z);
     *     }
     * }
     * }</pre>
     */
    public IScriptRayTrace rayTraceBlock(double maxDistance);

    /* Items */

    /**
     * Get item held in main hand.
     *
     * <pre>{@code
     *    var subject = c.getSubject();
     *    var item = subject.getMainItem();
     *
     *    // Lightning bolt admin stick idk I didn't play on servers
     *    if (item.getItem().getId() === "minecraft:stick")
     *    {
     *        c.executeCommand("/summon lightning_bolt ~ ~ ~");
     *    }
     * }</pre>
     */
    public IScriptItemStack getMainItem();

    /**
     * Set item held in main hand.
     *
     * <pre>{@code
     *    // We did a little bit of trolling
     *    c.getSubject().setMainItem(mappet.createItem("minecraft:diamond_hoe"));
     * }</pre>
     */
    public void setMainItem(IScriptItemStack stack);

    /**
     * Get item held in off hand.
     *
     * <pre>{@code
     *    var subject = c.getSubject();
     *    var item = subject.getOffItem();
     *
     *    // Lightning bolt admin stick (but in off hand) idk I didn't play on servers
     *    if (item.getItem().getId() === "minecraft:stick")
     *    {
     *        c.executeCommand("/summon lightning_bolt ~ ~ ~");
     *    }
     * }</pre>
     */
    public IScriptItemStack getOffItem();

    /**
     * Set item held in off hand.
     *
     * <pre>{@code
     *    c.getSubject().setOffItem(mappet.createItem("minecraft:shield"));
     * }</pre>
     */
    public void setOffItem(IScriptItemStack stack);

    /**
     * Give item to this entity. (like the /give command)
     *
     * <pre>{@code
     *    c.getSubject().giveItem(mappet.createItem("minecraft:diamond", 64));
     * }</pre>
     */
    public void giveItem(IScriptItemStack stack);

    /**
     * Give item to this entity. (like the /give command)
     *
     * <pre>{@code
     *    c.getSubject().giveItem(mappet.createItem("minecraft:diamond", 64), false, true);
     * }</pre>
     */
    public void giveItem(IScriptItemStack stack, boolean playSound, boolean dropIfInventoryFull);

    /**
     * Give an item stack to this entity and return the part that could not be
     * inserted. The returned stack is empty if everything was given (or dropped
     * when {@code dropIfInventoryFull} is {@code true}).
     *
     * <pre>{@code
     *    var remainder = c.getSubject().giveItemRemainder(mappet.createItem("minecraft:diamond", 64), true, false);
     *    c.send("Leftover: " + remainder.getCount());
     * }</pre>
     */
    public IScriptItemStack giveItemRemainder(IScriptItemStack stack, boolean playSound, boolean dropIfInventoryFull);

    /**
     * Return the entity's helmet's item stack.
     *
     * <pre>{@code
     *   c.send( c.getSubject().getHelmet().serialize() )
     * }</pre>
     */
    public IScriptItemStack getHelmet();

    /**
     * Return the entity's  chestplate's item stack.
     *
     * <pre>{@code
     *   c.send( c.getSubject().getChestplate().serialize() )
     * }</pre>
     */
    public IScriptItemStack getChestplate();

    /**
     * Return the entity's  leggings' item stack.
     *
     * <pre>{@code
     *   c.send( c.getSubject().getLeggings().serialize() )
     * }</pre>
     */
    public IScriptItemStack getLeggings();

    /**
     * Return the entity's  boots' item stack.
     *
     * <pre>{@code
     *   c.send( c.getSubject().getBoots().serialize() )
     * }</pre>
     */
    public IScriptItemStack getBoots();

    /**
     * Set the entity's  helemt.
     *
     * <pre>{@code
     *   var item = mappet.createItemNBT(mappet.createCompound("{id:\"minecraft:diamond_helmet\",Count:1b,tag:{ench:[{lvl:3s,id:0s}],RepairCost:1},Damage:0s}"));
     *   c.getSubject().setHelmet(item)
     * }</pre>
     */
    public void setHelmet(IScriptItemStack itemStack);

    /**
     * Set the entity's  chestplate.
     *
     * <pre>{@code
     *   var item = mappet.createItemNBT(mappet.createCompound("{id:\"minecraft:diamond_chestplate\",Count:1b,tag:{ench:[{id:0,lvl:4}],RepairCost:1},Damage:0s}"));
     *   c.getSubject().setChestplate(item)
     * }</pre>
     */
    public void setChestplate(IScriptItemStack itemStack);

    /**
     * Set the entity's  leggings.
     *
     * <pre>{@code
     *   var item = mappet.createItemNBT(mappet.createCompound("{id:\"minecraft:diamond_leggings\",Count:1b,tag:{ench:[{id:0,lvl:4}],RepairCost:1},Damage:0s}"));
     *   c.getSubject().setLeggings(item)
     * }</pre>
     */
    public void setLeggings(IScriptItemStack itemStack);

    /**
     * Set the entity's  boots.
     *
     * <pre>{@code
     *   var item = mappet.createItemNBT(mappet.createCompound("{id:\"minecraft:diamond_boots\",Count:1b,tag:{ench:[{id:0,lvl:4}],RepairCost:1},Damage:0s}"));
     *   c.getSubject().setBoots(item)
     * }</pre>
     */
    public void setBoots(IScriptItemStack itemStack);

    /**
     * Set the entity's  whole armor set.
     *
     * <pre>{@code
     *     var players = c.getServer().getAllPlayers();
     *
     *     for each (var player in players)
     *     {
     *         var helmet = mappet.createItemNBT(mappet.createCompound("{id:\"minecraft:diamond_helmet\",Count:1b,tag:{ench:[{id:0s,lvl:3s}],RepairCost:1},Damage:0s}"));
     *         var chestplate = mappet.createItemNBT(mappet.createCompound("{id:\"minecraft:diamond_chestplate\",Count:1b,tag:{ench:[{id:0,lvl:4}],RepairCost:1},Damage:0s}"));
     *         var leggings = mappet.createItemNBT(mappet.createCompound("{id:\"minecraft:diamond_leggings\",Count:1b,tag:{ench:[{id:0,lvl:4}],RepairCost:1},Damage:0s}"));
     *         var boots = mappet.createItemNBT(mappet.createCompound("{id:\"minecraft:diamond_boots\",Count:1b,tag:{ench:[{id:0,lvl:4}],RepairCost:1},Damage:0s}"));
     *
     *         player.setArmor(helmet, chestplate, leggings, boots)
     *     }
     * }</pre>
     */
    public default void setArmor(IScriptItemStack helmet, IScriptItemStack chestplate, IScriptItemStack leggings, IScriptItemStack boots)
    {
        this.setHelmet(helmet);
        this.setChestplate(chestplate);
        this.setLeggings(leggings);
        this.setBoots(boots);
    }

    /**
     * Clear the entity's  whole armor set.
     *
     * <pre>{@code
     *   var players = c.getServer().getEntities("@e[type=player]");
     *   for each (var player in players){
     *       player.clearArmor()
     *   }
     * }</pre>
     */
    public default void clearArmor()
    {
        this.setArmor(ScriptItemStack.EMPTY, ScriptItemStack.EMPTY, ScriptItemStack.EMPTY, ScriptItemStack.EMPTY);
    }

    /* Entity meta */

    /**
     * Set entity's speed.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Give the entity a higher movement speed
     *     c.getSubject().setSpeed(0.4);
     * }
     * }</pre>
     */
    public void setSpeed(float speed);

    /**
     * Get this entity's attack target.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var target = c.getSubject().getTarget();
     *
     *     if (target !== null)
     *     {
     *         c.send("Currently targeting " + target.getName());
     *     }
     * }
     * }</pre>
     */
    public IScriptEntity getTarget();

    /**
     * Set this entity's attack target to given entity.
     *
     * <pre>{@code
     *     // Stop the entity that you're looking at from targeting you.
     *     function main(c)
     *     {
     *         var s = c.getSubject();
     *         var ray = s.rayTrace(64);
     *
     *         if (ray.isEntity())
     *         {
     *             ray.getEntity().setTarget(null)
     *         }
     *     }
     * }</pre>
     */
    public void setTarget(IScriptEntity entity);

    /**
     * Check whether entity's AI is enabled.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (!c.getSubject().isAIEnabled())
     *     {
     *         c.send("This entity's AI is disabled.");
     *     }
     * }
     * }</pre>
     */
    public boolean isAIEnabled();

    /**
     * Set entity's AI to be enabled or disabled (if it has it).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Freeze the entity in place by disabling its AI
     *     c.getSubject().setAIEnabled(false);
     * }
     * }</pre>
     */
    public void setAIEnabled(boolean enabled);

    /**
     * Get unique ID of this entity, which can be used, if needed, in
     * commands as a target selector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var uuid = c.getSubject().getUniqueId()
     *     var entity = c.getServer().getEntity(uuid)
     *
     *     var motion = c.getSubject().getMotion();
     *
     *     entity.setMotion(motion.x, motion.y+3, motion.z)
     * }
     * }</pre>
     */
    public String getUniqueId();

    /**
     * Get entity's resource location ID, like <code>minecraft:pig</code> or
     * <code>minecraft:zombie</code>.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Entity ID: " + c.getSubject().getEntityId());
     * }
     * }</pre>
     */
    public String getEntityId();

    /**
     * Get how many ticks did this entity existed.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Entity has existed for " + c.getSubject().getTicks() + " ticks.");
     * }
     * }</pre>
     */
    public int getTicks();

    /**
     * Get combined light value of where the entity is currently standing.
     * In order to get torch and sky light values separately, see the example below
     * to "unpack" the combined value.
     *
     * <pre>{@code
     *     var light = c.getPlayer().getCombinedLight();
     *     var skyLight = light / 65536 / 15;
     *     var torchLight = light % 65536 / 15;
     *
     *     // Do something with skyLight and torchLight
     * }</pre>
     */
    public int getCombinedLight();

    /**
     * Get entity name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Entity name: " + c.getSubject().getName());
     * }
     * }</pre>
     */
    public String getName();

    /**
     * Set entity name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *
     *     subject.setName("Gatekeeper");
     *     c.send("Renamed to " + subject.getName());
     * }
     * }</pre>
     */
    public void setName(String name);

    /**
     * Set entity to invisible.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().setInvisible(true);
     * }
     * }</pre>
     */
    public void setInvisible(boolean invisible);

    /**
     * Get entity's full (copy of its) NBT data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var data = c.getSubject().getFullData();
     *
     *     c.send(data.stringify());
     * }
     * }</pre>
     */
    public INBTCompound getFullData();

    /**
     * Overwrite NBT data of this entity. <b>WARNING</b>: use it only if you know
     * what are you doing as this method can corrupt entities.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var data = c.getSubject().getFullData();
     *
     *     for each (var entity in c.getServer().getEntities("@e[type=cow,limit=1]"))
     *     {
     *         entity.setFullData(data);
     *     }
     * }
     * }</pre>
     */
    public void setFullData(INBTCompound data);

    /**
     * Get Forge's custom tag compound in which you can story any
     * data you want.
     *
     * <p>There is no setter method as you can directly work with returned
     * NBT compound. Any changes to returned compound <b>will be reflected
     * upon entity's data</b>.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var data = c.getSubject().getEntityData();
     *
     *     // Changes made to the returned compound are reflected on the entity
     *     data.setInt("quest_stage", 2);
     * }
     * }</pre>
     */
    public INBTCompound getEntityData();

    /**
     * Check whether this entity is a player.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().isPlayer())
     *     {
     *         c.send("This entity is a player.");
     *     }
     * }
     * }</pre>
     */
    public boolean isPlayer();

    /**
     * Check whether this entity is an NPC.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().isNpc())
     *     {
     *         c.send("This entity is a Mappet NPC.");
     *     }
     * }
     * }</pre>
     */
    @Deprecated
    public boolean isNpc();

    /**
     * Check whether this entity is an NPC.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().isNPC())
     *     {
     *         c.send("This entity is a Mappet NPC.");
     *     }
     * }
     * }</pre>
     */
    public boolean isNPC();

    /**
     * Check whether this entity is an item.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().isItem())
     *     {
     *         c.send("This entity is a dropped item.");
     *     }
     * }
     * }</pre>
     */
    public boolean isItem();

    /**
     * Check whether this entity is living base.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (!c.getSubject().isLivingBase())
     *     {
     *         c.send("This entity is not a living entity.");
     *     }
     * }
     * }</pre>
     */
    public boolean isLivingBase();

    /**
     * Check whether this entity is same as given entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *     var result = subject.rayTrace(8);
     *
     *     if (result.isEntity() && subject.isSame(result.getEntity()))
     *     {
     *         c.send("The ray hit the same entity!");
     *     }
     * }
     * }</pre>
     */
    public boolean isSame(IScriptEntity entity);

    /**
     * Check if an entity is in a radius of another specific entity
     *
     * <pre>{@code
     *     // Kills all cows within 5 blocks of the player
     *     function main(c)
     *     {
     *         var tracker = c.getSubject();
     *         var trackedEntities = c.getServer().getEntities("@e[type=cow]");
     *
     *         for each (var trackedEntity in trackedEntities)
     *         {
     *             if (trackedEntity.isEntityInRadius(tracker, 5))
     *             {
     *                 trackedEntity.kill();
     *             }
     *         }
     *     }
     * }</pre>
     */
    public boolean isEntityInRadius(IScriptEntity entity, double radius);

    /**
     * Check if this entity is standing in a given block.
     *
     * <pre>{@code
     *     var s = c.getSubject();
     *
     *     if (s.isInBlock(0, 0, 0))
     *     {
     *         c.send(s.getName() + " is at (0, 0, 0)!");
     *     }
     * }</pre>
     */
    public default boolean isInBlock(int x, int y, int z)
    {
        return this.isInArea(x, y, z, x + 1, y + 1, z + 1);
    }

    /**
     * Check if this entity is standing in a given area.
     *
     * <pre>{@code
     *     var s = c.getSubject();
     *
     *     if (s.isInArea(20, 3, 100, 30, 8, 110))
     *     {
     *         c.send(s.getName() + " is within given area!");
     *     }
     * }</pre>
     */
    public boolean isInArea(double x1, double y1, double z1, double x2, double y2, double z2);

    /**
     * Inflict some damage on this entity (use {@link #kill()} to kill the entity though).
     *
     * @return whether the damage was applied.
     *
     * <pre>{@code
     * var applied = c.getSubject().damage(1);
     * }</pre>
     */
    public boolean damage(float health);

    /**
     * Damage this entity as given entity was the source of attack.
     *
     * @return whether the damage was applied.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getSubject();
     *     var result = player.rayTrace(32);
     *
     *     if (result.isEntity())
     *     {
     *         result.getEntity().damageAs(player, 1);
     *     }
     * }
     * }</pre>
     */
    public boolean damageAs(IScriptEntity entity, float health);

    /**
     * Damage this entity as given player was the source of the attack with its equipment.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getSubject();
     *     var result = player.rayTrace(32);
     *
     *     if (result.isEntity())
     *     {
     *         result.getEntity().damageWithItemsAs(player);
     *     }
     * }
     * }</pre>
     */
    public void damageWithItemsAs(IScriptPlayer player);

    /**
     * Mount this entity to given entity.
     *
     * <pre>{@code
     *     function main(c)
     *     {
     *         var s = c.getSubject();
     *         var ray = s.rayTrace(64);
     *
     *         if (ray.isEntity())
     *         {
     *              s.mount(ray.getEntity());
     *         }
     *     }
     * }</pre>
     */
    public void mount(IScriptEntity entity);

    /**
     * Dismount this entity from the entity it's riding.
     *
     * <pre>{@code
     *     function main(c)
     *     {
     *          c.getSubject().dismount()
     *     }
     * }</pre>
     */
    public void dismount();

    /**
     * Returns the entity that this entity rides on.
     *
     * <pre>{@code
     *     var s = c.getSubject();
     *
     *     s.getMount();
     * }</pre>
     */
    public IScriptEntity getMount();

    /**
     * Returns the bounding box of this entity.
     *
     * <pre>{@code
     *    var s = c.getSubject();
     *    var box = s.getBoundingBox();
     *    c.send("The bounding box of " + s.getName() + " is " + box.minX + ", " + box.minY + ", " + box.minZ + " to " + box.maxX + ", " + box.maxY + ", " + box.maxZ);
     * }</pre>
     *
     * @return the bounding box of this entity
     */
    public ScriptBox getBoundingBox();

    /**
     * Drop the item an entity is holding.
     *
     * <pre>{@code
     * var s = c.getSubject();
     * var entityItem = s.dropItem(10);
     * entityItem.setNoDespawn();
     * entityItem.setInfinitePickupDelay();
     * }</pre>
     */
    public ScriptEntityItem dropItem(int amount);

    /**
     * Drop one item of what the entity is holding.
     *
     * <pre>{@code
     * var s = c.getSubject();
     * var entityItem = s.dropItem();
     * entityItem.setNoDespawn();
     * entityItem.setInfinitePickupDelay();
     * }</pre>
     */
    public ScriptEntityItem dropItem();

    /**
     * Drop an item of the entity even if it is not holding it.
     * Therefore, it doesn't remove the item from the entity's inventory.
     *
     * <pre>{@code
     * var item = mappet.createItemNBT("{id:\"minecraft:stone\",Count:64b,Damage:0s}");
     * var entityItem = c.getSubject().dropItem(item);
     * entityItem.setNoDespawn();
     * entityItem.setInfinitePickupDelay();
     * }</pre>
     */
    public ScriptEntityItem dropItem(IScriptItemStack itemStack);

    /**
     * Get entity's fall distance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Fall distance: " + c.getSubject().getFallDistance());
     * }
     * }</pre>
     */
    public float getFallDistance();

    /**
     * Set entity's fall distance.
     *
     * <p>You can use this method, by calling it with <code>0</code>, to prevent fall
     * damage when teleporting an entity which was already falling.</p>
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *
     *     // Prevent fall damage after teleporting a falling entity
     *     subject.setPosition(0, 100, 0);
     *     subject.setFallDistance(0);
     * }
     * }</pre>
     */
    public void setFallDistance(float distance);

    /* MappetExtras entity helpers */

    /**
     * Get the entity's age in ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Age: " + c.getSubject().getAge() + " ticks");
     * }
     * }</pre>
     */
    public int getAge();

    /**
     * Set whether this entity glows.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().setGlowing(true);
     * }
     * }</pre>
     */
    public void setGlowing(boolean glowing);

    /**
     * Check whether this entity glows.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().isGlowing())
     *     {
     *         c.send("The entity is glowing.");
     *     }
     * }
     * }</pre>
     */
    public boolean isGlowing();

    /**
     * Check whether the given player is spectating this entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *     var subject = c.getSubject();
     *
     *     if (player !== null && subject.isSpectated(player))
     *     {
     *         c.send(player.getName() + " is spectating this entity.");
     *     }
     * }
     * }</pre>
     */
    public boolean isSpectated(IScriptPlayer player);

    /**
     * Rotate this entity over time to the target rotation. Starting a new
     * rotation cancels any active rotation animation. Unknown interpolation
     * names fall back to linear interpolation.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Smoothly turn the entity to face south over one second
     *     c.getSubject().rotateTo("quad_out", 20, 0, 180, 180);
     * }
     * }</pre>
     *
     * @param interpolation interpolation name (linear, quad, etc.)
     * @param durationTicks duration in ticks
     * @param pitch target pitch
     * @param yaw target yaw
     * @param yawHead target head yaw
     */
    public void rotateTo(String interpolation, int durationTicks, float pitch, float yaw, float yawHead);

    /**
     * Cancel the active scripted rotation animation, leaving the entity at its
     * current rotation.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *
     *     subject.rotateTo("linear", 40, 0, 90, 90);
     *     subject.cancelRotateTo();
     * }
     * }</pre>
     */
    public void cancelRotateTo();

    /**
     * Alias for {@link #cancelRotateTo()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().stopRotating();
     * }
     * }</pre>
     */
    public void stopRotating();

    /**
     * Make this entity jump.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().jump();
     * }
     * }</pre>
     */
    public void jump();

    /**
     * Check whether this entity is a child.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().isChild())
     *     {
     *         c.send("This is a baby entity.");
     *     }
     * }
     * }</pre>
     */
    public boolean isChild();

    /**
     * Check whether this entity is dead.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().isDead())
     *     {
     *         c.send("This entity is dead.");
     *     }
     * }
     * }</pre>
     */
    public boolean isDead();

    /**
     * Check whether this entity is silent.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Silent: " + c.getSubject().isSilent());
     * }
     * }</pre>
     */
    public boolean isSilent();

    /**
     * Set whether this entity is silent.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().setSilent(true);
     * }
     * }</pre>
     */
    public void setSilent(boolean silent);

    /**
     * Check whether this entity can be attacked.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().isAttackable())
     *     {
     *         c.send("This entity can be attacked.");
     *     }
     * }
     * }</pre>
     */
    public boolean isAttackable();

    /**
     * Check whether this entity is alive.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().isAlive())
     *     {
     *         c.send("The entity is alive.");
     *     }
     * }
     * }</pre>
     */
    public boolean isAlive();

    /**
     * Check whether this entity is undead.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *
     *     if (subject.isLivingBase() && subject.isUndead())
     *     {
     *         c.send("An undead creature stands before you!");
     *     }
     * }
     * }</pre>
     */
    public boolean isUndead();

    /**
     * Get this entity's AI movement speed.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("AI move speed: " + c.getSubject().getAIMoveSpeed());
     * }
     * }</pre>
     */
    public float getAIMoveSpeed();

    /**
     * Set this entity's AI movement speed.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().setAIMoveSpeed(0.5);
     * }
     * }</pre>
     */
    public void setAIMoveSpeed(float speed);

    /**
     * Set whether this entity can clip through blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().setNoClip(true);
     * }
     * }</pre>
     */
    public void setNoClip(boolean clip);

    /**
     * Check whether this entity can clip through blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().getNoClip())
     *     {
     *         c.send("The entity ignores block collision.");
     *     }
     * }
     * }</pre>
     */
    public boolean getNoClip();

    /**
     * Damage this entity using the given vanilla 1.20.1 damage type, for example
     * {@code "in_fire"}, {@code "freeze"}, {@code "sonic_boom"} or {@code "generic_kill"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var applied = c.getSubject().damage(4, "in_fire");
     *
     *     c.send("Damage applied: " + applied);
     * }
     * }</pre>
     *
     * @return whether the damage was applied.
     */
    public boolean damage(float health, String damageType);

    /**
     * Damage this entity with the given damage type and attribute it to an attacker.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *     var result = player.rayTrace(8);
     *
     *     if (result.isEntity())
     *     {
     *         result.getEntity().damage(6, "player_attack", player);
     *     }
     * }
     * }</pre>
     *
     * @return whether the damage was applied.
     */
    public boolean damage(float amount, String damageType, IScriptEntity attacker);

    /**
     * Damage this entity with the given damage type, direct source (for example
     * an arrow) and attacker (for example the player who shot it).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var target = c.getSubject();
     *     var projectile = c.getProjectile();
     *
     *     if (target !== null && projectile !== null)
     *     {
     *         target.damage(8, "arrow", projectile, c.getPlayer());
     *     }
     * }
     * }</pre>
     *
     * @return whether the damage was applied.
     */
    public boolean damage(float amount, String damageType, IScriptEntity source, IScriptEntity attacker);

    /**
     * Get the last entity that attacked this entity, or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var attacker = c.getSubject().getAttacker();
     *
     *     if (attacker !== null)
     *     {
     *         c.send("Last attacked by " + attacker.getName());
     *     }
     * }
     * }</pre>
     */
    public IScriptEntity getAttacker();

    /**
     * Set the entity that last attacked this entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         c.getSubject().setAttacker(player);
     *     }
     * }
     * }</pre>
     */
    public void setAttacker(IScriptEntity entity);

    /**
     * Set whether this entity is sprinting.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().setSprinting(true);
     * }
     * }</pre>
     */
    public void setSprinting(boolean sprinting);

    /**
     * Set whether this entity is sneaking.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().setSneaking(true);
     * }
     * }</pre>
     */
    public void setSneaking(boolean sneaking);

    /**
     * Get the direction this entity is facing.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Facing: " + c.getSubject().getFacing());
     * }
     * }</pre>
     */
    public String getFacing();

    /**
     * Check whether this entity is walking.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().isWalking())
     *     {
     *         c.send("The entity is walking.");
     *     }
     * }
     * }</pre>
     */
    public boolean isWalking();

    /**
     * Get the dimension/world ID of this entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("World ID: " + c.getSubject().getEntityWorldId());
     * }
     * }</pre>
     */
    public int getEntityWorldId();

    /**
     * Play a named Chameleon animation on this entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().playAnimation("wave");
     * }
     * }</pre>
     */
    public void playAnimation(String animation);

    /**
     * Remove this entity from the server without any dead effects (essentially despawn).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // Despawn the entity without death effects
     *     c.getSubject().remove();
     * }
     * }</pre>
     */
    public void remove();

    /**
     * Kill this entity from the server by inflicting lots of damage
     * (similar to <code>/kill</code> command).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().kill();
     * }
     * }</pre>
     */
    public void kill();

    /**
     * Swing entity's main hand.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().swingArm();
     * }
     * }</pre>
     */
    public default void swingArm()
    {
        this.swingArm(0);
    }

    /**
     * Swing entity's arm.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // 1 = secondary (off-hand) arm
     *     c.getSubject().swingArm(1);
     * }
     * }</pre>
     *
     * @param arm <code>0</code> is primary (main), <code>1</code> is secondary (off-hand).
     */
    public void swingArm(int arm);

    /**
     * Returns leashed entities by this entity.
     *
     * <pre>{@code
     * var leashedEntities = c.getSubject().getLeashedEntities();
     * leashedEntities.forEach(function(leashedEntity){
     *     leashedEntity.kill();
     * });
     * }</pre>
     *
     * @return leashed entities list
     */
    List<IScriptEntity> getLeashedEntities();

    /* Modifiers */

    /**
     * Sets the leash holder of this entity.
     *
     * <pre>{@code
     * // Leash all entities within 5 blocks of the subject
     * function main(c){
     *     var tracker = c.getSubject();
     *     var trackedEntities = c.getServer().getEntities("@e[type=!player]");
     *     trackedEntities.forEach(function(trackedEntity){
     *         if (trackedEntity.isEntityInRadius(tracker, 5)){
     *             trackedEntity.setLeashHolder(tracker);
     *         }
     *     });
     * }
     * }</pre>
     * @param leashHolder the entity to leash this entity to
     * @return whether the leash holder was set successfully
     */
    boolean setLeashHolder(IScriptEntity leashHolder);

    /**
     * Returns the leash holder of this entity.
     *
     * <pre>{@code
     * //in scripted item (player: on entity interaction)
     * //this leashes the entity to the player if it is not already leashed
     * function main(c)
     * {
     *     var player = c.getSubject();
     *     var entity = c.getObject();
     *     if (entity.getLeashHolder()!=null) return;
     *     c.scheduleScript(0, function (c)
     *     {
     *         entity.setLeashHolder(player);
     *     });
     * }
     * }</pre>
     *
     * @return the leash holder of this entity
     */
    IScriptEntity getLeashHolder();

    /**
     * Clears the leash holder of this entity.
     *
     * <pre>{@code
     * //free all leashed entities in the world
     * function main(c)
     * {
     *     c.getServer().getEntities("@e[type=!player]").forEach(function(entity){
     *         entity.clearLeashHolder(true); //true to drop the lead
     *     });
     * }
     * }</pre>
     *
     * @param dropLead whether to drop the lead item
     * @return whether the leash holder was cleared successfully
     */
    boolean clearLeashHolder(boolean dropLead);

    /**
     * Set entity's modifier to a certain value. In Minecraft 1.20.1 attribute IDs
     * look like {@code "generic.movement_speed"} or
     * {@code "minecraft:generic.max_health"}.
     *
     * <pre>{@code
     *     c.getSubject().setModifier("generic.movement_speed", 0.5);
     * }</pre>
     */
    public void setModifier(String modifierName, double value);

    /**
     * Set the default scripted modifier of an attribute with an explicit operation:
     * {@code "add"}, {@code "multiply_base"} or {@code "multiply_total"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().setModifier("generic.movement_speed", 0.1, "multiply_base");
     * }
     * }</pre>
     */
    public void setModifier(String attributeId, double value, String operation);

    /**
     * Set a named scripted modifier on an attribute. Multiple named modifiers can
     * coexist on the same attribute because each name gets its own deterministic UUID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().setModifier("generic.max_health", "health_bonus", 10, "add");
     * }
     * }</pre>
     */
    public void setModifier(String attributeId, String modifierId, double value, String operation);

    /**
     * Set a modifier with an explicit UUID, display name, value and operation.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var UUID = Java.type("java.util.UUID");
     *     var id = UUID.randomUUID();
     *
     *     c.getSubject().setModifier("generic.attack_damage", id, "Rage bonus", 4, "add");
     * }
     * }</pre>
     */
    public void setModifier(String attributeId, UUID uuid, String name, double value, String operation);

    /**
     * Set a modifier with a UUID string or modifier ID, display name, value and
     * operation. If the given ID isn't a valid UUID, a deterministic UUID is
     * derived from it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     // "bonus" is not a UUID, so a deterministic UUID is derived from it
     *     c.getSubject().setModifier("generic.max_health", "bonus", "Bonus Health", 10, "add");
     * }
     * }</pre>
     */
    public void setModifier(String attributeId, String modifierId, String name, double value, String operation);

    /**
     * Return the value of the default scripted modifier of an attribute.
     *
     * <pre>{@code
     *     c.send(c.getSubject().getModifier("generic.movement_speed"));
     * }</pre>
     */
    public double getModifier(String modifierName);

    /**
     * Remove the default scripted modifier from an attribute.
     *
     * <pre>{@code
     *     c.getSubject().removeModifier("generic.movement_speed");
     * }</pre>
     */
    public void removeModifier(String modifierName);

    /**
     * Remove all the modifiers from all attributes of the entity.
     *
     * <pre>{@code
     *     c.getSubject().removeAllModifiers();
     * }</pre>
     */
    public void removeAllModifiers();

    /**
     * Set an attribute's base value.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var applied = c.getSubject().setAttributeBase("generic.max_health", 30);
     *
     *     c.send("Attribute updated: " + applied);
     * }
     * }</pre>
     *
     * @return whether the attribute exists on this entity.
     */
    public boolean setAttributeBase(String attributeId, double value);

    /**
     * Get an attribute's base value, or 0 if the attribute is not present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Base max health: " + c.getSubject().getAttributeBase("generic.max_health"));
     * }
     * }</pre>
     */
    public double getAttributeBase(String attributeId);

    /**
     * Get an attribute's final value (base plus all modifiers), or 0 if the
     * attribute is not present.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Final max health: " + c.getSubject().getAttributeValue("generic.max_health"));
     * }
     * }</pre>
     */
    public double getAttributeValue(String attributeId);

    /**
     * Alias for {@link #setAttributeBase(String, double)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().setBaseValue("generic.movement_speed", 0.15);
     * }
     * }</pre>
     */
    public boolean setBaseValue(String attributeId, double value);

    /**
     * Alias for {@link #getAttributeBase(String)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Base speed: " + c.getSubject().getBaseValue("generic.movement_speed"));
     * }
     * }</pre>
     */
    public double getBaseValue(String attributeId);

    /**
     * Add or replace a named modifier on an attribute. Operation names are
     * {@code "add"}, {@code "multiply_base"} and {@code "multiply_total"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var added = c.getSubject().addAttributeModifier("generic.max_health", "armor_bonus", 4, "add");
     *
     *     c.send("Modifier added: " + added);
     * }
     * }</pre>
     *
     * @return whether the modifier was applied.
     */
    public boolean addAttributeModifier(String attributeId, String modifierId, double value, String operation);

    /**
     * Check whether a named modifier exists on an attribute.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().hasAttributeModifier("generic.max_health", "armor_bonus"))
     *     {
     *         c.send("The armor bonus modifier is active.");
     *     }
     * }
     * }</pre>
     */
    public boolean hasAttributeModifier(String attributeId, String modifierId);

    /**
     * Remove a named modifier from an attribute.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var removed = c.getSubject().removeAttributeModifier("generic.max_health", "armor_bonus");
     *
     *     c.send("Modifier removed: " + removed);
     * }
     * }</pre>
     *
     * @return whether the modifier was present and removed.
     */
    public boolean removeAttributeModifier(String attributeId, String modifierId);

    /**
     * Remove all modifiers from the given attribute.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().clearAttributeModifiers("generic.max_health");
     * }
     * }</pre>
     */
    public void clearAttributeModifiers(String attributeId);

    /**
     * Get all modifiers currently present on an attribute.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var modifiers = c.getSubject().getAttributeModifiers("generic.max_health");
     *
     *     for each (var modifier in modifiers)
     *     {
     *         c.send(modifier.getName() + ": " + modifier.getValue() + " (" + modifier.getOperation() + ")");
     *     }
     * }
     * }</pre>
     */
    public List<IScriptAttributeModifier> getAttributeModifiers(String attributeId);

    /* StatusEffect effects */

    /**
     * Apply given potion effect on the entity for given duration, with given amplifier,
     * and optionally with particles.
     *
     * <p><b>Attention</b>: potion effects work only with living base entities, so check for
     * {@link #isLivingBase()}! You can get the potion effect using
     * {@link IScriptFactory#getPotion(String)}.</p>
     *
     * <pre>{@code
     *    var slowness = mappet.getPotion("slowness");
     *    var subject = c.getSubject();
     *
     *    subject.applyPotion(slowness, 200, 1, false);
     * }</pre>
     *
     * @param potion StatusEffect that should be applied.
     * @param duration Duration of the effect in ticks (<code>20</code> ticks = <code>1</code> second).
     * @param amplifier How strong is potion effect.
     * @param particles Whether potion effect's particles should be emitted.
     * @return whether the effect was added.
     */
    public boolean applyPotion(StatusEffect potion, int duration, int amplifier, boolean particles);

    /**
     * Apply a potion effect with control over ambient, particles and icon flags.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var speed = mappet.getPotion("speed");
     *     var subject = c.getSubject();
     *
     *     if (subject.isLivingBase())
     *     {
     *         subject.applyPotion(speed, 200, 1, false, true, true);
     *     }
     * }
     * }</pre>
     *
     * @return whether the effect was added.
     */
    public boolean applyPotion(StatusEffect potion, int duration, int amplifier, boolean ambient, boolean particles, boolean showIcon);

    /**
     * Check whether given potion effect is present on this entity.
     *
     * <p><b>Attention</b>: potion effects work only with living base entities, so check for
     * {@link #isLivingBase()}! You can get the potion effect using
     * {@link IScriptFactory#getPotion(String)}.</p>
     *
     * <pre>{@code
     *    var slowness = mappet.getPotion("slowness");
     *    var subject = c.getSubject();
     *
     *    if (subject.hasPotion(slowness))
     *    {
     *        subject.send("You're kind of slow, my dude...");
     *    }
     * }</pre>
     */
    public boolean hasPotion(StatusEffect potion);

    /**
     * Check whether a potion effect with the given registry ID is present, for
     * example {@code "minecraft:speed"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().hasPotion("minecraft:speed"))
     *     {
     *         c.send("The entity is affected by speed.");
     *     }
     * }
     * }</pre>
     */
    public boolean hasPotion(String potionId);

    /**
     * Get remaining duration of a potion effect in ticks, or 0 if absent.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var speed = mappet.getPotion("speed");
     *     var duration = c.getSubject().getPotionDuration(speed);
     *
     *     c.send("Speed lasts for " + duration + " ticks.");
     * }
     * }</pre>
     */
    public int getPotionDuration(StatusEffect potion);

    /**
     * Get remaining duration of a potion effect by registry ID in ticks, or 0 if absent.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ticks = c.getSubject().getPotionDuration("minecraft:speed");
     *
     *     c.send("Speed lasts for " + ticks + " ticks.");
     * }
     * }</pre>
     */
    public int getPotionDuration(String potionId);

    /**
     * Get amplifier of a potion effect, or 0 if absent.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var speed = mappet.getPotion("speed");
     *     var amplifier = c.getSubject().getPotionAmplifier(speed);
     *
     *     c.send("Amplifier: " + amplifier);
     * }
     * }</pre>
     */
    public int getPotionAmplifier(StatusEffect potion);

    /**
     * Get amplifier of a potion effect by registry ID, or 0 if absent.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var level = c.getSubject().getPotionAmplifier("minecraft:speed") + 1;
     *
     *     c.send("Speed level: " + level);
     * }
     * }</pre>
     */
    public int getPotionAmplifier(String potionId);

    /**
     * Get all active potion effects on this entity as read-only snapshots.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var effects = c.getSubject().getActivePotions();
     *
     *     for each (var effect in effects)
     *     {
     *         c.send(effect.getId() + " (" + effect.getAmplifier() + ") for " + effect.getDuration() + " ticks");
     *     }
     * }
     * }</pre>
     */
    public List<IScriptPotionEffect> getActivePotions();

    /**
     * Remove given potion effect from this entity.
     *
     * <p><b>Attention</b>: potion effects work only with living base entities, so check for
     * {@link #isLivingBase()}! You can get the potion effect using
     * {@link IScriptFactory#getPotion(String)}.</p>
     *
     * <pre>{@code
     *    var slowness = mappet.getPotion("slowness");
     *    var subject = c.getSubject();
     *
     *    if (subject.removePotion(slowness))
     *    {
     *        subject.send("I made you faster, no need to thank me ;)");
     *    }
     * }</pre>
     *
     * @return <code>true</code> if there was effect, and it was successfully removed,
     * <code>false</code> if had no given effect present.
     */
    public boolean removePotion(StatusEffect potion);

    /**
     * Remove a potion effect by registry ID, for example {@code "minecraft:speed"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var removed = c.getSubject().removePotion("minecraft:slowness");
     *
     *     c.send("Potion removed: " + removed);
     * }
     * }</pre>
     *
     * @return whether the effect was present and removed.
     */
    public boolean removePotion(String potionId);

    /**
     * Remove all potion effects from this entity.
     *
     * <p><b>Attention</b>: potion effects work only with living base entities, so check for
     * {@link #isLivingBase()}! You can get the potion effect using
     * {@link IScriptFactory#getPotion(String)}.</p>
     *
     * <pre>{@code
     *    var subject = c.getSubject();
     *
     *    subject.clearPotions();
     *    subject.send("You've been freed from all potion effects!");
     * }</pre>
     */
    public void clearPotions();

    /* Mappet stuff */

    /**
     * Get entity's states (if it has some, only players and NPCs have states).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getSubject().getStates()
     *     states.add("run", 1)
     *
     *     c.send("state run: \u00A76"+states.getNumber("run"))
     * }
     * }</pre>
     *
     * @return entity's states, or null if this entity doesn't have states.
     */
    public IMappetStates getStates();

    /**
     * Get entity's morph (works with player and NPCs).
     *
     * <pre>{@code
     *    // Assuming s is a player
     *    var s = c.getSubject();
     *    var morph = mappet.createMorph("{Name:\"blockbuster.alex\"}");
     *    var entityMorph = s.getMorph();
     *
     *    if (entityMorph != null && entityMorph.equals(morph))
     *    {
     *        c.send(s.getName() + " is morphed into Alex morph!");
     *    }
     * }</pre>
     */
    public AbstractMorph getMorph();

    /**
     * Set entity's morph (works with player and NPCs).
     *
     * <pre>{@code
     *    var morph = mappet.createMorph("{Name:\"blockbuster.alex\"}");
     *
     *    // Assuming c.getSubject() is a player or an NPC
     *    c.getSubject().setMorph(morph);
     * }</pre>
     *
     * @return if entity's morph was changed successfully.
     */
    public boolean setMorph(AbstractMorph morph);

    /**
     * Display a world morph to all players that see this entity (including themselves).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var s = c.getSubject();
     *     var morph = mappet.createMorph('{Name:"item"}');
     *
     *     s.displayMorph(morph, 100, 0, s.getHeight() + 0.5, 0);
     * }
     * }</pre>
     */
    public default void displayMorph(AbstractMorph morph, int expiration, double x, double y, double z)
    {
        this.displayMorph(morph, expiration, x, y, z, true);
    }

    /**
     * Display a world morph to all players that see this entity (including themselves) with
     * toggleable following rotation.
     *
     * <pre>{@code
     *    var s = c.getSubject();
     *    var morph = mappet.createMorph('{Name:"item"}');
     *
     *    s.displayMorph(morph, 100, 0, s.getHeight() + 0.5, 0, true);
     * }</pre>
     *
     * @param morph Morph that will be displayed (if <code>null</code>, then it won't send anything).
     * @param expiration For how many ticks will this displayed morph exist on the client side.
     * @param rotate Whether attached world morph should replicate entity's rotation (i.e. copy head rotation).
     */
    public default void displayMorph(AbstractMorph morph, int expiration, double x, double y, double z, boolean rotate)
    {
        this.displayMorph(morph, expiration, x, y, z, 0, 0, rotate);
    }

    /**
     * Display a world morph to all players that see this entity (including themselves)
     * toggleable following rotation and rotation offsets.
     *
     * <pre>{@code
     *    var s = c.getSubject();
     *    var morph = mappet.createMorph('{Name:"item"}');
     *
     *    s.displayMorph(morph, 100, 0, s.getHeight() + 0.5, 0, 180, 0, true);
     * }</pre>
     *
     * @param morph Morph that will be displayed (if <code>null</code>, then it won't send anything).
     * @param expiration For how many ticks will this displayed morph exist on the client side.
     * @param yaw Horizontal rotation in degrees.
     * @param pitch Vertical rotation in degrees.
     * @param rotate Whether attached world morph should replicate entity's rotation (i.e. copy head rotation).
     */
    public default void displayMorph(AbstractMorph morph, int expiration, double x, double y, double z, float yaw, float pitch, boolean rotate)
    {
        this.displayMorph(morph, expiration, x, y, z, yaw, pitch, rotate, null);
    }

    /**
     * Display a world morph to given player that sees this entity
     * toggleable following rotation and rotation offsets.
     *
     * <pre>{@code
     *    // Show this morph only to Notch
     *    var s = c.getSubject();
     *    var morph = mappet.createMorph('{Name:"item"}');
     *
     *    s.displayMorph(morph, 100, 0, s.getHeight() + 0.5, 0, 180, 0, true, c.getServer().getPlayer("Notch"));
     * }</pre>
     *
     * @param morph Morph that will be displayed (if <code>null</code>, then it won't send anything).
     * @param expiration For how many ticks will this displayed morph exist on the client side.
     * @param yaw Horizontal rotation in degrees.
     * @param pitch Vertical rotation in degrees.
     * @param rotate Whether attached world morph should replicate entity's rotation (i.e. copy head rotation).
     * @param player The player that only should see the morph, or null for everyone.
     */
    public void displayMorph(AbstractMorph morph, int expiration, double x, double y, double z, float yaw, float pitch, boolean rotate, IScriptPlayer player);

    /**
     * Spawn a BB gun projectile. It works only if Blockbuster mod is present.
     *
     * <p>ProTip: To get the gun props' NBT code, configure a desired BB gun, and grab it into
     * you main hand. Execute <code>/item_nbt false</code> command in the chat, paste the NBT
     * into the script, and remove {Gun: in the beginning and a } in the end.</p>
     *
     * <pre>{@code
     *     c.getSubject().shootBBGunProjectile('{Gun:{Damage:1.0f,Projectile:{Meta:0b,Block:"minecraft:stone",Name:"block"},Gravity:0.0f}}')
     * }</pre>
     */
    public IScriptEntity shootBBGunProjectile(String gunPropsNBT);

    /**
     * Executes a command as a entity.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        c.getSubject().executeCommand("/kill");
     *    }
     * }</pre>
     */
    public int executeCommand(String command);

    /**
     * Execute for the entity a script with a given script name
     * and the default function "main".
     *
     * <pre>{@code
     *    c.getSubject().executeScript("example_script.js");
     * }</pre>
     *
     * @param scriptName The name of the script to execute.
     */
    public void executeScript(String scriptName);

    /**
     * Execute for the entity a script with a given script name.
     *
     * <pre>{@code
     *    c.getSubject().executeScript("example_script.js", "custom_function");
     * }</pre>
     * @param function The name of the function within the script to execute.
     */
    public void executeScript(String scriptName, String function);


    /**
     * Execute for the entity a script with a given script name and arguments.
     *
     * <pre>{@code
     * c.getSubject().executeScript("example_script.js", "func_with_context", c, 1, 2, 3);
     * c.getSubject().executeScript("example_script.js", "func_without_context", 1, 2, 3);
     *
     * // example_script.js
     * function func_with_context(c, arg1, arg2, arg3)
     * {
     *     c.getSubject().send("arg1: " + arg1 + ", arg2: " + arg2 + ", arg3: " + arg3);
     * }
     *
     * function func_without_context(arg1, arg2, arg3)
     * {
     *     print("arg1: " + arg1 + ", arg2: " + arg2 + ", arg3: " + arg3);
     * }
     * }</pre>
     * @param scriptName The name of the script to execute.
     * @param function The name of the function within the script to execute.
     * @param args The arguments to pass to the function.
     */
    void executeScript(String scriptName, String function, Object... args);

    /**
     * Lock the entity's position.
     *
     * <pre>{@code
     * var s = c.getSubject();
     * var pos = s.getPosition();
     * s.lockPosition(pos.x, pos.y, pos.z);
     * }</pre>
     *
     * @param x X position
     * @param y Y position
     * @param z Z position
     */
    public void lockPosition(double x, double y, double z);

    /**
     * Unlock the entity's position.
     *
     * <pre>{@code
     *    c.getSubject().unlockPosition();
     * }</pre>
     */
    public void unlockPosition();

    /**
     * Check if the entity's position is locked.
     *
     * <pre>{@code
     *    if (c.getSubject().isPositionLocked())
     *    {
     *        // Do something
     *    }
     * }</pre>
     */
    public boolean isPositionLocked();

    /**
     * Lock the entity's rotation.
     *
     * <pre>{@code
     * var s = c.getSubject();
     * var rot = s.getRotations();
     * s.lockRotation(rot.y, rot.x, rot.z);
     * }</pre>
     *
     * @param yaw Yaw rotation
     * @param pitch Pitch rotation
     * @param yawHead Yaw rotation of the head
     */
    public void lockRotation(float yaw, float pitch, float yawHead);

    /**
     * Unlock the entity's rotation.
     *
     * <pre>{@code
     *    c.getSubject().unlockRotation();
     * }</pre>
     */
    public void unlockRotation();

    /**
     * Check if the entity's rotation is locked.
     *
     * <pre>{@code
     *    if (c.getSubject().isRotationLocked())
     *    {
     *        // Do something
     *    }
     * }</pre>
     */
    public boolean isRotationLocked();

    /**
     * <p>Moves the entity to the specified position (<b>x, y, z</b>)
     * with the given <b>interpolation type</b> and <b>duration</b>.
     * The following interpolation types are supported:</p>
     * <ul>
     *     <li>§7linear§r</li>
     *     <li>§7quad_in§r</li>
     *     <li>§7quad_out§r</li>
     *     <li>§7quad_inout§r</li>
     *     <li>§7cubic_in§r</li>
     *     <li>§7cubic_out§r</li>
     *     <li>§7cubic_inout§r</li>
     *     <li>§7exp_in§r</li>
     *     <li>§7exp_out§r</li>
     *     <li>§7exp_inout§r</li>
     *     <li>§7back_in§r</li>
     *     <li>§7back_out§r</li>
     *     <li>§7back_inout§r</li>
     *     <li>§7elastic_in§r</li>
     *     <li>§7elastic_out§r</li>
     *     <li>§7elastic_inout§r</li>
     *     <li>§7bounce_in§r</li>
     *     <li>§7bounce_out§r</li>
     *     <li>§7bounce_inout§r</li>
     *     <li>§7sine_in§r</li>
     *     <li>§7sine_out§r</li>
     *     <li>§7sine_inout§r</li>
     *     <li>§7quart_in§r</li>
     *     <li>§7quart_out§r</li>
     *     <li>§7quart_inout§r</li>
     *     <li>§7quint_in§r</li>
     *     <li>§7quint_out§r</li>
     * </ul>
     *
     * <pre>{@code
     *    var s = c.getSubject();
     *    var pos = s.getPosition();
     *    s.moveTo("quad_out", 30, pos.x, pos.y+2, pos.z, false);
     * }</pre>
     *
     * @param interpolation The interpolation type used for the movement.
     * @param durationTicks The duration of the movement in ticks.
     * @param x The target x-coordinate for the entity.
     * @param y The target y-coordinate for the entity.
     * @param z The target z-coordinate for the entity.
     * @param disableAI Whether to temporarily disable AI while moving. The
     *                  previous AI state is restored when the movement finishes.
     */
    public void moveTo(String interpolation, int durationTicks, double x, double y, double z, boolean disableAI);

    /**
     * Cancel the active scripted movement animation. The entity stays at its
     * current position and AI disabled by the animation is restored.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *     var pos = subject.getPosition();
     *
     *     subject.moveTo("linear", 60, pos.x + 10, pos.y, pos.z, true);
     *     subject.cancelMoveTo();
     * }
     * }</pre>
     */
    public void cancelMoveTo();

    /**
     * Alias for {@link #cancelMoveTo()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().stopMoving();
     * }
     * }</pre>
     */
    public void stopMoving();

    /* Entity AI */

    /**
     * Makes the entity observe the given entity.
     *
     * <pre>{@code
     *    c.getSubject().observe(null); //to stop observing
     * }</pre>
     *
     * @param entity The entity to observe
     */
    public void observe(IScriptEntity entity);

    /**
     * Get the entity this entity is currently observing, or null if it isn't
     * observing anyone.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var observed = c.getSubject().getObservedEntity();
     *
     *     if (observed !== null)
     *     {
     *         c.send("Observing " + observed.getName());
     *     }
     * }
     * }</pre>
     */
    public IScriptEntity getObservedEntity();

    /**
     * Stop observing the current entity and clear the custom look-at goal.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().clearObservedEntity();
     * }
     * }</pre>
     */
    public void clearObservedEntity();

    /**
     * Adds a patrol point to the entity
     *
     * <pre>{@code
     *     var s = c.getSubject();
     *     s.addEntityPatrol(440, 117, 640, 1, true, "particle heart ~ ~1 ~ 0.2 0.2 0.2 1")
     *     s.addEntityPatrol(444, 117, 640, 1, true, "particle angryVillager ~ ~1 ~ 0.2 0.2 0.2 1")
     * }</pre>
     *
     * @param x x coordinate
     * @param y y coordinate
     * @param z z coordinate
     * @param speed speed of the entity
     * @param shouldCirculate should the entity patrol the points in a loop
     * @param executeCommandOnArrival command to execute when the entity arrives at the point
     */
    public void addEntityPatrol(double x, double y, double z, double speed, boolean shouldCirculate, String executeCommandOnArrival);

    /**
     * Clears all patrol points from the entity
     *
     * <pre>{@code
     * c.getSubject().clearEntityPatrols();
     * }</pre>
     */
    public void clearEntityPatrols();

    /**
     * Get all patrol points of this entity. Each point is returned as the
     * block position vector where the entity should walk.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var points = c.getSubject().getEntityPatrolPoints();
     *
     *     for each (var point in points)
     *     {
     *         c.send("Patrol point: " + point.x + ", " + point.y + ", " + point.z);
     *     }
     * }
     * }</pre>
     */
    public List<ScriptVector> getEntityPatrolPoints();

    /**
     * Remove a patrol point at the given index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().removeEntityPatrolPoint(0);
     * }
     * }</pre>
     */
    public void removeEntityPatrolPoint(int index);

    /**
     * Sets the entity's AI to look with specific rotations
     *
     * <pre>{@code
     *     c.getSubject().setRotationsAI(0, 90, 0);
     * }</pre>
     */
    public void setRotationsAI(float yaw, float pitch, float yawHead);

    /**
     * Clears the entity's AI rotations
     *
     * <pre>{@code
     *     c.getSubject().clearRotationsAI();
     * }</pre>
     */
    public void clearRotationsAI();

    /**
     * Executes a command at a specific frequency on an entity.
     *
     * <pre>{@code
     *    c.getSubject().executeRepeatingCommand("/tp @s ~ ~2 ~", 20);
     */
    public void executeRepeatingCommand(String command, int frequency);

    /**
     * Removes a repeating command from an entity.
     *
     * <pre>{@code
     *    c.getSubject().removeRepeatingCommand("/tp @s ~ ~2 ~");
     * }</pre>
     */
    public void removeRepeatingCommand(String command);

    /**
     * Clears all the repeating commands of an entity.
     *
     * <pre>{@code
     *    c.getSubject().clearAllRepeatingCommands();
     * }</pre>
     */
    public void clearAllRepeatingCommands();

    /**
     * Get all repeating commands currently attached to this entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var commands = c.getSubject().getRepeatingCommands();
     *
     *     for each (var command in commands)
     *     {
     *         c.send(command);
     *     }
     * }
     * }</pre>
     */
    public List<String> getRepeatingCommands();

    /**
     * Check whether this entity has the given repeating command.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (c.getSubject().hasRepeatingCommand("/tp @s ~ ~2 ~"))
     *     {
     *         c.send("The repeating command is active.");
     *     }
     * }
     * }</pre>
     */
    public boolean hasRepeatingCommand(String command);

    /**
     * Get the registry key of the dimension this entity is in, e.g. "minecraft:overworld".
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Dimension: " + c.getSubject().getDimensionKey());
     * }
     * }</pre>
     */
    public String getDimensionKey();

    /**
     * Teleport this entity to another dimension by its registry key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var success = c.getSubject().setDimension("minecraft:the_nether");
     *
     *     c.send("Teleported: " + success);
     * }
     * }</pre>
     */
    public boolean setDimension(String dimensionKey);

    /**
     * Teleport this entity to a position in the given world and dimension.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var world = c.getServer().getWorld("minecraft:the_nether");
     *
     *     if (world !== null)
     *     {
     *         c.getSubject().teleport(world, 0, 64, 0, 0, 0);
     *     }
     * }
     * }</pre>
     */
    public void teleport(IScriptWorld world, double x, double y, double z, float yaw, float pitch);

    /**
     * Get entities in this entity's world matching a command selector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var nearby = c.getSubject().getEntities("@e[type=zombie,distance=..10]");
     *
     *     c.send("Zombies nearby: " + nearby.size());
     * }
     * }</pre>
     */
    public List<IScriptEntity> getEntities(String selector);

    /**
     * Get entities matching a command selector with coordinates relative to the given position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var zombies = c.getSubject().getEntities("@e[type=zombie,distance=..16]", 100, 64, 100);
     *
     *     c.send("Zombies around spawn: " + zombies.size());
     * }
     * }</pre>
     */
    public List<IScriptEntity> getEntities(String selector, double x, double y, double z);

    /**
     * Schedule a script function to run after the given delay ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().scheduleScript("example_script.js", "onTimer", 20);
     * }
     * }</pre>
     */
    public void scheduleScript(String script, String function, int delayTicks);

    /**
     * Schedule a script function with arguments to run after the given delay ticks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().scheduleScript("example_script.js", "onTimer", 20, "hello", 42);
     * }
     * }</pre>
     */
    public void scheduleScript(String script, String function, int delayTicks, Object... args);

    /**
     * Ray trace from this entity's eyes with explicit entity and fluid toggles.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var result = c.getSubject().rayTrace(32, true, true);
     *
     *     if (result.isBlock())
     *     {
     *         c.send("Block hit: " + result.getBlockState().getId());
     *     }
     * }
     * }</pre>
     */
    public IScriptRayTrace rayTrace(double maxDistance, boolean hitEntities, boolean hitFluids);

    /**
     * Ray trace from this entity's eyes ignoring the listed entities (itself is always ignored).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *     var other = c.getObject();
     *     var result = subject.rayTrace(32, other);
     *
     *     if (result.isEntity())
     *     {
     *         c.send("Hit " + result.getEntity().getName());
     *     }
     * }
     * }</pre>
     */
    public IScriptRayTrace rayTrace(double maxDistance, IScriptEntity... ignore);

    /**
     * Play a sound at this entity's position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().playSound("entity.experience_orb.pickup", 1, 1);
     * }
     * }</pre>
     */
    public void playSound(String event, float volume, float pitch);

    /**
     * Play a sound with category at this entity's position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.getSubject().playSound("entity.experience_orb.pickup", "player", 1, 1);
     * }
     * }</pre>
     */
    public void playSound(String event, String category, float volume, float pitch);
}