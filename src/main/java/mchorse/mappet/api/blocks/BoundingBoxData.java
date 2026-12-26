package mchorse.mappet.api.blocks;

import net.minecraft.nbt.NbtCompound;

/** One box of a custom block's hitbox list (coordinates in block fractions 0..1). */
public class BoundingBoxData
{
    public double minX = 0D;
    public double minY = 0D;
    public double minZ = 0D;
    public double maxX = 1D;
    public double maxY = 1D;
    public double maxZ = 1D;
    /** MCreator "subtract" flag: this box is removed from the union instead of added. */
    public boolean subtract = false;

    public BoundingBoxData copy()
    {
        BoundingBoxData box = new BoundingBoxData();

        box.minX = this.minX;
        box.minY = this.minY;
        box.minZ = this.minZ;
        box.maxX = this.maxX;
        box.maxY = this.maxY;
        box.maxZ = this.maxZ;
        box.subtract = this.subtract;

        return box;
    }

    public void normalize()
    {
        this.minX = clamp01(this.minX);
        this.minY = clamp01(this.minY);
        this.minZ = clamp01(this.minZ);
        this.maxX = clamp01(this.maxX);
        this.maxY = clamp01(this.maxY);
        this.maxZ = clamp01(this.maxZ);
    }

    private static double clamp01(double value)
    {
        return Math.max(0D, Math.min(1D, value));
    }

    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putDouble("MinX", this.minX);
        tag.putDouble("MinY", this.minY);
        tag.putDouble("MinZ", this.minZ);
        tag.putDouble("MaxX", this.maxX);
        tag.putDouble("MaxY", this.maxY);
        tag.putDouble("MaxZ", this.maxZ);
        tag.putBoolean("Subtract", this.subtract);

        return tag;
    }

    public static BoundingBoxData deserializeNBT(NbtCompound tag)
    {
        BoundingBoxData box = new BoundingBoxData();

        box.minX = tag.getDouble("MinX");
        box.minY = tag.getDouble("MinY");
        box.minZ = tag.getDouble("MinZ");
        box.maxX = tag.contains("MaxX") ? tag.getDouble("MaxX") : 1D;
        box.maxY = tag.contains("MaxY") ? tag.getDouble("MaxY") : 1D;
        box.maxZ = tag.contains("MaxZ") ? tag.getDouble("MaxZ") : 1D;
        box.subtract = tag.getBoolean("Subtract");
        box.normalize();

        return box;
    }
}
