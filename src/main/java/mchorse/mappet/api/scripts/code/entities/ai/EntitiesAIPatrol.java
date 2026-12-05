package mchorse.mappet.api.scripts.code.entities.ai;

import mchorse.mclib.utils.MathUtils;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.util.math.BlockPos;
import org.apache.commons.lang3.ArrayUtils;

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

    public EntitiesAIPatrol(MobEntity target, double speed, BlockPos[] patrolPoints, boolean[] shouldCirculate, String[] executeCommandOnArrival)
    {
        this.target = target;
        this.speed = speed;
        this.patrolPoints = patrolPoints;
        this.shouldCirculate = shouldCirculate;
        this.executeCommandOnArrival = executeCommandOnArrival;

        this.setControls(java.util.EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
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
            int next = this.index + this.direction;

            if (shouldCirculate[index])
            {
                this.index = MathUtils.cycler(this.index + this.direction, 0, patrolPoints.length - 1);
            }
            else
            {
                if (next < 0 || next >= patrolPoints.length)
                {
                    this.direction *= -1;
                }

                this.index += this.direction;
            }

            // Execute command on arrival if specified
            if (executeCommandOnArrival[index] != null)
            {
                this.target.getServer().getCommandManager().executeWithPrefix(this.target.getCommandSource(), executeCommandOnArrival[index]);
            }
            this.timer = 0;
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
                this.target.getNavigation().startMovingAlong(path, this.speed);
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

    public void addPatrolPoint(BlockPos point, boolean shouldCirculate, String executeCommandOnArrival)
    {
        this.patrolPoints = ArrayUtils.add(this.patrolPoints, point);
        this.shouldCirculate = ArrayUtils.add(this.shouldCirculate, shouldCirculate);
        this.executeCommandOnArrival = ArrayUtils.add(this.executeCommandOnArrival, executeCommandOnArrival);
    }
}
