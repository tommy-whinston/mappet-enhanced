package mchorse.mappet.api.scripts.client.user;

import net.minecraft.block.BlockState;

import java.util.Map;

/**
 * Client-safe view of a block state.
 */
public interface IScriptBlockState
{
    /** Direct Minecraft block state. */
    BlockState getMinecraftBlockState();

    /** Block registry ID, e.g. {@code minecraft:stone}. */
    String getBlockId();

    /** State index in the block's state list (can exceed 15 for blocks with properties). */
    int getMeta();

    /** Custom block editor ID, or null for non-custom blocks. */
    String getCustomId();

    /** Block form name: full, stairs, slab, door, etc. */
    String getForm();

    /** Copy of this state with one property changed; returns this state when invalid. */
    IScriptBlockState withState(String property, String value);

    /** Copy of this state with several properties changed; invalid entries are ignored. */
    IScriptBlockState withStates(Map<String, Object> states);

    /** Block facing direction ("north", "east", "south", "west", "up", "down"), or null when the block has no facing property. */
    String getFacing();

    /** Copy of this state with the facing direction changed; returns this state when invalid. */
    IScriptBlockState setFacing(String facing);

    /** Value of the given property, or null when the property is missing. */
    String getState(String property);

    /** All state properties as a name to value map. */
    Map<String, String> getStates();

    /** Whether the given property has the given value. */
    boolean hasState(String property, String value);

    /** Whether both states have the same block and values of the listed properties. */
    boolean isSameState(IScriptBlockState state, String... properties);

    /** Whether this state is exactly the same as another state. */
    boolean isSame(IScriptBlockState state);

    /** Whether both states use the same block, ignoring meta. */
    boolean isSameBlock(IScriptBlockState state);

    boolean isOpaque();

    boolean hasCollision(IScriptWorld world, int x, int y, int z);

    boolean isAir();
}
