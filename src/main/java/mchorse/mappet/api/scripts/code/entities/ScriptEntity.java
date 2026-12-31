package mchorse.mappet.api.scripts.code.entities;

import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.common.entity.EntityGunProjectile;
import mchorse.blockbuster.network.common.PacketModifyActor;
import mchorse.mappet.CommonProxy;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.code.ScriptRayTrace;
import mchorse.mappet.api.scripts.code.ScriptWorld;
import mchorse.mappet.api.scripts.code.entities.ai.EntitiesAIPatrol;
import mchorse.mappet.api.scripts.code.entities.ai.EntityAILookAtTarget;
import mchorse.mappet.api.scripts.code.entities.ai.repeatingCommand.EntityAIRepeatingCommand;
import mchorse.mappet.api.scripts.code.entities.ai.repeatingCommand.RepeatingCommandDataStorage;
import mchorse.mappet.api.scripts.code.entities.ai.rotations.EntityAIRotations;
import mchorse.mappet.api.scripts.code.entities.ai.rotations.RotationDataStorage;
import mchorse.mappet.api.scripts.code.items.ScriptItemStack;
import mchorse.mappet.api.scripts.code.mappet.MappetStates;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.IScriptRayTrace;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.data.ScriptBox;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.client.morphs.WorldMorph;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketEntityRotations;
import mchorse.mappet.network.common.scripts.PacketPlayAnimation;
import mchorse.mappet.network.common.scripts.PacketWorldMorph;
import mchorse.mappet.utils.EntityUtils;
import mchorse.mappet.utils.MappetText;
import mchorse.mappet.utils.RunnableExecutionFork;
import mchorse.mclib.utils.Interpolation;
import mchorse.mclib.utils.RayTracing;
import mchorse.metamorph.api.models.IMorphProvider;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.StringNbtReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.server.MinecraftServer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.Registries;
import net.minecraft.world.LightType;

