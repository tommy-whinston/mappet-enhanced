package mchorse.mappet.api.scripts.user.mappet;

import mchorse.mappet.api.scripts.user.data.ScriptVector;

/**
 * Script wrapper around a Mappet schematic. A schematic stores blocks, block
 * entities and entities and can capture them from the world, place them back,
 * rotate/mirror them and save/load them as files.
 *
 * <p>Create a new schematic through {@code c.getWorld().createSchematic()},
 * then fill it with {@link #loadFromWorld} or {@link #loadFromFile}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var schematic = c.getWorld().createSchematic();
 *
 *     if (!schematic.exists("arena"))
 *     {
 *         c.send("Schematic arena is missing");
 *         return;
 *     }
 *
 *     schematic.loadFromFile("arena");
 *     c.send("Size: " + schematic.getWidth() + " x " + schematic.getHeight() + " x " + schematic.getLength());
 *
 *     var rotated = schematic.rotate(1);
 *     rotated.place(100, 64, 100, true, false, true);
 *     c.send("Placed rotated arena using " + schematic.getBlockCount() + " block positions");
 * }
 * }</pre>
 */
public interface IMappetSchematic
{
    /**
     * Uses to copy blocks from world to schematic.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.world.createSchematic();
     *     schematic.loadFromWorld(0, 4, 0, 4, 8, 4).saveToFile("mySchematic").place(0, 4, 4).place(0, 4, 8);
     * }
     * }</pre>
     */
    IMappetSchematic loadFromWorld(int x1, int y1, int z1, int x2, int y2, int z2);

    /**
     * Places schematic's blocks into the world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *      var schematic = c.world.createSchematic();
     *      schematic.loadFromFile("myTestSchematic").place(0, 0, 0, true, true);
     * }
     * }</pre>
     */
    IMappetSchematic place(int x, int y, int z, boolean replaceBlocks, boolean placeAir);

    /**
     * Places schematic's blocks into the world and optionally spawns stored
     * entities. When {@code replaceBlocks} is {@code true}, non-air blocks of
     * the schematic replace existing blocks; when {@code placeAir} is
     * {@code true}, air blocks are also written. Returns this schematic for
     * chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.getWorld().createSchematic();
     *
     *     schematic.loadFromFile("arena").place(100, 64, 100, true, true, true);
     *     c.send("Arena placed with entities");
     * }
     * }</pre>
     *
     * @param x target X coordinate
     * @param y target Y coordinate
     * @param z target Z coordinate
     * @param replaceBlocks whether schematic blocks replace existing blocks
     * @param placeAir whether air blocks are placed too
     * @param placeEntities whether stored entities are spawned
     * @return this schematic
     */
    IMappetSchematic place(int x, int y, int z, boolean replaceBlocks, boolean placeAir, boolean placeEntities);

    /**
     * Places schematic's blocks into the world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *      var schematic = c.world.createSchematic();
     *      schematic.loadFromFile("myTestSchematic").place(0, 0, 0, true);
     * }
     * }</pre>
     */
    IMappetSchematic place(int x, int y, int z, boolean replaceBlocks);

    /**
     * Places schematic's blocks into the world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *      var schematic = c.world.createSchematic();
     *      schematic.loadFromFile("myTestSchematic").place(0, 0, 0);
     * }
     * }</pre>
     */
    IMappetSchematic place(int x, int y, int z);

    /**
     * Uses to save schematic.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.world.createSchematic();
     *     schematic.loadFromWorld(0, 4, 0, 4, 8, 4).saveToFile("mySchematic");
     * }
     * }</pre>
     */
    IMappetSchematic saveToFile(String name);

    /**
     * Uses to get schematic from file.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.world.createSchematic();
     *     schematic.loadFromFile("mySchematic").place(0, 4, 4);
     * }
     * }</pre>
     */
    IMappetSchematic loadFromFile(String name);

    /**
     * Whether the schematic was loaded successfully and has valid dimensions.
     * Returns {@code false} when loading a file failed or the schematic data is
     * inconsistent.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.getWorld().createSchematic();
     *
     *     schematic.loadFromFile("arena");
     *
     *     if (schematic.isValid())
     *     {
     *         schematic.place(0, 64, 0);
     *     }
     * }
     * }</pre>
     *
     * @return true if the schematic is valid
     */
    boolean isValid();

