package mchorse.mappet.api.scripts.code.entities;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.npcs.Npc;
import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.api.scripts.code.triggers.ScriptTrigger;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.entities.IScriptNpc;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.npc.PacketNpcStateChange;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

public class ScriptNpc extends ScriptEntity<EntityNpc> implements IScriptNpc
{
    public ScriptNpc(EntityNpc entity)
    {
        super(entity);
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
        this.entity.getState().morph = MorphUtils.copy(morph);
        this.entity.setMorph(this.entity.getState().morph);
        this.entity.sendNpcStateChangePacket();

        return true;
    }

    @Override
    public void setMorphVisibleTo(AbstractMorph morph, IScriptPlayer viewer)
    {
        if (viewer != null)
        {
            Dispatcher.sendTo(this.createMorphVisibilityPacket(morph), viewer.getMinecraftPlayer());
        }
    }

    @Override
    public void setMorphVisibleTo(AbstractMorph morph, List<IScriptPlayer> viewers)
    {
        if (viewers == null || viewers.isEmpty())
        {
            return;
        }

        PacketNpcStateChange packet = this.createMorphVisibilityPacket(morph);

        for (IScriptPlayer viewer : viewers)
        {
            if (viewer != null)
            {
                Dispatcher.sendTo(packet, viewer.getMinecraftPlayer());
            }
        }
    }

    private PacketNpcStateChange createMorphVisibilityPacket(AbstractMorph morph)
    {
        NpcState state = new NpcState();

        state.deserializeNBT(this.entity.getState().serializeNBT());
        state.morph = MorphUtils.copy(morph);

        return new PacketNpcStateChange(this.entity.getId(), state);
    }

    @Override
    public String getNpcState()
    {
        return this.entity.getState().stateName.get();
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

            if (!npc.serializeNBT().getString("StateName").equals("default"))
            {
                this.entity.setStringInData("StateName", stateId);
            }
        }

        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public void canPickUpLoot(boolean canPickUpLoot)
    {
        this.entity.setCanPickUpLoot(canPickUpLoot);
    }

    @Override
    public void follow(String target)
    {
        NpcState state = this.entity.getState();

        state.follow.set(target);

        this.entity.setState(state, false);
    }

    @Override
    public String getFaction()
    {
        return this.entity.getState().faction.get();
    }

