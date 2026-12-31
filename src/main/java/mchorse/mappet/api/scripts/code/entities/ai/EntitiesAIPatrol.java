package mchorse.mappet.api.scripts.code.entities.ai;

import mchorse.mclib.utils.MathUtils;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.util.math.BlockPos;
import org.apache.commons.lang3.ArrayUtils;

import java.util.Arrays;

public class EntitiesAIPatrol extends Goal
{
    private final MobEntity target;

    private final double speed;

    private int timer;

    private float prevWaterFactor;

    private int index;

    private int direction = 1;

    private BlockPos[] patrolPoints;

    private boolean[] shouldCirculate;

    private String[] executeCommandOnArrival;

    private double[] speeds;

    public EntitiesAIPatrol(MobEntity target, double speed, BlockPos[] patrolPoints, boolean[] shouldCirculate, String[] executeCommandOnArrival)
    {
        this(target, patrolPoints, shouldCirculate, executeCommandOnArrival, fillSpeeds(patrolPoints, speed));
    }

    public EntitiesAIPatrol(MobEntity target, BlockPos[] patrolPoints, boolean[] shouldCirculate, String[] executeCommandOnArrival, double[] speeds)
    {
        this.target = target;
        this.patrolPoints = patrolPoints == null ? new BlockPos[0] : patrolPoints;
        this.shouldCirculate = shouldCirculate == null ? new boolean[this.patrolPoints.length] : shouldCirculate;
        this.executeCommandOnArrival = executeCommandOnArrival == null ? new String[this.patrolPoints.length] : executeCommandOnArrival;
        this.speeds = normalizeSpeeds(patrolPoints, speeds, 1.0D);
        this.speed = this.speeds.length > 0 ? this.speeds[0] : 1.0D;

        this.setControls(java.util.EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
    }

    private static double[] fillSpeeds(BlockPos[] patrolPoints, double speed)
    {
        if (patrolPoints == null)
        {
            return new double[0];
        }

        double[] result = new double[patrolPoints.length];
        Arrays.fill(result, speed);

        return result;
    }

    private static double[] normalizeSpeeds(BlockPos[] patrolPoints, double[] speeds, double fallback)
    {
        int length = patrolPoints == null ? 0 : patrolPoints.length;

        if (speeds == null)
        {
            double[] result = new double[length];
            Arrays.fill(result, fallback);
            return result;
        }

        if (speeds.length < length)
        {
            return Arrays.copyOf(speeds, length);
        }

        return speeds;
    }

    @Override
    public boolean canStart()
    {
        LivingEntity target = this.target.getTarget();

        return target == null && patrolPoints.length > 0;
    }

    @Override
    public boolean shouldContinue()
    {
        LivingEntity target = this.target.getTarget();

        return target == null && patrolPoints.length > 0;
    }

    @Override
    public void start()
    {
        this.timer = 0;
        this.prevWaterFactor = this.target.getPathfindingPenalty(PathNodeType.WATER);

        this.target.setPathfindingPenalty(PathNodeType.WATER, 0);
    }

    @Override
    public void stop()
    {
        this.target.getNavigation().stop();

        this.target.setPathfindingPenalty(PathNodeType.WATER, this.prevWaterFactor);
        this.target.setPitch(0);
    }

    @Override
    public void tick()
    {
        if (this.index < 0 || this.index >= patrolPoints.length)
        {
            return;
        }

        BlockPos pos = patrolPoints[this.index];

        if (this.target.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) < 2)
        {
            int arrived = this.index;
            int length = patrolPoints.length;
            int next = arrived + this.direction;

            if (length == 1)
            {
                this.index = 0;
            }
            else if (shouldCirculate[arrived])
            {
                this.index = MathUtils.cycler(arrived + this.direction, 0, length - 1);
            }
            else
            {
                if (next < 0 || next >= length)
                {
                    this.direction *= -1;
                }

                this.index += this.direction;
            }

            // Execute command on arrival if specified
            if (executeCommandOnArrival[arrived] != null && !executeCommandOnArrival[arrived].isEmpty())
            {
                this.target.getServer().getCommandManager().executeWithPrefix(this.target.getCommandSource(), executeCommandOnArrival[arrived]);
            }
            this.timer = 0;

            pos = patrolPoints[this.index];
        }

        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        this.target.getLookControl().lookAt(x, y + this.target.getHeight(), z, 10, this.target.getMaxLookPitchChange());

        if (--this.timer <= 0)
        {
            this.timer = 10;

            Path path = this.target.getNavigation().findPathTo(x, y, z, 0);

            if (path != null)
            {
                double currentSpeed = this.speeds.length > this.index ? this.speeds[this.index] : this.speed;
                this.target.getNavigation().startMovingAlong(path, currentSpeed);
            }
        }
    }

    public BlockPos[] getPatrolPoints()
    {
        return this.patrolPoints;
    }

    public boolean[] getShouldCirculate()
    {
        return this.shouldCirculate;
    }

    public String[] getExecuteCommandOnArrival()
    {
        return this.executeCommandOnArrival;
    }

    public double[] getSpeeds()
    {
        return this.speeds;
    }

    public void addPatrolPoint(BlockPos point, boolean shouldCirculate, String executeCommandOnArrival)
    {
        double defaultSpeed = this.speeds.length > 0 ? this.speeds[this.speeds.length - 1] : this.speed;

        this.addPatrolPoint(point, defaultSpeed, shouldCirculate, executeCommandOnArrival);
    }

    public void addPatrolPoint(BlockPos point, double speed, boolean shouldCirculate, String executeCommandOnArrival)
    {
        this.patrolPoints = ArrayUtils.add(this.patrolPoints, point);
        this.shouldCirculate = ArrayUtils.add(this.shouldCirculate, shouldCirculate);
        this.executeCommandOnArrival = ArrayUtils.add(this.executeCommandOnArrival, executeCommandOnArrival);

        double[] newSpeeds = Arrays.copyOf(this.speeds, this.speeds.length + 1);
        newSpeeds[newSpeeds.length - 1] = speed;
        this.speeds = newSpeeds;
    }

    public boolean removePatrolPoint(int index)
    {
        if (index < 0 || index >= this.patrolPoints.length)
        {
            return false;
        }

        this.patrolPoints = ArrayUtils.remove(this.patrolPoints, index);
        this.shouldCirculate = ArrayUtils.remove(this.shouldCirculate, index);
        this.executeCommandOnArrival = ArrayUtils.remove(this.executeCommandOnArrival, index);
        this.speeds = ArrayUtils.remove(this.speeds, index);
        this.index = 0;
        this.direction = 1;
        this.timer = 0;

        return true;
    }
}
