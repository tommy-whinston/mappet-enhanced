package mchorse.mappet.api.scripts.code.items;

import mchorse.mappet.api.scripts.user.items.IScriptInventory;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.utils.MappetText;
import net.minecraft.block.entity.LockableContainerBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Nameable;

public class ScriptInventory implements IScriptInventory
{
    private final Inventory inventory;

    public ScriptInventory(Inventory inventory)
    {
        this.inventory = inventory;
    }

    @Override public Inventory getMinecraftInventory() { return this.inventory; }
    @Override public boolean isEmpty() { return this.inventory.isEmpty(); }
    @Override public int size() { return this.inventory.size(); }
    @Override
    public IScriptItemStack getStack(int index)
    {
        if (index < 0 || index >= this.size())
        {
            return ScriptItemStack.EMPTY;
        }

        ItemStack stack = this.inventory.getStack(index);

        return stack.isEmpty() ? ScriptItemStack.EMPTY : ScriptItemStack.create(stack.copy());
    }

    @Override
    public IScriptItemStack removeStack(int index)
    {
        if (index < 0 || index >= this.size())
        {
            return ScriptItemStack.EMPTY;
        }

        return ScriptItemStack.create(this.inventory.removeStack(index));
    }

    @Override
    public void setStack(int index, IScriptItemStack stack)
    {
        if (index >= 0 && index < this.size())
        {
            ItemStack itemStack = stack == null ? ItemStack.EMPTY : stack.getMinecraftItemStack().copy();

            this.inventory.setStack(index, itemStack);
            this.inventory.markDirty();
        }
    }

    @Override public void clear() { this.inventory.clear(); this.inventory.markDirty(); }

    @Override
    public String getName()
    {
        return this.inventory instanceof Nameable nameable ? nameable.getName().getString() : "container";
    }

    @Override
    public boolean hasCustomName()
    {
        return this.inventory instanceof Nameable nameable && nameable.hasCustomName();
    }

    @Override
    public void setName(String name)
    {
        if (this.inventory instanceof LockableContainerBlockEntity container)
        {
            container.setCustomName(MappetText.literal(name));
            container.markDirty();
        }
    }
}
