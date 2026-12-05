package mchorse.mappet.api.utils;

import net.minecraft.entity.Entity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public class RayTracing
{
    public static HitResult rayTraceWithEntity(World world, double x1, double y1, double z1, double x2, double y2, double z2)
    {
        Vec3d origin = new Vec3d(x1, y1, z1);
        Vec3d destination = new Vec3d(x2, y2, z2);
        HitResult block = rayTrace(world, x1, y1, z1, x2, y2, z2);
        double closest = block.getType() == HitResult.Type.MISS ? origin.squaredDistanceTo(destination) : origin.squaredDistanceTo(block.getPos());
        Entity target = null;
        Vec3d hit = null;

        for (Entity entity : world.getOtherEntities(null, new Box(origin, destination).expand(1D), Entity::canHit))
        {
            java.util.Optional<Vec3d> point = entity.getBoundingBox().expand(entity.getTargetingMargin()).raycast(origin, destination);
            if (point.isPresent())
            {
                double distance = origin.squaredDistanceTo(point.get());
                if (distance < closest)
                {
                    closest = distance;
                    target = entity;
                    hit = point.get();
                }
            }
        }

        return target == null ? block : new EntityHitResult(target, hit);
    }

    public static HitResult rayTrace(World world, double x1, double y1, double z1, double x2, double y2, double z2)
    {
        Vec3d start = new Vec3d(x1, y1, z1);
        Vec3d end = new Vec3d(x2, y2, z2);
        return world.raycast(new RaycastContext(start, end, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, null));
    }
}
