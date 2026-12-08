package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptEntity;
import mchorse.mappet.api.scripts.client.user.IScriptItemStack;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.data.ScriptBox;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.utils.EntityUtils;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

public class ClientScriptEntity implements IScriptEntity
{
    private final Entity entity;

    public ClientScriptEntity(Entity entity)
    {
        this.entity = entity;
    }

    @Override
    public Entity getMinecraftEntity()
    {
        return this.entity;
    }

    @Override
    public IScriptWorld getWorld()
    {
        return this.entity.getWorld() instanceof ClientWorld world ? new ClientScriptWorld(world) : null;
    }

    @Override
    public String getUniqueId()
    {
        return this.entity.getUuidAsString();
    }

    @Override
    public String getName()
    {
        return this.entity.getName().getString();
    }

    @Override
    public String getEntityId()
    {
        return net.minecraft.registry.Registries.ENTITY_TYPE.getId(this.entity.getType()).toString();
    }

    @Override
    public ScriptVector getPosition()
    {
        return new ScriptVector(this.entity.getX(), this.entity.getY(), this.entity.getZ());
    }

    @Override
    public void setPosition(double x, double y, double z)
    {
        if (Double.isNaN(x) || Double.isNaN(y) || Double.isNaN(z))
        {
            throw new IllegalArgumentException();
        }

        this.entity.setPosition(x, y, z);
    }

    @Override
    public ScriptVector getMotion()
    {
        return new ScriptVector(this.entity.getVelocity().x, this.entity.getVelocity().y, this.entity.getVelocity().z);
    }

    @Override
    public void setMotion(double x, double y, double z)
    {
        this.entity.setVelocity(x, y, z);
    }

    @Override
    public ScriptVector getRotations()
    {
        return new ScriptVector(this.getPitch(), this.getYaw(), this.getYawHead());
    }

    @Override
    public void setRotations(float pitch, float yaw, float yawHead)
    {
        if (Float.isNaN(pitch) || Float.isNaN(yaw) || Float.isNaN(yawHead))
        {
            throw new IllegalArgumentException();
        }

        this.entity.setPitch(pitch);
        this.entity.setYaw(yaw);
        this.entity.setHeadYaw(yawHead);
    }

    @Override
    public float getPitch()
    {
        return this.entity.getPitch();
    }

    @Override
    public float getYaw()
    {
        return this.entity.getYaw();
    }

    @Override
    public float getYawHead()
    {
        return this.entity.getHeadYaw();
    }

    @Override
    public ScriptVector getLook()
    {
        float pitch = -((this.entity.getPitch()) * ((float) Math.PI / 180F));
        float yaw = this.entity.getHeadYaw() * ((float) Math.PI / 180F);
        float x = -MathHelper.sin(yaw);
        float z = MathHelper.cos(yaw);
        float y = MathHelper.cos(pitch);

        return new ScriptVector(x * y, this.entity.getRotationVec(1F).y, z * y);
    }

    @Override
    public float getEyeHeight()
    {
        return EntityUtils.getEyeHeight(this.entity);
    }

    @Override
    public float getWidth()
    {
        return this.entity.getWidth();
    }

    @Override
    public float getHeight()
    {
        return this.entity.getHeight();
    }

    @Override
    public float getHp()
    {
        return this.entity instanceof LivingEntity living ? living.getHealth() : 0;
    }

    @Override
    public float getMaxHp()
    {
        return this.entity instanceof LivingEntity living ? living.getMaxHealth() : 0;
    }

    @Override
    public boolean isAlive()
    {
        return this.entity.isAlive();
    }

    @Override
    public boolean isDead()
    {
        return this.entity.isRemoved() || !this.entity.isAlive();
    }

    @Override
    public boolean isLivingBase()
    {
        return this.entity instanceof LivingEntity;
    }

    @Override
    public boolean isPlayer()
    {
        return this.entity instanceof PlayerEntity;
    }

    @Override
    public boolean isItem()
    {
        return this.entity instanceof ItemEntity;
    }

