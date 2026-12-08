package mchorse.mappet.api.scripts.client.user;

import net.minecraft.block.BlockState;

/**
 * Client-safe view of a block state.
 */
public interface IScriptBlockState
{
    /** Direct Minecraft block state. */
    BlockState getMinecraftBlockState();

    /** Block registry ID, e.g. {@code minecraft:stone}. */
    String getBlockId();

    /** Block state meta/index. */
    int getMeta();

    /** Whether this state is exactly the same as another state. */
    boolean isSame(IScriptBlockState state);

    /** Whether both states use the same block, ignoring meta. */
    boolean isSameBlock(IScriptBlockState state);

    boolean isOpaque();

    boolean hasCollision(IScriptWorld world, int x, int y, int z);

    boolean isAir();
}
