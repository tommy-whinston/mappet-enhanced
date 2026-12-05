package mchorse.mappet.api.regions.shapes;

import net.minecraft.nbt.NbtCompound;

import javax.vecmath.Vector3d;

public class BoxShape extends AbstractShape
{
    public Vector3d size = new Vector3d(1, 1, 1);

    @Override
    public void copyFrom(AbstractShape shape)
    {
        super.copyFrom(shape);

        if (shape instanceof BoxShape)
        {
            this.size.set(((BoxShape) shape).size);
        }
        else if (shape instanceof SphereShape)
        {
            double horizontal = ((SphereShape) shape).horizontal;
            double vertical = ((SphereShape) shape).vertical;

            this.size.set(horizontal, vertical, horizontal);
        }
    }

    @Override
    public boolean isInside(double x, double y, double z)
    {
        double dx = x - this.pos.x;
        double dy = y - this.pos.y;
        double dz = z - this.pos.z;

        return Math.abs(dx) < this.size.x && Math.abs(dy) < this.size.y && Math.abs(dz) < this.size.z;
    }

    @Override
    public String getType()
    {
        return "box";
    }

    @Override
    public Vector3d getExtents()
    {
        return new Vector3d(this.size.x, this.size.y, this.size.z);
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = super.serializeNBT();

        tag.putDouble("SizeX", this.size.x);
        tag.putDouble("SizeY", this.size.y);
        tag.putDouble("SizeZ", this.size.z);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        if (tag.contains("SizeX") && tag.contains("SizeY") && tag.contains("SizeZ"))
        {
            this.size.x = tag.getDouble("SizeX");
            this.size.y = tag.getDouble("SizeY");
            this.size.z = tag.getDouble("SizeZ");
        }
    }
}