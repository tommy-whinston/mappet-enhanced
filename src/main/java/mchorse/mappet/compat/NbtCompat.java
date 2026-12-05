package mchorse.mappet.compat;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

/** Expression-friendly NBT helpers for APIs that stopped returning their tag. */
public final class NbtCompat
{
    private NbtCompat() {}

    public static NbtCompound write(ItemStack stack)
    {
        return stack.writeNbt(new NbtCompound());
    }

    public static NbtCompound write(BlockEntity blockEntity)
    {
        return blockEntity.createNbt();
    }

    public static NbtCompound write(Entity entity)
    {
        NbtCompound tag = new NbtCompound();
        entity.writeNbt(tag);
        return tag;
    }
}
