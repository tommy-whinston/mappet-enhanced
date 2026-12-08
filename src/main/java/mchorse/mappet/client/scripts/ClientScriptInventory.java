package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptInventory;
import mchorse.mappet.api.scripts.client.user.IScriptItemStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;

public class ClientScriptInventory implements IScriptInventory
{
    private final Inventory inventory;

    public ClientScriptInventory(Inventory inventory)
    {
        this.inventory = inventory;
    }

    @Override
    public Inventory getMinecraftInventory()
    {
        return this.inventory;
    }

    @Override
    public boolean isEmpty()
    {
        return this.inventory.isEmpty();
    }

    @Override
    public int size()
    {
        return this.inventory.size();
    }

    @Override
    public IScriptItemStack getStack(int index)
    {
        if (index < 0 || index >= this.inventory.size())
        {
            return new ClientScriptItemStack(null);
        }

        return new ClientScriptItemStack(this.inventory.getStack(index));
    }

    @Override
    public IScriptItemStack removeStack(int index)
    {
        if (index < 0 || index >= this.inventory.size())
        {
            return new ClientScriptItemStack(null);
        }

        return new ClientScriptItemStack(this.inventory.removeStack(index));
    }

    @Override
    public void setStack(int index, IScriptItemStack stack)
    {
        if (index < 0 || index >= this.inventory.size())
        {
            return;
        }

        ItemStack itemStack = stack == null ? ItemStack.EMPTY : stack.getMinecraftItemStack();

        this.inventory.setStack(index, itemStack);
    }

    @Override
    public void clear()
    {
        this.inventory.clear();
    }

    @Override
    public String getName()
    {
        return this.inventory instanceof PlayerInventory player ? player.getName().getString() : "Inventory";
    }
}
