package mchorse.mappet.entities;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.factions.Faction;
import mchorse.mappet.api.factions.FactionAttitude;
import mchorse.mappet.api.npcs.Npc;
import mchorse.mappet.api.npcs.NpcDrop;
import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.capabilities.character.ICharacter;
import mchorse.mappet.entities.ai.*;
import mchorse.mappet.entities.ai.fly.EntityAINpcFly;
import mchorse.mappet.entities.ai.fly.FlyingMoveHelper;
import mchorse.mappet.entities.utils.MappetNpcRespawnManager;
import mchorse.mappet.entities.utils.NpcDamageSource;
import mchorse.mappet.items.ItemNpcTool;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.npc.PacketNpcStateChange;
import mchorse.mappet.utils.EntityUtils;
import mchorse.mappet.utils.MorphVisibilityManager;
import mchorse.mclib.utils.Interpolations;
import mchorse.metamorph.api.Morph;
import mchorse.metamorph.api.models.IMorphProvider;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.command.EntitySelector;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.BirdNavigation;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.block.BlockState;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.server.world.ServerWorld;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class EntityNpc extends PathAwareEntity implements IMorphProvider
{
    public static final int RENDER_DISTANCE = 160;

    private Morph morph = new Morph();
    private NpcState state = new NpcState();

    private int lastDamageTime;
    private boolean unkillableFailsafe = true;
    private Faction faction;
    private EntityAIHurtByTargetNpc targetAI;

    /**
     * Resolving a player's faction attitude walks the faction relation map and
     * reads the player's states. The target search asks for it repeatedly for
     * every nearby player, so the answer is remembered for a short while.
     */
    private final Map<UUID, CachedAttitude> attitudes = new HashMap<UUID, CachedAttitude>();

    /** One second: long enough to matter, short enough not to feel stale. */
    private static final int ATTITUDE_CACHE_TICKS = 20;

    private static final int ATTITUDE_CACHE_LIMIT = 64;

    private static class CachedAttitude
    {
        private final FactionAttitude attitude;
        private final int expiresAt;

        public CachedAttitude(FactionAttitude attitude, int expiresAt)
        {
            this.attitude = attitude;
            this.expiresAt = expiresAt;
        }
    }

    public float smoothYawHead;
    public float prevSmoothYawHead;
    public float smoothBodyYawHead;
    public float prevSmoothBodyYawHead;

    private Entity lastTarget;

    /**
     * Needs to fix a clone issue, when npc dies and you quick reload world
     */
    public boolean dieOnLoad = false;

    public EntityNpc(EntityType<? extends EntityNpc> type, World worldIn)
    {
        super(type, worldIn);
    }

    public static net.minecraft.entity.attribute.DefaultAttributeContainer.Builder createNpcAttributes()
    {
        return PathAwareEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3125D)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 2.0D);
    }

    @Override
    public void pushAwayFrom(Entity entityIn)
    {
        if (!this.state.immovable.get())
        {
            super.pushAwayFrom(entityIn);
        }

        if (this.getWorld().isClient)
        {
            return;
        }

        // Call the trigger for entity collision
        this.state.triggerEntityCollision.trigger(new DataContext(this, entityIn));
    }

    @Override
    public boolean hasNoGravity()
    {
        return this.state.hasNoGravity.get();
    }

    @Override
    public boolean canPickUpLoot()
    {
        return this.state.canPickUpLoot.get();
    }

    public boolean canBeSteered()
    {
        return this.state.canBeSteered.get();
    }

    @Override
    protected void updatePassengerPosition(Entity passenger, Entity.PositionUpdater positionUpdater)
    {
        if (this.hasPassenger(passenger))
        {
            int index = this.getPassengerList().indexOf(passenger);

            BlockPos offsetPos;
            if (this.state.steeringOffset.isEmpty() || index >= this.state.steeringOffset.size())
            {
                offsetPos = new BlockPos(0, 0, 0); // default offset
            }
            else
            {
                offsetPos = this.state.steeringOffset.get(index);
            }

            double offsetX = offsetPos.getX();
            double offsetY = this.getY() - 0.5 + EntityUtils.getHeight(this) + offsetPos.getY();
            double offsetZ = offsetPos.getZ();

            // Convert bodyYaw to radians as Java Math functions expect arguments in radians
            double bodyYaw = Math.toRadians(this.bodyYaw);

            // Rotate the offset vector by the entity's bodyYaw
            double rotatedOffsetX = offsetX * Math.cos(bodyYaw) - offsetZ * Math.sin(bodyYaw);
            double rotatedOffsetZ = offsetX * Math.sin(bodyYaw) + offsetZ * Math.cos(bodyYaw);

            // Add the rotated offset to the entity's position
            double finalPosX = this.getX() + rotatedOffsetX;
            double finalPosZ = this.getZ() + rotatedOffsetZ;

            // Update the passenger's position on both the server and the client
            positionUpdater.accept(passenger, finalPosX, offsetY, finalPosZ);
            this.setYaw(passenger.getYaw());
            this.setPitch(passenger.getPitch());
        }

        // Check if the passenger is a player and the entity can be steered and only allow the first passanger to steer it.
        if (passenger instanceof PlayerEntity && canBeSteered() && this.getPassengerList().indexOf(passenger) == (this.getPassengerList().size() - 1))
        {
            handleSteering((PlayerEntity) passenger);
        }
    }

    private void handleSteering(PlayerEntity player)
    {
        if (!this.getWorld().isClient)
        {
            float forward = player.forwardSpeed;
            float strafe = player.sidewaysSpeed;
            this.setYaw(player.getYaw());
            this.setHeadYaw(player.getHeadYaw());

            if (forward != 0 || strafe != 0)
            {
                float baseSpeed = state.speed.get() / 15; // slightly faster speed than walking (from testing)
                //boolean sprinting = GameSettings.isKeyDown(MinecraftClient.getInstance().gameSettings.keyBindSprint);
                //float sprintMultiplier = sprinting ? 1.5F : 1.0F; // adjust the multiplier according to desired sprint speed
                float speed = baseSpeed;// * sprintMultiplier

                // Calculate motion based on player input
                double motionX = -Math.sin(Math.toRadians(this.getYaw())) * forward + Math.cos(Math.toRadians(this.getYaw())) * strafe;
                double motionZ = Math.cos(Math.toRadians(this.getYaw())) * forward + Math.sin(Math.toRadians(this.getYaw())) * strafe;

                // Normalize motion vector
                double motionMagnitude = Math.sqrt(motionX * motionX + motionZ * motionZ);
                motionX /= motionMagnitude;
                motionZ /= motionMagnitude;

                // Apply speed
                net.minecraft.util.math.Vec3d velocity = this.getVelocity();
                this.setVelocity(motionX * speed, velocity.y, motionZ * speed);
                this.move(MovementType.SELF, this.getVelocity());

                // Set position and rotation on the client side
                this.refreshPositionAndAngles(this.getX(), this.getY(), this.getZ(), this.getYaw(), this.getPitch());
            }
        }
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition)
    {
        if (!this.hasPassengers())
        {
            super.fall(heightDifference, onGround, state, landedPosition);
        }
    }

    @Override
    protected EntityNavigation createNavigation(World world) {
        if (this.state != null && this.state.canFly.get()) {
            return new BirdNavigation(this, world);
        } else {
            return new MobNavigation(this, world);
        }
    }

    @Override
    protected void initGoals()
    {
        super.initGoals();

        this.goalSelector.clear(goal -> true);
        this.targetSelector.clear(goal -> true);

        double speed = 1D;

        if (this.state != null)
        {
            speed = this.state.speed.get();

            if (this.state.canSwim.get())
            {
                this.goalSelector.add(0, new SwimGoal(this));
            }

            if (!this.state.follow.get().isEmpty())
            {
                this.goalSelector.add(6, new EntityAIFollowTarget(this, speed, 2, 10));
            }
            else if (this.state.hasPost.get() && this.state.postPosition != null)
            {
                this.goalSelector.add(6, new EntityAIReturnToPost(this, this.state.postPosition, speed, this.state.postRadius.get()));
            }
            else if (!this.state.patrol.isEmpty())
            {
                this.goalSelector.add(6, new EntityAIPatrol(this, speed));
            }

            if (this.state.lookAround.get())
            {
                this.goalSelector.add(8, new LookAroundGoal(this));
            }

            if (this.state.lookAtPlayer.get())
            {
                this.goalSelector.add(9, new LookAtEntityGoal(this, PlayerEntity.class, this.state.pathDistance.get(), 1.0F));
            }

            if (this.state.wander.get())
            {
                this.goalSelector.add(9, new WanderAroundFarGoal(this, speed / 2D));
            }

            if (this.state.canFly.get())
            {
                this.moveControl = new FlyingMoveHelper(this);
                this.goalSelector.add(10, new EntityAINpcFly(this));
            }
            else if (this.state.alwaysWander.get())
            {
                this.goalSelector.add(10, new EntityAIAlwaysWander(this, speed / 2D));
            }
        }

        this.targetSelector.add(1, targetAI = new EntityAIHurtByTargetNpc(this, false));

        /* Without a faction targetCheck() can never return true, so the target
         * search would scan nearby entities and raycast for nothing. Only
         * register it for NPCs that can actually pick a target. */
        if (this.state != null && !this.state.faction.get().isEmpty())
        {
            this.targetSelector.add(2, new ActiveTargetGoal<LivingEntity>(this, LivingEntity.class, 10, true, false, this::targetCheck));
        }

        if (this.state != null)
        {
            this.goalSelector.add(4, new EntityAIAttackNpcMelee(this, speed, false, this.state.damageDelay.get()));
        }
    }

    private boolean targetCheck(LivingEntity entity)
    {
        if (this.isEntityOutOfPostDistance(entity))
        {
            return false;
        }

        Faction faction = this.getFaction();

        if (entity instanceof EntityNpc)
        {
            EntityNpc npc = (EntityNpc) entity;

            if (faction != null)
            {
                return faction.get(npc.getState().faction.get()) == FactionAttitude.AGGRESSIVE;
            }
        }

        if (entity instanceof ServerPlayerEntity)
        {
            ServerPlayerEntity player = (ServerPlayerEntity) entity;

            if (player.isSpectator() || player.isCreative())
            {
                return false;
            }

            FactionAttitude attitude = this.getPlayerAttitude(faction, entity);

            if (attitude != null)
            {
                return attitude == FactionAttitude.AGGRESSIVE;
            }
        }

        return faction != null && faction.othersAttitude == FactionAttitude.AGGRESSIVE;
    }

    private FactionAttitude getPlayerAttitude(Faction faction, Entity entity)
    {
        if (faction != null && entity instanceof ServerPlayerEntity)
        {
            ServerPlayerEntity player = (ServerPlayerEntity) entity;
            UUID id = player.getUuid();
            CachedAttitude cached = this.attitudes.get(id);

            if (cached != null && this.age < cached.expiresAt)
            {
                return cached.attitude;
            }

            ICharacter character = Character.get(player);

            if (character == null)
            {
                return null;
            }

            FactionAttitude attitude = faction.get(character.getStates());

            if (this.attitudes.size() >= ATTITUDE_CACHE_LIMIT)
            {
                this.attitudes.clear();
            }

            this.attitudes.put(id, new CachedAttitude(attitude, this.age + ATTITUDE_CACHE_TICKS));

            return attitude;
        }

        return null;
    }

    public void initialize()
    {
        this.state.triggerInitialize.trigger(this);
    }

    /* Getter and setters */

    public States getStates()
    {
        return this.state.states;
    }

    public Faction getFaction()
    {
        if (this.faction == null)
        {
            String faction = this.state.faction.get();

            this.faction = faction.isEmpty() ? null : Mappet.factions.load(faction);
        }

        return this.faction;
    }

    public void setNpc(Npc npc, NpcState state)
    {
        this.setState(state, false);

        if (this.state.id.get().isEmpty())
        {
            this.state.id.set(npc.getId());
        }
    }

    public String getNpcId()
    {
        return this.state.id.get();
    }

    public NpcState getState()
    {
        return this.state;
    }

    public void setState(NpcState state, boolean notify)
    {
        notify = true;
        // I added this because it is fine if it always notified the clients.
        // If I faced issues later I can revert this and check all usages of this method
        // to see if they need to notify the clients or not. (to make sure that e.g. shadowSize, steer-, etc.)

        this.state = new NpcState();
        this.state.deserializeNBT(state.serializeNBT());

        /* Set */
        this.getAttributeInstance(EntityAttributes.GENERIC_FOLLOW_RANGE).setBaseValue(this.state.pathDistance.get());
        this.navigation = this.createNavigation(this.getWorld());

        /* Set health */
        double max = this.getMaxHealth();
        double health = this.getHealth();

        this.setMaxHealth(state.maxHealth.get());
        this.setHealth((float) MathHelper.clamp(state.maxHealth.get() * (health / max), 1, state.maxHealth.get()));

        /* Morphing */
        this.morph.set(state.morph);

        if (!this.getWorld().isClient)
        {
            MorphVisibilityManager.onBaseMorphChanged(this, state.morph);
        }

        if (notify)
        {
            this.sendNpcStateChangePacket();
        }

        this.faction = null;
        this.attitudes.clear();

        this.initGoals();
    }

    public void sendNpcStateChangePacket()
    {
        if (this.getWorld() instanceof ServerWorld)
        {
            Dispatcher.sendToTracked(this, new PacketNpcStateChange(this));
            MorphVisibilityManager.reapplyToViewers(this);
        }
    }

    @Override
    public AbstractMorph getMorph()
    {
        return this.morph.get();
    }


    public LivingEntity getFollowTarget()
    {
        if (this.state.follow.get().isEmpty())
        {
            return null;
        }

        if ("@r".equals(this.state.follow.get()))
        {
            List<? extends PlayerEntity> players = this.getWorld().getPlayers();

            return players.isEmpty() ? null : players.get(this.random.nextInt(players.size()));
        }
        else if (this.state.follow.get().startsWith("@"))
        {
            try
            {
                ServerCommandSource sender = CommandNpc.getCommandSender(this);
                List<? extends Entity> entities = mchorse.mclib.commands.utils.EntitySelectorUtils.getEntities(sender, this.state.follow.get());
                for (Entity entity : entities)
                {
                    if (entity instanceof LivingEntity)
                    {
                        return (LivingEntity) entity;
                    }
                }
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }
        else
        {
            try
            {
                PlayerEntity player = Mappet.server.getPlayerManager().getPlayer(this.state.follow.get());
                return player == null ? Mappet.server.getPlayerManager().getPlayer(UUID.fromString(this.state.follow.get())) : player;
            }
            catch (Exception e)
            {
            }
        }

        return null;
    }

    public void setMorph(AbstractMorph morph)
    {
        this.morph.set(morph);
        this.state.morph = morph;

        if (!this.getWorld().isClient)
        {
            MorphVisibilityManager.onBaseMorphChanged(this, morph);
        }
    }

    public void setMaxHealth(double value)
    {
        this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(value);
    }

    /* Other stuff */

    @Override
    public void tick()
    {
        if (this.lastTarget != this.getTarget())
        {
            this.lastTarget = this.getTarget();

            this.state.triggerTarget.trigger(new DataContext(this, this.lastTarget));
        }

        this.healthFailsafe();
        this.updateAttackTarget();

        super.tick();

        if (!this.morph.isEmpty())
        {
            this.morph.get().update(this);
        }

        if (this.state.regenDelay.get() > 0 && !this.getWorld().isClient)
        {
            int regen = this.state.regenFrequency.get() == 0 ? 1 : this.state.regenFrequency.get();

            if (this.lastDamageTime >= this.state.regenDelay.get() && this.age % regen == 0)
            {
                if (this.getHealth() > 0 && this.getHealth() < this.getMaxHealth())
                {
                    this.heal(1F);
                }
            }

            this.lastDamageTime += 1;
        }

        if (this.getWorld().isClient)
        {
            this.prevSmoothYawHead = this.smoothYawHead;
            this.smoothYawHead = Interpolations.lerpYaw(this.smoothYawHead, this.headYaw, 0.5F);
            this.prevSmoothBodyYawHead = this.smoothBodyYawHead;
            this.smoothBodyYawHead = Interpolations.lerpYaw(this.smoothBodyYawHead, this.bodyYaw, 0.5F);
        }
        else if (!this.state.triggerTick.isEmpty())
        {
            this.state.triggerTick.trigger(this);
        }
    }

    /**
     * If player's attitude has switched, then NPC should stop chasing
     */
    private boolean isEntityOutOfPostDistance(Entity entity)
    {
        if (this.state == null || this.state.postPosition == null || !this.state.hasPost.get())
        {
            return false;
        }

        BlockPos post = this.state.postPosition;
        BlockPos position = entity.getBlockPos();
        double distance = post.getSquaredDistance(position);

        return distance > this.state.fallback.get() * this.state.fallback.get();
    }

    private void updateAttackTarget()
    {
        if (this.state != null && this.getTarget() != null && this.state.postPosition != null && this.state.hasPost.get() && this.isEntityOutOfPostDistance(this.getTarget()))
        {
            this.targetAI.reset = true;
            this.setTarget(null);
        }

        if (this.faction == null || this.age % 10 != 0)
        {
            return;
        }

        Entity entity = this.getTarget();

        if (entity instanceof ServerPlayerEntity)
        {
            ServerPlayerEntity player = (ServerPlayerEntity) entity;
            Faction faction = this.getFaction();
            FactionAttitude attitude = this.getPlayerAttitude(faction, player);

            if (attitude == FactionAttitude.FRIENDLY || player.isCreative())
            {
                this.setTarget(null);
            }
        }
    }

    @Override
    protected void updatePostDeath()
    {
        if (this.state.killable.get() || !this.unkillableFailsafe)
        {
            super.updatePostDeath();
        }
    }

    @Override
    protected void dropLoot(DamageSource source, boolean causedByPlayer)
    {
        super.dropLoot(source, causedByPlayer);
        for (NpcDrop drop : this.state.drops)
        {
            if (this.random.nextFloat() < drop.chance)
            {
                this.dropStack(drop.stack.copy());
            }
        }
    }

    @Override
    public boolean tryAttack(Entity entityIn)
    {
        DamageSource source = Mappet.npcsPeacefulDamage.get() ? new NpcDamageSource(this) : this.getDamageSources().mobAttack(this);
        /* EntityCreature's 1.12 implementation did not perform a second
           attribute-based attack here. PathAwareEntity does in 1.20, and
           requires GENERIC_ATTACK_DAMAGE even when the scripted hit was
           rejected (for example, against a creative player). Mappet damage
           is entirely controlled by NpcState, so return that hit directly. */
        return entityIn.damage(source, this.state.damage.get());
    }

    @Override
    public boolean damage(DamageSource damage, float damageAmount)
    {
        boolean applied = super.damage(damage, damageAmount);

        if (applied && !this.isInvulnerableTo(damage))
        {
            this.lastDamageTime = 0;
        }

        this.healthFailsafe();
        this.state.triggerDamaged.trigger(this);
        return applied;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source)
    {
        if (this.getWorld().isClient)
        {
            return true;
        }

        Entity entity = source.getAttacker();

        if (entity instanceof ServerPlayerEntity)
        {
            ServerPlayerEntity player = (ServerPlayerEntity) entity;
            Faction faction = this.getFaction();
            FactionAttitude attitude = this.getPlayerAttitude(faction, player);

            if (attitude == FactionAttitude.FRIENDLY && !player.isCreative())
            {
                return true;
            }
        }

        if (this.state.invincible.get())
        {
            return !(source.isSourceCreativePlayer() || source.isOf(DamageTypes.OUT_OF_WORLD));
        }

        if (!this.state.canFallDamage.get() && source.isOf(DamageTypes.FALL))
        {
            return true;
        }

        return super.isInvulnerableTo(source);
    }

    @Override
    public void kill()
    {
        this.unkillableFailsafe = false;

        super.kill();
    }

    @Override
    public void onDeath(DamageSource cause)
    {
        super.onDeath(cause);
        if (this.state.respawn.get() && !this.dieOnLoad)
        {
            MappetNpcRespawnManager respawnManager = MappetNpcRespawnManager.get(this.getWorld());

            respawnManager.addDiedNpc(this);
            this.dieOnLoad = true;
        }
        this.state.triggerDied.trigger(this, cause.getAttacker());
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared)
    {
        return this.state.unique.get();
    }

    public void healthFailsafe()
    {
        if (!this.state.killable.get() && this.getHealth() <= 0 && this.unkillableFailsafe)
        {
            this.setHealth(0.001F);
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand)
    {
        if (!this.getWorld().isClient)
        {
            if (!player.getStackInHand(hand).useOnEntity(player, this, hand).isAccepted())
            {
                this.state.triggerInteract.trigger(new DataContext(this, player));
            }

            // Start riding the NPC when interacted with
            if (
                    ((this.getPassengerList().size() < this.state.steeringOffset.size()) || this.state.steeringOffset.isEmpty()) &&
                            this.canBeSteered() &&
                            !(player.getStackInHand(hand).getItem() instanceof ItemNpcTool)
            )
            {
                player.startRiding(this, true);
            }
        }

        return ActionResult.SUCCESS;
    }

    /* NBT (de)serialization */

    @Override
    public void writeCustomDataToNbt(NbtCompound tag)
    {
        tag.putBoolean("DieOnLoad", this.dieOnLoad);

        /*
         * Do not load data to NBT, if NPC has to die
         * Prevents repeated trigger and drop.
         */

        if (!this.dieOnLoad)
        {
            tag.put("State", this.state.serializeNBT());
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound tag)
    {
        NpcState state = new NpcState();

        state.deserializeNBT(tag.getCompound("State"));

        /* gamma -> public alpha */
        if (tag.contains("States"))
        {
            state.states.deserializeNBT(tag.getCompound("States"));
        }

        this.setState(state, false);

        if (tag.contains("NpcId"))
        {
            state.id.set(tag.getString("NpcId"));
        }

        if (tag.contains("DieOnLoad") && tag.getBoolean("DieOnLoad"))
        {
            this.discard();
        }
    }

    /* Client stuff */

    /**
     * Is actor in range in render distance
     * <p>
     * This method is responsible for checking if this entity is
     * available for rendering. Rendering range is configurable.
     */
    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double distance)
    {
        double d0 = this.getBoundingBox().getAverageSideLength();

        if (Double.isNaN(d0))
        {
            d0 = 1.0D;
        }

        d0 = d0 * RENDER_DISTANCE;

        return distance < d0 * d0;
    }

    public void setStringInData(String key, String value)
    {
        INBTCompound fullData = new ScriptNBTCompound(this.writeNbt(new NbtCompound()));
        fullData.getCompound("State").setString(key, value);
        this.readNbt(fullData.getNbtCompound());
    }

    @Override
    public boolean isFireImmune()
    {
        return !this.state.canGetBurned.get() || super.isFireImmune();
    }

    @Override
    public int getXpToDrop()
    {
        return this.state.xp.get();
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player)
    {
        super.onStartedTrackingBy(player);
        Dispatcher.sendTo(new PacketNpcStateChange(this), player);
    }
}
