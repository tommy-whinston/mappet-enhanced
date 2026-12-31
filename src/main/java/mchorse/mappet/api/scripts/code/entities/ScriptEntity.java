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
import mchorse.mappet.api.scripts.code.entities.ai.PatrolDataStorage;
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
import mchorse.mappet.api.scripts.user.entities.IScriptAttributeModifier;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.entities.IScriptPotionEffect;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.api.utils.IExecutable;
import mchorse.mappet.client.morphs.WorldMorph;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.scripts.PacketEntityRotations;
import mchorse.mappet.network.common.scripts.PacketPlayAnimation;
import mchorse.mappet.network.common.scripts.PacketWorldMorph;
import mchorse.mappet.utils.EntityUtils;
import mchorse.mappet.utils.MappetText;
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
import net.minecraft.entity.damage.DamageType;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.Registries;
import net.minecraft.world.LightType;

import javax.script.ScriptException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public class ScriptEntity <T extends Entity> implements IScriptEntity
{
    protected T entity;

    protected IMappetStates states;

    private static final Map<Entity, EntityMoveAnimation> MOVE_ANIMATIONS = new WeakHashMap<>();
    private static final Map<Entity, EntityRotateAnimation> ROTATE_ANIMATIONS = new WeakHashMap<>();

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
    public int getFireTicks()
    {
        return this.entity.getFireTicks();
    }

    @Override
    public void setFireTicks(int ticks)
    {
        this.entity.setFireTicks(ticks);
    }

    @Override
    public boolean isInvulnerable()
    {
        return this.entity.isInvulnerable();
    }

    @Override
    public void setInvulnerable(boolean invulnerable)
    {
        this.entity.setInvulnerable(invulnerable);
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

    @Override
    public IScriptRayTrace rayTrace(double maxDistance, boolean hitEntities, boolean hitFluids)
    {
        net.minecraft.util.math.Vec3d eye = this.entity.getEyePos();
        net.minecraft.util.math.Vec3d direction = this.entity.getRotationVec(1.0F);

        return new ScriptWorld(this.entity.getWorld()).rayTrace(
            new ScriptVector(eye.x, eye.y, eye.z),
            new ScriptVector(direction.x, direction.y, direction.z),
            maxDistance, hitEntities, hitFluids);
    }

    @Override
    public IScriptRayTrace rayTrace(double maxDistance, IScriptEntity... ignore)
    {
        java.util.Set<Integer> ignored = new java.util.HashSet<Integer>();

        ignored.add(this.entity.getId());

        if (ignore != null)
        {
            for (IScriptEntity entity : ignore)
            {
                if (entity != null && entity.getMinecraftEntity() != null)
                {
                    ignored.add(entity.getMinecraftEntity().getId());
                }
            }
        }

        net.minecraft.util.math.Vec3d eye = this.entity.getEyePos();
        net.minecraft.util.math.Vec3d direction = this.entity.getRotationVec(1.0F);

        return new ScriptWorld(this.entity.getWorld()).rayTrace(
            new ScriptVector(eye.x, eye.y, eye.z),
            new ScriptVector(direction.x, direction.y, direction.z),
            maxDistance, true, false,
            entity -> entity.canHit() && !ignored.contains(entity.getId()));
    }

    @Override
    public void playSound(String event, float volume, float pitch)
    {
        this.playSound(event, "master", volume, pitch);
    }

    @Override
    public void playSound(String event, String category, float volume, float pitch)
    {
        new ScriptWorld(this.entity.getWorld()).playSound(this, event, category, volume, pitch);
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
        this.giveItemRemainder(stack, playSound, dropIfInventoryFull);
    }

    @Override
    public IScriptItemStack giveItemRemainder(IScriptItemStack stack, boolean playSound, boolean dropIfInventoryFull)
    {
        if (stack == null || stack.isEmpty())
        {
            return ScriptItemStack.EMPTY;
        }

        if (this.isPlayer())
        {
            PlayerEntity player = (PlayerEntity) this.entity;
            ItemStack itemStack = stack.getMinecraftItemStack().copy();
            int originalCount = itemStack.getCount();
            boolean inserted = player.getInventory().insertStack(itemStack);
            int leftCount = itemStack.getCount();
            boolean insertedAnything = inserted || leftCount < originalCount;

            if (insertedAnything && playSound)
            {
                player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.2F, ((player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
            }

            if (dropIfInventoryFull && !itemStack.isEmpty() && !player.getWorld().isClient)
            {
                ItemEntity entityItem = new ItemEntity(player.getWorld(), player.getX(), player.getY(), player.getZ(), itemStack);
                entityItem.setPickupDelay(0);
                player.getWorld().spawnEntity(entityItem);
                itemStack = ItemStack.EMPTY;
            }

            if (player.currentScreenHandler != null)
            {
                player.currentScreenHandler.sendContentUpdates();
            }

            return itemStack.isEmpty() ? ScriptItemStack.EMPTY : ScriptItemStack.create(itemStack);
        }
        else if (this.isLivingBase())
        {
            LivingEntity living = (LivingEntity) this.entity;
            ItemStack itemStack = stack.getMinecraftItemStack().copy();

            if (living.getMainHandStack().isEmpty())
            {
                living.setStackInHand(Hand.MAIN_HAND, itemStack);
                return ScriptItemStack.EMPTY;
            }
            else if (living.getOffHandStack().isEmpty())
            {
                living.setStackInHand(Hand.OFF_HAND, itemStack);
                return ScriptItemStack.EMPTY;
            }
            else if (dropIfInventoryFull)
            {
                if (!this.entity.getWorld().isClient)
                {
                    living.dropStack(itemStack, this.getEyeHeight());
                }

                return ScriptItemStack.EMPTY;
            }

            return ScriptItemStack.create(itemStack);
        }

        return ScriptItemStack.create(stack.getMinecraftItemStack().copy());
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
    public boolean damage(float health)
    {
        if (this.isLivingBase())
        {
            return this.entity.damage(this.createDamageSource("out_of_world", null, null), health);
        }

        return false;
    }

    @Override
    public boolean damageAs(IScriptEntity entity, float damage)
    {
        if (!this.isLivingBase())
        {
            return false;
        }

        Entity attacker = entity == null ? null : entity.getMinecraftEntity();
        String damageType = attacker instanceof PlayerEntity ? "player_attack" : "mob_attack";

        return this.entity.damage(this.createDamageSource(damageType, attacker, attacker), damage);
    }

    @Override
    public IScriptEntity getAttacker()
    {
        if (this.entity instanceof LivingEntity living)
        {
            LivingEntity attacker = living.getAttacker();

            return attacker == null ? null : ScriptEntity.create(attacker);
        }

        return null;
    }

    @Override
    public void setAttacker(IScriptEntity entity)
    {
        if (this.entity instanceof LivingEntity living)
        {
            Entity attacker = entity == null ? null : entity.getMinecraftEntity();

            living.setAttacker(attacker instanceof LivingEntity ? (LivingEntity) attacker : null);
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
        this.cancelRotateTo();

        if (durationTicks <= 0)
        {
            this.setRotations(pitch, yaw, yawHead);

            return;
        }

        Interpolation interp = parseInterpolation(interpolation);
        EntityRotateAnimation animation = new EntityRotateAnimation(this, this.entity, interp, durationTicks,
            this.entity.getPitch(), this.entity.getYaw(), this.entity.getHeadYaw(), pitch, yaw, yawHead);

        synchronized (ROTATE_ANIMATIONS)
        {
            ROTATE_ANIMATIONS.put(this.entity, animation);
        }

        CommonProxy.eventHandler.addExecutable(animation);
    }

    @Override
    public void cancelRotateTo()
    {
        EntityRotateAnimation animation;

        synchronized (ROTATE_ANIMATIONS)
        {
            animation = ROTATE_ANIMATIONS.remove(this.entity);
        }

        if (animation != null)
        {
            animation.cancel();
        }
    }

    @Override
    public void stopRotating()
    {
        this.cancelRotateTo();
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
    public boolean damage(float health, String damageType)
    {
        if (!this.isLivingBase())
        {
            return false;
        }

        return this.entity.damage(this.createDamageSource(damageType, null, null), health);
    }

    @Override
    public boolean damage(float amount, String damageType, IScriptEntity attacker)
    {
        if (!this.isLivingBase())
        {
            return false;
        }

        Entity attackerEntity = attacker == null ? null : attacker.getMinecraftEntity();

        return this.entity.damage(this.createDamageSource(damageType, attackerEntity, attackerEntity), amount);
    }

    @Override
    public boolean damage(float amount, String damageType, IScriptEntity source, IScriptEntity attacker)
    {
        if (!this.isLivingBase())
        {
            return false;
        }

        Entity sourceEntity = source == null ? null : source.getMinecraftEntity();
        Entity attackerEntity = attacker == null ? null : attacker.getMinecraftEntity();

        return this.entity.damage(this.createDamageSource(damageType, sourceEntity, attackerEntity), amount);
    }

    private DamageSource createDamageSource(String damageType, Entity source, Entity attacker)
    {
        Identifier id = Identifier.tryParse(damageType == null ? "generic" : damageType.trim().toLowerCase(Locale.ROOT));
        DamageSource fallback = this.entity.getWorld().getDamageSources().generic();

        if (id == null)
        {
            return fallback;
        }

        Registry<DamageType> registry = this.entity.getWorld().getRegistryManager().get(RegistryKeys.DAMAGE_TYPE);
        RegistryEntry.Reference<DamageType> entry = registry.getEntry(RegistryKey.of(RegistryKeys.DAMAGE_TYPE, id)).orElse(null);

        if (entry == null)
        {
            entry = registry.getEntry(RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.tryParse("generic"))).orElse(null);
        }

        if (entry == null)
        {
            return fallback;
        }

        if (source != null && attacker != null)
        {
            return new DamageSource(entry, source, attacker);
        }
        else if (source != null)
        {
            return new DamageSource(entry, source);
        }

        return new DamageSource(entry);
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

    private static final String DEFAULT_MODIFIER_ID = "script";

    private static String toSnakeCase(String path)
    {
        if (path == null || path.isEmpty())
        {
            return path;
        }

        StringBuilder builder = new StringBuilder(path.length() + 4);

        for (int i = 0; i < path.length(); i++)
        {
            char character = path.charAt(i);

            if (Character.isUpperCase(character))
            {
                if (builder.length() > 0 && builder.charAt(builder.length() - 1) != '_')
                {
                    builder.append('_');
                }

                builder.append(Character.toLowerCase(character));
            }
            else
            {
                builder.append(character);
            }
        }

        return builder.toString();
    }

    private static EntityAttribute resolveAttribute(String attributeId)
    {
        if (attributeId == null || attributeId.isEmpty())
        {
            return null;
        }

        Identifier id = Identifier.tryParse(attributeId.trim());

        if (id == null)
        {
            return null;
        }

        EntityAttribute attribute = Registries.ATTRIBUTE.get(id);

        if (attribute == null)
        {
            String snake = toSnakeCase(id.getPath());

            if (!snake.equals(id.getPath()))
            {
                Identifier legacy = Identifier.tryParse(id.getNamespace() + ":" + snake);

                if (legacy != null)
                {
                    attribute = Registries.ATTRIBUTE.get(legacy);
                }
            }
        }

        return attribute;
    }

    private static EntityAttributeModifier.Operation parseOperation(String operation)
    {
        if (operation == null || operation.trim().isEmpty())
        {
            return EntityAttributeModifier.Operation.ADDITION;
        }

        switch (operation.trim().toLowerCase(Locale.ROOT))
        {
            case "add":
            case "addition":
                return EntityAttributeModifier.Operation.ADDITION;
            case "multiply_base":
            case "multiplybase":
                return EntityAttributeModifier.Operation.MULTIPLY_BASE;
            case "multiply_total":
            case "multiplytotal":
                return EntityAttributeModifier.Operation.MULTIPLY_TOTAL;
            default:
                try
                {
                    return EntityAttributeModifier.Operation.valueOf(operation.trim().toUpperCase(Locale.ROOT));
                }
                catch (IllegalArgumentException ignored)
                {
                    return null;
                }
        }
    }

    private static UUID modifierUuid(EntityAttribute attribute, String modifierId)
    {
        Identifier attributeKey = Registries.ATTRIBUTE.getId(attribute);
        String key = "mappet:attribute_modifier:" + (attributeKey == null ? attribute.getTranslationKey() : attributeKey.toString()) + ":" + (modifierId == null ? "" : modifierId);

        return UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
    }

    private EntityAttributeInstance getScriptAttributeInstance(String attributeId)
    {
        if (!(this.entity instanceof LivingEntity living))
        {
            return null;
        }

        EntityAttribute attribute = resolveAttribute(attributeId);

        return attribute == null ? null : living.getAttributeInstance(attribute);
    }

    @Override
    public void setModifier(String modifierName, double value)
    {
        this.setModifier(modifierName, DEFAULT_MODIFIER_ID, value, "add");
    }

    @Override
    public void setModifier(String attributeId, double value, String operation)
    {
        this.setModifier(attributeId, DEFAULT_MODIFIER_ID, value, operation);
    }

    @Override
    public void setModifier(String attributeId, String modifierId, double value, String operation)
    {
        if (!(this.entity instanceof LivingEntity living))
        {
            return;
        }

        EntityAttribute attribute = resolveAttribute(attributeId);
        EntityAttributeModifier.Operation parsed = parseOperation(operation);

        if (attribute == null || parsed == null)
        {
            return;
        }

        EntityAttributeInstance instance = living.getAttributeInstance(attribute);

        if (instance == null)
        {
            return;
        }

        String id = modifierId == null || modifierId.isEmpty() ? DEFAULT_MODIFIER_ID : modifierId;
        UUID uuid = modifierUuid(attribute, id);

        instance.removeModifier(uuid);
        instance.addPersistentModifier(new EntityAttributeModifier(uuid, "script." + id, value, parsed));
    }

    @Override
    public void setModifier(String attributeId, UUID uuid, String name, double value, String operation)
    {
        if (!(this.entity instanceof LivingEntity living))
        {
            return;
        }

        EntityAttribute attribute = resolveAttribute(attributeId);
        EntityAttributeModifier.Operation parsed = parseOperation(operation);

        if (attribute == null || parsed == null)
        {
            return;
        }

        EntityAttributeInstance instance = living.getAttributeInstance(attribute);

        if (instance == null)
        {
            return;
        }

        UUID id = uuid == null ? modifierUuid(attribute, DEFAULT_MODIFIER_ID) : uuid;
        String modifierName = name == null || name.isEmpty() ? "script." + id : name;

        instance.removeModifier(id);
        instance.addPersistentModifier(new EntityAttributeModifier(id, modifierName, value, parsed));
    }

    @Override
    public void setModifier(String attributeId, String modifierId, String name, double value, String operation)
    {
        if (!(this.entity instanceof LivingEntity living))
        {
            return;
        }

        EntityAttribute attribute = resolveAttribute(attributeId);
        EntityAttributeModifier.Operation parsed = parseOperation(operation);

        if (attribute == null || parsed == null)
        {
            return;
        }

        EntityAttributeInstance instance = living.getAttributeInstance(attribute);

        if (instance == null)
        {
            return;
        }

        UUID uuid;

        try
        {
            uuid = modifierId == null || modifierId.isEmpty() ? modifierUuid(attribute, DEFAULT_MODIFIER_ID) : UUID.fromString(modifierId);
        }
        catch (IllegalArgumentException ignored)
        {
            uuid = modifierUuid(attribute, modifierId == null ? DEFAULT_MODIFIER_ID : modifierId);
        }

        String modifierName = name == null || name.isEmpty() ? "script." + uuid : name;

        instance.removeModifier(uuid);
        instance.addPersistentModifier(new EntityAttributeModifier(uuid, modifierName, value, parsed));
    }

    @Override
    public double getModifier(String modifierName)
    {
        if (!(this.entity instanceof LivingEntity living))
        {
            return 0;
        }

        EntityAttribute attribute = resolveAttribute(modifierName);

        if (attribute == null)
        {
            return 0;
        }

        EntityAttributeInstance instance = living.getAttributeInstance(attribute);

        if (instance == null)
        {
            return 0;
        }

        EntityAttributeModifier modifier = instance.getModifier(modifierUuid(attribute, DEFAULT_MODIFIER_ID));

        if (modifier == null)
        {
            modifier = instance.getModifier(living.getUuid());
        }

        return modifier == null ? 0 : modifier.getValue();
    }

    @Override
    public void removeModifier(String modifierName)
    {
        if (!(this.entity instanceof LivingEntity living))
        {
            return;
        }

        EntityAttribute attribute = resolveAttribute(modifierName);

        if (attribute == null)
        {
            return;
        }

        EntityAttributeInstance instance = living.getAttributeInstance(attribute);

        if (instance == null)
        {
            return;
        }

        instance.removeModifier(modifierUuid(attribute, DEFAULT_MODIFIER_ID));
        instance.removeModifier(living.getUuid());
    }

    @Override
    public void removeAllModifiers()
    {
        if (this.entity instanceof LivingEntity living)
        {
            for (EntityAttribute type : Registries.ATTRIBUTE)
            {
                EntityAttributeInstance attribute = living.getAttributeInstance(type);

                if (attribute != null)
                {
                    attribute.clearModifiers();
                }
            }
        }
    }

    @Override
    public boolean setAttributeBase(String attributeId, double value)
    {
        EntityAttributeInstance instance = this.getScriptAttributeInstance(attributeId);

        if (instance == null)
        {
            return false;
        }

        instance.setBaseValue(value);

        return true;
    }

    @Override
    public double getAttributeBase(String attributeId)
    {
        EntityAttributeInstance instance = this.getScriptAttributeInstance(attributeId);

        return instance == null ? 0 : instance.getBaseValue();
    }

    @Override
    public double getAttributeValue(String attributeId)
    {
        EntityAttributeInstance instance = this.getScriptAttributeInstance(attributeId);

        return instance == null ? 0 : instance.getValue();
    }

    @Override
    public boolean setBaseValue(String attributeId, double value)
    {
        return this.setAttributeBase(attributeId, value);
    }

    @Override
    public double getBaseValue(String attributeId)
    {
        return this.getAttributeBase(attributeId);
    }

    @Override
    public boolean addAttributeModifier(String attributeId, String modifierId, double value, String operation)
    {
        if (!(this.entity instanceof LivingEntity living))
        {
            return false;
        }

        EntityAttribute attribute = resolveAttribute(attributeId);
        EntityAttributeModifier.Operation parsed = parseOperation(operation);

        if (attribute == null || parsed == null)
        {
            return false;
        }

        EntityAttributeInstance instance = living.getAttributeInstance(attribute);

        if (instance == null)
        {
            return false;
        }

        String id = modifierId == null || modifierId.isEmpty() ? DEFAULT_MODIFIER_ID : modifierId;
        UUID uuid = modifierUuid(attribute, id);

        instance.removeModifier(uuid);
        instance.addPersistentModifier(new EntityAttributeModifier(uuid, "script." + id, value, parsed));

        return true;
    }

    @Override
    public boolean hasAttributeModifier(String attributeId, String modifierId)
    {
        if (!(this.entity instanceof LivingEntity living))
        {
            return false;
        }

        EntityAttribute attribute = resolveAttribute(attributeId);

        if (attribute == null)
        {
            return false;
        }

        EntityAttributeInstance instance = living.getAttributeInstance(attribute);
        String id = modifierId == null || modifierId.isEmpty() ? DEFAULT_MODIFIER_ID : modifierId;

        return instance != null && instance.getModifier(modifierUuid(attribute, id)) != null;
    }

    @Override
    public boolean removeAttributeModifier(String attributeId, String modifierId)
    {
        if (!(this.entity instanceof LivingEntity living))
        {
            return false;
        }

        EntityAttribute attribute = resolveAttribute(attributeId);

        if (attribute == null)
        {
            return false;
        }

        EntityAttributeInstance instance = living.getAttributeInstance(attribute);
        String id = modifierId == null || modifierId.isEmpty() ? DEFAULT_MODIFIER_ID : modifierId;

        return instance != null && instance.tryRemoveModifier(modifierUuid(attribute, id));
    }

    @Override
    public void clearAttributeModifiers(String attributeId)
    {
        EntityAttributeInstance instance = this.getScriptAttributeInstance(attributeId);

        if (instance != null)
        {
            instance.clearModifiers();
        }
    }

    @Override
    public List<IScriptAttributeModifier> getAttributeModifiers(String attributeId)
    {
        List<IScriptAttributeModifier> modifiers = new ArrayList<>();
        EntityAttributeInstance instance = this.getScriptAttributeInstance(attributeId);

        if (instance != null)
        {
            for (EntityAttributeModifier modifier : instance.getModifiers())
            {
                if (modifier != null)
                {
                    modifiers.add(new ScriptAttributeModifier(modifier));
                }
            }
        }

        return modifiers;
    }

    /* StatusEffect effects */

    private static StatusEffect resolvePotion(String potionId)
    {
        if (potionId == null || potionId.isEmpty())
        {
            return null;
        }

        Identifier id = Identifier.tryParse(potionId);

        return id == null ? null : Registries.STATUS_EFFECT.get(id);
    }

    @Override
    public boolean applyPotion(StatusEffect potion, int duration, int amplifier, boolean particles)
    {
        return this.applyPotion(potion, duration, amplifier, false, particles, true);
    }

    @Override
    public boolean applyPotion(StatusEffect potion, int duration, int amplifier, boolean ambient, boolean particles, boolean showIcon)
    {
        if (!this.isLivingBase() || potion == null)
        {
            return false;
        }

        StatusEffectInstance effect = new StatusEffectInstance(potion, duration, amplifier, ambient, particles, showIcon);

        return ((LivingEntity) this.entity).addStatusEffect(effect);
    }

    @Override
    public int getPotionDuration(StatusEffect potion)
    {
        if (this.isLivingBase() && potion != null)
        {
            StatusEffectInstance effect = ((LivingEntity) this.entity).getStatusEffect(potion);

            return effect == null ? 0 : effect.getDuration();
        }

        return 0;
    }

    @Override
    public int getPotionAmplifier(StatusEffect potion)
    {
        if (this.isLivingBase() && potion != null)
        {
            StatusEffectInstance effect = ((LivingEntity) this.entity).getStatusEffect(potion);

            return effect == null ? 0 : effect.getAmplifier();
        }

        return 0;
    }

    @Override
    public int getPotionDuration(String potionId)
    {
        return this.getPotionDuration(resolvePotion(potionId));
    }

    @Override
    public int getPotionAmplifier(String potionId)
    {
        return this.getPotionAmplifier(resolvePotion(potionId));
    }

    @Override
    public List<IScriptPotionEffect> getActivePotions()
    {
        List<IScriptPotionEffect> effects = new ArrayList<>();

        if (this.isLivingBase())
        {
            for (StatusEffectInstance effect : ((LivingEntity) this.entity).getActiveStatusEffects().values())
            {
                if (effect != null)
                {
                    effects.add(new ScriptPotionEffect(effect));
                }
            }
        }

        return effects;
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
    public boolean hasPotion(String potionId)
    {
        StatusEffect potion = resolvePotion(potionId);

        return potion != null && this.hasPotion(potion);
    }

    @Override
    public boolean removePotion(StatusEffect potion)
    {
        if (this.isLivingBase() && potion != null)
        {
            return ((LivingEntity) this.entity).removeStatusEffect(potion);
        }

        return false;
    }

    @Override
    public boolean removePotion(String potionId)
    {
        StatusEffect potion = resolvePotion(potionId);

        return potion != null && this.removePotion(potion);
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
    public int executeCommand(String command)
    {
        if (command == null)
        {
            return 0;
        }

        String normalized = command.startsWith("/") ? command.substring(1) : command;

        return this.entity.getWorld().getServer().getCommandManager().executeWithPrefix(this.entity.getCommandSource(), normalized);
    }

    @Override
    public String getDimensionKey()
    {
        return this.entity.getWorld().getRegistryKey().getValue().toString();
    }

    @Override
    public boolean setDimension(String dimensionKey)
    {
        if (dimensionKey == null || dimensionKey.isEmpty() || this.entity.getServer() == null)
        {
            return false;
        }

        Identifier id = Identifier.tryParse(dimensionKey);

        if (id == null)
        {
            return false;
        }

        RegistryKey<World> key = RegistryKey.of(RegistryKeys.WORLD, id);
        ServerWorld world = this.entity.getServer().getWorld(key);

        if (world == null)
        {
            return false;
        }

        if (this.entity instanceof ServerPlayerEntity player)
        {
            player.teleport(world, player.getX(), player.getY(), player.getZ(), player.getYaw(), player.getPitch());
        }
        else
        {
            Entity moved = this.entity.moveToWorld(world);

            if (moved == null)
            {
                return false;
            }
        }

        return true;
    }

    @Override
    public void teleport(IScriptWorld world, double x, double y, double z, float yaw, float pitch)
    {
        if (world == null || !(world.getMinecraftWorld() instanceof ServerWorld serverWorld))
        {
            return;
        }

        if (this.entity instanceof ServerPlayerEntity player)
        {
            player.teleport(serverWorld, x, y, z, yaw, pitch);

            return;
        }

        if (this.entity.getWorld() != serverWorld)
        {
            Entity moved = this.entity.moveToWorld(serverWorld);

            if (moved == null)
            {
                return;
            }

            moved.refreshPositionAndAngles(x, y, z, yaw, pitch);
            moved.setHeadYaw(yaw);
        }
        else
        {
            this.entity.refreshPositionAndAngles(x, y, z, yaw, pitch);
            this.entity.setHeadYaw(yaw);
        }
    }

    @Override
    public List<IScriptEntity> getEntities(String selector)
    {
        return this.selectEntities(selector, this.entity.getCommandSource());
    }

    @Override
    public List<IScriptEntity> getEntities(String selector, double x, double y, double z)
    {
        return this.selectEntities(selector, this.entity.getCommandSource().withPosition(new net.minecraft.util.math.Vec3d(x, y, z)));
    }

    protected List<IScriptEntity> selectEntities(String selector, net.minecraft.server.command.ServerCommandSource source)
    {
        List<IScriptEntity> entities = new ArrayList<IScriptEntity>();

        if (selector == null)
        {
            return entities;
        }

        try
        {
            net.minecraft.command.EntitySelector parsed = new net.minecraft.command.EntitySelectorReader(
                new com.mojang.brigadier.StringReader(selector), true).read();

            for (Entity entity : parsed.getEntities(source))
            {
                entities.add(ScriptEntity.create(entity));
            }
        }
        catch (Exception e)
        {
            Mappet.LOGGER.warn("Failed to parse entity selector '{}': {}", selector, e.getMessage());
        }

        return entities;
    }

    @Override
    public void scheduleScript(String script, String function, int delayTicks)
    {
        this.scheduleScript(script, function, delayTicks, new Object[0]);
    }

    @Override
    public void scheduleScript(String script, String function, int delayTicks, Object... args)
    {
        if (CommonProxy.eventHandler != null)
        {
            CommonProxy.eventHandler.addExecutable(new mchorse.mappet.api.scripts.code.scheduling.ScheduledScriptFork(
                new DataContext(this.entity), script, function, delayTicks, args));
        }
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
        this.cancelMoveTo();

        if (durationTicks <= 0)
        {
            this.setPosition(x, y, z);

            return;
        }

        Interpolation interp = parseInterpolation(interpolation);
        EntityMoveAnimation animation = new EntityMoveAnimation(this, this.entity, interp, durationTicks,
            this.entity.getX(), this.entity.getY(), this.entity.getZ(), x, y, z, disableAI);

        synchronized (MOVE_ANIMATIONS)
        {
            MOVE_ANIMATIONS.put(this.entity, animation);
        }

        CommonProxy.eventHandler.addExecutable(animation);
    }

    @Override
    public void cancelMoveTo()
    {
        EntityMoveAnimation animation;

        synchronized (MOVE_ANIMATIONS)
        {
            animation = MOVE_ANIMATIONS.remove(this.entity);
        }

        if (animation != null)
        {
            animation.cancel();
        }
    }

    @Override
    public void stopMoving()
    {
        this.cancelMoveTo();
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

    @Override
    public void clearObservedEntity()
    {
        if (this.entity instanceof MobEntity)
        {
            this.removeLookAtGoals((MobEntity) this.entity);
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

    @Override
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
        if (!(this.entity instanceof MobEntity))
        {
            return;
        }

        MobEntity mob = (MobEntity) this.entity;
        PatrolDataStorage storage = PatrolDataStorage.getPatrolDataStorageOrNull(this.entity.getWorld());
        EntitiesAIPatrol current = PatrolDataStorage.findPatrolGoal(mob);
        List<PatrolDataStorage.PatrolPoint> points = new ArrayList<>();

        if (current != null)
        {
            points.addAll(patrolPointsFromTask(current));
        }
        else if (storage != null)
        {
            points.addAll(storage.getPatrolPoints(mob.getUuid()));
        }

        points.add(new PatrolDataStorage.PatrolPoint(BlockPos.ofFloored(x, y, z), speed, shouldCirculate, executeCommandOnArrival));

        PatrolDataStorage.removePatrolGoals(mob);
        mchorse.mappet.compat.EntityGoals.goals(mob).add(1, PatrolDataStorage.createPatrol(mob, points));

        if (storage != null)
        {
            storage.setPatrolPoints(mob.getUuid(), points);
        }
    }

    @Override
    public void clearEntityPatrols()
    {
        if (!(this.entity instanceof MobEntity))
        {
            return;
        }

        MobEntity mob = (MobEntity) this.entity;

        PatrolDataStorage.removePatrolGoals(mob);

        PatrolDataStorage storage = PatrolDataStorage.getPatrolDataStorageOrNull(this.entity.getWorld());

        if (storage != null)
        {
            storage.clear(mob.getUuid());
        }
    }

    @Override
    public List<ScriptVector> getEntityPatrolPoints()
    {
        List<ScriptVector> result = new ArrayList<>();

        if (!(this.entity instanceof MobEntity))
        {
            return result;
        }

        MobEntity mob = (MobEntity) this.entity;
        EntitiesAIPatrol task = PatrolDataStorage.findPatrolGoal(mob);

        if (task != null)
        {
            for (BlockPos pos : task.getPatrolPoints())
            {
                result.add(new ScriptVector(pos.getX(), pos.getY(), pos.getZ()));
            }

            return result;
        }

        PatrolDataStorage storage = PatrolDataStorage.getPatrolDataStorageOrNull(this.entity.getWorld());

        if (storage != null)
        {
            for (PatrolDataStorage.PatrolPoint point : storage.getPatrolPoints(mob.getUuid()))
            {
                result.add(new ScriptVector(point.pos.getX(), point.pos.getY(), point.pos.getZ()));
            }
        }

        return result;
    }

    @Override
    public void removeEntityPatrolPoint(int index)
    {
        if (!(this.entity instanceof MobEntity))
        {
            return;
        }

        MobEntity mob = (MobEntity) this.entity;
        PatrolDataStorage storage = PatrolDataStorage.getPatrolDataStorageOrNull(this.entity.getWorld());
        EntitiesAIPatrol task = PatrolDataStorage.findPatrolGoal(mob);

        if (task != null)
        {
            if (index < 0 || index >= task.getPatrolPoints().length)
            {
                return;
            }

            List<PatrolDataStorage.PatrolPoint> points = patrolPointsFromTask(task);
            points.remove(index);

            PatrolDataStorage.removePatrolGoals(mob);

            if (!points.isEmpty())
            {
                mchorse.mappet.compat.EntityGoals.goals(mob).add(1, PatrolDataStorage.createPatrol(mob, points));
            }

            if (storage != null)
            {
                if (points.isEmpty())
                {
                    storage.clear(mob.getUuid());
                }
                else
                {
                    storage.setPatrolPoints(mob.getUuid(), points);
                }
            }
        }
        else if (storage != null)
        {
            List<PatrolDataStorage.PatrolPoint> points = storage.getPatrolPoints(mob.getUuid());

            if (index >= 0 && index < points.size())
            {
                points.remove(index);

                if (points.isEmpty())
                {
                    storage.clear(mob.getUuid());
                }
                else
                {
                    storage.setPatrolPoints(mob.getUuid(), points);
                }
            }
        }
    }

    private static List<PatrolDataStorage.PatrolPoint> patrolPointsFromTask(EntitiesAIPatrol task)
    {
        List<PatrolDataStorage.PatrolPoint> points = new ArrayList<>();
        BlockPos[] positions = task.getPatrolPoints();
        boolean[] circulate = task.getShouldCirculate();
        String[] commands = task.getExecuteCommandOnArrival();
        double[] speeds = task.getSpeeds();

        if (positions == null)
        {
            return points;
        }

        for (int i = 0; i < positions.length; i++)
        {
            double speed = speeds != null && i < speeds.length ? speeds[i] : 1.0D;
            boolean shouldCirculate = circulate != null && i < circulate.length && circulate[i];
            String command = commands != null && i < commands.length ? commands[i] : "";

            points.add(new PatrolDataStorage.PatrolPoint(positions[i], speed, shouldCirculate, command));
        }

        return points;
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
        if (command == null || !(this.entity instanceof MobEntity))
        {
            return;
        }

        MobEntity entityLiving = (MobEntity) this.entity;

        removeSpecificRepeatingCommandTaskIfExists(entityLiving, command);

        if (this.entity.getWorld() instanceof ServerWorld)
        {
            RepeatingCommandDataStorage storage = RepeatingCommandDataStorage.getRepeatingCommandDataStorage(entity.getWorld());

            storage.removeSpecificRepeatingCommandData(entityLiving.getUuid(), command);
            storage.addRepeatingCommandData(entityLiving.getUuid(), command, frequency);
        }

        mchorse.mappet.compat.EntityGoals.goals(entityLiving).add(10, new EntityAIRepeatingCommand(entityLiving, command, frequency));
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

    @Override
    public List<String> getRepeatingCommands()
    {
        List<String> commands = new ArrayList<>();

        if (!(this.entity instanceof MobEntity))
        {
            return commands;
        }

        MobEntity entityLiving = (MobEntity) this.entity;

        for (PrioritizedGoal task : mchorse.mappet.compat.EntityGoals.goals(entityLiving).getGoals())
        {
            if (task.getGoal() instanceof EntityAIRepeatingCommand)
            {
                String command = ((EntityAIRepeatingCommand) task.getGoal()).getCommand();

                if (command != null && !commands.contains(command))
                {
                    commands.add(command);
                }
            }
        }

        if (commands.isEmpty() && this.entity.getWorld() instanceof ServerWorld)
        {
            RepeatingCommandDataStorage storage = RepeatingCommandDataStorage.getRepeatingCommandDataStorage(this.entity.getWorld());
            List<RepeatingCommandDataStorage.RepeatingCommandData> stored = storage.getRepeatingCommandData(entityLiving.getUuid());

            if (stored != null)
            {
                for (RepeatingCommandDataStorage.RepeatingCommandData data : stored)
                {
                    if (data.command != null && !commands.contains(data.command))
                    {
                        commands.add(data.command);
                    }
                }
            }
        }

        return commands;
    }

    @Override
    public boolean hasRepeatingCommand(String command)
    {
        if (command == null)
        {
            return false;
        }

        return this.getRepeatingCommands().contains(command);
    }

    /* Scripted move/rotate animations (one executable per animation) */

    private static class EntityMoveAnimation implements IExecutable
    {
        private final ScriptEntity<?> owner;
        private final Entity entity;
        private final Interpolation interpolation;
        private final int duration;
        private final double startX;
        private final double startY;
        private final double startZ;
        private final double targetX;
        private final double targetY;
        private final double targetZ;
        private final boolean restoreAI;
        private int step;
        private boolean cancelled;
        private boolean finished;

        EntityMoveAnimation(ScriptEntity<?> owner, Entity entity, Interpolation interpolation, int duration,
                            double startX, double startY, double startZ, double targetX, double targetY, double targetZ, boolean disableAI)
        {
            this.owner = owner;
            this.entity = entity;
            this.interpolation = interpolation;
            this.duration = duration;
            this.startX = startX;
            this.startY = startY;
            this.startZ = startZ;
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
            this.restoreAI = disableAI && entity instanceof MobEntity && !((MobEntity) entity).isAiDisabled();

            if (this.restoreAI)
            {
                ((MobEntity) entity).setAiDisabled(true);
            }
        }

        @Override
        public String getId()
        {
            return "mappet:entity_move_" + this.entity.getId();
        }

        @Override
        public boolean update()
        {
            if (this.cancelled)
            {
                return true;
            }

            if (this.entity.isRemoved())
            {
                this.finish();
                return true;
            }

            double progress = this.duration <= 0 ? 1.0D : (double) this.step / (double) this.duration;
            double x = this.interpolation.interpolate(this.startX, this.targetX, progress);
            double y = this.interpolation.interpolate(this.startY, this.targetY, progress);
            double z = this.interpolation.interpolate(this.startZ, this.targetZ, progress);

            this.owner.setPosition(x, y, z);
            this.step++;

            if (this.step > this.duration)
            {
                this.finish();
                return true;
            }

            return false;
        }

        void cancel()
        {
            if (this.cancelled)
            {
                return;
            }

            this.cancelled = true;
            this.restoreAI();
        }

        private void finish()
        {
            if (this.finished)
            {
                return;
            }

            this.finished = true;
            this.restoreAI();

            synchronized (MOVE_ANIMATIONS)
            {
                if (MOVE_ANIMATIONS.get(this.entity) == this)
                {
                    MOVE_ANIMATIONS.remove(this.entity);
                }
            }
        }

        private void restoreAI()
        {
            if (this.restoreAI && this.entity instanceof MobEntity)
            {
                ((MobEntity) this.entity).setAiDisabled(false);
            }
        }
    }

    private static class EntityRotateAnimation implements IExecutable
    {
        private final ScriptEntity<?> owner;
        private final Entity entity;
        private final Interpolation interpolation;
        private final int duration;
        private final float startPitch;
        private final float startYaw;
        private final float startYawHead;
        private final float targetPitch;
        private final float targetYaw;
        private final float targetYawHead;
        private int step;
        private boolean cancelled;

        EntityRotateAnimation(ScriptEntity<?> owner, Entity entity, Interpolation interpolation, int duration,
                              float startPitch, float startYaw, float startYawHead, float targetPitch, float targetYaw, float targetYawHead)
        {
            this.owner = owner;
            this.entity = entity;
            this.interpolation = interpolation;
            this.duration = duration;
            this.startPitch = startPitch;
            this.startYaw = startYaw;
            this.startYawHead = startYawHead;
            this.targetPitch = targetPitch;
            this.targetYaw = targetYaw;
            this.targetYawHead = targetYawHead;
        }

        @Override
        public String getId()
        {
            return "mappet:entity_rotate_" + this.entity.getId();
        }

        @Override
        public boolean update()
        {
            if (this.cancelled)
            {
                return true;
            }

            if (this.entity.isRemoved())
            {
                this.finish();
                return true;
            }

            double progress = this.duration <= 0 ? 1.0D : (double) this.step / (double) this.duration;
            float pitch = (float) this.interpolation.interpolate(this.startPitch, this.targetPitch, progress);
            float yaw = (float) this.interpolation.interpolate(this.startYaw, this.targetYaw, progress);
            float yawHead = (float) this.interpolation.interpolate(this.startYawHead, this.targetYawHead, progress);

            this.owner.setRotations(pitch, yaw, yawHead);
            this.step++;

            if (this.step > this.duration)
            {
                this.finish();
                return true;
            }

            return false;
        }

        void cancel()
        {
            this.cancelled = true;
        }

        private void finish()
        {
            synchronized (ROTATE_ANIMATIONS)
            {
                if (ROTATE_ANIMATIONS.get(this.entity) == this)
                {
                    ROTATE_ANIMATIONS.remove(this.entity);
                }
            }
        }
    }
}
