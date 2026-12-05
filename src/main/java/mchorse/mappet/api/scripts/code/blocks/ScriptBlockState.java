package mchorse.mappet.api.scripts.code.blocks;

import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class ScriptBlockState implements IScriptBlockState
{
    public static ScriptBlockState AIR = new ScriptBlockState(Blocks.AIR.getDefaultState());
    public static BlockPos.Mutable BLOCK_POS = new BlockPos.Mutable();

    private BlockState state;

    public static IScriptBlockState create(BlockState state)
    {
        if (state == Blocks.AIR.getDefaultState() || state == null)
        {
            return AIR;
        }

        return new ScriptBlockState(state);
    }

    private ScriptBlockState(BlockState state)
    {
        this.state = state;
    }

    @Override
    public BlockState getMinecraftBlockState()
    {
        return this.state;
    }

    @Override
    public int getMeta()
    {
        return this.state.getBlock().getStateManager().getStates().indexOf(this.state);
    }

    @Override
    public String getBlockId()
    {
        Identifier rl = net.minecraft.registry.Registries.BLOCK.getId(this.state.getBlock());

        return rl == null ? "" : rl.toString();
    }

    @Override
    public boolean isSame(IScriptBlockState state)
    {
        ScriptBlockState otherState = (ScriptBlockState) state;
        return this.state.getBlock() == otherState.state.getBlock() && this.getMeta() == otherState.getMeta();
    }

    @Override
    public boolean isSameBlock(IScriptBlockState state)
    {
        return this.state.getBlock() == ((ScriptBlockState) state).state.getBlock();
    }

    @Override
    public boolean isOpaque()
    {
        return this.state.isOpaque();
    }

    @Override
    public boolean hasCollision(IScriptWorld world, int x, int y, int z)
    {
        return !this.state.getCollisionShape(world.getMinecraftWorld(), BLOCK_POS.set(x, y, z)).isEmpty();
    }

    @Override
    public boolean isAir()
    {
        return this.state.getBlock() == Blocks.AIR;
    }
}