import javax.script.ScriptException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ScriptEntity <T extends Entity> implements IScriptEntity
{
    protected T entity;

    protected IMappetStates states;

    public static IScriptEntity create(Entity entity)
    {
        if (entity instanceof ServerPlayerEntity)
        {
            return new ScriptPlayer((ServerPlayerEntity) entity);
        }
        else if (entity instanceof EntityNpc)
        {
            return new ScriptNpc((EntityNpc) entity);
        }
        else if (entity instanceof ItemEntity)
        {
            return new ScriptEntityItem((ItemEntity) entity);
        }
        else if (entity != null)
        {
            return new ScriptEntity<Entity>(entity);
        }

        return null;
    }

    protected ScriptEntity(T entity)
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
        return new ScriptWorld(this.entity.getWorld());
    }

    /* Entity properties */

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

        this.entity.teleport(x, y, z);
        //fix if multiple players were teleported to same position, they appear bugged to each other:
        if (this.entity instanceof ServerPlayerEntity)
        {
            ((ServerPlayerEntity) entity).networkHandler.requestTeleport(x, y, z, entity.getYaw(), entity.getPitch());
        }
    }

    @Override
    public int getDimension()
    {
        RegistryKey<World> key = this.entity.getWorld().getRegistryKey();

        return key == World.NETHER ? -1 : key == World.END ? 1 : 0;
    }

    @Override
    public void setDimension(int dimension)
    {
        // Check if the entity is already in the target dimension.
        if (this.getDimension() == dimension)
        {
            return;
        }

        if (dimension < -1 || dimension > 1)
        {
            throw new IllegalArgumentException("Dimension must be -1 (Nether), 0 (Overworld), or 1 (End).");
        }

        MinecraftServer minecraftServer = this.entity.getServer();
        RegistryKey<World> key = dimension == -1 ? World.NETHER : dimension == 1 ? World.END : World.OVERWORLD;
        ServerWorld worldServer = minecraftServer.getWorld(key);

        if (worldServer == null)
        {
            return;
        }

        if (this.entity instanceof ServerPlayerEntity)
        {
            ServerPlayerEntity player = (ServerPlayerEntity) entity;
            player.teleport(worldServer, player.getX(), player.getY(), player.getZ(), player.getYaw(), player.getPitch());
        }
        else
        {
            this.entity.moveToWorld(worldServer);
        }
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
    public void addMotion(double x, double y, double z)
    {
        this.entity.velocityModified = true;
        this.entity.addVelocity(x, y, z);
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

        this.entity.refreshPositionAndAngles(this.entity.getX(), this.entity.getY(), this.entity.getZ(), yaw, pitch);
        this.entity.setHeadYaw(yawHead);

        if (this.entity instanceof LivingEntity living)
        {
            living.bodyYaw = yawHead;
        }

        if (!this.isPlayer())
        {
            for (ServerPlayerEntity player : this.entity.getServer().getPlayerManager().getPlayerList())
            {
                if (player.getWorld() == this.entity.getWorld() && player.squaredDistanceTo(this.entity) <= 16384D)
                {
                    Dispatcher.sendTo(new PacketEntityRotations(this.entity.getId(), yaw, yawHead, pitch), player);
                }
            }
        }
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
        //this.entity.getLookVec() is not used because it does not work on entities that are not moving (but for players)
        //after many tests, this is the best way to get the most accurate look vector for all entities, whether they are moving or not
        float f1 = -((entity.getPitch()) * ((float)Math.PI / 180F));
        float f2 = (entity.getHeadYaw() * ((float)Math.PI / 180F));
        float f3 = -MathHelper.sin(f2);
        float f4 = MathHelper.cos(f2);
        float f6 = MathHelper.cos(f1);
        return new ScriptVector(f3 * f6, this.entity.getRotationVec(1F).y, f4 * f6);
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
        if (this.isLivingBase())
        {
            return ((LivingEntity) this.entity).getHealth();
        }

        return 0;
    }

    @Override
    public void setHp(float hp)
    {
        if (this.isLivingBase())
        {
            ((LivingEntity) this.entity).setHealth(hp);
        }
    }

    @Override
    public float getMaxHp()
    {
        if (this.isLivingBase())
        {
            return ((LivingEntity) this.entity).getMaxHealth();
        }

        return 0;
    }

    @Override
    public void setMaxHp(float hp)
    {
        if (this.isLivingBase() && hp > 0.0F)
        {
            ((LivingEntity) this.entity).getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(hp);
        }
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
    public void setBurning(int seconds)
    {
        if (seconds <= 0)
        {
            this.entity.extinguish();
        }
        else
        {
            this.entity.setOnFireFor(seconds);
        }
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

    /* Ray tracing */

    @Override
    public IScriptRayTrace rayTrace(double maxDistance)
    {
        return new ScriptRayTrace(RayTracing.rayTraceWithEntity(this.entity, maxDistance));
    }

    @Override
    public IScriptRayTrace rayTraceBlock(double maxDistance)
    {
        return new ScriptRayTrace(RayTracing.rayTrace(this.entity, maxDistance, 0));
    }

    /* Items */

    @Override
    public IScriptItemStack getMainItem()
    {
        if (this.isLivingBase())
        {
            return ScriptItemStack.create(((LivingEntity) this.entity).getMainHandStack());
        }

        return ScriptItemStack.EMPTY;
    }

    @Override
    public void setMainItem(IScriptItemStack stack)
    {
        this.setItem(Hand.MAIN_HAND, stack);
    }

    @Override
    public IScriptItemStack getOffItem()
    {
        if (this.isLivingBase())
        {
            return ScriptItemStack.create(((LivingEntity) this.entity).getOffHandStack());
        }

        return ScriptItemStack.EMPTY;
    }

    @Override
    public void setOffItem(IScriptItemStack stack)
    {
        this.setItem(Hand.OFF_HAND, stack);
    }

    private void setItem(Hand hand, IScriptItemStack stack)
    {
        if (stack == null)
        {
            stack = ScriptItemStack.EMPTY;
        }

        if (this.isLivingBase())
        {
            ((LivingEntity) this.entity).setStackInHand(hand, stack.getMinecraftItemStack().copy());
        }
    }

    @Override
    public void giveItem(IScriptItemStack stack)
    {
        this.giveItem(stack, true, true);
    }

    @Override
    public void giveItem(IScriptItemStack stack, boolean playSound, boolean dropIfInventoryFull)
    {
        if (stack == null || stack.isEmpty())
        {
            return;
        }

        if (this.isPlayer())
        {
            PlayerEntity player = (PlayerEntity) this.entity;
            ItemStack itemStack = stack.getMinecraftItemStack().copy();
            boolean flag = player.getInventory().insertStack(itemStack);

            if (flag)
            {
                if (playSound)
                {
                    player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.2F, ((player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
                }

                player.currentScreenHandler.sendContentUpdates();
            }
            else if (dropIfInventoryFull)
            {
                if (!player.getWorld().isClient)
                {
                    ItemEntity entityItem = new ItemEntity(player.getWorld(), player.getX(), player.getY(), player.getZ(), itemStack);

                    entityItem.setPickupDelay(0);

                    player.getWorld().spawnEntity(entityItem);
                }
            }
        }
        else if (this.isLivingBase())
        {
            if (this.entity instanceof LivingEntity)
            {
                LivingEntity living = (LivingEntity) this.entity;

                if (living.getMainHandStack().isEmpty())
                {
                    living.setStackInHand(Hand.MAIN_HAND, stack.getMinecraftItemStack().copy());
                }
                else if (living.getOffHandStack().isEmpty())
                {
                    living.setStackInHand(Hand.OFF_HAND, stack.getMinecraftItemStack().copy());
                }
                else
                {
                    living.dropStack(stack.getMinecraftItemStack().copy(), getEyeHeight());
                }
            }
        }
    }

    @Override
    public IScriptItemStack getHelmet()
    {
        if (this.entity instanceof LivingEntity)
        {
            return ScriptItemStack.create(((LivingEntity) this.entity).getEquippedStack(EquipmentSlot.HEAD).copy());
        }

        return ScriptItemStack.EMPTY;
    }

    @Override
    public IScriptItemStack getChestplate()
    {
        if (this.entity instanceof LivingEntity)
        {
            return ScriptItemStack.create(((LivingEntity) this.entity).getEquippedStack(EquipmentSlot.CHEST).copy());
        }

        return ScriptItemStack.EMPTY;
    }

    @Override
    public IScriptItemStack getLeggings()
    {
        if (this.entity instanceof LivingEntity)
        {
            return ScriptItemStack.create(((LivingEntity) this.entity).getEquippedStack(EquipmentSlot.LEGS).copy());
        }

        return ScriptItemStack.EMPTY;
    }

    @Override
    public IScriptItemStack getBoots()
    {
        if (this.entity instanceof LivingEntity)
        {
            return ScriptItemStack.create(((LivingEntity) this.entity).getEquippedStack(EquipmentSlot.FEET).copy());
        }

        return ScriptItemStack.EMPTY;
    }

    @Override
    public void setHelmet(IScriptItemStack itemStack)
    {
        this.entity.equipStack(EquipmentSlot.HEAD, itemStack == null ? ItemStack.EMPTY : itemStack.getMinecraftItemStack().copy());
    }

    @Override
    public void setChestplate(IScriptItemStack itemStack)
    {
        this.entity.equipStack(EquipmentSlot.CHEST, itemStack == null ? ItemStack.EMPTY : itemStack.getMinecraftItemStack().copy());
    }

    @Override
    public void setLeggings(IScriptItemStack itemStack)
    {
        this.entity.equipStack(EquipmentSlot.LEGS, itemStack == null ? ItemStack.EMPTY : itemStack.getMinecraftItemStack().copy());
    }

    @Override
    public void setBoots(IScriptItemStack itemStack)
    {
        this.entity.equipStack(EquipmentSlot.FEET, itemStack == null ? ItemStack.EMPTY : itemStack.getMinecraftItemStack().copy());
    }

    /* Entity meta */

    @Override
    public void setSpeed(float speed)
    {
        if (this.isLivingBase())
        {
            ((LivingEntity) this.entity).getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue((double) speed);
        }
    }

    @Override
    public IScriptEntity getTarget()
    {
        if (this.entity instanceof MobEntity)
        {
            return ScriptEntity.create(((MobEntity) this.entity).getTarget());
        }

        return null;
    }

    @Override
    public void setTarget(IScriptEntity entity)
    {

        if (this.entity instanceof MobEntity && entity == null)
        {
            MobEntity livingBase = (MobEntity) this.entity;

            /* This should be enough, but it does not work most of the time for some reason. */
            livingBase.setTarget(null);
            livingBase.setAttacker(null);

            /* So I solved it by spawning an armor stand and making the entity target it and removing it after 1 tick. */
            String id = "minecraft:armor_stand";
            double x = this.entity.getBlockPos().getX();
            double y = this.entity.getBlockPos().getY() - 1;
            double z = this.entity.getBlockPos().getZ();
            String nbt = "{Marker:1b,NoGravity:1,Invisible:1b,CustomName:\"target_canceler\"}";
            NbtCompound tag = new NbtCompound();

            try
            {
                tag = StringNbtReader.parse(nbt);
            }
            catch (Exception e)
            {
            }

            INBTCompound compound = new ScriptNBTCompound(tag);
            ScriptWorld world = new ScriptWorld(this.entity.getWorld());

            IScriptEntity targetCanceller = world.spawnEntity(id, x, y, z, compound);
            livingBase.setTarget((LivingEntity) targetCanceller.getMinecraftEntity());
            livingBase.setAttacker((LivingEntity) targetCanceller.getMinecraftEntity());
            targetCanceller.remove();
        }
        else if (this.entity instanceof MobEntity && entity != null && entity.isLivingBase())
        {
            MobEntity livingBase = (MobEntity) this.entity;

            livingBase.setTarget((LivingEntity) entity.getMinecraftEntity());
        }
    }

    @Override
    public boolean isAIEnabled()
    {
        if (this.entity instanceof MobEntity)
        {
            return !((MobEntity) this.entity).isAiDisabled();
        }

        return false;
    }

    @Override
    public void setAIEnabled(boolean enabled)
    {
        if (this.entity instanceof MobEntity)
        {
            ((MobEntity) this.entity).setAiDisabled(!enabled);
        }
    }

    @Override
    public String getUniqueId()
    {
        return this.entity.getUuidAsString();
    }

    @Override
    public String getEntityId()
    {
        Identifier rl = Registries.ENTITY_TYPE.getId(this.entity.getType());

        return rl == null ? "" : rl.toString();
    }

    @Override
    public int getTicks()
    {
        return this.entity.age;
    }

    @Override
    public int getCombinedLight()
    {
        BlockPos.Mutable pos = new BlockPos.Mutable(MathHelper.floor(this.entity.getX()), 0, MathHelper.floor(this.entity.getZ()));

        if (this.entity.getWorld().isChunkLoaded(pos))
        {
            pos.setY(MathHelper.floor(this.entity.getY() + this.entity.getStandingEyeHeight()));

            int block = this.entity.getWorld().getLightLevel(LightType.BLOCK, pos);
            int sky = this.entity.getWorld().getLightLevel(LightType.SKY, pos);

            return block << 4 | sky << 20;
        }

        return 0;
    }

    @Override
    public String getName()
    {
        return this.entity.getName().getString();
    }

    @Override
    public void setName(String name)
    {
        String safeName = name == null ? "" : name;

        this.entity.setCustomName(MappetText.literal(safeName));

        if (safeName.isEmpty())
        {
            this.entity.setCustomNameVisible(false);
        }
        else
        {
            this.entity.setCustomNameVisible(true);
        }
    }

    @Override
    public void setInvisible(boolean invisible)
    {
        this.entity.setInvisible(invisible);
    }

    @Override
    public INBTCompound getFullData()
    {
        return new ScriptNBTCompound(this.entity.writeNbt(new NbtCompound()));
    }

    @Override
    public void setFullData(INBTCompound data)
    {
        this.entity.readNbt(data.getNbtCompound());
    }

    @Override
    public INBTCompound getEntityData()
    {
        return new ScriptNBTCompound(mchorse.mappet.compat.EntityData.get(this.entity));
    }

    @Override
    public boolean isPlayer()
    {
        return this.entity instanceof PlayerEntity;
    }

    @Override
    @Deprecated
    public boolean isNpc()
    {
        return this.isNPC();
    }

    @Override
    public boolean isNPC()
    {
        return this.entity instanceof EntityNpc;
    }

    @Override
    public boolean isItem()
    {
        return this.entity instanceof ItemEntity;
    }

    @Override
    public boolean isLivingBase()
    {
        return this.entity instanceof LivingEntity;
    }

    @Override
    public boolean isSame(IScriptEntity entity)
    {
        return this.entity == entity.getMinecraftEntity();
    }

    @Override
    public boolean isEntityInRadius(IScriptEntity entity, double radius)
    {
        return this.entity.squaredDistanceTo(entity.getMinecraftEntity()) <= radius * radius;
    }

    @Override
    public boolean isInArea(double x1, double y1, double z1, double x2, double y2, double z2)
    {
        return new Box(x1, y1, z1, x2, y2, z2).intersects(this.entity.getBoundingBox());
    }

    @Override
    public void damage(float health)
    {
        if (this.isLivingBase())
        {
            this.entity.damage(this.entity.getWorld().getDamageSources().outOfWorld(), health);
        }
    }

    @Override
    public void damageAs(IScriptEntity entity, float damage)
    {
        Entity target = this.entity;
        Entity attacker = entity.getMinecraftEntity();
        if (attacker instanceof LivingEntity)
        {
            LivingEntity attackerLiving = (LivingEntity) attacker;
            target.damage(target.getWorld().getDamageSources().mobAttack(attackerLiving), damage);
        }
    }

    @Override
    public void damageWithItemsAs(IScriptPlayer player)
    {
        player.getMinecraftPlayer().attack(this.entity);
    }

    @Override
    public void mount(IScriptEntity entity)
    {
        this.entity.startRiding(entity.getMinecraftEntity(), true);
    }

    @Override
    public void dismount()
    {
        this.entity.stopRiding();
    }

    @Override
    public IScriptEntity getMount()
    {
        return ScriptEntity.create(this.entity.getVehicle());
    }

    @Override
    public ScriptBox getBoundingBox()
    {
        Box aabb = this.entity.getBoundingBox();

        return new ScriptBox(aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ);
    }

    private ScriptEntityItem dropItemInternal(ItemStack itemStack)
    {
        if (itemStack.isEmpty())
        {
            return null;
        }

        ItemEntity entityItem = new ItemEntity(
                this.entity.getWorld(),
                this.entity.getX(),
                this.entity.getY() + this.entity.getStandingEyeHeight(),
                this.entity.getZ(),
                itemStack
        );

        entityItem.setPickupDelay(40);
        if (this.isNpc())
        {
            entityItem.setThrower(this.entity.getUuid());
        }
        else
        {
            entityItem.setThrower(this.entity.getUuid());
        }


        entityItem.velocityModified = true;
        entityItem.addVelocity(getLook().x / 3, getLook().y / 3, getLook().z / 3);

        if (this.entity.getWorld().spawnEntity(entityItem))
        {
            return new ScriptEntityItem(entityItem);
        }
        else
        {
            return null;
        }
    }

    @Override
    public ScriptEntityItem dropItem(int amount)
    {
        ItemStack heldItemStack = this.getMainItem().getMinecraftItemStack();

        if (heldItemStack.isEmpty())
        {
            return null;
        }

        int count = heldItemStack.getCount();

        if (amount > count)
        {
            amount = count;
        }

        ItemStack droppedStack = heldItemStack.copy();
        droppedStack.setCount(amount);

        heldItemStack.decrement(amount);

        return dropItemInternal(droppedStack);
    }

    @Override
    public ScriptEntityItem dropItem()
    {
        return dropItem(1);
    }

    @Override
    public ScriptEntityItem dropItem(IScriptItemStack scriptItemStack)
    {
        return dropItemInternal(scriptItemStack.getMinecraftItemStack());
    }

    @Override
    public float getFallDistance()
    {
        return this.entity.fallDistance;
    }

    @Override
    public void setFallDistance(float distance)
    {
        this.entity.fallDistance = distance;
    }

    @Override
    public int getAge()
    {
        return this.entity.age;
    }

    @Override
    public void setGlowing(boolean glowing)
    {
        this.entity.setGlowing(glowing);
    }

    @Override
    public boolean isGlowing()
    {
        return this.entity.isGlowing();
    }

    @Override
    public boolean isSpectated(IScriptPlayer player)
    {
        return player != null && player.getMinecraftPlayer() != null
            && this.entity.canBeSpectated(player.getMinecraftPlayer());
    }

    @Override
    public void rotateTo(String interpolation, int durationTicks, float pitch, float yaw, float yawHead)
    {
        Interpolation interp = parseInterpolation(interpolation);
        float startPitch = this.entity.getPitch();
        float startYaw = this.entity.getYaw();
        float startYawHead = this.entity.getHeadYaw();

        if (durationTicks <= 0)
        {
            this.setRotations(pitch, yaw, yawHead);

            return;
        }

        for (int i = 0; i <= durationTicks; i++)
        {
            float progress = (float) i / (float) durationTicks;
            float nextPitch = (float) interp.interpolate(startPitch, pitch, progress);
            float nextYaw = (float) interp.interpolate(startYaw, yaw, progress);
            float nextYawHead = (float) interp.interpolate(startYawHead, yawHead, progress);

            CommonProxy.eventHandler.addExecutable(new RunnableExecutionFork(i, () -> this.setRotations(nextPitch, nextYaw, nextYawHead)));
        }
    }

    @Override
    public void jump()
    {
        if (this.entity instanceof LivingEntity living)
        {
            living.setJumping(true);
        }
    }

    @Override
    public boolean isChild()
    {
        return this.entity instanceof LivingEntity living && living.isBaby();
    }

    @Override
    public boolean isDead()
    {
        return this.entity instanceof LivingEntity living ? !living.isAlive() : this.entity.isRemoved();
    }

    @Override
    public boolean isSilent()
    {
        return this.entity.isSilent();
    }

    @Override
    public void setSilent(boolean silent)
    {
        this.entity.setSilent(silent);
    }

    @Override
    public boolean isAttackable()
    {
        return this.entity instanceof LivingEntity living && living.isAlive() && !living.isInvulnerable();
    }

    @Override
    public boolean isAlive()
    {
        return this.entity.isAlive();
    }

    @Override
    public boolean isUndead()
    {
        return this.entity instanceof LivingEntity living && living.isUndead();
    }

    @Override
    public float getAIMoveSpeed()
    {
        return this.entity instanceof LivingEntity living ? living.getMovementSpeed() : 0;
    }

    @Override
    public void setAIMoveSpeed(float speed)
    {
        if (this.entity instanceof LivingEntity living)
        {
            living.setMovementSpeed(speed);
        }
    }

    @Override
    public void setNoClip(boolean clip)
    {
        this.entity.noClip = clip;
    }

    @Override
    public boolean getNoClip()
    {
        return this.entity.noClip;
    }

    @Override
    public void damage(float health, String damageType)
    {
        DamageSource source = this.entity.getWorld().getDamageSources().generic();

        switch (damageType.toUpperCase())
        {
            case "IN_FIRE": source = this.entity.getWorld().getDamageSources().inFire(); break;
            case "LIGHTNING_BOLT": source = this.entity.getWorld().getDamageSources().lightningBolt(); break;
            case "ON_FIRE": source = this.entity.getWorld().getDamageSources().onFire(); break;
            case "LAVA": source = this.entity.getWorld().getDamageSources().lava(); break;
            case "HOT_FLOOR": source = this.entity.getWorld().getDamageSources().hotFloor(); break;
            case "IN_WALL": source = this.entity.getWorld().getDamageSources().inWall(); break;
            case "CRAMMING": source = this.entity.getWorld().getDamageSources().cramming(); break;
            case "DROWN": source = this.entity.getWorld().getDamageSources().drown(); break;
            case "STARVE": source = this.entity.getWorld().getDamageSources().starve(); break;
            case "CACTUS": source = this.entity.getWorld().getDamageSources().cactus(); break;
            case "FALL": source = this.entity.getWorld().getDamageSources().fall(); break;
            case "FLY_INTO_WALL": source = this.entity.getWorld().getDamageSources().flyIntoWall(); break;
            case "OUT_OF_WORLD": source = this.entity.getWorld().getDamageSources().outOfWorld(); break;
            case "MAGIC": source = this.entity.getWorld().getDamageSources().magic(); break;
            case "WITHER": source = this.entity.getWorld().getDamageSources().wither(); break;
            case "DRAGON_BREATH": source = this.entity.getWorld().getDamageSources().dragonBreath(); break;
            default: break;
        }

        this.entity.damage(source, health);
    }

    @Override
    public void setSprinting(boolean sprinting)
    {
        this.entity.setSprinting(sprinting);
    }

    @Override
    public void setSneaking(boolean sneaking)
    {
        this.entity.setSneaking(sneaking);
    }

    @Override
    public String getFacing()
    {
        return this.entity.getHorizontalFacing().getName();
    }

    @Override
    public boolean isWalking()
    {
        return this.entity.horizontalSpeed - this.entity.prevHorizontalSpeed != 0;
    }

    @Override
    public int getEntityWorldId()
    {
        return this.getDimension();
    }

    @Override
    public void playAnimation(String animation)
    {
        if (animation == null || animation.isEmpty())
        {
            return;
        }

        PacketPlayAnimation packet = new PacketPlayAnimation(animation, this.entity.getUuidAsString());
        net.minecraft.server.MinecraftServer server = this.entity.getServer();

        if (server == null)
        {
            return;
        }

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList())
        {
            if (player == this.entity || player.getWorld() == this.entity.getWorld())
            {
                Dispatcher.sendTo(packet, player);
            }
        }
    }

    @Override
    public void remove()
    {
        this.entity.discard();
    }

    @Override
    public void kill()
    {
        this.entity.kill();
    }

    @Override
    public void swingArm(int arm)
    {
        if (this.isLivingBase())
        {
            ((LivingEntity) this.entity).swingHand(arm == 1 ? Hand.OFF_HAND : Hand.MAIN_HAND);
        }
    }

    @Override
    public List<IScriptEntity> getLeashedEntities()
    {
        List<IScriptEntity> entities = new ArrayList<>();
        World world = this.entity.getWorld();

        for (Entity entity : world.getOtherEntities(null, this.entity.getBoundingBox().expand(128D)))
        {
            if (entity instanceof MobEntity)
            {
                MobEntity entityLiving = (MobEntity) entity;
                if (entityLiving.isLeashed() && entityLiving.getHoldingEntity() == this.entity)
                {
                    entities.add(ScriptEntity.create(entityLiving));
                }
            }
        }

        return entities;
    }

    @Override
    public boolean setLeashHolder(IScriptEntity leashHolder) {
        if (!(this.entity instanceof MobEntity) || leashHolder == null || leashHolder.getMinecraftEntity() == null) {
            return false;
        }

        MobEntity leashedEntity = (MobEntity) this.entity;
        Entity holder = leashHolder.getMinecraftEntity();

        leashedEntity.attachLeash(holder, true);

        return leashedEntity.isLeashed() && leashedEntity.getHoldingEntity() == holder;
    }

    @Override
    public IScriptEntity getLeashHolder() {
        if (!(this.entity instanceof MobEntity)) {
            return null;
        }

        MobEntity leashedEntity = (MobEntity) this.entity;
        Entity leashHolder = leashedEntity.getHoldingEntity();

        if (leashHolder == null) {
            return null;
        }

        return ScriptEntity.create(leashHolder);
    }

    @Override
    public boolean clearLeashHolder(boolean dropLead) {
        if (!(this.entity instanceof MobEntity)) {
            return false;
        }

        MobEntity leashedEntity = (MobEntity) this.entity;
        boolean wasLeashed = leashedEntity.isLeashed();

        leashedEntity.detachLeash(true, dropLead);

        // If the entity was leashed before and is not leashed now, the operation was successful.
        return wasLeashed && !leashedEntity.isLeashed();
    }

    /* Modifiers */

    private static EntityAttributeInstance getAttribute(LivingEntity entity, String name)
    {
        Identifier id = Identifier.tryParse(name);
        EntityAttribute type = id == null ? null : Registries.ATTRIBUTE.get(id);

        return type == null ? null : entity.getAttributeInstance(type);
    }

    @Override
    public void setModifier(String modifierName, double value)
    {
        if (this.entity instanceof LivingEntity)
        {
            LivingEntity entityLivingBase = (LivingEntity) this.entity;
            UUID uuid = entityLivingBase.getUuid();
            EntityAttributeInstance attribute = getAttribute(entityLivingBase, modifierName);

            if (attribute == null)
            {
                return;
            }

            EntityAttributeModifier modifier = new EntityAttributeModifier(uuid, "script." + modifierName, value, EntityAttributeModifier.Operation.ADDITION);

            if (attribute.hasModifier(modifier))
            {
                attribute.removeModifier(modifier);
            }

            attribute.addTemporaryModifier(modifier);
        }
    }

    @Override
    public double getModifier(String modifierName)
    {
        if (this.entity instanceof LivingEntity)
        {
            LivingEntity entityLivingBase = (LivingEntity) this.entity;
            EntityAttributeInstance attribute = getAttribute(entityLivingBase, modifierName);

            if (attribute != null)
            {
                EntityAttributeModifier modifier = attribute.getModifier(entityLivingBase.getUuid());

                return modifier == null ? 0 : modifier.getValue();
            }
        }

        return 0;
    }

    @Override
    public void removeModifier(String modifierName)
    {
        if (this.entity instanceof LivingEntity)
        {
            LivingEntity entityLivingBase = (LivingEntity) this.entity;
            EntityAttributeInstance attribute = getAttribute(entityLivingBase, modifierName);

            if (attribute != null)
            {
                EntityAttributeModifier modifier = attribute.getModifier(entityLivingBase.getUuid());

                if (modifier != null)
                {
                    attribute.removeModifier(modifier);
                }
            }
        }
    }

    @Override
    public void removeAllModifiers()
    {
        if (this.entity instanceof LivingEntity)
        {
            LivingEntity entityLivingBase = (LivingEntity) this.entity;

            for (EntityAttribute type : Registries.ATTRIBUTE)
            {
                EntityAttributeInstance attribute = entityLivingBase.getAttributeInstance(type);

                if (attribute != null)
                {
                    attribute.removeModifier(entityLivingBase.getUuid());
                }
            }
        }
    }

    /* StatusEffect effects */

    @Override
    public void applyPotion(StatusEffect potion, int duration, int amplifier, boolean particles)
    {
        if (this.isLivingBase())
        {
            StatusEffectInstance effect = new StatusEffectInstance(potion, duration, amplifier, false, particles);

            ((LivingEntity) this.entity).addStatusEffect(effect);
        }
    }

    @Override
    public boolean hasPotion(StatusEffect potion)
    {
        if (this.isLivingBase())
        {
            return ((LivingEntity) this.entity).hasStatusEffect(potion);
        }

        return false;
    }

    @Override
    public boolean removePotion(StatusEffect potion)
    {
        if (this.isLivingBase())
        {
            LivingEntity entity = (LivingEntity) this.entity;
            int size = entity.getActiveStatusEffects().size();

            entity.removeStatusEffect(potion);

            return size != entity.getActiveStatusEffects().size();
        }

        return false;
    }

    @Override
    public void clearPotions()
    {
        if (this.isLivingBase())
        {
            ((LivingEntity) this.entity).clearStatusEffects();
        }
    }

    /* Mappet stuff */

    @Override
    public IMappetStates getStates()
    {
        if (this.states == null)
        {
            States states = EntityUtils.getStates(this.entity);

            if (states != null)
            {
                this.states = new MappetStates(states);
            }
        }

        return this.states;
    }

    @Override
    public AbstractMorph getMorph()
    {
        if (this.entity instanceof IMorphProvider)
        {
            return ((IMorphProvider) this.entity).getMorph();
        }

        return null;
    }

    @Override
    public boolean setMorph(AbstractMorph morph)
    {
        if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("blockbuster"))
        {
            return this.setActorsMorph(morph);
        }

        return false;
    }

    
    private boolean setActorsMorph(AbstractMorph morph)
    {
        if (this.entity instanceof EntityActor)
        {
            EntityActor actor = (EntityActor) this.entity;
            actor.morph.setDirect(morph);

            PacketModifyActor message = new PacketModifyActor(actor);
            mchorse.blockbuster.network.Dispatcher.sendToTracked(actor, message);

            return true;
        }

        return false;
    }

    @Override
    public void displayMorph(AbstractMorph morph, int expiration, double x, double y, double z, float yaw, float pitch, boolean rotate, IScriptPlayer player)
    {
        if (morph == null)
        {
            return;
        }

        WorldMorph worldMorph = new WorldMorph();

        worldMorph.morph = morph;
        worldMorph.expiration = expiration;
        worldMorph.rotate = rotate;
        worldMorph.x = x;
        worldMorph.y = y;
        worldMorph.z = z;
        worldMorph.yaw = yaw;
        worldMorph.pitch = pitch;
        worldMorph.entity = this.entity;

        PacketWorldMorph message = new PacketWorldMorph(worldMorph);

        if (player == null)
        {
            Dispatcher.sendToTracked(this.entity, message);

            if (this.isPlayer())
            {
                Dispatcher.sendTo(message, (ServerPlayerEntity) this.entity);
            }
        }
        else
        {
            Dispatcher.sendTo(message, player.getMinecraftPlayer());
        }
    }

    @Override
    public IScriptEntity shootBBGunProjectile(String gunPropsNBT)
    {
        if (this.entity instanceof LivingEntity && net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("blockbuster"))
        {
            try
            {
                return this.shootBBGunProjectileMethod(gunPropsNBT);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }

        return null;
    }

    
    private IScriptEntity shootBBGunProjectileMethod(String gunPropsNBT) throws CommandSyntaxException
    {
        if (this.entity instanceof LivingEntity)
        {
            LivingEntity entityLivingBase = (LivingEntity) this.entity;
            NbtCompound gunPropsNBTCompound = StringNbtReader.parse(gunPropsNBT).getCompound("Gun");
            GunProps gunProps = new GunProps(gunPropsNBTCompound.getCompound("Projectile"));
            gunProps.fromNBT(gunPropsNBTCompound);
            EntityGunProjectile projectile = new EntityGunProjectile(entityLivingBase.getWorld(), gunProps, MorphManager.INSTANCE.morphFromNBT(gunProps.projectileMorph));

            projectile.setPosition(entityLivingBase.getX(), (entityLivingBase.getY() + 1.8), entityLivingBase.getZ());
            projectile.shootFrom(entityLivingBase);
            projectile.setInitialMotion();
            entityLivingBase.getWorld().spawnEntity(projectile);

            return ScriptEntity.create(projectile);
        }

        return null;
    }

    @Override
    public void executeCommand(String command)
    {
        this.entity.getWorld().getServer().getCommandManager().executeWithPrefix(this.entity.getCommandSource(), command);
    }

    @Override
    public void executeScript(String scriptName)
    {
        executeScript(scriptName, "main");
    }

    @Override
    public void executeScript(String scriptName, String function)
    {
        DataContext context = new DataContext(entity);
        try
        {
            Mappet.scripts.execute(scriptName, function, context);
        }
        catch (ScriptException e)
        {
            String fileName = e.getFileName() == null ? scriptName : e.getFileName();

            e.printStackTrace();
            throw new RuntimeException("Script Error: " + fileName + " - Line: " + e.getLineNumber() + " - Column: " + e.getColumnNumber() + " - Message: " + e.getMessage(), e);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            throw new RuntimeException("Script Empty: " + scriptName + " - Error: " + e.getClass().getSimpleName() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void executeScript(String scriptName, String function, Object... args)
    {
        DataContext context = new DataContext(entity);

        try
        {
            Mappet.scripts.execute(scriptName, function, context, args);
        }
        catch (ScriptException e)
        {
            String fileName = e.getFileName() == null ? scriptName : e.getFileName();
            e.printStackTrace();
            throw new RuntimeException("Script Error: " + fileName + " - Line: " + e.getLineNumber() + " - Column: " + e.getColumnNumber() + " - Message: " + e.getMessage(), e);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            throw new RuntimeException("Script Empty: " + scriptName + " - Error: " + e.getClass().getSimpleName() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void lockPosition(double x, double y, double z)
    {
        mchorse.mappet.compat.EntityData.get(this.entity).putBoolean("positionLocked", true);
        mchorse.mappet.compat.EntityData.get(this.entity).putDouble("lockX", x);
        mchorse.mappet.compat.EntityData.get(this.entity).putDouble("lockY", y);
        mchorse.mappet.compat.EntityData.get(this.entity).putDouble("lockZ", z);
        CommonProxy.eventHandler.updateEntityLockRegistration(this.entity);
    }

    @Override
    public void unlockPosition()
    {
        mchorse.mappet.compat.EntityData.get(this.entity).putBoolean("positionLocked", false);
        CommonProxy.eventHandler.updateEntityLockRegistration(this.entity);
    }

    @Override
    public boolean isPositionLocked()
    {
        return mchorse.mappet.compat.EntityData.get(this.entity).getBoolean("positionLocked");
    }

    @Override
    public void lockRotation(float yaw, float pitch, float yawHead)
    {
        mchorse.mappet.compat.EntityData.get(this.entity).putBoolean("rotationLocked", true);
        mchorse.mappet.compat.EntityData.get(this.entity).putFloat("lockYaw", yaw);
        mchorse.mappet.compat.EntityData.get(this.entity).putFloat("lockPitch", pitch);
        mchorse.mappet.compat.EntityData.get(this.entity).putFloat("lockYawHead", yawHead);
        CommonProxy.eventHandler.updateEntityLockRegistration(this.entity);
    }

    @Override
    public void unlockRotation()
    {
        mchorse.mappet.compat.EntityData.get(this.entity).putBoolean("rotationLocked", false);
        CommonProxy.eventHandler.updateEntityLockRegistration(this.entity);
    }

    @Override
    public boolean isRotationLocked()
    {
        return mchorse.mappet.compat.EntityData.get(this.entity).getBoolean("rotationLocked");
    }

    @Override
    public void moveTo(String interpolation, int durationTicks, double x, double y, double z, boolean disableAI)
    {
        if (durationTicks <= 0)
        {
            this.setPosition(x, y, z);

            return;
        }

        Interpolation interp = parseInterpolation(interpolation);
        double startX = this.entity.getX();
        double startY = this.entity.getY();
        double startZ = this.entity.getZ();
        boolean wasAIEnabled = this.isAIEnabled();

        if (disableAI)
        {
            this.setAIEnabled(false);
        }

        for (int i = 0; i <= durationTicks; i++)
        {
            double progress = (double) i / (double) durationTicks;
            double interpX = interp.interpolate(startX, x, progress);
            double interpY = interp.interpolate(startY, y, progress);
            double interpZ = interp.interpolate(startZ, z, progress);

            CommonProxy.eventHandler.addExecutable(new RunnableExecutionFork(i, () -> this.setPosition(interpX, interpY, interpZ)));
        }

        if (disableAI)
        {
            CommonProxy.eventHandler.addExecutable(new RunnableExecutionFork(durationTicks, () -> this.setAIEnabled(wasAIEnabled)));
        }
    }

    private static Interpolation parseInterpolation(String name)
    {
        if (name == null)
        {
            return Interpolation.LINEAR;
        }

        try
        {
            return Interpolation.valueOf(name.trim().toUpperCase(java.util.Locale.ROOT));
        }
        catch (IllegalArgumentException ignored)
        {
            return Interpolation.LINEAR;
        }
    }

    /* Entity AI */

    @Override
    public void observe(IScriptEntity entity)
    {
        if (this.entity instanceof MobEntity)
        {
            MobEntity entityLiving = (MobEntity) this.entity;

            this.removeLookAtGoals(entityLiving);

            if (entity != null)
            {
                mchorse.mappet.compat.EntityGoals.goals(entityLiving).add(8, new EntityAILookAtTarget(entityLiving, entity.getMinecraftEntity(), 1.0F));
            }
        }
    }

    private void removeLookAtGoals(MobEntity entityLiving)
    {
        List<Goal> toRemove = new ArrayList<Goal>();

        for (PrioritizedGoal task : mchorse.mappet.compat.EntityGoals.goals(entityLiving).getGoals())
        {
            if (task.getGoal() instanceof EntityAILookAtTarget)
            {
                toRemove.add(task.getGoal());
            }
        }

        for (Goal goal : toRemove)
        {
            mchorse.mappet.compat.EntityGoals.goals(entityLiving).remove(goal);
        }
    }

    public IScriptEntity getObservedEntity()
    {
        if (this.entity instanceof MobEntity)
        {
            MobEntity entityLiving = (MobEntity) this.entity;

            for (PrioritizedGoal task : mchorse.mappet.compat.EntityGoals.goals(entityLiving).getGoals())
            {
                Entity target = null;

                if (task.getGoal() instanceof EntityAILookAtTarget)
                {
                    EntityAILookAtTarget lookAtTask = (EntityAILookAtTarget) task.getGoal();
                    target = lookAtTask.getTarget();
                }
                else if (task.getGoal() instanceof LookAtEntityGoal)
                {
                    LookAtEntityGoal watchClosestTask = (LookAtEntityGoal) task.getGoal();
                    target = getEntityFromWatchClosest(watchClosestTask);
                }

                if (target != null)
                {
                    return ScriptEntity.create(target);
                }
            }
        }

        return null;
    }

    private Entity getEntityFromWatchClosest(LookAtEntityGoal watchClosestTask)
    {
        /* Yarn 1.20.1 names the watched entity field "target". Look up the
         * exact field first so a new Entity field added later doesn't get
         * misread as the watch target, then fall back to the historical
         * first-Entity-field search just in case. */
        try
        {
            java.lang.reflect.Field targetField = LookAtEntityGoal.class.getDeclaredField("target");

            targetField.setAccessible(true);

            return (Entity) targetField.get(watchClosestTask);
        }
        catch (ReflectiveOperationException ignored)
        {}

        for (java.lang.reflect.Field field : LookAtEntityGoal.class.getDeclaredFields())
        {
            if (field.getName().equals("target"))
            {
                continue;
            }

            if (Entity.class.isAssignableFrom(field.getType()))
            {
                try
                {
                    field.setAccessible(true);
                    return (Entity) field.get(watchClosestTask);
                }
                catch (ReflectiveOperationException ignored)
                {}
            }
        }

        return null;
    }


    @Override
    public void addEntityPatrol(double x, double y, double z, double speed, boolean shouldCirculate, String executeCommandOnArrival)
    {
        if (this.entity instanceof MobEntity)
        {
            MobEntity entityLiving = (MobEntity) this.entity;
            PrioritizedGoal taskToRemove = findEntitiesAIPatrolTask(entityLiving);
            EntitiesAIPatrol patrolTask;

            if (taskToRemove != null)
            {
                patrolTask = (EntitiesAIPatrol) taskToRemove.getGoal();
                mchorse.mappet.compat.EntityGoals.goals(entityLiving).remove(patrolTask);

                patrolTask.addPatrolPoint(BlockPos.ofFloored(x, y, z), shouldCirculate, executeCommandOnArrival);
            }
            else
            {
                patrolTask = new EntitiesAIPatrol((MobEntity) entity, speed, new BlockPos[] {BlockPos.ofFloored(x, y, z)}, new boolean[] {shouldCirculate}, new String[] {executeCommandOnArrival});
            }

            mchorse.mappet.compat.EntityGoals.goals(entityLiving).add(1, patrolTask);
        }
    }

    @Override
    public void clearEntityPatrols()
    {
        if (this.entity instanceof MobEntity)
        {
            MobEntity entityLiving = (MobEntity) this.entity;
            PrioritizedGoal taskToRemove = findEntitiesAIPatrolTask(entityLiving);

            if (taskToRemove != null)
            {
                mchorse.mappet.compat.EntityGoals.goals(entityLiving).remove(taskToRemove.getGoal());
            }
        }
    }

    private PrioritizedGoal findEntitiesAIPatrolTask(MobEntity entityLiving)
    {
        for (PrioritizedGoal task : mchorse.mappet.compat.EntityGoals.goals(entityLiving).getGoals())
        {
            if (task.getGoal() instanceof EntitiesAIPatrol)
            {
                return task;
            }
        }
        return null;
    }

    @Override
    public void setRotationsAI(float yaw, float pitch, float yawHead)
    {
        if (this.entity instanceof MobEntity)
        {
            MobEntity entityLiving = (MobEntity) this.entity;
            PrioritizedGoal taskToRemove = removeTaskIfExists(entityLiving, EntityAIRotations.class);
            mchorse.mappet.compat.EntityGoals.goals(entityLiving).add(9, new EntityAIRotations(entityLiving, yaw, pitch, yawHead, 1.0F));

            RotationDataStorage.getRotationDataStorage(entity.getWorld()).addRotationData(entityLiving.getUuid(), yaw, pitch, yawHead);
        }
    }

    @Override
    public void clearRotationsAI()
    {
        if (this.entity instanceof MobEntity)
        {
            MobEntity entityLiving = (MobEntity) this.entity;

            removeTaskIfExists(entityLiving, EntityAIRotations.class);
            RotationDataStorage.getRotationDataStorage(entity.getWorld()).removeRotationData(entityLiving.getUuid());
        }
    }

    private PrioritizedGoal removeTaskIfExists(MobEntity entityLiving, Class<?> taskClass)
    {
        PrioritizedGoal taskToRemove = null;

        for (PrioritizedGoal task : mchorse.mappet.compat.EntityGoals.goals(entityLiving).getGoals())
        {
            if (task.getGoal().getClass().equals(taskClass))
            {
                taskToRemove = task;
                break;
            }
        }

        if (taskToRemove != null)
        {
            mchorse.mappet.compat.EntityGoals.goals(entityLiving).remove(taskToRemove.getGoal());
        }

        return taskToRemove;
    }


    @Override
    public void executeRepeatingCommand(String command, int frequency)
    {
        if (this.entity instanceof MobEntity)
        {
            MobEntity entityLiving = (MobEntity) this.entity;

            removeSpecificRepeatingCommandTaskIfExists(entityLiving, command);

            RepeatingCommandDataStorage storage = RepeatingCommandDataStorage.getRepeatingCommandDataStorage(entity.getWorld());

            storage.removeSpecificRepeatingCommandData(entityLiving.getUuid(), command);
            storage.addRepeatingCommandData(entityLiving.getUuid(), command, frequency);
            mchorse.mappet.compat.EntityGoals.goals(entityLiving).add(10, new EntityAIRepeatingCommand(entityLiving, command, frequency));
        }
    }

    @Override
    public void clearAllRepeatingCommands()
    {
        if (this.entity instanceof MobEntity)
        {
            MobEntity entityLiving = (MobEntity) this.entity;
            List<Goal> toRemove = new ArrayList<Goal>();

            for (PrioritizedGoal task : mchorse.mappet.compat.EntityGoals.goals(entityLiving).getGoals())
            {
                if (task.getGoal() instanceof EntityAIRepeatingCommand)
                {
                    toRemove.add(task.getGoal());
                }
            }

            for (Goal goal : toRemove)
            {
                mchorse.mappet.compat.EntityGoals.goals(entityLiving).remove(goal);
            }

            RepeatingCommandDataStorage.getRepeatingCommandDataStorage(entity.getWorld()).removeRepeatingCommandData(entityLiving.getUuid());
        }
    }

    @Override
    public void removeRepeatingCommand(String command)
    {
        if (this.entity instanceof MobEntity)
        {
            MobEntity entityLiving = (MobEntity) this.entity;

            removeSpecificRepeatingCommandTaskIfExists(entityLiving, command);
            RepeatingCommandDataStorage.getRepeatingCommandDataStorage(entity.getWorld()).removeSpecificRepeatingCommandData(entityLiving.getUuid(), command);
        }
    }

    private void removeSpecificRepeatingCommandTaskIfExists(MobEntity entityLiving, String command)
    {
        List<PrioritizedGoal> tasksToRemove = new ArrayList<>();

        for (PrioritizedGoal task : mchorse.mappet.compat.EntityGoals.goals(entityLiving).getGoals())
        {
            if (task.getGoal() instanceof EntityAIRepeatingCommand && ((EntityAIRepeatingCommand) task.getGoal()).getCommand().equals(command))
            {
                tasksToRemove.add(task);
            }
        }
        for (PrioritizedGoal taskToRemove : tasksToRemove)
        {
            mchorse.mappet.compat.EntityGoals.goals(entityLiving).remove(taskToRemove.getGoal());
        }
    }
}
