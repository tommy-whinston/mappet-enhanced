package mchorse.mappet.api.scripts.user.mappet;

import mchorse.mappet.api.scripts.user.data.ScriptVector;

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
     * Places schematic's blocks into the world and optionally spawns stored entities.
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

    /** Whether the schematic was loaded successfully and has valid dimensions. */
    boolean isValid();

    /** Returns a new rotated copy of this schematic. */
    IMappetSchematic rotate(int quarterTurns);

    /**
     * Returns a new mirrored copy of this schematic.
     *
     * @param axis {@code "left_right"}/{@code "x"} or {@code "front_back"}/{@code "z"}
     */
    IMappetSchematic mirror(String axis);

    /** Width of the schematic (X axis). */
    int getWidth();

    /** Height of the schematic (Y axis). */
    int getHeight();

    /** Length of the schematic (Z axis). */
    int getLength();

    /** Size of the schematic as (width, height, length). */
    ScriptVector getSize();

    /** Total number of block positions in the schematic. */
    int getBlockCount();

    /** Whether the schematic has no non-air blocks. */
    boolean isEmpty();

    /** Clears all blocks, block entities and entities. */
    IMappetSchematic clear();

    /** Checks whether a schematic file with the given name exists. */
    boolean exists(String name);
}
