package mchorse.mappet.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Allows rebuilding a block's state schema at runtime. */
@Mixin(Block.class)
public interface BlockStateManagerAccessor
{
    @Mutable
    @Accessor("stateManager")
    void mappet$setStateManager(StateManager<Block, BlockState> stateManager);
}
