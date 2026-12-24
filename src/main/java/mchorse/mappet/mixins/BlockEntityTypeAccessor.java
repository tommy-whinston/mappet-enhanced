package mchorse.mappet.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

/** Lets runtime-registered blocks use the shared custom block entity type. */
@Mixin(BlockEntityType.class)
public interface BlockEntityTypeAccessor
{
    @Accessor("blocks")
    Set<Block> mappet$getBlocks();

    @Mutable
    @Accessor("blocks")
    void mappet$setBlocks(Set<Block> blocks);
}