    @Override
    public void setCanBeSteered(boolean enabled)
    {
        NpcState state = this.entity.getState();
        state.canBeSteered.set(enabled);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public boolean canBeSteered()
    {
        return this.entity.getState().canBeSteered.get();
    }

    @Override
    public void setSteeringOffset(int index, float x, float y, float z) {
        NpcState state = this.entity.getState();
        if (index >= 0 && index < state.steeringOffset.size()) {
            state.steeringOffset.set(index, BlockPos.ofFloored(x, y, z));
        } else {
            throw new IndexOutOfBoundsException("Invalid index: " + index);
        }
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public void addSteeringOffset(float x, float y, float z) {
        NpcState state = this.entity.getState();
        state.steeringOffset.add(BlockPos.ofFloored(x, y, z));
        this.entity.sendNpcStateChangePacket();
    }


    @Override
    public List<ScriptVector> getSteeringOffsets() {
        NpcState state = this.entity.getState();
        List<ScriptVector> steeringOffsets = new ArrayList<>();
        for (BlockPos pos : state.steeringOffset) {
            steeringOffsets.add(new ScriptVector(pos.getX(), pos.getY(), pos.getZ()));
        }
        return steeringOffsets;
    }

    @Override
    public void setNpcSpeed(float speed)
    {
        NpcState state = this.entity.getState();
        state.speed.set(speed);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public float getNpcSpeed()
    {
        return this.entity.getState().speed.get();
    }

    @Override
    public void setJumpPower(float jumpHeight)
    {
        NpcState state = this.entity.getState();
        state.jumpPower.set(jumpHeight);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public float getJumpPower()
    {
        return this.entity.getState().jumpPower.get();
    }

    @Override
    public void setInvincible(boolean invincible)
    {
        NpcState state = this.entity.getState();
        state.invincible.set(invincible);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public boolean isInvincible()
    {
        return this.entity.getState().invincible.get();
    }

    @Override
    public void setCanSwim(boolean canSwim)
    {
        NpcState state = this.entity.getState();
        state.canSwim.set(canSwim);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public boolean canSwim()
    {
        return this.entity.getState().canSwim.get();
    }

    @Override
    public void setImmovable(boolean immovable)
    {
        NpcState state = this.entity.getState();
        state.immovable.set(immovable);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public boolean isImmovable()
    {
        return this.entity.getState().immovable.get();
    }

    @Override
    public void setShadowSize(float size)
    {
        NpcState state = this.entity.getState();
        state.shadowSize.set(size);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public float getShadowSize()
    {
        return this.entity.getState().shadowSize.get();
    }

    @Override
    public float setXpValue(int xp)
    {
        NpcState state = this.entity.getState();
        state.xp.set(xp);
        this.entity.sendNpcStateChangePacket();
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
        NpcState state = this.entity.getState();
        state.pathDistance.set(sightRadius);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public void setAttackRange(float sightDistance)
    {
        NpcState state = this.entity.getState();
        state.sightDistance.set(sightDistance);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public float getAttackRange()
    {
        return this.entity.getState().sightDistance.get();
    }

    @Override
    public void setKillable(boolean killable)
    {
        NpcState state = this.entity.getState();
        state.killable.set(killable);
        this.entity.sendNpcStateChangePacket();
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
        NpcState state = this.entity.getState();
        state.canGetBurned.set(canGetBurned);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public boolean canFallDamage()
    {
        return this.entity.getState().canFallDamage.get();
    }

    @Override
    public void canFallDamage(boolean canFallDamage)
    {
        NpcState state = this.entity.getState();
        state.canFallDamage.set(canFallDamage);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public float getDamage()
    {
        return this.entity.getState().damage.get();
    }

    @Override
    public void setDamage(float damage)
    {
        NpcState state = this.entity.getState();
        state.damage.set(damage);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public int getDamageDelay()
    {
        return this.entity.getState().damageDelay.get();
    }

    @Override
    public void setDamageDelay(int damageDelay)
    {
        NpcState state = this.entity.getState();
        state.damageDelay.set(damageDelay);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public boolean doesWander()
    {
        return this.entity.getState().wander.get();
    }

    @Override
    public void setWander(boolean wander)
    {
        NpcState state = this.entity.getState();
        state.wander.set(wander);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public boolean doesLookAround()
    {
        return this.entity.getState().lookAround.get();
    }

    @Override
    public void setLookAround(boolean lookAround)
    {
        NpcState state = this.entity.getState();
        state.lookAround.set(lookAround);
        this.entity.sendNpcStateChangePacket();
    }

    @Override
    public boolean doesLookAtPlayer()
    {
        return this.entity.getState().lookAtPlayer.get();
    }

    @Override
    public void setLookAtPlayer(boolean lookAtPlayer)
    {
        NpcState state = this.entity.getState();
        state.lookAtPlayer.set(lookAtPlayer);
        this.entity.sendNpcStateChangePacket();
    }

    /* Triggers */

    @Override
    public void addPatrolPoint(int x, int y, int z)
    {
        NpcState state = this.entity.getState();

        state.patrol.add(new net.minecraft.util.math.BlockPos(x, y, z));
        state.patrolTriggers.add(new mchorse.mappet.api.triggers.Trigger());
        this.entity.setState(state, false);
    }

    @Override
    public void clearPatrolPoints()
    {
        NpcState state = this.entity.getState();

        state.patrol.clear();

        this.entity.setState(state, false);
    }

    @Override
    public void removePatrolPoint(int index)
    {
        NpcState state = this.entity.getState();

        if (index < state.patrol.size())
        {
            state.patrol.remove(index);
            state.patrolTriggers.remove(index);
        }

        this.entity.setState(state, false);
    }

    @Override
    public void removePatrolPoint(int x, int y, int z)
    {
        NpcState state = this.entity.getState();

        for (int index = state.patrol.size() - 1; index >= 0; index--)
        {
            net.minecraft.util.math.BlockPos point = state.patrol.get(index);
            if (point.getX() == x && point.getY() == y && point.getZ() == z)
            {
                state.patrol.remove(index);
                if (index < state.patrolTriggers.size()) state.patrolTriggers.remove(index);
            }
        }

        this.entity.setState(state, false);
    }

    @Override
    public void setPatrolPoint(int index, int x, int y, int z, IScriptTrigger trigger)
    {
        NpcState state = this.entity.getState();

        if (index < 0)
        {
            throw new IndexOutOfBoundsException("Invalid patrol point index: " + index);
        }

        while (state.patrol.size() <= index)
        {
            state.patrol.add(net.minecraft.util.math.BlockPos.ORIGIN);
        }

        while (state.patrolTriggers.size() <= index)
        {
            state.patrolTriggers.add(new Trigger());
        }

        state.patrol.set(index, new net.minecraft.util.math.BlockPos(x, y, z));
        state.patrolTriggers.set(index, trigger == null ? new Trigger() : trigger.getTrigger());
        this.entity.setState(state, false);
    }

    @Override
    public ScriptVector getPatrolPoint(int index)
    {
        NpcState state = this.entity.getState();

        if (index < 0 || index >= state.patrol.size())
        {
            throw new IndexOutOfBoundsException("Invalid patrol point index: " + index);
        }

        net.minecraft.util.math.BlockPos pos = state.patrol.get(index);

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
        NpcState state = this.entity.getState();
        state.triggerInitialize = trigger == null ? new Trigger() : trigger.getTrigger();
        this.entity.setState(state, false);
    }

    @Override
    public IScriptTrigger getInteractionTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerInteract);
    }

    @Override
    public void setInteractionTrigger(IScriptTrigger trigger)
    {
        NpcState state = this.entity.getState();
        state.triggerInteract = trigger == null ? new Trigger() : trigger.getTrigger();
        this.entity.setState(state, false);
    }

    @Override
    public IScriptTrigger getDamagedTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerDamaged);
    }

    @Override
    public void setDamagedTrigger(IScriptTrigger trigger)
    {
        NpcState state = this.entity.getState();
        state.triggerDamaged = trigger == null ? new Trigger() : trigger.getTrigger();
        this.entity.setState(state, false);
    }

    @Override
    public IScriptTrigger getDeathTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerDied);
    }

    @Override
    public void setDeathTrigger(IScriptTrigger trigger)
    {
        NpcState state = this.entity.getState();
        state.triggerDied = trigger == null ? new Trigger() : trigger.getTrigger();
        this.entity.setState(state, false);
    }

    @Override
    public IScriptTrigger getTickTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerTick);
    }

    @Override
    public void setTickTrigger(IScriptTrigger trigger)
    {
        NpcState state = this.entity.getState();
        state.triggerTick = trigger == null ? new Trigger() : trigger.getTrigger();
        this.entity.setState(state, false);
    }

    @Override
    public IScriptTrigger getTargetTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerTarget);
    }

    @Override
    public void setTargetTrigger(IScriptTrigger trigger)
    {
        NpcState state = this.entity.getState();
        state.triggerTarget = trigger == null ? new Trigger() : trigger.getTrigger();
        this.entity.setState(state, false);
    }

    @Override
    public IScriptTrigger getCollisionTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerEntityCollision);
    }

    @Override
    public void setCollisionTrigger(IScriptTrigger trigger)
    {
        NpcState state = this.entity.getState();
        state.triggerEntityCollision = trigger == null ? new Trigger() : trigger.getTrigger();
        this.entity.setState(state, false);
    }

    @Override
    public IScriptTrigger getRespawnTrigger()
    {
        return new ScriptTrigger(this.entity.getState().triggerRespawn);
    }

    @Override
    public void setRespawnTrigger(IScriptTrigger trigger)
    {
        NpcState state = this.entity.getState();
        state.triggerRespawn = trigger == null ? new Trigger() : trigger.getTrigger();
        this.entity.setState(state, false);
    }
}
