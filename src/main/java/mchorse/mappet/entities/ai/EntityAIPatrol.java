package mchorse.mappet.entities.ai;

import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mclib.utils.MathUtils;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.util.math.BlockPos;

public class EntityAIPatrol extends Goal
{
    private final EntityNpc target;
    private final double speed;
    private int timer;
    private float prevWaterFactor;

    private int index;
    private int direction = 1;

    public EntityAIPatrol(EntityNpc target, double speed)
    {
        this.target = target;
        this.speed = speed;

        this.setControls(java.util.EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
    }

    @Override
    public boolean canStart()
    {
        LivingEntity target = this.target.getTarget();

        return target == null && !this.target.getState().patrol.isEmpty();
    }

    @Override
    public boolean shouldContinue()
    {
        LivingEntity target = this.target.getTarget();

        return target == null && !this.target.getState().patrol.isEmpty();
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
        NpcState state = this.target.getState();

        if (this.index < 0 || this.index >= state.patrol.size())
        {
            return;
        }

        BlockPos pos = state.patrol.get(this.index);

        if (this.target.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) < 2)
        {
            int next = this.index + this.direction;

            if (this.index >= 0 && this.index < state.patrolTriggers.size())
            {
                Trigger triggerPatrol = state.patrolTriggers.get(this.index);
                DataContext context = new DataContext(this.target)
                        .set("last", this.index == state.patrol.size() - 1 ? 1 : 0)
                        .set("index", this.index)
                        .set("count", state.patrol.size());

                triggerPatrol.trigger(context);
            }

            if (state.patrolCirculate.get())
            {
                this.index = MathUtils.cycler(this.index + this.direction, 0, state.patrol.size() - 1);
            }
            else
            {
                if (next < 0 || next >= this.target.getState().patrol.size())
                {
                    this.direction *= -1;
                }

                this.index += this.direction;
            }

            this.timer = 0;
        }

        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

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
