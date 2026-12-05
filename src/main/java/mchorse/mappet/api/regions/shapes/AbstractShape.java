package mchorse.mappet.api.regions.shapes;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import mchorse.mappet.compat.INBTSerializable;

import javax.vecmath.Vector3d;

/**
 * Abstract shape class
 *
 * This base class provides base of operation for region's shapes
 */
public abstract class AbstractShape implements INBTSerializable<NbtCompound>
{
    public Vector3d pos = new Vector3d();

    public static AbstractShape fromString(String string)
    {
        if (string.equals("box"))
        {
            return new BoxShape();
        }
        else if (string.equals("sphere"))
        {
            return new SphereShape();
        }
        else if (string.equals("cylinder"))
        {
            return new CylinderShape();
        }

        return null;
    }

    public void copyFrom(AbstractShape shape)
    {
        this.pos.set(shape.pos);
    }

    public boolean isEntityInside(Entity entity, BlockPos tile)
    {
        if (this.pos == null)
        {
            return false;
        }

        return this.isEntityInside(entity.getX(), (entity.getY() + entity.getHeight() / 2), entity.getZ(), tile);
    }

    public boolean isEntityInside(double x, double y, double z, BlockPos tile)
    {
        if (this.pos == null)
        {
            return false;
        }

        return this.isInside(x - tile.getX() - 0.5, y - tile.getY() - 0.5, z - tile.getZ() - 0.5);
    }

    public abstract String getType();

    public abstract boolean isInside(double x, double y, double z);

    /**
     * Half size of this shape along each axis, measured from {@link #pos}.
     *
     * Every shape's isInside() check compares each axis against a maximum
     * distance from the shape's center, so those maximums also describe the
     * smallest axis aligned box that fully contains the shape.
     */
    public abstract Vector3d getExtents();

    /**
     * World space bounding box of this shape around the given region block.
     *
     * This lets a region ask the world only for entities that could possibly
     * be inside it, instead of testing every entity of the world.
     */
    public Box getBoundingBox(BlockPos tile)
    {
        if (this.pos == null)
        {
            return null;
        }

        Vector3d extents = this.getExtents();

        double x = tile.getX() + 0.5D + this.pos.x;
        double y = tile.getY() + 0.5D + this.pos.y;
        double z = tile.getZ() + 0.5D + this.pos.z;

        return new Box(
            x - extents.x, y - extents.y, z - extents.z,
            x + extents.x, y + extents.y, z + extents.z
        );
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putDouble("PosX", this.pos.x);
        tag.putDouble("PosY", this.pos.y);
        tag.putDouble("PosZ", this.pos.z);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        if (tag.contains("PosX") && tag.contains("PosY") && tag.contains("PosZ"))
        {
            this.pos = new Vector3d(
                    tag.getDouble("PosX"),
                    tag.getDouble("PosY"),
                    tag.getDouble("PosZ")
            );
        }
    }
}