package mchorse.mappet.items;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.collection.DefaultedList;

/** Item inventory persisted in the item stack's NBT. */
public class ItemStackInventory implements Inventory
{
    public static final String TAG = "MappetInventory";

    private final ItemStack stack;
    private final DefaultedList<ItemStack> items;
    private final int maxStackSize;

    public ItemStackInventory(ItemStack stack, int size, int maxStackSize)
    {
        this.stack = stack;
        this.maxStackSize = Math.max(1, Math.min(64, maxStackSize));
        this.items = DefaultedList.ofSize(Math.max(1, Math.min(54, size)), ItemStack.EMPTY);
        this.read();
    }

    private void read()
    {
        NbtCompound tag = this.stack.getNbt();

        if (tag == null || !tag.contains(TAG, NbtElement.LIST_TYPE))
        {
            return;
        }

        NbtList list = tag.getList(TAG, NbtElement.COMPOUND_TYPE);

        for (int i = 0; i < list.size(); i++)
        {
            NbtCompound entry = list.getCompound(i);
            int slot = entry.getByte("Slot") & 255;

            if (slot < this.items.size())
            {
                ItemStack item = ItemStack.fromNbt(entry);

                if (!item.isEmpty())
                {
                    this.items.set(slot, item);
                }
            }
        }
    }

    private void write()
    {
        NbtList list = new NbtList();

        for (int i = 0; i < this.items.size(); i++)
        {
            ItemStack item = this.items.get(i);

            if (!item.isEmpty())
            {
                NbtCompound entry = item.writeNbt(new NbtCompound());

                entry.putByte("Slot", (byte) i);
                list.add(entry);
            }
        }

        this.stack.getOrCreateNbt().put(TAG, list);
    }

    @Override
    public int size()
    {
        return this.items.size();
    }

    @Override
    public boolean isEmpty()
    {
        for (ItemStack stack : this.items)
        {
            if (!stack.isEmpty())
            {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getStack(int slot)
    {
        return slot < 0 || slot >= this.items.size() ? ItemStack.EMPTY : this.items.get(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount)
    {
        if (slot < 0 || slot >= this.items.size())
        {
            return ItemStack.EMPTY;
        }

        ItemStack stack = this.items.get(slot);

        if (stack.isEmpty())
        {
            return ItemStack.EMPTY;
        }

        if (stack.getCount() <= amount)
        {
            this.items.set(slot, ItemStack.EMPTY);
            this.markDirty();
            return stack;
        }

        ItemStack split = stack.split(amount);
        this.markDirty();
        return split;
    }

    @Override
    public ItemStack removeStack(int slot)
    {
        if (slot < 0 || slot >= this.items.size())
        {
            return ItemStack.EMPTY;
        }

        ItemStack stack = this.items.get(slot);

        this.items.set(slot, ItemStack.EMPTY);
        this.markDirty();
        return stack;
    }

    @Override
    public void setStack(int slot, ItemStack stack)
    {
        if (slot < 0 || slot >= this.items.size())
        {
            return;
        }

        this.items.set(slot, stack == null ? ItemStack.EMPTY : stack);
        this.markDirty();
    }

    @Override
    public int getMaxCountPerStack()
    {
        return this.maxStackSize;
    }

    @Override
    public void markDirty()
    {
        this.write();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player)
    {
        return true;
    }

    @Override
    public void clear()
    {
        this.items.clear();
        this.markDirty();
    }
}
