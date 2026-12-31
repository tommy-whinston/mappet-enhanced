package mchorse.mappet.api.scripts.code.entities;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.npcs.Npc;
import mchorse.mappet.api.npcs.NpcDrop;
import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.code.triggers.ScriptTrigger;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.entities.IScriptNpc;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.utils.MorphVisibilityManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ScriptNpc extends ScriptEntity<EntityNpc> implements IScriptNpc
{
    public ScriptNpc(EntityNpc entity)
    {
        super(entity);
    }

    private void updateState(Consumer<NpcState> mutator)
    {
        NpcState state = this.entity.getState();

        mutator.accept(state);
        this.entity.setState(state, false);
    }

    @Override
    public EntityNpc getMappetNpc()
    {
        return this.entity;
    }

    @Override
    public String getNpcId()
    {
        return this.entity.getNpcId();
    }

    @Override
    public boolean setMorph(AbstractMorph morph)
    {
        AbstractMorph copy = MorphUtils.copy(morph);

        this.updateState(state -> state.morph = copy);

        return true;
    }

    @Override
    public void setMorphVisibleTo(AbstractMorph morph, IScriptPlayer viewer)
    {
        if (viewer != null)
        {
            MorphVisibilityManager.set(this.entity, viewer.getMinecraftPlayer(), morph);
        }
    }

    @Override
    public void setMorphVisibleTo(AbstractMorph morph, List<IScriptPlayer> viewers)
    {
        if (viewers == null || viewers.isEmpty())
        {
            return;
        }

        for (IScriptPlayer viewer : viewers)
        {
            if (viewer != null)
            {
                MorphVisibilityManager.set(this.entity, viewer.getMinecraftPlayer(), morph);
            }
        }
    }

    @Override
    public String getNpcState()
    {
        return this.entity.getState().stateName.get();
    }

    @Override
    public boolean setState(String stateId)
    {
        return mchorse.mappet.api.scripts.code.content.ScriptNpcSupport.setState(this, stateId);
    }

    @Override
    public void setNpcState(String stateId)
    {
        String npcId = this.entity.getNpcId();
        Npc npc = Mappet.npcs.load(npcId);
        NpcState state = npc == null ? null : npc.states.get(stateId);

        if (npc != null && state == null && npc.states.containsKey("default"))
        {
            state = npc.states.get("default");
        }

        if (state != null)
        {
            this.entity.setNpc(npc, state);
            this.entity.setStringInData("StateName", stateId);
        }

        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public void setMaxHp(float hp)
    {
        this.setNpcMaxHealth(hp);
    }

    @Override
    public float getNpcMaxHealth()
    {
        return this.entity.getState().maxHealth.get();
    }

    @Override
    public void setNpcMaxHealth(float hp)
    {
        if (hp > 0)
        {
            this.updateState(state -> state.maxHealth.set(hp));
        }
    }

    @Override
    public float getNpcHealth()
    {
        return this.entity.getState().health.get();
    }

    @Override
    public void setNpcHealth(float health)
    {
        if (health < 0 || Float.isNaN(health))
        {
            return;
        }

        float max = this.entity.getState().maxHealth.get();
        float clamped = max > 0 ? Math.min(health, max) : health;

        this.updateState(state -> state.health.set(clamped));

        float currentMax = this.entity.getMaxHealth();

        this.entity.setHealth(currentMax > 0 ? Math.max(0F, Math.min(clamped, currentMax)) : clamped);
    }

    @Override
    public boolean isUnique()
    {
        return this.entity.getState().unique.get();
    }

    @Override
    public void setUnique(boolean unique)
    {
        this.updateState(state -> state.unique.set(unique));
    }

    @Override
    public void setFaction(String faction)
    {
        String value = faction == null ? "" : faction;

        this.updateState(state -> state.faction.set(value));
    }

    @Override
    public int getRegenDelay()
    {
        return this.entity.getState().regenDelay.get();
    }

    @Override
    public void setRegenDelay(int ticks)
    {
        int value = Math.max(0, ticks);

        this.updateState(state -> state.regenDelay.set(value));
    }

    @Override
    public int getRegenFrequency()
    {
        return this.entity.getState().regenFrequency.get();
    }

    @Override
    public void setRegenFrequency(int ticks)
    {
        int value = Math.max(0, ticks);

        this.updateState(state -> state.regenFrequency.set(value));
    }

    @Override
    public void canPickUpLoot(boolean canPickUpLoot)
    {
        this.updateState(state -> state.canPickUpLoot.set(canPickUpLoot));
    }

    @Override
    public void follow(String target)
    {
        String value = target == null ? "" : target;

        this.updateState(state -> state.follow.set(value));
    }

    @Override
    public String getFaction()
    {
        return this.entity.getState().faction.get();
    }

    @Override
    public void setCanBeSteered(boolean enabled)
    {
        this.updateState(state -> state.canBeSteered.set(enabled));
    }

    @Override
    public boolean canBeSteered()
    {
        return this.entity.getState().canBeSteered.get();
    }

    @Override
    public void setSteeringOffset(int index, float x, float y, float z)
    {
        if (index < 0)
        {
            throw new IndexOutOfBoundsException("Invalid index: " + index);
        }

        BlockPos offset = BlockPos.ofFloored(x, y, z);

        this.updateState(state ->
        {
            while (state.steeringOffset.size() <= index)
            {
                state.steeringOffset.add(BlockPos.ORIGIN);
            }

            state.steeringOffset.set(index, offset);
        });
    }

    @Override
    public void addSteeringOffset(float x, float y, float z)
    {
        BlockPos offset = BlockPos.ofFloored(x, y, z);

        this.updateState(state -> state.steeringOffset.add(offset));
    }

    @Override
    public List<ScriptVector> getSteeringOffsets()
    {
        NpcState state = this.entity.getState();
        List<ScriptVector> steeringOffsets = new ArrayList<>();

        for (BlockPos pos : state.steeringOffset)
        {
            steeringOffsets.add(new ScriptVector(pos.getX(), pos.getY(), pos.getZ()));
        }

        return steeringOffsets;
    }

    @Override
    public void setNpcSpeed(float speed)
    {
        this.updateState(state -> state.speed.set(speed));
    }

    @Override
    public float getNpcSpeed()
    {
        return this.entity.getState().speed.get();
    }

    @Override
    public void setJumpPower(float jumpHeight)
    {
        this.updateState(state -> state.jumpPower.set(jumpHeight));
    }

    @Override
    public float getJumpPower()
    {
        return this.entity.getState().jumpPower.get();
    }

    @Override
    public void setInvincible(boolean invincible)
    {
        this.updateState(state -> state.invincible.set(invincible));
    }

    @Override
    public boolean isInvincible()
    {
        return this.entity.getState().invincible.get();
    }

    @Override
    public void setCanSwim(boolean canSwim)
    {
        this.updateState(state -> state.canSwim.set(canSwim));
    }

    @Override
    public boolean canSwim()
    {
        return this.entity.getState().canSwim.get();
    }

    @Override
    public void setImmovable(boolean immovable)
    {
        this.updateState(state -> state.immovable.set(immovable));
    }

    @Override
    public boolean isImmovable()
    {
        return this.entity.getState().immovable.get();
    }

    @Override
    public void setShadowSize(float size)
    {
        this.updateState(state -> state.shadowSize.set(size));
    }

    @Override
    public float getShadowSize()
    {
        return this.entity.getState().shadowSize.get();
    }

    @Override
    public float setXpValue(int xp)
    {
        this.updateState(state -> state.xp.set(xp));

        return xp;
    }

    @Override
    public int getXpValue()
    {
        return this.entity.getState().xp.get();
    }

    @Override
    public float getPathDistance()
    {
        NpcState state = this.entity.getState();
        return state.pathDistance.get();
    }

    @Override
    public void setPathDistance(float sightRadius)
    {
        this.updateState(state -> state.pathDistance.set(sightRadius));
    }

    @Override
    public void setAttackRange(float sightDistance)
    {
        this.updateState(state -> state.sightDistance.set(sightDistance));
    }

    @Override
    public float getAttackRange()
    {
        return this.entity.getState().sightDistance.get();
    }

    @Override
    public void setKillable(boolean killable)
    {
        this.updateState(state -> state.killable.set(killable));
    }

    @Override
    public boolean isKillable()
    {
        return this.entity.getState().killable.get();
    }

    @Override
    public boolean canGetBurned()
    {
        return this.entity.getState().canGetBurned.get();
    }

    @Override
    public void canGetBurned(boolean canGetBurned)
    {
        this.updateState(state -> state.canGetBurned.set(canGetBurned));
    }

    @Override
    public boolean canFallDamage()
    {
        return this.entity.getState().canFallDamage.get();
    }

    @Override
    public void canFallDamage(boolean canFallDamage)
    {
        this.updateState(state -> state.canFallDamage.set(canFallDamage));
    }

    @Override
    public float getDamage()
    {
        return this.entity.getState().damage.get();
    }

    @Override
    public void setDamage(float damage)
    {
        this.updateState(state -> state.damage.set(damage));
    }

    @Override
    public int getDamageDelay()
    {
        return this.entity.getState().damageDelay.get();
    }

    @Override
    public void setDamageDelay(int damageDelay)
    {
        this.updateState(state -> state.damageDelay.set(damageDelay));
    }

    @Override
    public boolean doesWander()
    {
        return this.entity.getState().wander.get();
    }

    @Override
    public void setWander(boolean wander)
    {
        this.updateState(state -> state.wander.set(wander));
    }

    @Override
    public boolean doesLookAround()
    {
        return this.entity.getState().lookAround.get();
    }

    @Override
    public void setLookAround(boolean lookAround)
    {
        this.updateState(state -> state.lookAround.set(lookAround));
    }

    @Override
    public boolean doesLookAtPlayer()
    {
        return this.entity.getState().lookAtPlayer.get();
    }

    @Override
    public void setLookAtPlayer(boolean lookAtPlayer)
    {
        this.updateState(state -> state.lookAtPlayer.set(lookAtPlayer));
    }

    /* New NpcState fields */

    @Override
    public boolean canRanged()
    {
        return this.entity.getState().canRanged.get();
    }

    @Override
    public void setCanRanged(boolean value)
    {
        this.updateState(state -> state.canRanged.set(value));
    }

    @Override
    public boolean hasPost()
    {
        return this.entity.getState().hasPost.get();
    }

    @Override
    public void setHasPost(boolean value)
    {
        this.updateState(state -> state.hasPost.set(value));
    }

    @Override
    public ScriptVector getPostPosition()
    {
        BlockPos pos = this.entity.getState().postPosition;

        return pos == null ? null : new ScriptVector(pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public void setPostPosition(double x, double y, double z)
    {
        BlockPos pos = BlockPos.ofFloored(x, y, z);

        this.updateState(state -> state.postPosition = pos);
    }

    @Override
    public float getPostRadius()
    {
        return this.entity.getState().postRadius.get();
    }

    @Override
    public void setPostRadius(float radius)
    {
        this.updateState(state -> state.postRadius.set(radius));
    }

    @Override
    public float getFallback()
    {
        return this.entity.getState().fallback.get();
    }

    @Override
    public void setFallback(float distance)
    {
        this.updateState(state -> state.fallback.set(distance));
    }

    @Override
    public boolean isPatrolCirculate()
    {
        return this.entity.getState().patrolCirculate.get();
    }

    @Override
    public void setPatrolCirculate(boolean circulate)
    {
        this.updateState(state -> state.patrolCirculate.set(circulate));
    }

    @Override
    public float getSightRadius()
    {
        return this.entity.getState().sightRadius.get();
    }

    @Override
    public void setSightRadius(float angle)
    {
        this.updateState(state -> state.sightRadius.set(angle));
    }

    @Override
    public float getFlee()
    {
        return this.entity.getState().flee.get();
    }

    @Override
    public void setFlee(float health)
    {
        this.updateState(state -> state.flee.set(health));
    }

    @Override
    public boolean doesAlwaysWander()
    {
        return this.entity.getState().alwaysWander.get();
    }

    @Override
    public void setAlwaysWander(boolean value)
    {
        this.updateState(state -> state.alwaysWander.set(value));
    }

    @Override
    public boolean canFly()
    {
        return this.entity.getState().canFly.get();
    }

    @Override
    public void setCanFly(boolean value)
    {
        this.updateState(state -> state.canFly.set(value));
    }

    @Override
    public void setFlightHeight(float min, float max)
    {
        this.updateState(state ->
        {
            state.flightMinHeight.set((double) min);
            state.flightMaxHeight.set((double) max);
        });
    }

    @Override
    public float getFlightMinHeight()
    {
        return this.entity.getState().flightMinHeight.get().floatValue();
    }

    @Override
    public float getFlightMaxHeight()
    {
        return this.entity.getState().flightMaxHeight.get().floatValue();
    }

    @Override
    public boolean hasNoGravity()
    {
        return this.entity.getState().hasNoGravity.get();
    }

    @Override
    public void setHasNoGravity(boolean value)
    {
        this.updateState(state -> state.hasNoGravity.set(value));
    }

    @Override
    public void addDrop(IScriptItemStack stack, float chance)
    {
        if (stack == null || stack.isEmpty() || chance <= 0)
        {
            return;
        }

        NpcDrop drop = new NpcDrop();

        drop.stack = stack.getMinecraftItemStack().copy();
        drop.chance = Math.min(1F, chance);

        this.updateState(state -> state.drops.add(drop));
    }

    @Override
    public void clearDrops()
    {
        this.updateState(state -> state.drops.clear());
    }

    @Override
    public boolean doesRespawn()
    {
        return this.entity.getState().respawn.get();
    }

    @Override
    public void setRespawn(boolean value)
    {
        this.updateState(state -> state.respawn.set(value));
    }

    @Override
    public int getRespawnDelay()
    {
        return this.entity.getState().respawnDelay.get();
    }

    @Override
    public void setRespawnDelay(int ticks)
    {
        this.updateState(state -> state.respawnDelay.set(Math.max(0, ticks)));
    }

    @Override
    public boolean doesRespawnOnCoordinates()
    {
        return this.entity.getState().respawnOnCoordinates.get();
    }

    @Override
    public void setRespawnOnCoordinates(boolean value)
    {
        this.updateState(state -> state.respawnOnCoordinates.set(value));
    }

    @Override
    public double getRespawnPosX()
    {
        return this.entity.getState().respawnPosX.get();
    }

    @Override
    public void setRespawnPosX(double x)
    {
        this.updateState(state -> state.respawnPosX.set(x));
    }

    @Override
    public double getRespawnPosY()
    {
        return this.entity.getState().respawnPosY.get();
    }

    @Override
    public void setRespawnPosY(double y)
    {
        this.updateState(state -> state.respawnPosY.set(y));
    }

    @Override
    public double getRespawnPosZ()
    {
        return this.entity.getState().respawnPosZ.get();
    }

    @Override
    public void setRespawnPosZ(double z)
    {
        this.updateState(state -> state.respawnPosZ.set(z));
    }

    @Override
    public ScriptVector getRespawnPosition()
    {
        NpcState state = this.entity.getState();

        return new ScriptVector(state.respawnPosX.get(), state.respawnPosY.get(), state.respawnPosZ.get());
    }

    @Override
    public void setRespawnPosition(double x, double y, double z)
    {
        this.updateState(state ->
        {
            state.respawnOnCoordinates.set(true);
            state.respawnPosX.set(x);
            state.respawnPosY.set(y);
            state.respawnPosZ.set(z);
        });
    }

    @Override
    public void clearRespawnPosition()
    {
        this.updateState(state ->
        {
            state.respawnOnCoordinates.set(false);
            state.respawnPosX.set(0.0D);
            state.respawnPosY.set(0.0D);
            state.respawnPosZ.set(0.0D);
        });
    }

    @Override
    public boolean doesRespawnSaveUuid()
    {
        return this.entity.getState().respawnSaveUUID.get();
    }

    @Override
    public void setRespawnSaveUuid(boolean value)
    {
        this.updateState(state -> state.respawnSaveUUID.set(value));
    }

    @Override
    public INBTCompound getStateData()
    {
        return new ScriptNBTCompound(this.entity.getState().serializeNBT());
    }

    @Override
    public void setStateData(INBTCompound data)
    {
        if (data == null)
        {
            return;
        }

        NpcState state = new NpcState();

        state.deserializeNBT(data.getNbtCompound());
        this.entity.setState(state, false);
    }

    /* Triggers */

    @Override
    public void addPatrolPoint(int x, int y, int z)
    {
        BlockPos pos = new BlockPos(x, y, z);

        this.updateState(state ->
        {
            state.patrol.add(pos);
            state.patrolTriggers.add(new Trigger());
        });
    }

    @Override
    public void clearPatrolPoints()
    {
        this.updateState(state ->
        {
            state.patrol.clear();
            state.patrolTriggers.clear();
        });
    }

    @Override
    public void removePatrolPoint(int index)
    {
        this.updateState(state ->
        {
            if (index >= 0 && index < state.patrol.size())
            {
                state.patrol.remove(index);

                if (index < state.patrolTriggers.size())
                {
                    state.patrolTriggers.remove(index);
                }
            }
        });
    }

    @Override
    public void removePatrolPoint(int x, int y, int z)
    {
        this.updateState(state ->
        {
            for (int index = state.patrol.size() - 1; index >= 0; index--)
            {
                BlockPos point = state.patrol.get(index);

                if (point.getX() == x && point.getY() == y && point.getZ() == z)
                {
                    state.patrol.remove(index);

                    if (index < state.patrolTriggers.size())
                    {
                        state.patrolTriggers.remove(index);
                    }
                }
            }
        });
    }

    @Override
    public void setPatrolPoint(int index, int x, int y, int z, IScriptTrigger trigger)
    {
        if (index < 0)
        {
            throw new IndexOutOfBoundsException("Invalid patrol point index: " + index);
        }

        BlockPos pos = new BlockPos(x, y, z);
        Trigger triggerValue = trigger == null ? new Trigger() : trigger.getTrigger();

        this.updateState(state ->
        {
            while (state.patrol.size() <= index)
            {
                state.patrol.add(BlockPos.ORIGIN);
            }

            while (state.patrolTriggers.size() <= index)
            {
                state.patrolTriggers.add(new Trigger());
            }

            state.patrol.set(index, pos);
            state.patrolTriggers.set(index, triggerValue);
        });
    }

    @Override
    public ScriptVector getPatrolPoint(int index)
    {
        NpcState state = this.entity.getState();

        if (index < 0 || index >= state.patrol.size())
        {
            throw new IndexOutOfBoundsException("Invalid patrol point index: " + index);
        }

        BlockPos pos = state.patrol.get(index);

        return new ScriptVector(pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public IScriptTrigger getPatrolTrigger(int index)
    {
        NpcState state = this.entity.getState();

        if (index < 0 || index >= state.patrolTriggers.size())
        {
            throw new IndexOutOfBoundsException("Invalid patrol trigger index: " + index);
        }

        return new ScriptTrigger(state.patrolTriggers.get(index));
    }

    @Override
    public IScriptTrigger getInitializationTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerInitialize);
    }

    @Override
    public void setInitializationTrigger(IScriptTrigger trigger)
    {
        Trigger value = trigger == null ? new Trigger() : trigger.getTrigger();

        this.updateState(state -> state.triggerInitialize = value);
    }

    @Override
    public IScriptTrigger getInteractionTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerInteract);
    }

    @Override
    public void setInteractionTrigger(IScriptTrigger trigger)
    {
        Trigger value = trigger == null ? new Trigger() : trigger.getTrigger();

        this.updateState(state -> state.triggerInteract = value);
    }

    @Override
    public IScriptTrigger getDamagedTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerDamaged);
    }

    @Override
    public void setDamagedTrigger(IScriptTrigger trigger)
    {
        Trigger value = trigger == null ? new Trigger() : trigger.getTrigger();

        this.updateState(state -> state.triggerDamaged = value);
    }

    @Override
    public IScriptTrigger getDeathTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerDied);
    }

    @Override
    public void setDeathTrigger(IScriptTrigger trigger)
    {
        Trigger value = trigger == null ? new Trigger() : trigger.getTrigger();

        this.updateState(state -> state.triggerDied = value);
    }

    @Override
    public IScriptTrigger getTickTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerTick);
    }

    @Override
    public void setTickTrigger(IScriptTrigger trigger)
    {
        Trigger value = trigger == null ? new Trigger() : trigger.getTrigger();

        this.updateState(state -> state.triggerTick = value);
    }

    @Override
    public IScriptTrigger getTargetTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerTarget);
    }

    @Override
    public void setTargetTrigger(IScriptTrigger trigger)
    {
        Trigger value = trigger == null ? new Trigger() : trigger.getTrigger();

        this.updateState(state -> state.triggerTarget = value);
    }

    @Override
    public IScriptTrigger getCollisionTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerEntityCollision);
    }

    @Override
    public void setCollisionTrigger(IScriptTrigger trigger)
    {
        Trigger value = trigger == null ? new Trigger() : trigger.getTrigger();

        this.updateState(state -> state.triggerEntityCollision = value);
    }

    @Override
    public IScriptTrigger getRespawnTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerRespawn);
    }

    @Override
    public void setRespawnTrigger(IScriptTrigger trigger)
    {
        Trigger value = trigger == null ? new Trigger() : trigger.getTrigger();

        this.updateState(state -> state.triggerRespawn = value);
    }
}
