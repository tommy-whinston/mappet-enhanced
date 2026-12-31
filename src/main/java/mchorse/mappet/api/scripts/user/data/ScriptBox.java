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

    /**
     * Returns a string representation of this box with its minimum and maximum
     * coordinates in the form {@code ScriptBox(minX, minY, minZ, maxX, maxY, maxZ)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *    var box = mappet.box(-10, 4, -10, 10, 6, 10);
     *
     *    c.send(box.toString());
     * }
     * }</pre>
     */
    @Override
    public String toString()
    {
        return "ScriptBox(" + this.minX + ", " + this.minY + ", " + this.minZ + ", " + this.maxX + ", " + this.maxY + ", " + this.maxZ + ")";
    }

    /**
     * Checks whether this box overlaps the given box. Touching edges are not
     * considered a collision. Returns false when the given box is null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *    var first = mappet.box(0, 0, 0, 10, 10, 10);
     *    var second = mappet.box(5, 5, 5, 15, 15, 15);
     *
     *    if (first.isColliding(second))
     *    {
     *        c.send("Boxes are colliding");
     *    }
     * }
     * }</pre>
     *
     * @param box box to test against
     * @return true if the two boxes intersect
     */
    public boolean isColliding(ScriptBox box)
    {
        return box != null && this.minX < box.maxX && this.maxX > box.minX && this.minY < box.maxY && this.maxY > box.minY && this.minZ < box.maxZ && this.maxZ > box.minZ;
    }

    /**
     * Returns the center point of this box.
     *
     * <pre>{@code
     * function main(c)
     * {
     *    var box = mappet.box(-10, 4, -10, 10, 6, 10);
     *    var center = box.getCenter();
     *
     *    c.send("Center: " + center.x + ", " + center.y + ", " + center.z);
     * }
     * }</pre>
     *
     * @return center point of this box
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
     *
     * <pre>{@code
     * function main(c)
     * {
     *    var box = mappet.box(-10, 4, -10, 10, 6, 10);
     *    var size = box.getSize();
     *
     *    c.send("Size: " + size.x + " x " + size.y + " x " + size.z);
     * }
     * }</pre>
     *
     * @return box dimensions along the X, Y and Z axes
     */
    public ScriptVector getSize()
    {
        return new ScriptVector(this.maxX - this.minX, this.maxY - this.minY, this.maxZ - this.minZ);
    }

    /**
     * Returns a new box expanded by the given amount on both sides of each axis.
     *
     * <pre>{@code
     * function main(c)
     * {
     *    var box = mappet.box(-10, 4, -10, 10, 6, 10);
     *    var expanded = box.expand(1, 2, 1);
     *
     *    c.send("Expanded box: " + expanded.toString());
     * }
     * }</pre>
     *
     * @param dx amount to expand along the X axis on each side
     * @param dy amount to expand along the Y axis on each side
     * @param dz amount to expand along the Z axis on each side
     * @return new expanded box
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

    /**
     * Checks whether the given 3D vector's coordinates are inside this box,
     * including its boundaries. Returns false when the vector is null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *    var box = mappet.box(-10, 4, -10, 10, 6, 10);
     *    var point = mappet.vector3(0, 5, 0);
     *
     *    if (box.contains(point))
     *    {
     *        c.send("Point is inside the box");
     *    }
     * }
     * }</pre>
     *
     * @param vector 3D vector to test
     * @return true if the point is inside this box
     */
    public boolean contains(Vector3d vector)
    {
        return vector != null && this.contains(vector.x, vector.y, vector.z);
    }

    /**
     * Checks whether the entity's bounding box intersects this box.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var box = mappet.box(-10, 4, -10, 10, 6, 10);
     *    var entity = c.getSubject();
     *
     *    if (entity !== null && box.contains(entity))
     *    {
     *        c.send("Entity intersects the box");
     *    }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var box = mappet.box(-10, 4, -10, 10, 6, 10);
     *    var player = c.getPlayer();
     *
     *    // Client scripts test the bounding box directly instead of using server entity wrappers
     *    if (player !== null && box.isColliding(player.getBoundingBox()))
     *    {
     *        c.send("Player intersects the box");
     *    }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param entity entity whose bounding box is tested
     * @return true if the entity intersects this box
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
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var box = mappet.box(-10, 60, -10, 10, 70, 10);
     *    var stone = mappet.createBlockState("minecraft:stone");
     *    var positions = box.getBlocksPositions(c.getWorld(), stone);
     *
     *    c.send("Found " + positions.size() + " stone blocks");
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var world = c.getWorld();
     *    var stone = world.createBlockState("minecraft:stone");
     *    var positions = [];
     *
     *    for (var x = -10; x <= 10; x++)
     *    {
     *        for (var z = -10; z <= 10; z++)
     *        {
     *            if (world.getBlock(x, 64, z).isSameBlock(stone))
     *            {
     *                positions.push(mappet.vector(x, 64, z));
     *            }
     *        }
     *    }
     *
     *    c.send("Found " + positions.length + " stone blocks");
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param world world to scan for blocks
     * @param state block state to match, or null to get an empty list
     * @return list of block positions matching the state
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
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var box = mappet.box(-10, 60, -10, 10, 70, 10);
     *    var litFurnace = mappet.createBlockState("minecraft:furnace[lit=true]");
     *    var positions = box.getBlocksPositions(c.getWorld(), litFurnace, "lit");
     *
     *    c.send("Found " + positions.size() + " lit furnaces");
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var world = c.getWorld();
     *    var litFurnace = world.createBlockState("minecraft:furnace[lit=true]");
     *    var positions = [];
     *
     *    for (var x = -10; x <= 10; x++)
     *    {
     *        for (var z = -10; z <= 10; z++)
     *        {
     *            if (world.getBlock(x, 64, z).isSameState(litFurnace, "lit"))
     *            {
     *                positions.push(mappet.vector(x, 64, z));
     *            }
     *        }
     *    }
     *
     *    c.send("Found " + positions.length + " lit furnaces");
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param world world to scan for blocks
     * @param state block state to match
     * @param properties names of the state properties that must match; when empty, the whole state is compared
     * @return list of block positions matching the state and properties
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
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *    var box = mappet.box(-10, 60, -10, 10, 70, 10);
     *    var positions = box.getBlocksPositions(c.getWorld(), function (state)
     *    {
     *        return state.getBlockId() === "minecraft:oak_log";
     *    });
     *
     *    c.send("Found " + positions.size() + " oak logs");
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *    var world = c.getWorld();
     *    var positions = [];
     *
     *    for (var x = -10; x <= 10; x++)
     *    {
     *        for (var z = -10; z <= 10; z++)
     *        {
     *            if (world.getBlock(x, 64, z).getBlockId() === "minecraft:oak_log")
     *            {
     *                positions.push(mappet.vector(x, 64, z));
     *            }
     *        }
     *    }
     *
     *    c.send("Found " + positions.length + " oak logs");
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param world world to scan for blocks
     * @param predicate predicate that tests each block state
     * @return list of block positions satisfying the predicate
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
