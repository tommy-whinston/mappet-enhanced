package mchorse.mappet.api.scripts.code.entities.ai;

import mchorse.mappet.compat.Constants;
import mchorse.mappet.compat.EntityGoals;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Persistent storage for scripted entity patrol routes. The route is stored per
 * entity UUID in the world's persistent state so that it survives chunk unloads
 * and server restarts.
 */
public class PatrolDataStorage extends PersistentState
{
    public static final String PATROL_DATA_KEY = "mappet_patrol_data";

    private Map<UUID, List<PatrolPoint>> patrolDataMap = new HashMap<>();

    public PatrolDataStorage()
    {
    }

    public static PatrolDataStorage getPatrolDataStorage(World world)
    {
        if (!(world instanceof ServerWorld serverWorld))
        {
            throw new IllegalArgumentException("Patrol data is server-side");
        }

        return serverWorld.getPersistentStateManager().getOrCreate(PatrolDataStorage::fromNbt, PatrolDataStorage::new, PATROL_DATA_KEY);
    }

    public static PatrolDataStorage getPatrolDataStorageOrNull(World world)
    {
        return world instanceof ServerWorld ? getPatrolDataStorage(world) : null;
    }

    private static PatrolDataStorage fromNbt(NbtCompound nbt)
    {
        PatrolDataStorage storage = new PatrolDataStorage();
        storage.readFromNBT(nbt);
        return storage;
    }

    public void readFromNBT(NbtCompound nbt)
    {
        this.patrolDataMap.clear();

        NbtList entityList = nbt.getList("patrolDataList", Constants.NBT.TAG_COMPOUND);

        for (int i = 0; i < entityList.size(); i++)
        {
            NbtCompound entityTag = entityList.getCompound(i);
            UUID entityId;

            try
            {
                entityId = UUID.fromString(entityTag.getString("entityId"));
            }
            catch (IllegalArgumentException ignored)
            {
                continue;
            }

            List<PatrolPoint> points = new ArrayList<>();
            NbtList pointList = entityTag.getList("points", Constants.NBT.TAG_COMPOUND);

            for (int j = 0; j < pointList.size(); j++)
            {
                NbtCompound pointTag = pointList.getCompound(j);
                BlockPos pos = new BlockPos(pointTag.getInt("x"), pointTag.getInt("y"), pointTag.getInt("z"));
                double speed = pointTag.getDouble("speed");
                boolean circulate = pointTag.getBoolean("circulate");
                String command = pointTag.getString("command");

                points.add(new PatrolPoint(pos, speed, circulate, command));
            }

            if (!points.isEmpty())
            {
                this.patrolDataMap.put(entityId, points);
            }
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt)
    {
        NbtList entityList = new NbtList();

        for (Map.Entry<UUID, List<PatrolPoint>> entry : this.patrolDataMap.entrySet())
        {
            if (entry.getValue().isEmpty())
            {
                continue;
            }

            NbtCompound entityTag = new NbtCompound();
            NbtList pointList = new NbtList();

            entityTag.putString("entityId", entry.getKey().toString());

            for (PatrolPoint point : entry.getValue())
            {
                NbtCompound pointTag = new NbtCompound();

                pointTag.putInt("x", point.pos.getX());
                pointTag.putInt("y", point.pos.getY());
                pointTag.putInt("z", point.pos.getZ());
                pointTag.putDouble("speed", point.speed);
                pointTag.putBoolean("circulate", point.shouldCirculate);
                pointTag.putString("command", point.command == null ? "" : point.command);
                pointList.add(pointTag);
            }

            entityTag.put("points", pointList);
            entityList.add(entityTag);
        }

        nbt.put("patrolDataList", entityList);

        return nbt;
    }

    public List<PatrolPoint> getPatrolPoints(UUID entityId)
    {
        List<PatrolPoint> points = this.patrolDataMap.get(entityId);

        return points == null ? new ArrayList<>() : new ArrayList<>(points);
    }

    public void setPatrolPoints(UUID entityId, List<PatrolPoint> points)
    {
        if (points == null || points.isEmpty())
        {
            this.patrolDataMap.remove(entityId);
        }
        else
        {
            this.patrolDataMap.put(entityId, new ArrayList<>(points));
        }

        this.markDirty();
    }

    public void clear(UUID entityId)
    {
        this.patrolDataMap.remove(entityId);
        this.markDirty();
    }

    /**
     * Find the scripted patrol goal currently attached to a mob, if any.
     */
    public static EntitiesAIPatrol findPatrolGoal(MobEntity mob)
    {
        for (PrioritizedGoal task : EntityGoals.goals(mob).getGoals())
        {
            if (task.getGoal() instanceof EntitiesAIPatrol)
            {
                return (EntitiesAIPatrol) task.getGoal();
            }
        }

        return null;
    }

    /**
     * Remove every scripted patrol goal from a mob's goal selector.
     */
    public static void removePatrolGoals(MobEntity mob)
    {
        List<Object> toRemove = new ArrayList<>();

        for (PrioritizedGoal task : EntityGoals.goals(mob).getGoals())
        {
            if (task.getGoal() instanceof EntitiesAIPatrol)
            {
                toRemove.add(task.getGoal());
            }
        }

        for (Object goal : toRemove)
        {
            EntityGoals.goals(mob).remove((net.minecraft.entity.ai.goal.Goal) goal);
        }
    }

    /**
     * Build an {@link EntitiesAIPatrol} goal from persisted points.
     */
    public static EntitiesAIPatrol createPatrol(MobEntity mob, List<PatrolPoint> points)
    {
        int size = points.size();
        BlockPos[] positions = new BlockPos[size];
        boolean[] circulate = new boolean[size];
        String[] commands = new String[size];
        double[] speeds = new double[size];

        for (int i = 0; i < size; i++)
        {
            PatrolPoint point = points.get(i);

            positions[i] = point.pos;
            circulate[i] = point.shouldCirculate;
            commands[i] = point.command == null ? "" : point.command;
            speeds[i] = point.speed;
        }

        return new EntitiesAIPatrol(mob, positions, circulate, commands, speeds);
    }

    /**
     * Restore a persisted patrol route for a mob that just joined the world.
     * Meant to be called from the entity join world hook (EventHandler).
     */
    public static void restorePatrol(MobEntity mob)
    {
        if (mob == null || mob.getWorld().isClient || !(mob.getWorld() instanceof ServerWorld))
        {
            return;
        }

        if (findPatrolGoal(mob) != null)
        {
            return;
        }

        PatrolDataStorage storage = getPatrolDataStorage(mob.getWorld());
        List<PatrolPoint> points = storage.getPatrolPoints(mob.getUuid());

        if (points.isEmpty())
        {
            return;
        }

        EntityGoals.goals(mob).add(1, createPatrol(mob, points));
    }

    public static class PatrolPoint
    {
        public final BlockPos pos;
        public final double speed;
        public final boolean shouldCirculate;
        public final String command;

        public PatrolPoint(BlockPos pos, double speed, boolean shouldCirculate, String command)
        {
            this.pos = pos;
            this.speed = speed;
            this.shouldCirculate = shouldCirculate;
            this.command = command == null ? "" : command;
        }
    }
}
