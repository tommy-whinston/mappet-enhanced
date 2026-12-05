package mchorse.mappet.entities.ai;

import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.util.math.Vec3d;

public class EntityAIAlwaysWander extends WanderAroundFarGoal {

    public EntityAIAlwaysWander(PathAwareEntity creature, double speed) {
        super(creature, speed);
    }

    @Override
    public boolean canStart() {
        // Always return true so the AI task is always chosen for execution
        return true;
    }

    @Override
    public boolean shouldContinue() {
        // Always return true so the AI task continues executing once started
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        // Check if the entity has reached its destination
        if (this.mob.getNavigation().isIdle()) {
            // Generate a new random path
            Vec3d position = this.getWanderTarget();
            if (position != null) {
                this.mob.getNavigation().startMovingTo(position.x, position.y, position.z, this.speed);
            }
        }
    }
}
