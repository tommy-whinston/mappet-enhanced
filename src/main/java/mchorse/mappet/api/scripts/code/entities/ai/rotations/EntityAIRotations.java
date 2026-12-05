package mchorse.mappet.api.scripts.code.entities.ai.rotations;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.ai.goal.Goal;

public class EntityAIRotations extends Goal
{
    private final MobEntity entity;
    private final float yaw;
    private final float pitch;
    private final float yawHead;
    private final float chance;

    public EntityAIRotations(MobEntity entity, float yaw, float pitch, float yawHead, float chance)
    {
        this.entity = entity;
        this.yaw = yaw;
        this.pitch = pitch;
        this.chance = chance;
        this.yawHead = yawHead;
        this.setControls(java.util.EnumSet.of(Goal.Control.LOOK));
    }

    @Override
    public boolean canStart()
    {
        return this.entity.getRandom().nextFloat() < this.chance;
    }

    @Override
    public boolean shouldContinue()
    {
        return false;
    }

    @Override
    public void start()
    {
        this.entity.setYaw(this.yaw);
        this.entity.setPitch(this.pitch);
        this.entity.setHeadYaw(this.yawHead);
    }
}
