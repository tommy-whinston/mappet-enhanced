package mchorse.mappet.entities.ai.fly;

import mchorse.mappet.entities.EntityNpc;
import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.math.Vec3d;

/** Flying movement controller retaining Mappet NPC's legacy acceleration curve. */
public class FlyingMoveHelper extends MoveControl
{
    private final EntityNpc npc;
    private boolean updating;

    public FlyingMoveHelper(EntityNpc entity)
    {
        super(entity);
        this.npc = entity;
    }

    @Override
    public void tick()
    {
        if (!this.updating) return;
        this.updating = false;

        double movementSpeed = this.speed * this.npc.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        double verticalSpeed = this.speed * this.npc.getState().speed.get() / 8.0D;
        double dx = this.targetX - this.npc.getX();
        double dy = this.targetY - this.npc.getY();
        double dz = this.targetZ - this.npc.getZ();
        double squared = dx * dx + dy * dy + dz * dz;
        double distance = Math.sqrt(squared);
        movementSpeed = Math.min(distance / 5.0D, movementSpeed);

        if (this.npc.hurtTime == 0 && squared > 0.5D && distance > 0.0D)
        {
            Vec3d old = this.npc.getVelocity();
            double vx = old.x + (movementSpeed * dx / distance - old.x) * movementSpeed;
            double vz = old.z + (movementSpeed * dz / distance - old.z) * movementSpeed;
            double vy = verticalSpeed * dy / distance;
            if (vy > 0) vy += 0.1D;
            this.npc.setVelocity(vx, vy, vz);
            this.npc.velocityDirty = true;
        }

        this.npc.setYaw(this.wrapDegrees(this.npc.getYaw(), (float) ((Math.atan2(-dx, -dz) + Math.PI) * -(180F / Math.PI)), 20.0F));
    }

    @Override
    public void moveTo(double x, double y, double z, double speed)
    {
        this.targetX = x;
        this.targetY = y;
        this.targetZ = z;
        this.speed = speed;
        this.updating = true;
    }

    @Override public boolean isMoving() { return this.updating; }
    @Override public double getSpeed() { return this.speed; }
}
