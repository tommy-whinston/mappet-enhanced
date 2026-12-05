package mchorse.mappet.entities.ai;

import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.mob.PathAwareEntity;

public class EntityAIAttackNpcMelee extends MeleeAttackGoal
{
    private final int delay;

    public EntityAIAttackNpcMelee(PathAwareEntity creature, double speed, boolean useLongMemory, int delay)
    {
        super(creature, speed, useLongMemory);
        this.delay = Math.max(1, delay);
    }

    @Override
    protected int getMaxCooldown()
    {
        return this.delay;
    }
}
