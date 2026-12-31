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
 */
public interface IScriptEntity
{
    /** Direct Minecraft entity instance. */
    Entity getMinecraftEntity();

    /** World in which this entity currently is. */
    IScriptWorld getWorld();

    /** Entity UUID as a string. */
    String getUniqueId();

    /** Entity display name. */
    String getName();

    /** Registry ID of the entity type, e.g. {@code minecraft:zombie}. */
    String getEntityId();

    /** Entity position. */
    ScriptVector getPosition();

    /** Local-only teleport. */
    void setPosition(double x, double y, double z);

    /** Entity motion. */
    ScriptVector getMotion();

    /** Local-only motion change. */
    void setMotion(double x, double y, double z);

    /** Pitch, yaw and head yaw. */
    ScriptVector getRotations();

    /** Local-only rotation change. */
    void setRotations(float pitch, float yaw, float yawHead);

    float getPitch();

    float getYaw();

    float getYawHead();

    /** Direction the entity is looking at. */
    ScriptVector getLook();

    float getEyeHeight();

    float getWidth();

    float getHeight();

    /** Health of a living entity, or 0. */
    float getHp();

    /** Maximum health of a living entity, or 0. */
    float getMaxHp();

    boolean isAlive();

    boolean isDead();

    boolean isLivingBase();

    boolean isPlayer();

    boolean isItem();

    boolean isSneaking();

    boolean isSprinting();

    boolean isOnGround();

    boolean isInWater();

    boolean isInLava();

    boolean isBurning();

    boolean isChild();

    boolean isGlowing();

    boolean isSilent();

    /** Age in ticks. */
    int getAge();

    /** Dimension ID: 0 - overworld, -1 - nether, 1 - end. */
    int getDimension();

    /** Bounding box of this entity. */
    ScriptBox getBoundingBox();

    /** Ray trace including entities. */
    IScriptRayTrace rayTrace(double maxDistance);

    /** Ray trace blocks only. */
    IScriptRayTrace rayTraceBlock(double maxDistance);

    /** Current attack target, or null. */
    IScriptEntity getTarget();

    /** Local-only target change for mobs. */
    void setTarget(IScriptEntity entity);

    /** Local-only mount. */
    void mount(IScriptEntity entity);

    /** Local-only dismount. */
    void dismount();

    /** Combined block/sky light at the entity's eyes. */
    int getCombinedLight();

    float getFallDistance();

    void setFallDistance(float distance);

    boolean isAttackable();

    boolean isUndead();

    boolean isWalking();

    /** Horizontal facing: north, south, east or west. */
    String getFacing();

    boolean isAIEnabled();

    void setAIEnabled(boolean enabled);

    float getAIMoveSpeed();

    void setAIMoveSpeed(float speed);

    boolean getNoClip();

    void setNoClip(boolean clip);

    void swingArm(int arm);

    /* Item setters, local-only */

    void setMainItem(IScriptItemStack stack);

    void setOffItem(IScriptItemStack stack);

    /** Item in the main hand, or null for non-living entities. */
    IScriptItemStack getMainItem();

    /** Item in the offhand, or null for non-living entities. */
    IScriptItemStack getOffItem();

    IScriptItemStack getHelmet();

    IScriptItemStack getChestplate();

    IScriptItemStack getLeggings();

    IScriptItemStack getBoots();

    /** Vehicle this entity rides, or null. */
    IScriptEntity getMount();

    /** Passengers of this entity. */
    List<IScriptEntity> getPassengers();

    /** Distance to another entity. */
    double distanceTo(IScriptEntity entity);

    /** Whether this entity intersects the given area. */
    boolean isInArea(double x1, double y1, double z1, double x2, double y2, double z2);

    /* Local-only setters */

    void setSneaking(boolean sneaking);

    void setSprinting(boolean sprinting);

    void setInvisible(boolean invisible);

    void setGlowing(boolean glowing);

    void setSilent(boolean silent);

    void setBurning(int seconds);

    /* Client-side introspection */

    /** Local morph of a player entity, or null. */
    AbstractMorph getMorph();

    /** Local-only morph change for a player entity. */
    boolean setMorph(AbstractMorph morph);

    /** Player skin texture identifier, or null for non-player entities. */
    String getSkin();

    boolean isUsingItem();

    /** Item currently being used, or null. */
    IScriptItemStack getUseItem();

    /** Ticks the current item has been in use. */
    int getUseTicks();

    /** Absorption health amount. */
    float getAbsorption();

    int getMaxAir();

    /** Active status effects of a living entity. */
    List<IScriptStatusEffect> getEffects();
}
