package mchorse.mappet.api.scripts.client.user;

import net.minecraft.block.BlockState;

import java.util.Map;

/**
 * Client-safe view of a block state.
 *
 * <p>Obtained from {@link IScriptWorld#getBlock(int, int, int)} or created with
 * {@link IScriptWorld#createBlockState(String)}. Property changes return copies
 * that can be applied locally with
 * {@link IScriptWorld#setBlock(IScriptBlockState, int, int, int)}.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var world = c.getWorld();
 *     var state = world.getBlock(100, 64, 100);
 *
 *     c.send("Block at (100, 64, 100): " + state.getBlockId() + ", facing: " + state.getFacing());
 *
 *     // Create a configured stairs state and place it locally
 *     var stairs = world.createBlockState("minecraft:oak_stairs");
 *     var oriented = stairs.setFacing("east").withState("half", "top");
 *
 *     world.setBlock(oriented, 100, 64, 100);
 *
 *     var placed = world.getBlock(100, 64, 100);
 *
 *     c.send("Placed " + placed.getBlockId() + " facing " + placed.getFacing() + ", half: " + placed.getState("half"));
 * }
 * }</pre>
 */
public interface IScriptBlockState
{
    /**
     * Direct Minecraft block state. <b>BEWARE:</b> you need to know the Yarn
     * mappings in order to call methods on this instance directly.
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
     */
    BlockState getMinecraftBlockState();

    /**
     * Block registry ID, e.g. {@code minecraft:stone}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *
     *     c.send("Block at (100, 64, 100) is " + state.getBlockId());
     * }
     * }</pre>
     */
    String getBlockId();

    /**
     * State index in the block's state list (can exceed 15 for blocks with properties).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *
     *     c.send("Block state index: " + state.getMeta());
     * }
     * }</pre>
     */
    int getMeta();

    /**
     * Custom block editor ID, or null for non-custom blocks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *     var customId = state.getCustomId();
     *
     *     if (customId !== null)
     *     {
     *         c.send("This is a custom block: " + customId);
     *     }
     * }
     * }</pre>
     */
    String getCustomId();

    /**
     * Block form name: full, stairs, slab, door, etc.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *
     *     c.send("Block form: " + state.getForm());
     * }
     * }</pre>
     */
    String getForm();

    /**
     * Copy of this state with one property changed; returns this state when invalid.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *     var next = state.withState("lit", "true");
     *
     *     c.getWorld().setBlock(next, 100, 64, 100);
     * }
     * }</pre>
     */
    IScriptBlockState withState(String property, String value);

    /**
     * Copy of this state with several properties changed; invalid entries are ignored.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *     var changed = state.withStates({facing: "east", half: "top"});
     *
     *     c.getWorld().setBlock(changed, 100, 64, 100);
     * }
     * }</pre>
     */
    IScriptBlockState withStates(Map<String, Object> states);

    /**
     * Block facing direction ("north", "east", "south", "west", "up", "down"), or null when the block has no facing property.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var facing = c.getWorld().getBlock(100, 64, 100).getFacing();
     *
     *     if (facing !== null)
     *     {
     *         c.send("Block faces " + facing);
     *     }
     * }
     * }</pre>
     */
    String getFacing();

    /**
     * Copy of this state with the facing direction changed; returns this state when invalid.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *     var rotated = state.setFacing("north");
     *
     *     c.getWorld().setBlock(rotated, 100, 64, 100);
     * }
     * }</pre>
     */
    IScriptBlockState setFacing(String facing);

    /**
     * Value of the given property, or null when the property is missing.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var lit = c.getWorld().getBlock(100, 64, 100).getState("lit");
     *
     *     if (lit === "true")
     *     {
     *         c.send("The lamp is lit!");
     *     }
     * }
     * }</pre>
     */
    String getState(String property);

    /**
     * All state properties as a name to value map.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getWorld().getBlock(100, 64, 100).getStates();
     *
     *     for each (var key in states.keySet())
     *     {
     *         c.send(key + " = " + states.get(key));
     *     }
     * }
     * }</pre>
     */
    Map<String, String> getStates();

    /**
     * Whether the given property has the given value.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *
     *     if (state.hasState("lit", "true"))
     *     {
     *         c.send("The lamp is lit!");
     *     }
     * }
     * }</pre>
     */
    boolean hasState(String property, String value);

    /**
     * Whether both states have the same block and values of the listed properties.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *     var stairs = c.getWorld().createBlockState("minecraft:oak_stairs");
     *
     *     if (state.isSameState(stairs, "facing", "half"))
     *     {
     *         c.send("Stairs match the block's facing and half");
     *     }
     * }
     * }</pre>
     */
    boolean isSameState(IScriptBlockState state, String... properties);

    /**
     * Whether this state is exactly the same as another state.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *     var stone = c.getWorld().createBlockState("minecraft:stone");
     *
     *     c.send("Is stone: " + state.isSame(stone));
     * }
     * }</pre>
     */
    boolean isSame(IScriptBlockState state);

    /**
     * Whether both states use the same block, ignoring meta.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *     var stone = c.getWorld().createBlockState("minecraft:stone");
     *
     *     c.send("Is any stone variant: " + state.isSameBlock(stone));
     * }
     * }</pre>
     */
    boolean isSameBlock(IScriptBlockState state);

    /**
     * Whether this block state is opaque (occupies a full block and blocks light).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *
     *     c.send("Opaque: " + state.isOpaque());
     * }
     * }</pre>
     */
    boolean isOpaque();

    /**
     * Whether this block state has a collision shape at the given position in the
     * given world. The world and coordinates are needed because some blocks have
     * position-dependent collision shapes.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var x = 100, y = 64, z = 100;
     *     var state = c.getWorld().getBlock(x, y, z);
     *
     *     c.send("Has collision: " + state.hasCollision(c.getWorld(), x, y, z));
     * }
     * }</pre>
     */
    boolean hasCollision(IScriptWorld world, int x, int y, int z);

    /**
     * Whether this block state is air.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = c.getWorld().getBlock(100, 64, 100);
     *
     *     if (state.isAir())
     *     {
     *         c.send("There is nothing at (100, 64, 100)");
     *     }
     * }
     * }</pre>
     */
    boolean isAir();
}