    @Override
    public boolean isSneaking()
    {
        return this.entity.isSneaking();
    }

    @Override
    public boolean isSprinting()
    {
        return this.entity.isSprinting();
    }

    @Override
    public boolean isOnGround()
    {
        return this.entity.isOnGround();
    }

    @Override
    public boolean isInWater()
    {
        return this.entity.isTouchingWater();
    }

    @Override
    public boolean isInLava()
    {
        return this.entity.isInLava();
    }

    @Override
    public boolean isBurning()
    {
        return this.entity.isOnFire();
    }

    @Override
    public boolean isChild()
    {
        return this.entity instanceof LivingEntity living && living.isBaby();
    }

    @Override
    public boolean isGlowing()
    {
        return this.entity.isGlowing();
    }

    @Override
    public boolean isSilent()
    {
        return this.entity.isSilent();
    }

    @Override
    public int getAge()
    {
        return this.entity.age;
    }

    @Override
    public int getDimension()
    {
        if (this.entity.getWorld() instanceof ClientWorld world)
        {
            return new ClientScriptWorld(world).getDimensionId();
        }

        return 0;
    }

    @Override
    public ScriptBox getBoundingBox()
    {
        Box box = this.entity.getBoundingBox();

        return new ScriptBox(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
    }

    @Override
    public IScriptItemStack getMainItem()
    {
        return this.entity instanceof LivingEntity living ? new ClientScriptItemStack(living.getMainHandStack()) : null;
    }

    @Override
    public IScriptItemStack getOffItem()
    {
        return this.entity instanceof LivingEntity living ? new ClientScriptItemStack(living.getOffHandStack()) : null;
    }

    @Override
    public IScriptItemStack getHelmet()
    {
        return this.entity instanceof LivingEntity living ? new ClientScriptItemStack(living.getEquippedStack(EquipmentSlot.HEAD)) : null;
    }

    @Override
    public IScriptItemStack getChestplate()
    {
        return this.entity instanceof LivingEntity living ? new ClientScriptItemStack(living.getEquippedStack(EquipmentSlot.CHEST)) : null;
    }

    @Override
    public IScriptItemStack getLeggings()
    {
        return this.entity instanceof LivingEntity living ? new ClientScriptItemStack(living.getEquippedStack(EquipmentSlot.LEGS)) : null;
    }

    @Override
    public IScriptItemStack getBoots()
    {
        return this.entity instanceof LivingEntity living ? new ClientScriptItemStack(living.getEquippedStack(EquipmentSlot.FEET)) : null;
    }

    @Override
    public IScriptEntity getMount()
    {
        Entity vehicle = this.entity.getVehicle();

        return vehicle == null ? null : new ClientScriptEntity(vehicle);
    }

    @Override
    public List<IScriptEntity> getPassengers()
    {
        List<IScriptEntity> passengers = new ArrayList<>();

        for (Entity passenger : this.entity.getPassengerList())
        {
            passengers.add(new ClientScriptEntity(passenger));
        }

        return passengers;
    }

    @Override
    public double distanceTo(IScriptEntity entity)
    {
        return entity == null ? 0 : this.entity.distanceTo(entity.getMinecraftEntity());
    }

    @Override
    public boolean isInArea(double x1, double y1, double z1, double x2, double y2, double z2)
    {
        return new Box(x1, y1, z1, x2, y2, z2).intersects(this.entity.getBoundingBox());
    }

    @Override
    public void setSneaking(boolean sneaking)
    {
        this.entity.setSneaking(sneaking);
    }

    @Override
    public void setSprinting(boolean sprinting)
    {
        this.entity.setSprinting(sprinting);
    }

    @Override
    public void setInvisible(boolean invisible)
    {
        this.entity.setInvisible(invisible);
    }

    @Override
    public void setGlowing(boolean glowing)
    {
        this.entity.setGlowing(glowing);
    }

    @Override
    public void setSilent(boolean silent)
    {
        this.entity.setSilent(silent);
    }

    @Override
    public void setBurning(int seconds)
    {
        this.entity.setFireTicks(seconds * 20);
    }
}
