package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptItemStack;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.items.IScriptItem;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public class ClientScriptItemStack implements IScriptItemStack
{
    private final ItemStack stack;

    public ClientScriptItemStack(ItemStack stack)
    {
        this.stack = stack == null ? ItemStack.EMPTY : stack;
    }

    @Override
    public ItemStack getMinecraftItemStack()
    {
        return this.stack;
    }

    @Override
    public IScriptItem getItem()
    {
        return new ClientScriptItem(this.stack.getItem());
    }

    @Override
    public String getDisplayName()
    {
        return this.stack.getName().getString();
    }

    @Override
    public int getCount()
    {
        return this.stack.getCount();
    }

    @Override
    public int getMaxCount()
    {
        return this.stack.getMaxCount();
    }

    @Override
    public int getMeta()
    {
        return this.stack.getDamage();
    }

    @Override
    public int getMaxDamage()
    {
        return this.stack.getMaxDamage();
    }

    @Override
    public boolean isEmpty()
    {
        return this.stack.isEmpty();
    }

    @Override
    public boolean isDamageable()
    {
        return this.stack.isDamageable();
    }

    @Override
    public boolean isUnbreakable()
    {
        NbtCompound tag = this.stack.getNbt();

        return tag != null && tag.getBoolean("Unbreakable");
    }

    @Override
    public int getRepairCost()
    {
        return this.stack.getRepairCost();
    }

    @Override
    public INBTCompound getData()
    {
        NbtCompound tag = this.stack.getNbt();

        return new ScriptNBTCompound(tag == null ? new NbtCompound() : tag.copy());
    }
}
