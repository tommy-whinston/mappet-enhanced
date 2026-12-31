package mchorse.mappet.api.scripts.user.blocks;

import mchorse.mappet.api.scripts.user.IScriptWorld;
import net.minecraft.block.BlockState;

import java.util.Map;

/**
 * Scripted block state.
 *
 * <p>This interface represents a block state that can be used
 * to compare or place into the world. You can use {@link mchorse.mappet.api.scripts.user.factory.IScriptFactory#createBlockState(String, int)}
 * to query for comparison.</p>
 *
 * <pre>{@code
 *    var andesite = mappet.createBlockState("minecraft:stone", 5);
 *
 *    function main(c)
 *    {
 *        if (c.getWorld().getBlock(214, 3, 511).isSame(andesite))
 *        {
 *            c.getSubject().send("Block at (214, 3, 511) is indeed andesite!");
 *        }
 *    }
 * }</pre>
 */
public interface IScriptBlockState
{
    /**
     * Get MinecraftClient block state instance. <b>BEWARE:</b> you need to know the MCP
     * mappings in order to directly call methods on this instance!
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *     var minecraftState = state.getMinecraftBlockState();
     *
     *     c.send("Minecraft block state: " + minecraftState);
     * }
     * }</pre>
     *
     * @return underlying Minecraft block state
     */
    public BlockState getMinecraftBlockState();

    /**
     * Get block's ID like <code>minecraft:stone</code>.
     *
     * <pre>{@code
     *    var block = c.getWorld().getBlock(214, 3, 511);
     *
     *    c.getSubject().send("Block at (214, 3, 511) is " + block.getBlockId());
     * }</pre>
     */
    public String getBlockId();

    /**
     * Get the state index (meta) of this state in the block's state list.
     * For blocks without properties it is between 0 and 15, but blocks with
     * properties (including custom blocks) can have many more states.
     * Prefer comparing individual properties via {@link #getState(String)} or
     * {@link #isSameState(IScriptBlockState, String...)}.
     *
     * <pre>{@code
     *    var andesite = mappet.createBlockState("minecraft:stone", 5);
     *
     *    // This will print "Andesite's meta is 5"
     *    c.getSubject().send("Andesite's meta is " + andesite.getMeta());
     * }</pre>
     */
    public int getMeta();

    /**
     * Get the ID of the custom block from the block editor, or null for
     * regular (non-custom) blocks.
     *
     * <pre>{@code
     *    var state = c.getWorld().getBlock(x, y, z);
     *
     *    if (state.getCustomId() === "demo_lamp")
     *    {
     *        c.send("This is the demo lamp block");
     *    }
     * }</pre>
     */
    public String getCustomId();

    /**
     * Get the form name of this block: {@code full}, {@code stairs}, {@code slab},
     * {@code door} and so on. Regular full blocks return {@code full}.
     *
     * <pre>{@code
     *    var state = c.getWorld().getBlock(x, y, z);
     *
     *    c.send("Form: " + state.getForm());
     * }</pre>
     */
    public String getForm();

    /**
     * Create a copy of this block state with the given property changed.
     * Returns this state unchanged when the property or value is invalid.
     *
     * <pre>{@code
     *    var state = c.getWorld().getBlock(x, y, z);
     *    var next = state.withState("lit", "true").withState("level", "3");
     *
     *    c.getWorld().setBlock(next, x, y, z);
     * }</pre>
     */
    public IScriptBlockState withState(String property, String value);

    /**
     * Create a copy of this block state with several properties changed.
     * Invalid properties or values are ignored.
     *
     * <pre>{@code
     *    var state = mappet.createBlockState("minecraft:oak_stairs");
     *    var flipped = state.withStates({facing: "east", half: "top"});
     * }</pre>
     */
    public IScriptBlockState withStates(Map<String, Object> states);

    /**
     * Get the block's facing direction, or null when the block has no facing
     * property. Facing blocks with properties (stairs, doors, custom blocks
     * with player rotation, etc.) return "north", "south", "east", "west",
     * or "up"/"down" for full 3D facing.
     *
     * <pre>{@code
     *    var facing = c.getBlockState().getFacing();
     *
     *    if (facing !== null)
     *    {
     *        c.send("Block faces " + facing);
     *    }
     * }</pre>
     */
    public String getFacing();

