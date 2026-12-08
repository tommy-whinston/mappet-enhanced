package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptBlockState;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;

public class ClientScriptBlockState implements IScriptBlockState
{
    private final BlockState state;
    private final int meta;

    public ClientScriptBlockState(BlockState state)
    {
        this.state = state;
        this.meta = state.getBlock().getStateManager().getStates().indexOf(state);
    }

    @Override
    public BlockState getMinecraftBlockState()
    {
        return this.state;
    }

    @Override
    public String getBlockId()
    {
        return Registries.BLOCK.getId(this.state.getBlock()).toString();
    }

    @Override
    public int getMeta()
    {
        return this.meta;
    }

    @Override
    public boolean isSame(IScriptBlockState state)
    {
        return state != null
                && this.state.getBlock() == state.getMinecraftBlockState().getBlock()
                && this.meta == state.getMeta();
    }

    @Override
    public boolean isSameBlock(IScriptBlockState state)
    {
        return state != null && this.state.getBlock() == state.getMinecraftBlockState().getBlock();
    }

    @Override
    public boolean isOpaque()
    {
        return this.state.isOpaque();
    }

    @Override
    public boolean hasCollision(IScriptWorld world, int x, int y, int z)
    {
        return world != null
                && !this.state.getCollisionShape(world.getMinecraftWorld(), new BlockPos(x, y, z)).isEmpty();
    }

    @Override
    public boolean isAir()
    {
        return this.state.isAir();
    }
}
