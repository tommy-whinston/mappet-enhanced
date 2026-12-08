package mchorse.mappet.api.scripts.code.blocks;

import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.IdentityHashMap;
import java.util.Map;

public class ScriptBlockState implements IScriptBlockState
{
    private static final Map<BlockState, ScriptBlockState> CACHE = new IdentityHashMap<BlockState, ScriptBlockState>();

    public static ScriptBlockState AIR = new ScriptBlockState(Blocks.AIR.getDefaultState());
    public static BlockPos.Mutable BLOCK_POS = new BlockPos.Mutable();

    private final BlockState state;
    private final int meta;
    private final String blockId;

    public static IScriptBlockState create(BlockState state)
    {
        if (state == null || state == Blocks.AIR.getDefaultState())
        {
            return AIR;
        }

        ScriptBlockState cached = CACHE.get(state);

        if (cached == null)
        {
            cached = new ScriptBlockState(state);
            CACHE.put(state, cached);
        }

        return cached;
    }

    private ScriptBlockState(BlockState state)
    {
        this.state = state;
        this.meta = state.getBlock().getStateManager().getStates().indexOf(state);

        Identifier id = Registries.BLOCK.getId(state.getBlock());

        this.blockId = id == null ? "" : id.toString();
    }

    @Override
    public BlockState getMinecraftBlockState()
    {
        return this.state;
    }

    @Override
    public int getMeta()
    {
        return this.meta;
    }

    @Override
    public String getBlockId()
    {
        return this.blockId;
    }

    @Override
    public boolean isSame(IScriptBlockState state)
    {
        ScriptBlockState otherState = (ScriptBlockState) state;
        return this.state == otherState.state ||
                (this.state.getBlock() == otherState.state.getBlock() && this.meta == otherState.meta);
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