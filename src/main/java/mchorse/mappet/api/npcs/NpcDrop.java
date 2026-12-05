package mchorse.mappet.api.npcs;

import mchorse.mclib.utils.MathUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.compat.INBTSerializable;

public class NpcDrop implements INBTSerializable<NbtCompound>
{
    public ItemStack stack = ItemStack.EMPTY;
    public float chance = 1F;

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.put("Stack", this.stack.writeNbt(new NbtCompound()));
        tag.putFloat("Chance", this.chance);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        if (tag.contains("Stack"))
        {
            this.stack = ItemStack.fromNbt(tag.getCompound("Stack"));
        }

        if (tag.contains("Chance"))
        {
            this.chance = MathUtils.clamp(tag.getFloat("Chance"), 0, 1);
        }
    }
}
