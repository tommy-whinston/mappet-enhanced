package mchorse.mappet.compat;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import java.util.Map;
import java.util.WeakHashMap;

public final class BlockEntityData
{
    private static final Map<BlockEntity, NbtCompound> DATA = java.util.Collections.synchronizedMap(new WeakHashMap<>());
    private BlockEntityData() {}
    public static NbtCompound get(BlockEntity blockEntity) { return DATA.computeIfAbsent(blockEntity, ignored -> new NbtCompound()); }
}