    /**
     * Returns a new rotated copy of this schematic. Positive
     * {@code quarterTurns} rotate clockwise; values are normalized modulo 4
     * (so {@code 1} is 90 degrees, {@code 2} is 180 degrees, {@code 3} is 270
     * degrees). The original schematic isn't modified.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.getWorld().createSchematic();
     *
     *     schematic.loadFromFile("arena");
     *
     *     var rotated = schematic.rotate(1);
     *
     *     rotated.place(50, 64, 50);
     * }
     * }</pre>
     *
     * @param quarterTurns number of clockwise quarter turns
     * @return new rotated schematic
     */
    IMappetSchematic rotate(int quarterTurns);

    /**
     * Returns a new mirrored copy of this schematic.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.getWorld().createSchematic();
     *
     *     schematic.loadFromFile("arena");
     *
     *     var mirrored = schematic.mirror("left_right");
     *
     *     mirrored.place(50, 64, 50);
     * }
     * }</pre>
     *
     * @param axis {@code "left_right"}/{@code "x"} or {@code "front_back"}/{@code "z"}
     * @return new mirrored schematic
     */
    IMappetSchematic mirror(String axis);

    /**
     * Width of the schematic (X axis).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.getWorld().createSchematic();
     *
     *     schematic.loadFromFile("arena");
     *     c.send("Width: " + schematic.getWidth());
     * }
     * }</pre>
     *
     * @return schematic width in blocks
     */
    int getWidth();

    /**
     * Height of the schematic (Y axis).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.getWorld().createSchematic();
     *
     *     schematic.loadFromFile("arena");
     *     c.send("Height: " + schematic.getHeight());
     * }
     * }</pre>
     *
     * @return schematic height in blocks
     */
    int getHeight();

    /**
     * Length of the schematic (Z axis).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.getWorld().createSchematic();
     *
     *     schematic.loadFromFile("arena");
     *     c.send("Length: " + schematic.getLength());
     * }
     * }</pre>
     *
     * @return schematic length in blocks
     */
    int getLength();

    /**
     * Size of the schematic as (width, height, length).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.getWorld().createSchematic();
     *
     *     schematic.loadFromFile("arena");
     *
     *     var size = schematic.getSize();
     *
     *     c.send("Size: " + size.x + " x " + size.y + " x " + size.z);
     * }
     * }</pre>
     *
     * @return vector with width (x), height (y) and length (z)
     */
    ScriptVector getSize();

    /**
     * Total number of block positions in the schematic (width times height
     * times length).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.getWorld().createSchematic();
     *
     *     schematic.loadFromFile("arena");
     *     c.send("Block positions: " + schematic.getBlockCount());
     * }
     * }</pre>
     *
     * @return total number of block positions
     */
    int getBlockCount();

    /**
     * Whether the schematic has no non-air blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.getWorld().createSchematic();
     *
     *     schematic.loadFromFile("arena");
     *
     *     if (schematic.isEmpty())
     *     {
     *         c.send("Schematic is empty");
     *     }
     * }
     * }</pre>
     *
     * @return true when the schematic contains only air or has no blocks
     */
    boolean isEmpty();

    /**
     * Clears all blocks, block entities and entities. Returns this schematic
     * for chaining.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.getWorld().createSchematic();
     *
     *     schematic.loadFromFile("arena").clear();
     *     c.send("Schematic is empty: " + schematic.isEmpty());
     * }
     * }</pre>
     *
     * @return this schematic
     */
    IMappetSchematic clear();

    /**
     * Checks whether a schematic file with the given name exists.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var schematic = c.getWorld().createSchematic();
     *
     *     if (schematic.exists("arena"))
     *     {
     *         schematic.loadFromFile("arena").place(0, 64, 0);
     *     }
     * }
     * }</pre>
     *
     * @param name schematic file name
     * @return true if the schematic file exists
     */
    boolean exists(String name);
}
