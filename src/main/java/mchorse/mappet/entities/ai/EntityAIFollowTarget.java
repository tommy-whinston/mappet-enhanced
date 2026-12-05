package mchorse.mappet.entities.ai;

import mchorse.mappet.entities.EntityNpc;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EntityAIFollowTarget extends Goal
{
    private static final double TELEPORT_DISTANCE = 144;

    private final EntityNpc target;
    private LivingEntity follow;
    private final double speed;
    private int timer;
    private float max;
    private float min;
    private float prevWaterFactor;

    public EntityAIFollowTarget(EntityNpc target, double speed, float min, float max)
    {
        this.target = target;
        this.speed = speed;
        this.min = min;
        this.max = max;

        this.setControls(java.util.EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
    }

    @Override
    public boolean canStart()
    {
        LivingEntity target = this.target.getFollowTarget();

        if (target == null)
        {
            return false;
        }
        else if (target instanceof PlayerEntity && ((PlayerEntity) target).isSpectator())
        {
            return false;
        }
        else if (this.target.squaredDistanceTo(target) < this.min * this.min)
        {
            return false;
        }

        this.follow = target;

        return true;
    }

    @Override
    public boolean shouldContinue()
    {
        return !this.target.getNavigation().isIdle() && this.target.squaredDistanceTo(this.follow) > this.min * this.min;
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
        this.follow = null;
        this.target.getNavigation().stop();

        this.target.setPathfindingPenalty(PathNodeType.WATER, this.prevWaterFactor);
    }

    @Override
    public void tick()
    {
        this.target.getLookControl().lookAt(this.follow, 10, this.target.getMaxLookPitchChange());

        if (this.timer > 0)
        {
            this.timer--;

            return;
        }

        this.timer = 10;

        if ((!this.target.getNavigation().startMovingTo(this.follow, this.speed) &&
                !this.target.isLeashed() &&
                !this.target.hasVehicle()) ||
                this.target.squaredDistanceTo(this.follow) >= TELEPORT_DISTANCE
        )
        {
            int x = MathHelper.floor(this.follow.getX()) - 2;
            int z = MathHelper.floor(this.follow.getZ()) - 2;
            int y = MathHelper.floor(this.follow.getBoundingBox().minY);

            for (int bx = 0; bx <= 4; ++bx)
            {
                for (int bz = 0; bz <= 4; ++bz)
                {
                    if ((bx < 1 || bz < 1 || bx > 3 || bz > 3) && this.canTeleport(x, z, y, bx, bz))
                    {
                        this.target.refreshPositionAndAngles((double) ((float) (x + bx) + 0.5F), (double) y, (double) ((float) (z + bz) + 0.5F), this.target.getYaw(), this.target.getPitch());
                        this.target.getNavigation().stop();

                        return;
                    }
                }
            }
        }
    }

    private boolean canTeleport(int x, int z, int y, int offsetX, int offsetY)
    {
        World world = this.target.getWorld();
        BlockPos pos = new BlockPos(x + offsetX, y - 1, z + offsetY);
        BlockState state = world.getBlockState(pos);

        return state.isSideSolidFullSquare(world, pos, Direction.UP) && world.isAir(pos.up()) && world.isAir(pos.up(2));
    }
}
