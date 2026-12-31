package mchorse.mappet.utils;

import mchorse.mappet.api.blocks.BoundingBoxData;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Hitbox list storage and shape building shared by the texture block tile
 * and the editor preview.
 */
public final class FacadeHitbox
{
    private FacadeHitbox() {}

    /** Reads the hitbox list, migrating the legacy HitboxPos1/HitboxPos2 pair. */
    public static List<BoundingBoxData> readBoxes(NbtCompound tag)
    {
        List<BoundingBoxData> boxes = new ArrayList<BoundingBoxData>();

        if (tag == null)
        {
            return boxes;
        }

        boolean hasList = tag.get("Boxes") instanceof NbtList;
        NbtList list = tag.getList("Boxes", 10);

        for (int i = 0; i < list.size(); i++)
        {
            boxes.add(BoundingBoxData.deserializeNBT(list.getCompound(i)));
        }

        if (!hasList && tag.getBoolean("CustomHitbox"))
        {
            Vec3d a = sanitizePoint(tag.contains("HitboxPos1") ? NBTUtils.vec3dFrom(tag.get("HitboxPos1")) : null, 0D);
            Vec3d b = sanitizePoint(tag.contains("HitboxPos2") ? NBTUtils.vec3dFrom(tag.get("HitboxPos2")) : null, 1D);
            double minX = Math.min(a.x, b.x);
            double minY = Math.min(a.y, b.y);
            double minZ = Math.min(a.z, b.z);
            double maxX = Math.max(a.x, b.x);
            double maxY = Math.max(a.y, b.y);
            double maxZ = Math.max(a.z, b.z);

            if (maxX > minX && maxY > minY && maxZ > minZ)
            {
                BoundingBoxData box = new BoundingBoxData();

                box.minX = minX;
                box.minY = minY;
                box.minZ = minZ;
                box.maxX = maxX;
                box.maxY = maxY;
                box.maxZ = maxZ;
                boxes.add(box);
            }
        }

        return boxes;
    }

    public static void writeBoxes(NbtCompound tag, List<BoundingBoxData> boxes)
    {
        if (tag == null)
        {
            return;
        }

        NbtList list = new NbtList();

        if (boxes != null)
        {
            for (BoundingBoxData box : boxes)
            {
                list.add(box.serializeNBT());
            }
        }

        tag.put("Boxes", list);
        tag.remove("HitboxPos1");
        tag.remove("HitboxPos2");
    }

    public static List<BoundingBoxData> copyBoxes(List<BoundingBoxData> boxes)
    {
        List<BoundingBoxData> result = new ArrayList<BoundingBoxData>(boxes.size());

        for (BoundingBoxData box : boxes)
        {
            result.add(box.copy());
        }

        return result;
    }

    public static boolean sameBoxes(List<BoundingBoxData> first, List<BoundingBoxData> second)
    {
        if (first.size() != second.size())
        {
            return false;
        }

        for (int i = 0; i < first.size(); i++)
        {
            BoundingBoxData a = first.get(i);
            BoundingBoxData b = second.get(i);

            if (a.subtract != b.subtract
                || Double.compare(BoundingBoxData.clamp(a.minX), BoundingBoxData.clamp(b.minX)) != 0
                || Double.compare(BoundingBoxData.clamp(a.minY), BoundingBoxData.clamp(b.minY)) != 0
                || Double.compare(BoundingBoxData.clamp(a.minZ), BoundingBoxData.clamp(b.minZ)) != 0
                || Double.compare(BoundingBoxData.clamp(a.maxX), BoundingBoxData.clamp(b.maxX)) != 0
                || Double.compare(BoundingBoxData.clamp(a.maxY), BoundingBoxData.clamp(b.maxY)) != 0
                || Double.compare(BoundingBoxData.clamp(a.maxZ), BoundingBoxData.clamp(b.maxZ)) != 0)
            {
                return false;
            }
        }

        return true;
    }

