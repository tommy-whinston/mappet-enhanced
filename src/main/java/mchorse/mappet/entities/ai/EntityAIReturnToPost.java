package mchorse.mappet.entities.ai;

import mchorse.mappet.entities.EntityNpc;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.util.math.BlockPos;

public class EntityAIReturnToPost extends Goal
{
    private final EntityNpc target;
    private BlockPos post;
    private final double speed;
    private int timer;
    private float min;
    private float prevWaterFactor;

    public EntityAIReturnToPost(EntityNpc target, BlockPos post, double followSpeedIn, float minDistIn)
    {
        this.target = target;
        this.post = post;
        this.speed = followSpeedIn;
        this.min = minDistIn;

        this.setControls(java.util.EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
    }

    @Override
    public boolean canStart()
    {
        if (this.target.getTarget() != null)
        {
            return false;
        }

        return this.target.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(this.post)) > this.min * this.min;
    }

    @Override
    public boolean shouldContinue()
    {
        if (this.target.getTarget() != null)
        {
            return false;
        }

        return !this.target.getNavigation().isIdle() && this.target.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(this.post)) > this.min * this.min;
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
        int x = this.post.getX();
        int y = this.post.getY();
        int z = this.post.getZ();

        this.target.getLookControl().lookAt(x, y + this.target.getHeight(), z, 10, this.target.getMaxLookPitchChange());

        if (this.timer > 0)
        {
            this.timer--;

            return;
        }

        EntityNavigation navigator = this.target.getNavigation();
        Path path = navigator.findPathTo(x, y, z, 0);

        navigator.startMovingAlong(path, this.speed);
        this.timer = 10;
    }
}
