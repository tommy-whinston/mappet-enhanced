package mchorse.mappet.api.scripts.code.items;

import mchorse.mappet.api.scripts.user.items.IScriptInventory;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.utils.MappetText;
import net.minecraft.block.entity.LockableContainerBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.Nameable;

import java.util.ArrayList;
import java.util.List;

public class ScriptInventory implements IScriptInventory
{
    private final Inventory inventory;
    private final PlayerEntity owner;

    public ScriptInventory(Inventory inventory)
    {
        this(inventory, null);
    }

    public ScriptInventory(Inventory inventory, PlayerEntity owner)
    {
        this.inventory = inventory;
        this.owner = owner;
    }

    private void sync()
    {
        this.inventory.markDirty();

        if (this.owner != null && this.owner.currentScreenHandler != null)
        {
            this.owner.currentScreenHandler.sendContentUpdates();
        }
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

        ItemStack removed = this.inventory.removeStack(index);

        this.sync();

        return ScriptItemStack.create(removed);
    }

    @Override
    public void setStack(int index, IScriptItemStack stack)
    {
        if (index >= 0 && index < this.size())
        {
            ItemStack itemStack = stack == null ? ItemStack.EMPTY : stack.getMinecraftItemStack().copy();

            this.inventory.setStack(index, itemStack);
            this.sync();
        }
    }

    @Override
    public void clear()
    {
        this.inventory.clear();
        this.sync();
    }

    @Override
    public IScriptItemStack insert(IScriptItemStack stack)
    {
        if (stack == null || stack.isEmpty())
        {
            return ScriptItemStack.EMPTY;
        }

        ItemStack remaining = stack.getMinecraftItemStack().copy();
        int originalCount = remaining.getCount();
        boolean changed = false;

        if (this.inventory instanceof PlayerInventory playerInventory)
        {
            playerInventory.insertStack(remaining);
            changed = remaining.getCount() != originalCount;
        }
        else
        {
            int maxPerStack = Math.min(remaining.getMaxCount(), this.inventory.getMaxCountPerStack());

            for (int i = 0; i < this.size() && !remaining.isEmpty(); i++)
            {
                ItemStack current = this.inventory.getStack(i);

                if (!current.isEmpty() && ItemStack.canCombine(current, remaining) && current.getCount() < maxPerStack)
                {
                    int move = Math.min(remaining.getCount(), maxPerStack - current.getCount());

                    current.increment(move);
                    this.inventory.setStack(i, current);
                    remaining.decrement(move);
                    changed = true;
                }
            }

            for (int i = 0; i < this.size() && !remaining.isEmpty(); i++)
            {
                ItemStack current = this.inventory.getStack(i);

                if (current.isEmpty())
                {
                    int move = Math.min(remaining.getCount(), maxPerStack);
                    ItemStack placed = remaining.copy();

                    placed.setCount(move);
                    this.inventory.setStack(i, placed);
                    remaining.decrement(move);
                    changed = true;
                }
            }
        }

        if (changed)
        {
            this.sync();
        }

        return remaining.isEmpty() ? ScriptItemStack.EMPTY : ScriptItemStack.create(remaining);
    }

    @Override
    public int count(IScriptItemStack stack)
    {
        if (stack == null || stack.isEmpty())
        {
            return 0;
        }

        ItemStack target = stack.getMinecraftItemStack();
        int total = 0;

        for (int i = 0; i < this.size(); i++)
        {
            ItemStack current = this.inventory.getStack(i);

            if (!current.isEmpty() && ItemStack.canCombine(current, target))
            {
                total += current.getCount();
            }
        }

        return total;
    }

    @Override
    public int count(String itemId)
    {
        if (itemId == null || itemId.isEmpty())
        {
            return 0;
        }

        Identifier id = Identifier.tryParse(itemId);

        if (id == null)
        {
            return 0;
        }

        String normalized = id.toString();
        int total = 0;

        for (int i = 0; i < this.size(); i++)
        {
            ItemStack current = this.inventory.getStack(i);

            if (!current.isEmpty())
            {
                Identifier currentId = Registries.ITEM.getId(current.getItem());

                if (currentId != null && currentId.toString().equals(normalized))
                {
                    total += current.getCount();
                }
            }
        }

        return total;
    }

    @Override
    public int getStackCount(int index)
    {
        if (index < 0 || index >= this.size())
        {
            return 0;
        }

        ItemStack stack = this.inventory.getStack(index);

        return stack.isEmpty() ? 0 : stack.getCount();
    }

    @Override
    public boolean has(IScriptItemStack stack, int amount)
    {
        if (stack == null || stack.isEmpty())
        {
            return false;
        }

        if (amount <= 0)
        {
            return true;
        }

        return this.count(stack) >= amount;
    }

    @Override
    public int find(IScriptItemStack stack)
    {
        if (stack == null || stack.isEmpty())
        {
            return -1;
        }

        ItemStack target = stack.getMinecraftItemStack();

        for (int i = 0; i < this.size(); i++)
        {
            ItemStack current = this.inventory.getStack(i);

            if (!current.isEmpty() && ItemStack.canCombine(current, target))
            {
                return i;
            }
        }

        return -1;
    }