    private static Vec3d sanitizePoint(Vec3d point, double fallback)
    {
        if (point == null)
        {
            return new Vec3d(fallback, fallback, fallback);
        }

        return new Vec3d(BoundingBoxData.clamp(point.x), BoundingBoxData.clamp(point.y),
            BoundingBoxData.clamp(point.z));
    }

    /**
     * Builds the custom hitbox shape from canonical model-space boxes, applying
     * the same form rotation and placement orientation as the rendered model.
     */
    public static VoxelShape shape(List<BoundingBoxData> boxes, int rotationX, int rotationY, Direction front,
        Direction up)
    {
        if (boxes == null || boxes.isEmpty())
        {
            return VoxelShapes.empty();
        }

        Matrix4f matrix = FacadeRotation.buildMatrix(rotationX, rotationY);
        Direction[] mapping = FacadeRotation.mappingFromBasis(front, up);
        Direction east = mapping[Direction.EAST.getId()];
        Direction top = mapping[Direction.UP.getId()];
        Direction south = mapping[Direction.SOUTH.getId()];
        Vector3f scratch = matrix == null ? null : new Vector3f();
        VoxelShape positive = VoxelShapes.empty();
        VoxelShape negative = VoxelShapes.empty();

        for (BoundingBoxData box : boxes)
        {
            double x0 = BoundingBoxData.clamp(Math.min(box.minX, box.maxX));
            double y0 = BoundingBoxData.clamp(Math.min(box.minY, box.maxY));
            double z0 = BoundingBoxData.clamp(Math.min(box.minZ, box.maxZ));
            double x1 = BoundingBoxData.clamp(Math.max(box.minX, box.maxX));
            double y1 = BoundingBoxData.clamp(Math.max(box.minY, box.maxY));
            double z1 = BoundingBoxData.clamp(Math.max(box.minZ, box.maxZ));

            if (x1 <= x0 || y1 <= y0 || z1 <= z0)
            {
                continue;
            }

            double minX = Double.POSITIVE_INFINITY;
            double minY = Double.POSITIVE_INFINITY;
            double minZ = Double.POSITIVE_INFINITY;
            double maxX = Double.NEGATIVE_INFINITY;
            double maxY = Double.NEGATIVE_INFINITY;
            double maxZ = Double.NEGATIVE_INFINITY;

            for (int corner = 0; corner < 8; corner++)
            {
                double px = (corner & 1) != 0 ? x1 : x0;
                double py = (corner & 2) != 0 ? y1 : y0;
                double pz = (corner & 4) != 0 ? z1 : z0;

                if (matrix != null)
                {
                    scratch.set((float) px, (float) py, (float) pz);
                    matrix.transformPosition(scratch);
                    px = scratch.x;
                    py = scratch.y;
                    pz = scratch.z;
                }

                double cx = px - 0.5D;
                double cy = py - 0.5D;
                double cz = pz - 0.5D;

                px = 0.5D + cx * east.getOffsetX() + cy * top.getOffsetX() + cz * south.getOffsetX();
                py = 0.5D + cx * east.getOffsetY() + cy * top.getOffsetY() + cz * south.getOffsetY();
                pz = 0.5D + cx * east.getOffsetZ() + cy * top.getOffsetZ() + cz * south.getOffsetZ();

                minX = Math.min(minX, px);
                minY = Math.min(minY, py);
                minZ = Math.min(minZ, pz);
                maxX = Math.max(maxX, px);
                maxY = Math.max(maxY, py);
                maxZ = Math.max(maxZ, pz);
            }

            VoxelShape cuboid = VoxelShapes.cuboid(minX, minY, minZ, maxX, maxY, maxZ);

            if (box.subtract)
            {
                negative = VoxelShapes.union(negative, cuboid);
            }
            else
            {
                positive = VoxelShapes.union(positive, cuboid);
            }
        }

        if (negative.isEmpty())
        {
            return positive;
        }

        return VoxelShapes.combineAndSimplify(positive, negative, BooleanBiFunction.ONLY_FIRST);
    }
}
