package mchorse.mappet.entities.ai.fly;

import mchorse.mappet.entities.EntityNpc;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.Random;

public class EntityAINpcFly extends Goal {
    private PathAwareEntity creature;
    private double speed;
    private Random rand;
    private double maxHeight;
    private double minHeight;
    private int stuckTimer;
    private int timeUntilNewDirection;
    private double targetX, targetY, targetZ;

    public EntityAINpcFly(PathAwareEntity creature) {
        this.creature = creature;
        this.speed = ((EntityNpc) creature).getState().speed.get() / 2D;
        this.minHeight = ((EntityNpc) creature).getState().flightMinHeight.get();
        this.maxHeight = ((EntityNpc) creature).getState().flightMaxHeight.get();
        this.rand = new Random();
        this.setControls(java.util.EnumSet.of(Goal.Control.MOVE));
    }

    @Override
    public boolean canStart() {
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return !this.creature.isOnGround();
    }

    @Override
    public void tick() {
        if (--this.timeUntilNewDirection <= 0 || this.creature.getNavigation().isIdle()) {
            this.timeUntilNewDirection += this.rand.nextInt(30) + 5;
            this.targetX = this.creature.getX() + (this.rand.nextFloat() * 2.0F - 1.0F) * 16.0F;

            // Find ground level
            HitResult rayTrace = this.creature.getWorld().raycast(new RaycastContext(
                    this.creature.getPos(), new Vec3d(this.creature.getX(), this.creature.getWorld().getBottomY(), this.creature.getZ()),
                    RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this.creature));
            double groundLevel = rayTrace != null && rayTrace.getPos() != null ? rayTrace.getPos().y : this.creature.getY();

            // Set targetY between minHeight and maxHeight above the ground
            this.targetY = groundLevel + this.minHeight + (this.maxHeight - this.minHeight) * this.rand.nextFloat();

            this.targetZ = this.creature.getZ() + (this.rand.nextFloat() * 2.0F - 1.0F) * 16.0F;
        }

        double dx = this.targetX - this.creature.getX();
        double dy = this.targetY - this.creature.getY();
        double dz = this.targetZ - this.creature.getZ();
        double dist = dx * dx + dy * dy + dz * dz;

        if (dist < 2.0F || dist > 256.0F || this.stuckTimer > 120) {
            // If too close, too far, or stuck for too long, find a new target
            this.stuckTimer = 0;
            this.timeUntilNewDirection = 0;
        } else {
            this.stuckTimer++;
        }

        this.creature.getMoveControl().moveTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }
}