    /**
     * Create a copy of this block state with the facing direction changed.
     * Returns this state unchanged when the block has no facing property or
     * the direction is invalid.
     *
     * <pre>{@code
     *    var leaves = mappet.createBlockState("mod:birch_big_stick")
     *        .setFacing(c.getBlockState().getFacing());
     *
     *    c.getWorld().setBlock(leaves, pos.x, pos.y + 1, pos.z);
     * }</pre>
     */
    public IScriptBlockState setFacing(String facing);

    /**
     * Get value of a state property by name, or null when the property is missing.
     *
     * <pre>{@code
     *    var state = c.getWorld().getBlock(x, y, z);
     *
     *    if (state.getState("lit") === "true")
     *    {
     *        c.send("Lamp is on!");
     *    }
     * }</pre>
     */
    public String getState(String property);

    /**
     * Get all state properties of this block state as a map of name to value.
     *
     * <pre>{@code
     *    var states = c.getWorld().getBlock(x, y, z).getStates();
     *
     *    c.send("lit = " + states.get("lit") + ", level = " + states.get("level"));
     * }</pre>
     */
    public Map<String, String> getStates();

    /**
     * Check whether this block state has the given property with the given value.
     *
     * <pre>{@code
     *    var state = c.getWorld().getBlock(x, y, z);
     *
     *    if (state.hasState("lit", "true"))
     *    {
     *        c.send("Lamp is on!");
     *    }
     * }</pre>
     */
    public boolean hasState(String property, String value);

    /**
     * Check whether this block state has the same block and the same values of
     * the given properties. When no properties are given, compares the whole state.
     *
     * <pre>{@code
     *    var state = c.getWorld().getBlock(x, y, z);
     *    var lamp = mappet.createBlockState("mappet:custom/demo_lamp[lit=true,color=green,level=3]");
     *
     *    // Compares only lit and color, ignoring level
     *    if (state.isSameState(lamp, "lit", "color"))
     *    {
     *        c.send("Lamp is on and green");
     *    }
     * }</pre>
     */
    public boolean isSameState(IScriptBlockState state, String... properties);

    /**
     * Check whether this block state is same as given block state.
     *
     * <pre>{@code
     *    var andesite = mappet.createBlockState("minecraft:stone", 5);
     *
     *    if (c.getWorld().getBlock(214, 3, 511).isSame(andesite))
     *    {
     *        c.getSubject().send("Block at (214, 3, 511) is indeed andesite!");
     *    }
     * }</pre>
     */
    public boolean isSame(IScriptBlockState state);

    /**
     * Check whether given block state has the same block, but
     * not necessarily the same meta value.
     *
     * <pre>{@code
     *    var andesite = mappet.createBlockState("minecraft:stone", 5);
     *    var stone = mappet.createBlockState("minecraft:stone", 0);
     *
     *    // This will print true
     *    c.getSubject().send(stone.isSameBlock(andesite));
     * }</pre>
     */
    public boolean isSameBlock(IScriptBlockState state);

    /**
     * Check whether given block state is occupying a full block entirely,
     * rather than being see through or not full (1, 1, 1) block space.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *
     *     if (state.isOpaque())
     *     {
     *         c.send("This is a full opaque block");
     *     }
     * }
     * }</pre>
     *
     * @return true if the block occupies a full opaque block
     */
    public boolean isOpaque();

    /**
     * Check whether given block state has collision boxes. MinecraftClient's block
     * state code requires a world instance and block coordinates to be passed,
     * because collision box can be different depending on the place in the world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var x = 100, y = 64, z = 100;
     *     var state = c.getWorld().getBlock(x, y, z);
     *
     *     if (state.hasCollision(c.getWorld(), x, y, z))
     *     {
     *         c.send("Block at (" + x + ", " + y + ", " + z + ") has collision");
     *     }
     * }
     * }</pre>
     *
     * @param world world used to evaluate the collision shape
     * @param x block X coordinate
     * @param y block Y coordinate
     * @param z block Z coordinate
     * @return true if the block has collision at the given position
     */
    public boolean hasCollision(IScriptWorld world, int x, int y, int z);

    /**
     * Check whether given block state is air.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *
     *     if (state.isAir())
     *     {
     *         c.send("There is only air at (100, 64, 100)");
     *     }
     * }
     * }</pre>
     *
     * @return true if the block is air
     */
    public boolean isAir();
}