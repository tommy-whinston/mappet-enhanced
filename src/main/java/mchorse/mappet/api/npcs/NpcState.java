package mchorse.mappet.api.npcs;

import com.google.common.base.CaseFormat;
import io.netty.buffer.ByteBuf;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.utils.NBTUtils;
import mchorse.mappet.utils.NpcStateUtils;
import mchorse.mclib.config.values.GenericBaseValue;
import mchorse.mclib.config.values.GenericValue;
import mchorse.mclib.config.values.Value;
import mchorse.mclib.config.values.ValueBoolean;
import mchorse.mclib.config.values.ValueDouble;
import mchorse.mclib.config.values.ValueFloat;
import mchorse.mclib.config.values.ValueInt;
import mchorse.mclib.config.values.ValueString;
import mchorse.mclib.utils.ValueSerializer;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import mchorse.mappet.compat.Constants;
import mchorse.mappet.compat.INBTSerializable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NpcState implements INBTSerializable<NbtCompound>
{

    /* Meta */
    public ValueString stateName = new ValueString("StateName", "");

    public ValueString id = new ValueString("Id", "");

    public States states = new States();

    /**
     * Unique
     */
    public ValueBoolean unique = new ValueBoolean("Unique");

    /**
     * Path distance
     */
    public ValueFloat pathDistance = new ValueFloat("PathDistance", 32);

    /* Health */

    /**
     * Max health an NPC can have
     */
    public ValueFloat maxHealth = new ValueFloat("MaxHealth", 20);

    /**
     * The initial health
     */
    public ValueFloat health = new ValueFloat("Health", 20);

    /**
     * Regeneration delay (in ticks)
     */
    public ValueInt regenDelay = new ValueInt("RegenDelay", 80);

    /**
     * How frequently will an NPC regenerate one heart (in ticks)
     */
    public ValueInt regenFrequency = new ValueInt("RegenFrequency", 20);

    /* Damage */

    /**
     * What is this NPC's melee damage
     */
    public ValueFloat damage = new ValueFloat("Damage", 2F);

    /**
     * NPC attack delay
     */
    public ValueInt damageDelay = new ValueInt("DamageDelay", 10);

    /**
     * Whether this NPC can use ranged weapons
     */
    public ValueBoolean canRanged = new ValueBoolean("CanRanged");

    /**
     * Whether this NPC is resistible to fall damage
     */
    public ValueBoolean canFallDamage = new ValueBoolean("CanFallDamage", true);

    /**
     * Whether this NPC is resistible to fire damage
     */
    public ValueBoolean canGetBurned = new ValueBoolean("CanGetBurned", true);

    /**
     * Whether this NPC can be damaged
     */
    public ValueBoolean invincible = new ValueBoolean("Invincible");

    /**
     * If false, then NPCs can be killed only by a command.
     * Regardless of the state, killable allows to make this NPC damaged
     * until 0 health.
     */
    public ValueBoolean killable = new ValueBoolean("Killable", true);

    /* Movement */

    /**
     * What is NPC's movement speed
     */
    public ValueFloat speed = new ValueFloat("Speed", 3F);

    /**
     * NPC's jumping power when it's steered
     */
    public ValueFloat jumpPower = new ValueFloat("JumpPower", 0.6F);

    /**
     * Can NPC move around in the water
     */
    public ValueBoolean canSwim = new ValueBoolean("CanSwim",true);

    /**
     * Can NPC be pushed by players moving through an NPC
     */
    public ValueBoolean immovable = new ValueBoolean("Immovable");

    /**
     * Whether post options
     */
    public ValueBoolean hasPost = new ValueBoolean("HasPost");

    /**
     * Block position where the NPC must stay on the post
     */
    public BlockPos postPosition;

    /**
     * What distance away from the post will NPC will return into the
     * radius. This could be used if wandering option wandered NPC out of
     * the radius
     */
    public ValueFloat postRadius = new ValueFloat("PostRadius", 1F);

    /**
     * After what distance from the post or patrol point the NPC will
     * stop chasing and come back
     */
    public ValueFloat fallback = new ValueFloat("Fallback", 15F);

    /**
     * Whether patrol points should circulate rather than ping-pong
     */
    public ValueBoolean patrolCirculate = new ValueBoolean("PatrolCirculate");

    /**
     * List of position through which an NPC must patrol through
     */
    public List<BlockPos> patrol = new ArrayList<BlockPos>();

    /**
     * List of triggers on each patrol point
     */
    public List<Trigger> patrolTriggers = new ArrayList<Trigger>();

    /**
     * List of NPC's x-offset when steered
     */
    public List<BlockPos> steeringOffset = new ArrayList<BlockPos>();

    /**
     * The UUID of the player that must be followed
     */
    public ValueString follow = new ValueString("Follow", "");

    /* General */

    /**
     * To which faction does this NPC belongs to
     */
    public ValueString faction = new ValueString("Faction", "");

    /**
     * How does the NPC looks like
     */
    public AbstractMorph morph;

    /**
     * Sight distance, is how far away can an NPC find a target to attack
     */
    public ValueFloat sightDistance = new ValueFloat("SightDistance", 25F);

    /**
     * Sight radius determines the angle of how narrow does the NPC has to look
     * in the direction of potential targets
     */
    public ValueFloat sightRadius = new ValueFloat("SightRadius", 120F);

    /**
     * What kind of items will the NPC is going to drop
     */
    public List<NpcDrop> drops = new ArrayList<NpcDrop>();

    /**
     * How much XP drops an NPC after getting killed
     */
    public ValueInt xp = new ValueInt("Xp", 0);

    /**
     * NPC shadow size
     */
    public ValueFloat shadowSize = new ValueFloat("ShadowSize", 0.6F);;

    /* Behavior */

    /**
     * Whether NPC looks at a player when it
     */
    public ValueBoolean lookAtPlayer = new ValueBoolean("LookAtPlayer");

    /**
     * Whether NPC pointlessly looks around in its idle state
     */
    public ValueBoolean lookAround = new ValueBoolean("LookAround");

    /**
     * NPCs can go around in different direction, this property
     * sets its maximum distance it can wander off at a time
     */
    public ValueBoolean wander = new ValueBoolean("Wander");

    /**
     * Whether NPC should always wander
     */
    public ValueBoolean alwaysWander = new ValueBoolean("AlwaysWander");

    /**
     * Whether the NPC should be able to fly. (experimental)
     */
    public ValueBoolean canFly = new ValueBoolean("CanFly");

    /**
     * Flight max height
     */
    public ValueDouble flightMaxHeight = new ValueDouble("FlightMaxHeight", 6.0D);

    /**
     * Flight min height
     */
    public ValueDouble flightMinHeight = new ValueDouble("FlightMinHeight", 4.0D);;

    /**
     * The health threshold until NPC starts to run away
     */
    public ValueFloat flee = new ValueFloat("Flee", 4F);

    /**
     * NPC will pick up items if this option is enabled and Gamerule canPickupItems is true
     */
    public ValueBoolean canPickUpLoot = new ValueBoolean("CanPickUpLoot");

    /**
     * Whether NPC has gravity or not
     */
    public ValueBoolean hasNoGravity = new ValueBoolean("HasNoGravity", false);

    /**
     * Whether NPC can be steered by a player
     */
    public ValueBoolean canBeSteered = new ValueBoolean("CanBeSteered", false);

    /* Triggers */

    public Trigger triggerDied = new Trigger();
    public Trigger triggerDamaged = new Trigger();
    public Trigger triggerInteract = new Trigger();
    public Trigger triggerTick = new Trigger();
    public Trigger triggerTarget = new Trigger();
    public Trigger triggerInitialize = new Trigger();
    public Trigger triggerRespawn = new Trigger();
    public Trigger triggerEntityCollision = new Trigger();

    /* Respawn */

    /**
     * Is NPC respawns with provided delay
     */
    public ValueBoolean respawn = new ValueBoolean("Respawn");

    /**
     * Delay to respawn
     */
    public ValueInt respawnDelay = new ValueInt("RespawnDelay");

    /**
     * Whether NPC respawns at the specified coordinates
     */
    public ValueBoolean respawnOnCoordinates = new ValueBoolean("RespawnOnCoordinates");

    /**
     * X coordinate to respawn
     */
    public ValueDouble respawnPosX = new ValueDouble("RespawnPosX");

    /**
     * Y coordinate to respawn
     */
    public ValueDouble respawnPosY = new ValueDouble("RespawnPosY");

    /**
     * Z coordinate to respawn
     */
    public ValueDouble respawnPosZ = new ValueDouble("RespawnPosZ");

    /**
     * Whether NPC respawns with same UUID
     */
    public ValueBoolean respawnSaveUUID = new ValueBoolean("RespawnSaveUUID");

    public ValueSerializer serializer;
    public Map<String, GenericValue> serealizableValues = new HashMap<>();
    public NpcState()
    {
        this.serializer = new ValueSerializer();

        /* Meta */
        this.registerValue(stateName);
        this.registerValue(id);
        this.registerValue(unique);
        this.registerValue(pathDistance);

        /* Health */
        this.registerValue(maxHealth);
        this.registerValue(health);
        this.registerValue(regenDelay);
        this.registerValue(regenFrequency);

        /* Damage */
        this.registerValue(damage);
        this.registerValue(damageDelay);
        this.registerValue(canRanged);
        this.registerValue(canFallDamage);
        this.registerValue(canGetBurned);
        this.registerValue(invincible);
        this.registerValue(killable);

        /* Movement */
        this.registerValue(speed);
        this.registerValue(jumpPower);
        this.registerValue(canSwim);
        this.registerValue(immovable);
        this.registerValue(hasPost);
        this.registerValue(postRadius);
        this.registerValue(fallback);
        this.registerValue(patrolCirculate);
        this.registerValue(follow);

        /* General */
        this.registerValue(faction);
        this.registerValue(sightDistance);
        this.registerValue(sightRadius);
        this.registerValue(xp);
        this.registerValue(shadowSize);

        /* Behavior */
        this.registerValue(lookAtPlayer);
        this.registerValue(lookAround);
        this.registerValue(wander);
        this.registerValue(alwaysWander);
        this.registerValue(canFly);
        this.registerValue(flightMaxHeight);
        this.registerValue(flightMinHeight);
        this.registerValue(flee);
        this.registerValue(canPickUpLoot);
        this.registerValue(hasNoGravity);
        this.registerValue(canBeSteered);

        /* Respawn */
        this.registerValue(respawn);
        this.registerValue(respawnDelay);
        this.registerValue(respawnOnCoordinates);
        this.registerValue(respawnPosX);
        this.registerValue(respawnPosY);
        this.registerValue(respawnPosZ);
        this.registerValue(respawnSaveUUID);

        /* Complex fields are bridged into ValueSerializer without changing
         * their public types, so existing addons and GUI code keep working. */
        this.registerBridge(new NpcValue<States>("States",
            () -> this.states,
            (value) -> this.states = value,
            (value) -> value.serializeNBT(),
            (tag) ->
            {
                if (tag instanceof NbtCompound)
                {
                    this.states.deserializeNBT((NbtCompound) tag);
                }
                else
                {
                    this.states.deserializeNBT(new NbtCompound());
                }

                return this.states;
            }));
        this.registerBridge(new NpcValue<BlockPos>("Post",
            () -> this.postPosition,
            (value) -> this.postPosition = value,
            (value) -> value == null ? new NbtList() : NBTUtils.blockPosTo(value),
            (tag) -> tag instanceof NbtList ? NBTUtils.blockPosFrom(tag) : this.postPosition));
        this.registerBridge(new NpcValue<List<BlockPos>>("Patrol",
            () -> this.patrol,
            (value) -> this.patrol = value,
            (value) ->
            {
                NbtList points = new NbtList();

                for (BlockPos pos : value)
                {
                    points.add(NBTUtils.blockPosTo(pos));
                }

                return points;
            },
            (tag) ->
            {
                if (tag instanceof NbtList)
                {
                    NbtList points = (NbtList) tag;

                    this.patrol.clear();

                    for (int i = 0; i < points.size(); i++)
                    {
                        BlockPos pos = NBTUtils.blockPosFrom(points.get(i));

                        if (pos != null)
                        {
                            this.patrol.add(pos);
                        }
                    }
                }

                return this.patrol;
            }));
        this.registerBridge(new NpcValue<List<Trigger>>("PatrolTriggers",
            () -> this.patrolTriggers,
            (value) -> this.patrolTriggers = value,
            (value) ->
            {
                NbtList triggers = new NbtList();

                for (Trigger trigger : value)
                {
                    triggers.add(trigger.serializeNBT());
                }

                return triggers;
            },
            (tag) ->
            {
                if (tag instanceof NbtList)
                {
                    NbtList triggers = (NbtList) tag;

                    this.patrolTriggers.clear();

                    for (int i = 0; i < triggers.size(); i++)
                    {
                        Trigger trigger = new Trigger();

                        trigger.deserializeNBT(triggers.getCompound(i));
                        this.patrolTriggers.add(trigger);
                    }
                }

                return this.patrolTriggers;
            }));
        this.registerBridge(new NpcValue<List<BlockPos>>("SteeringOffsets",
            () -> this.steeringOffset,
            (value) -> this.steeringOffset = value,
            (value) ->
            {
                NbtList offsets = new NbtList();

                for (BlockPos pos : value)
                {
                    offsets.add(NBTUtils.blockPosTo(pos));
                }

                return offsets;
            },
            (tag) ->
            {
                if (tag instanceof NbtList)
                {
                    NbtList offsets = (NbtList) tag;

                    this.steeringOffset.clear();

                    for (int i = 0; i < offsets.size(); i++)
                    {
                        BlockPos pos = NBTUtils.blockPosFrom(offsets.get(i));

                        if (pos != null)
                        {
                            this.steeringOffset.add(pos);
                        }
                    }
                }

                return this.steeringOffset;
            }));
        this.registerBridge(new NpcValue<AbstractMorph>("Morph",
            () -> this.morph,
            (value) -> this.morph = value,
            (value) -> value == null ? new NbtCompound() : value.toNBT(),
            (tag) -> tag instanceof NbtCompound ? MorphManager.INSTANCE.morphFromNBT((NbtCompound) tag) : this.morph));
        this.registerBridge(new NpcValue<List<NpcDrop>>("Drops",
            () -> this.drops,
            (value) -> this.drops = value,
            (value) ->
            {
                NbtList drops = new NbtList();

                for (NpcDrop drop : value)
                {
                    drops.add(drop.serializeNBT());
                }

                return drops;
            },
            (tag) ->
            {
                this.drops.clear();

                if (tag instanceof NbtList)
                {
                    NbtList drops = (NbtList) tag;

                    for (int i = 0; i < drops.size(); i++)
                    {
                        NpcDrop drop = new NpcDrop();

                        drop.deserializeNBT(drops.getCompound(i));

                        if (drop.chance <= 0 || drop.stack.isEmpty())
                        {
                            continue;
                        }

                        this.drops.add(drop);
                    }
                }

                return this.drops;
            }));
    }

    private void registerValue(GenericValue value)
    {
        this.serializer.registerNBTValue(value.id, value, true);
        this.serealizableValues.put(value.id, value);
    }

    private void registerBridge(GenericBaseValue<?> value)
    {
        this.serializer.registerNBTValue(value.id, value, true);
    }

    private String processPropertyName(String property)
    {
        return CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.UPPER_CAMEL, property);
    }

    /**
     * Edits a single property. Simple values go through the value API; complex
     * fields keep their legacy parsing.
     */
    public boolean edit(String property, String value)
    {
        Value parameter = this.serealizableValues.get(this.processPropertyName(property));
        if (parameter == null)
        {
            if (property.equals("post"))
            {
                String[] splits = value.split(" ");

                if (splits.length >= 3)
                {
                    int x = Integer.parseInt(splits[0]);
                    int y = Integer.parseInt(splits[1]);
                    int z = Integer.parseInt(splits[2]);

                    this.postPosition = new BlockPos(x, y, z);
                }
                else
                {
                    return false;
                }
            }
            else if (property.equals("morph"))
            {
                try
                {
                    this.morph = MorphManager.INSTANCE.morphFromNBT(StringNbtReader.parse(value));
                }
                catch (Exception e)
                {
                    return false;
                }
            }
            else
            {
                return false;
            }
        }
        else if (parameter instanceof ValueString)
        {
            ((ValueString) parameter).set(value);
        }
        else if (parameter instanceof ValueBoolean)
        {
            ((ValueBoolean) parameter).set(Boolean.parseBoolean(value));
        }
        else if (parameter instanceof ValueInt)
        {
            ((ValueInt) parameter).set(Integer.parseInt(value));
        }
        else if (parameter instanceof ValueFloat)
        {
            ((ValueFloat) parameter).set(Float.parseFloat(value));
        }
        else if (parameter instanceof ValueDouble)
        {
            ((ValueDouble) parameter).set(Double.parseDouble(value));
        }

        return true;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        return this.partialSerializeNBT(null);
    }

    public NbtCompound partialSerializeNBT(List<String> options)
    {
        boolean all = options == null;

        NbtCompound tag = new NbtCompound();

        if (!all && options.isEmpty())
        {
            return tag;
        }

        this.serializer.toNBT(tag);

        if (!all)
        {
            if (!options.contains("states"))
            {
                tag.remove("States");
            }
            if (!options.contains("steering_offset"))
            {
                tag.remove("SteeringOffsets");
            }
            if (!options.contains("post"))
            {
                tag.remove("Post");
            }
            if (!options.contains("patrol"))
            {
                tag.remove("Patrol");
                tag.remove("PatrolTriggers");
            }
            if (!options.contains("morph"))
            {
                tag.remove("Morph");
            }
            if (!options.contains("drops"))
            {
                tag.remove("Drops");
            }
        }

        /* Triggers */
        if (all || options.contains("trigger_died"))
        {
            tag.put("TriggerDied", this.triggerDied.serializeNBT());
        }
        if (all || options.contains("trigger_damaged"))
        {
            tag.put("TriggerDamaged", this.triggerDamaged.serializeNBT());
        }
        if (all || options.contains("trigger_interact"))
        {
            tag.put("TriggerInteract", this.triggerInteract.serializeNBT());
        }
        if (all || options.contains("trigger_tick"))
        {
            tag.put("TriggerTick", this.triggerTick.serializeNBT());
        }
        if (all || options.contains("trigger_target"))
        {
            tag.put("TriggerTarget", this.triggerTarget.serializeNBT());
        }
        if (all || options.contains("trigger_initialize"))
        {
            tag.put("TriggerInitialize", this.triggerInitialize.serializeNBT());
        }
        if (all || options.contains("trigger_respawn"))
        {
            tag.put("TriggerRespawn", this.triggerRespawn.serializeNBT());
        }
        if (all || options.contains("trigger_entity_collision"))
        {
            tag.put("TriggerEntityCollision", this.triggerEntityCollision.serializeNBT());
        }

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.serializer.fromNBT(tag);

        /* Old saves may contain Patrol without PatrolTriggers. */
        if (tag.contains("Patrol", Constants.NBT.TAG_LIST) && !tag.contains("PatrolTriggers", Constants.NBT.TAG_LIST))
        {
            this.patrolTriggers.clear();
        }

        /* Triggers */
        if (tag.contains("TriggerDied"))
        {
            this.triggerDied.deserializeNBT(tag.getCompound("TriggerDied"));
        }
        if (tag.contains("TriggerDamaged"))
        {
            this.triggerDamaged.deserializeNBT(tag.getCompound("TriggerDamaged"));
        }
        if (tag.contains("TriggerInteract"))
        {
            this.triggerInteract.deserializeNBT(tag.getCompound("TriggerInteract"));
        }
        if (tag.contains("TriggerTick"))
        {
            this.triggerTick.deserializeNBT(tag.getCompound("TriggerTick"));
        }
        if (tag.contains("TriggerTarget"))
        {
            this.triggerTarget.deserializeNBT(tag.getCompound("TriggerTarget"));
        }
        if (tag.contains("TriggerInitialize"))
        {
            this.triggerInitialize.deserializeNBT(tag.getCompound("TriggerInitialize"));
        }
        if (tag.contains("TriggerRespawn"))
        {
            this.triggerRespawn.deserializeNBT(tag.getCompound("TriggerRespawn"));
        }
        if (tag.contains("TriggerEntityCollision"))
        {
            this.triggerEntityCollision.deserializeNBT(tag.getCompound("TriggerEntityCollision"));
        }
    }

    public void writeToBuf(ByteBuf buf)
    {
        // these should not be needed, only last line should be needed, but idk why they are still needed
        // I mean, when they're here everything works perfectly,
        // when not, the other things work fine but not these (if you left the world and rejoined,
        // you have to open the npc gui and close it for these to work)
        buf.writeFloat(shadowSize.get());
        buf.writeFloat(jumpPower.get());
        /*
        buf.writeInt(steeringOffset.size());
        for (BlockPos pos : steeringOffset) {
            buf.writeInt(pos.getX());
            buf.writeInt(pos.getY());
            buf.writeInt(pos.getZ());
        }
         */

        NpcStateUtils.stateToBuf(buf, this);
    }

    public void readFromBuf(ByteBuf buf)
    {
        // same comment as writeToBuf above
        shadowSize.set(buf.readFloat());
        jumpPower.set(buf.readFloat());
        /*
        int size = buf.readInt();
        steeringOffset.clear();
        for (int i = 0; i < size; i++) {
            int x = buf.readInt();
            int y = buf.readInt();
            int z = buf.readInt();
            steeringOffset.add(new BlockPos(x, y, z));
        }
         */

        NpcStateUtils.stateFromBuf(buf);
    }
}