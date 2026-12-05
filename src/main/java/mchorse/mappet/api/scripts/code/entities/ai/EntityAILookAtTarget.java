package mchorse.mappet.api.scripts.code.entities.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.ai.goal.Goal;

public class EntityAILookAtTarget extends Goal
{
    private final MobEntity entity;

    private final Entity target;

    private final float chance;

    private int lookTime;

    public EntityAILookAtTarget(MobEntity entity, Entity target, float chance)
    {
        this.entity = entity;
        this.target = target;
        this.chance = chance;

        this.setControls(java.util.EnumSet.of(Goal.Control.LOOK));
    }

    @Override
    public boolean canStart()
    {
        if (this.entity.getRandom().nextFloat() >= this.chance)
        {
            return false;
        }
        return true;
    }

    @Override
    public boolean shouldContinue()
    {
        if (!this.target.isAlive())
        {
            return false;
        }

        return this.lookTime > 0;
    }

    @Override
    public void start()
    {
        this.lookTime = 40 + this.entity.getRandom().nextInt(40);
    }

    @Override
    public void stop()
    {
        this.lookTime = 0;
    }

    @Override
    public void tick()
    {
        this.entity.getLookControl().lookAt(this.target.getX(), this.target.getEyeY(), this.target.getZ(), this.entity.getMaxLookYawChange(), this.entity.getMaxLookPitchChange());
        this.lookTime--;
    }

    public Entity getTarget()
    {
        return this.target;
    }
}
