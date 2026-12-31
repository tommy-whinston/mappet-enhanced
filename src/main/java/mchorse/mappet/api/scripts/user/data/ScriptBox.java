package mchorse.mappet.api.scripts.user.data;

import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;

import javax.vecmath.Vector3d;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Script box represents a box in the space
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var subject = c.getSubject();
 *     var subjectPosition = subject.getPosition();
 *     var box = mappet.box(-10, 4, -10, 10, 6, 10);
 *     if (box.contains(subjectPosition)){
 *         c.send("the player in in the box")
 *     }
 * }
 * }</pre>
 */
public class ScriptBox
{
    /** Maximum number of block positions scanned by {@link #getBlocksPositions}. */
    public static final int MAX_VOLUME = 1000000;

    public double minX;
    public double minY;
    public double minZ;
    public double maxX;
    public double maxY;
    public double maxZ;

    public ScriptBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ)
    {
        this.minX = Math.min(minX, maxX);
        this.minY = Math.min(minY, maxY);
        this.minZ = Math.min(minZ, maxZ);
        this.maxX = Math.max(minX, maxX);
        this.maxY = Math.max(minY, maxY);
        this.maxZ = Math.max(minZ, maxZ);
    }

    /**
     * Creates a box from two corner points.
     */
    public static ScriptBox fromPoints(ScriptVector a, ScriptVector b)
    {
        if (a == null || b == null)
        {
            throw new IllegalArgumentException("Both points are required");
        }

        return new ScriptBox(a.x, a.y, a.z, b.x, b.y, b.z);
    }

    @Override
    public String toString()
    {
        return "ScriptBox(" + this.minX + ", " + this.minY + ", " + this.minZ + ", " + this.maxX + ", " + this.maxY + ", " + this.maxZ + ")";
    }

    public boolean isColliding(ScriptBox box)
    {
        return box != null && this.minX < box.maxX && this.maxX > box.minX && this.minY < box.maxY && this.maxY > box.minY && this.minZ < box.maxZ && this.maxZ > box.minZ;
    }

    /**
     * Returns the center point of this box.
     */
    public ScriptVector getCenter()
    {
        return new ScriptVector(
            (this.minX + this.maxX) / 2.0,
            (this.minY + this.maxY) / 2.0,
            (this.minZ + this.maxZ) / 2.0
        );
    }

    /**
     * Returns the size of this box along each axis.
     */
    public ScriptVector getSize()
    {
        return new ScriptVector(this.maxX - this.minX, this.maxY - this.minY, this.maxZ - this.minZ);
    }

    /**
     * Returns a new box expanded by the given amount on both sides of each axis.
     */
    public ScriptBox expand(double dx, double dy, double dz)
    {
        return new ScriptBox(this.minX - dx, this.minY - dy, this.minZ - dz, this.maxX + dx, this.maxY + dy, this.maxZ + dz);
    }

    /**
     * Offsets the box by given coordinates
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var box = mappet.box(-10, 4, -10, 10, 6, 10);
     *     box.offset(10, 0, 10);
     *     c.send(box.toString()); // ScriptBox(0.0, 4.0, 0.0, 20.0, 6.0, 20.0)
     * }
     * }</pre>
     */
    public void offset(double x, double y, double z)
    {
        this.minX += x;
        this.minY += y;
        this.minZ += z;

        this.maxX += x;
        this.maxY += y;
        this.maxZ += z;
    }

    /**
     * Checks if given coordinates are inside of this box
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var box = mappet.box(-10, 4, -10, 10, 6, 10);
     *     if (box.contains(0, 4, 0)){
     *         c.send("this point is inside the box")
     *     }
     *     if (box.contains(0, 7, 0)){
     *         c.send("this point is outside the box")
     *     }
     * }
     * }</pre>
     */
    public boolean contains(double x, double y, double z)
    {
        return x >= this.minX && x <= this.maxX && y >= this.minY && y <= this.maxY && z >= this.minZ && z <= this.maxZ;
    }

    /**
     * Checks if given coordinates are inside of this box
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *     var subjectPosition = subject.getPosition();
     *     var box = mappet.box(-10, 4, -10, 10, 6, 10);
     *     if (box.contains(subjectPosition)){
     *         c.send("the player in in the box")
     *     }
     * }
     * }</pre>
     */
    public boolean contains(ScriptVector vector)
    {
        return vector != null && this.contains(vector.x, vector.y, vector.z);
    }

    public boolean contains(Vector3d vector)
    {
        return vector != null && this.contains(vector.x, vector.y, vector.z);
    }

    /**
     * Checks whether the entity's bounding box intersects this box.
     */
    public boolean contains(IScriptEntity entity)
    {
        if (entity == null)
        {
            return false;
        }

        Entity minecraft = entity.getMinecraftEntity();

        if (minecraft == null)
        {
            return false;
        }

        Box box = minecraft.getBoundingBox();

        return box.maxX >= this.minX && box.minX <= this.maxX
            && box.maxY >= this.minY && box.minY <= this.maxY
            && box.maxZ >= this.minZ && box.minZ <= this.maxZ;
    }

    /**
     * Returns positions of blocks in this box that match the given block state.
     */
    public List<ScriptVector> getBlocksPositions(IScriptWorld world, IScriptBlockState state)
    {
        if (state == null)
        {
            return new ArrayList<ScriptVector>();
        }

        return this.collectBlocks(world, current -> current.isSame(state));
    }

    /**
     * Returns positions of blocks in this box that match the given block state
     * and the given state properties.
     */
    public List<ScriptVector> getBlocksPositions(IScriptWorld world, IScriptBlockState state, String... properties)
    {
        if (state == null)
        {
            return new ArrayList<ScriptVector>();
        }

        if (properties == null || properties.length == 0)
        {
            return this.getBlocksPositions(world, state);
        }

        return this.collectBlocks(world, current -> current.isSameState(state, properties));
    }

    /**
     * Returns positions of blocks in this box that satisfy the predicate.
     */
    public List<ScriptVector> getBlocksPositions(IScriptWorld world, Predicate<IScriptBlockState> predicate)
    {
        if (predicate == null)
        {
            return new ArrayList<ScriptVector>();
        }

        return this.collectBlocks(world, predicate);
    }

    private List<ScriptVector> collectBlocks(IScriptWorld world, Predicate<IScriptBlockState> predicate)
    {
        List<ScriptVector> blocks = new ArrayList<ScriptVector>();

        if (world == null)
        {
            return blocks;
        }

        int x1 = (int) Math.floor(Math.min(this.minX, this.maxX));
        int x2 = (int) Math.floor(Math.max(this.minX, this.maxX));
        int y1 = (int) Math.floor(Math.min(this.minY, this.maxY));
        int y2 = (int) Math.floor(Math.max(this.minY, this.maxY));
        int z1 = (int) Math.floor(Math.min(this.minZ, this.maxZ));
        int z2 = (int) Math.floor(Math.max(this.minZ, this.maxZ));

        long volume = (long) (x2 - x1 + 1) * (long) (y2 - y1 + 1) * (long) (z2 - z1 + 1);

        if (volume <= 0 || volume > MAX_VOLUME)
        {
            return blocks;
        }

        for (int x = x1; x <= x2; x++)
        {
            for (int z = z1; z <= z2; z++)
            {
                if (!world.isChunkLoaded(x, z))
                {
                    continue;
                }

                for (int y = y1; y <= y2; y++)
                {
                    if (!world.isBlockLoaded(x, y, z))
                    {
                        continue;
                    }

                    IScriptBlockState current = world.getBlock(x, y, z);

                    if (current != null && predicate.test(current))
                    {
                        blocks.add(new ScriptVector(x, y, z));
                    }
                }
            }
        }

        return blocks;
    }
}
