package mchorse.mappet.entities.ai;

import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.ai.goal.RevengeGoal;

public class EntityAIHurtByTargetNpc extends RevengeGoal
{
    public boolean reset;

    public EntityAIHurtByTargetNpc(PathAwareEntity creatureIn, boolean entityCallsForHelpIn, Class<?>... excludedReinforcementTypes)
    {
        super(creatureIn, excludedReinforcementTypes);
        if (entityCallsForHelpIn) this.setGroupRevenge(excludedReinforcementTypes);
    }

    @Override
    public boolean shouldContinue()
    {
        if (this.reset)
        {
            this.reset = false;

            return false;
        }

        return super.shouldContinue();
    }
}