    @Override
    public IScriptItemStack remove(int index, int amount)
    {
        if (index < 0 || index >= this.size() || amount <= 0)
        {
            return ScriptItemStack.EMPTY;
        }

        ItemStack removed = this.inventory.removeStack(index, amount);

        if (removed.isEmpty())
        {
            return ScriptItemStack.EMPTY;
        }

        this.sync();

        return ScriptItemStack.create(removed);
    }

    @Override
    public IScriptItemStack remove(IScriptItemStack stack, int amount)
    {
        if (stack == null || stack.isEmpty() || amount <= 0)
        {
            return ScriptItemStack.EMPTY;
        }

        ItemStack target = stack.getMinecraftItemStack();
        int left = amount;
        int removedCount = 0;

        for (int i = 0; i < this.size() && left > 0; i++)
        {
            ItemStack current = this.inventory.getStack(i);

            if (!current.isEmpty() && ItemStack.canCombine(current, target))
            {
                int take = Math.min(left, current.getCount());
                ItemStack removed = this.inventory.removeStack(i, take);

                if (!removed.isEmpty())
                {
                    removedCount += removed.getCount();
                    left -= removed.getCount();
                }
            }
        }

        if (removedCount > 0)
        {
            this.sync();

            ItemStack result = target.copy();

            result.setCount(removedCount);

            return ScriptItemStack.create(result);
        }

        return ScriptItemStack.EMPTY;
    }

    @Override
    public int removeItem(String itemId, int amount)
    {
        if (itemId == null || itemId.isEmpty() || amount <= 0)
        {
            return 0;
        }

        Identifier id = Identifier.tryParse(itemId);

        if (id == null)
        {
            return 0;
        }

        String normalized = id.toString();
        int left = amount;
        int removedCount = 0;

        for (int i = 0; i < this.size() && left > 0; i++)
        {
            ItemStack current = this.inventory.getStack(i);

            if (current.isEmpty())
            {
                continue;
            }

            Identifier currentId = Registries.ITEM.getId(current.getItem());

            if (currentId != null && currentId.toString().equals(normalized))
            {
                int take = Math.min(left, current.getCount());
                ItemStack removed = this.inventory.removeStack(i, take);

                if (!removed.isEmpty())
                {
                    removedCount += removed.getCount();
                    left -= removed.getCount();
                }
            }
        }

        if (removedCount > 0)
        {
            this.sync();
        }

        return removedCount;
    }

    @Override
    public boolean swapSlots(int indexA, int indexB)
    {
        int size = this.size();

        if (indexA < 0 || indexA >= size || indexB < 0 || indexB >= size)
        {
            return false;
        }

        if (indexA == indexB)
        {
            return true;
        }

        ItemStack a = this.inventory.getStack(indexA).copy();
        ItemStack b = this.inventory.getStack(indexB).copy();

        this.inventory.setStack(indexA, b);
        this.inventory.setStack(indexB, a);
        this.sync();

        return true;
    }

    @Override
    public List<IScriptItemStack> getStacks()
    {
        List<IScriptItemStack> stacks = new ArrayList<>();

        for (int i = 0; i < this.size(); i++)
        {
            ItemStack stack = this.inventory.getStack(i);

            stacks.add(stack.isEmpty() ? ScriptItemStack.EMPTY : ScriptItemStack.create(stack.copy()));
        }

        return stacks;
    }

    @Override
    public void setStacks(List<IScriptItemStack> stacks)
    {
        for (int i = 0; i < this.size(); i++)
        {
            IScriptItemStack stack = stacks != null && i < stacks.size() ? stacks.get(i) : null;
            ItemStack itemStack = stack == null || stack.isEmpty() ? ItemStack.EMPTY : stack.getMinecraftItemStack().copy();

            this.inventory.setStack(i, itemStack);
        }

        this.sync();
    }

    @Override
    public int transferTo(IScriptInventory target)
    {
        if (target == null || target == this || target.getMinecraftInventory() == this.inventory)
        {
            return 0;
        }

        int movedTotal = 0;
        int size = this.size();

        for (int i = 0; i < size; i++)
        {
            ItemStack current = this.inventory.getStack(i);

            if (current.isEmpty())
            {
                continue;
            }

            int before = current.getCount();
            IScriptItemStack remainder = target.insert(ScriptItemStack.create(current.copy()));
            int left = remainder == null || remainder.isEmpty() ? 0 : remainder.getCount();
            int moved = Math.max(0, before - left);

            if (moved > 0)
            {
                ItemStack removed = this.inventory.removeStack(i, moved);

                if (!removed.isEmpty())
                {
                    movedTotal += removed.getCount();
                }
            }
        }

        if (movedTotal > 0)
        {
            this.sync();
        }

        return movedTotal;
    }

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
            this.sync();
        }
    }
}
