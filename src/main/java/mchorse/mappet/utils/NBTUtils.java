package mchorse.mappet.utils;

import mchorse.mappet.common.ScriptedItemProps;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.AbstractNbtNumber;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.Set;

public class NBTUtils
{
    public static BlockPos blockPosFrom(NbtElement base)
    {
        if (base instanceof NbtList && ((NbtList) base).size() >= 3)
        {
            NbtList list = (NbtList) base;
            NbtElement x = list.get(0);
            NbtElement y = list.get(1);
            NbtElement z = list.get(2);

            if (x instanceof AbstractNbtNumber && y instanceof AbstractNbtNumber && z instanceof AbstractNbtNumber)
            {
                return new BlockPos(((AbstractNbtNumber) x).intValue(), ((AbstractNbtNumber) y).intValue(), ((AbstractNbtNumber) z).intValue());
            }
        }

        return null;
    }

    public static NbtElement blockPosTo(BlockPos pos)
    {
        NbtList list = new NbtList();

        list.add(NbtInt.of(pos.getX()));
        list.add(NbtInt.of(pos.getY()));
        list.add(NbtInt.of(pos.getZ()));

        return list;
    }

    public static Vec3d vec3dFrom(NbtElement base)
    {
        if (base instanceof NbtList && ((NbtList) base).size() >= 3)
        {
            NbtList list = (NbtList) base;
            NbtElement x = list.get(0);
            NbtElement y = list.get(1);
            NbtElement z = list.get(2);

            if (x instanceof AbstractNbtNumber && y instanceof AbstractNbtNumber && z instanceof AbstractNbtNumber)
            {
                return new Vec3d(((AbstractNbtNumber) x).doubleValue(), ((AbstractNbtNumber) y).doubleValue(), ((AbstractNbtNumber) z).doubleValue());
            }
        }

        return null;
    }

    public static NbtElement vec3dTo(Vec3d vec)
    {
        NbtList list = new NbtList();

        list.add(NbtDouble.of(vec.x));
        list.add(NbtDouble.of(vec.y));
        list.add(NbtDouble.of(vec.z));

        return list;
    }

    public static String[] getStringArray(NbtList list)
    {
        String[] array = new String[list.size()];

        for (int i = 0; i < list.size(); i++)
        {
            array[i] = list.getString(i);
        }

        return array;
    }

    public static void writeStringList(NbtList list, Set<String> set)
    {
        set.stream().forEach(string -> list.add(NbtString.of(string)));
    }

    public static boolean saveScriptedItemProps(ItemStack stack, NbtCompound tag)
    {
        if (stack.getItem().equals(Items.AIR))
        {
            return false;
        }

        if (!stack.hasNbt())
        {
            stack.setNbt(new NbtCompound());
        }

        if (stack.hasNbt())
        {
            stack.getNbt().put("ScriptedItem", tag);

            return true;
        }

        return false;
    }

    /* Cheap presence check for the per-tick hot path: returns false for any
     * non-scripted item without allocating a ScriptedItemProps instance. */
    public static boolean hasScriptedItemProps(ItemStack stack)
    {
        return !stack.getItem().equals(Items.AIR) && stack.hasNbt() && stack.getNbt().contains("ScriptedItem");
    }

    public static ScriptedItemProps getScriptedItemProps(ItemStack stack)
    {
        if (stack.getItem().equals(Items.AIR))
        {
            return null;
        }

        if (stack.hasNbt())
        {
            NbtCompound tag = stack.getNbt();

            if (tag.contains("ScriptedItem"))
            {
                return new ScriptedItemProps(tag.getCompound("ScriptedItem"));
            }
        }

        return new ScriptedItemProps();
    }

    public static void setScriptedItemProps(ItemStack itemStack, ScriptedItemProps props)
    {
        NbtCompound compound = itemStack.getNbt();

        // Ensure the ItemStack has a NbtCompound
        if (compound == null)
        {
            compound = new NbtCompound();
            itemStack.setNbt(compound);
        }

        // Write the ScriptedItemProps to the NbtCompound
        compound.put("ScriptedItem", props.toNBT());
    }
}