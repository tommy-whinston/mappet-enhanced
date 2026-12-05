package mchorse.mappet.compat;

import mchorse.mappet.mixins.MobEntityAccessor;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.mob.MobEntity;

public final class EntityGoals
{
    private EntityGoals() {}
    public static GoalSelector goals(MobEntity entity) { return ((MobEntityAccessor) entity).mappet$getGoalSelector(); }
    public static GoalSelector targets(MobEntity entity) { return ((MobEntityAccessor) entity).mappet$getTargetSelector(); }
}
